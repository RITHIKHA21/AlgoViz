package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;
import com.algoviz.datastructures.DsStep.Tone;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary search tree. With {@code balanced = true} it becomes an AVL tree: after every insert or delete
 * it walks back up the search path, updates heights and rotates any node whose balance factor is
 * outside -1..1. Both share the same search, insert and delete code (only the rebalance step is extra).
 */
public class SearchTree implements DataStructure {

    private static final class Node {
        final int id;
        int value, height = 1;
        Node left, right;
        Node(int id, int value) { this.id = id; this.value = value; }
    }

    private final boolean balanced;
    private Node root;
    private int size, nextId;

    public SearchTree(boolean balanced) { this.balanced = balanced; }

    @Override public String name() { return balanced ? "AVL Tree" : "Binary Search Tree"; }

    @Override
    public AlgoInfo info() {
        return balanced
                ? AlgoInfo.of("A self-balancing BST: every node's left and right heights differ by at most 1. "
                                + "Rotations after insert/delete keep the height O(log n), so every operation is fast.")
                        .fact("Search", "O(log n)").fact("Insert", "O(log n)").fact("Delete", "O(log n)")
                        .fact("Space", "O(n)").fact("Balanced", "Always").build()
                : AlgoInfo.of("Every node's left subtree holds smaller values and its right subtree larger ones, "
                                + "so a search discards half the tree at each step, if the tree is balanced.")
                        .fact("Search avg", "O(log n)").fact("Insert avg", "O(log n)").fact("Delete avg", "O(log n)")
                        .fact("Worst", "O(n)").fact("Balanced", "No").build();
    }

    @Override
    public List<Op> ops() {
        return List.of(new Op("insert", "Insert", true, false, false),
                new Op("delete", "Delete", true, false, false),
                new Op("search", "Search", true, false, false),
                new Op("inorder", "In-order", false, false, true),
                new Op("preorder", "Pre-order", false, false, true),
                new Op("postorder", "Post-order", false, false, true));
    }

    @Override public int size() { return size; }
    @Override public int capacity() { return 31; }
    @Override public String statName() { return "Height"; }
    @Override public String statValue() { return String.valueOf(height0(root)); }
    @Override public void clear() { root = null; size = 0; }

    @Override
    public DsSnapshot snapshot() {
        List<DsSnapshot.Node> out = new ArrayList<>();
        collect(root, out);
        return new DsSnapshot(DsSnapshot.Layout.TREE, out, root == null ? -1 : root.id, null);
    }

    private static void collect(Node n, List<DsSnapshot.Node> out) {
        if (n == null) return;
        out.add(new DsSnapshot.Node(n.id, n.value, n.left == null ? -1 : n.left.id, n.right == null ? -1 : n.right.id));
        collect(n.left, out);
        collect(n.right, out);
    }

    @Override
    public Run run(String op, int v, int index) {
        Recorder r = new Recorder(this::snapshot);
        return switch (op) {
            case "insert" -> insert(v, r);
            case "delete" -> delete(v, r);
            case "search" -> search(v, r);
            default -> traverse(op, r);
        };
    }

    // ---------------------------------------------------------------- insert
    private static final String[] INSERT = {
            "node = root",
            "while node != null",
            "  if value == node.value: already present",
            "  node = value < node.value ? node.left : node.right",
            "attach new node where the walk fell off",
            "for each ancestor (bottom-up): update height",
            "  if |balance| > 1: rotate (LL, RR, LR or RL)"};

    private Run insert(int v, Recorder r) {
        String[] code = balanced ? INSERT : java.util.Arrays.copyOf(INSERT, 5);
        if (size >= capacity()) { r.step("The tree is full (" + capacity() + " nodes is the most that fits on screen)", -1); return r.done(code, "Insert"); }
        if (root == null) {
            root = new Node(nextId++, v);
            size++;
            r.step("The tree was empty, so " + v + " becomes the root", 4, root.id, Tone.NEW);
            return r.done(code, "Insert");
        }
        List<Node> path = new ArrayList<>();
        Node cur = root;
        while (true) {
            path.add(cur);
            if (v == cur.value) {
                r.step(v + " is already in the tree (no duplicates allowed)", 2, cur.id, Tone.SPECIAL);
                return r.done(code, "Insert");
            }
            boolean goLeft = v < cur.value;
            Node next = goLeft ? cur.left : cur.right;
            r.step(v + (goLeft ? " < " : " > ") + cur.value + ", so go " + (goLeft ? "left" : "right"), 3, cur.id, Tone.VISIT);
            if (next == null) {
                Node n = new Node(nextId++, v);
                if (goLeft) cur.left = n; else cur.right = n;
                size++;
                r.step("Insert " + v + " as the " + (goLeft ? "left" : "right") + " child of " + cur.value, 4, n.id, Tone.NEW);
                break;
            }
            cur = next;
        }
        if (balanced) rebalance(path, r);
        return r.done(code, "Insert");
    }

