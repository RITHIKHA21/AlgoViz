package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * Small floating message at the bottom of the window ("Maze generated", "No path found").
 * Lives on the frame's layered pane, fades in, waits, fades out, then removes itself.
 */
public final class Toast extends JComponent {
    private final String text;
    private final Color tone;
    private float alpha = 0f;

    private Toast(String text, Color tone) {
        this.text = text;
        this.tone = tone;
        setFont(Theme.uiBold(13f));
    }

    public static void show(JComponent anchor, String text, Color tone) {
        JRootPane rp = SwingUtilities.getRootPane(anchor);
        if (rp == null) return;
        JLayeredPane lp = rp.getLayeredPane();
        for (Component c : lp.getComponentsInLayer(JLayeredPane.POPUP_LAYER))   // one toast at a time
            if (c instanceof Toast) lp.remove(c);

        Toast t = new Toast(text, tone);
        Dimension d = t.getPreferredSize();
        Point origin = SwingUtilities.convertPoint(anchor, 0, 0, lp);
        int x = origin.x + (anchor.getWidth() - d.width) / 2;
        int y = origin.y + anchor.getHeight() - d.height - 24;
        t.setBounds(x, y, d.width, d.height);
        lp.add(t, JLayeredPane.POPUP_LAYER);

        long start = System.nanoTime();
        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            double ms = (System.nanoTime() - start) / 1e6;
            t.alpha = (float) (ms < 180 ? ms / 180 : ms < 2000 ? 1 : Math.max(0, 1 - (ms - 2000) / 300));
            t.repaint();
            if (ms > 2300) {
                ((Timer) e.getSource()).stop();
                lp.remove(t);
                lp.repaint(x, y, d.width, d.height);
            }
        });
        timer.start();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(text) + 52, 40);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Theme.smooth(g.create());
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        int w = getWidth(), h = getHeight();
        g2.setColor(Theme.SURFACE_HI2);
        g2.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));
        g2.setColor(Theme.alpha(tone, 140));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, h, h));
        g2.setColor(tone);
        g2.fill(new Ellipse2D.Double(18, h / 2.0 - 4, 8, 8));
        g2.setFont(getFont());
        g2.setColor(Theme.TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, 34, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
