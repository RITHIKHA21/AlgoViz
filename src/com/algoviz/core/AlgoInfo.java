package com.algoviz.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the info panel shows about an algorithm or data structure: a one-line summary,
 * labelled facts (complexities, stability, optimality) and pseudocode. Steps refer to
 * pseudocode lines by index, which is how the current line gets highlighted.
 */
public record AlgoInfo(String summary, List<Fact> facts, String[] code) {

    public record Fact(String label, String value) {}

    public static final AlgoInfo EMPTY = new AlgoInfo("", List.of(), new String[0]);

    public static Builder of(String summary) { return new Builder(summary); }

    public static final class Builder {
        private final String summary;
        private final List<Fact> facts = new ArrayList<>();
        private String[] code = new String[0];

        private Builder(String summary) { this.summary = summary; }

        public Builder fact(String label, String value) { facts.add(new Fact(label, value)); return this; }

        public Builder code(String... lines) { code = lines; return this; }

        public AlgoInfo build() { return new AlgoInfo(summary, List.copyOf(facts), code); }
    }
}
