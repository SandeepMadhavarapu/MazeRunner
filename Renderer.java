/**
 * Renders a {@link Maze} to the terminal using ANSI 256-color escape codes
 * and Unicode block characters.
 *
 * <h2>Rendering model</h2>
 * <p>Each maze cell occupies a 2-character-wide block in the output.
 * The full output grid is {@code (2R+1)} rows × {@code (2C+1)} columns of
 * 2-char blocks, where R and C are the maze dimensions:</p>
 *
 * <pre>
 *  r\c   0    1    2    3    4     (block coordinates, each = 2 terminal chars)
 *   0  [COR][H-W][COR][H-W][COR]  ← top border (r even)
 *   1  [V-W][CEL][V-W][CEL][V-W]  ← first cell row (r odd)
 *   2  [COR][H-W][COR][H-W][COR]  ← horizontal wall row (r even)
 *   3  [V-W][CEL][V-W][CEL][V-W]  ← second cell row
 *   4  [COR][H-W][COR][H-W][COR]  ← bottom border
 * </pre>
 *
 * <ul>
 *   <li><b>COR</b> — corner pillar, always a wall.</li>
 *   <li><b>H-W</b> — horizontal wall segment (carved if the cell above has no S wall).</li>
 *   <li><b>V-W</b> — vertical wall segment (carved if the cell left has no E wall).</li>
 *   <li><b>CEL</b> — cell interior; color depends on state.</li>
 * </ul>
 *
 * <h2>Color legend</h2>
 * <table border="1">
 *   <tr><th>Color</th><th>Meaning</th></tr>
 *   <tr><td>Dark blue</td><td>Wall</td></tr>
 *   <tr><td>Green</td><td>Start cell (S)</td></tr>
 *   <tr><td>Red</td><td>End cell (E)</td></tr>
 *   <tr><td>Gold / yellow</td><td>Solution path (·)</td></tr>
 *   <tr><td>Dark teal</td><td>A★ explored (searched but not on path)</td></tr>
 *   <tr><td>Very dark grey</td><td>Unvisited corridor</td></tr>
 * </table>
 */
public class Renderer {

    // ── ANSI escape sequences ────────────────────────────────────────────────
    private static final String RESET   = "\u001B[0m";
    private static final String BOLD    = "\u001B[1m";
    private static final String FG_BLK  = "\u001B[30m";
    private static final String FG_WHT  = "\u001B[37m";

    // 256-color backgrounds  \u001B[48;5;<n>m
    private static final String BG_WALL  = "\u001B[48;5;17m";   // deep navy
    private static final String BG_OPEN  = "\u001B[48;5;234m";  // near-black grey
    private static final String BG_PATH  = "\u001B[48;5;214m";  // bright amber
    private static final String BG_EXP   = "\u001B[48;5;23m";   // dark teal
    private static final String BG_START = "\u001B[48;5;28m";   // forest green
    private static final String BG_END   = "\u001B[48;5;124m";  // crimson

    // 2-character blocks (every block is the same width for alignment)
    private static final String W2 = "  "; // two spaces — filled by background

    /** Clears the screen and moves cursor home. */
    public static final String CLEAR = "\u001B[2J\u001B[H";

    // ── Banner ───────────────────────────────────────────────────────────────

    /**
     * Prints a styled ASCII-art banner to stdout.
     */
    public static void printBanner() {
        String cy = "\u001B[36m";
        String ye = "\u001B[33m";
        System.out.println(BOLD + cy +
            "  ╔╦╗╔═╗╔═╗╔═╗  ╦═╗╦ ╦╔╗╔╔╗╔╔═╗╦═╗" + RESET);
        System.out.println(BOLD + cy +
            "  ║║║╠═╣╔═╝║╣   ╠╦╝║ ║║║║║║║║╣ ╠╦╝" + RESET);
        System.out.println(BOLD + cy +
            "  ╩ ╩╩ ╩╚═╝╚═╝  ╩╚═╚═╝╝╚╝╝╚╝╚═╝╩╚═" + RESET);
        System.out.println(BOLD + ye +
            "  ─── DFS Generation  ·  A★ Pathfinding  ─── " + RESET);
        System.out.println();
    }

    // ── Main render ──────────────────────────────────────────────────────────

    /**
     * Renders the entire maze grid to stdout.
     *
     * <p>The method builds the full string in a {@link StringBuilder} and
     * flushes it in one {@code print} call to avoid visible line-by-line
     * flickering.</p>
     *
     * @param maze the maze to render (may have solved/explored state set)
     */
    public static void render(Maze maze) {
        int R = maze.rows;
        int C = maze.cols;

        StringBuilder sb = new StringBuilder(
                (2 * R + 1) * (2 * C + 1) * 16); // rough capacity pre-allocation

        for (int r = 0; r <= 2 * R; r++) {
            sb.append("  "); // left margin
            for (int c = 0; c <= 2 * C; c++) {
                sb.append(block(r, c, maze));
            }
            sb.append(RESET).append('\n');
        }

        System.out.print(sb);
    }

    // ── Block resolver ───────────────────────────────────────────────────────

