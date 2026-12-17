package com.algoviz.ui.theme;

import javax.swing.Icon;
import java.awt.*;
import java.awt.geom.*;

/**
 * Vector icons drawn with Java2D, so there are no image files and they stay sharp on HiDPI screens.
 * Every glyph is designed on a 24 x 24 grid and scaled to the requested size.
 */
public final class Icons {
    private Icons() {}

    public enum Glyph {
        PLAY, PAUSE, STEP_FORWARD, STEP_BACK, RESET, SHUFFLE,
        HOME, BARS, GRID, TREE, RACE, INFO, LOGO, SPEED
    }

    /** A Swing {@link Icon} for use in labels and standard components. */
    public static Icon of(Glyph glyph, int size, Color color) {
        return new Icon() {
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = Theme.smooth(g.create());
                paint(g2, glyph, x, y, size, color);
                g2.dispose();
            }
            public int getIconWidth()  { return size; }
            public int getIconHeight() { return size; }
        };
    }

    /** Paint a glyph directly: custom components call this so the colour can animate. */
    public static void paint(Graphics2D g, Glyph glyph, double x, double y, double size, Color color) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.scale(size / 24.0, size / 24.0);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (glyph) {
            case PLAY -> g2.fill(roundTri(7, 4.5, 7, 19.5, 19.5, 12));
            case PAUSE -> {
                g2.fill(new RoundRectangle2D.Double(6, 4.5, 4, 15, 2, 2));
                g2.fill(new RoundRectangle2D.Double(14, 4.5, 4, 15, 2, 2));
            }
            case STEP_FORWARD -> {
                g2.fill(roundTri(5, 5.5, 5, 18.5, 15, 12));
                g2.fill(new RoundRectangle2D.Double(16, 5.5, 3, 13, 1.5, 1.5));
            }
            case STEP_BACK -> {
                g2.fill(roundTri(19, 5.5, 19, 18.5, 9, 12));
                g2.fill(new RoundRectangle2D.Double(5, 5.5, 3, 13, 1.5, 1.5));
            }
            case RESET -> {
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 110, 290, Arc2D.OPEN));
                g2.fill(roundTri(4.2, 3.2, 10.6, 5.2, 5.8, 10.0));
            }
            case SHUFFLE -> {
                Path2D p = new Path2D.Double();
                p.moveTo(3, 7);  p.lineTo(7, 7);  p.curveTo(12, 7, 12, 17, 17, 17); p.lineTo(20, 17);
                p.moveTo(3, 17); p.lineTo(7, 17); p.curveTo(12, 17, 12, 7, 17, 7);  p.lineTo(20, 7);
                g2.draw(p);
                g2.draw(polyline(17.5, 4, 20.5, 7, 17.5, 10));
                g2.draw(polyline(17.5, 14, 20.5, 17, 17.5, 20));
            }
            case HOME -> {
                g2.draw(polyline(3.5, 11, 12, 4, 20.5, 11));
                g2.draw(polyline(6, 9.5, 6, 20, 18, 20, 18, 9.5));
                g2.draw(new RoundRectangle2D.Double(10, 14, 4, 6, 1, 1));
            }
            case BARS -> {
                g2.fill(new RoundRectangle2D.Double(3.5, 13, 3.5, 7.5, 1.5, 1.5));
                g2.fill(new RoundRectangle2D.Double(8.5, 8, 3.5, 12.5, 1.5, 1.5));
                g2.fill(new RoundRectangle2D.Double(13.5, 10.5, 3.5, 10, 1.5, 1.5));
                g2.fill(new RoundRectangle2D.Double(18.5, 4, 3.5, 16.5, 1.5, 1.5));
            }
            case GRID -> {
                for (int r = 0; r < 3; r++)
                    for (int c = 0; c < 3; c++) {
                        Shape cell = new RoundRectangle2D.Double(3.5 + c * 6, 3.5 + r * 6, 5, 5, 1.6, 1.6);
                        if ((r == 0 && c == 0) || (r == 1 && c == 1) || (r == 2 && c == 2)) g2.fill(cell);
                        else g2.draw(shrink(cell));
                    }
            }
            case TREE -> {
                g2.draw(new Line2D.Double(12, 7, 6.5, 15));
                g2.draw(new Line2D.Double(12, 7, 17.5, 15));
                g2.fill(new Ellipse2D.Double(9, 3, 6, 6));
                g2.fill(new Ellipse2D.Double(3.5, 14, 6, 6));
                g2.fill(new Ellipse2D.Double(14.5, 14, 6, 6));
            }
            case RACE -> {
                g2.draw(new Line2D.Double(5, 3.5, 5, 21));
                Path2D flag = new Path2D.Double();
                flag.moveTo(5, 4.5); flag.curveTo(9, 2.5, 12, 7, 19, 5);
                flag.lineTo(19, 13); flag.curveTo(12, 15, 9, 10.5, 5, 12.5); flag.closePath();
                g2.draw(flag);
                g2.fill(new Rectangle2D.Double(5, 4.5, 7, 4));
            }
            case INFO -> {
                g2.draw(new Ellipse2D.Double(3, 3, 18, 18));
                g2.draw(new Line2D.Double(12, 11, 12, 16.5));
                g2.fill(new Ellipse2D.Double(10.8, 6.6, 2.4, 2.4));
            }
            case SPEED -> {
                g2.draw(new Arc2D.Double(3, 5, 18, 18, 0, 180, Arc2D.OPEN));
                g2.draw(new Line2D.Double(12, 14, 16.5, 9));
                g2.fill(new Ellipse2D.Double(10.5, 12.5, 3, 3));
            }
            case LOGO -> {
                // Four ascending bars inside a rounded square, with the tallest one "lit".
                g2.setStroke(new BasicStroke(1.6f));
                g2.draw(new RoundRectangle2D.Double(1.5, 1.5, 21, 21, 7, 7));
                double[] h = {6, 10, 8, 14};
                for (int i = 0; i < 4; i++) {
                    g2.setColor(i == 3 ? color : Theme.alpha(color, 120));
                    g2.fill(new RoundRectangle2D.Double(5.5 + i * 3.6, 19 - h[i], 2.6, h[i], 1.3, 1.3));
                }
            }
        }
        g2.dispose();
    }

    private static Shape roundTri(double x1, double y1, double x2, double y2, double x3, double y3) {
        Path2D p = new Path2D.Double();
        p.moveTo(x1, y1); p.lineTo(x2, y2); p.lineTo(x3, y3); p.closePath();
        // Stroke the outline with a round join, then merge it with the fill: soft corners without maths.
        Area a = new Area(p);
        a.add(new Area(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(p)));
        return a;
    }

    private static Path2D polyline(double... xy) {
        Path2D p = new Path2D.Double();
        p.moveTo(xy[0], xy[1]);
        for (int i = 2; i < xy.length; i += 2) p.lineTo(xy[i], xy[i + 1]);
        return p;
    }

    private static Shape shrink(Shape s) {
        Rectangle2D b = s.getBounds2D();
        return new RoundRectangle2D.Double(b.getX() + 0.75, b.getY() + 0.75, b.getWidth() - 1.5, b.getHeight() - 1.5, 1.4, 1.4);
    }
}
