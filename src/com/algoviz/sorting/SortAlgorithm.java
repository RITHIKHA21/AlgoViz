package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.List;

/**
 * Strategy interface: every sorting algorithm plugs into the UI the same way.
 * Contract: do NOT modify {@code input}; work on a copy and return the steps you took.
 */
public interface SortAlgorithm {
    String name();

    List<SortStep> steps(int[] input);

    /** Summary, complexities and pseudocode for the info panel. */
    default AlgoInfo info() { return AlgoInfo.EMPTY; }

    /** What the violet PIVOT marker means for this algorithm (legend + narration). */
    default String markerName() { return "Pivot"; }
}
