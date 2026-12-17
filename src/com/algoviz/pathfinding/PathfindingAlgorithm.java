package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Strategy interface for grid searches. Same record-then-replay contract as sorting. */
public interface PathfindingAlgorithm {
    String name();

    /** Run the search on {@code g} (read-only) and return every event in order. */
    List<PathStep> steps(Grid g);

    AlgoInfo info();

    /**
     * Shared helper: walk the parent links back from the end, then emit PATH steps from start to end.
     * Used by every algorithm, so it lives here once.
     */
    static void tracePath(Pos[][] parent, Pos start, Pos end, List<PathStep> out, int line) {
        List<Pos> path = new ArrayList<>();
        for (Pos p = end; p != null; p = p.equals(start) ? null : parent[p.r()][p.c()]) path.add(p);
        Collections.reverse(path);
        for (Pos p : path) out.add(PathStep.path(p, line));
    }
}
