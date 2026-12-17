package com.algoviz.pathfinding;

import com.algoviz.core.StepView;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

/**
 * Grid canvas and editor. Implements StepView exactly like SortPanel: the visible search state
 * is (empty board + first k PathSteps), so stepping back and scrubbing work for free.
 *
 * <p>Mouse: drag the start or target to move it; left-drag paints with the current brush
 * (wall / weight / erase, toggling depending on the cell you start on); right-drag always erases.
 */
public class GridPanel extends JComponent implements StepView {

    public enum Brush { WALL, WEIGHT, ERASE }
    private enum Drag { NONE, START, END, PAINT }
    private enum Paint { ADD_WALL, ADD_WEIGHT, ERASE }

    private static final byte NONE = 0, FRONTIER = 1, VISITED = 2, PATH = 3;
    private static final double POP_MS = 320;

    private final Grid grid;
    private byte[][] state;
    private long[][] stamp;                     // when a cell changed state (for the pop animation)
    private List<PathStep> steps = List.of();
    private int applied;
    private Pos lastPos;

    private boolean editable = true;
    private Brush brush = Brush.WALL;
    private Drag drag = Drag.NONE;
    private Paint paint = Paint.ADD_WALL;
    private Pos hover;
    private Runnable onEdit = () -> {};

    private final Timer frames = new Timer(15, e -> onFrame());

