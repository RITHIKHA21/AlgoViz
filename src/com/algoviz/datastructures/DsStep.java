package com.algoviz.datastructures;

import java.util.Map;

/**
 * One frame of a data-structure operation: the structure's snapshot, which nodes are highlighted (and how),
 * pointer labels such as "prev" / "cur", a narration message and the pseudocode line.
 */
public record DsStep(DsSnapshot snap, Map<Integer, Tone> marks, Map<Integer, String> labels, String message, int line) {

    public enum Tone { VISIT, FOUND, NEW, REMOVE, SPECIAL }
}
