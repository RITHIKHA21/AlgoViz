package com.algoviz.ui.views;

import com.algoviz.ui.components.Card;
import com.algoviz.ui.components.ModernScrollBarUI;
import com.algoviz.ui.components.PageHeader;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** About page: how the app works, the design patterns behind it, the tech, shortcuts and credits. */
public class AboutView extends JPanel {
    public static final String VERSION = "v1.0";

    public AboutView() {
        super(new BorderLayout());
        setBackground(Theme.BG);
        add(new PageHeader("About AlgoViz", "How it works, the ideas behind the code, and who built it."), BorderLayout.NORTH);

        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBorder(BorderFactory.createEmptyBorder(0, 32, 28, 32));

        col.add(section("How it works"));
        col.add(new Pipeline());
        col.add(Box.createVerticalStrut(22));

        JPanel two = new JPanel(new GridLayout(1, 2, 14, 0));
        two.setOpaque(false);
        two.add(listCard("Design patterns", Theme.VIOLET, new String[][]{
                {"Strategy", "algorithms are swappable objects"},
                {"Template Method", "Dijkstra, A*, Greedy override priority()"},
                {"Observer", "playback tells the views to redraw"},
                {"Record / Replay", "record steps once, replay at any speed"},
                {"Registry", "Sorts.all() and Paths.all() list them"}}));
        two.add(listCard("Built with", Theme.SKY, new String[][]{
                {"Java 21", "records, switch expressions"},
                {"Swing + Java2D", "every control is custom-painted"},
                {"javax.sound.sampled", "tones generated on the fly"},
                {"0 libraries", "just javac and the JDK"},
                {"Design tokens", "colours and fonts in one Theme class"}}));
        fixHeight(two);
        col.add(two);
        col.add(Box.createVerticalStrut(14));

        JPanel two2 = new JPanel(new GridLayout(1, 2, 14, 0));
        two2.setOpaque(false);
        two2.add(listCard("Keyboard", Theme.AMBER, new String[][]{
                {"Space", "play / pause"}, {"←  →", "step back / forward"}, {"R", "reset to step 0"},
                {"N", "new array (Sorting)"}, {"Ctrl + 1 … 6", "switch page"}}));
        two2.add(creditsCard());
        fixHeight(two2);
        col.add(two2);

        JPanel holder = new WidthTrackingPanel();
        holder.setOpaque(false);
        holder.add(col, BorderLayout.NORTH);
        JScrollPane sp = ModernScrollBarUI.scroll(holder);
        add(sp, BorderLayout.CENTER);
    }

    /** Lets the scroll pane force the page to the viewport's width, so only vertical scrolling happens. */
    private static final class WidthTrackingPanel extends JPanel implements Scrollable {
        WidthTrackingPanel() { super(new BorderLayout()); }
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static JComponent section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.display(18f));
        l.setForeground(Theme.TEXT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 10, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(l, BorderLayout.WEST);
        fixHeight(p);
        return p;
    }

