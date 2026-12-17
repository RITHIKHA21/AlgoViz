package com.algoviz.ui.components;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.function.IntConsumer;

/** Segmented control (like iOS): a pill track with a highlight that slides to the selected option. */
public class Segmented extends JComponent {
    private final String[] options;
    private final IntConsumer onChange;
    private int selected;
    private int hover = -1;
    private double fromX;                 // highlight slide animation
    private final Anim.Tween slide = new Anim.Tween(220, this::repaint);

    public Segmented(IntConsumer onChange, String... options) {
        this.options = options;
        this.onChange = onChange;
        setFont(Theme.uiBold(12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        slide.jumpTo(1);
        MouseAdapter m = new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { select(indexAt(e.getX())); }
            @Override public void mouseMoved(MouseEvent e)   { hover = indexAt(e.getX()); repaint(); }
            @Override public void mouseExited(MouseEvent e)  { hover = -1; repaint(); }
        };
        addMouseListener(m);
        addMouseMotionListener(m);
    }

    public int selected() { return selected; }

    public void select(int i) {
        if (i < 0 || i >= options.length || i == selected) return;
        fromX = xOf(selected);
        selected = i;
        slide.jumpTo(0);
        slide.animateTo(1);
        onChange.accept(i);
    }

    private double segW() { return (getWidth() - 8.0) / options.length; }
    private double xOf(int i) { return 4 + i * segW(); }
    private int indexAt(int x) { return (int) Math.max(0, Math.min(options.length - 1, (x - 4) / segW())); }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int widest = 0;
        for (String o : options) widest = Math.max(widest, fm.stringWidth(o));
        return new Dimension(options.length * (widest + 30) + 8, 36);
    }

    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        int h = getHeight();
        g2.setColor(Theme.SURFACE_HI);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), h, Theme.RADIUS, Theme.RADIUS));

        double x = fromX + (xOf(selected) - fromX) * slide.value();
        g2.setColor(Theme.SURFACE_HI2);
        g2.fill(new RoundRectangle2D.Double(x, 4, segW(), h - 8, Theme.RADIUS_SM, Theme.RADIUS_SM));
        g2.setColor(Theme.alpha(Theme.ACCENT, 90));
        g2.draw(new RoundRectangle2D.Double(x + 0.5, 4.5, segW() - 1, h - 9, Theme.RADIUS_SM, Theme.RADIUS_SM));

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < options.length; i++) {
            g2.setColor(i == selected ? Theme.ACCENT : i == hover ? Theme.TEXT : Theme.TEXT_MUTED);
            int tw = fm.stringWidth(options[i]);
            g2.drawString(options[i], (float) (xOf(i) + (segW() - tw) / 2), (h - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}
