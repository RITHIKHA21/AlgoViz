# AlgoViz: build plan and roadmap

> A desktop algorithm visualizer built with **pure Java 21 and Swing (Java2D)**. It uses no
> external libraries: the theme, components, icons, charts and animations are all drawn by hand.
> UI quality comes first. Every screen should look like a polished product, not a default Swing form.

Each milestone ends with something you can demo. **Commit and push after every checkbox.**

---

## 1. Vision

| Goal | What it means in practice |
|---|---|
| **Learn by watching** | Every algorithm runs step by step, with highlighted pseudocode, live counters and plain-English narration ("Comparing 42 and 17, so swap"). |
| **Control time** | Play, pause, step forward, **step back**, scrub with a timeline slider, change speed, all with keyboard shortcuts. |
| **Stand-out UI** | A custom dark "lab instrument" theme, a sidebar app shell, rounded cards, hand-drawn vector icons, smooth eased animations and a home dashboard. |
| **Compare** | Race two sorts side by side, and compare BFS with A\* on the same maze. |
| **Zero dependencies** | Only `java.*` and `javax.*`. It builds with plain `javac` and ships as a runnable `.jar` and a Windows `.exe` (via `jpackage`). |

---

## 2. Feature list (the full scope)

### App shell and UX
- Sidebar navigation (Home, Sorting, Pathfinding, Data Structures, Race Mode, About) using `CardLayout`
- Home dashboard: animated hero banner, one card per module, a "what's inside" stat strip
- Shared **playback bar**: play/pause, step back/forward, reset, **timeline scrubber**, speed control, step counter
- Right-hand **info panel**: pseudocode with the current line highlighted, a complexity card (best/avg/worst, space, stable?), live stats
- Narration line under the canvas that describes the current step in words
- Toast notifications ("Maze generated", "Path not found")
- Keyboard shortcuts: `Space` play/pause, `←`/`→` step, `R` reset, `N` new data, `1`–`5` switch module
- Optional sound: a tone whose pitch follows bar height (`javax.sound.sampled`), with a mute toggle
- Light and dark themes (stretch goal)

### Sorting
- Bubble, Insertion, Selection, Merge, Quick (pivot highlighted), Heap, Shell, Counting/Radix (stretch)
- Array size slider (5–200) and input presets: Random, Nearly sorted, Reversed, Few unique, Custom (typed list)
- Live counters: comparisons, swaps/writes, elapsed steps
- Bars with eased swap animation, value labels when the array is small, and a colour legend
- Completion "sweep" animation once the array is sorted

### Pathfinding
- Grid editor: draw and erase walls by click-dragging, drag the start and end cells, add weighted cells with a weight brush
- BFS, DFS, Dijkstra, A\* (Manhattan heuristic), Greedy Best-First
- Maze generators: recursive backtracking, recursive division, random scatter
- Animated cell "pop" when visited, with the frontier and the visited set in distinct colours and the final path traced
- Stats: nodes visited, path length, path cost

### Data structures
- BST: insert, search and delete (all 3 cases), plus in/pre/post-order traversal animations
- AVL tree with rotations (stretch goal)
- Min-heap shown as a tree and as an array at the same time, with sift-up and sift-down
- Linked list: insert at head, tail or index, delete, reverse (boxes with arrows)
- Stack and queue (push, pop, enqueue, dequeue)
- Input box with action buttons ("Insert 42"), plus a "Random 10" button

### Race mode (the showpiece)
- Two or four sorting panels running the **same input** at the same time, with a finish order and step counts
- Split-screen pathfinding: two algorithms on the same maze

### Quality and delivery
- JUnit 5 tests run with the console launcher jar: every sort gives sorted output, and BFS/Dijkstra/A\* find paths of equal length on unweighted grids
- `AlgoViz.jar` (runnable) and `AlgoViz.exe` installer via `jpackage`, both attached to a GitHub Release
- README with screenshots and a GIF, a UML class diagram, and a viva Q&A sheet

