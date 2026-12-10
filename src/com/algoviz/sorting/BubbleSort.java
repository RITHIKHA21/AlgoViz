package com.algoviz.sorting;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Reference implementation: use this as the template for every other sort. */
public class BubbleSort implements SortAlgorithm {

    @Override
    public String name() { return "Bubble Sort"; }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;
        if (n == 0) return s;

        for (int pass = 0; pass < n - 1; pass++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - pass; j++) {
                s.add(compare(j, j + 1));
                if (a[j] > a[j + 1]) {
                    int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
                    s.add(swap(j, j + 1));
                    swapped = true;
                }
            }
            s.add(sorted(n - 1 - pass));
            if (!swapped) {                       // early exit: rest is already sorted
                for (int k = 0; k < n - 1 - pass; k++) s.add(sorted(k));
                return s;
            }
        }
        s.add(sorted(0));
        return s;
    }
}
