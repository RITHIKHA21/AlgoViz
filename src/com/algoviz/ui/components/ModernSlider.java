package com.algoviz.ui.components;

import com.algoviz.ui.theme.Theme;

import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;

/**
 * JSlider with a thin rounded track, a teal "filled" portion and a round thumb.
 * Clicking anywhere on the track jumps straight there (the default UI only nudges by one block),
 * which is what you want for a timeline scrubber.
 */
public class ModernSlider extends JSlider {

    public ModernSlider(int min, int max, int value) {
        super(min, max, value);
        setOpaque(false);
        setFocusable(false);
        setUI(new UI(this));
        setPreferredSize(new Dimension(160, 24));
    }

    private static final class UI extends BasicSliderUI {
        private boolean dragging;

        UI(JSlider s) { super(s); }

        @Override protected Dimension getThumbSize() { return new Dimension(16, 16); }

        @Override public void paintFocus(Graphics g) { }

        @Override
        public void paintTrack(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            int cy = trackRect.y + trackRect.height / 2;
            int h = 4;
            g2.setColor(Theme.SURFACE_HI2);
            g2.fill(new RoundRectangle2D.Double(trackRect.x, cy - h / 2.0, trackRect.width, h, h, h));
            int filled = thumbRect.x + thumbRect.width / 2 - trackRect.x;
            g2.setColor(slider.isEnabled() ? Theme.ACCENT : Theme.TEXT_FAINT);
            g2.fill(new RoundRectangle2D.Double(trackRect.x, cy - h / 2.0, Math.max(0, filled), h, h, h));
            g2.dispose();
        }

        @Override
        public void paintThumb(Graphics g) {
            Graphics2D g2 = Theme.smooth(g.create());
            double d = 14, x = thumbRect.x + (thumbRect.width - d) / 2, y = thumbRect.y + (thumbRect.height - d) / 2;
            if (dragging) {
                g2.setColor(Theme.alpha(Theme.ACCENT, 60));
                g2.fill(new Ellipse2D.Double(x - 4, y - 4, d + 8, d + 8));
            }
            g2.setColor(Theme.TEXT);
            g2.fill(new Ellipse2D.Double(x, y, d, d));
            g2.setColor(Theme.ACCENT);
            g2.fill(new Ellipse2D.Double(x + 4, y + 4, d - 8, d - 8));
            g2.dispose();
        }

        @Override
        protected TrackListener createTrackListener(JSlider s) {
            return new TrackListener() {
                @Override public void mousePressed(MouseEvent e) {
                    dragging = true;
                    slider.setValue(valueForXPosition(e.getX()));   // jump-to-click
                    super.mousePressed(e);
                }
                @Override public void mouseReleased(MouseEvent e) {
                    dragging = false;
                    super.mouseReleased(e);
                    slider.repaint();
                }
            };
        }
    }
}
