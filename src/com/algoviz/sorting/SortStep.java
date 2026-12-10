package com.algoviz.sorting;

/**
 * One atomic event in a sorting run. Algorithms emit these; the panel replays them.
 * i, j = indices involved; value = new value (only for SET, used by merge sort etc.).
 */
public record SortStep(Type type, int i, int j, int value) {

    public enum Type { COMPARE, SWAP, SET, SORTED }

    public static SortStep compare(int i, int j) { return new SortStep(Type.COMPARE, i, j, 0); }
    public static SortStep swap(int i, int j)    { return new SortStep(Type.SWAP, i, j, 0); }
    public static SortStep set(int i, int value) { return new SortStep(Type.SET, i, -1, value); }
    public static SortStep sorted(int i)         { return new SortStep(Type.SORTED, i, -1, 0); }
}
