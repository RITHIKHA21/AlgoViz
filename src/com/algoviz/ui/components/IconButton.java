package com.algoviz.ui.components;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;

/**
 * Circular icon-only button (transport controls). The {@code hero} variant is the big
 * teal play/pause button; the glyph can be swapped at runtime with {@link #setGlyph}.
 */
public class IconButton extends JButton {
    private Icons.Glyph glyph;
    private final int diameter;
    private final boolean hero;
    private final Anim.Tween hover = new Anim.Tween(160, this::repaint);
    private boolean pressed;

    public IconButton(Icons.Glyph glyph, String tooltip, int diameter, boolean hero) {
        this.glyph = glyph;
        this.diameter = diameter;
        this.hero = hero;
        setToolTipText(tooltip);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e)  { hover.animateTo(1); }
            @Override public void mouseExited(MouseEvent e)   { hover.animateTo(0); pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e)  { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    public void setGlyph(Icons.Glyph g) { glyph = g; repaint(); }

    @Override public Dimension getPreferredSize() { return new Dimension(diameter + 6, diameter + 6); }
    @Override public Dimension getMinimumSize()   { return getPreferredSize(); }
    @Override public Dimension getMaximumSize()   { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        float h = hover.value();
        double d = diameter * (pressed ? 0.94 : 1.0);
        double x = (getWidth() - d) / 2.0, y = (getHeight() - d) / 2.0;
        Ellipse2D circle = new Ellipse2D.Double(x, y, d, d);

        Color fg;
        if (hero) {
            g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(30 + 50 * h)));        // halo
            g2.fill(new Ellipse2D.Double(x - 3, y - 3, d + 6, d + 6));
            g2.setColor(Theme.mix(Theme.ACCENT, Theme.mix(Theme.ACCENT, Color.WHITE, 0.25f), h));
            g2.fill(circle);
            fg = Theme.BG;
        } else {
            g2.setColor(Theme.mix(Theme.SURFACE_HI, Theme.SURFACE_HI2, h));
            g2.fill(circle);
            g2.setColor(Theme.mix(Theme.BORDER, Theme.TEXT_FAINT, h));
            g2.draw(circle);
            fg = Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, h);
        }
        if (!isEnabled()) fg = Theme.TEXT_FAINT;

        double s = d * 0.46;
        Icons.paint(g2, glyph, x + (d - s) / 2, y + (d - s) / 2, s, fg);
        g2.dispose();
    }
}
