package com.algoviz.pathfinding;

import java.util.ArrayList;
import java.util.List;

/**
 * The board: walls, per-cell weights (cost of stepping INTO the cell), a start and an end.
 * Pure model, with no Swing in it. Both the editor and the algorithms read it.
 */
public class Grid {
    public static final int HEAVY = 5;          // cost of a weighted cell; normal cells cost 1

    public final int rows, cols;
    private final boolean[][] wall;
    private final int[][] weight;
    private Pos start, end;

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        wall = new boolean[rows][cols];
        weight = new int[rows][cols];
        clearWeights();
        start = new Pos(rows / 2 | 1, cols / 5 | 1);                      // odd coordinates suit the maze carvers
        end = new Pos(rows / 2 | 1, (cols - 1 - cols / 5) | 1);
        if (end.c() >= cols) end = new Pos(end.r(), cols - 2);
    }

    public Pos start() { return start; }
    public Pos end() { return end; }

    public boolean inBounds(Pos p) { return p.r() >= 0 && p.r() < rows && p.c() >= 0 && p.c() < cols; }

    public boolean isWall(Pos p) { return wall[p.r()][p.c()]; }

    public int weight(Pos p) { return weight[p.r()][p.c()]; }

    public boolean isEndpoint(Pos p) { return p.equals(start) || p.equals(end); }

    public void setWall(Pos p, boolean on) {
        if (!inBounds(p) || (on && isEndpoint(p))) return;
        wall[p.r()][p.c()] = on;
        if (on) weight[p.r()][p.c()] = 1;
    }

    public void setWeight(Pos p, int w) {
        if (!inBounds(p) || isEndpoint(p)) return;
        weight[p.r()][p.c()] = w;
        if (w > 1) wall[p.r()][p.c()] = false;
    }

    public void setStart(Pos p) { if (inBounds(p) && !p.equals(end)) { start = p; wall[p.r()][p.c()] = false; weight[p.r()][p.c()] = 1; } }

    public void setEnd(Pos p) { if (inBounds(p) && !p.equals(start)) { end = p; wall[p.r()][p.c()] = false; weight[p.r()][p.c()] = 1; } }

    /** Up, right, down, left: the order matters for how BFS/DFS look on screen. */
    private static final int[][] DIRS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    public List<Pos> neighbors(Pos p) {
        List<Pos> out = new ArrayList<>(4);
        for (int[] d : DIRS) {
            Pos q = new Pos(p.r() + d[0], p.c() + d[1]);
            if (inBounds(q) && !isWall(q)) out.add(q);
        }
        return out;
    }

    public void clearWalls() { for (boolean[] row : wall) java.util.Arrays.fill(row, false); }

    public void clearWeights() { for (int[] row : weight) java.util.Arrays.fill(row, 1); }

    public void fillWalls() {
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) wall[r][c] = true;
        clearWeights();
    }

    /** Make sure the endpoints are never buried under a wall after maze generation. */
    public void freeEndpoints() {
        wall[start.r()][start.c()] = false;
        wall[end.r()][end.c()] = false;
    }
}
