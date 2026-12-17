package com.algoviz.ui.shell;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Left navigation rail: brand at the top, one {@link NavItem} per screen, version footer.
 * It knows nothing about the screens themselves; it only reports the selected id.
 */
public class Sidebar extends JPanel {
    public static final int WIDTH = 232;

    private final Map<String, NavItem> items = new LinkedHashMap<>();
    private final JPanel list = new JPanel();
    private final Consumer<String> onSelect;
    private String selected;

    public Sidebar(Consumer<String> onSelect) {
        super(new BorderLayout());
        this.onSelect = onSelect;
        setBackground(Theme.SURFACE);
        setPreferredSize(new Dimension(WIDTH, 0));
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        add(brand(), BorderLayout.NORTH);
        add(list, BorderLayout.CENTER);
        add(footer(), BorderLayout.SOUTH);
    }

    public void addSection(String title) {
        JLabel l = new JLabel(title.toUpperCase());
        l.setFont(Theme.uiBold(10.5f));
        l.setForeground(Theme.TEXT_FAINT);
        l.setBorder(BorderFactory.createEmptyBorder(14, 12, 6, 0));
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Short.MAX_VALUE, l.getPreferredSize().height));  // stretch, don't clip
        list.add(l);
    }

    public void addItem(String id, String label, Icons.Glyph glyph, String shortcut) {
        NavItem item = new NavItem(id, label, glyph, shortcut);
        if (shortcut != null) item.setToolTipText(label + "   (Ctrl+" + shortcut + ")");
        items.put(id, item);
        list.add(item);
        list.add(Box.createVerticalStrut(2));
    }

    public void select(String id) {
        if (id.equals(selected) || !items.containsKey(id)) return;
        if (selected != null) items.get(selected).setSelected(false);
        selected = id;
        items.get(id).setSelected(true);
        onSelect.accept(id);
    }

    public java.util.List<String> ids() { return java.util.List.copyOf(items.keySet()); }

    private JComponent brand() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 22, 14, 16));
        p.add(new JLabel(Icons.of(Icons.Glyph.LOGO, 34, Theme.ACCENT)), BorderLayout.WEST);

        JLabel name = new JLabel("AlgoViz");
        name.setFont(Theme.display(22f));
        name.setForeground(Theme.TEXT);
        JLabel tag = new JLabel("Algorithm Lab");
        tag.setFont(Theme.ui(12f));
        tag.setForeground(Theme.TEXT_MUTED);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(name);
        text.add(tag);
        p.add(text, BorderLayout.CENTER);
        return p;
    }

    private JComponent footer() {
        JLabel l = new JLabel(com.algoviz.ui.views.AboutView.VERSION + "  ·  Pure Java Swing");
        l.setFont(Theme.ui(11f));
        l.setForeground(Theme.TEXT_FAINT);
        l.setBorder(BorderFactory.createEmptyBorder(12, 24, 18, 12));
        return l;
    }

    /** One navigation row. Paints its own hover and selected states with an eased transition. */
    private final class NavItem extends JComponent {
        private final String id, label, shortcut;
        private final Icons.Glyph glyph;
        private final Anim.Tween hover = new Anim.Tween(150, this::repaint);
        private final Anim.Tween active = new Anim.Tween(220, this::repaint);

        NavItem(String id, String label, Icons.Glyph glyph, String shortcut) {
            this.id = id;
            this.label = label;
            this.glyph = glyph;
            this.shortcut = shortcut;
            setAlignmentX(LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(Theme.ui(14f));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover.animateTo(1); }
                @Override public void mouseExited(MouseEvent e)  { hover.animateTo(0); }
                @Override public void mouseClicked(MouseEvent e) { select(NavItem.this.id); }
            });
        }

        void setSelected(boolean on) { active.animateTo(on ? 1 : 0); }

        // BoxLayout reads all three sizes. A bare JComponent reports a meaningless minimum,
        // which made the rows collapse to a negative width, so pin all three explicitly.
        @Override public Dimension getPreferredSize() { return new Dimension(WIDTH - 24, 42); }
        @Override public Dimension getMinimumSize()   { return new Dimension(0, 42); }
        @Override public Dimension getMaximumSize()   { return new Dimension(Short.MAX_VALUE, 42); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            float h = hover.value(), a = active.value();
            int w = getWidth(), ht = getHeight();

            float bg = Math.max(h * 0.6f, a);
            if (bg > 0) {
                g2.setColor(Theme.alpha(Theme.SURFACE_HI2, Math.round(255 * bg)));
                g2.fill(new RoundRectangle2D.Double(0, 0, w, ht, Theme.RADIUS, Theme.RADIUS));
            }
            if (a > 0) {    // the current page gets a faint accent tint and outline over the whole pill
                g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(22 * a)));
                g2.fill(new RoundRectangle2D.Double(0, 0, w, ht, Theme.RADIUS, Theme.RADIUS));
                g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(60 * a)));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, ht - 1, Theme.RADIUS, Theme.RADIUS));
            }

            Color fg = Theme.mix(Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, h), Theme.TEXT, a);
            Icons.paint(g2, glyph, 14, (ht - 18) / 2.0, 18, Theme.mix(fg, Theme.ACCENT, a));

            g2.setFont(a > 0.5f ? Theme.uiBold(14f) : getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(fg);
            g2.drawString(label, 44, (ht - fm.getHeight()) / 2 + fm.getAscent());

            if (shortcut != null) {
                g2.setFont(Theme.mono(11f));
                fm = g2.getFontMetrics();
                int sw = fm.stringWidth(shortcut) + 10;
                int sx = w - sw - 10, sy = (ht - 18) / 2;
                g2.setColor(Theme.alpha(Theme.TEXT_FAINT, Math.round(60 + 120 * Math.max(h, a))));
                g2.draw(new RoundRectangle2D.Double(sx, sy, sw, 18, 6, 6));
                g2.drawString(shortcut, sx + 5, sy + (18 - fm.getHeight()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }
}
