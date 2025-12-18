import java.util.ArrayList;
import java.util.List;

public class Node {

    public enum Terrain {
        DEFAULT,   // cost 0
        GRASS,     // cost 1
        MUD,       // cost 5
        WATER      // cost 10
    }

    private final int row;
    private final int col;
    private final int index;
    private final List<Node> neighbors = new ArrayList<>();

    private Terrain terrain = Terrain.DEFAULT;

    public Node(int row, int col, int index) {
        this.row = row;
        this.col = col;
        this.index = index;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getIndex() {
        return index;
    }

    public List<Node> getNeighbors() {
        return neighbors;
    }

    public void addNeighbor(Node neighbor) {
        if (neighbor != null && !neighbors.contains(neighbor)) {
            neighbors.add(neighbor);
        }
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public void setTerrain(Terrain terrain) {
        this.terrain = terrain;
    }

    /**
     * Biaya untuk "masuk" ke node ini.
     */
    public int getCost() {
        switch (terrain) {
            case GRASS:
                return 1;
            case MUD:
                return 5;
            case WATER:
                return 10;
            case DEFAULT:
            default:
                return 0;
        }
    }

    @Override
    public String toString() {
        return "Node(" + row + "," + col + "," + terrain + ")";
    }
}
