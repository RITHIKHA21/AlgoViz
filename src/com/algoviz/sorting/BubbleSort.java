package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Repeatedly swaps adjacent out-of-order pairs; the largest value "bubbles" to the end each pass. */
public class BubbleSort implements SortAlgorithm {

    @Override public String name() { return "Bubble Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Repeatedly swaps adjacent pairs that are out of order. After each pass the largest "
                        + "remaining value has bubbled to the end.")
                .fact("Best", "O(n)").fact("Average", "O(n²)").fact("Worst", "O(n²)")
                .fact("Space", "O(1)").fact("Stable", "Yes")
                .code("for pass = 0 to n-2",
                      "  for j = 0 to n-2-pass",
                      "    if a[j] > a[j+1]",
                      "      swap(a[j], a[j+1])",
                      "  mark a[n-1-pass] as sorted",
                      "  if no swaps this pass: stop")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;
        if (n == 0) return s;

        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - pass; j++) {
                s.add(compare(j, j + 1).at(2));
                if (a[j] > a[j + 1]) {
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    s.add(swap(j, j + 1).at(3));
                    swapped = true;
                }
            }
            s.add(sorted(n - 1 - pass).at(4));
            if (!swapped) {                       // early exit: the rest is already sorted
                for (int k = 0; k < n - 1 - pass; k++)
                    s.add(sorted(k).at(5).say("No swaps in this pass, so everything left is already sorted"));
                return s;
            }
        }
        s.add(sorted(0).at(4));
        return s;
    }
}
