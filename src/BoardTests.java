import java.util.ArrayList;
import java.util.List;

/**
 * Tests for Board.java. Run this class's main method.
 * Each test prints PASS or FAIL. Work through the steps in order:
 * each step of the handout unlocks the next group of tests.
 *
 * You do not need to change this file.
 */
public class BoardTests {

    public static void main(String[] args) {
        System.out.println("===== Step B1: constructor, dimension, toString =====");
        test("B1a dimension() returns n for 2x2, 3x3 and 4x4", BoardTests::testDimension);
        test("B1b toString() is n, then the tiles row by row", BoardTests::testToString);
        test("B1c the board keeps its own copy of the tiles", BoardTests::testDefensiveCopy);

        System.out.println();
        System.out.println("===== Step B2: hamming and manhattan =====");
        test("B2a example board from the assignment: hamming 5, manhattan 10", BoardTests::testSpecExample);
        test("B2b goal boards have hamming 0 and manhattan 0", BoardTests::testGoalDistances);
        test("B2c the blank does not count", BoardTests::testBlankNotCounted);
        test("B2d 4x4 boards", BoardTests::test4x4Distances);

        System.out.println();
        System.out.println("===== Step B3: isGoal and equals =====");
        test("B3a isGoal() is true only for goal boards", BoardTests::testIsGoal);
        test("B3b equals() compares tiles, not objects", BoardTests::testEquals);
        test("B3c equals() handles null, other types and other sizes", BoardTests::testEqualsEdgeCases);

        System.out.println();
        System.out.println("===== Step B4: neighbors =====");
        test("B4a blank in a corner, edge, middle: 2, 3, 4 neighbors", BoardTests::testNeighborCounts);
        test("B4b the four neighbors of the example board are exactly right", BoardTests::testNeighborBoards);
        test("B4c neighbors() does not change the original board", BoardTests::testNeighborsImmutable);

        System.out.println();
        System.out.println("===== Step B5: twin =====");
        test("B5a twin swaps exactly two tiles and never the blank", BoardTests::testTwinSwapsTwo);
        test("B5b twin works when the blank is in the top row, and on 2x2", BoardTests::testTwinBlankTopRow);
        test("B5c twin() does not change the original board", BoardTests::testTwinImmutable);

        System.out.println();
        System.out.println("Passed " + passed + " of " + (passed + failed) + " tests.");
    }

    // ------------------------------ Step B1 ------------------------------

    static void testDimension() {
        check(board(1, 2, 3, 0).dimension() == 2, "2x2 board: dimension() should be 2");
        check(board(1, 2, 3, 4, 5, 6, 7, 8, 0).dimension() == 3, "3x3 board: dimension() should be 3");
        check(goal(4).dimension() == 4, "4x4 board: dimension() should be 4");
    }

    static void testToString() {
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        String s = b.toString();
        check(s != null, "toString() returned null");
        String[] lines = s.trim().split("\n");
        check(lines.length == 4, "toString() should have 4 lines for a 3x3 board (n, then 3 rows) but had "
                + lines.length + ":\n" + s);
        check(lines[0].trim().equals("3"), "the first line should be 3 but was \"" + lines[0].trim() + "\"");
        String[] want = { "8 1 3", "4 0 2", "7 6 5" };
        for (int r = 0; r < 3; r++) {
            String got = lines[r + 1].trim().replaceAll("\\s+", " ");
            check(got.equals(want[r]), "row " + r + " should be \"" + want[r] + "\" but was \"" + got + "\"");
        }
    }

    static void testDefensiveCopy() {
        int[][] t = { {8, 1, 3}, {4, 0, 2}, {7, 6, 5} };
        Board b = new Board(t);
        String before = b.toString();
        check(before.trim().startsWith("3"), "finish toString() first (Step B1b)");
        int man = b.manhattan();
        t[0][0] = 1;               // the caller changes THEIR array...
        t[0][1] = 8;
        check(b.toString().equals(before), "changing the array after new Board(...) changed the board. "
                + "Copy the tiles into your own array in the constructor.");
        check(b.manhattan() == man, "changing the array after new Board(...) changed manhattan()");
    }

    // ------------------------------ Step B2 ------------------------------

    static void testSpecExample() {
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        check(b.hamming() == 5, "hamming() should be 5 but was " + b.hamming());
        check(b.manhattan() == 10, "manhattan() should be 10 but was " + b.manhattan());
    }

