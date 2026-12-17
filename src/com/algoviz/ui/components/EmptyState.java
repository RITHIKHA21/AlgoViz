package com.algoviz.ui.components;

import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;

/** Centred icon, title and hint: used for screens that are not built yet and for "nothing here" states. */
public class EmptyState extends JPanel {
    public EmptyState(Icons.Glyph glyph, String title, String hint) {
        super(new GridBagLayout());
        setOpaque(false);

        JComponent badge = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(88, 88); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Theme.smooth(g.create());
                g2.setColor(Theme.alpha(Theme.ACCENT, 28));
                g2.fill(new Ellipse2D.Double(0, 0, 88, 88));
                g2.setColor(Theme.alpha(Theme.ACCENT, 60));
                g2.draw(new Ellipse2D.Double(0.5, 0.5, 87, 87));
                Icons.paint(g2, glyph, 26, 26, 36, Theme.ACCENT);
                g2.dispose();
            }
        };

        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(Theme.display(22f));
        t.setForeground(Theme.TEXT);
        JLabel h = new JLabel("<html><div style='text-align:center;width:340px'>" + hint + "</div></html>",
                SwingConstants.CENTER);
        h.setFont(Theme.ui(14f));
        h.setForeground(Theme.TEXT_MUTED);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.insets = new Insets(0, 0, 18, 0);
        add(badge, c);
        c.insets = new Insets(0, 0, 8, 0);
        add(t, c);
        add(h, c);
    }
}