---

## 3. Architecture

```
src/com/algoviz/
├── App.java                     entry point: installs the theme, starts on the EDT
├── core/                        engine shared by every module (no UI widgets)
│   ├── StepView.java            "show the state after k steps"
│   ├── PlaybackController.java  Timer-driven play/pause/step/seek/speed
│   ├── Narrated.java            a step that can describe itself in words
│   └── Anim.java                easing functions + a small Timer-based tween helper
├── ui/
│   ├── theme/                   design system
│   │   ├── Theme.java           colour tokens, fonts, spacing, radii
│   │   └── Icons.java           vector icons drawn with Java2D (play, pause, step...)
│   ├── components/              custom-painted widgets
│   │   ├── RoundedButton, IconButton, Card, Chip, ModernSlider, Toast...
│   │   ├── PlaybackBar.java     the shared transport controls
│   │   └── InfoPanel.java       pseudocode + complexity + stats
│   ├── shell/
│   │   ├── MainFrame.java       sidebar + CardLayout content area
│   │   ├── Sidebar.java         nav items with hover and selected states
│   │   └── HomeView.java        dashboard
│   └── views/                   one screen per module
│       ├── SortingView, PathfindingView, DataStructuresView, RaceView, AboutView
├── sorting/                     algorithms + SortStep + SortPanel (canvas)
├── pathfinding/                 Grid, PathStep, algorithms, mazes, GridPanel
└── datastructures/              DsStep, BST/Heap/List models, DsPanel
```

**Rules that keep it clean**
1. **Record, then replay.** Algorithms never touch Swing. They return `List<Step>`, and the UI replays it. That is what makes step-back and scrubbing possible.
2. **Strategy pattern.** A new algorithm is one class plus one line of registration, with no UI changes.
3. **Design tokens only.** No `new Color(...)` outside `Theme`. Components read colours, fonts and radii from the theme, so restyling the whole app is a one-file change.
4. **EDT discipline.** `javax.swing.Timer` drives all motion, and `Thread.sleep` is never called on the UI thread.

---

## 4. Visual design direction

**Theme: "lab instrument".** A deep charcoal-navy canvas with luminous signal colours, like an oscilloscope.

| Token | Colour | Use |
|---|---|---|
| `BG` | `#0E1016` | window background |
| `SURFACE` | `#161A23` | sidebar, cards |
| `SURFACE_HI` | `#1E2330` | hover, inputs |
| `BORDER` | `#2A3040` | hairlines |
| `TEXT` | `#E7EAF2` | primary text |
| `TEXT_MUTED` | `#8A92A6` | labels |
| `ACCENT` | `#35E0B0` | phosphor teal: primary actions, sorted, path |
| `AMBER` | `#FFB547` | compare, frontier |
| `CORAL` | `#FF5D73` | swap/write, walls being drawn |
| `VIOLET` | `#9B7BFF` | pivot, special nodes |
| `BAR` | `#3B4B6E → #5A6F9E` | idle bars (vertical gradient) |

- **Type:** Segoe UI (falls back to SansSerif) for the UI, Consolas (falls back to Monospaced) for pseudocode and numbers
- **Shape:** 10–14 px radii, 8 px spacing grid, 1 px borders, no default Swing bevels
- **Motion:** 120–250 ms ease-out-cubic for hover and selection, eased bar swaps, a sweep when sorting finishes

---

## 5. Roadmap

### Phase 0: Foundation ✅
- [x] Repo, README, .gitignore, run scripts
- [x] `StepView` + `PlaybackController`
- [x] `SortAlgorithm` strategy + `SortStep` + `SortPanel`
- [x] Bubble Sort end to end

