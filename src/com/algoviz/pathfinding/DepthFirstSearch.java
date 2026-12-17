package com.algoviz.pathfinding;

import com.algoviz.core.AlgoInfo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** DFS: dives as deep as possible before backtracking. Finds *a* path, usually not the shortest. */
public class DepthFirstSearch implements PathfindingAlgorithm {

    @Override public String name() { return "Depth-First Search"; }

    @Override
    public AlgoInfo info() {
        return AlgoInfo.of("Follows one corridor as far as it can using a LIFO stack, then backtracks. "
                        + "Uses little memory but usually finds a long, winding path.")
                .fact("Time", "O(V + E)").fact("Space", "O(V)").fact("Weighted", "No")
                .fact("Shortest", "No").fact("Uses", "Stack")
                .code("stack = [start]",
                      "while stack is not empty",
                      "  cell = stack.pop()",
                      "  if cell was visited: continue",
                      "  mark cell visited",
                      "  if cell == end: build path, stop",
                      "  for each open neighbour n not visited",
                      "    parent[n] = cell; stack.push(n)")
                .build();
    }

    @Override
    public List<PathStep> steps(Grid g) {
        List<PathStep> s = new ArrayList<>();
        boolean[][] visited = new boolean[g.rows][g.cols];
        Pos[][] parent = new Pos[g.rows][g.cols];
        ArrayDeque<Pos> stack = new ArrayDeque<>();
        stack.push(g.start());

        while (!stack.isEmpty()) {
            Pos cur = stack.pop();
            if (visited[cur.r()][cur.c()]) continue;
            visited[cur.r()][cur.c()] = true;
            s.add(PathStep.visit(cur, 4));
            if (cur.equals(g.end())) {
                PathfindingAlgorithm.tracePath(parent, g.start(), g.end(), s, 5);
                return s;
            }
            List<Pos> ns = g.neighbors(cur);
            for (int i = ns.size() - 1; i >= 0; i--) {        // reverse so "up" is explored first
                Pos n = ns.get(i);
                if (visited[n.r()][n.c()]) continue;
                parent[n.r()][n.c()] = cur;
                stack.push(n);
                s.add(PathStep.frontier(n, 7));
            }
        }
        return s;
    }
}
