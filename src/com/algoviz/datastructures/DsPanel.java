package com.algoviz.datastructures;

import com.algoviz.core.Anim;
import com.algoviz.core.StepView;
import com.algoviz.datastructures.DsStep.Tone;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.*;
import java.util.*;
import java.util.List;

/**
 * Draws data-structure snapshots and replays DsSteps. Every node has a stable id, so when the snapshot
 * changes we tween each node from where it was drawn to its new position: rotations, sift-ups and list
 * reversals all animate without any per-operation animation code.
 */
public class DsPanel extends JComponent implements StepView {
    private static final double MOVE_MS = 380, BORN_MS = 320;

    private DsSnapshot base = new DsSnapshot(DsSnapshot.Layout.TREE, List.of(), -1, null);
    private List<DsStep> steps = List.of();
    private int applied;

    private DsSnapshot snap = base;
    private Map<Integer, Tone> marks = Map.of();
    private Map<Integer, String> labels = Map.of();

    private Map<Integer, Point2D> from = new HashMap<>(), target = new HashMap<>();
    private final Map<Integer, Long> born = new HashMap<>();
    private long moveStart;
    private final javax.swing.Timer frames = new javax.swing.Timer(15, e -> onFrame());

    public DsPanel() {
        setOpaque(false);
        setPreferredSize(new Dimension(640, 400));
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { retarget(false); }
        });
    }

    /** Show {@code initial} at step 0 and prepare to replay {@code s}. */
    public void load(DsSnapshot initial, List<DsStep> s) {
        base = initial;
        steps = s;
        applied = 0;
        apply(0, true);
    }

    @Override public int stepCount() { return steps.size(); }

    @Override
    public void showStep(int k) {
        k = Math.max(0, Math.min(steps.size(), k));
        boolean animate = Math.abs(k - applied) <= 3;
        applied = k;
        apply(k, animate);
    }

    private void apply(int k, boolean animate) {
        if (k == 0) {
            snap = base;
            marks = Map.of();
            labels = Map.of();
        } else {
            DsStep s = steps.get(k - 1);
            snap = s.snap();
            marks = s.marks();
            labels = s.labels();
        }
        retarget(animate);
    }

    public String message() {
        if (applied == 0) return steps.isEmpty() ? "Ready." : "Ready. Press play to watch the operation.";
        return steps.get(applied - 1).message();
    }

    public int currentLine() { return applied == 0 ? -1 : steps.get(applied - 1).line(); }

    public DsSnapshot current() { return snap; }

    // ------------------------------------------------------------------ animation
    private void retarget(boolean animate) {
        long now = System.nanoTime();
        Map<Integer, Point2D> next = computeLayout();
        if (animate && getWidth() > 0) {
            Map<Integer, Point2D> cur = new HashMap<>();
            for (Integer id : target.keySet()) cur.put(id, posOf(id, now));
            for (Integer id : next.keySet()) if (!cur.containsKey(id)) born.put(id, now);
            from = cur;
            moveStart = now;
            frames.start();
        } else {
            from = new HashMap<>(next);
            born.clear();
        }
        target = next;
        repaint();
    }

    private double moveT(long now) { return Math.min(1, (now - moveStart) / 1e6 / MOVE_MS); }

    private Point2D posOf(int id, long now) {
        Point2D t = target.get(id), f = from.get(id);
        if (t == null) return f;
        if (f == null) return t;
        double e = Anim.easeInOutCubic(moveT(now));
        return new Point2D.Double(f.getX() + (t.getX() - f.getX()) * e, f.getY() + (t.getY() - f.getY()) * e);
    }

    private double scaleOf(int id, long now) {
        Long b = born.get(id);
        if (b == null) return 1;
        double t = (now - b) / 1e6 / BORN_MS;
        if (t >= 1) { born.remove(id); return 1; }
        double c1 = 1.70158, c3 = c1 + 1;                         // easeOutBack
        return Math.max(0.05, 1 + c3 * Math.pow(t - 1, 3) + c1 * Math.pow(t - 1, 2));
    }

    private void onFrame() {
        repaint();
        if (moveT(System.nanoTime()) >= 1 && born.isEmpty()) frames.stop();
    }

    // ------------------------------------------------------------------ layout
    private static final int PAD = 36, BOX_H = 44;

    private Map<Integer, Point2D> computeLayout() {
        Map<Integer, Point2D> pos = new HashMap<>();
        int w = getWidth(), h = getHeight();
        List<DsSnapshot.Node> nodes = snap.nodes();
        if (nodes.isEmpty() || w <= 0) return pos;
        switch (snap.layout()) {
            case TREE, HEAP -> {
                Map<Integer, DsSnapshot.Node> byId = new HashMap<>();
                for (DsSnapshot.Node n : nodes) byId.put(n.id(), n);
                List<int[]> order = new ArrayList<>();             // {id, depth} in in-order
                inorder(byId, snap.root(), 0, order);
                int maxDepth = 0;
                for (int[] o : order) maxDepth = Math.max(maxDepth, o[1]);
                double r = nodeRadius();
                double bottom = snap.layout() == DsSnapshot.Layout.HEAP ? 96 : 28;
                double top = 34 + r;
                double gapY = maxDepth == 0 ? 0 : Math.min(78, (h - top - bottom - r) / maxDepth);
                double slot = (w - 2.0 * PAD) / order.size();
                for (int i = 0; i < order.size(); i++)
                    pos.put(order.get(i)[0], new Point2D.Double(PAD + (i + 0.5) * slot, top + order.get(i)[1] * gapY));
            }
            case LIST -> {
                double[] g = listGeometry(nodes.size());
                double x0 = (w - g[2]) / 2 + g[0] / 2, y = h / 2.0;
                for (int i = 0; i < nodes.size(); i++) pos.put(nodes.get(i).id(), new Point2D.Double(x0 + i * (g[0] + g[1]), y));
            }
            case STACK -> {
                double slotH = BOX_H + 6, bottomY = h - 48;
                for (int i = 0; i < nodes.size(); i++)
                    pos.put(nodes.get(i).id(), new Point2D.Double(w / 2.0, bottomY - (i + 0.5) * slotH));
            }
            case QUEUE -> {
                double bw = 72, gap = 12, total = nodes.size() * bw + (nodes.size() - 1) * gap;
                double x0 = (w - total) / 2 + bw / 2;
                for (int i = 0; i < nodes.size(); i++) pos.put(nodes.get(i).id(), new Point2D.Double(x0 + i * (bw + gap), h / 2.0));
            }
        }
        return pos;
    }

    private static void inorder(Map<Integer, DsSnapshot.Node> byId, int id, int depth, List<int[]> out) {
        DsSnapshot.Node n = byId.get(id);
        if (n == null) return;
        inorder(byId, n.left(), depth + 1, out);
        out.add(new int[]{id, depth});
        inorder(byId, n.right(), depth + 1, out);
    }

    private double nodeRadius() {
        int n = Math.max(1, snap.nodes().size());
        return Math.max(13, Math.min(21, (getWidth() - 2.0 * PAD) / n * 0.4));
    }

    /** List boxes: {boxWidth, gap, totalWidth}, shrunk to fit the panel. */
    private double[] listGeometry(int n) {
        double bw = 84, gap = 44;
        double total = n * bw + (n - 1) * gap;
        double avail = getWidth() - 2.0 * PAD - 40;
        if (total > avail) { double s = avail / total; bw *= s; gap *= s; total = avail; }
        return new double[]{bw, gap, total};
    }

    // ------------------------------------------------------------------ painting
    private static final Color EDGE = Theme.hex(0x3A4256);

    private static Color toneColor(Tone t) {
        return switch (t) {
            case VISIT -> Theme.AMBER;
            case FOUND, NEW -> Theme.ACCENT;
            case REMOVE -> Theme.CORAL;
            case SPECIAL -> Theme.VIOLET;
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        long now = System.nanoTime();
        if (snap.nodes().isEmpty()) {
            g2.setFont(Theme.ui(15f));
            g2.setColor(Theme.TEXT_FAINT);
            String t = "Empty: add a value to begin";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, getHeight() / 2);
            g2.dispose();
            return;
        }
        switch (snap.layout()) {
            case TREE, HEAP -> paintTree(g2, now);
            case LIST -> paintList(g2, now);
            case STACK -> paintStack(g2, now);
            case QUEUE -> paintQueue(g2, now);
        }
        g2.dispose();
    }

    private void paintTree(Graphics2D g2, long now) {
        double r = nodeRadius();
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (DsSnapshot.Node n : snap.nodes()) {
            Point2D p = posOf(n.id(), now);
            for (int child : new int[]{n.left(), n.right()}) {
                if (child < 0) continue;
                Point2D c = posOf(child, now);
                if (p == null || c == null) continue;
                Tone ct = marks.get(child);
                g2.setColor(ct != null && marks.containsKey(n.id()) ? Theme.alpha(toneColor(ct), 170) : EDGE);
                g2.draw(new Line2D.Double(p, c));
            }
        }
        g2.setFont(Theme.mono(r > 16 ? 13f : 11f).deriveFont(Font.BOLD));
        for (DsSnapshot.Node n : snap.nodes()) {
            Point2D p = posOf(n.id(), now);
            if (p != null) paintCircle(g2, p, r * scaleOf(n.id(), now), n.value(), marks.get(n.id()));
        }
        if (snap.layout() == DsSnapshot.Layout.HEAP) paintArrayStrip(g2);
    }

    private void paintCircle(Graphics2D g2, Point2D p, double r, int value, Tone tone) {
        Color ring = tone == null ? Theme.hex(0x4A5570) : toneColor(tone);
        if (tone != null) {
            g2.setColor(Theme.alpha(ring, 55));
            g2.fill(new Ellipse2D.Double(p.getX() - r - 6, p.getY() - r - 6, 2 * r + 12, 2 * r + 12));
        }
        g2.setColor(tone == null ? Theme.SURFACE_HI2 : Theme.mix(Theme.SURFACE_HI2, ring, 0.28f));
        g2.fill(new Ellipse2D.Double(p.getX() - r, p.getY() - r, 2 * r, 2 * r));
        g2.setColor(ring);
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(p.getX() - r, p.getY() - r, 2 * r, 2 * r));
        centerText(g2, String.valueOf(value), p.getX(), p.getY(), Theme.TEXT);
    }

    private void paintArrayStrip(Graphics2D g2) {
        int[] arr = snap.array();
        if (arr == null || arr.length == 0) return;
        double bw = Math.min(40, (getWidth() - 2.0 * PAD) / arr.length - 4), bh = 34;
        double total = arr.length * (bw + 4) - 4, x0 = (getWidth() - total) / 2, y = getHeight() - 66;
        g2.setFont(Theme.uiBold(10f));
        g2.setColor(Theme.TEXT_FAINT);
        g2.drawString("ARRAY", (float) x0, (float) (y - 8));
        for (int i = 0; i < arr.length; i++) {
            double x = x0 + i * (bw + 4);
            Tone t = marks.get(snap.nodes().get(i).id());
            Color c = t == null ? Theme.BORDER : toneColor(t);
            g2.setColor(t == null ? Theme.SURFACE_HI : Theme.mix(Theme.SURFACE_HI, c, 0.3f));
            g2.fill(new RoundRectangle2D.Double(x, y, bw, bh, 8, 8));
            g2.setColor(c);
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(x, y, bw, bh, 8, 8));
            g2.setFont(Theme.mono(bw > 30 ? 12f : 10f).deriveFont(Font.BOLD));
            centerText(g2, String.valueOf(arr[i]), x + bw / 2, y + bh / 2, Theme.TEXT);
            g2.setFont(Theme.mono(10f));
            centerText(g2, String.valueOf(i), x + bw / 2, y + bh + 11, Theme.TEXT_FAINT);
        }
    }

    private void paintList(Graphics2D g2, long now) {
        List<DsSnapshot.Node> nodes = snap.nodes();
        double[] geo = listGeometry(nodes.size());
        double bw = geo[0], ptrW = Math.min(26, bw * 0.3);
        Map<Integer, Integer> index = new HashMap<>();
        for (int i = 0; i < nodes.size(); i++) index.put(nodes.get(i).id(), i);

        // arrows first, so boxes sit on top of them
        for (DsSnapshot.Node n : nodes) {
            Point2D p = posOf(n.id(), now);
            if (p == null) continue;
            double sx = p.getX() + bw / 2 - ptrW / 2, sy = p.getY();
            Tone t = marks.get(n.id());
            g2.setColor(t == Tone.NEW ? Theme.ACCENT : Theme.TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (n.left() < 0) {                                       // null pointer: "ground" symbol
                double gx = p.getX() + bw / 2 + 10;
                g2.draw(new Line2D.Double(sx, sy, gx, sy));
                g2.draw(new Line2D.Double(gx, sy - 8, gx, sy + 8));
                g2.draw(new Line2D.Double(gx + 4, sy - 5, gx + 4, sy + 5));
                g2.draw(new Line2D.Double(gx + 8, sy - 2, gx + 8, sy + 2));
                continue;
            }
            Point2D q = posOf(n.left(), now);
            if (q == null) continue;
            int di = index.getOrDefault(n.left(), 0) - index.getOrDefault(n.id(), 0);
            double tx = q.getX() - bw / 2, ty = q.getY();
            if (di == 1) {
                arrow(g2, new Line2D.Double(sx, sy, tx - 2, ty), tx - 2, ty, 0);
            } else if (di > 1) {                                      // skip-over link: arc above
                double ex = q.getX(), ey = q.getY() - BOX_H / 2.0 - 2;
                Path2D c = new Path2D.Double();
                c.moveTo(sx, sy - BOX_H / 2.0);
                c.curveTo(sx, sy - BOX_H * 1.6, ex, ey - BOX_H * 1.1, ex, ey);
                arrow(g2, c, ex, ey, Math.PI / 2);
            } else {                                                  // points backwards: arc below
                double ex = q.getX(), ey = q.getY() + BOX_H / 2.0 + 2;
                Path2D c = new Path2D.Double();
                c.moveTo(sx, sy + BOX_H / 2.0);
                c.curveTo(sx, sy + BOX_H * 1.7, ex, ey + BOX_H * 1.2, ex, ey);
                arrow(g2, c, ex, ey, -Math.PI / 2);
            }
        }
        for (DsSnapshot.Node n : nodes) {
            Point2D p = posOf(n.id(), now);
            if (p == null) continue;
            double s = scaleOf(n.id(), now);
            Tone t = marks.get(n.id());
            paintBox(g2, p.getX(), p.getY(), bw * s, BOX_H * s, n.value(), t, ptrW * s);
            List<String> tags = new ArrayList<>();
            if (n.id() == snap.root()) tags.add("head");
            String l = labels.get(n.id());
            if (l != null && !l.equals("head")) tags.add(l);
            paintTags(g2, p.getX(), p.getY() - BOX_H / 2.0 - 10, tags, t);
        }
    }

    private void paintStack(Graphics2D g2, long now) {
        List<DsSnapshot.Node> nodes = snap.nodes();
        double bw = 160, w = getWidth(), bottomY = getHeight() - 48;
        double cap = 8 * (BOX_H + 6) + 10;
        g2.setColor(Theme.TEXT_FAINT);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D u = new Path2D.Double();
        u.moveTo(w / 2 - bw / 2 - 12, bottomY - cap);
        u.lineTo(w / 2 - bw / 2 - 12, bottomY + 6);
        u.lineTo(w / 2 + bw / 2 + 12, bottomY + 6);
        u.lineTo(w / 2 + bw / 2 + 12, bottomY - cap);
        g2.draw(u);
        for (DsSnapshot.Node n : nodes) {
            Point2D p = posOf(n.id(), now);
            if (p == null) continue;
            double s = scaleOf(n.id(), now);
            paintBox(g2, p.getX(), p.getY(), bw * s, BOX_H * s, n.value(), marks.get(n.id()), 0);
            if (n.id() == snap.root()) {
                double ax = p.getX() + bw / 2 + 24;
                g2.setColor(Theme.ACCENT);
                arrow(g2, new Line2D.Double(ax + 34, p.getY(), ax + 2, p.getY()), ax + 2, p.getY(), Math.PI);
                g2.setFont(Theme.uiBold(12f));
                g2.drawString("top", (float) (ax + 40), (float) (p.getY() + 4));
            }
        }
    }

    private void paintQueue(Graphics2D g2, long now) {
        List<DsSnapshot.Node> nodes = snap.nodes();
        double bw = 72;
        for (int i = 0; i < nodes.size(); i++) {
            DsSnapshot.Node n = nodes.get(i);
            Point2D p = posOf(n.id(), now);
            if (p == null) continue;
            double s = scaleOf(n.id(), now);
            paintBox(g2, p.getX(), p.getY(), bw * s, 48 * s, n.value(), marks.get(n.id()), 0);
            g2.setFont(Theme.uiBold(11.5f));
            if (i == 0) centerText(g2, "front", p.getX(), p.getY() + 44, Theme.ACCENT);
            if (i == nodes.size() - 1) centerText(g2, "rear", p.getX(), p.getY() - 42, Theme.SKY);
        }
        if (nodes.size() > 1) {                                   // direction of travel
            Point2D a = posOf(nodes.get(nodes.size() - 1).id(), now), b = posOf(nodes.get(0).id(), now);
            if (a != null && b != null) {
                double y = a.getY() + 72;
                g2.setColor(Theme.TEXT_FAINT);
                g2.setStroke(new BasicStroke(1.5f));
                arrow(g2, new Line2D.Double(a.getX(), y, b.getX(), y), b.getX(), y, Math.PI);
                g2.setFont(Theme.ui(11.5f));
                centerText(g2, "items leave from the front", (a.getX() + b.getX()) / 2, y + 16, Theme.TEXT_FAINT);
            }
        }
    }

    /** Rounded box; if {@code ptrW > 0} a divider marks the "next" pointer compartment (linked list). */
    private void paintBox(Graphics2D g2, double cx, double cy, double w, double h, int value, Tone tone, double ptrW) {
        Color ring = tone == null ? Theme.hex(0x4A5570) : toneColor(tone);
        RoundRectangle2D r = new RoundRectangle2D.Double(cx - w / 2, cy - h / 2, w, h, 12, 12);
        if (tone != null) {
            g2.setColor(Theme.alpha(ring, 50));
            g2.fill(new RoundRectangle2D.Double(cx - w / 2 - 5, cy - h / 2 - 5, w + 10, h + 10, 16, 16));
        }
        g2.setColor(tone == null ? Theme.SURFACE_HI2 : Theme.mix(Theme.SURFACE_HI2, ring, 0.25f));
        g2.fill(r);
        g2.setColor(ring);
        g2.setStroke(new BasicStroke(1.8f));
        g2.draw(r);
        double textX = cx;
        if (ptrW > 0) {
            double dx = cx + w / 2 - ptrW;
            g2.draw(new Line2D.Double(dx, cy - h / 2, dx, cy + h / 2));
            g2.fill(new Ellipse2D.Double(dx + ptrW / 2 - 3, cy - 3, 6, 6));
            textX = cx - ptrW / 2;
        }
        g2.setFont(Theme.mono(14f).deriveFont(Font.BOLD));
        centerText(g2, String.valueOf(value), textX, cy, Theme.TEXT);
    }

    private void paintTags(Graphics2D g2, double cx, double bottomY, List<String> tags, Tone tone) {
        g2.setFont(Theme.uiBold(11f));
        FontMetrics fm = g2.getFontMetrics();
        double y = bottomY;
        for (String t : tags) {
            double w = fm.stringWidth(t) + 14, h = 18;
            Color c = t.equals("head") ? Theme.ACCENT : tone == null ? Theme.VIOLET : toneColor(tone);
            g2.setColor(Theme.alpha(c, 40));
            g2.fill(new RoundRectangle2D.Double(cx - w / 2, y - h, w, h, h, h));
            g2.setColor(c);
            g2.drawString(t, (float) (cx - fm.stringWidth(t) / 2.0), (float) (y - h / 2 + fm.getAscent() / 2.0 - 1));
            y -= h + 4;
        }
    }

    private static void arrow(Graphics2D g2, Shape line, double tipX, double tipY, double angleIfCurve) {
        g2.draw(line);
        double ang = line instanceof Line2D l ? Math.atan2(l.getY2() - l.getY1(), l.getX2() - l.getX1()) : angleIfCurve;
        double k = 8;
        Path2D head = new Path2D.Double();
        head.moveTo(tipX, tipY);
        head.lineTo(tipX - k * Math.cos(ang - 0.45), tipY - k * Math.sin(ang - 0.45));
        head.lineTo(tipX - k * Math.cos(ang + 0.45), tipY - k * Math.sin(ang + 0.45));
        head.closePath();
        g2.fill(head);
    }

    private static void centerText(Graphics2D g2, String s, double cx, double cy, Color c) {
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(c);
        g2.drawString(s, (float) (cx - fm.stringWidth(s) / 2.0), (float) (cy - fm.getHeight() / 2.0 + fm.getAscent()));
    }
}
