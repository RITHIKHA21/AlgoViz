package com.algoviz.sorting;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The visualizer only ever sees the recorded steps, so these tests replay the steps exactly as SortPanel does
 * and check the result: if the replay sorts the array, what the user watches is a correct sort.
 */
class SortingTest {

    /** Apply SWAP and SET steps to a copy of the input, the same way the panel does. */
    private static int[] replay(int[] input, List<SortStep> steps, boolean[] sortedMarks) {
        int[] a = input.clone();
        for (SortStep s : steps) {
            switch (s.type()) {
                case SWAP -> { int t = a[s.i()]; a[s.i()] = a[s.j()]; a[s.j()] = t; }
                case SET -> a[s.i()] = s.value();
                case SORTED -> sortedMarks[s.i()] = true;
                default -> { }
            }
        }
        return a;
    }

    @TestFactory
    Stream<DynamicTest> everyAlgorithmSortsEveryKindOfInput() {
        return Sorts.all().stream().map(alg -> DynamicTest.dynamicTest(alg.name(), () -> {
            Random rnd = new Random(42);
            for (int trial = 0; trial < 200; trial++) {
                Sorts.Preset preset = Sorts.Preset.values()[trial % Sorts.Preset.values().length];
                int n = trial < 4 ? trial + 1 : 2 + rnd.nextInt(120);
                int[] input = Sorts.generate(preset, n, rnd);

                boolean[] green = new boolean[n];
                List<SortStep> steps = alg.steps(input);
                int[] result = replay(input, steps, green);

                int[] expected = input.clone();
                Arrays.sort(expected);
                assertArrayEquals(expected, result, alg.name() + " left the array unsorted (" + preset + ", n=" + n + ")");
                for (int i = 0; i < n; i++)
                    assertTrue(green[i], alg.name() + " never marked index " + i + " as sorted");
            }
        }));
    }

    @TestFactory
    Stream<DynamicTest> everyStepPointsAtARealPseudocodeLine() {
        return Sorts.all().stream().map(alg -> DynamicTest.dynamicTest(alg.name(), () -> {
            int lines = alg.info().code().length;
            for (SortStep s : alg.steps(Sorts.generate(Sorts.Preset.RANDOM, 40, new Random(7))))
                assertTrue(s.line() < lines, alg.name() + " step refers to line " + s.line() + " of " + lines);
        }));
    }

    @Test
    void recordingDoesNotChangeTheCallersArray() {
        int[] input = {5, 3, 9, 1, 7};
        int[] copy = input.clone();
        for (SortAlgorithm alg : Sorts.all()) alg.steps(input);
        assertArrayEquals(copy, input);
    }

    @Test
    void parseAcceptsCommasAndSpacesAndRejectsBadInput() {
        assertArrayEquals(new int[]{4, 8, 15, 16}, Sorts.parse("4, 8 15,16", 200));
        assertThrows(IllegalArgumentException.class, () -> Sorts.parse("4, banana", 200));
        assertThrows(IllegalArgumentException.class, () -> Sorts.parse("0, 5", 200));      // values must be 1-999
        assertThrows(IllegalArgumentException.class, () -> Sorts.parse("", 200));
    }
}
