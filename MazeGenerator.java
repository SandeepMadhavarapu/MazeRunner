import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Generates a <em>perfect</em> maze using iterative Depth-First Search
 * (also called Recursive Backtracking).
 *
 * <h2>Algorithm</h2>
 * <ol>
 *   <li>Start at the top-left cell; mark it visited and push onto a stack.</li>
 *   <li>While the stack is not empty:
 *     <ul>
 *       <li>Look at the current cell (stack top).</li>
 *       <li>If it has unvisited neighbors, pick one at random, carve the
 *           shared wall, mark the neighbor visited, and push it.</li>
 *       <li>Otherwise, pop (backtrack).</li>
 *     </ul>
 *   </li>
 * </ol>
 *
 * <p>Result: every cell is reachable from every other cell via <em>exactly
 * one</em> path — the defining property of a perfect maze.
 * The iterative form avoids {@link StackOverflowError} on large grids.</p>
 *
 * <p>After generation the entrance gap (north wall of start) and exit gap
 * (south wall of end) are opened for aesthetic display.</p>
 */
public class MazeGenerator {

    private final Maze   maze;
    private final Random rng;

    private int cellsVisited;   // stats

    // ── Constructor ──────────────────────────────────────────────────────────
    public MazeGenerator(Maze maze) {
        this(maze, new Random());
    }

    /** Constructor that accepts a seed — useful for reproducible mazes. */
    public MazeGenerator(Maze maze, long seed) {
        this(maze, new Random(seed));
    }

    private MazeGenerator(Maze maze, Random rng) {
        this.maze = maze;
        this.rng  = rng;
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Runs the DFS generator.  Mutates {@link Maze#grid} in place.
     * Safe to call multiple times (resets visited flags first).
     */
    public void generate() {
        // Reset visited flags in case this maze was generated before
        for (Cell[] row : maze.grid)
            for (Cell c : row)
                c.visited = false;

        Deque<Cell> stack = new ArrayDeque<>();
        Cell current = maze.start;
        current.visited = true;
        stack.push(current);
        cellsVisited = 1;

        while (!stack.isEmpty()) {
            List<Cell> neighbors = unvisitedNeighbors(current);

            if (neighbors.isEmpty()) {
                // Dead end — backtrack
                current = stack.pop();
            } else {
                // Carve into a random unvisited neighbor
                Cell next = neighbors.get(rng.nextInt(neighbors.size()));
                maze.removeWall(current, next);
                next.visited = true;
                cellsVisited++;
                stack.push(next);
                current = next;
            }
        }

        // Open entrance (top of start) and exit (bottom of end)
        maze.start.walls[Cell.N] = false;
        maze.end  .walls[Cell.S] = false;
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /** Returns all in-bounds, not-yet-visited neighbors of {@code c}. */
    private List<Cell> unvisitedNeighbors(Cell c) {
        List<Cell> list = new ArrayList<>(4);
        for (int dir = 0; dir < 4; dir++) {
            int nr = c.row + Cell.DR[dir];
            int nc = c.col + Cell.DC[dir];
            if (maze.inBounds(nr, nc) && !maze.grid[nr][nc].visited)
                list.add(maze.grid[nr][nc]);
        }
        // Shuffle for extra randomness (redundant with random pick, but explicit)
        Collections.shuffle(list, rng);
        return list;
    }

    // ── Stats ────────────────────────────────────────────────────────────────

    /** Number of cells visited during the last {@link #generate()} call. */
    public int getCellsVisited() { return cellsVisited; }
}