    private static void fixHeight(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    private static Card listCard(String title, Color accent, String[][] rows) {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel head = Card.eyebrow(title);
        head.setForeground(accent);
        card.add(head, BorderLayout.NORTH);
        JPanel list = new JPanel(new GridBagLayout());
        list.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 0, 4, 14);
        for (int i = 0; i < rows.length; i++) {
            g.gridy = i;
            g.gridx = 0; g.weightx = 0; g.fill = GridBagConstraints.NONE;
            JLabel k = new JLabel(rows[i][0]);
            k.setFont(Theme.mono(12.5f).deriveFont(Font.BOLD));
            k.setForeground(Theme.TEXT);
            list.add(k, g);
            g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
            JLabel v = new JLabel(rows[i][1]);
            v.setFont(Theme.ui(12.5f));
            v.setForeground(Theme.TEXT_MUTED);
            list.add(v, g);
        }
        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private static Card creditsCard() {
        Card card = new Card(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        JLabel head = Card.eyebrow("Credits");
        head.setForeground(Theme.ACCENT);
        card.add(head, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        JLabel logo = new JLabel("AlgoViz  " + VERSION, Icons.of(Glyph.LOGO, 30, Theme.ACCENT), SwingConstants.LEFT);
        logo.setIconTextGap(12);
        logo.setFont(Theme.display(20f));
        logo.setForeground(Theme.TEXT);
        JLabel by = new JLabel("Built by Rithikha R  ·  Java mini project");
        by.setFont(Theme.uiBold(13.5f));
        by.setForeground(Theme.TEXT);
        JLabel src = new JLabel("github.com/RITHIKHA21/AlgoViz");
        src.setFont(Theme.mono(12.5f));
        src.setForeground(Theme.SKY);
        JLabel note = new JLabel("Pause, rewind and scrub through any run.");
        note.setFont(Theme.ui(12.5f));
        note.setForeground(Theme.TEXT_MUTED);
        for (JComponent c : new JComponent[]{logo, by, src, note}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            body.add(c);
            body.add(Box.createVerticalStrut(c == logo ? 12 : 6));
        }
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /** Record -> Replay -> Render: three stage cards joined by arrows, painted directly. */
    private static final class Pipeline extends JComponent {
        private static final String[][] STAGES = {
                {"1", "Record", "The algorithm runs once on a copy of the data and returns a list of small steps: compare, swap, visit, rotate."},
                {"2", "Replay", "PlaybackController walks that list on a Swing Timer. Seeking to step k rebuilds state from steps 0..k."},
                {"3", "Render", "A panel paints the state with Java2D and eases every change, so motion explains what changed."}};
        private static final Color[] COLORS = {Theme.ACCENT, Theme.AMBER, Theme.SKY};

        Pipeline() {
            setPreferredSize(new Dimension(900, 132));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 132));
            setAlignmentX(LEFT_ALIGNMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            int gap = 40, w = (getWidth() - 2 * gap) / 3, h = getHeight() - 2;
            for (int i = 0; i < 3; i++) {
                int x = i * (w + gap);
                Color c = COLORS[i];
                g2.setColor(Theme.SURFACE);
                g2.fill(new RoundRectangle2D.Double(x, 0, w, h, 16, 16));
                g2.setColor(Theme.BORDER);
                g2.draw(new RoundRectangle2D.Double(x + .5, .5, w - 1, h - 1, 16, 16));
                g2.setColor(c);
                g2.fill(new RoundRectangle2D.Double(x, 14, 3, 30, 3, 3));

                g2.setColor(Theme.alpha(c, 40));
                g2.fillOval(x + 16, 14, 30, 30);
                g2.setColor(c);
                g2.setFont(Theme.display(15f));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(STAGES[i][0], x + 31 - fm.stringWidth(STAGES[i][0]) / 2, 34);
                g2.setFont(Theme.display(17f));
                g2.setColor(Theme.TEXT);
                g2.drawString(STAGES[i][1], x + 56, 35);

                g2.setFont(Theme.ui(12.5f));
                g2.setColor(Theme.TEXT_MUTED);
                drawWrapped(g2, STAGES[i][2], x + 16, 66, w - 32);

                if (i < 2) {                                         // arrow to the next stage
                    int ax = x + w + 8, ay = h / 2, len = gap - 16;
                    g2.setColor(Theme.TEXT_FAINT);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(ax, ay, ax + len - 4, ay);
                    Path2D head = new Path2D.Double();
                    head.moveTo(ax + len, ay);
                    head.lineTo(ax + len - 8, ay - 5);
                    head.lineTo(ax + len - 8, ay + 5);
                    head.closePath();
                    g2.fill(head);
                }
            }
            g2.dispose();
        }

        private static void drawWrapped(Graphics2D g2, String text, int x, int y, int maxW) {
            FontMetrics fm = g2.getFontMetrics();
            StringBuilder line = new StringBuilder();
            for (String word : text.split(" ")) {
                String trial = line.isEmpty() ? word : line + " " + word;
                if (fm.stringWidth(trial) > maxW && !line.isEmpty()) {
                    g2.drawString(line.toString(), x, y);
                    y += fm.getHeight();
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(trial);
                }
            }
            if (!line.isEmpty()) g2.drawString(line.toString(), x, y);
        }
    }
}
