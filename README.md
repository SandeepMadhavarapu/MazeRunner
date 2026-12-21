# 🌀 MazeRunner

<!-- atlas:overview -->
![A star solution traced through a 28 by 13 maze](docs/walkthrough.gif)

The animation traces the final route from the Java A* solver. Run the generator with seed `2027` on a 13-row, 28-column grid to reproduce this maze.

[**Project guide ↗**](https://sandeepmadhavarapu.github.io/SandeepMadhavarapu/atlas/#0/14) · [A* solver](MazeSolver.java) · [Other projects](https://sandeepmadhavarapu.github.io/SandeepMadhavarapu/atlas/)

<details>
<summary>Find a path through a generated maze.</summary>

Iterative DFS carves a perfect maze. A-star searches for a route.

**Evidence** — A terminal visualization runs in pure Java.

**Limits** — A perfect maze has one solution. Search costs depend on the maze.

**Try it** — Run javac *.java and java Main from the source directory.

</details>
<!-- /atlas:overview -->

**Compare the algorithms.** DFS builds the corridors. A★ searches the resulting maze using path cost and estimated distance. Try a narrow maze, then a wider one, and compare the explored area with the final route.

A terminal-based maze generator and pathfinder written in pure Java — no external libraries required.

```
  ╔╦╗╔═╗╔═╗╔═╗  ╦═╗╦ ╦╔╗╔╔╗╔╔═╗╦═╗
  ║║║╠═╣╔═╝║╣   ╠╦╝║ ║║║║║║║║╣ ╠╦╝
  ╩ ╩╩ ╩╚═╝╚═╝  ╩╚═╚═╝╝╚╝╝╚╝╚═╝╩╚═
  ─── DFS Generation  ·  A★ Pathfinding ───
```

---

## What it does

1. **Generates** a perfect maze (every cell connected, exactly one path between any two cells) using iterative **Depth-First Search** (recursive backtracking).
2. **Displays** the raw maze in full ANSI 256-color in your terminal.
3. **Solves** it using **A★ search** with a Manhattan distance heuristic.
4. **Overlays** the solution path and A★ explored cells on the maze, then prints a stats panel.
5. **Loops** — press Enter to generate and solve a fresh maze; `q` to quit.

---

## Features

| Feature | Detail |
|---|---|
| **Perfect maze** | Guaranteed by DFS — no loops, no isolated cells |
| **Optimal path** | A★ + admissible heuristic → shortest path guaranteed |
| **Color rendering** | ANSI 256-color: walls (navy), explored (teal), path (amber), start (green), end (red) |
| **Stats panel** | Total cells, cells explored, path length, A★ efficiency %, gen/solve time |
| **Replay loop** | Generate → view → solve → repeat without restarting |
| **Configurable size** | 5 to 50; defaults to 15 |
| **Zero dependencies** | Pure Java, standard library only |

---

## Quick start

```bash
# Clone and enter the directory
git clone https://github.com/SandeepMadhavarapu/MazeRunner.git
cd MazeRunner

# Compile (Java 11+)
javac *.java

# Run
java Main
```

Requires Java 11 or later.  
Works best in a terminal that supports ANSI 256-color codes:
- macOS Terminal / iTerm2 ✅
- Windows Terminal ✅
- Most Linux terminals ✅
- IntelliJ / VS Code terminal ✅

---

## How the algorithms work

### Maze Generation — Iterative DFS

Also called *recursive backtracking*, this algorithm carves passages through the grid using a stack:

```
1. Pick the start cell; mark visited; push to stack.
2. While the stack is not empty:
   a. Look at the current cell (stack top).
   b. If it has unvisited neighbors → pick one at random,
      remove the shared wall, mark visited, push, continue.
   c. Otherwise (dead end) → pop (backtrack).
```

Result: a **spanning tree** of the grid — exactly one path between any two cells.  
The iterative form avoids `StackOverflowError` on large grids.

### Pathfinding — A★ Search

A★ is a best-first search guided by a *heuristic estimate* of the remaining cost:

```
f(n) = g(n) + h(n)
  g(n) — exact steps from start to n
  h(n) — Manhattan distance from n to goal (admissible: never over-estimates)
```

The priority queue always expands the node with the lowest `f`. Because every step costs 1 and `h` is admissible, A★ is guaranteed to find the **shortest path**.

---

## Project structure

```
MazeRunner/
├── Cell.java           — grid cell: walls, A* metadata, visit flags
├── Maze.java           — 2-D cell grid + wall-removal + search reset
├── MazeGenerator.java  — iterative DFS perfect maze generation
├── MazeSolver.java     — A* shortest-path solver
├── Renderer.java       — ANSI 256-color terminal renderer
└── Main.java           — entry point, interactive loop
```

---

## Sample output (with color in your terminal)

```
  ╔╦╗╔═╗╔═╗╔═╗  ╦═╗╦ ╦╔╗╔╔╗╔╔═╗╦═╗
  ...
  Generated in 1 ms — press Enter to solve...

  [dark blue walls, amber solution path, teal explored cells]

  ┌──────────────────────────────────────┐
  │              STATISTICS              │
  ├──────────────────────────────────────┤
  │  Total cells         225             │
  │  Cells explored      103  (45.8%)    │
  │  Solution length      81  steps      │
  │  A★ efficiency      45.8%  searched  │
  │  Gen time              1  ms         │
  │  Solve time            0  ms         │
  └──────────────────────────────────────┘
```

---

## Concepts demonstrated

- **Data Structures:** Stack (DFS), Priority Queue (A★), 2-D arrays
- **Algorithms:** Randomized DFS, A★ with admissible heuristic
- **OOP Design:** Single-responsibility classes, clean separation of logic and rendering
- **Java Features:** Generics, `ArrayDeque`, `PriorityQueue`, ANSI escape codes, `StringBuilder` buffering

---

## License

MIT
