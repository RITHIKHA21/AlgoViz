package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/** Quick sort with Lomuto partitioning (last element is the pivot). */
public class QuickSort implements SortAlgorithm {

    @Override public String name() { return "Quick Sort"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Picks a pivot, moves everything smaller to its left and larger to its right, which puts "
                        + "the pivot in its final place, then recurses on both sides. A reversed or sorted input "
                        + "is its worst case with a last-element pivot.")
                .fact("Best", "O(n log n)").fact("Average", "O(n log n)").fact("Worst", "O(n²)")
                .fact("Space", "O(log n)").fact("Stable", "No")
                .code("quickSort(lo, hi):",
                      "  if lo >= hi: return",
                      "  pivot = a[hi]; i = lo",
                      "  for j = lo to hi-1",
                      "    if a[j] < pivot",
                      "      swap(a[i], a[j]); i = i + 1",
                      "  swap(a[i], a[hi])   // pivot is now final",
                      "  quickSort(lo, i-1); quickSort(i+1, hi)")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        sort(a, 0, a.length - 1, s);
        return s;
    }

    private void sort(int[] a, int lo, int hi, List<SortStep> s) {
        if (lo > hi) return;
        if (lo == hi) { s.add(sorted(lo).at(1).say("A single element is already sorted")); return; }

        int pivot = a[hi];
        s.add(pivot(hi).at(2).say("Pivot = " + pivot));
        int i = lo;
        for (int j = lo; j < hi; j++) {
            s.add(compare(j, hi).at(4));
            if (a[j] < pivot) {
                if (i != j) {
                    int t = a[i]; a[i] = a[j]; a[j] = t;
                    s.add(swap(i, j).at(5).say(a[i] + " < pivot " + pivot + ", so move it to the left side"));
                }
                i++;
            }
        }
        if (i != hi) {
            int t = a[i]; a[i] = a[hi]; a[hi] = t;
            s.add(swap(i, hi).at(6).say("Put pivot " + pivot + " in its final position " + i));
        }
        s.add(sorted(i).at(6));
        sort(a, lo, i - 1, s);
        sort(a, i + 1, hi, s);
    }
}