    /**
     * Returns the 2-char ANSI-coloured string for block position (r, c) in the
     * output grid.
     *
     * @param r block row index (0 … 2R)
     * @param c block column index (0 … 2C)
     */
    private static String block(int r, int c, Maze maze) {
        int R = maze.rows;
        int C = maze.cols;
        boolean rEven = (r % 2 == 0);
        boolean cEven = (c % 2 == 0);

        // ── Corner pillar — always a wall ────────────────────────────────────
        if (rEven && cEven) return RESET + BG_WALL + W2;

        // ── Horizontal segment (even r, odd c) ───────────────────────────────
        if (rEven) {
            int cellCol = (c - 1) / 2;

            // Top outer border — respect the open entrance gap
            if (r == 0) {
                return maze.grid[0][cellCol].walls[Cell.N]
                        ? RESET + BG_WALL + W2
                        : passageBlock(null, maze.grid[0][cellCol]);
            }
            // Bottom outer border — respect the open exit gap
            if (r == 2 * R) {
                return maze.grid[R - 1][cellCol].walls[Cell.S]
                        ? RESET + BG_WALL + W2
                        : passageBlock(maze.grid[R - 1][cellCol], null);
            }
            // Interior horizontal wall between rows (r/2-1) and (r/2)
            int rowAbove = r / 2 - 1;
            Cell above = maze.grid[rowAbove][cellCol];
            Cell below = maze.grid[rowAbove + 1][cellCol];
            return above.walls[Cell.S]
                    ? RESET + BG_WALL + W2
                    : passageBlock(above, below);
        }

        // ── Vertical segment (odd r, even c) ─────────────────────────────────
        if (cEven) {
            // Left / right outer border — always walls
            if (c == 0 || c == 2 * C) return RESET + BG_WALL + W2;

            int cellRow = (r - 1) / 2;
            int colLeft = c / 2 - 1;
            Cell left  = maze.grid[cellRow][colLeft];
            Cell right = maze.grid[cellRow][colLeft + 1];
            return left.walls[Cell.E]
                    ? RESET + BG_WALL + W2
                    : passageBlock(left, right);
        }

        // ── Cell interior (odd r, odd c) ─────────────────────────────────────
        int cellRow = (r - 1) / 2;
        int cellCol = (c - 1) / 2;
        return cellBlock(maze.grid[cellRow][cellCol], maze);
    }

    /**
     * Chooses the background colour for an open wall/passage segment based on
     * the visual state of the two cells it connects.
     *
     * <ul>
     *   <li>Both cells on path → path colour (makes path visually continuous).</li>
     *   <li>Either cell explored → explored colour.</li>
     *   <li>Otherwise → open (dark) colour.</li>
     * </ul>
     *
     * @param a first cell (may be {@code null} for border entrance/exit gaps)
     * @param b second cell (may be {@code null})
     */
    private static String passageBlock(Cell a, Cell b) {
        boolean aPath = a != null && a.onPath;
        boolean bPath = b != null && b.onPath;
        boolean aExp  = a != null && a.explored;
        boolean bExp  = b != null && b.explored;

        if (aPath && bPath) return RESET + BG_PATH + W2;
        if (aExp  || bExp ) return RESET + BG_EXP  + W2;
        return RESET + BG_OPEN + W2;
    }

    /**
     * Renders the 2-char block for a cell interior.
     */
    private static String cellBlock(Cell cell, Maze maze) {
        if (cell == maze.start) return RESET + BG_START + BOLD + FG_WHT + " S";
        if (cell == maze.end)   return RESET + BG_END   + BOLD + FG_WHT + " E";
        if (cell.onPath)        return RESET + BG_PATH  + FG_BLK + " \u00B7"; // middle dot
        if (cell.explored)      return RESET + BG_EXP   + W2;
        return RESET + BG_OPEN + W2;
    }

    // ── Stats panel ──────────────────────────────────────────────────────────

    /**
     * Prints a summary box with timing and quality metrics after solving.
     *
     * @param totalCells  rows × cols
     * @param pathLen     solution path length in steps
     * @param explored    cells examined by A★
     * @param genMs       maze generation time in milliseconds
     * @param solveMs     A★ solve time in milliseconds
     */
    public static void printStats(int totalCells, int pathLen,
                                  int explored, long genMs, long solveMs) {
        String cy  = "\u001B[36m";
        String gr  = "\u001B[32m";
        String ye  = "\u001B[33m";
        String mag = "\u001B[35m";
        double exploredPct = 100.0 * explored / totalCells;

        System.out.println();
        System.out.println(BOLD + "  ┌──────────────────────────────────────┐" + RESET);
        System.out.println(BOLD + "  │              STATISTICS               │" + RESET);
        System.out.println(BOLD + "  ├──────────────────────────────────────┤" + RESET);
        System.out.printf ("  │  %sTotal cells      %s %6d%s              │%n", cy,  RESET, totalCells, "");
        System.out.printf ("  │  %sCells explored   %s %6d  %s(%.1f%%)%s       │%n", ye, RESET, explored, ye, exploredPct, RESET);
        System.out.printf ("  │  %sSolution length  %s %6d  steps          │%n", gr, RESET, pathLen);
        System.out.printf ("  │  %sA★ efficiency    %s %5.1f%%  searched     │%n", gr, RESET, exploredPct);
        System.out.printf ("  │  %sGen time         %s %6d  ms             │%n", mag, RESET, genMs);
        System.out.printf ("  │  %sSolve time       %s %6d  ms             │%n", mag, RESET, solveMs);
        System.out.println(BOLD + "  └──────────────────────────────────────┘" + RESET);
        System.out.println();

        // Visual hint bar — show what the colors mean
        System.out.println("  Legend:  "
            + RESET + BG_START + FG_WHT + BOLD + " S " + RESET + " Start   "
            + RESET + BG_END   + FG_WHT + BOLD + " E " + RESET + " End   "
            + RESET + BG_PATH  + FG_BLK + " \u00B7 " + RESET + " Path   "
            + RESET + BG_EXP  + "   " + RESET + " Explored   "
            + RESET + BG_WALL + "   " + RESET + " Wall");
        System.out.println();
    }
}
