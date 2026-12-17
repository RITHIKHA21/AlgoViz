package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

/**
 * A*: Dijkstra plus a heuristic. Manhattan distance never overestimates on a 4-way grid
 * with step cost >= 1 (it is "admissible"), so A* still finds an optimal path while visiting far fewer cells.
 */
public class AStar extends BestFirstSearch {
    @Override public String name() { return "A* Search"; }

    @Override protected int priority(int g, int h) { return g + h; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Dijkstra with a sense of direction: ranks cells by cost so far plus estimated distance "
                        + "to the goal (Manhattan). Optimal, and usually visits far fewer cells.")
                .fact("Time", "O(E log V)").fact("Space", "O(V)").fact("Weighted", "Yes")
                .fact("Shortest", "Yes").fact("Heuristic", "Manhattan")
                .code(code("f(n) = g(n) + h(n)    (Manhattan)"))
                .build();
    }
}
