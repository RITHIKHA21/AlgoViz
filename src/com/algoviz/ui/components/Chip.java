package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/** Small pill with a coloured dot: used for legends ("● Compare") and tags ("O(n log n)"). */
public class Chip extends JComponent {
    private String text;
    private final Color dot;

    public Chip(String text, Color dot) {
        this.text = text;
        this.dot = dot;
        setFont(Theme.ui(12f));
        setForeground(Theme.TEXT);
    }

    public void setText(String t) { text = t; revalidate(); repaint(); }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int dotW = dot == null ? 0 : 14;
        return new Dimension(12 + dotW + fm.stringWidth(text) + 12, fm.getHeight() + 10);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int h = getHeight();
        g2.setColor(Theme.SURFACE_HI);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), h, h, h));
        int x = 12;
        if (dot != null) {
            g2.setColor(dot);
            g2.fill(new Ellipse2D.Double(x, h / 2.0 - 4, 8, 8));
            x += 14;
        }
        FontMetrics fm = g2.getFontMetrics(getFont());
        g2.setFont(getFont());
        g2.setColor(getForeground());
        g2.drawString(text, x, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
