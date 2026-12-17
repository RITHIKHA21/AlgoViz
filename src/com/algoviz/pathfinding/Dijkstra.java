package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

/** Dijkstra: always expands the cheapest-so-far cell. Optimal with non-negative weights. */
public class Dijkstra extends BestFirstSearch {
    @Override public String name() { return "Dijkstra"; }

    @Override protected int priority(int g, int h) { return g; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Expands the cell with the lowest total cost so far. Respects weights and always finds "
                        + "the cheapest path, but searches in every direction equally.")
                .fact("Time", "O(E log V)").fact("Space", "O(V)").fact("Weighted", "Yes")
                .fact("Shortest", "Yes").fact("Uses", "Min-heap")
                .code(code("f(n) = g(n)    (cost so far)"))
                .build();
    }
}
