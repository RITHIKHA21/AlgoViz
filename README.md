# AlgoViz: Algorithm Visualizer

A Java Swing desktop app that animates **sorting**, **pathfinding** (BFS, Dijkstra, A\*) and **data structures** (BST, Heap, Linked List) step by step. It has a speed slider and a step-by-step mode that can also go backwards.

> Java mini project. Pure Java 21 + Swing. No external libraries.

## Features

| Module | Algorithms | Status |
|---|---|---|
| Sorting | Bubble, Insertion, Selection, Merge, Quick, Heap | In progress |
| Pathfinding | BFS, Dijkstra, A\* on a grid where you click to draw walls | Planned |
| Data Structures | BST insert/delete/search, Min-Heap, Linked List | Planned |

- Play / Pause, Step forward, **Step back**, Reset
- Speed slider (about 5 ms to 500 ms per step)
- Colour legend: yellow = compare, red = write/swap, green = final position

## Run it

**Windows:** double-click `run.bat`, or:

```bat
run.bat
```

**macOS / Linux / Git Bash:**

```bash
./run.sh
```

You need JDK 17 or newer (`java -version`).

## Design

```
src/com/algoviz/
├── App.java                  entry point (starts Swing on the EDT)
├── core/
│   ├── StepView.java         "show me the state at step k": every visualizer implements this
│   └── PlaybackController    javax.swing.Timer-driven play/pause/step/speed, shared by all tabs
├── sorting/
│   ├── SortAlgorithm.java    Strategy interface: steps(int[]) -> List<SortStep>
│   ├── SortStep.java         COMPARE / SWAP / SET / SORTED events
│   ├── BubbleSort.java ...   one class per algorithm
│   └── SortPanel.java        paintComponent() bar chart that replays steps
└── ui/
    ├── MainFrame.java        JTabbedPane shell
    └── SortingTab.java       toolbar + panel wiring
```

**Key idea: record, then replay.** Each algorithm runs once, all at once, and records a list of
small *step* events. The UI never runs the algorithm live. It only replays the recorded steps
through a `javax.swing.Timer`. This keeps algorithm code free of any Swing or threading code, makes
step-back possible, and lets every algorithm plug into the same playback controls
(**Strategy pattern**).

## Roadmap

See [BUILD_PLAN.md](BUILD_PLAN.md): full feature list, architecture, design system and phased roadmap.
