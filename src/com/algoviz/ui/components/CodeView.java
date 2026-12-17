package com.algoviz.ui.components;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** Pseudocode listing with line numbers; the active line gets a tinted row that glides between lines. */
public class CodeView extends JComponent {
    private static final int LINE_H = 24;
    private String[] lines = new String[0];
    private int active = -1;
    private double fromY;
    private final Anim.Tween glide = new Anim.Tween(140, this::repaint);

    public CodeView() {
        setFont(Theme.mono(12.5f));
        glide.jumpTo(1);
    }

    public void setCode(String[] code) {
        lines = code == null ? new String[0] : code;
        active = -1;
        revalidate();
        repaint();
    }

    public void setActive(int line) {
        if (line == active) return;
        fromY = active < 0 ? line * LINE_H : active * LINE_H;
        active = line;
        glide.jumpTo(0);
        glide.animateTo(1);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = 0;
        for (String l : lines) w = Math.max(w, fm.stringWidth(l));
        return new Dimension(w + 44, Math.max(LINE_H, lines.length * LINE_H));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        if (active >= 0 && active < lines.length) {
            double y = fromY + (active * LINE_H - fromY) * glide.value();
            g2.setColor(Theme.alpha(Theme.ACCENT, 30));
            g2.fill(new RoundRectangle2D.Double(0, y, getWidth(), LINE_H, 8, 8));
            g2.setColor(Theme.alpha(Theme.ACCENT, 70));
            g2.draw(new RoundRectangle2D.Double(0.5, y + 0.5, getWidth() - 1, LINE_H - 1, 8, 8));
        }
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < lines.length; i++) {
            int baseline = i * LINE_H + (LINE_H - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(i == active ? Theme.ACCENT : Theme.TEXT_FAINT);
            g2.drawString(String.format("%2d", i + 1), 10, baseline);
            g2.setColor(i == active ? Theme.TEXT : Theme.TEXT_MUTED);
            g2.drawString(lines[i], 38, baseline);
        }
        g2.dispose();
    }
}
