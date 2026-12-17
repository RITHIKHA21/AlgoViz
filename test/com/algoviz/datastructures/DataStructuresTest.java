package com.algoviz.datastructures;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Each structure is driven with random operations and compared with the matching java.util collection.
 * After every operation its own invariant (BST order, AVL balance, heap order) must still hold.
 */
class DataStructuresTest {

    private static void assertRecordsValidSteps(DataStructure.Run run) {
        assertFalse(run.steps().isEmpty(), "every operation should record at least one step");
        for (DsStep s : run.steps()) assertTrue(s.line() < run.code().length, "step points past the pseudocode");
    }

    private static void searchTreeMatchesTreeSet(boolean balanced) {
        Random rnd = new Random(balanced ? 2 : 1);
        for (int trial = 0; trial < 150; trial++) {
            SearchTree tree = new SearchTree(balanced);
            TreeSet<Integer> ref = new TreeSet<>();
            for (int op = 0; op < 60; op++) {
                int v = rnd.nextInt(60);
                boolean delete = rnd.nextInt(3) == 0;
                assertRecordsValidSteps(tree.run(delete ? "delete" : "insert", v, 0));
                if (delete) ref.remove(v);
                else if (ref.size() < tree.capacity()) ref.add(v);
                assertTrue(tree.checkInvariants(), (balanced ? "AVL" : "BST") + " invariant broken");
                assertEquals(new ArrayList<>(ref), tree.values());
            }
        }
    }

    @Test void bstBehavesLikeATreeSet() { searchTreeMatchesTreeSet(false); }

    @Test void avlStaysBalancedAndSorted() { searchTreeMatchesTreeSet(true); }

    @Test
    void avlKeepsSortedInsertsShallow() {
        SearchTree avl = new SearchTree(true);
        for (int v = 1; v <= 31; v++) avl.run("insert", v, 0);     // the worst case for a plain BST
        assertEquals("5", avl.statValue(), "31 nodes fit in a perfectly balanced tree of height 5");
    }

    @Test
    void minHeapBehavesLikeAPriorityQueue() {
        Random rnd = new Random(3);
        for (int trial = 0; trial < 150; trial++) {
            MinHeap heap = new MinHeap();
            PriorityQueue<Integer> ref = new PriorityQueue<>();
            for (int op = 0; op < 50; op++) {
                if (rnd.nextInt(3) == 0) {
                    heap.run("extract", 0, 0);
                    ref.poll();
                } else if (ref.size() < heap.capacity()) {
                    int v = rnd.nextInt(100);
                    heap.run("insert", v, 0);
                    ref.add(v);
                }
                assertTrue(heap.checkInvariants(), "heap order broken");
                assertEquals(ref.size(), heap.size());
                assertEquals(ref.isEmpty() ? "-" : String.valueOf(ref.peek()), heap.statValue());
            }
        }
    }

    @Test
    void linkedListBehavesLikeAnArrayList() {
        Random rnd = new Random(4);
        for (int trial = 0; trial < 150; trial++) {
            LinkedListDs list = new LinkedListDs();
            List<Integer> ref = new ArrayList<>();
            for (int op = 0; op < 40; op++) {
                int v = rnd.nextInt(20);
                boolean room = ref.size() < list.capacity();
                switch (rnd.nextInt(6)) {
                    case 0 -> { if (room) { list.run("head", v, 0); ref.add(0, v); } }
                    case 1 -> { if (room) { list.run("tail", v, 0); ref.add(v); } }
                    case 2 -> { if (room) { int i = rnd.nextInt(ref.size() + 1); list.run("at", v, i); ref.add(i, v); } }
                    case 3 -> { list.run("delete", v, 0); ref.remove(Integer.valueOf(v)); }
                    case 4 -> list.run("search", v, 0);
                    default -> { list.run("reverse", 0, 0); Collections.reverse(ref); }
                }
                assertEquals(ref, list.values());
            }
        }
    }

    @Test
    void stackIsLastInFirstOut() {
        StackDs s = new StackDs();
        for (int v = 1; v <= 3; v++) s.run("push", v, 0);
        assertEquals("3", s.statValue());
        s.run("pop", 0, 0);
        assertEquals("2", s.statValue());
        for (int v = 0; v < 20; v++) s.run("push", v, 0);
        assertEquals(s.capacity(), s.size(), "push past capacity must be refused, not overflow");
    }

    @Test
    void queueIsFirstInFirstOut() {
        QueueDs q = new QueueDs();
        for (int v = 1; v <= 3; v++) q.run("enqueue", v, 0);
        assertEquals("1", q.statValue());
        q.run("dequeue", 0, 0);
        assertEquals("2", q.statValue());
        q.clear();
        assertRecordsValidSteps(q.run("dequeue", 0, 0));            // underflow is explained, not thrown
        assertEquals(0, q.size());
    }
}
