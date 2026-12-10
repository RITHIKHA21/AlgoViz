package com.algoviz.core;

/**
 * Anything that can display an algorithm "frozen" at step k.
 * Sorting, pathfinding and data-structure panels all implement this,
 * so one PlaybackController can drive every visualizer.
 */
public interface StepView {
    /** Total number of recorded steps. */
    int stepCount();

    /** Render the state after the first k steps have been applied (0 = initial state). */
    void showStep(int k);
}
