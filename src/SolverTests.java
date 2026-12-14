import java.util.ArrayList;
import java.util.List;

/**
 * Tests for Solver.java. Run this class's main method.
 * Finish Board first: these tests use your Board class (BoardTests should be all PASS).
 * Each step of the handout unlocks the next group of tests.
 *
 * You do not need to change this file.
 */
public class SolverTests {

    public static void main(String[] args) {
        System.out.println("===== Steps S1-S2: SearchNode, the A* loop, isSolvable() and moves() =====");
        test("S2a new Solver(null) throws IllegalArgumentException", SolverTests::testNull);
        test("S2b a board that is already solved takes 0 moves", SolverTests::testAlreadySolved);
        test("S2c 3x3 puzzles of 1, 2 and 4 moves", SolverTests::testEasy);
        test("S2d 3x3 puzzles of 8, 12 and 16 moves", SolverTests::testMedium);
        test("S2e a 2x2 puzzle of 6 moves", SolverTests::test2x2);

        System.out.println();
        System.out.println("===== Step S3: solution() =====");
        test("S3a solution() starts at the initial board and ends at the goal", SolverTests::testSolutionEnds);
        test("S3b every step in solution() is exactly one legal move", SolverTests::testSolutionSteps);
        test("S3c moves() and solution() give the same answer when called twice", SolverTests::testRepeatable);

        System.out.println();
        System.out.println("===== Step S4: harder puzzles (needs the critical optimization) =====");
        test("S4a 3x3 puzzle of 20 moves", () -> solve(20, 8, 1, 7, 3, 0, 5, 4, 2, 6));
        test("S4b 3x3 puzzle of 24 moves", () -> solve(24, 7, 3, 4, 1, 0, 5, 6, 2, 8));
        test("S4c 3x3 puzzle of 28 moves", () -> solve(28, 5, 4, 6, 8, 1, 2, 3, 7, 0));
        test("S4d 4x4 puzzles of 6, 12 and 18 moves", SolverTests::test4x4);

        System.out.println();
        System.out.println("===== Step S5: unsolvable puzzles (the twin) =====");
        test("S5a 3x3 with tiles 1 and 2 swapped is unsolvable", SolverTests::testUnsolvable3x3);
        test("S5b 2x2 unsolvable puzzle", SolverTests::testUnsolvable2x2);
        test("S5c the twin of a 20-move puzzle is unsolvable", SolverTests::testUnsolvableHarder);

        System.out.println();
        System.out.println("Passed " + passed + " of " + (passed + failed) + " tests.");
        System.exit(0);   // stop any search that is still running
    }

    // ---------------------------- Step S1-S2 ----------------------------

    static void testNull() {
        try {
            new Solver(null);
        } catch (IllegalArgumentException e) {
            return;
        } catch (Throwable e) {
            throw new AssertionError("new Solver(null) should throw IllegalArgumentException but threw " + e);
        }
        throw new AssertionError("new Solver(null) should throw IllegalArgumentException but threw nothing");
    }

    static void testAlreadySolved() {
        Solver s = new Solver(board(1, 2, 3, 4, 5, 6, 7, 8, 0));
        check(s.isSolvable(), "the goal board should be solvable");
        check(s.moves() == 0, "the goal board should take 0 moves but moves() was " + s.moves());
    }

    static void testEasy() {
        solveMoves(1, 1, 2, 3, 4, 5, 6, 7, 0, 8);
        solveMoves(2, 1, 2, 0, 4, 5, 3, 7, 8, 6);
        solveMoves(4, 1, 2, 3, 4, 6, 8, 7, 5, 0);
    }

    static void testMedium() {
        solveMoves(8, 5, 2, 0, 1, 4, 3, 7, 8, 6);
        solveMoves(12, 4, 3, 6, 7, 1, 8, 5, 2, 0);
        solveMoves(16, 5, 1, 2, 8, 0, 3, 7, 4, 6);
    }

    static void test2x2() {
        solveMoves(6, 0, 3, 2, 1);
    }

    // ------------------------------ Step S3 -----------------------------

    static void testSolutionEnds() {
        Board start = board(5, 2, 0, 1, 4, 3, 7, 8, 6);
        Solver s = new Solver(start);
        List<Board> path = list(s.solution());
        check(path.size() == s.moves() + 1, "solution() should hold moves() + 1 = " + (s.moves() + 1)
                + " boards (the start, then one board per move) but held " + path.size());
        check(path.get(0).equals(start), "the first board in solution() should be the initial board, but was:\n"
                + path.get(0) + "(are the boards in reverse order?)");
        check(path.get(path.size() - 1).isGoal(), "the last board in solution() should be the goal, but was:\n"
                + path.get(path.size() - 1));
    }

    static void testSolutionSteps() {
        int[][] puzzles = {
            {4, 3, 6, 7, 1, 8, 5, 2, 0},
            {5, 1, 2, 8, 0, 3, 7, 4, 6},
            {0, 3, 2, 1},
        };
        for (int[] p : puzzles) {
            List<Board> path = list(new Solver(board(p)).solution());
            for (int i = 1; i < path.size(); i++) {
                check(isNeighbor(path.get(i - 1), path.get(i)), "solution() step " + i + " is not one legal move:\n"
                        + path.get(i - 1) + "  ->\n" + path.get(i));
            }
        }
    }

