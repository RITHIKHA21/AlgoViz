package com.algoviz.sorting;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

/**
 * LSD radix sort, base 10. It never compares two elements: it distributes values into ten buckets by one
 * digit at a time (ones, tens, hundreds) and writes them back in bucket order.
 */
public class RadixSort implements SortAlgorithm {

    @Override public String name() { return "Radix Sort (LSD)"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("A non-comparison sort: groups numbers into 10 buckets by their ones digit, then tens, "
                        + "then hundreds. Each pass is stable, so earlier digits stay in order.")
                .fact("Best", "O(d·(n+k))").fact("Average", "O(d·(n+k))").fact("Worst", "O(d·(n+k))")
                .fact("Space", "O(n+k)").fact("Stable", "Yes")
                .code("for exp = 1, 10, 100 ... while max / exp > 0",
                      "  for each a[i]: bucket[(a[i] / exp) % 10].add(a[i])",
                      "  k = 0",
                      "  for b = 0 to 9: for v in bucket[b]",
                      "    a[k] = v; k = k + 1")
                .build();
    }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;
        int max = 0;
        for (int v : a) max = Math.max(max, v);

        for (int exp = 1; max / exp > 0; exp *= 10) {
            List<List<Integer>> buckets = new ArrayList<>();
            for (int b = 0; b < 10; b++) buckets.add(new ArrayList<>());
            String place = exp == 1 ? "ones" : exp == 10 ? "tens" : "hundreds";
            for (int i = 0; i < n; i++) {
                int d = (a[i] / exp) % 10;
                buckets.get(d).add(a[i]);
                s.add(compare(i, i).at(1).say("Read " + a[i] + ": " + place + " digit is " + d + ", so bucket " + d));
            }
            int k = 0;
            boolean lastPass = max / (exp * 10) == 0;
            for (int b = 0; b < 10; b++) {
                for (int v : buckets.get(b)) {
                    a[k] = v;
                    s.add(set(k, v).at(4).say("Write " + v + " back from bucket " + b));
                    if (lastPass) s.add(sorted(k).at(4));
                    k++;
                }
            }
        }
        return s;
    }
}
