package com.algoviz.ui.components;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.Consumer;

/** On/off switch with a label; the knob slides with an eased animation. */
public class Toggle extends JComponent {
    private final String label;
    private final Consumer<Boolean> onChange;
    private boolean on;
    private final Anim.Tween knob = new Anim.Tween(180, this::repaint);

    public Toggle(String label, boolean initial, Consumer<Boolean> onChange) {
        this.label = label;
        this.on = initial;
        this.onChange = onChange;
        knob.jumpTo(initial ? 1 : 0);
        setFont(Theme.ui(13f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { setOn(!on); }
        });
    }

    public void setOn(boolean v) {
        if (v == on) return;
        on = v;
        knob.animateTo(on ? 1 : 0);
        onChange.accept(on);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(getFontMetrics(getFont()).stringWidth(label) + 52, 36);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        float t = knob.value();
        int h = getHeight();
        double tw = 36, th = 20, ty = (h - th) / 2;
        g2.setColor(Theme.mix(Theme.SURFACE_HI2, Theme.ACCENT_DIM, t));
        g2.fill(new RoundRectangle2D.Double(0, ty, tw, th, th, th));
        double kx = 2 + (tw - th) * t;
        g2.setColor(Theme.mix(Theme.TEXT_MUTED, Theme.ACCENT, t));
        g2.fill(new Ellipse2D.Double(kx, ty + 2, th - 4, th - 4));
        g2.setFont(getFont());
        g2.setColor(Theme.TEXT_MUTED);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, (int) tw + 10, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
