package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/**
 * Top-down merge sort. Merging writes values into place (SET steps) instead of swapping,
 * because the merged output comes from a temporary copy of both halves.
 */
public class MergeSort implements SortAlgorithm {

    @Override public String name() { return "Merge Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Divide and conquer: split the array in half, sort each half recursively, then merge "
                        + "the two sorted halves by repeatedly taking the smaller front element.")
                .fact("Best", "O(n log n)").fact("Average", "O(n log n)").fact("Worst", "O(n log n)")
                .fact("Space", "O(n)").fact("Stable", "Yes")
                .code("mergeSort(lo, hi):",
                      "  if lo >= hi: return",
                      "  mid = (lo + hi) / 2",
                      "  mergeSort(lo, mid); mergeSort(mid+1, hi)",
                      "  merge: while both halves have items",
                      "    a[k] = smaller of the two fronts",
                      "  copy the leftovers into a[k..hi]")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        sort(a, 0, a.length - 1, s, a.length);
        if (a.length == 1) s.add(sorted(0).at(1));
        return s;
    }

    private void sort(int[] a, int lo, int hi, List<SortStep> s, int n) {
        if (lo >= hi) return;
        int mid = (lo + hi) >>> 1;
        sort(a, lo, mid, s, n);
        sort(a, mid + 1, hi, s, n);
        merge(a, lo, mid, hi, s, lo == 0 && hi == n - 1);
    }

    private void merge(int[] a, int lo, int mid, int hi, List<SortStep> s, boolean last) {
        int[] left = java.util.Arrays.copyOfRange(a, lo, mid + 1);
        int[] right = java.util.Arrays.copyOfRange(a, mid + 1, hi + 1);
        int i = 0, j = 0, k = lo;

        while (i < left.length && j < right.length) {
            s.add(compare(k, mid + 1 + j).at(4)
                    .say("Compare left front " + left[i] + " with right front " + right[j]));
            int v = left[i] <= right[j] ? left[i++] : right[j++];   // <= keeps it stable
            write(a, k++, v, s, 5, last);
        }
        while (i < left.length) write(a, k++, left[i++], s, 6, last);
        while (j < right.length) write(a, k++, right[j++], s, 6, last);
    }

    private void write(int[] a, int k, int v, List<SortStep> s, int line, boolean last) {
        a[k] = v;
        s.add(set(k, v).at(line).say("Write " + v + " into position " + k));
        if (last) s.add(sorted(k).at(line));   // the final merge places values for good
    }
}
