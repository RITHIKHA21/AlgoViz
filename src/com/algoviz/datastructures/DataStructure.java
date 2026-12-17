package com.algoviz.datastructures;

import com.algoviz.core.AlgoInfo;

import java.util.List;

/**
 * Strategy interface for the Data Structures screen. An operation mutates the structure immediately
 * and returns the recorded frames, which the UI then replays.
 */
public interface DataStructure {

    /** A button on the toolbar. {@code extra} ops are drawn as quieter buttons. */
    record Op(String id, String label, boolean needsValue, boolean needsIndex, boolean extra) {}

    /** Recorded frames plus the pseudocode they refer to. */
    record Run(List<DsStep> steps, String[] code, String codeTitle) {}

    String name();

    AlgoInfo info();

    List<Op> ops();

    Run run(String opId, int value, int index);

    DsSnapshot snapshot();

    void clear();

    int size();

    /** Most elements we can draw legibly. */
    int capacity();

    /** Label and value of the structure-specific stat tile (Height, Min, Top...). */
    String statName();

    String statValue();
}
