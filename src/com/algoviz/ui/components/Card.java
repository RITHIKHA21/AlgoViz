package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Rounded surface with a hairline border: the basic container for grouped content. */
public class Card extends JPanel {
    private Color fill = Theme.SURFACE;
    private Color stroke = Theme.BORDER;

    public Card(LayoutManager layout) {
        super(layout);
        setOpaque(false);                 // we paint our own rounded background
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    public Card() { this(new BorderLayout()); }

    public Card colors(Color fill, Color stroke) { this.fill = fill; this.stroke = stroke; repaint(); return this; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1,
                Theme.RADIUS_LG, Theme.RADIUS_LG);
        g2.setColor(fill);
        g2.fill(r);
        g2.setColor(stroke);
        g2.draw(r);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Small uppercase heading used at the top of cards ("PSEUDOCODE", "STATS"). */
    public static JLabel eyebrow(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(Theme.uiBold(11f));
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }
}