    // ---------------------------------------------------------------- delete
    private static final String[] DELETE = {
            "find the node holding value",
            "if it is a leaf: just remove it",
            "if it has one child: splice the child into its place",
            "if two children: successor = leftmost node of right subtree",
            "  copy successor's value up, then remove the successor",
            "for each ancestor (bottom-up): update height",
            "  if |balance| > 1: rotate (LL, RR, LR or RL)"};

    private Run delete(int v, Recorder r) {
        String[] code = balanced ? DELETE : java.util.Arrays.copyOf(DELETE, 5);
        List<Node> path = new ArrayList<>();
        Node cur = root;
        while (cur != null && cur.value != v) {
            boolean goLeft = v < cur.value;
            r.step(v + (goLeft ? " < " : " > ") + cur.value + ", so go " + (goLeft ? "left" : "right"), 0, cur.id, Tone.VISIT);
            path.add(cur);
            cur = goLeft ? cur.left : cur.right;
        }
        if (cur == null) {
            r.step(v + " is not in the tree, so there is nothing to delete", 0);
            return r.done(code, "Delete");
        }
        r.step("Found " + v, 0, cur.id, Tone.REMOVE);

        if (cur.left != null && cur.right != null) {
            path.add(cur);
            Node succParent = cur, s = cur.right;
            r.step("Two children: find the in-order successor (smallest value on the right)", 3, cur.id, Tone.SPECIAL, s.id, Tone.VISIT);
            while (s.left != null) {
                path.add(s);
                succParent = s;
                s = s.left;
                r.step("Keep going left", 3, cur.id, Tone.SPECIAL, s.id, Tone.VISIT);
            }
            r.step("Successor is " + s.value + ": copy it into the node being deleted", 4, cur.id, Tone.SPECIAL, s.id, Tone.FOUND);
            cur.value = s.value;
            r.step("Now remove the old successor node", 4, cur.id, Tone.NEW, s.id, Tone.REMOVE);
            if (succParent.left == s) succParent.left = s.right; else succParent.right = s.right;
            size--;
            r.step("Deleted " + v + "; " + cur.value + " took its place", 4, cur.id, Tone.FOUND);
        } else {
            Node child = cur.left != null ? cur.left : cur.right;
            Node parent = path.isEmpty() ? null : path.get(path.size() - 1);
            if (parent == null) root = child;
            else if (parent.left == cur) parent.left = child;
            else parent.right = child;
            size--;
            if (child == null) r.step(v + " was a leaf, so just remove it", 1);
            else r.step(v + " had one child (" + child.value + "), which moves up into its place", 2, child.id, Tone.FOUND);
        }
        if (balanced) rebalance(path, r);
        return r.done(code, "Delete");
    }

    // ---------------------------------------------------------------- search
    private static final String[] SEARCH = {
            "node = root",
            "while node != null",
            "  if value == node.value: found!",
            "  node = value < node.value ? node.left : node.right",
            "not found"};

    private Run search(int v, Recorder r) {
        Node cur = root;
        while (cur != null) {
            if (cur.value == v) {
                r.step("Found " + v + "!", 2, cur.id, Tone.FOUND);
                return r.done(SEARCH, "Search");
            }
            boolean goLeft = v < cur.value;
            r.step(v + (goLeft ? " < " : " > ") + cur.value + ", so go " + (goLeft ? "left" : "right"), 3, cur.id, Tone.VISIT);
            cur = goLeft ? cur.left : cur.right;
        }
        r.step(v + " is not in the tree", 4);
        return r.done(SEARCH, "Search");
    }

