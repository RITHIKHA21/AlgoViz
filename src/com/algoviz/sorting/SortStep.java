package com.algoviz.sorting;

/**
 * One atomic event in a sorting run. Algorithms emit these; the panel replays them.
 *
 * @param i, j   indices involved
 * @param value  new value (only for SET, used by merge sort and radix sort)
 * @param line   pseudocode line that produced this step (-1 = none), for the highlight
 * @param note   optional custom narration; null means "describe it generically"
 */
public record SortStep(Type type, int i, int j, int value, int line, String note) {

    public enum Type { COMPARE, SWAP, SET, SORTED, PIVOT }

    public static SortStep compare(int i, int j) { return new SortStep(Type.COMPARE, i, j, 0, -1, null); }
    public static SortStep swap(int i, int j)    { return new SortStep(Type.SWAP, i, j, 0, -1, null); }
    public static SortStep set(int i, int value) { return new SortStep(Type.SET, i, -1, value, -1, null); }
    public static SortStep sorted(int i)         { return new SortStep(Type.SORTED, i, -1, 0, -1, null); }
    /** Marks a special index (quick sort pivot, selection sort's current minimum). */
    public static SortStep pivot(int i)          { return new SortStep(Type.PIVOT, i, -1, 0, -1, null); }

    /** Tag this step with the pseudocode line that produced it. */
    public SortStep at(int line) { return new SortStep(type, i, j, value, line, note); }

    /** Attach a custom narration sentence. */
    public SortStep say(String text) { return new SortStep(type, i, j, value, line, text); }
}
