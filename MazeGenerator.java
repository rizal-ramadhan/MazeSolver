import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MazeGenerator {

    private final Random random = new Random();

    // Probabilitas menambah edge ekstra antar sel tetangga (semakin besar, maze makin "longgar")
    private static final double EXTRA_CONNECTION_PROB = 0.25;

    /**
     * Generate maze:
     * 1) Bangun spanning tree dengan randomized Prim (supaya semua sel terhubung).
     * 2) Tambah edge ekstra random supaya ada banyak loop / jalur alternatif.
     * 3) Set start, goal dan assign terrain (cost) per cell.
     */
    public void generate(MazeGraph graph) {
        int rows = graph.getRows();
        int cols = graph.getCols();

        boolean[][] inMaze = new boolean[rows][cols];
        boolean[][] inFrontier = new boolean[rows][cols];

        // Start di bawah kiri (bottom-left)
        int startRow = rows - 1;
        int startCol = 0;
        Node start = graph.getNode(startRow, startCol);
        graph.setStartNode(start);

        inMaze[startRow][startCol] = true;

        List<int[]> frontier = new ArrayList<>();
        addFrontierCells(frontier, inFrontier, inMaze, startRow, startCol, rows, cols);

        // ============= Tahap 1: Randomized Prim (spanning tree) =============
        while (!frontier.isEmpty()) {
            int idx = random.nextInt(frontier.size());
            int[] cell = frontier.remove(idx);
            int r = cell[0];
            int c = cell[1];
            inFrontier[r][c] = false;

            // Kalau sudah masuk maze (safety), skip
            if (inMaze[r][c]) {
                continue;
            }

            // Cari tetangga yang SUDAH di maze
            List<Node> mazeNeighbors = new ArrayList<>();
            if (r > 0 && inMaze[r - 1][c])        mazeNeighbors.add(graph.getNode(r - 1, c));
            if (r < rows - 1 && inMaze[r + 1][c]) mazeNeighbors.add(graph.getNode(r + 1, c));
            if (c > 0 && inMaze[r][c - 1])        mazeNeighbors.add(graph.getNode(r, c - 1));
            if (c < cols - 1 && inMaze[r][c + 1]) mazeNeighbors.add(graph.getNode(r, c + 1));

            if (mazeNeighbors.isEmpty()) {
                // Kalau nggak punya tetangga yang sudah di maze, lewati saja
                // (frontier lain akan menghubungkan area ini)
                continue;
            }

            Node current = graph.getNode(r, c);
            Node neighbor = mazeNeighbors.get(random.nextInt(mazeNeighbors.size()));
            graph.addUndirectedEdge(current, neighbor);

            inMaze[r][c] = true;
            addFrontierCells(frontier, inFrontier, inMaze, r, c, rows, cols);
        }

        // Goal di pojok kanan atas
        Node goal = graph.getNode(0, cols - 1);
        graph.setGoalNode(goal);

        // ============= Tahap 2: Tambahkan edge ekstra (multi-solution) =============
        addRandomExtraConnections(graph, EXTRA_CONNECTION_PROB);

        // ============= Tahap 3: Assign terrain / cost =============
        assignTerrain(graph);
    }

    /**
     * Tambah tetangga ke frontier jika:
     *  - masih di dalam grid
     *  - belum masuk maze
     *  - belum ada di frontier
     */
    private void addFrontierCells(List<int[]> frontier,
                                  boolean[][] inFrontier,
                                  boolean[][] inMaze,
                                  int r, int c,
                                  int rows, int cols) {
        int[][] dirs = {
                {-1, 0},
                {1, 0},
                {0, -1},
                {0, 1}
        };

        for (int[] d : dirs) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) continue;

            if (!inMaze[nr][nc] && !inFrontier[nr][nc]) {
                inFrontier[nr][nc] = true;
                frontier.add(new int[]{nr, nc});
            }
        }
    }

    /**
     * Tambah beberapa koneksi ekstra antar sel tetangga grid
     * supaya terbentuk loop & banyak rute alternatif.
     *
     * Di sini hanya cek tetangga kanan & bawah untuk menghindari duplikasi.
     */
    private void addRandomExtraConnections(MazeGraph graph, double probability) {
        int rows = graph.getRows();
        int cols = graph.getCols();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Node current = graph.getNode(r, c);

                // Tetangga kanan
                if (c + 1 < cols) {
                    Node right = graph.getNode(r, c + 1);
                    if (!current.getNeighbors().contains(right)
                            && random.nextDouble() < probability) {
                        graph.addUndirectedEdge(current, right);
                    }
                }

                // Tetangga bawah
                if (r + 1 < rows) {
                    Node down = graph.getNode(r + 1, c);
                    if (!current.getNeighbors().contains(down)
                            && random.nextDouble() < probability) {
                        graph.addUndirectedEdge(current, down);
                    }
                }
            }
        }
    }

    /**
     * Assign terrain ke tiap node.
     * Start dan goal diset DEFAULT (cost 0).
     */
    private void assignTerrain(MazeGraph graph) {
        int rows = graph.getRows();
        int cols = graph.getCols();
        Node start = graph.getStartNode();
        Node goal = graph.getGoalNode();

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Node node = graph.getNode(r, c);

                // Start & goal: default (biar fair)
                if (node == start || node == goal) {
                    node.setTerrain(Node.Terrain.DEFAULT);
                    continue;
                }

                int roll = random.nextInt(100);
                if (roll < 40) {
                    node.setTerrain(Node.Terrain.GRASS);    // 40% cost 1
                } else if (roll < 70) {
                    node.setTerrain(Node.Terrain.MUD);      // 30% cost 5
                } else if (roll < 90) {
                    node.setTerrain(Node.Terrain.WATER);    // 20% cost 10
                } else {
                    node.setTerrain(Node.Terrain.DEFAULT);  // 10% cost 0
                }
            }
        }
    }
}
