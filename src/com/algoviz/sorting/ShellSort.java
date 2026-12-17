package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Insertion sort over shrinking gaps (n/2, n/4, ..., 1): moves far-away values early. */
public class ShellSort implements SortAlgorithm {

    @Override public String name() { return "Shell Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("A generalised insertion sort: first sorts elements far apart (gap n/2), then closer "
                        + "and closer, until a final gap-1 pass, which finds the array almost sorted.")
                .fact("Best", "O(n log n)").fact("Average", "≈ O(n^1.5)").fact("Worst", "O(n²)")
                .fact("Space", "O(1)").fact("Stable", "No")
                .code("gap = n / 2",
                      "while gap > 0",
                      "  for i = gap to n-1",
                      "    j = i",
                      "    while j >= gap and a[j-gap] > a[j]",
                      "      swap(a[j-gap], a[j]); j = j - gap",
                      "  gap = gap / 2")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;

        for (int gap = n / 2; gap > 0; gap /= 2) {
            for (int i = gap; i < n; i++) {
                int j = i;
                while (j >= gap) {
                    s.add(compare(j - gap, j).at(4).say("Gap " + gap + ": compare " + a[j - gap] + " and " + a[j]));
                    if (a[j - gap] <= a[j]) break;
                    int t = a[j]; a[j] = a[j - gap]; a[j - gap] = t;
                    s.add(swap(j - gap, j).at(5));
                    j -= gap;
                }
            }
        }
        for (int k = 0; k < n; k++) s.add(sorted(k).at(6));
        return s;
    }
}
