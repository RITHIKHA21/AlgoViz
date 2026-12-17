package com.algoviz.pathfinding;

/** A grid cell coordinate (row, column). Records give us equals/hashCode for free. */
public record Pos(int r, int c) {
    public int manhattan(Pos o) { return Math.abs(r - o.r) + Math.abs(c - o.c); }
}
