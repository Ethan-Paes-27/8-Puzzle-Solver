import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * 8-Puzzle Visualizer: watch YOUR Board and Solver solve a puzzle.
 *
 * Put this file in the same project as Board.java and Solver.java, then run it.
 *   1. Pick a puzzle from the practice-puzzles folder (or click "Open file...").
 *   2. Click Run. Your Solver solves it, then each board in solution() is shown in turn.
 *   3. If your Solver says the puzzle is unsolvable, the visualizer says so.
 *
 * It only calls the public Board and Solver methods from the assignment, so it works
 * with any correct solution. You do not need to change this file, and you do not submit it.
 */
public class PuzzleVisualizer extends JFrame {

    private static final String PUZZLE_FOLDER = "practice-puzzles";
    // Where to look for the practice-puzzles folder, relative to the folder the program runs from
    // (in IntelliJ that is the project's top folder).
    private static final String[] PLACES = { ".", "lib", "src", "resources", ".." };
    private final File puzzleFolder = findPuzzleFolder();
    private static final int SLOW_WARNING_MS = 10000;

    // Colors (match the class slides)
    private static final Color INK = new Color(0x17, 0x20, 0x33);
    private static final Color PAPER = new Color(0xF7, 0xF5, 0xEF);
    private static final Color TILE = Color.WHITE;
    private static final Color BLANK = new Color(0xE2, 0xDD, 0xD0);
    private static final Color EDGE = new Color(0x9A, 0xA3, 0xAE);
    private static final Color MOVED = new Color(0xFB, 0xE3, 0xCF);
    private static final Color MOVED_EDGE = new Color(0xE8, 0x83, 0x3A);
    private static final Color GOOD = new Color(0x2E, 0x7D, 0x5B);
    private static final Color BAD = new Color(0xB3, 0x26, 0x1E);
    private static final Color QUIET = new Color(0x46, 0x50, 0x5F);

    private final JComboBox<String> picker = new JComboBox<String>();
    private final JButton openButton = new JButton("Open file...");
    private final JButton runButton = new JButton("Run");
    private final JButton resetButton = new JButton("Reset");
    private final JSlider speed = new JSlider(1, 10, 5);
    private final JLabel puzzleLabel = new JLabel(" ");
    private final JLabel moveLabel = new JLabel(" ");
    private final JLabel distanceLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final BoardPanel boardPanel = new BoardPanel();

    private File currentFile;          // the puzzle file being shown
    private Board initial;             // built from the file with the student's Board
    private int[][] fileTiles;         // the tiles exactly as the file has them
    private List<Board> path;          // the solution, once solved
    private int shown;                 // which board of the path is on screen
    private Timer animation;
    private Timer slowWarning;
    private boolean solving;

