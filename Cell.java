/**
 * A single cell in the maze grid.
 *
 * <p>Walls are stored as a 4-element boolean array indexed by the direction
 * constants {@link #N}, {@link #E}, {@link #S}, {@link #W}.
 * {@code true} means the wall is intact; {@code false} means it has been
 * carved away (passage open).</p>
 *
 * <p>The cell also carries lightweight A* search metadata ({@code gScore},
 * {@code fScore}, {@code parent}) and visual-state flags ({@code visited},
 * {@code explored}, {@code onPath}) used by the generator and renderer.</p>
 */
public class Cell {

    // ── Direction constants ──────────────────────────────────────────────────
    public static final int N = 0;
    public static final int E = 1;
    public static final int S = 2;
    public static final int W = 3;

    // ── Grid coordinates (immutable after construction) ──────────────────────
    public final int row;
    public final int col;

    // ── Maze structure ───────────────────────────────────────────────────────
    /** walls[N/E/S/W] == true  →  wall is intact (no passage). */
    public boolean[] walls = { true, true, true, true };

    // ── Generator state ──────────────────────────────────────────────────────
    /** Marked true the first time DFS visits this cell during generation. */
    public boolean visited = false;

    // ── Solver / renderer state ──────────────────────────────────────────────
    /** True once A* has finalized (popped from open set) this cell. */
    public boolean explored = false;
    /** True for every cell on the reconstructed shortest path. */
    public boolean onPath   = false;

    // ── A* search metadata ───────────────────────────────────────────────────
    /** Cost from start along the best known path so far (g-score). */
    public double gScore = Double.MAX_VALUE;
    /** Estimated total cost through this cell (f = g + h). */
    public double fScore = Double.MAX_VALUE;
    /** Back-pointer used to reconstruct the solution path. */
    public Cell   parent = null;

    // ── Constructor ──────────────────────────────────────────────────────────
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    /**
     * Returns the opposite of the given direction.
     * Useful when carving walls: removing the S wall of cell A also removes
     * the N wall of the cell directly below.
     *
     * @param dir one of {@link #N}, {@link #E}, {@link #S}, {@link #W}
     * @return the opposite direction
     */
    public static int opposite(int dir) {
        return (dir + 2) % 4;
    }

    /** Row-delta for each direction (index matches N/E/S/W constants). */
    public static final int[] DR = { -1, 0, 1, 0 };
    /** Column-delta for each direction. */
    public static final int[] DC = {  0, 1, 0, -1 };

    @Override
    public String toString() {
        return "Cell(" + row + "," + col + ")";
    }
}
