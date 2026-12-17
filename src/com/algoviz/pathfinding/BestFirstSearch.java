package com.algoviz.pathfinding;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Template for priority-queue searches. Dijkstra, A* and Greedy differ ONLY in the priority
 * they give a cell, f(g, h): Dijkstra uses g, A* uses g + h, and Greedy uses h.
 * This is the Template Method pattern: the loop is shared and subclasses supply one formula.
 */
public abstract class BestFirstSearch implements PathfindingAlgorithm {

    /** Priority of a cell with path cost {@code g} so far and heuristic estimate {@code h} to the end. */
    protected abstract int priority(int g, int h);

    private record Entry(Pos pos, int f, int h, int g) {}

    @Override
    public List<PathStep> steps(Grid grid) {
        List<PathStep> s = new ArrayList<>();
        int[][] dist = new int[grid.rows][grid.cols];
        for (int[] row : dist) java.util.Arrays.fill(row, Integer.MAX_VALUE);
        boolean[][] closed = new boolean[grid.rows][grid.cols];
        Pos[][] parent = new Pos[grid.rows][grid.cols];

        // Ties on f are broken by the smaller h, which makes A* head straight for the goal.
        PriorityQueue<Entry> open = new PriorityQueue<>((a, b) -> a.f != b.f ? Integer.compare(a.f, b.f) : Integer.compare(a.h, b.h));
        Pos start = grid.start(), end = grid.end();
        dist[start.r()][start.c()] = 0;
        int h0 = start.manhattan(end);
        open.add(new Entry(start, priority(0, h0), h0, 0));

        while (!open.isEmpty()) {
            Entry e = open.poll();
            Pos cur = e.pos;
            if (closed[cur.r()][cur.c()]) continue;            // stale entry ("lazy deletion")
            closed[cur.r()][cur.c()] = true;
            s.add(PathStep.visit(cur, 2));
            if (cur.equals(end)) {
                PathfindingAlgorithm.tracePath(parent, start, end, s, 3);
                return s;
            }
            for (Pos n : grid.neighbors(cur)) {
                if (closed[n.r()][n.c()]) continue;
                int g = dist[cur.r()][cur.c()] + grid.weight(n);
                if (g < dist[n.r()][n.c()]) {
                    dist[n.r()][n.c()] = g;
                    parent[n.r()][n.c()] = cur;
                    int h = n.manhattan(end);
                    open.add(new Entry(n, priority(g, h), h, g));
                    s.add(PathStep.frontier(n, 6));
                }
            }
        }
        return s;
    }

    /** Common pseudocode; only the priority line differs between subclasses. */
    protected static String[] code(String priorityLine) {
        return new String[]{
                "open = min-queue by f; add start",
                "while open is not empty",
                "  cell = open.removeMin()",
                "  if cell == end: build path, stop",
                "  for each open neighbour n",
                "    g = dist[cell] + weight(n)",
                "    if g < dist[n]: update, open.add(n)",
                priorityLine};
    }
}
