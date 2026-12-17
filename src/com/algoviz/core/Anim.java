package com.algoviz.core;

import javax.swing.Timer;

/**
 * Tiny animation helpers. {@link Tween} eases a value from 0 to 1 and back again
 * (for example hover or selection), ticking on a javax.swing.Timer, so it is EDT-safe.
 */
public final class Anim {
    private Anim() {}

    /** Smooth deceleration: fast start, gentle stop. Feels responsive for UI feedback. */
    public static double easeOutCubic(double t) { double u = 1 - t; return 1 - u * u * u; }

    /** Slow, fast, slow: good for objects travelling between two positions (bar swaps, nodes). */
    public static double easeInOutCubic(double t) {
        return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2;
    }

    /** Animates a float in [0,1] toward a target, calling {@code onTick} (usually repaint) each frame. */
    public static final class Tween {
        private static final int FRAME_MS = 15;      // about 60 fps
        private final Timer timer;
        private final double durationMs;
        private double from, to, value;
        private long start;

        public Tween(int durationMs, Runnable onTick) {
            this.durationMs = durationMs;
            timer = new Timer(FRAME_MS, e -> {
                double t = Math.min(1.0, (System.nanoTime() - start) / 1e6 / this.durationMs);
                value = from + (to - from) * easeOutCubic(t);
                onTick.run();
                if (t >= 1.0) ((Timer) e.getSource()).stop();
            });
        }

        public void animateTo(double target) {
            if (target == to && (timer.isRunning() || value == target)) return;
            from = value;
            to = target;
            start = System.nanoTime();
            timer.restart();
        }

        public void jumpTo(double v) { timer.stop(); from = to = value = v; }

        public float value() { return (float) value; }
    }
}
