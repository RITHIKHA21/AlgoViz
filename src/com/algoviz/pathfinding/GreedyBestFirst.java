package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

/** Greedy best-first: only looks at the heuristic. Very fast, but can be fooled into long detours. */
public class GreedyBestFirst extends BestFirstSearch {
    @Override public String name() { return "Greedy Best-First"; }

    @Override protected int priority(int g, int h) { return h; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Always moves toward whichever cell looks closest to the goal, ignoring the cost so far. "
                        + "Very fast on open boards, but not guaranteed to find the shortest path.")
                .fact("Time", "O(E log V)").fact("Space", "O(V)").fact("Weighted", "Partly")
                .fact("Shortest", "No").fact("Heuristic", "Manhattan")
                .code(code("f(n) = h(n)    (estimate only)"))
                .build();
    }
}
