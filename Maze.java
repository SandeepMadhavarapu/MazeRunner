/**
 * The maze grid: a 2-D array of {@link Cell} objects.
 *
 * <p>Responsible for:</p>
 * <ul>
 *   <li>Holding all cells and exposing them via {@link #grid}.</li>
 *   <li>Providing a bounds check ({@link #inBounds}).</li>
 *   <li>Carving passages between adjacent cells ({@link #removeWall}).</li>
 *   <li>Resetting A* state between runs ({@link #resetSearch}).</li>
 * </ul>
 *
 * <p>The maze is always square ({@code rows == cols}) in practice, but the
 * implementation supports rectangular grids.</p>
 */
public class Maze {

    public final int    rows;
    public final int    cols;
    public final Cell[][] grid;

    /** Top-left cell — the entrance. */
    public final Cell start;
    /** Bottom-right cell — the exit. */
    public final Cell end;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;

        grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c] = new Cell(r, c);

        start = grid[0][0];
        end   = grid[rows - 1][cols - 1];
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /** Returns {@code true} if (r, c) is a valid grid coordinate. */
    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    /**
     * Carves the shared wall between two adjacent cells.
     *
     * <p>Determines which walls to clear by comparing coordinates.
     * Both cells are updated symmetrically.</p>
     *
     * @param a first cell
     * @param b second cell (must be a direct neighbor of {@code a})
     */
    public void removeWall(Cell a, Cell b) {
        int dr = b.row - a.row;
        int dc = b.col - a.col;

        if      (dr == -1) { a.walls[Cell.N] = false;  b.walls[Cell.S] = false; }
        else if (dr ==  1) { a.walls[Cell.S] = false;  b.walls[Cell.N] = false; }
        else if (dc == -1) { a.walls[Cell.W] = false;  b.walls[Cell.E] = false; }
        else if (dc ==  1) { a.walls[Cell.E] = false;  b.walls[Cell.W] = false; }
        else throw new IllegalArgumentException(
                "Cells are not adjacent: " + a + " and " + b);
    }

    /**
     * Resets every cell's A* metadata and visual path flags.
     * Does NOT touch walls or {@code visited} — those belong to generation.
     */
    public void resetSearch() {
        for (Cell[] row : grid) {
            for (Cell c : row) {
                c.gScore   = Double.MAX_VALUE;
                c.fScore   = Double.MAX_VALUE;
                c.parent   = null;
                c.onPath   = false;
                c.explored = false;
            }
        }
    }
}