### Phase 1: Design system and app shell 🎨 (UI first)
- [x] 1.1 `Theme` tokens + global `UIManager` defaults (dark everything, including tooltips and scrollbars)
- [x] 1.2 `Icons`: vector play, pause, step, reset, shuffle, and the nav icons
- [x] 1.3 Custom components: `RoundedButton`, `IconButton`, `Card`, `Chip`, `ModernSlider`
- [x] 1.4 `MainFrame` with `Sidebar` + `CardLayout` (replaces `JTabbedPane`)
- [x] 1.5 `HomeView` dashboard with module cards and an animated hero
- [x] 1.6 `PlaybackBar` (shared transport + timeline scrubber) and keyboard shortcuts
- [x] 1.7 Move Sorting onto the new shell, and restyle `SortPanel` (gradient bars, rounded tops, glow on the active pair)

### Phase 2: Sorting, complete
- [x] 2.1 Insertion Sort
- [x] 2.2 Selection Sort
- [x] 2.3 Merge Sort (uses `SET`)
- [x] 2.4 Quick Sort + `PIVOT` step type
- [x] 2.5 Heap Sort
- [x] 2.6 Shell Sort + Radix Sort (LSD, non-comparison)
- [x] 2.7 Size slider, input presets, custom input
- [x] 2.8 Live counters + legend
- [x] 2.9 `InfoPanel`: pseudocode line highlighting + complexity card
- [x] 2.10 Narration line, and the eased swap animation + completion sweep
- [x] 2.11 Sound toggle (stretch)

### Phase 3: Pathfinding ⭐
- [x] 3.1 `Grid` model + `GridPanel` editor (walls, drag start/end, weights)
- [x] 3.2 `PathStep` + `PathfindingAlgorithm` strategy
- [x] 3.3 BFS, then DFS
- [x] 3.4 Dijkstra (weights), A\*, Greedy Best-First
- [x] 3.5 Maze generators (backtracking, recursive division)
- [x] 3.6 Cell-pop animation, path tracing, stats card

### Phase 4: Data structures
- [x] 4.1 `DsStep` events + `DsPanel` tree/box renderer with animated node movement
- [x] 4.2 BST: insert, search, delete, traversals
- [x] 4.3 Min-heap: tree + array view
- [x] 4.4 Linked list
- [x] 4.5 Stack and queue
- [x] 4.6 AVL rotations (stretch)

### Phase 5: Race mode
- [x] 5.1 Side-by-side sorting race (2 or 4 lanes, same input, finish order)
- [x] 5.2 Split-screen pathfinding comparison

### Phase 6: Polish, testing, release
- [x] 6.1 About page, app icon, splash screen
- [x] 6.2 JUnit 5 tests (sorts, pathfinding equivalence)
- [x] 6.3 `build.bat` → `AlgoViz.jar`, and `jpackage` → self-contained app folder (47 MB, own runtime)
- [x] 6.4 README screenshots, UML diagram (Mermaid). GitHub Release v1.0: done on the website (attach dist/AlgoViz.jar)
- [x] 6.5 Viva prep sheet (private, VIVA_PREP.md)

---

## 6. Workflow

- One milestone at a time: build, run (`run.bat`), commit, push.
- Commit messages describe the change, e.g. `Add Theme tokens and dark UIManager defaults`.
- The core algorithm logic in each module is written by you (learning mode). Claude prepares the surrounding code and a TODO.

## 7. Viva talking points

1. **Strategy pattern**: `SortAlgorithm` / `PathfindingAlgorithm` / `DsOperation`.
2. **Record/replay (Command-style events)**: step-back, scrubbing, race mode, and algorithms with no Swing code in them.
3. **EDT and `javax.swing.Timer`**: why we never call `Thread.sleep` on the UI thread.
4. **Custom painting**: `paintComponent`, `Graphics2D`, antialiasing, gradients, `RoundRectangle2D`.
5. **Design tokens**: one `Theme` class drives the whole look.
6. **Complexities**: time and space for every algorithm shown, plus why A\* beats BFS when its heuristic is admissible.
