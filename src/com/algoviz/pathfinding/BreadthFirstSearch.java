package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** BFS: explores in rings of equal distance, so the first time it reaches the end is a shortest path (unweighted). */
public class BreadthFirstSearch implements PathfindingAlgorithm {

    @Override public String name() { return "Breadth-First Search"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Explores outward in rings using a FIFO queue. Guarantees the fewest steps, "
                        + "but ignores weights, so it treats every cell as cost 1.")
                .fact("Time", "O(V + E)").fact("Space", "O(V)").fact("Weighted", "No")
                .fact("Shortest", "Yes (unweighted)").fact("Uses", "Queue")
                .code("queue = [start]; seen = {start}",
                      "while queue is not empty",
                      "  cell = queue.removeFirst()",
                      "  if cell == end: build path, stop",
                      "  for each open neighbour n not seen",
                      "    seen.add(n); parent[n] = cell",
                      "    queue.addLast(n)")
                .build();
    }

    @Override
    public List<PathStep> steps(Grid g) {
        List<PathStep> s = new ArrayList<>();
        boolean[][] seen = new boolean[g.rows][g.cols];
        Pos[][] parent = new Pos[g.rows][g.cols];
        ArrayDeque<Pos> queue = new ArrayDeque<>();
        queue.add(g.start());
        seen[g.start().r()][g.start().c()] = true;

        while (!queue.isEmpty()) {
            Pos cur = queue.removeFirst();
            s.add(PathStep.visit(cur, 2));
            if (cur.equals(g.end())) {
                PathfindingAlgorithm.tracePath(parent, g.start(), g.end(), s, 3);
                return s;
            }
            for (Pos n : g.neighbors(cur)) {
                if (seen[n.r()][n.c()]) continue;
                seen[n.r()][n.c()] = true;
                parent[n.r()][n.c()] = cur;
                queue.addLast(n);
                s.add(PathStep.frontier(n, 6));
            }
        }
        return s;   // no path
    }
}
