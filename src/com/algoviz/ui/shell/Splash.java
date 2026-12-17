package com.algoviz.ui.shell;

import com.algoviz.core.Anim;
import com.algoviz.ui.theme.Icons;
import com.algoviz.ui.theme.Icons.Glyph;
import com.algoviz.ui.theme.Theme;
import com.algoviz.ui.views.AboutView;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * A borderless launch window shown for about a second: logo, a row of bars growing in, and a progress line.
 * The main window is built while it is showing, then {@code onDone} reveals it.
 */
public class Splash extends JWindow {
    private static final int W = 520, H = 300, MS = 1100;
    private final long start = System.nanoTime();
    private final javax.swing.Timer timer;

    public Splash(Runnable onDone) {
        setSize(W, H);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 0));
        setContentPane(new JComponent() {
            @Override protected void paintComponent(Graphics g) { paintSplash((Graphics2D) g); }
        });
        timer = new javax.swing.Timer(15, e -> {
            repaint();
            if (progress() >= 1) {
                ((javax.swing.Timer) e.getSource()).stop();
                onDone.run();
                dispose();
            }
        });
    }

    public void begin() {
        setVisible(true);
        timer.start();
    }

    private double progress() { return Math.min(1, (System.nanoTime() - start) / 1e6 / MS); }

    private void paintSplash(Graphics2D g0) {
        Graphics2D g = Theme.smooth(g0.create());
        double p = progress();
        g.setColor(Theme.SURFACE);
        g.fill(new RoundRectangle2D.Double(0, 0, W, H, 22, 22));
        g.setColor(Theme.BORDER);
        g.draw(new RoundRectangle2D.Double(.5, .5, W - 1, H - 1, 22, 22));

        Icons.paint(g, Glyph.LOGO, 40, 40, 40, Theme.ACCENT);
        g.setFont(Theme.display(30f));
        g.setColor(Theme.TEXT);
        g.drawString("AlgoViz", 94, 70);
        g.setFont(Theme.ui(13f));
        g.setColor(Theme.TEXT_MUTED);
        g.drawString("Algorithm Lab  ·  " + AboutView.VERSION, 96, 92);

        // a sorted row of bars grows in from left to right, as if it were being drawn
        int bw = 30, gap = 10, baseY = 222, n = 8, x0 = (W - (n * (bw + gap) - gap)) / 2;
        for (int i = 0; i < n; i++) {
            double t = Anim.easeOutCubic(Math.max(0, Math.min(1, p * 1.7 - i * 0.09)));
            double h = (14 + (i + 1) * 11) * t;
            g.setColor(Theme.mix(Theme.BAR_TOP, Theme.ACCENT, i / (float) (n - 1)));
            g.fill(new RoundRectangle2D.Double(x0 + i * (bw + gap), baseY - h, bw, h, 6, 6));
        }

        g.setColor(Theme.SURFACE_HI2);
        g.fill(new RoundRectangle2D.Double(40, 252, W - 80, 4, 4, 4));
        g.setColor(Theme.ACCENT);
        g.fill(new RoundRectangle2D.Double(40, 252, (W - 80) * p, 4, 4, 4));
        g.setFont(Theme.ui(11.5f));
        g.setColor(Theme.TEXT_FAINT);
        g.drawString(p < 0.5 ? "Recording steps…" : p < 0.9 ? "Painting the canvas…" : "Ready", 40, 278);
        g.dispose();
    }
}
