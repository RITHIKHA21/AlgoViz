package com.algoviz.core;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;

/**
 * Plays recorded steps like a video: play, pause, step forward/back, reset, speed.
 * Uses javax.swing.Timer, whose ticks fire on the EDT, so it is safe to repaint from them.
 */
public class PlaybackController {
    private final Timer timer;
    private final List<Runnable> listeners = new ArrayList<>();
    private StepView view;
    private int current = 0;

    public PlaybackController() {
        timer = new Timer(100, e -> stepForward());
    }

    public void setView(StepView v) {
        timer.stop();
        view = v;
        current = 0;
        if (view != null) view.showStep(0);
        fire();
    }

    public void play() {
        if (view != null && current < view.stepCount()) timer.start();
        fire();
    }

    public void pause() {
        timer.stop();
        fire();
    }

    public void togglePlay() {
        if (timer.isRunning()) pause(); else play();
    }

    public void stepForward() {
        if (view == null) return;
        if (current >= view.stepCount()) { pause(); return; }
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

    public void reset() {
        timer.stop();
        current = 0;
        if (view != null) view.showStep(0);
        fire();
    }

    public void setDelayMs(int ms) { timer.setDelay(ms); }

    public boolean isPlaying() { return timer.isRunning(); }

    public int current() { return current; }

    public int total() { return view == null ? 0 : view.stepCount(); }

    public void addChangeListener(Runnable r) { listeners.add(r); }

    private void fire() { listeners.forEach(Runnable::run); }
}
