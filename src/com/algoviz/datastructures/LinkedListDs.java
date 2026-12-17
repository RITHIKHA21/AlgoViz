package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;
import com.algoviz.datastructures.DsStep.Tone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singly linked list. Snapshots can be taken in a fixed "display order" that differs from the link order;
 * that is how reverse() shows the arrows flipping in place before the nodes slide into their new order.
 */
public class LinkedListDs implements DataStructure {

    private static final class Node {
        final int id, value;
        Node next;
        Node(int id, int value) { this.id = id; this.value = value; }
    }

    private Node head;
    private int nextId;
    private List<Node> displayOrder;      // non-null only while recording an operation that freezes the layout

    @Override public String name() { return "Linked List"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("A chain of nodes where each node stores a value and a pointer to the next one. "
                        + "Inserting at the head is O(1), but reaching index i means walking i links.")
                .fact("Access", "O(n)").fact("Search", "O(n)").fact("Insert head", "O(1)")
                .fact("Insert tail", "O(n)").fact("Delete", "O(n)").fact("Reverse", "O(n)").build();
    }

    @Override
    public List<Op> ops() {
        return List.of(new Op("head", "Add head", true, false, false),
                new Op("tail", "Add tail", true, false, false),
                new Op("at", "Insert at", true, true, false),
                new Op("delete", "Delete", true, false, false),
                new Op("search", "Search", true, false, true),
                new Op("reverse", "Reverse", false, false, true));
    }

    @Override public int size() { int n = 0; for (Node c = head; c != null; c = c.next) n++; return n; }
    @Override public int capacity() { return 9; }
    @Override public String statName() { return "Head"; }
    @Override public String statValue() { return head == null ? "null" : String.valueOf(head.value); }
    @Override public void clear() { head = null; }

    private List<Node> linkOrder() {
        List<Node> out = new ArrayList<>();
        for (Node c = head; c != null; c = c.next) out.add(c);
        return out;
    }

    @Override
    public DsSnapshot snapshot() {
        List<Node> order = displayOrder != null ? displayOrder : linkOrder();
        List<DsSnapshot.Node> nodes = new ArrayList<>();
        for (Node n : order) nodes.add(new DsSnapshot.Node(n.id, n.value, n.next == null ? -1 : n.next.id, -1));
        return new DsSnapshot(DsSnapshot.Layout.LIST, nodes, head == null ? -1 : head.id, null);
    }

    @Override
    public Run run(String op, int v, int index) {
        Recorder r = new Recorder(this::snapshot);
        try {
            return switch (op) {
                case "head" -> insertAt(0, v, r, "Add head");
                case "tail" -> insertAt(size(), v, r, "Add tail");
                case "at" -> insertAt(index, v, r, "Insert at");
                case "delete" -> delete(v, r);
                case "search" -> search(v, r);
                default -> reverse(r);
            };
        } finally {
            displayOrder = null;
        }
    }

    private static final String[] INSERT = {
            "node = new Node(value)",
            "if index == 0: node.next = head; head = node; stop",
            "cur = head; walk index-1 links: cur = cur.next",
            "node.next = cur.next",
            "cur.next = node"};

    private Run insertAt(int index, int v, Recorder r, String title) {
        int n = size();
        if (n >= capacity()) { r.step("The list is full (" + capacity() + " nodes fit on screen)", -1); return r.done(INSERT, title); }
        if (index < 0 || index > n) { r.step("Index " + index + " is out of range: use 0 to " + n, -1); return r.done(INSERT, title); }

        Node node = new Node(nextId++, v);
        List<Node> order = linkOrder();
        order.add(index, node);
        displayOrder = order;                     // show the new node in its slot, not yet linked
        r.step("Create a new node holding " + v, 0, node.id, Tone.NEW);

        if (index == 0) {
            node.next = head;
            r.labels(Map.of(node.id, "node")).step("Point the new node at the old head", 1, node.id, Tone.NEW);
            head = node;
            r.labels(Map.of()).step(v + " is the new head", 1, node.id, Tone.FOUND);
            return r.done(INSERT, title);
        }
        Node cur = head;
        r.labels(Map.of(cur.id, "cur")).step("Start at the head", 2, cur.id, Tone.VISIT);
        for (int i = 0; i < index - 1; i++) {
            cur = cur.next;
            r.labels(Map.of(cur.id, "cur")).step("Walk to the next node (" + cur.value + ")", 2, cur.id, Tone.VISIT);
        }
        node.next = cur.next;
        r.labels(Map.of(cur.id, "cur", node.id, "node"))
                .step("Point the new node at " + (node.next == null ? "null" : String.valueOf(node.next.value)), 3, cur.id, Tone.VISIT, node.id, Tone.NEW);
        cur.next = node;
        r.labels(Map.of(cur.id, "cur", node.id, "node")).step("Link " + cur.value + " to the new node", 4, cur.id, Tone.VISIT, node.id, Tone.NEW);
        displayOrder = null;
        r.labels(Map.of()).step("Inserted " + v + " at index " + index, 4, node.id, Tone.FOUND);
        return r.done(INSERT, title);
    }

