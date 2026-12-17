package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;
import com.algoviz.datastructures.DsStep.Tone;

import java.util.ArrayList;
import java.util.List;

/** LIFO stack: push and pop at the top only. */
public class StackDs implements DataStructure {
    private record Item(int id, int value) {}

    private final List<Item> items = new ArrayList<>();       // index 0 = bottom
    private int nextId;

    @Override public String name() { return "Stack"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Last in, first out: like a stack of plates, you only touch the top. Used for undo, "
                        + "the call stack, bracket matching and depth-first search.")
                .fact("Push", "O(1)").fact("Pop", "O(1)").fact("Peek", "O(1)")
                .fact("Search", "O(n)").fact("Order", "LIFO").build();
    }

    @Override
    public List<Op> ops() {
        return List.of(new Op("push", "Push", true, false, false),
                new Op("pop", "Pop", false, false, false),
                new Op("peek", "Peek", false, false, true));
    }

    @Override public int size() { return items.size(); }
    @Override public int capacity() { return 8; }
    @Override public String statName() { return "Top"; }
    @Override public String statValue() { return items.isEmpty() ? "-" : String.valueOf(items.get(items.size() - 1).value); }
    @Override public void clear() { items.clear(); }

    @Override
    public DsSnapshot snapshot() {
        List<DsSnapshot.Node> nodes = new ArrayList<>();
        for (Item it : items) nodes.add(new DsSnapshot.Node(it.id, it.value, -1, -1));
        return new DsSnapshot(DsSnapshot.Layout.STACK, nodes, items.isEmpty() ? -1 : items.get(items.size() - 1).id, null);
    }

    @Override
    public Run run(String op, int v, int index) {
        Recorder r = new Recorder(this::snapshot);
        switch (op) {
            case "push" -> {
                String[] code = {"if top == capacity - 1: overflow", "top = top + 1", "a[top] = value"};
                if (items.size() >= capacity()) { r.step("Stack overflow: it already holds " + capacity() + " items", 0); return r.done(code, "Push"); }
                Item it = new Item(nextId++, v);
                items.add(it);
                r.step("Push " + v + " onto the top", 2, it.id, Tone.NEW);
                return r.done(code, "Push");
            }
            case "pop" -> {
                String[] code = {"if top == -1: underflow", "value = a[top]", "top = top - 1; return value"};
                if (items.isEmpty()) { r.step("Stack underflow: there is nothing to pop", 0); return r.done(code, "Pop"); }
                Item top = items.get(items.size() - 1);
                r.step("The top item is " + top.value, 1, top.id, Tone.REMOVE);
                items.remove(items.size() - 1);
                r.step("Popped " + top.value, 2);
                return r.done(code, "Pop");
            }
            default -> {
                String[] code = {"return a[top]   // without removing it"};
                if (items.isEmpty()) r.step("The stack is empty", 0);
                else { Item top = items.get(items.size() - 1); r.step("The top is " + top.value, 0, top.id, Tone.FOUND); }
                return r.done(code, "Peek");
            }
        }
    }
}
