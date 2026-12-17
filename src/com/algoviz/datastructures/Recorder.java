package com.algoviz.datastructures;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Small helper that collects DsSteps, taking a snapshot of the structure for each one. */
final class Recorder {
    private final Supplier<DsSnapshot> snap;
    final List<DsStep> steps = new ArrayList<>();
    private Map<Integer, String> labels = Map.of();

    Recorder(Supplier<DsSnapshot> snap) { this.snap = snap; }

    /** Pointer labels ("prev", "cur") to attach to the following steps until changed. */
    Recorder labels(Map<Integer, String> l) { labels = l; return this; }

    void step(String message, int line, Object... idTonePairs) {
        Map<Integer, DsStep.Tone> marks = new HashMap<>();
        for (int i = 0; i + 1 < idTonePairs.length; i += 2) {
            int id = (Integer) idTonePairs[i];
            if (id >= 0) marks.put(id, (DsStep.Tone) idTonePairs[i + 1]);
        }
        steps.add(new DsStep(snap.get(), marks, labels, message, line));
    }

    void stepSnap(DsSnapshot s, String message, int line, Object... idTonePairs) {
        Map<Integer, DsStep.Tone> marks = new HashMap<>();
        for (int i = 0; i + 1 < idTonePairs.length; i += 2) {
            int id = (Integer) idTonePairs[i];
            if (id >= 0) marks.put(id, (DsStep.Tone) idTonePairs[i + 1]);
        }
        steps.add(new DsStep(s, marks, labels, message, line));
    }

    DataStructure.Run done(String[] code, String title) { return new DataStructure.Run(steps, code, title); }
}