    private static final String[] DELETE = {
            "if head.value == value: head = head.next; stop",
            "prev = head; cur = head.next",
            "while cur != null and cur.value != value",
            "  prev = cur; cur = cur.next",
            "if cur == null: not found",
            "prev.next = cur.next   // unlink"};

    private Run delete(int v, Recorder r) {
        if (head == null) { r.step("The list is empty", 0); return r.done(DELETE, "Delete"); }
        displayOrder = linkOrder();
        if (head.value == v) {
            Node old = head;
            r.labels(Map.of(old.id, "head")).step("The head holds " + v, 0, old.id, Tone.REMOVE);
            head = head.next;
            r.labels(Map.of()).step("Move head to the next node; " + v + " is unlinked", 0, old.id, Tone.REMOVE);
            displayOrder = null;
            r.step("Deleted " + v, 0);
            return r.done(DELETE, "Delete");
        }
        Node prev = head, cur = head.next;
        r.labels(Map.of(prev.id, "prev")).step(head.value + " != " + v, 1, prev.id, Tone.VISIT);
        while (cur != null && cur.value != v) {
            r.labels(Map.of(prev.id, "prev", cur.id, "cur")).step(cur.value + " != " + v + ", keep walking", 3, cur.id, Tone.VISIT);
            prev = cur;
            cur = cur.next;
        }
        if (cur == null) {
            r.labels(Map.of()).step(v + " is not in the list", 4);
            return r.done(DELETE, "Delete");
        }
        r.labels(Map.of(prev.id, "prev", cur.id, "cur")).step("Found " + v, 2, prev.id, Tone.VISIT, cur.id, Tone.REMOVE);
        prev.next = cur.next;
        r.labels(Map.of(prev.id, "prev", cur.id, "cur")).step("Unlink it: " + prev.value + " now points past " + v, 5, prev.id, Tone.VISIT, cur.id, Tone.REMOVE);
        displayOrder = null;
        r.labels(Map.of()).step("Deleted " + v, 5);
        return r.done(DELETE, "Delete");
    }

    private static final String[] SEARCH = {
            "cur = head; i = 0",
            "while cur != null",
            "  if cur.value == value: found at i",
            "  cur = cur.next; i = i + 1",
            "not found"};

    private Run search(int v, Recorder r) {
        int i = 0;
        for (Node cur = head; cur != null; cur = cur.next, i++) {
            if (cur.value == v) {
                r.labels(Map.of(cur.id, "cur")).step("Found " + v + " at index " + i, 2, cur.id, Tone.FOUND);
                return r.done(SEARCH, "Search");
            }
            r.labels(Map.of(cur.id, "cur")).step(cur.value + " != " + v + ", move on", 3, cur.id, Tone.VISIT);
        }
        r.labels(Map.of()).step(v + " is not in the list", 4);
        return r.done(SEARCH, "Search");
    }

    private static final String[] REVERSE = {
            "prev = null; cur = head",
            "while cur != null",
            "  next = cur.next",
            "  cur.next = prev        // flip the arrow",
            "  prev = cur; cur = next",
            "head = prev"};

    private Run reverse(Recorder r) {
        if (head == null || head.next == null) { r.step("Nothing to reverse", 0); return r.done(REVERSE, "Reverse"); }
        displayOrder = linkOrder();               // freeze the layout so we can watch the arrows flip
        Node prev = null, cur = head;
        r.labels(Map.of(cur.id, "cur")).step("Start: prev = null, cur = head", 0, cur.id, Tone.VISIT);
        while (cur != null) {
            Node next = cur.next;
            Map<Integer, String> l = new HashMap<>();
            if (prev != null) l.put(prev.id, "prev");
            l.put(cur.id, "cur");
            if (next != null) l.put(next.id, "next");
            r.labels(l).step("Remember next = " + (next == null ? "null" : String.valueOf(next.value)), 2,
                    cur.id, Tone.VISIT, next == null ? -1 : next.id, Tone.SPECIAL);
            cur.next = prev;
            r.step("Flip: " + cur.value + " now points to " + (prev == null ? "null" : String.valueOf(prev.value)), 3, cur.id, Tone.NEW);
            prev = cur;
            cur = next;
        }
        head = prev;
        r.labels(Map.of(head.id, "head")).step("head = prev (" + head.value + ")", 5, head.id, Tone.FOUND);
        displayOrder = null;
        r.labels(Map.of()).step("Reversed!", 5, head.id, Tone.FOUND);
        return r.done(REVERSE, "Reverse");
    }

    /** For tests. */
    public List<Integer> values() { return linkOrder().stream().map(n -> n.value).toList(); }
}
