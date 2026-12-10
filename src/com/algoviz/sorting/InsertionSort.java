package com.algoviz.sorting;

import java.util.ArrayList;
import java.util.List;

import static com.algoviz.sorting.SortStep.*;

public class InsertionSort implements SortAlgorithm {

    @Override
    public String name() { return "Insertion Sort"; }

    @Override
    public List<SortStep> steps(int[] input) {
        int[] a = input.clone();
        List<SortStep> s = new ArrayList<>();
        int n = a.length;

        // TODO(you): implement insertion sort, recording steps as you go.
        //
        // Available helpers (see SortStep):
        //   s.add(compare(i, j));   -> highlights two bars being compared (yellow)
        //   s.add(swap(i, j));      -> swaps two bars (red)        -- remember to also swap in `a`
        //   s.add(set(i, value));   -> overwrites one bar (red)    -- remember to also set a[i]
        //   s.add(sorted(i));       -> paints a bar green
        //
        // Design choice: shift elements with swap() (looks like the key "sinking"),
        // or hold the key aside and shift with set() (closer to the textbook version)?
        //
        // At the end, mark every index sorted so the whole array turns green.

        return s;
    }
}
