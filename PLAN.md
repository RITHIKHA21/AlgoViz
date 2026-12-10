# AlgoViz build plan

Each phase ends with something you can demo. Commit after every checkbox.

## Phase 0: Foundation ✅ (done)
- [x] Repo, README, .gitignore, run scripts
- [x] `StepView` + `PlaybackController` (Timer, play/pause/step/back/reset/speed)
- [x] `SortAlgorithm` strategy + `SortStep` events + `SortPanel` bar chart
- [x] Bubble Sort working end to end

## Phase 1: Sorting (week 1)
- [ ] Insertion Sort (TODO stub already in `InsertionSort.java`)
- [ ] Selection Sort
- [ ] Merge Sort (uses `SortStep.set`, because merge writes values instead of swapping)
- [ ] Quick Sort (show the pivot in a distinct colour: add a `PIVOT` step type)
- [ ] Heap Sort
- [ ] Array-size slider (10–150) and a live comparisons/swaps counter
- [ ] Colour legend under the bars

## Phase 2: Pathfinding (week 2) ⭐ the "wow" tab
- [ ] `pathfinding/Grid`: cells of type EMPTY / WALL / START / END
- [ ] `GridPanel`: click and drag to draw or erase walls, drag the start and end cells
- [ ] `PathStep` events: VISIT(cell), FRONTIER(cell), PATH(cell)
- [ ] `PathfindingAlgorithm` strategy: `List<PathStep> steps(Grid g)`
- [ ] BFS → Dijkstra (add a "weight" brush, because without weights it behaves like BFS) → A\* (Manhattan heuristic)
- [ ] "Random maze" button (recursive backtracking) and a "Clear path" button
- [ ] Stats: nodes visited and path length, to show that A\* visits far fewer cells than BFS

## Phase 3: Data structures (week 3)
- [ ] `DsStep` events: HIGHLIGHT(node), INSERT, REMOVE, SWAP, MESSAGE(text)
- [ ] BST: insert, search, delete (all 3 cases), with a tree layout drawn using in-order x-positions
- [ ] Min-Heap: shown both as a tree and as an array, with sift-up and sift-down animated
- [ ] Linked List: insert at head, tail or index, delete, reverse (boxes with arrows)
- [ ] Input field + buttons ("Insert 42") instead of random data

## Phase 4: Polish and submission (week 4)
- [ ] Dark theme consistency, app icon, keyboard shortcuts (Space = play, ←/→ = step)
- [ ] Pseudocode side panel that highlights the current line (very impressive in a viva)
- [ ] JUnit tests: every sort returns a sorted array, and BFS and A\* find equal-length paths
- [ ] Package as a runnable `AlgoViz.jar`, and add it to a GitHub Release
- [ ] Screenshots + a GIF in the README, and a UML class diagram for the report

## Viva talking points
1. **Strategy pattern**: `SortAlgorithm` / `PathfindingAlgorithm`, where new algorithms need zero UI changes.
2. **Record/replay (Command-like events)**: makes step-back possible and keeps algorithms free of Swing code.
3. **EDT and `javax.swing.Timer`**: why we never call `Thread.sleep` inside the UI.
4. **`paintComponent` custom rendering**: overriding it, calling `super`, and triggering it with `repaint()`.
5. **Complexities**: be ready to give the time and space complexity of every algorithm shown.
