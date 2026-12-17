package com.algoviz.pathfinding;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pathfinding algorithms are checked against each other: on the same board they must agree on whether the target
 * is reachable, Dijkstra and A* must find equally cheap paths, and on unweighted boards BFS must be just as short.
 */
class PathfindingTest {

    private static List<Pos> path(List<PathStep> steps) {
        List<Pos> p = new ArrayList<>();
        for (PathStep s : steps) if (s.type() == PathStep.Type.PATH) p.add(s.pos());
        return p;
    }

    private static int cost(Grid g, List<Pos> p) {
        int c = 0;
        for (int i = 1; i < p.size(); i++) c += g.weight(p.get(i));
        return c;
    }

    private static void assertValidPath(Grid g, List<Pos> p, String who) {
        if (p.isEmpty()) return;
        assertEquals(g.start(), p.get(0), who + ": path must begin at the start");
        assertEquals(g.end(), p.get(p.size() - 1), who + ": path must end at the target");
        for (int i = 0; i < p.size(); i++) {
            assertFalse(g.isWall(p.get(i)), who + ": path walks through a wall");
            if (i > 0) assertEquals(1, p.get(i).manhattan(p.get(i - 1)), who + ": path jumps between cells");
        }
    }

    private static Map<String, List<Pos>> runAll(Grid g) {
        Map<String, List<Pos>> out = new HashMap<>();
        for (PathfindingAlgorithm alg : Paths.all()) {
            List<Pos> p = path(alg.steps(g));
            assertValidPath(g, p, alg.name());
            out.put(alg.name(), p);
        }
        return out;
    }

    @Test
    void algorithmsAgreeOnEveryBoardType() {
        Random rnd = new Random(5);
        for (int trial = 0; trial < 120; trial++) {
            Mazes.Kind kind = Mazes.Kind.values()[trial % Mazes.Kind.values().length];
            Grid g = new Grid(23, 47);
            Mazes.generate(kind, g, rnd);
            Map<String, List<Pos>> r = runAll(g);
            List<Pos> bfs = r.get("Breadth-First Search"), dijkstra = r.get("Dijkstra"), astar = r.get("A* Search");

            for (List<Pos> p : r.values())
                assertEquals(bfs.isEmpty(), p.isEmpty(), "algorithms disagree about reachability on " + kind);
            assertEquals(cost(g, dijkstra), cost(g, astar), "A* must be as cheap as Dijkstra on " + kind);
            if (kind != Mazes.Kind.TERRAIN)
                assertEquals(bfs.size(), dijkstra.size(), "on unweighted boards BFS is already shortest (" + kind + ")");
        }
    }

    @Test
    void generatedMazesAreAlwaysSolvable() {
        Random rnd = new Random(11);
        for (Mazes.Kind kind : new Mazes.Kind[]{Mazes.Kind.BACKTRACKER, Mazes.Kind.DIVISION}) {
            for (int trial = 0; trial < 40; trial++) {
                Grid g = new Grid(29, 47);
                Mazes.generate(kind, g, rnd);
                assertTrue(Paths.foundPath(new BreadthFirstSearch().steps(g)), kind + " produced an unsolvable maze");
            }
        }
    }

    @Test
    void walledOffTargetIsReportedAsUnreachable() {
        Grid g = new Grid(11, 21);
        Pos e = g.end();
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++)
                if (dr != 0 || dc != 0) g.setWall(new Pos(e.r() + dr, e.c() + dc), true);
        for (PathfindingAlgorithm alg : Paths.all())
            assertFalse(Paths.foundPath(alg.steps(g)), alg.name() + " claims a path through walls");
    }

    @Test
    void weightedCellsAreAvoidedWhenADetourIsCheaper() {
        Grid g = new Grid(11, 21);
        // a heavy band across the straight line between start and end, with a gap at the top
        for (int r = 1; r < g.rows; r++) g.setWeight(new Pos(r, 10), Grid.HEAVY);
        List<Pos> p = path(new Dijkstra().steps(g));
        assertFalse(p.isEmpty());
        assertTrue(cost(g, p) <= cost(g, path(new BreadthFirstSearch().steps(g))),
                "Dijkstra must never pay more than BFS");
    }
}
