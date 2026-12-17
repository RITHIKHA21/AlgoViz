package com.algoviz.ui.components;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * Pill-shaped text button with an optional leading icon and an animated hover state.
 * Extends JButton, so ActionListeners, mnemonics and keyboard focus work as usual;
 * only the painting is replaced.
 */
public class RoundedButton extends JButton {

    public enum Variant { PRIMARY, SECONDARY, GHOST }

    private final Variant variant;
    private Icons.Glyph glyph;
    private final Anim.Tween hover = new Anim.Tween(160, this::repaint);
    private boolean pressed;

    public RoundedButton(String text, Variant variant) { this(text, null, variant); }

    public RoundedButton(String text, Icons.Glyph glyph, Variant variant) {
        super(text);
        this.variant = variant;
        this.glyph = glyph;
        setFont(Theme.uiBold(13f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(9, glyph == null ? 18 : 14, 9, 18));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e)  { hover.animateTo(1); }
            @Override public void mouseExited(MouseEvent e)   { hover.animateTo(0); pressed = false; repaint(); }
            @Override public void mousePressed(MouseEvent e)  { pressed = true; repaint(); }
            @Override public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
        });
    }

    public void setGlyph(Icons.Glyph g) { glyph = g; repaint(); }

    /** Tighter horizontal padding, for rows with many buttons. */
    public RoundedButton compact() {
        setBorder(BorderFactory.createEmptyBorder(8, glyph == null ? 13 : 11, 8, 13));
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        Insets in = getInsets();
        int iconW = glyph == null ? 0 : 16 + Theme.GAP;
        return new Dimension(in.left + iconW + fm.stringWidth(getText()) + in.right,
                             in.top + fm.getHeight() + in.bottom);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        float h = hover.value();
        int w = getWidth(), ht = getHeight();
        RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, w - 1, ht - 1, ht, ht);

        Color fill, fg;
        switch (variant) {
            case PRIMARY -> {
                fill = Theme.mix(Theme.ACCENT, Theme.mix(Theme.ACCENT, Color.WHITE, 0.25f), h);
                fg = Theme.BG;
            }
            case SECONDARY -> {
                fill = Theme.mix(Theme.SURFACE_HI, Theme.SURFACE_HI2, h);
                fg = Theme.TEXT;
            }
            default -> {
                fill = Theme.alpha(Theme.SURFACE_HI2, Math.round(255 * h));
                fg = Theme.mix(Theme.TEXT_MUTED, Theme.TEXT, h);
            }
        }
        if (!isEnabled()) { fill = Theme.alpha(fill, 90); fg = Theme.TEXT_FAINT; }
        if (pressed) fill = fill.darker();

        if (variant == Variant.PRIMARY && h > 0 && isEnabled()) {      // soft glow on hover
            g2.setColor(Theme.alpha(Theme.ACCENT, Math.round(60 * h)));
            g2.setStroke(new BasicStroke(6f));
            g2.draw(shape);
        }
        g2.setColor(fill);
        g2.fill(shape);
        if (variant == Variant.SECONDARY) {
            g2.setColor(Theme.mix(Theme.BORDER, Theme.TEXT_FAINT, h));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }

        Insets in = getInsets();
        FontMetrics fm = g2.getFontMetrics(getFont());
        int x = in.left;
        if (glyph != null) {
            Icons.paint(g2, glyph, x, (ht - 16) / 2.0, 16, fg);
            x += 16 + Theme.GAP;
        }
        g2.setFont(getFont());
        g2.setColor(fg);
        g2.drawString(getText(), x, (ht - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
