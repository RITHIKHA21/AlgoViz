package com.algoviz.core;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Optional "sound of sorting": plays a short sine tone whose pitch follows the value just touched.
 * Audio is written on a background daemon thread (never on the EDT). If tones arrive faster than they
 * can be played, old ones are dropped so the sound never lags behind the picture.
 */
public final class Sound {
    private static final float RATE = 44_100f;
    private static final BlockingQueue<double[]> queue = new ArrayBlockingQueue<>(2);
    private static volatile boolean enabled;
    private static Thread worker;

    private Sound() {}

    public static boolean isEnabled() { return enabled; }

    public static synchronized void setEnabled(boolean on) {
        enabled = on;
        if (on && worker == null) {
            worker = new Thread(Sound::loop, "algoviz-sound");
            worker.setDaemon(true);
            worker.start();
        }
    }

    /** Value 0..max mapped onto roughly 200-1100 Hz. */
    public static void tone(int value, int max, int durationMs) {
        if (!enabled) return;
        double freq = 200 + 900.0 * value / Math.max(1, max);
        if (!queue.offer(new double[]{freq, Math.max(15, Math.min(60, durationMs))})) {
            queue.poll();                  // drop the oldest, keep the newest
            queue.offer(new double[]{freq, durationMs});
        }
    }

    private static void loop() {
        try (SourceDataLine line = AudioSystem.getSourceDataLine(new AudioFormat(RATE, 16, 1, true, false))) {
            line.open(new AudioFormat(RATE, 16, 1, true, false), 4096);
            line.start();
            while (true) {
                double[] t = queue.take();
                int samples = (int) (RATE * t[1] / 1000);
                byte[] buf = new byte[samples * 2];
                for (int i = 0; i < samples; i++) {
                    double env = Math.min(1, Math.min(i, samples - i) / (RATE * 0.004));  // 4 ms fade: no clicks
                    short v = (short) (Math.sin(2 * Math.PI * t[0] * i / RATE) * 6000 * env);
                    buf[2 * i] = (byte) v;
                    buf[2 * i + 1] = (byte) (v >> 8);
                }
                line.write(buf, 0, buf.length);
            }
        } catch (Exception e) {
            enabled = false;               // no audio device: silently turn sound off
        }
    }
}
