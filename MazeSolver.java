import java.util.*;

public class MazeSolver {

    public enum Mode {
        BFS,
        DFS
    }

    public static class SolverResult {
        private final List<Node> visitOrder;
        private final List<Node> path;
        private final int totalCost;

        public SolverResult(List<Node> visitOrder, List<Node> path, int totalCost) {
            this.visitOrder = visitOrder;
            this.path = path;
            this.totalCost = totalCost;
        }

        public List<Node> getVisitOrder() {
            return visitOrder;
        }

        public List<Node> getPath() {
            return path;
        }

        public int getTotalCost() {
            return totalCost;
        }
    }

    // ===================== UNWEIGHTED (BFS / DFS) ==========================

    public SolverResult solveBFS(MazeGraph graph) {
        return solveUnweighted(graph, Mode.BFS);
    }

    public SolverResult solveDFS(MazeGraph graph) {
        return solveUnweighted(graph, Mode.DFS);
    }

    private SolverResult solveUnweighted(MazeGraph graph, Mode mode) {
        Node start = graph.getStartNode();
        Node goal = graph.getGoalNode();
        if (start == null || goal == null) {
            return new SolverResult(Collections.emptyList(), Collections.emptyList(), 0);
        }

        List<Node> visitOrder = new ArrayList<>();
        Map<Node, Node> parent = new HashMap<>();
        Set<Node> visited = new HashSet<>();

        if (mode == Mode.BFS) {
            Queue<Node> queue = new ArrayDeque<>();
            queue.add(start);
            visited.add(start);
            parent.put(start, null);

            while (!queue.isEmpty()) {
                Node current = queue.poll();
                visitOrder.add(current);
                if (current == goal) break;

                for (Node neigh : current.getNeighbors()) {
                    if (!visited.contains(neigh)) {
                        visited.add(neigh);
                        parent.put(neigh, current);
                        queue.add(neigh);
                    }
                }
            }
        } else {
            Deque<Node> stack = new ArrayDeque<>();
            stack.push(start);
            visited.add(start);
            parent.put(start, null);

            while (!stack.isEmpty()) {
                Node current = stack.pop();
                visitOrder.add(current);
                if (current == goal) break;

                for (Node neigh : current.getNeighbors()) {
                    if (!visited.contains(neigh)) {
                        visited.add(neigh);
                        parent.put(neigh, current);
                        stack.push(neigh);
                    }
                }
            }
        }

        List<Node> path = buildPath(goal, parent);
        int cost = computePathCost(path);

        return new SolverResult(visitOrder, path, cost);
    }

    // ===================== DIJKSTRA (WEIGHTED SHORTEST COST) ==========================

    public SolverResult solveDijkstra(MazeGraph graph) {
        Node start = graph.getStartNode();
        Node goal = graph.getGoalNode();
        if (start == null || goal == null) {
            return new SolverResult(Collections.emptyList(), Collections.emptyList(), 0);
        }

        List<Node> visitOrder = new ArrayList<>();
        Map<Node, Integer> dist = new HashMap<>();
        Map<Node, Node> parent = new HashMap<>();
        Set<Node> visited = new HashSet<>();

        // PriorityQueue berdasarkan jarak (cost total)
        PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(dist::get));

        dist.put(start, 0);
        parent.put(start, null);
        pq.add(start);

        while (!pq.isEmpty()) {
            Node current = pq.poll();
            if (visited.contains(current)) continue;
            visited.add(current);
            visitOrder.add(current);

            if (current == goal) break;

            int currentDist = dist.get(current);
            for (Node neigh : current.getNeighbors()) {
                int newDist = currentDist + neigh.getCost();
                if (!dist.containsKey(neigh) || newDist < dist.get(neigh)) {
                    dist.put(neigh, newDist);
                    parent.put(neigh, current);
                    pq.add(neigh);
                }
            }
        }

        if (!dist.containsKey(goal)) {
            return new SolverResult(visitOrder, Collections.emptyList(), 0);
        }

        List<Node> path = buildPath(goal, parent);
        int totalCost = dist.get(goal);
        return new SolverResult(visitOrder, path, totalCost);
    }

    // ===================== A* (A-STAR, WEIGHTED SHORTEST COST) ==========================

    public SolverResult solveAStar(MazeGraph graph) {
        Node start = graph.getStartNode();
        Node goal = graph.getGoalNode();
        if (start == null || goal == null) {
            return new SolverResult(Collections.emptyList(), Collections.emptyList(), 0);
        }

        List<Node> visitOrder = new ArrayList<>();
        Map<Node, Integer> gScore = new HashMap<>();
        Map<Node, Integer> fScore = new HashMap<>();
        Map<Node, Node> parent = new HashMap<>();
        Set<Node> closedSet = new HashSet<>();

        gScore.put(start, 0);
        fScore.put(start, heuristic(start, goal));
        parent.put(start, null);

        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingInt(fScore::get));
        openSet.add(start);

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();
            if (closedSet.contains(current)) continue;

            closedSet.add(current);
            visitOrder.add(current);

            if (current == goal) break;

            int currentG = gScore.get(current);
            for (Node neigh : current.getNeighbors()) {
                int tentativeG = currentG + neigh.getCost();
                if (tentativeG < gScore.getOrDefault(neigh, Integer.MAX_VALUE)) {
                    gScore.put(neigh, tentativeG);
                    int f = tentativeG + heuristic(neigh, goal);
                    fScore.put(neigh, f);
                    parent.put(neigh, current);
                    openSet.add(neigh);
                }
            }
        }

        if (!gScore.containsKey(goal)) {
            return new SolverResult(visitOrder, Collections.emptyList(), 0);
        }

        List<Node> path = buildPath(goal, parent);
        int totalCost = gScore.get(goal);
        return new SolverResult(visitOrder, path, totalCost);
    }

    // ===================== Helper ==========================

    private List<Node> buildPath(Node goal, Map<Node, Node> parent) {
        List<Node> path = new ArrayList<>();
        if (!parent.containsKey(goal)) {
            return path;
        }
        Node cur = goal;
        while (cur != null) {
            path.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(path);
        return path;
    }

    private int computePathCost(List<Node> path) {
        int cost = 0;
        for (Node n : path) {
            cost += n.getCost();
        }
        return cost;
    }

    private int heuristic(Node a, Node b) {
        // Manhattan distance sebagai heuristic
        int dr = Math.abs(a.getRow() - b.getRow());
        int dc = Math.abs(a.getCol() - b.getCol());
        return (dr + dc); // minimal cost per langkah adalah 1 (GRASS)
    }
}