    static void testGoalDistances() {
        for (int n = 2; n <= 4; n++) {
            Board g = goal(n);
            check(g.hamming() == 0, n + "x" + n + " goal: hamming() should be 0 but was " + g.hamming());
            check(g.manhattan() == 0, n + "x" + n + " goal: manhattan() should be 0 but was " + g.manhattan());
        }
    }

    static void testBlankNotCounted() {
        Board b = board(1, 2, 3, 4, 5, 6, 7, 0, 8);   // only tile 8 is out of place, by one column
        check(b.hamming() == 1, "1 2 3 / 4 5 6 / 7 0 8: hamming() should be 1 but was " + b.hamming()
                + " (is the blank being counted?)");
        check(b.manhattan() == 1, "1 2 3 / 4 5 6 / 7 0 8: manhattan() should be 1 but was " + b.manhattan()
                + " (is the blank being counted?)");
        Board c = board(0, 1, 3, 2);
        check(c.hamming() == 2 && c.manhattan() == 2, "2x2 board 0 1 / 3 2: hamming and manhattan should both be 2, "
                + "got " + c.hamming() + " and " + c.manhattan());
    }

    static void test4x4Distances() {
        Board a = board(1, 2, 3, 4, 5, 6, 7, 8, 14, 13, 0, 10, 9, 15, 12, 11);
        check(a.hamming() == 7, "4x4 board A: hamming() should be 7 but was " + a.hamming());
        check(a.manhattan() == 12, "4x4 board A: manhattan() should be 12 but was " + a.manhattan());
        Board b = board(5, 3, 7, 4, 2, 1, 14, 8, 0, 6, 12, 15, 10, 9, 11, 13);
        check(b.hamming() == 13, "4x4 board B: hamming() should be 13 but was " + b.hamming());
        check(b.manhattan() == 22, "4x4 board B: manhattan() should be 22 but was " + b.manhattan()
                + " (goal row of tile t is (t-1)/n, goal column is (t-1)%n)");
    }

    // ------------------------------ Step B3 ------------------------------

    static void testIsGoal() {
        for (int n = 2; n <= 4; n++) check(goal(n).isGoal(), n + "x" + n + " goal board: isGoal() should be true");
        check(!board(1, 2, 3, 4, 5, 6, 7, 0, 8).isGoal(), "1 2 3 / 4 5 6 / 7 0 8 is not the goal");
        check(!board(8, 1, 3, 4, 0, 2, 7, 6, 5).isGoal(), "the example board is not the goal");
        check(!board(0, 1, 2, 3, 4, 5, 6, 7, 8).isGoal(), "0 1 2 / 3 4 5 / 6 7 8 is not the goal (the blank goes LAST)");
    }

    static void testEquals() {
        Board a = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        Board c = board(8, 1, 3, 4, 2, 0, 7, 6, 5);
        check(a.equals(b), "two boards with the same tiles should be equal (compare tiles, not ==)");
        check(b.equals(a), "equals() should work both ways");
        check(a.equals(a), "a board should equal itself");
        check(!a.equals(c), "boards with different tiles should not be equal");
    }

    static void testEqualsEdgeCases() {
        Board a = board(1, 2, 3, 0);
        check(a.equals(board(1, 2, 3, 0)), "finish B3b first: two boards with the same tiles should be equal");
        check(!a.equals(null), "equals(null) should be false (and must not crash)");
        check(!a.equals("1 2 3 0"), "a Board should not equal a String (check the class first)");
        check(!a.equals(goal(3)), "a 2x2 board should not equal a 3x3 board (and must not crash)");
        check(!goal(3).equals(a), "a 3x3 board should not equal a 2x2 board (and must not crash)");
    }

    // ------------------------------ Step B4 ------------------------------

    static void testNeighborCounts() {
        check(count(board(0, 1, 2, 3, 4, 5, 6, 7, 8).neighbors()) == 2, "blank in a corner: should have 2 neighbors");
        check(count(board(1, 0, 2, 3, 4, 5, 6, 7, 8).neighbors()) == 3, "blank on an edge: should have 3 neighbors");
        check(count(board(1, 2, 3, 4, 0, 5, 6, 7, 8).neighbors()) == 4, "blank in the middle: should have 4 neighbors");
        check(count(goal(4).neighbors()) == 2, "4x4 goal (blank in the bottom-right corner): should have 2 neighbors");
        check(count(board(1, 2, 3, 0).neighbors()) == 2, "2x2 board: should have 2 neighbors");
    }

