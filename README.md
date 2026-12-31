# AlgoViz: Algorithm Lab

An interactive desktop lab for **watching algorithms think**. You can play, pause, step and scrub backwards through
8 sorting algorithms, 5 pathfinding algorithms and 6 data structures. Each one comes with narration, live
pseudocode highlighting and complexity facts.

> Java mini project · **Pure Java 21 + Swing / Java2D** · **0 external libraries** · ~6,700 lines · 29 JUnit tests

**[▶ Try it in your browser](https://algoviz-opal.vercel.app)** (the first load can take about a minute)

![Sorting](docs/sorting.png)

## Features

| Module | What you can do |
|---|---|
| **Sorting** | Bubble, Insertion, Selection, Merge, Quick, Heap, Shell, Radix (LSD). Choose random, nearly sorted, reversed or few-unique input, from 5 to 200 bars, or type your own numbers. Comparison and write counters, and an optional sound for every value. |
| **Pathfinding** | BFS, DFS, Dijkstra, A\*, Greedy best-first on a grid you draw on: walls, weighted cells (×5), and draggable start and target. Four board generators (backtracker maze, recursive division, random walls, weighted terrain). Edit the board after a run and it re-runs live. |
| **Data Structures** | BST, AVL tree (animated LL/RR/LR/RL rotations), min-heap (tree and array side by side), linked list (insert at index, delete, search, an animated pointer-flipping reverse), stack, queue. Nodes glide to their new positions. |
| **Race Mode** | A 4-lane sorting race on identical input, or a pathfinding duel on one shared board. One clock drives every lane, and finish places are ranked by exact step count. |

**Everywhere:** play / pause / step back / step forward / reset, a timeline scrubber, speed from 600 ms to 0.5 ms per step,
narration of every step, highlighted pseudocode, and keyboard shortcuts.

| | |
|---|---|
| ![Pathfinding](docs/pathfinding.png) | ![Data structures](docs/data-structures.png) |
| ![Race mode](docs/race.png) | ![Home](docs/home.png) |

## Run it

You need **JDK 21+** (`java -version`).

| | |
|---|---|
| Run from source (Windows) | double-click **`run.bat`** |
| Run from source (macOS / Linux / Git Bash) | `./run.sh` |
| Run the tests | **`test.bat`** (downloads the JUnit runner into `lib/` on first run) |
| Build release files | **`build.bat`** creates `dist/AlgoViz.jar` and `dist/AlgoViz/AlgoViz.exe` (self-contained, no Java needed) |

Add `--no-splash` to skip the launch screen.

### Keyboard

| Key | Action |
|---|---|
| `Space` | play / pause |
| `←` `→` | step back / forward |
| `R` | reset to step 0 |
| `N` | new array (Sorting) |
| `Ctrl+1` … `Ctrl+6` | switch page |

## Web version

The [live demo](https://algoviz-opal.vercel.app) runs the same Swing app in the browser with [CheerpJ](https://cheerpj.com)
(free for personal and educational use) and is hosted on Vercel. It plays back more slowly than the desktop app, and draws
shapes without anti-aliasing to keep it usable.

After changing the code, rebuild `web/AlgoViz.jar` for Java 17 and redeploy:

```
javac -encoding UTF-8 --release 17 -d out-web @sources.txt    # sources.txt is created by build.bat
jar --create --file web/AlgoViz.jar --main-class com.algoviz.App -C out-web .
cd web && vercel deploy --prod
```

## How it works: record → replay → render

1. **Record.** The algorithm runs once on a copy of the data and returns a list of small immutable steps
   (`COMPARE 3 7`, `SWAP 3 7`, `VISIT (4,9)`, a snapshot after a rotation, …). Algorithm classes contain no Swing code.
2. **Replay.** `PlaybackController` walks that list on a `javax.swing.Timer`. Every visualizer implements
   `StepView.showStep(k)`, so seeking to any step rebuilds the state from steps `0..k`. This is why stepping **backwards**
   and scrubbing come for free.
3. **Render.** Panels paint the state with Java2D and tween every change (eased swaps, nodes gliding by stable id,
   cells popping in), so the motion itself explains what changed.

### Design patterns

| Pattern | Where |
|---|---|
| **Strategy** | `SortAlgorithm`, `PathfindingAlgorithm`, `DataStructure`: views work with any implementation |
| **Template Method** | `BestFirstSearch`: Dijkstra, A\* and Greedy only override `priority(g, h)` |
| **Observer** | `PlaybackController` change listeners update stats, code highlight and narration |
| **Memento-style snapshots** | `DsSnapshot`: data-structure steps carry immutable snapshots with stable node ids |
| **Registry** | `Sorts.all()`, `Paths.all()`: one line adds an algorithm everywhere, including Race Mode |

### Class diagram (core)

```mermaid
classDiagram
    direction LR
    class StepView {
        <<interface>>
        +stepCount() int
        +showStep(k)
    }
    class PlaybackController {
        -Timer timer
        +play() pause() seek(k)
        +setDelayMs(ms)
        +addChangeListener(r)
    }
    class SortAlgorithm {
        <<interface>>
        +name() String
        +steps(int[]) List~SortStep~
        +info() AlgoInfo
    }
    class PathfindingAlgorithm {
        <<interface>>
        +steps(Grid) List~PathStep~
    }
    class BestFirstSearch {
        <<abstract>>
        #priority(g, h) int
    }
    class DataStructure {
        <<interface>>
        +ops() List~Op~
        +run(op, value, index) Run
        +snapshot() DsSnapshot
    }
    PlaybackController --> StepView : drives
    StepView <|.. SortPanel
    StepView <|.. GridPanel
    StepView <|.. DsPanel
    SortPanel --> SortAlgorithm : replays
    GridPanel --> PathfindingAlgorithm : replays
    DsPanel --> DataStructure : replays
    PathfindingAlgorithm <|.. BestFirstSearch
    PathfindingAlgorithm <|.. BreadthFirstSearch
    PathfindingAlgorithm <|.. DepthFirstSearch
    BestFirstSearch <|-- Dijkstra
    BestFirstSearch <|-- AStar
    BestFirstSearch <|-- GreedyBestFirst
    SortAlgorithm <|.. BubbleSort
    SortAlgorithm <|.. MergeSort
    SortAlgorithm <|.. QuickSort
    DataStructure <|.. SearchTree
    DataStructure <|.. MinHeap
    DataStructure <|.. LinkedListDs
```

### Project layout

```
src/com/algoviz/
├── App.java                 entry point: theme, splash, main window (all on the EDT)
├── core/                    StepView, PlaybackController, Anim (easing), AlgoInfo, Sound
├── sorting/                 8 algorithms, SortStep, Sorts (registry + input presets), SortPanel
├── pathfinding/             Grid, 5 algorithms, Mazes (4 generators), Paths (registry + stats), GridPanel
├── datastructures/          SearchTree (BST/AVL), MinHeap, LinkedListDs, StackDs, QueueDs, DsSnapshot, DsPanel
└── ui/
    ├── theme/               Theme (colour + font tokens), Icons (vector glyphs drawn in code)
    ├── components/          custom-painted controls: RoundedButton, Dropdown, Segmented, ModernSlider,
    │                        PlaybackBar, InfoPanel, CodeView, Toast, Toggle, …
    ├── shell/               MainFrame, Sidebar, Splash
    └── views/               Home, Sorting, Pathfinding, Data Structures, Race, About
test/com/algoviz/            JUnit 5: replayed sorts are sorted, pathfinders agree, structure invariants hold
```

### Testing

`test.bat` runs 29 JUnit 5 tests. They check what the user actually sees by **replaying the recorded steps**:

- every sort, on hundreds of random, reversed, nearly-sorted and few-unique inputs, ends sorted with every bar marked done;
- on 120 generated boards, all pathfinders agree on reachability, Dijkstra and A\* find equally cheap paths, and BFS
  matches Dijkstra's length on unweighted boards; generated mazes are always solvable;
- BST, AVL, heap and linked list are driven with random operations against `TreeSet`, `PriorityQueue` and `ArrayList`,
  and their invariants (BST ordering, AVL balance, heap order) are checked after every operation.

## Roadmap

See [BUILD_PLAN.md](BUILD_PLAN.md) for the full plan, design system and phase checklist.
