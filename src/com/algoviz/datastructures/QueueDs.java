package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;
import com.algoviz.datastructures.DsStep.Tone;

import java.util.ArrayList;
import java.util.List;

/** FIFO queue: enqueue at the rear, dequeue from the front. */
public class QueueDs implements DataStructure {
    private record Item(int id, int value) {}

    private final List<Item> items = new ArrayList<>();       // index 0 = front
    private int nextId;

    @Override public String name() { return "Queue"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("First in, first out: like a line at a counter. Used for scheduling, buffering and "
                        + "breadth-first search (the BFS on the Pathfinding screen uses one).")
                .fact("Enqueue", "O(1)").fact("Dequeue", "O(1)").fact("Peek", "O(1)")
                .fact("Search", "O(n)").fact("Order", "FIFO").build();
    }

    @Override
    public List<Op> ops() {
        return List.of(new Op("enqueue", "Enqueue", true, false, false),
                new Op("dequeue", "Dequeue", false, false, false),
                new Op("peek", "Peek", false, false, true));
    }

    @Override public int size() { return items.size(); }
    @Override public int capacity() { return 9; }
    @Override public String statName() { return "Front"; }
    @Override public String statValue() { return items.isEmpty() ? "-" : String.valueOf(items.get(0).value); }
    @Override public void clear() { items.clear(); }

    @Override
    public DsSnapshot snapshot() {
        List<DsSnapshot.Node> nodes = new ArrayList<>();
        for (Item it : items) nodes.add(new DsSnapshot.Node(it.id, it.value, -1, -1));
        return new DsSnapshot(DsSnapshot.Layout.QUEUE, nodes, items.isEmpty() ? -1 : items.get(0).id, null);
    }

    @Override
    public Run run(String op, int v, int index) {
        Recorder r = new Recorder(this::snapshot);
        switch (op) {
            case "enqueue" -> {
                String[] code = {"if full: overflow", "rear = rear + 1", "a[rear] = value"};
                if (items.size() >= capacity()) { r.step("The queue is full (" + capacity() + " items)", 0); return r.done(code, "Enqueue"); }
                Item it = new Item(nextId++, v);
                items.add(it);
                r.step("Enqueue " + v + " at the rear", 2, it.id, Tone.NEW);
                return r.done(code, "Enqueue");
            }
            case "dequeue" -> {
                String[] code = {"if empty: underflow", "value = a[front]", "front = front + 1; return value"};
                if (items.isEmpty()) { r.step("The queue is empty: nothing to dequeue", 0); return r.done(code, "Dequeue"); }
                Item front = items.get(0);
                r.step("The front item is " + front.value + " (it arrived first)", 1, front.id, Tone.REMOVE);
                items.remove(0);
                r.step("Dequeued " + front.value + "; everyone moves up", 2);
                return r.done(code, "Dequeue");
            }
            default -> {
                String[] code = {"return a[front]   // without removing it"};
                if (items.isEmpty()) r.step("The queue is empty", 0);
                else r.step("The front is " + items.get(0).value, 0, items.get(0).id, Tone.FOUND);
                return r.done(code, "Peek");
            }
        }
    }
}