    public PuzzleVisualizer() {
        super("8-Puzzle Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(PAPER);
        setLayout(new BorderLayout(0, 0));

        // ---- top bar: choose a puzzle, run it ----
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        top.setBackground(PAPER);
        top.add(label("Puzzle:", 15, true, INK));
        picker.setPreferredSize(new Dimension(230, 30));
        top.add(picker);
        top.add(openButton);
        top.add(Box.createHorizontalStrut(12));
        runButton.setFont(runButton.getFont().deriveFont(Font.BOLD, 15f));
        top.add(runButton);
        top.add(resetButton);
        top.add(Box.createHorizontalStrut(12));
        top.add(label("Speed:", 14, false, QUIET));
        speed.setBackground(PAPER);
        speed.setPreferredSize(new Dimension(120, 30));
        top.add(speed);
        add(top, BorderLayout.NORTH);

        // ---- middle: the board ----
        add(boardPanel, BorderLayout.CENTER);

        // ---- bottom: what is happening ----
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(PAPER);
        info.setBorder(BorderFactory.createEmptyBorder(8, 20, 16, 20));
        style(puzzleLabel, 15, false, QUIET);
        style(moveLabel, 22, true, INK);
        style(distanceLabel, 15, false, QUIET);
        style(statusLabel, 18, true, INK);
        info.add(puzzleLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(moveLabel);
        info.add(Box.createVerticalStrut(4));
        info.add(distanceLabel);
        info.add(Box.createVerticalStrut(8));
        info.add(statusLabel);
        add(info, BorderLayout.SOUTH);

        // ---- what the buttons do ----
        picker.addActionListener(e -> {
            Object name = picker.getSelectedItem();
            if (name != null && !solving) load(new File(puzzleFolder, name.toString()));
        });
        openButton.addActionListener(e -> chooseFile());
        runButton.addActionListener(e -> run());
        resetButton.addActionListener(e -> { if (currentFile != null && !solving) load(currentFile); });
        speed.addChangeListener(e -> { if (animation != null) animation.setDelay(delay()); });

        fillPicker();
        setSize(860, 760);
        setLocationRelativeTo(null);
    }

    // =====================================================================
    // Loading a puzzle
    // =====================================================================

    /** The first practice-puzzles folder found in PLACES, or null. */
    private static File findPuzzleFolder() {
        for (String place : PLACES) {
            File f = new File(place, PUZZLE_FOLDER);
            if (f.isDirectory()) return f;
        }
        return null;
    }

    /** List the .txt files in practice-puzzles, in a sensible order. */
    private void fillPicker() {
        String[] names = (puzzleFolder == null) ? null : puzzleFolder.list((dir, name) -> name.endsWith(".txt"));
        if (names == null || names.length == 0) {
            status("Could not find the " + PUZZLE_FOLDER + " folder. Put it in the project's top folder or in lib, "
                    + "or click \"Open file...\".", BAD);
            return;
        }
        Arrays.sort(names);
        for (String name : names) picker.addItem(name);
        int start = Arrays.asList(names).indexOf("puzzle3x3-04.txt");
        picker.setSelectedIndex(Math.max(start, 0));   // also loads it
    }

    private void chooseFile() {
        if (solving) return;
        JFileChooser chooser = new JFileChooser(puzzleFolder != null ? puzzleFolder : new File("."));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) load(chooser.getSelectedFile());
    }

    /** Read the file, build the starting Board, and show it. */
    private void load(File file) {
        stopAnimation();
        currentFile = file;
        path = null;
        shown = 0;
        initial = null;
        fileTiles = null;
        try (Scanner in = new Scanner(file)) {
            int n = in.nextInt();
            int[][] tiles = new int[n][n];
            for (int r = 0; r < n; r++)
                for (int c = 0; c < n; c++)
                    tiles[r][c] = in.nextInt();
            fileTiles = tiles;
        } catch (Exception e) {
            boardPanel.show(null, null, null);
            puzzleLabel.setText(file.getName());
            moveLabel.setText(" ");
            distanceLabel.setText(" ");
            status("Could not read " + file.getName() + ": the file should be n, then n*n numbers.", BAD);
            return;
        }
        int n = fileTiles.length;
        puzzleLabel.setText(file.getName() + "   (" + n + "-by-" + n + ")");
        moveLabel.setText("Starting board");
        try {
            initial = new Board(copy(fileTiles));
            distanceLabel.setText(distances(initial));
        } catch (Throwable t) {
            distanceLabel.setText(" ");
            status("Your Board constructor threw " + t + ". Finish Board first (BoardTests).", BAD);
            boardPanel.show(fileTiles, null, null);
            runButton.setEnabled(false);
            return;
        }
        boardPanel.show(fileTiles, null, null);
        runButton.setEnabled(true);
        status("Ready. Press Run to watch your Solver solve it.", INK);
    }

    // =====================================================================
    // Running the student's Solver
    // =====================================================================

    private void run() {
        if (initial == null || solving) return;
        stopAnimation();
        solving = true;
        setControls(false);
        boardPanel.show(fileTiles, null, null);
        moveLabel.setText("Starting board");
        status("Solving...", INK);
        final long start = System.currentTimeMillis();

        slowWarning = new Timer(SLOW_WARNING_MS, e -> status("Still solving after " + SLOW_WARNING_MS / 1000
                + " seconds. If this puzzle is unsolvable, your Solver needs the twin search (Step S5). "
                + "Close the window to stop.", BAD));
        slowWarning.setRepeats(false);
        slowWarning.start();

        SwingWorker<Object[], Void> worker = new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                // First, a sanity check: a 1-move puzzle must be solvable. If not, the Solver isn't finished yet,
                // and "unsolvable" would be the wrong thing to tell the student.
                Solver check = new Solver(new Board(new int[][] { {1, 2}, {0, 3} }));
                if (!check.isSolvable()) return null;
                Solver solver = new Solver(initial);              // the student's A* search
                boolean solvable = solver.isSolvable();
                int moves = solver.moves();
                List<Board> boards = null;
                Iterable<Board> sol = solver.solution();
                if (sol != null) {
                    boards = new ArrayList<Board>();
                    for (Board b : sol) boards.add(b);
                }
                return new Object[] { solvable, moves, boards };
            }

            @Override
            protected void done() {
                slowWarning.stop();
                solving = false;
                setControls(true);
                long ms = System.currentTimeMillis() - start;
                Object[] r;
                try {
                    r = get();
                } catch (Exception e) {
                    Throwable cause = (e.getCause() != null) ? e.getCause() : e;
                    status("Your Solver threw " + cause + ". Check it with SolverTests.", BAD);
                    return;
                }
                if (r == null) {
                    status("Your Solver says even a 1-move puzzle can't be solved, so it isn't finished yet. "
                            + "Finish Steps S1 to S3 and run SolverTests first.", BAD);
                    return;
                }
                showResult((Boolean) r[0], (Integer) r[1], cast(r[2]), ms);
            }
        };
        Thread t = new Thread(worker, "solver");
        t.setDaemon(true);      // closing the window stops even an endless search
        t.start();
    }

    @SuppressWarnings("unchecked")
    private static List<Board> cast(Object o) {
        return (List<Board>) o;
    }

    private void showResult(boolean solvable, int moves, List<Board> boards, long ms) {
        String time = (ms < 1000) ? ms + " ms" : String.format("%.1f s", ms / 1000.0);
        if (!solvable) {
            boardPanel.show(fileTiles, null, "UNSOLVABLE");
            moveLabel.setText("No solution possible");
            String check = (moves == -1 && boards == null) ? "" : "  (but moves() should be -1 and solution() null)";
            status("This puzzle can't be solved: your Solver says isSolvable() is false. Found in " + time + "." + check, BAD);
            return;
        }
        if (boards == null || boards.isEmpty()) {
            status("isSolvable() is true but solution() gave no boards. Check Step S3.", BAD);
            return;
        }
        List<int[][]> grids = new ArrayList<int[][]>();
        for (Board b : boards) {
            int[][] g = parse(b);
            if (g == null) {
                status("Could not read a board from your Board.toString(). Check Step B1.", BAD);
                return;
            }
            grids.add(g);
        }
        path = boards;
        shown = 0;
        final List<int[][]> frames = grids;
        status("Solved in " + moves + (moves == 1 ? " move" : " moves") + " (" + time + "). Watch it play...", GOOD);
        if (boards.size() != moves + 1) {
            status("moves() is " + moves + " but solution() has " + boards.size() + " boards: it should have moves() + 1.", BAD);
        }
        showStep(frames, 0, moves);
        animation = new Timer(delay(), e -> {
            if (shown + 1 >= frames.size()) {
                stopAnimation();
                status("Solved in " + moves + (moves == 1 ? " move" : " moves") + " (" + time + ").", GOOD);
                return;
            }
            shown++;
            showStep(frames, shown, moves);
        });
        animation.start();
    }

    /** Show board number i of the solution, highlighting the tile that just moved. */
    private void showStep(List<int[][]> frames, int i, int moves) {
        int[][] now = frames.get(i);
        int[] moved = (i == 0) ? null : movedTile(frames.get(i - 1), now);
        boolean last = (i == frames.size() - 1);
        boardPanel.show(now, moved, last && path.get(i).isGoal() ? "SOLVED" : null);
        moveLabel.setText(i == 0 ? "Starting board   (0 of " + moves + " moves)" : "Move " + i + " of " + moves);
        distanceLabel.setText(distances(path.get(i)));
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    /** Read the tiles back out of Board.toString(): n, then n*n numbers. */
    private static int[][] parse(Board b) {
        try {
            String[] tok = b.toString().trim().split("\\s+");
            int n = Integer.parseInt(tok[0]);
            int[][] g = new int[n][n];
            for (int i = 0; i < n * n; i++) g[i / n][i % n] = Integer.parseInt(tok[i + 1]);
            return g;
        } catch (Exception e) {
            return null;
        }
    }

    /** Where is the tile that moved? It sits where the blank used to be. */
    private static int[] movedTile(int[][] before, int[][] after) {
        for (int r = 0; r < before.length; r++)
            for (int c = 0; c < before.length; c++)
                if (before[r][c] == 0 && after[r][c] != 0) return new int[] { r, c };
        return null;
    }

    private static String distances(Board b) {
        try {
            return "manhattan = " + b.manhattan() + "     hamming = " + b.hamming()
                    + (b.isGoal() ? "     (goal!)" : "");
        } catch (Throwable t) {
            return "manhattan / hamming not ready yet: " + t;
        }
    }

    private static int[][] copy(int[][] t) {
        int[][] c = new int[t.length][];
        for (int i = 0; i < t.length; i++) c[i] = t[i].clone();
        return c;
    }

    /** Slider 1 (slow) .. 10 (fast) to milliseconds per move. */
    private int delay() {
        return 1600 - speed.getValue() * 150;
    }

    private void stopAnimation() {
        if (animation != null) animation.stop();
        animation = null;
    }

    private void setControls(boolean on) {
        runButton.setEnabled(on && initial != null);
        resetButton.setEnabled(on);
        picker.setEnabled(on);
        openButton.setEnabled(on);
    }

    private void status(String text, Color color) {
        statusLabel.setForeground(color);
        statusLabel.setText("<html><body style='width:600px'>" + text.replace("&", "&amp;").replace("<", "&lt;") + "</body></html>");
    }

    private static JLabel label(String text, int size, boolean bold, Color color) {
        JLabel l = new JLabel(text);
        style(l, size, bold, color);
        return l;
    }

    private static void style(JLabel l, int size, boolean bold, Color color) {
        l.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(color);
        l.setAlignmentX(0f);
    }

    // =====================================================================
    // The board drawing
    // =====================================================================

    private static class BoardPanel extends JPanel {
        private int[][] tiles;
        private int[] moved;
        private String banner;

        BoardPanel() {
            setBackground(PAPER);
        }

        void show(int[][] tiles, int[] moved, String banner) {
            this.tiles = tiles;
            this.moved = moved;
            this.banner = banner;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (tiles == null) return;
            Graphics2D g = (Graphics2D) g0;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int n = tiles.length;
            int gap = 8;
            int bannerRoom = 84;                       // space under the board for SOLVED / UNSOLVABLE
            int size = Math.min(getWidth() - 60, getHeight() - bannerRoom - 30);
            int cell = (size - gap * (n - 1)) / n;
            int boardSize = cell * n + gap * (n - 1);
            int x0 = (getWidth() - boardSize) / 2;
            int y0 = Math.max(10, (getHeight() - bannerRoom - boardSize) / 2);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(14, cell * 2 / 5)));
            FontMetrics fm = g.getFontMetrics();
            for (int r = 0; r < n; r++) {
                for (int c = 0; c < n; c++) {
                    int x = x0 + c * (cell + gap), y = y0 + r * (cell + gap);
                    int t = tiles[r][c];
                    boolean hot = moved != null && moved[0] == r && moved[1] == c;
                    g.setColor(t == 0 ? BLANK : hot ? MOVED : TILE);
                    g.fillRoundRect(x, y, cell, cell, 14, 14);
                    g.setStroke(new BasicStroke(hot ? 4f : 2f));
                    g.setColor(t == 0 ? BLANK : hot ? MOVED_EDGE : EDGE);
                    g.drawRoundRect(x, y, cell, cell, 14, 14);
                    if (t != 0) {
                        String s = String.valueOf(t);
                        g.setColor(INK);
                        g.drawString(s, x + (cell - fm.stringWidth(s)) / 2, y + (cell + fm.getAscent() - fm.getDescent()) / 2);
                    }
                }
            }
            if (banner != null) {
                boolean good = banner.equals("SOLVED");
                g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 34));
                FontMetrics bm = g.getFontMetrics();
                int w = bm.stringWidth(banner) + 48, h = 62;
                int bx = (getWidth() - w) / 2, by = y0 + boardSize + 14;
                g.setColor(good ? GOOD : BAD);
                g.fillRoundRect(bx, by, w, h, 18, 18);
                g.setColor(Color.WHITE);
                g.drawString(banner, bx + 24, by + (h + bm.getAscent() - bm.getDescent()) / 2);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PuzzleVisualizer().setVisible(true));
    }
}
