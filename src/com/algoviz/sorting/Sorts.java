package com.algoviz.sorting;

import java.util.List;
import java.util.Random;

/** Registry of sorting algorithms and input generators shared by the Sorting and Race screens. */
public final class Sorts {
    private Sorts() {}

    /** Register new algorithms here; every screen picks them up automatically (Strategy pattern). */
    public static List<SortAlgorithm> all() {
        return List.of(new BubbleSort(), new InsertionSort(), new SelectionSort(), new MergeSort(),
                new QuickSort(), new HeapSort(), new ShellSort(), new RadixSort());
    }

    public enum Preset {
        RANDOM("Random"), NEARLY_SORTED("Nearly sorted"), REVERSED("Reversed"), FEW_UNIQUE("Few unique");

        public final String label;
        Preset(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public static final int MIN_VALUE = 5, MAX_VALUE = 100;

    public static int[] generate(Preset p, int n, Random rnd) {
        int[] a = new int[n];
        switch (p) {
            case RANDOM -> { for (int i = 0; i < n; i++) a[i] = MIN_VALUE + rnd.nextInt(MAX_VALUE - MIN_VALUE + 1); }
            case NEARLY_SORTED -> {
                for (int i = 0; i < n; i++) a[i] = scaled(i, n);
                for (int k = 0; k < Math.max(1, n / 15); k++) {          // a few local swaps
                    int i = rnd.nextInt(n), j = Math.min(n - 1, i + 1 + rnd.nextInt(3));
                    int t = a[i]; a[i] = a[j]; a[j] = t;
                }
            }
            case REVERSED -> { for (int i = 0; i < n; i++) a[i] = scaled(n - 1 - i, n); }
            case FEW_UNIQUE -> {
                int[] levels = {20, 45, 70, 95};
                for (int i = 0; i < n; i++) a[i] = levels[rnd.nextInt(levels.length)];
            }
        }
        return a;
    }

    /** Evenly spaced heights between MIN_VALUE and MAX_VALUE. */
    private static int scaled(int i, int n) {
        return n <= 1 ? MAX_VALUE : MIN_VALUE + (int) Math.round((double) i * (MAX_VALUE - MIN_VALUE) / (n - 1));
    }

    /**
     * Parse user input such as "5, 3 9,1". Returns the array, or throws IllegalArgumentException with a
     * message that is safe to show the user.
     */
    public static int[] parse(String text, int maxCount) {
        String t = text == null ? "" : text.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Type some numbers first, e.g. 5, 3, 9, 1");
        String[] parts = t.split("[,\\s]+");
        if (parts.length > maxCount) throw new IllegalArgumentException("At most " + maxCount + " numbers, please");
        int[] a = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                a[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("\"" + parts[i] + "\" is not a whole number");
            }
            if (a[i] < 1 || a[i] > 999) throw new IllegalArgumentException("Use numbers from 1 to 999");
        }
        return a;
    }
}
