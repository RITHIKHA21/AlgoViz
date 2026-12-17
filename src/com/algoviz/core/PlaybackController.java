package com.algoviz.core;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

/**
 * Plays recorded steps like a video: play, pause, step forward/back, seek, reset, speed.
 * Uses javax.swing.Timer, whose ticks fire on the EDT, so it is safe to repaint from them.
 *
 * <p>Very high speeds: a Swing Timer cannot reliably tick faster than about every 10 ms, so below
 * that we keep a 10 ms tick and advance several steps per tick ("batching") instead.
 */
public class PlaybackController {
    private static final int MIN_TICK_MS = 10;

    private final Timer timer;
    private final List<Runnable> listeners = new ArrayList<>();
    private StepView view;
    private int current = 0;
    private int batch = 1;

    public PlaybackController() {
        timer = new Timer(100, e -> tick());
    }

    public void setView(StepView v) {
        timer.stop();
        view = v;
        current = 0;
        if (view != null) view.showStep(0);
        fire();
    }

    public void play() {
        if (view == null) return;
        if (current >= view.stepCount()) {            // pressing play at the end restarts
            current = 0;
            view.showStep(0);
        }
        if (view.stepCount() > 0) timer.start();
        fire();
    }

    public void pause() {
        timer.stop();
        fire();
    }

    public void togglePlay() {
        if (timer.isRunning()) pause(); else play();
    }

    private void tick() {
        if (view == null || current >= view.stepCount()) { pause(); return; }
        current = Math.min(view.stepCount(), current + batch);
        view.showStep(current);
        if (current >= view.stepCount()) timer.stop();
        fire();
    }

    public void stepForward() {
        if (view == null || current >= view.stepCount()) return;
        timer.stop();
        current++;
        view.showStep(current);
        fire();
    }

    public void stepBack() {
        if (view == null || current == 0) return;
        timer.stop();
        current--;
        view.showStep(current);
        fire();
    }

    /** Jump straight to step k (used by the timeline scrubber). */
    public void seek(int k) {
        if (view == null) return;
        k = Math.max(0, Math.min(view.stepCount(), k));
        if (k == current) return;
        current = k;
        view.showStep(current);
        fire();
    }

    public void reset() {
        timer.stop();
        current = 0;
        if (view != null) view.showStep(0);
        fire();
    }

    /** Milliseconds per step. Values below 10 ms are turned into several steps per 10 ms tick. */
    public void setDelayMs(double ms) {
        if (ms >= MIN_TICK_MS) {
            batch = 1;
            timer.setDelay((int) Math.round(ms));
        } else {
            batch = (int) Math.max(1, Math.round(MIN_TICK_MS / Math.max(0.1, ms)));
            timer.setDelay(MIN_TICK_MS);
        }
    }

    public int tickMs() { return timer.getDelay(); }

    public boolean isPlaying() { return timer.isRunning(); }

    public boolean isAtEnd() { return view != null && current >= view.stepCount(); }

    public int current() { return current; }

    public int total() { return view == null ? 0 : view.stepCount(); }

    public void addChangeListener(Runnable r) { listeners.add(r); }

    private void fire() { listeners.forEach(Runnable::run); }
}
