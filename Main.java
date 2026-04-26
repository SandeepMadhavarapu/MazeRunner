import java.util.Scanner;

/**
 * Entry point for MazeRunner.
 *
 * <p>Prompts the user for a maze size, generates a perfect maze via
 * iterative DFS, displays it, then solves it with A★ and shows the
 * coloured solution overlaid on the explored cells.</p>
 *
 * <p>After each run the user may press Enter to generate a brand-new maze
 * of the same size, or type {@code q} to quit.</p>
 *
 * <h2>Quick start</h2>
 * <pre>
 *   javac *.java
 *   java Main
 * </pre>
 *
 * <p>Works best in a terminal that supports ANSI 256-color escape codes
 * (macOS Terminal, iTerm2, Windows Terminal, most Linux terminals).</p>
 */
public class Main {

    // Default maze size (square)
    private static final int DEFAULT_SIZE = 15;
    private static final int MIN_SIZE     = 5;
    private static final int MAX_SIZE     = 50;

    // ── Entry point ──────────────────────────────────────────────────────────
    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);

        System.out.print(Renderer.CLEAR);
        Renderer.printBanner();

        int size = promptSize(sc);
        boolean first = true;

        // ── Main loop: generate → show → solve → repeat ──────────────────────
        while (true) {
            if (!first) {
                System.out.print(Renderer.CLEAR);
                Renderer.printBanner();
            }
            first = false;

            // ── 1. Generation ─────────────────────────────────────────────────
            Maze          maze = new Maze(size, size);
            MazeGenerator gen  = new MazeGenerator(maze);

            System.out.println("  ⚙  Generating " + size + "×" + size
                    + " maze  (" + (size * size) + " cells)…");
            Thread.sleep(120); // slight pause for drama

            long t0 = System.nanoTime();
            gen.generate();
            long genMs = (System.nanoTime() - t0) / 1_000_000;

            // ── 2. Show unsolved maze ─────────────────────────────────────────
            System.out.print(Renderer.CLEAR);
            Renderer.printBanner();
            System.out.println("  Generated in " + genMs + " ms — press Enter to solve, or q to quit…\n");
            Renderer.render(maze);

            String input = sc.nextLine().trim().toLowerCase();
            if (input.equals("q") || input.equals("quit")) break;

            // ── 3. Solve with A★ ──────────────────────────────────────────────
            System.out.print(Renderer.CLEAR);
            Renderer.printBanner();
            System.out.println("  \uD83D\uDD0D  Solving with A\u2605…\n");
            Thread.sleep(80);

            MazeSolver solver = new MazeSolver(maze);
            long t1 = System.nanoTime();
            boolean solved = solver.solve();
            long solveMs = (System.nanoTime() - t1) / 1_000_000;

            // ── 4. Show solved maze + stats ───────────────────────────────────
            System.out.print(Renderer.CLEAR);
            Renderer.printBanner();

            if (solved) {
                Renderer.render(maze);
                Renderer.printStats(
                        size * size,
                        solver.getPathLength(),
                        solver.getCellsExplored(),
                        genMs, solveMs);
            } else {
                System.out.println("  \u2717 No solution found — this should never happen in a perfect maze.");
            }

            // ── 5. Ask to replay ──────────────────────────────────────────────
            System.out.print("  Press Enter for a new maze, or q to quit: ");
            input = sc.nextLine().trim().toLowerCase();
            if (input.equals("q") || input.equals("quit")) break;
        }

        System.out.println("\n  Thanks for running MazeRunner!\n");
        sc.close();
    }

    // ── Input helpers ────────────────────────────────────────────────────────

    /**
     * Prompts the user for a maze size, returning {@link #DEFAULT_SIZE} on
     * empty input or on invalid/out-of-range values.
     */
    private static int promptSize(Scanner sc) {
        System.out.print("  Enter maze size [" + MIN_SIZE + "–" + MAX_SIZE
                + ", default " + DEFAULT_SIZE + "]: ");
        try {
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) {
                int n = Integer.parseInt(line);
                if (n < MIN_SIZE || n > MAX_SIZE) {
                    System.out.println("  ⚠  Out of range — using " + DEFAULT_SIZE + ".");
                    return DEFAULT_SIZE;
                }
                return n;
            }
        } catch (NumberFormatException e) {
            System.out.println("  ⚠  Invalid input — using " + DEFAULT_SIZE + ".");
        }
        return DEFAULT_SIZE;
    }
}
