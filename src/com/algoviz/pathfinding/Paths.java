package com.algoviz.pathfinding;

import java.util.List;

/** Registry of pathfinding algorithms plus helpers that summarise a recorded run. */
public final class Paths {
    private Paths() {}

    public static List<PathfindingAlgorithm> all() {
        return List.of(new AStar(), new Dijkstra(), new BreadthFirstSearch(), new DepthFirstSearch(), new GreedyBestFirst());
    }

    /** Stats of the first k steps: [cells visited, path length (cells), path cost]. */
    public static int[] stats(List<PathStep> steps, int k, Grid g) {
        int visited = 0, pathCells = 0, cost = 0;
        for (int i = 0; i < k && i < steps.size(); i++) {
            PathStep s = steps.get(i);
            if (s.type() == PathStep.Type.VISIT) visited++;
            else if (s.type() == PathStep.Type.PATH) {
                pathCells++;
                if (!s.pos().equals(g.start())) cost += g.weight(s.pos());
            }
        }
        return new int[]{visited, pathCells, cost};
    }

    public static boolean foundPath(List<PathStep> steps) {
        return !steps.isEmpty() && steps.get(steps.size() - 1).type() == PathStep.Type.PATH;
    }
}
