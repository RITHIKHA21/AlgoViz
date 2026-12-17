package com.algoviz.ui.views;

import com.algoviz.core.Anim;
import com.algoviz.ui.components.Card;
import com.algoviz.ui.components.ModernScrollBarUI;
import com.algoviz.ui.components.RoundedButton;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.HierarchyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import java.util.function.Consumer;

/** Landing dashboard: animated hero, a stats strip and one card per module. */
public class HomeView extends JPanel {
    private final Consumer<String> navigate;

    public HomeView(Consumer<String> navigate) {
        super(new BorderLayout());
        this.navigate = navigate;
        setBackground(Theme.BG);

        JPanel page = new JPanel();
        page.setOpaque(false);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));

        page.add(left(new Hero()));
        page.add(Box.createVerticalStrut(18));
        page.add(left(statsStrip()));
        page.add(Box.createVerticalStrut(26));
        page.add(left(sectionTitle("Explore the lab")));
        page.add(Box.createVerticalStrut(12));

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(new ModuleCard(Glyph.BARS, Theme.ACCENT, "Sorting",
                "Bubble, insertion, selection, merge, quick, heap, shell and radix sort, with live pseudocode and counters.",
                "8 algorithms", "sorting"));
        grid.add(new ModuleCard(Glyph.GRID, Theme.SKY, "Pathfinding",
                "Draw walls and weights, generate mazes, and watch BFS, DFS, Dijkstra, A* and Greedy explore the grid.",
                "5 algorithms · 4 mazes", "path"));
        grid.add(new ModuleCard(Glyph.TREE, Theme.VIOLET, "Data Structures",
                "Insert, delete and search in a BST, AVL tree, min-heap, linked list, stack and queue, step by step.",
                "6 structures", "ds"));
        grid.add(new ModuleCard(Glyph.RACE, Theme.AMBER, "Race Mode",
                "Run four sorts on the same input, or two pathfinders on the same maze, and see who finishes first.",
                "Side by side", "race"));
        grid.setPreferredSize(new Dimension(900, 380));
        page.add(left(grid));
        page.add(Box.createVerticalStrut(22));
        page.add(left(shortcuts()));

        add(ModernScrollBarUI.scroll(page), BorderLayout.CENTER);
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        return c;
    }

    private static JLabel sectionTitle(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.display(19f));
        l.setForeground(Theme.TEXT);
        return l;
    }

    private JComponent statsStrip() {
        JPanel p = new JPanel(new GridLayout(1, 4, 16, 0));
        p.setOpaque(false);
        p.add(stat("13", "algorithms animated", Theme.ACCENT));
        p.add(stat("6", "data structures", Theme.VIOLET));
        p.add(stat("3", "ways to move: play, step, scrub", Theme.AMBER));
        p.add(stat("0", "external libraries", Theme.SKY));
        p.setPreferredSize(new Dimension(900, 82));
        return p;
    }

    private static JComponent stat(String big, String small, Color c) {
        Card card = new Card(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel b = new JLabel(big);
        b.setFont(Theme.display(30f));
        b.setForeground(c);
        JLabel s = new JLabel(small);
        s.setFont(Theme.ui(13f));
        s.setForeground(Theme.TEXT_MUTED);
        card.add(b, BorderLayout.WEST);
        card.add(s, BorderLayout.CENTER);
        return card;
    }

    private JComponent shortcuts() {
        Card c = new Card(new FlowLayout(FlowLayout.LEFT, 18, 0));
        c.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
        c.add(Card.eyebrow("Keyboard"));
        String[][] keys = {{"Space", "play / pause"}, {"← →", "step"}, {"R", "reset"},
                {"N", "new array"}, {"Ctrl 1-6", "switch screen"}};
        for (String[] k : keys) {
            JLabel key = new JLabel(k[0]);
            key.setFont(Theme.mono(12f));
            key.setForeground(Theme.TEXT);
            key.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.SURFACE_HI2, 1, true),
                    BorderFactory.createEmptyBorder(3, 8, 3, 8)));
            JLabel what = new JLabel(k[1]);
            what.setFont(Theme.ui(12.5f));
            what.setForeground(Theme.TEXT_MUTED);
            JPanel pair = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            pair.setOpaque(false);
            pair.add(key);
            pair.add(what);
            c.add(pair);
        }
        c.setPreferredSize(new Dimension(900, 58));
        return c;
    }

    /** Hero banner: headline + buttons on the left, a looping bubble-sort animation on the right. */
    private final class Hero extends JPanel {
        private final int[] bars = new int[26];
        private final Random rnd = new Random(7);
        private int j = 0, pass = 0, cmp = -1, swapped = -1, sortedFrom;
        private int pauseTicks = 0;
        private final Timer timer = new Timer(70, e -> tick());

        Hero() {
            super(new GridBagLayout());
            setOpaque(false);
            setPreferredSize(new Dimension(900, 270));
            shuffle();

            JLabel eyebrow = new JLabel("ALGORITHM LAB  ·  JAVA SWING");
            eyebrow.setFont(Theme.uiBold(11.5f));
            eyebrow.setForeground(Theme.ACCENT);
            JLabel title = new JLabel("<html>See algorithms<br>think, step by step.</html>");
            title.setFont(Theme.display(38f));
            title.setForeground(Theme.TEXT);
            JLabel sub = new JLabel("<html><body style='width:380px'>Play, pause, rewind and scrub through every "
                    + "comparison, swap and visit. Each step is recorded once and replayed like a video.</body></html>");
            sub.setFont(Theme.ui(14.5f));
            sub.setForeground(Theme.TEXT_MUTED);

            RoundedButton start = new RoundedButton("Start sorting", Glyph.PLAY, RoundedButton.Variant.PRIMARY);
            start.addActionListener(e -> navigate.accept("sorting"));
            RoundedButton maze = new RoundedButton("Try pathfinding", Glyph.GRID, RoundedButton.Variant.SECONDARY);
            maze.addActionListener(e -> navigate.accept("path"));
            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            buttons.setOpaque(false);
            buttons.add(start);
            buttons.add(Box.createHorizontalStrut(10));
            buttons.add(maze);

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            for (JComponent c : new JComponent[]{eyebrow, title, sub, buttons}) {
                c.setAlignmentX(LEFT_ALIGNMENT);
                c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));   // never clip
            }
            text.add(eyebrow);
            text.add(Box.createVerticalStrut(10));
            text.add(title);
            text.add(Box.createVerticalStrut(10));
            text.add(sub);
            text.add(Box.createVerticalStrut(20));
            text.add(buttons);

            GridBagConstraints g = new GridBagConstraints();
            g.anchor = GridBagConstraints.WEST;
            g.weightx = 1;
            g.insets = new Insets(0, 36, 0, 0);
            add(text, g);

            // Only animate while visible: no wasted CPU when another screen is open.
            addHierarchyListener(e -> {
                if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                    if (isShowing()) timer.start(); else timer.stop();
                }
            });
        }

        private void shuffle() {
            for (int i = 0; i < bars.length; i++) bars[i] = 12 + rnd.nextInt(89);
            j = 0; pass = 0; sortedFrom = bars.length; cmp = -1; swapped = -1;
        }

        private void tick() {
            if (pauseTicks > 0) { if (--pauseTicks == 0) shuffle(); repaint(); return; }
            int n = bars.length;
            if (j >= n - 1 - pass) {               // end of a pass: one more bar is final
                sortedFrom = n - 1 - pass;
                pass++;
                j = 0;
                if (pass >= n - 1) { sortedFrom = 0; cmp = swapped = -1; pauseTicks = 30; repaint(); return; }
            }
            cmp = j;
            swapped = -1;
            if (bars[j] > bars[j + 1]) {
                int t = bars[j]; bars[j] = bars[j + 1]; bars[j + 1] = t;
                swapped = j;
            }
            j++;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            int w = getWidth(), h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 24, 24);
            g2.setPaint(new GradientPaint(0, 0, Theme.hex(0x15202A), w, h, Theme.hex(0x12141C)));
            g2.fill(shape);
            g2.setClip(shape);

            // dot grid
            g2.setColor(Theme.alpha(Theme.TEXT_FAINT, 40));
            for (int y = 18; y < h; y += 22) for (int x = 18; x < w; x += 22) g2.fill(new Ellipse2D.Double(x, y, 2, 2));

            // soft teal glow in the corner
            g2.setPaint(new RadialGradientPaint(new Point(w - 160, 40), 320f, new float[]{0f, 1f},
                    new Color[]{Theme.alpha(Theme.ACCENT, 46), Theme.alpha(Theme.ACCENT, 0)}));
            g2.fillRect(0, 0, w, h);

            // animated bars on the right ~45%
            int areaX = (int) (w * 0.53), areaW = w - areaX - 40, base = h - 34, top = 40;
            double slot = (double) areaW / bars.length;
            for (int i = 0; i < bars.length; i++) {
                double bh = (base - top) * bars[i] / 100.0;
                double x = areaX + i * slot + slot * 0.14;
                Color c;
                if (i >= sortedFrom) c = Theme.ACCENT;
                else if (i == swapped || i == swapped + 1 && swapped >= 0) c = Theme.CORAL;
                else if (i == cmp || i == cmp + 1) c = Theme.AMBER;
                else c = Theme.BAR_TOP;
                g2.setPaint(new GradientPaint(0, (float) (base - bh), c, 0, base, Theme.mix(c, Theme.BG, 0.6f)));
                g2.fill(new RoundRectangle2D.Double(x, base - bh, slot * 0.72, bh, 6, 6));
            }
            g2.setClip(null);
            g2.setColor(Theme.alpha(Theme.ACCENT, 50));
            g2.draw(shape);
            g2.dispose();
        }
    }

    /** Clickable module card with a lift-on-hover border. */
    private final class ModuleCard extends JPanel {
        private final Color tone;
        private final Anim.Tween hover = new Anim.Tween(160, this::repaint);

        ModuleCard(Glyph glyph, Color tone, String title, String desc, String meta, String target) {
            super(new BorderLayout(0, 12));
            this.tone = tone;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(22, 22, 20, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JComponent badge = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(46, 46); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.smooth(g.create());
                    g2.setColor(Theme.alpha(tone, 36));
                    g2.fill(new RoundRectangle2D.Double(0, 0, 46, 46, 14, 14));
                    Icons.paint(g2, glyph, 11, 11, 24, tone);
                    g2.dispose();
                }
            };
            JLabel t = new JLabel(title);
            t.setFont(Theme.display(20f));
            t.setForeground(Theme.TEXT);
            JLabel d = new JLabel("<html><body style='width:330px'>" + desc + "</body></html>");
            d.setFont(Theme.ui(13.5f));
            d.setForeground(Theme.TEXT_MUTED);
            JLabel m = new JLabel(meta + "   →");
            m.setFont(Theme.uiBold(12.5f));
            m.setForeground(tone);

            JPanel head = new JPanel(new BorderLayout(14, 0));
            head.setOpaque(false);
            head.add(badge, BorderLayout.WEST);
            head.add(t, BorderLayout.CENTER);

            add(head, BorderLayout.NORTH);
            add(d, BorderLayout.CENTER);
            add(m, BorderLayout.SOUTH);

            MouseAdapter ma = new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.animateTo(1); }
                @Override public void mouseExited(MouseEvent e)  { hover.animateTo(0); }
                @Override public void mouseClicked(MouseEvent e) { navigate.accept(target); }
            };
            addMouseListener(ma);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            float h = hover.value();
            RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setColor(Theme.mix(Theme.SURFACE, Theme.SURFACE_HI, h));
            g2.fill(r);
            g2.setPaint(new GradientPaint(0, 0, Theme.alpha(tone, (int) (22 + 30 * h)), 0, getHeight() * 0.7f, Theme.alpha(tone, 0)));
            g2.fill(r);
            g2.setColor(Theme.mix(Theme.BORDER, Theme.alpha(tone, 170), h));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(r);
            g2.dispose();
        }
    }
}
