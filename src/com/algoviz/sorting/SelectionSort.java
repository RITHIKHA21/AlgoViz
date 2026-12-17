package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Finds the minimum of the unsorted part and swaps it to the front. At most n-1 swaps. */
public class SelectionSort implements SortAlgorithm {

    @Override public String name() { return "Selection Sort"; }

    @Override public String markerName() { return "Current min"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Scans the unsorted part for its minimum and swaps it into place. "
                        + "Few swaps (at most n-1), but always n²/2 comparisons.")
                .fact("Best", "O(n²)").fact("Average", "O(n²)").fact("Worst", "O(n²)")
                .fact("Space", "O(1)").fact("Stable", "No")
                .code("for i = 0 to n-2",
                      "  min = i",
                      "  for j = i+1 to n-1",
                      "    if a[j] < a[min]: min = j",
                      "  swap(a[i], a[min])",
                      "  mark a[i] as sorted")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;

        for (int i = 0; i < n - 1; i++) {
            int min = i;
            s.add(pivot(min).at(1).say("Assume a[" + i + "] = " + a[i] + " is the minimum"));
            for (int j = i + 1; j < n; j++) {
                s.add(compare(min, j).at(3));
                if (a[j] < a[min]) {
                    min = j;
                    s.add(pivot(min).at(3).say("New minimum found: " + a[min]));
                }
            }
            if (min != i) {
                int t = a[i]; a[i] = a[min]; a[min] = t;
                s.add(swap(i, min).at(4));
            }
            s.add(sorted(i).at(5));
        }
        if (n > 0) s.add(sorted(n - 1).at(5));
        return s;
    }
}
