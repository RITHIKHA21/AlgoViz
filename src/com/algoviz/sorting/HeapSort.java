package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Builds a max-heap in place, then repeatedly swaps the root (the maximum) to the end. */
public class HeapSort implements SortAlgorithm {

    @Override public String name() { return "Heap Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Treats the array as a binary tree (children of i are 2i+1 and 2i+2). Builds a "
                        + "max-heap, then swaps the maximum to the end and repairs the heap, n times.")
                .fact("Best", "O(n log n)").fact("Average", "O(n log n)").fact("Worst", "O(n log n)")
                .fact("Space", "O(1)").fact("Stable", "No")
                .code("for i = n/2-1 down to 0: siftDown(i, n)   // build max-heap",
                      "for end = n-1 down to 1",
                      "  swap(a[0], a[end]); mark a[end] sorted",
                      "  siftDown(0, end)",
                      "siftDown(i, size): find largest of i and its children",
                      "  if largest != i: swap and continue from largest")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;
        if (n == 0) return s;

        for (int i = n / 2 - 1; i >= 0; i--) siftDown(a, i, n, s);
        for (int end = n - 1; end > 0; end--) {
            exch(a, 0, end);
            s.add(swap(0, end).at(2).say("Move the maximum " + a[end] + " to position " + end));
            s.add(sorted(end).at(2));
            siftDown(a, 0, end, s);
        }
        s.add(sorted(0).at(2));
        return s;
    }

    private void siftDown(int[] a, int i, int size, List<SortStep> s) {
        while (true) {
            int l = 2 * i + 1, r = l + 1, largest = i;
            if (l < size) {
                s.add(compare(largest, l).at(4));
                if (a[l] > a[largest]) largest = l;
            }
            if (r < size) {
                s.add(compare(largest, r).at(4));
                if (a[r] > a[largest]) largest = r;
            }
            if (largest == i) return;
            exch(a, i, largest);
            s.add(swap(i, largest).at(5));
            i = largest;
        }
    }

    private static void exch(int[] a, int i, int j) { int t = a[i]; a[i] = a[j]; a[j] = t; }
}
