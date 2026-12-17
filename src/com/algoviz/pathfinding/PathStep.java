package com.algoviz.pathfinding;

/**
 * One event in a search: a cell joined the frontier, was visited (expanded), or is part of the final path.
 * {@code line} is the pseudocode line that produced it.
 */
public record PathStep(Type type, Pos pos, int line) {
    public enum Type { FRONTIER, VISIT, PATH }

    public static PathStep frontier(Pos p, int line) { return new PathStep(Type.FRONTIER, p, line); }
    public static PathStep visit(Pos p, int line)    { return new PathStep(Type.VISIT, p, line); }
    public static PathStep path(Pos p, int line)     { return new PathStep(Type.PATH, p, line); }
}
