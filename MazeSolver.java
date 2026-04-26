import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Solves a maze using the <strong>A★ (A-star) search algorithm</strong>.
 *
 * <h2>How A★ works</h2>
 * <p>A★ maintains an <em>open set</em> (priority queue) of cells to evaluate,
 * ordered by {@code f = g + h} where:</p>
 * <ul>
 *   <li>{@code g} — exact cost from start to this cell (steps walked so far).</li>
 *   <li>{@code h} — admissible heuristic: Manhattan distance to the goal.</li>
 * </ul>
 * <p>Because every step costs 1 and the heuristic never over-estimates,
 * A★ is guaranteed to find the <em>shortest</em> path.</p>
 *
 * <h2>Maze constraint</h2>
 * <p>In a perfect maze there is always exactly one path between any two cells,
 * so the solver will always succeed.  The visited cell set ({@link Cell#explored})
 * is saved for the renderer to visualise the search frontier.</p>
 */
public class MazeSolver {

    private final Maze maze;

    private int pathLength;     // steps in the solution path (including start/end)
    private int cellsExplored;  // cells popped from the open set

    // ── Constructor ──────────────────────────────────────────────────────────
    public MazeSolver(Maze maze) {
        this.maze = maze;
    }

    // ── Public API ───────────────────────────────────────────────────────────

    /**
     * Runs A★ from {@link Maze#start} to {@link Maze#end}.
     *
     * <p>After a successful call:
     * <ul>
     *   <li>All cells on the path have {@link Cell#onPath} set to {@code true}.</li>
     *   <li>All cells dequeued during search have {@link Cell#explored} set.</li>
     *   <li>{@link #getPathLength()} and {@link #getCellsExplored()} return stats.</li>
     * </ul>
     *
     * @return {@code true} if a path was found; {@code false} otherwise
     */
    public boolean solve() {
        maze.resetSearch();

        Cell start = maze.start;
        Cell end   = maze.end;

        // Min-heap ordered by fScore
        PriorityQueue<Cell> open = new PriorityQueue<>(
                (a, b) -> Double.compare(a.fScore, b.fScore));

        start.gScore = 0;
        start.fScore = heuristic(start, end);
        open.add(start);

        cellsExplored = 0;

        while (!open.isEmpty()) {
            Cell current = open.poll();

            // Goal reached — rebuild path and return
            if (current == end) {
                tracePath(current);
                return true;
            }

            // Skip stale entries (A* with re-insertion doesn't use a closed set flag
            // in the standard sense, but we use explored to skip finalized cells)
            if (current.explored) continue;
            current.explored = true;
            cellsExplored++;

            for (Cell neighbor : passableNeighbors(current)) {
                if (neighbor.explored) continue;

                double tentativeG = current.gScore + 1.0;
                if (tentativeG < neighbor.gScore) {
                    neighbor.parent = current;
                    neighbor.gScore = tentativeG;
                    neighbor.fScore = tentativeG + heuristic(neighbor, end);
                    open.add(neighbor); // re-insertion; stale entry handled above
                }
            }
        }

        return false; // Should never happen in a perfect maze
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /**
     * Manhattan distance — admissible because diagonal moves are not allowed
     * and every step costs exactly 1.
     */
    private double heuristic(Cell a, Cell b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
    }

    /**
     * Returns all neighbors reachable from {@code cell} (no wall blocking them).
     */
    private List<Cell> passableNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>(4);
        for (int dir = 0; dir < 4; dir++) {
            if (cell.walls[dir]) continue;          // wall is intact
            int nr = cell.row + Cell.DR[dir];
            int nc = cell.col + Cell.DC[dir];
            if (maze.inBounds(nr, nc))
                neighbors.add(maze.grid[nr][nc]);
        }
        return neighbors;
    }

    /**
     * Walks the parent chain from {@code end} back to {@code start},
     * marking each cell on the solution path and counting steps.
     */
    private void tracePath(Cell end) {
        pathLength = 0;
        Cell current = end;
        while (current != null) {
            current.onPath = true;
            pathLength++;
            current = current.parent;
        }
    }

    // ── Stats ────────────────────────────────────────────────────────────────

    /** Number of cells on the shortest path (inclusive of start and end). */
    public int getPathLength()    { return pathLength; }

    /** Number of cells popped from the open set during the last solve call. */
    public int getCellsExplored() { return cellsExplored; }

    /**
     * Search efficiency as a percentage: lower means A★ explored
     * proportionally fewer dead-end cells before finding the goal.
     *
     * @param totalCells total cells in the maze ({@code rows * cols})
     * @return percentage of cells explored (0–100)
     */
    public double efficiency(int totalCells) {
        return totalCells == 0 ? 0 : 100.0 * cellsExplored / totalCells;
    }
}
