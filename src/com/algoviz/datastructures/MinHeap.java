package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;
import com.algoviz.datastructures.DsStep.Tone;

import java.util.ArrayList;
import java.util.List;

/**
 * Array-backed binary min-heap. For index i: parent (i-1)/2, children 2i+1 and 2i+2.
 * Drawn as a tree AND as the array underneath, so you can see they are the same thing.
 */
public class MinHeap implements DataStructure {
    private final List<Integer> vals = new ArrayList<>();
    private final List<Integer> ids = new ArrayList<>();       // ids travel with their values when swapped
    private int nextId;

    @Override public String name() { return "Min-Heap"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("A complete binary tree stored in an array where every parent is <= its children, so "
                        + "the minimum is always at index 0. The basis of priority queues and heap sort.")
                .fact("Peek min", "O(1)").fact("Insert", "O(log n)").fact("Extract", "O(log n)")
                .fact("Build", "O(n)").fact("Space", "O(n)").build();
    }

    @Override
    public List<Op> ops() {
        return List.of(new Op("insert", "Insert", true, false, false),
                new Op("extract", "Extract min", false, false, false),
                new Op("peek", "Peek", false, false, true));
    }

    @Override public int size() { return vals.size(); }
    @Override public int capacity() { return 31; }
    @Override public String statName() { return "Min"; }
    @Override public String statValue() { return vals.isEmpty() ? "-" : String.valueOf(vals.get(0)); }
    @Override public void clear() { vals.clear(); ids.clear(); }

    @Override
    public DsSnapshot snapshot() {
        int n = vals.size();
        List<DsSnapshot.Node> nodes = new ArrayList<>();
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            int l = 2 * i + 1, r = l + 1;
            nodes.add(new DsSnapshot.Node(ids.get(i), vals.get(i), l < n ? ids.get(l) : -1, r < n ? ids.get(r) : -1));
            arr[i] = vals.get(i);
        }
        return new DsSnapshot(DsSnapshot.Layout.HEAP, nodes, n == 0 ? -1 : ids.get(0), arr);
    }

    private static final String[] INSERT = {
            "a[n] = value; i = n   // append at the end",
            "while i > 0 and a[parent(i)] > a[i]",
            "  swap(a[i], a[parent(i)]); i = parent(i)",
            "heap property restored"};
    private static final String[] EXTRACT = {
            "min = a[0]; a[0] = a[n-1]; remove last",
            "while a child of i is smaller than a[i]",
            "  swap a[i] with its smaller child",
            "return min"};

    @Override
    public Run run(String op, int v, int index) {
        Recorder r = new Recorder(this::snapshot);
        switch (op) {
            case "insert" -> {
                if (size() >= capacity()) { r.step("The heap is full (" + capacity() + " nodes fit on screen)", -1); return r.done(INSERT, "Insert"); }
                vals.add(v);
                ids.add(nextId++);
                int i = vals.size() - 1;
                r.step("Append " + v + " at index " + i + " (the next free slot)", 0, ids.get(i), Tone.NEW);
                while (i > 0) {
                    int p = (i - 1) / 2;
                    r.step("Compare " + vals.get(i) + " with its parent " + vals.get(p), 1, ids.get(i), Tone.VISIT, ids.get(p), Tone.VISIT);
                    if (vals.get(p) <= vals.get(i)) break;
                    swap(i, p);
                    r.step(vals.get(p) + " < " + vals.get(i) + ", so sift it up", 2, ids.get(p), Tone.NEW);
                    i = p;
                }
                r.step("Heap property holds: every parent is <= its children", 3, ids.get(i), Tone.FOUND);
                return r.done(INSERT, "Insert");
            }
            case "extract" -> {
                if (vals.isEmpty()) { r.step("The heap is empty", 0); return r.done(EXTRACT, "Extract min"); }
                int min = vals.get(0);
                r.step("The minimum is always at the root: " + min, 0, ids.get(0), Tone.REMOVE);
                int last = vals.size() - 1;
                vals.set(0, vals.get(last));
                ids.set(0, ids.get(last));
                vals.remove(last);
                ids.remove(last);
                if (vals.isEmpty()) { r.step("Removed " + min + "; the heap is now empty", 3); return r.done(EXTRACT, "Extract min"); }
                r.step("Move the last element " + vals.get(0) + " to the root", 0, ids.get(0), Tone.SPECIAL);
                int i = 0, n = vals.size();
                while (true) {
                    int l = 2 * i + 1, rr = l + 1, small = i;
                    if (l >= n) break;
                    if (vals.get(l) < vals.get(small)) small = l;
                    if (rr < n && vals.get(rr) < vals.get(small)) small = rr;
                    r.step("Compare " + vals.get(i) + " with its children", 1, ids.get(i), Tone.SPECIAL,
                            ids.get(l), Tone.VISIT, rr < n ? ids.get(rr) : -1, Tone.VISIT);
                    if (small == i) break;
                    swap(i, small);
                    r.step("Swap with the smaller child " + vals.get(i), 2, ids.get(small), Tone.SPECIAL, ids.get(i), Tone.NEW);
                    i = small;
                }
                r.step("Extracted " + min + ". New minimum: " + vals.get(0), 3, ids.get(0), Tone.FOUND);
                return r.done(EXTRACT, "Extract min");
            }
            default -> {
                String[] code = {"return a[0]   // O(1): the root is the minimum"};
                if (vals.isEmpty()) r.step("The heap is empty", 0);
                else r.step("The minimum is " + vals.get(0) + ", always at index 0", 0, ids.get(0), Tone.FOUND);
                return r.done(code, "Peek");
            }
        }
    }

    private void swap(int i, int j) {
        int v = vals.get(i); vals.set(i, vals.get(j)); vals.set(j, v);
        int d = ids.get(i); ids.set(i, ids.get(j)); ids.set(j, d);
    }

    /** For tests: every parent <= its children. */
    public boolean checkInvariants() {
        for (int i = 1; i < vals.size(); i++) if (vals.get((i - 1) / 2) > vals.get(i)) return false;
        return true;
    }
}
