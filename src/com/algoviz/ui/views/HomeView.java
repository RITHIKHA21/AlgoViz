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
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;
import java.util.function.Consumer;

/** Landing page: animated hero, an index of the four modules, and the keyboard shortcuts. */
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
        page.add(Box.createVerticalStrut(30));
        page.add(left(sectionTitle("Explore the lab")));
        page.add(Box.createVerticalStrut(12));

        // one index of the modules, rows divided by hairlines, instead of a grid of identical cards
        Card index = new Card(new GridLayout(4, 1, 0, 0)) {
            @Override protected void paintChildren(Graphics g) {
                super.paintChildren(g);
                g.setColor(Theme.BORDER);
                for (int i = 1; i < getComponentCount(); i++) {
                    Component c = getComponent(i);
                    g.fillRect(c.getX() + 16, c.getY(), c.getWidth() - 32, 1);
                }
            }
        };
        index.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        index.add(new ModuleRow(Glyph.BARS, Theme.ACCENT, "Sorting",
                "Bubble, insertion, selection, merge, quick, heap, shell and radix, with live pseudocode",
                "8 algorithms", "2", "sorting"));
        index.add(new ModuleRow(Glyph.GRID, Theme.SKY, "Pathfinding",
                "Draw walls and weights, then watch BFS, DFS, Dijkstra, A* and Greedy explore",
                "5 algorithms, 4 boards", "3", "path"));
        index.add(new ModuleRow(Glyph.TREE, Theme.VIOLET, "Data Structures",
                "Insert, delete and search in a BST, AVL tree, heap, linked list, stack and queue",
                "6 structures", "4", "ds"));
        index.add(new ModuleRow(Glyph.RACE, Theme.AMBER, "Race Mode",
                "Four sorts on one input, or two pathfinders on one board: who finishes first?",
                "side by side", "5", "race"));
        index.setPreferredSize(new Dimension(900, 4 * 76 + 12));
        page.add(left(index));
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
            JLabel spec = new JLabel("13 algorithms  ·  6 data structures  ·  play, step, scrub  ·  pure Java, no libraries");
            spec.setFont(Theme.ui(12.5f));
            spec.setForeground(Theme.TEXT_FAINT);

            for (JComponent c : new JComponent[]{title, sub, buttons, spec}) {
                c.setAlignmentX(LEFT_ALIGNMENT);
                c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));   // never clip
            }
            text.add(title);
            text.add(Box.createVerticalStrut(10));
            text.add(sub);
            text.add(Box.createVerticalStrut(20));
            text.add(buttons);
            text.add(Box.createVerticalStrut(18));
            text.add(spec);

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
            g2.setColor(Theme.BORDER);
            g2.draw(shape);
            g2.dispose();
        }
    }

    /** One clickable row of the module index: glyph, name, description, a count, the shortcut, a chevron. */
    private final class ModuleRow extends JPanel {
        private final Color tone;
        private final String key;
        private final Anim.Tween hover = new Anim.Tween(160, this::repaint);

        ModuleRow(Glyph glyph, Color tone, String title, String desc, String meta, String key, String target) {
            super(new BorderLayout(16, 0));
            this.tone = tone;
            this.key = key;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 118));      // right side is painted: count, key, chevron
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(meta);

            JComponent icon = new JComponent() {
                @Override public Dimension getPreferredSize() { return new Dimension(26, 26); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = Theme.smooth(g.create());
                    Icons.paint(g2, glyph, 0, (getHeight() - 24) / 2.0, 24, tone);
                    g2.dispose();
                }
            };
            JLabel t = new JLabel(title);
            t.setFont(Theme.display(18f));
            t.setForeground(Theme.TEXT);
            t.setPreferredSize(new Dimension(178, 24));
            JLabel d = new JLabel(desc);
            d.setFont(Theme.ui(13.5f));
            d.setForeground(Theme.TEXT_MUTED);
            d.setMinimumSize(new Dimension(0, 20));

            JPanel text = new JPanel(new BorderLayout(12, 0));
            text.setOpaque(false);
            text.add(t, BorderLayout.WEST);
            text.add(d, BorderLayout.CENTER);
            add(icon, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.animateTo(1); }
                @Override public void mouseExited(MouseEvent e)  { hover.animateTo(0); }
                @Override public void mouseClicked(MouseEvent e) { navigate.accept(target); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            float h = hover.value();
            int w = getWidth(), ht = getHeight();
            if (h > 0) {
                g2.setColor(Theme.alpha(Theme.SURFACE_HI, Math.round(255 * h)));
                g2.fill(new RoundRectangle2D.Double(0, 2, w, ht - 4, 12, 12));
            }
            // keyboard hint: Ctrl + N
            g2.setFont(Theme.mono(11.5f));
            FontMetrics fm = g2.getFontMetrics();
            String k = "Ctrl " + key;
            int kw = fm.stringWidth(k) + 14, kx = w - 46 - kw, ky = (ht - 22) / 2;
            g2.setColor(Theme.SURFACE_HI2);
            g2.draw(new RoundRectangle2D.Double(kx + 0.5, ky + 0.5, kw - 1, 21, 6, 6));
            g2.setColor(Theme.TEXT_FAINT);
            g2.drawString(k, kx + 7, ky + (22 - fm.getHeight()) / 2 + fm.getAscent());
            // chevron, nudged right on hover
            double cx = w - 26 + 4 * h, cy = ht / 2.0;
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Theme.mix(Theme.TEXT_FAINT, tone, h));
            Path2D chev = new Path2D.Double();
            chev.moveTo(cx - 3, cy - 6);
            chev.lineTo(cx + 3, cy);
            chev.lineTo(cx - 3, cy + 6);
            g2.draw(chev);
            g2.dispose();
        }
    }
}
