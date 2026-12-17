package com.algoviz.pathfinding;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Board generators. Mazes use odd coordinates for passages and even ones for walls. */
public final class Mazes {
    private Mazes() {}

    public enum Kind {
        BACKTRACKER("Backtracker maze"), DIVISION("Division maze"),
        SCATTER("Random walls"), TERRAIN("Weighted terrain");

        public final String label;
        Kind(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }

    public static void generate(Kind k, Grid g, Random rnd) {
        switch (k) {
            case BACKTRACKER -> backtracker(g, rnd);
            case DIVISION -> division(g, rnd);
            case SCATTER -> scatter(g, rnd);
            case TERRAIN -> terrain(g, rnd);
        }
        g.freeEndpoints();
    }

    /**
     * Depth-first carving: start fully walled, walk to random unvisited cells two steps away and knock
     * down the wall in between. An explicit stack replaces recursion, so big grids cannot overflow the call stack.
     */
    static void backtracker(Grid g, Random rnd) {
        g.fillWalls();
        boolean[][] seen = new boolean[g.rows][g.cols];
        ArrayDeque<Pos> stack = new ArrayDeque<>();
        Pos first = new Pos(1, 1);
        g.setWall(first, false);
        seen[1][1] = true;
        stack.push(first);
        int[][] dirs = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};
        while (!stack.isEmpty()) {
            Pos cur = stack.peek();
            List<Pos> options = new ArrayList<>();
            for (int[] d : dirs) {
                Pos n = new Pos(cur.r() + d[0], cur.c() + d[1]);
                if (n.r() > 0 && n.r() < g.rows - 1 && n.c() > 0 && n.c() < g.cols - 1 && !seen[n.r()][n.c()]) options.add(n);
            }
            if (options.isEmpty()) { stack.pop(); continue; }
            Pos next = options.get(rnd.nextInt(options.size()));
            g.setWall(new Pos((cur.r() + next.r()) / 2, (cur.c() + next.c()) / 2), false);
            g.setWall(next, false);
            seen[next.r()][next.c()] = true;
            stack.push(next);
        }
    }

    /** Recursive division: split each chamber with a wall that has one gap, then recurse into both halves. */
    static void division(Grid g, Random rnd) {
        g.clearWalls();
        g.clearWeights();
        for (int r = 0; r < g.rows; r++) { g.setWall(new Pos(r, 0), true); g.setWall(new Pos(r, g.cols - 1), true); }
        for (int c = 0; c < g.cols; c++) { g.setWall(new Pos(0, c), true); g.setWall(new Pos(g.rows - 1, c), true); }
        divide(g, 1, 1, g.rows - 2, g.cols - 2, rnd);
    }

    private static void divide(Grid g, int r1, int c1, int r2, int c2, Random rnd) {
        int h = r2 - r1, w = c2 - c1;
        if (h < 2 || w < 2) return;
        boolean horizontal = h > w || (h == w && rnd.nextBoolean());
        if (horizontal) {
            int wallRow = r1 + 1 + 2 * rnd.nextInt((h - 2) / 2 + 1);           // even row
            int gap = c1 + 2 * rnd.nextInt(w / 2 + 1);                         // odd column
            for (int c = c1; c <= c2; c++) if (c != gap) g.setWall(new Pos(wallRow, c), true);
            divide(g, r1, c1, wallRow - 1, c2, rnd);
            divide(g, wallRow + 1, c1, r2, c2, rnd);
        } else {
            int wallCol = c1 + 1 + 2 * rnd.nextInt((w - 2) / 2 + 1);
            int gap = r1 + 2 * rnd.nextInt(h / 2 + 1);
            for (int r = r1; r <= r2; r++) if (r != gap) g.setWall(new Pos(r, wallCol), true);
            divide(g, r1, c1, r2, wallCol - 1, rnd);
            divide(g, r1, wallCol + 1, r2, c2, rnd);
        }
    }

    static void scatter(Grid g, Random rnd) {
        g.clearWalls();
        g.clearWeights();
        for (int r = 0; r < g.rows; r++)
            for (int c = 0; c < g.cols; c++)
                if (rnd.nextDouble() < 0.28) g.setWall(new Pos(r, c), true);
    }

    /** Blobs of heavy cells, which makes the difference between BFS and Dijkstra obvious. */
    static void terrain(Grid g, Random rnd) {
        g.clearWalls();
        g.clearWeights();
        List<Pos> seeds = new ArrayList<>();
        for (int i = 0; i < 9; i++) seeds.add(new Pos(rnd.nextInt(g.rows), rnd.nextInt(g.cols)));
        Collections.shuffle(seeds, rnd);
        for (int r = 0; r < g.rows; r++)
            for (int c = 0; c < g.cols; c++) {
                Pos p = new Pos(r, c);
                for (Pos s : seeds) {
                    double d = Math.hypot(s.r() - r, (s.c() - c) * 0.8);
                    if (d < 3.2 + rnd.nextDouble() * 1.6) { g.setWeight(p, Grid.HEAVY); break; }
                }
                if (g.weight(p) == 1 && rnd.nextDouble() < 0.06) g.setWall(p, true);
            }
    }
}
