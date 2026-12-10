package com.algoviz.sorting;

import java.util.List;

/**
 * Strategy interface: every sorting algorithm plugs into the UI the same way.
 * Contract: do NOT modify {@code input}; work on a copy and return the steps you took.
 */
public interface SortAlgorithm {
    String name();

    List<SortStep> steps(int[] input);
}