    static void testRepeatable() {
        Solver s = new Solver(board(4, 3, 6, 7, 1, 8, 5, 2, 0));
        int m1 = s.moves(), m2 = s.moves();
        check(m1 == m2, "moves() returned " + m1 + " then " + m2);
        int a = list(s.solution()).size(), b = list(s.solution()).size();
        check(a == b && a == m1 + 1, "solution() returned " + a + " boards, then " + b
                + " (expected " + (m1 + 1) + " both times)");
    }

    // --------------------------- unsolvable (S5) --------------------------

    static void testUnsolvable3x3() {
        checkUnsolvable(board(2, 1, 3, 4, 5, 6, 7, 8, 0));
    }

    static void testUnsolvable2x2() {
        checkUnsolvable(board(2, 1, 3, 0));
    }

    static void testUnsolvableHarder() {
        checkUnsolvable(board(8, 1, 7, 3, 0, 5, 4, 2, 6).twin());
    }

    // ---------------------------- harder (S4) ---------------------------

    static void test4x4() {
        solve(6, 1, 2, 7, 3, 5, 0, 6, 4, 9, 10, 11, 8, 13, 14, 15, 12);
        solve(12, 1, 2, 3, 4, 5, 6, 7, 8, 14, 13, 0, 10, 9, 15, 12, 11);
        solve(18, 1, 2, 3, 4, 5, 6, 8, 15, 13, 9, 10, 12, 14, 0, 11, 7);
    }

    // ----------------------------- helpers ------------------------------

    static final long TIME_LIMIT_MS = 10000;

    /** Solve the board and check isSolvable() and moves() only (Step S2). */
    static void solveMoves(int expectedMoves, int... tiles) {
        Board start = board(tiles);
        Solver s = new Solver(start);
        check(s.isSolvable(), "this board is solvable, but isSolvable() returned false:\n" + start);
        check(s.moves() == expectedMoves, "should take " + expectedMoves + " moves but moves() was " + s.moves()
                + " for:\n" + start + (s.moves() > expectedMoves ? "(more than the fewest: is the priority moves + manhattan?)" : ""));
    }

    /** Solve the board and check the move count and the path (Step S4). */
    static void solve(int expectedMoves, int... tiles) {
        Board start = board(tiles);
        Solver s = new Solver(start);
        check(s.isSolvable(), "this board is solvable, but isSolvable() returned false:\n" + start);
        check(s.moves() == expectedMoves, "should take " + expectedMoves + " moves but moves() was " + s.moves()
                + " for:\n" + start + (s.moves() > expectedMoves ? "(more than the fewest: is the priority moves + manhattan?)" : ""));
        List<Board> path = list(s.solution());
        check(path.size() == expectedMoves + 1, "solution() should hold " + (expectedMoves + 1)
                + " boards but held " + path.size());
        check(path.get(path.size() - 1).isGoal(), "the last board in solution() is not the goal");
    }

    static void checkUnsolvable(Board b) {
        check(new Solver(board(1, 2, 3, 4, 5, 6, 7, 0, 8)).isSolvable(),
                "finish Steps S2-S4 first: a 1-move puzzle should be solvable");
        Solver s = new Solver(b);
        check(!s.isSolvable(), "this board can't be solved, but isSolvable() returned true:\n" + b);
        check(s.moves() == -1, "an unsolvable board should have moves() == -1 but it was " + s.moves());
        check(s.solution() == null, "an unsolvable board should have solution() == null");
    }

    static boolean isNeighbor(Board a, Board b) {
        for (Board x : a.neighbors()) if (x.equals(b)) return true;
        return false;
    }

    static Board board(int... t) {
        int n = (int) Math.round(Math.sqrt(t.length));
        int[][] g = new int[n][n];
        for (int i = 0; i < t.length; i++) g[i / n][i % n] = t[i];
        return new Board(g);
    }

    static List<Board> list(Iterable<Board> it) {
        check(it != null, "solution() returned null for a solvable board");
        List<Board> out = new ArrayList<Board>();
        for (Board b : it) out.add(b);
        return out;
    }

    private static int passed = 0;
    private static int failed = 0;

    interface TestBody { void run() throws Exception; }

    /** Runs one test, giving up after TIME_LIMIT_MS so one endless search can't freeze the rest. */
    static void test(String name, TestBody body) {
        final Throwable[] error = new Throwable[1];
        Thread t = new Thread(() -> {
            try { body.run(); } catch (Throwable e) { error[0] = e; }
        });
        t.setDaemon(true);
        t.start();
        try { t.join(TIME_LIMIT_MS); } catch (InterruptedException e) { error[0] = e; }
        if (t.isAlive()) {
            failed++;
            System.out.println("FAIL  " + name);
            System.out.println("        -> still running after " + TIME_LIMIT_MS / 1000 + " seconds. An unsolvable "
                    + "puzzle never ends without the twin search; a slow solver needs the critical optimization.");
        } else if (error[0] == null) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            Throwable e = error[0];
            String msg = (e instanceof AssertionError) ? e.getMessage() : e.toString();
            System.out.println("FAIL  " + name);
            System.out.println("        -> " + msg);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
