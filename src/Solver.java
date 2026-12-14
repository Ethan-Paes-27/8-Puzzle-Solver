import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.MinPQ;
import edu.princeton.cs.algs4.StdOut;

/**
 * Solves a slider puzzle with the A* search algorithm.
 *
 * A* keeps a MinPQ of SEARCH NODES. Each node remembers a board, how many
 * moves it took to get there, and the node it came from. The node with the
 * smallest priority (moves + manhattan) is always expanded next.
 *
 * Fill in every method marked TODO, in the order of the handout's steps.
 * Finish Board first, then run SolverTests after each step.
 */
public class Solver {

    // TODO (Step S2): add a field that remembers the goal SearchNode you found
    //                 (it stays null if the puzzle can't be solved).

    /** One step of the search: a board, the moves to reach it, and where it came from. */
    private static class SearchNode implements Comparable<SearchNode> {
        private Board board;
        private int moves;            // moves made so far from the initial board
        private SearchNode previous;  // the node we came from (null for the start)
        private int priority;         // moves + manhattan, calculated ONCE

        SearchNode(Board board, int moves, SearchNode previous) {
            // TODO (Step S1): save the three parameters, then calculate and save
            //                 priority = moves + board.manhattan()
        }

        /** Smaller priority comes out of the MinPQ first. */
        @Override
        public int compareTo(SearchNode that) {
            return 0;   // TODO (Step S1): compare the priority fields (Integer.compare)
        }
    }

    /** Run A* search on the initial board. */
    public Solver(Board initial) {
        // TODO (Step S2):

    }

    /** Can the initial board be solved? */
    public boolean isSolvable() {
        return false;   // TODO (Step S2): did you find a goal node?
    }

    /** Fewest moves to solve the initial board, or -1 if it can't be solved. */
    public int moves() {
        return -1;      // TODO (Step S2): the goal node's moves, or -1
    }

    /** The boards from the initial board to the goal, in order, or null if unsolvable. */
    public Iterable<Board> solution() {
        // TODO (Step S3): follow the previous links back from the goal node,
        return null;
    }

    /** Test client from the assignment page. Run it with a puzzle file as the argument. */
    public static void main(String[] args) {
        // create initial board from file
        In in = new In(args[0]);
        int n = in.readInt();
        int[][] tiles = new int[n][n];
        for (int i = 0; i < n; i++)
            for (int j = 0; j < n; j++)
                tiles[i][j] = in.readInt();
        Board initial = new Board(tiles);

        // solve the puzzle
        Solver solver = new Solver(initial);

        // print solution to standard output
        if (!solver.isSolvable())
            StdOut.println("No solution possible");
        else {
            StdOut.println("Minimum number of moves = " + solver.moves());
            for (Board board : solver.solution())
                StdOut.println(board);
        }
    }
}