    // ---------------------------------------------------------------- traversals
    private Run traverse(String kind, Recorder r) {
        String title = kind.equals("inorder") ? "In-order" : kind.equals("preorder") ? "Pre-order" : "Post-order";
        String[] code = switch (kind) {
            case "inorder" -> new String[]{"inorder(node):", "  if node == null: return", "  inorder(node.left)", "  visit(node)", "  inorder(node.right)"};
            case "preorder" -> new String[]{"preorder(node):", "  if node == null: return", "  visit(node)", "  preorder(node.left)", "  preorder(node.right)"};
            default -> new String[]{"postorder(node):", "  if node == null: return", "  postorder(node.left)", "  postorder(node.right)", "  visit(node)"};
        };
        int visitLine = kind.equals("inorder") ? 3 : kind.equals("preorder") ? 2 : 4;
        List<Node> order = new ArrayList<>();
        order(root, kind, order);
        if (order.isEmpty()) { r.step("The tree is empty", 1); return r.done(code, title); }

        List<Integer> seen = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        for (Node n : order) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(n.value);
            Object[] marks = new Object[seen.size() * 2 + 2];
            int k = 0;
            for (int id : seen) { marks[k++] = id; marks[k++] = Tone.VISIT; }
            marks[k++] = n.id;
            marks[k] = Tone.FOUND;
            r.step(title + ": " + sb, visitLine, marks);
            seen.add(n.id);
        }
        if (kind.equals("inorder")) r.step("In-order visits a BST in sorted order: " + sb, visitLine);
        return r.done(code, title);
    }

    private static void order(Node n, String kind, List<Node> out) {
        if (n == null) return;
        if (kind.equals("preorder")) out.add(n);
        order(n.left, kind, out);
        if (kind.equals("inorder")) out.add(n);
        order(n.right, kind, out);
        if (kind.equals("postorder")) out.add(n);
    }

    // ---------------------------------------------------------------- AVL balancing
    private static int height(Node n) { return n == null ? 0 : n.height; }
    private static void update(Node n) { n.height = 1 + Math.max(height(n.left), height(n.right)); }
    private static int balance(Node n) { return height(n.left) - height(n.right); }

    /** Walk back up the search path; rotate wherever the balance factor is out of range. */
    private void rebalance(List<Node> path, Recorder r) {
        for (int i = path.size() - 1; i >= 0; i--) {
            Node n = path.get(i);
            update(n);
            int b = balance(n);
            if (Math.abs(b) <= 1) continue;

            String kind;
            if (b > 1) kind = balance(n.left) >= 0 ? "LL" : "LR";
            else kind = balance(n.right) <= 0 ? "RR" : "RL";
            r.step(n.value + " is unbalanced (balance " + (b > 0 ? "+" : "") + b + "): " + kind + " case, rotate", 6, n.id, Tone.SPECIAL);

            Node sub = switch (kind) {
                case "LL" -> rotateRight(n);
                case "RR" -> rotateLeft(n);
                case "LR" -> { n.left = rotateLeft(n.left); yield rotateRight(n); }
                default -> { n.right = rotateRight(n.right); yield rotateLeft(n); }
            };
            Node parent = i > 0 ? path.get(i - 1) : null;
            if (parent == null) root = sub;
            else if (parent.left == n) parent.left = sub;
            else parent.right = sub;
            r.step("After the " + kind + " rotation, " + sub.value + " is the root of this subtree", 6, sub.id, Tone.FOUND, n.id, Tone.NEW);
        }
        // keep heights correct for the whole tree after rotations
        fixHeights(root);
    }

    private static int fixHeights(Node n) {
        if (n == null) return 0;
        n.height = 1 + Math.max(fixHeights(n.left), fixHeights(n.right));
        return n.height;
    }

    private static Node rotateRight(Node y) {
        Node x = y.left;
        y.left = x.right;
        x.right = y;
        update(y);
        update(x);
        return x;
    }

    private static Node rotateLeft(Node x) {
        Node y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        return y;
    }

    private static int height0(Node n) { return n == null ? 0 : 1 + Math.max(height0(n.left), height0(n.right)); }

    /** For tests: true if every node satisfies the BST ordering (and, for AVL, the balance rule). */
    public boolean checkInvariants() {
        return check(root, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    private boolean check(Node n, int lo, int hi) {
        if (n == null) return true;
        if (n.value <= lo || n.value >= hi) return false;
        if (balanced && Math.abs(height0(n.left) - height0(n.right)) > 1) return false;
        return check(n.left, lo, n.value) && check(n.right, n.value, hi);
    }

    /** For tests: values in sorted (in-order) order. */
    public List<Integer> values() {
        List<Node> out = new ArrayList<>();
        order(root, "inorder", out);
        return out.stream().map(n -> n.value).toList();
    }
}
