package com.algoviz.datastructures;

import java.util.List;

/**
 * An immutable picture of a data structure at one moment.
 *
 * <p>Design decision: unlike sorting (which replays tiny events onto an array), data-structure steps
 * carry a full snapshot. Trees change shape in ways (rotations, splicing) that are awkward to express as
 * small undoable events; snapshots cost more memory but make replay trivial and step-back exact.
 *
 * @param layout how to draw it
 * @param nodes  nodes in display order. Trees: left/right are child ids. Lists: {@code left} is the "next" id.
 * @param root   id of the root (trees) or head (lists), -1 if empty
 * @param array  heap only: the backing array values, so the array strip can be drawn under the tree
 */
public record DsSnapshot(Layout layout, List<Node> nodes, int root, int[] array) {

    public enum Layout { TREE, HEAP, LIST, STACK, QUEUE }

    /** One drawable node. {@code id} is stable across snapshots, which is what lets nodes glide. */
    public record Node(int id, int value, int left, int right) {}

    public Node find(int id) {
        for (Node n : nodes) if (n.id() == id) return n;
        return null;
    }
}