    static void testNeighborBoards() {
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        List<Board> got = list(b.neighbors());
        Board[] want = {
                board(8, 0, 3, 4, 1, 2, 7, 6, 5),   // 1 slides down
                board(8, 1, 3, 4, 6, 2, 7, 0, 5),   // 6 slides up
                board(8, 1, 3, 0, 4, 2, 7, 6, 5),   // 4 slides right
                board(8, 1, 3, 4, 2, 0, 7, 6, 5),   // 2 slides left
        };
        check(got.size() == 4, "should have 4 neighbors but had " + got.size());
        for (Board w : want) {
            check(contains(got, w), "missing neighbor:\n" + w + "neighbors() returned:\n" + got);
        }
    }

    static void testNeighborsImmutable() {
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        String before = b.toString();
        for (Board nb : b.neighbors()) { nb.toString(); }
        check(b.toString().equals(before), "calling neighbors() changed the original board. "
                + "Build each neighbor from a COPY of the tiles.");
        check(b.manhattan() == 10, "calling neighbors() changed manhattan() of the original board");
    }

    // ------------------------------ Step B5 ------------------------------

    static void testTwinSwapsTwo() {
        checkTwin(board(8, 1, 3, 4, 0, 2, 7, 6, 5));
        checkTwin(goal(3));
        checkTwin(goal(4));
    }

    static void testTwinBlankTopRow() {
        checkTwin(board(0, 1, 3, 4, 2, 5, 7, 8, 6));
        checkTwin(board(1, 0, 3, 4, 2, 5, 7, 8, 6));
        checkTwin(board(1, 2, 0, 3));
        checkTwin(board(0, 1, 3, 2));
    }

    static void testTwinImmutable() {
        Board b = board(8, 1, 3, 4, 0, 2, 7, 6, 5);
        String before = b.toString();
        check(before.trim().startsWith("3"), "finish toString() first (Step B1b)");
        check(b.twin() != null, "twin() returned null");
        check(b.toString().equals(before), "calling twin() changed the original board. Swap tiles in a COPY.");
    }

    // ----------------------------- helpers ------------------------------

    static void checkTwin(Board b) {
        Board t = b.twin();
        check(t != null, "twin() returned null");
        int[] a = tiles(b), c = tiles(t);
        check(a.length == c.length, "the twin should be the same size as the board");
        int diffs = 0;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != c[i]) {
                diffs++;
                check(a[i] != 0 && c[i] != 0, "twin() moved the blank. Swap two TILES, never the blank.\nboard:\n"
                        + b + "twin:\n" + t);
            }
        }
        check(diffs == 2, "the twin should differ in exactly 2 positions but differs in " + diffs
                + "\nboard:\n" + b + "twin:\n" + t);
    }

    static int[] tiles(Board b) {
        String[] tok = b.toString().trim().split("\\s+");
        int n = Integer.parseInt(tok[0]);
        int[] out = new int[n * n];
        for (int i = 0; i < n * n; i++) out[i] = Integer.parseInt(tok[i + 1]);
        return out;
    }

    static Board board(int... t) {
        int n = (int) Math.round(Math.sqrt(t.length));
        int[][] g = new int[n][n];
        for (int i = 0; i < t.length; i++) g[i / n][i % n] = t[i];
        return new Board(g);
    }

    static Board goal(int n) {
        int[] t = new int[n * n];
        for (int i = 0; i < n * n - 1; i++) t[i] = i + 1;
        return board(t);
    }

    static int count(Iterable<Board> it) {
        check(it != null, "neighbors() returned null");
        int c = 0;
        for (Board b : it) c++;
        return c;
    }

    static List<Board> list(Iterable<Board> it) {
        check(it != null, "neighbors() returned null");
        List<Board> out = new ArrayList<Board>();
        for (Board b : it) out.add(b);
        return out;
    }

    static boolean contains(List<Board> list, Board b) {
        for (Board x : list) if (b.equals(x)) return true;
        return false;
    }

    private static int passed = 0;
    private static int failed = 0;

    interface TestBody { void run() throws Exception; }

    static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable e) {
            failed++;
            String msg = (e instanceof AssertionError) ? e.getMessage() : e.toString();
            System.out.println("FAIL  " + name);
            System.out.println("        -> " + msg);
        }
    }

    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
