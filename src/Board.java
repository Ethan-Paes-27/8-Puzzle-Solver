import java.util.ArrayList;
import java.util.Arrays;

/**
 * One n-by-n slider-puzzle board. A Board is IMMUTABLE: once it is built,
 * its tiles never change. neighbors() and twin() build NEW boards.
 *
 * Tiles are the numbers 1 .. n*n-1, and 0 stands for the blank square.
 * Goal board (3-by-3):   1 2 3
 *                        4 5 6
 *                        7 8 0
 *
 * Fill in every method marked TODO, in the order of the handout's steps.
 * Run BoardTests after each step.
 */
public class Board {

    // Suggested fields. You may add more (for example, where the blank is).
    private int[][] tiles;   // your own private copy of the tiles
    private int n;           // the board is n-by-n
    private int hamming;     // Step B2: calculate once in the constructor, then return it
    private int manhattan;   // Step B2: calculate once in the constructor, then return it

    /**
     * Build a board from an n-by-n array, where tiles[row][col] is the tile at (row, col).
     */
    public Board(int[][] t) {
        // TODO (Step B1): save n, and COPY the tiles into your own new array.
        //                 Do not just write this.tiles = tiles: the caller could change it later.


        n = t.length;
        tiles = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                tiles[i][j] = t[i][j];

                if (tiles[i][j] == 0) {
                    continue;
                }

                if (tiles[i][j] != i * n + j + 1) {
                    hamming++;
                }

                manhattan += Math.abs((i - ((tiles[i][j] - 1) / n))) + Math.abs((j - ((tiles[i][j] - 1) % n)));

            }


        }
        // TODO (Step B2): while you copy, add up hamming and manhattan.
        //                 Skip the blank (0): it is not a tile.
    }

    /** n, then the n rows of tiles (0 for the blank). Example for a 3-by-3 board:
     *   3
     *    8  1  3
     *    4  0  2
     *    7  6  5
     */
    @Override
    public String toString() {
        // TODO (Step B1): build the string with a StringBuilder.
        //                 Tip: String.format("%2d ", tile) lines the numbers up.

        StringBuilder b = new StringBuilder();

        b.append(n).append("\n");

        for (int[] i : tiles) {
            for (int j : i) {
                b.append(String.format("%2d ", j));
            }

            b.append("\n");
        }

        return b.toString();
    }

    /** The board size n. */
    public int dimension() {
        return n;   // TODO (Step B1)
    }

    /** Number of tiles out of place (the blank does not count). */
    public int hamming() {
        return hamming;
    }

    /** Sum, over all tiles, of the rows + columns each tile is away from its goal spot. */
    public int manhattan() {
       return manhattan;
    }

    /** Is this the goal board? */
    public boolean isGoal() {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (tiles[i][j] != i * n + j + 1 && tiles[i][j] != 0) {
                    return false;
                }
            }
        }

        return true;
    }

    /** Same size and the same tile in every position? */
    @Override
    public boolean equals(Object y) {
        // TODO (Step B3):
        //   1. if y is this same object, return true
        //   2. if y is null, or y.getClass() != this.getClass(), return false
        //   3. cast y to a Board; different n means not equal
        //   4. compare every tile
        if (y == this) {
            return true;
        }

        if (y == null || y.getClass() != this.getClass()) return false;

        return y.toString().equals(toString());
    }

    /** Every board one move away: 2, 3 or 4 boards depending on where the blank is. */
    public Iterable<Board> neighbors() {
        // TODO (Step B4):
        //   1. find the blank (or remember its position in the constructor)
        //   2. for each direction (up, down, left, right) that stays on the board:
        //        copy the tiles, swap the blank with that tile, and add new Board(copy) to a list
        //   3. return the list (a java.util.ArrayList<Board> is an Iterable<Board>)

        int blankR = 0;
        int blankC = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (tiles[i][j] == 0) {
                    blankR = i;
                    blankC = j;

                    i=n;
                    j=n;
                }
            }
        }

        ArrayList<Board> list = new ArrayList<>();

        if (blankR > 0) {
            int[][] i = copy(tiles);

            i[blankR][blankC] = i[blankR-1][blankC];
            i[blankR-1][blankC] = 0;

            list.add(new Board(i));
        }

        if (blankR < n-1) {
            int[][] i = copy(tiles);

            i[blankR][blankC] = i[blankR+1][blankC];
            i[blankR+1][blankC] = 0;

            list.add(new Board(i));
        }

        if (blankC > 0) {
            int[][] i = copy(tiles);

            i[blankR][blankC] = i[blankR][blankC-1];
            i[blankR][blankC-1] = 0;

            list.add(new Board(i));
        }

        if (blankC < n-1) {
            int[][] i = copy(tiles);

            i[blankR][blankC] = i[blankR][blankC+1];
            i[blankR][blankC+1] = 0;

            list.add(new Board(i));
        }

        return list;
    }

    /** A board made by swapping one pair of tiles (never the blank). */
    public Board twin() {
        // TODO (Step B5): copy the tiles and swap the first two tiles of row 0.
        //                 If the blank is in row 0, use row 1 instead.

        int[][] copy = copy(tiles);

        int row = 0;

        for (int i = 0; i < copy[0].length; i++) {
            if (copy[0][i] == 0) {
                row++;
                break;
            }
        }

        int temp = copy[row][0];
        copy[row][0] = copy[row][1];
        copy[row][1] = temp;

        return new Board(copy);
    }

    /** Quick check: prints the example board from the assignment page. */
    public static void main(String[] args) {
        int[][] t = { {8, 1, 3}, {4, 0, 2}, {7, 6, 5} };
        Board b = new Board(t);
        System.out.println(b);
        System.out.println("dimension = " + b.dimension());   // 3
        System.out.println("hamming   = " + b.hamming());     // 5
        System.out.println("manhattan = " + b.manhattan());   // 10
        System.out.println("isGoal    = " + b.isGoal());      // false
    }

    private int[][] copy(int[][] z) {
        int[][] c = new int[z.length][z.length];

        for (int i = 0; i < z.length; i++) {
            for (int j = 0; j < z[0].length; j++) {
                c[i][j] = z[i][j];
            }
        }

        return c;
    }
}