    public GridPanel(Grid grid) {
        this.grid = grid;
        state = new byte[grid.rows][grid.cols];
        stamp = new long[grid.rows][grid.cols];
        setOpaque(false);
        setPreferredSize(new Dimension(760, 400));

        MouseAdapter m = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { press(e); }
            @Override public void mouseDragged(MouseEvent e) { dragTo(e); }
            @Override public void mouseReleased(MouseEvent e) { drag = Drag.NONE; updateCursor(); }
            @Override public void mouseMoved(MouseEvent e) { hover = cellAt(e.getPoint()); updateCursor(); repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = null; repaint(); }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    public Grid grid() { return grid; }
    public void setEditable(boolean on) { editable = on; }
    public void setBrush(Brush b) { brush = b; }
    /** Called after every edit so the view can re-run the algorithm. */
    public void setOnEdit(Runnable r) { onEdit = r; }

    public void setSteps(List<PathStep> s) {
        steps = s;
        rebuild(0);
        repaint();
    }

    public List<PathStep> steps() { return steps; }

    @Override public int stepCount() { return steps.size(); }

    @Override
    public void showStep(int k) {
        k = Math.max(0, Math.min(steps.size(), k));
        if (k < applied) {
            rebuild(k);
        } else {
            boolean animate = k - applied <= 40;          // big jumps (scrubbing) appear instantly
            long now = animate ? System.nanoTime() : 0;
            while (applied < k) apply(steps.get(applied++), now);
            lastPos = k > 0 ? steps.get(k - 1).pos() : null;
            if (animate) frames.start();
        }
        repaint();
    }

    public int currentLine() { return applied == 0 ? -1 : steps.get(applied - 1).line(); }

    private void rebuild(int k) {
        state = new byte[grid.rows][grid.cols];
        stamp = new long[grid.rows][grid.cols];
        applied = 0;
        while (applied < k) apply(steps.get(applied++), 0);
        lastPos = k > 0 ? steps.get(k - 1).pos() : null;
    }

    private void apply(PathStep s, long now) {
        Pos p = s.pos();
        byte v = switch (s.type()) { case FRONTIER -> FRONTIER; case VISIT -> VISITED; case PATH -> PATH; };
        if (v == FRONTIER && state[p.r()][p.c()] >= VISITED) return;   // never downgrade a cell
        state[p.r()][p.c()] = v;
        stamp[p.r()][p.c()] = now;
    }

    private void onFrame() {
        long now = System.nanoTime();
        boolean active = false;
        outer:
        for (long[] row : stamp) for (long t : row) if (t != 0 && (now - t) / 1e6 < POP_MS * 1.6) { active = true; break outer; }
        repaint();
        if (!active) frames.stop();
    }

    // ---- editing ----
    private void press(MouseEvent e) {
        Pos p = cellAt(e.getPoint());
        if (p == null || !editable) return;
        if (p.equals(grid.start())) { drag = Drag.START; return; }
        if (p.equals(grid.end())) { drag = Drag.END; return; }
        drag = Drag.PAINT;
        if (SwingUtilities.isRightMouseButton(e) || brush == Brush.ERASE) paint = Paint.ERASE;
        else if (brush == Brush.WALL) paint = grid.isWall(p) ? Paint.ERASE : Paint.ADD_WALL;
        else paint = grid.weight(p) > 1 ? Paint.ERASE : Paint.ADD_WEIGHT;
        paintCell(p);
    }

    private void dragTo(MouseEvent e) {
        Pos p = cellAt(e.getPoint());
        hover = p;
        if (p == null || !editable) return;
        switch (drag) {
            case START -> { if (!p.equals(grid.start()) && !p.equals(grid.end())) { grid.setStart(p); onEdit.run(); } }
            case END -> { if (!p.equals(grid.end()) && !p.equals(grid.start())) { grid.setEnd(p); onEdit.run(); } }
            case PAINT -> paintCell(p);
            default -> { }
        }
        repaint();
    }

    private void paintCell(Pos p) {
        if (grid.isEndpoint(p)) return;
        boolean changed = switch (paint) {
            case ADD_WALL -> { boolean c = !grid.isWall(p); grid.setWall(p, true); yield c; }
            case ADD_WEIGHT -> { boolean c = grid.weight(p) == 1; grid.setWeight(p, Grid.HEAVY); yield c; }
            case ERASE -> { boolean c = grid.isWall(p) || grid.weight(p) > 1; grid.setWall(p, false); grid.setWeight(p, 1); yield c; }
        };
        if (changed) { stamp[p.r()][p.c()] = System.nanoTime(); frames.start(); onEdit.run(); }
        repaint();
    }

    private void updateCursor() {
        boolean onEndpoint = hover != null && grid.isEndpoint(hover);
        setCursor(Cursor.getPredefinedCursor(drag == Drag.START || drag == Drag.END ? Cursor.MOVE_CURSOR
                : onEndpoint && editable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    // ---- geometry ----
    private double cell() { return Math.min((getWidth() - 2.0) / grid.cols, (getHeight() - 2.0) / grid.rows); }
    private double ox() { return (getWidth() - cell() * grid.cols) / 2; }
    private double oy() { return (getHeight() - cell() * grid.rows) / 2; }

    private Pos cellAt(Point pt) {
        double cs = cell();
        int c = (int) Math.floor((pt.x - ox()) / cs), r = (int) Math.floor((pt.y - oy()) / cs);
        Pos p = new Pos(r, c);
        return grid.inBounds(p) ? p : null;
    }

    // ---- painting ----
    private static final Color EMPTY = Theme.hex(0x181C27);
    private static final Color WALL_TOP = Theme.hex(0x58627A), WALL_BOTTOM = Theme.hex(0x3A4256);
    private static final Color VISITED_C = Theme.hex(0x1F4E6E);
    private static final Color VISITED_EDGE = Theme.hex(0x2F79A6);

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        double cs = cell(), ox = ox(), oy = oy();
        double gap = cs > 10 ? 1.5 : 0.8, rad = Math.max(2, cs * 0.28);
        long now = System.nanoTime();

        for (int r = 0; r < grid.rows; r++) {
            for (int c = 0; c < grid.cols; c++) {
                Pos p = new Pos(r, c);
                double x = ox + c * cs + gap / 2, y = oy + r * cs + gap / 2, s = cs - gap;
                double age = stamp[r][c] == 0 ? Double.MAX_VALUE : (now - stamp[r][c]) / 1e6;
                double pop = age >= POP_MS ? 1 : easeOutBack(age / POP_MS);

                if (grid.isWall(p)) {
                    double ss = s * Math.min(1, 0.4 + 0.6 * pop), d = (s - ss) / 2;
                    g2.setPaint(new GradientPaint(0, (float) y, WALL_TOP, 0, (float) (y + s), WALL_BOTTOM));
                    g2.fill(new RoundRectangle2D.Double(x + d, y + d, ss, ss, rad, rad));
                    continue;
                }
                g2.setColor(EMPTY);
                g2.fill(new RoundRectangle2D.Double(x, y, s, s, rad, rad));

                byte st = state[r][c];
                if (st != NONE) {
                    Color fill = switch (st) {
                        case FRONTIER -> Theme.alpha(Theme.AMBER, 170);
                        case VISITED -> age < 700 ? Theme.mix(Theme.SKY, VISITED_C, (float) (age / 700)) : VISITED_C;
                        default -> Theme.ACCENT;
                    };
                    double ss = s * (st == FRONTIER ? 0.62 : 1.0) * Math.max(0.2, Math.min(1.15, pop)), d = (s - ss) / 2;
                    if (st == PATH) {                                   // glow under the path
                        g2.setColor(Theme.alpha(Theme.ACCENT, 50));
                        g2.fill(new RoundRectangle2D.Double(x - 2, y - 2, s + 4, s + 4, rad + 2, rad + 2));
                    }
                    g2.setColor(fill);
                    g2.fill(new RoundRectangle2D.Double(x + d, y + d, ss, ss, rad, rad));
                    if (st == VISITED && cs > 12) {
                        g2.setColor(Theme.alpha(VISITED_EDGE, 90));
                        g2.draw(new RoundRectangle2D.Double(x + d + 0.5, y + d + 0.5, ss - 1, ss - 1, rad, rad));
                    }
                }
                if (grid.weight(p) > 1) paintWeight(g2, x, y, s, st == PATH);
            }
        }

        if (lastPos != null && applied < steps.size()) {               // ring on the cell just processed
            double x = ox + lastPos.c() * cs, y = oy + lastPos.r() * cs;
            g2.setColor(Theme.TEXT);
            g2.setStroke(new BasicStroke(1.6f));
            g2.draw(new RoundRectangle2D.Double(x + 1, y + 1, cs - 2, cs - 2, rad, rad));
        }

        paintEndpoint(g2, grid.start(), cs, ox, oy, true);
        paintEndpoint(g2, grid.end(), cs, ox, oy, false);

        if (hover != null && editable && drag == Drag.NONE) {
            g2.setColor(Theme.alpha(Theme.TEXT, 90));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(ox + hover.c() * cs + 0.5, oy + hover.r() * cs + 0.5, cs - 1, cs - 1, rad, rad));
        }
        g2.dispose();
    }

    private static void paintWeight(Graphics2D g2, double x, double y, double s, boolean onPath) {
        double cx = x + s / 2, cy = y + s / 2, k = s * 0.26;
        Path2D diamond = new Path2D.Double();
        diamond.moveTo(cx, cy - k); diamond.lineTo(cx + k, cy); diamond.lineTo(cx, cy + k); diamond.lineTo(cx - k, cy); diamond.closePath();
        g2.setColor(onPath ? Theme.BG : Theme.alpha(Theme.AMBER, 210));
        g2.fill(diamond);
    }

    private static void paintEndpoint(Graphics2D g2, Pos p, double cs, double ox, double oy, boolean start) {
        double x = ox + p.c() * cs, y = oy + p.r() * cs, cx = x + cs / 2, cy = y + cs / 2;
        Color c = start ? Theme.ACCENT : Theme.CORAL;
        g2.setColor(Theme.alpha(c, 60));
        g2.fill(new Ellipse2D.Double(cx - cs * 0.75, cy - cs * 0.75, cs * 1.5, cs * 1.5));
        if (start) {
            g2.setColor(c);
            g2.fill(new Ellipse2D.Double(cx - cs * 0.42, cy - cs * 0.42, cs * 0.84, cs * 0.84));
            Path2D tri = new Path2D.Double();
            double k = cs * 0.2;
            tri.moveTo(cx - k * 0.7, cy - k); tri.lineTo(cx + k, cy); tri.lineTo(cx - k * 0.7, cy + k); tri.closePath();
            g2.setColor(Theme.BG);
            g2.fill(tri);
        } else {
            g2.setColor(c);
            g2.fill(new Ellipse2D.Double(cx - cs * 0.42, cy - cs * 0.42, cs * 0.84, cs * 0.84));
            g2.setColor(Theme.BG);
            g2.fill(new Ellipse2D.Double(cx - cs * 0.27, cy - cs * 0.27, cs * 0.54, cs * 0.54));
            g2.setColor(c);
            g2.fill(new Ellipse2D.Double(cx - cs * 0.13, cy - cs * 0.13, cs * 0.26, cs * 0.26));
        }
    }

    /** Overshoots slightly then settles: gives visited cells a "pop". */
    private static double easeOutBack(double t) {
        double c1 = 1.70158, c3 = c1 + 1;
        return 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2);
    }
}
