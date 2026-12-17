package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Grows a sorted prefix: each new element sinks left until it meets a smaller one. */
public class InsertionSort implements SortAlgorithm {

    @Override public String name() { return "Insertion Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Builds a sorted prefix one element at a time. Each new element sinks left past "
                        + "every larger neighbour, like sorting playing cards in your hand.")
                .fact("Best", "O(n)").fact("Average", "O(n²)").fact("Worst", "O(n²)")
                .fact("Space", "O(1)").fact("Stable", "Yes")
                .code("for i = 1 to n-1",
                      "  j = i",
                      "  while j > 0 and a[j-1] > a[j]",
                      "    swap(a[j-1], a[j])",
                      "    j = j - 1",
                      "all elements are now sorted")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;

        for (int i = 1; i < n; i++) {
            int j = i;
            while (j > 0) {
                s.add(compare(j - 1, j).at(2));
                if (a[j - 1] <= a[j]) break;          // found its place: stop sinking
                int t = a[j]; a[j] = a[j - 1]; a[j - 1] = t;
                s.add(swap(j - 1, j).at(3));
                j--;
            }
        }
        for (int k = 0; k < n; k++) s.add(sorted(k).at(5));
        return s;
    }
}
