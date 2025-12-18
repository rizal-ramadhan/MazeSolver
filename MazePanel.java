import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MazePanel extends JPanel {

    private final MazeGenerator mazeGenerator = new MazeGenerator();
    private final MazeSolver mazeSolver = new MazeSolver();
    private final AnimationManager animationManager = new AnimationManager();

    private MazeGraph mazeGraph;

    private final MazeCanvas mazeCanvas;
    private final JLabel statusLabel;
    private final JTextArea logArea;

    private final JButton generateButton;
    private final JButton bfsButton;
    private final JButton dfsButton;
    private final JButton dijkstraButton;
    private final JButton aStarButton;
    private final JComboBox<String> sizeCombo;

    private boolean isAnimating = false;

    private enum SolveMode { NONE, BFS, DFS, DIJKSTRA, ASTAR }
    private SolveMode currentSolveMode = SolveMode.NONE;

    private final Set<Node> visitedNodes = new HashSet<>();
    private final Set<Node> pathNodes = new HashSet<>();

    public MazePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setBackground(new Color(15, 30, 60));

        mazeCanvas = new MazeCanvas();
        mazeCanvas.setPreferredSize(new Dimension(600, 600));

        // LOG area
        logArea = new JTextArea(6, 30);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 11));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Log"));

        // CENTER: maze + log
        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);
        centerPanel.add(mazeCanvas, BorderLayout.CENTER);
        centerPanel.add(logScroll, BorderLayout.SOUTH);

        // RIGHT control panel
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Maze Explorer");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        rightPanel.add(title);
        rightPanel.add(Box.createVerticalStrut(15));

        JLabel sizeLabel = new JLabel("Maze Size:");
        sizeLabel.setForeground(Color.WHITE);
        sizeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(sizeLabel);

        sizeCombo = new JComboBox<>(new String[]{
                "15 x 15",
                "21 x 21",
                "25 x 25"
        });
        sizeCombo.setAlignmentX(Component.CENTER_ALIGNMENT);
        rightPanel.add(sizeCombo);
        rightPanel.add(Box.createVerticalStrut(15));

        generateButton = new JButton("Generate Maze");
        generateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        bfsButton = new JButton("Solve BFS");
        bfsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        dfsButton = new JButton("Solve DFS");
        dfsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        dijkstraButton = new JButton("Solve Dijkstra");
        dijkstraButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        aStarButton = new JButton("Solve A*");
        aStarButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        rightPanel.add(generateButton);
        rightPanel.add(Box.createVerticalStrut(10));
        rightPanel.add(bfsButton);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(dfsButton);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(dijkstraButton);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(aStarButton);
        rightPanel.add(Box.createVerticalStrut(20));

        JLabel legendTitle = new JLabel("Legend:");
        legendTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        legendTitle.setForeground(Color.WHITE);
        rightPanel.add(legendTitle);
        rightPanel.add(Box.createVerticalStrut(5));

        rightPanel.add(makeLegendLabel("Start", new Color(50, 180, 80)));
        rightPanel.add(makeLegendLabel("Exit", new Color(240, 200, 60)));
        rightPanel.add(makeLegendLabel("Terrain Grass (1)", new Color(80, 190, 120)));
        rightPanel.add(makeLegendLabel("Terrain Mud (5)", new Color(160, 110, 60)));
        rightPanel.add(makeLegendLabel("Terrain Water (10)", new Color(60, 140, 200)));
        rightPanel.add(makeLegendLabel("BFS visited", new Color(80, 200, 250)));
        rightPanel.add(makeLegendLabel("DFS visited", new Color(190, 140, 255)));
        rightPanel.add(makeLegendLabel("Dijkstra visited", new Color(120, 230, 120)));
        rightPanel.add(makeLegendLabel("A* visited", new Color(255, 180, 100)));
        rightPanel.add(makeLegendLabel("Final Path", Color.YELLOW));

        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        // BOTTOM: status
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);

        statusLabel = new JLabel("Ready. Click 'Generate Maze'.");
        statusLabel.setForeground(new Color(230, 230, 230));
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        bottomPanel.add(statusLabel, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        generateButton.addActionListener(e -> generateMaze());
        bfsButton.addActionListener(e -> solveMaze(SolveMode.BFS));
        dfsButton.addActionListener(e -> solveMaze(SolveMode.DFS));
        dijkstraButton.addActionListener(e -> solveMaze(SolveMode.DIJKSTRA));
        aStarButton.addActionListener(e -> solveMaze(SolveMode.ASTAR));

        bfsButton.setEnabled(false);
        dfsButton.setEnabled(false);
        dijkstraButton.setEnabled(false);
        aStarButton.setEnabled(false);

        // Optional: generate di awal
        generateMaze();
    }

    private JPanel makeLegendLabel(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 2));
        p.setOpaque(false);
        JLabel box = new JLabel("■");
        box.setForeground(color);
        JLabel lbl = new JLabel(" " + text);
        lbl.setForeground(Color.WHITE);
        p.add(box);
        p.add(lbl);
        return p;
    }

    private void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void generateMaze() {
        if (isAnimating) return;

        int size = getSelectedSize();
        mazeGraph = new MazeGraph(size, size);
        mazeGenerator.generate(mazeGraph);

        visitedNodes.clear();
        pathNodes.clear();
        currentSolveMode = SolveMode.NONE;

        mazeCanvas.repaint();
        statusLabel.setText("Maze generated (" + size + " x " + size + "). Choose BFS / DFS / Dijkstra / A*.");
        log("Maze generated: " + size + " x " + size);

        bfsButton.setEnabled(true);
        dfsButton.setEnabled(true);
        dijkstraButton.setEnabled(true);
        aStarButton.setEnabled(true);
    }

    private int getSelectedSize() {
        String s = (String) sizeCombo.getSelectedItem();
        if (s == null) return 15;
        s = s.split("x")[0].trim();
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 15;
        }
    }

    private void solveMaze(SolveMode mode) {
        if (isAnimating) return;
        if (mazeGraph == null) {
            statusLabel.setText("No maze yet. Generate first.");
            return;
        }

        isAnimating = true;
        generateButton.setEnabled(false);
        bfsButton.setEnabled(false);
        dfsButton.setEnabled(false);
        dijkstraButton.setEnabled(false);
        aStarButton.setEnabled(false);

        visitedNodes.clear();
        pathNodes.clear();
        currentSolveMode = mode;

        String modeName;
        switch (mode) {
            case BFS: modeName = "BFS"; break;
            case DFS: modeName = "DFS"; break;
            case DIJKSTRA: modeName = "Dijkstra"; break;
            case ASTAR: modeName = "A*"; break;
            default: modeName = "Unknown"; break;
        }

        statusLabel.setText("Solving with " + modeName + "...");
        log("Solving with " + modeName + "...");

        MazeSolver.SolverResult result;
        if (mode == SolveMode.BFS) {
            result = mazeSolver.solveBFS(mazeGraph);
        } else if (mode == SolveMode.DFS) {
            result = mazeSolver.solveDFS(mazeGraph);
        } else if (mode == SolveMode.DIJKSTRA) {
            result = mazeSolver.solveDijkstra(mazeGraph);
        } else {
            result = mazeSolver.solveAStar(mazeGraph);
        }

        List<Node> visitOrder = result.getVisitOrder();
        List<Node> path = result.getPath();

        // Animasi visit order
        animationManager.animateNodeSequence(
                visitOrder,
                40,
                (node, index) -> {
                    visitedNodes.add(node);
                    mazeCanvas.repaint();
                },
                () -> {
                    // setelah selesai visit, animasikan path
                    animationManager.animateNodeSequence(
                            path,
                            80,
                            (node, index) -> {
                                pathNodes.add(node);
                                mazeCanvas.repaint();
                            },
                            () -> {
                                isAnimating = false;
                                generateButton.setEnabled(true);
                                bfsButton.setEnabled(true);
                                dfsButton.setEnabled(true);
                                dijkstraButton.setEnabled(true);
                                aStarButton.setEnabled(true);

                                if (path.isEmpty()) {
                                    statusLabel.setText("No path from start to exit.");
                                    log("No path found.");
                                } else {
                                    statusLabel.setText("Solved with " + modeName +
                                            ". Path length = " + path.size() +
                                            ", cost = " + result.getTotalCost());
                                    log("Solved with " + modeName +
                                            ". Path length = " + path.size() +
                                            ", cost = " + result.getTotalCost());
                                }
                            }
                    );
                }
        );
    }

    // ================== MazeCanvas =====================
    private class MazeCanvas extends JPanel {

        public MazeCanvas() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            drawMaze((Graphics2D) g);
        }

        private void drawMaze(Graphics2D g2d) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // background gradient
            GradientPaint gp = new GradientPaint(0, 0, new Color(10, 40, 80),
                    w, h, new Color(30, 80, 140));
            g2d.setPaint(gp);
            g2d.fillRoundRect(0, 0, w, h, 20, 20);

            if (mazeGraph == null) {
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 18));
                String msg = "No maze generated yet.";
                FontMetrics fm = g2d.getFontMetrics();
                int tx = (w - fm.stringWidth(msg)) / 2;
                int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(msg, tx, ty);
                return;
            }

            int rows = mazeGraph.getRows();
            int cols = mazeGraph.getCols();

            int margin = 40;
            int boardWidth = Math.min(w - 2 * margin, h - 2 * margin);
            int cellSize = boardWidth / Math.max(rows, cols);
            int gridWidth = cellSize * cols;
            int gridHeight = cellSize * rows;
            int offsetX = (w - gridWidth) / 2;
            int offsetY = (h - gridHeight) / 2;

            // background board rectangle
            g2d.setColor(new Color(0, 0, 0, 60));
            g2d.fillRoundRect(offsetX - 8, offsetY - 8,
                    gridWidth + 16, gridHeight + 16, 16, 16);

            Node start = mazeGraph.getStartNode();
            Node goal = mazeGraph.getGoalNode();

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    Node node = mazeGraph.getNode(r, c);
                    int x = offsetX + c * cellSize;
                    int y = offsetY + r * cellSize;

                    Color base = terrainColor(node);

                    if (node == start) {
                        base = new Color(50, 180, 80); // start
                    } else if (node == goal) {
                        base = new Color(240, 200, 60); // exit
                    }

                    // visited color override
                    if (visitedNodes.contains(node)) {
                        switch (currentSolveMode) {
                            case BFS:
                                base = new Color(80, 200, 250);
                                break;
                            case DFS:
                                base = new Color(190, 140, 255);
                                break;
                            case DIJKSTRA:
                                base = new Color(120, 230, 120);
                                break;
                            case ASTAR:
                                base = new Color(255, 180, 100);
                                break;
                            default:
                                break;
                        }
                    }

                    // path color override
                    if (pathNodes.contains(node)) {
                        base = Color.YELLOW;
                    }

                    g2d.setColor(base);
                    g2d.fillRect(x, y, cellSize, cellSize);

                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.drawRect(x, y, cellSize, cellSize);
                }
            }

            // draw walls
            g2d.setColor(new Color(20, 30, 50));
            g2d.setStroke(new BasicStroke(2f));

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    Node node = mazeGraph.getNode(r, c);
                    int x = offsetX + c * cellSize;
                    int y = offsetY + r * cellSize;

                    Node up = mazeGraph.getNode(r - 1, c);
                    Node down = mazeGraph.getNode(r + 1, c);
                    Node left = mazeGraph.getNode(r, c - 1);
                    Node right = mazeGraph.getNode(r, c + 1);

                    // top
                    if (up == null || !node.getNeighbors().contains(up)) {
                        g2d.draw(new Line2D.Float(x, y, x + cellSize, y));
                    }
                    // bottom
                    if (down == null || !node.getNeighbors().contains(down)) {
                        g2d.draw(new Line2D.Float(x, y + cellSize, x + cellSize, y + cellSize));
                    }
                    // left
                    if (left == null || !node.getNeighbors().contains(left)) {
                        g2d.draw(new Line2D.Float(x, y, x, y + cellSize));
                    }
                    // right
                    if (right == null || !node.getNeighbors().contains(right)) {
                        g2d.draw(new Line2D.Float(x + cellSize, y, x + cellSize, y + cellSize));
                    }
                }
            }
        }

        private Color terrainColor(Node node) {
            Node.Terrain t = node.getTerrain();
            switch (t) {
                case GRASS:
                    return new Color(80, 190, 120);  // hijau rumput
                case MUD:
                    return new Color(160, 110, 60);  // coklat lumpur
                case WATER:
                    return new Color(60, 140, 200);  // biru air
                case DEFAULT:
                default:
                    return new Color(60, 100, 160);  // default
            }
        }
    }
}
