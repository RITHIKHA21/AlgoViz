package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** Rounded text field with a placeholder and a teal focus ring. */
public class TextInput extends JTextField {
    private final String placeholder;
    private boolean error;

    public TextInput(String placeholder, int columns) {
        super(columns);
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Theme.ui(13f));
        setForeground(Theme.TEXT);
        setCaretColor(Theme.ACCENT);
        setSelectionColor(Theme.ACCENT_DIM);
        setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e)   { repaint(); }
        });
    }

    /** Red ring until the next edit; used to flag invalid input. */
    public void flagError() {
        error = true;
        repaint();
        Timer t = new Timer(1600, e -> { error = false; repaint(); });
        t.setRepeats(false);
        t.start();
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, 36);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        RoundRectangle2D r = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, Theme.RADIUS, Theme.RADIUS);
        g2.setColor(Theme.SURFACE_HI);
        g2.fill(r);
        g2.setColor(error ? Theme.CORAL : isFocusOwner() ? Theme.ACCENT_DIM : Theme.BORDER);
        g2.setStroke(new BasicStroke(error || isFocusOwner() ? 1.5f : 1f));
        g2.draw(r);
        if (getText().isEmpty() && !isFocusOwner()) {
            g2.setFont(getFont());
            g2.setColor(Theme.TEXT_FAINT);
            FontMetrics fm = g2.getFontMetrics();
            Insets in = getInsets();
            g2.drawString(placeholder, in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
