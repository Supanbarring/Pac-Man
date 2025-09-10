package graph;

import enums.Color;
import java.util.HashSet;
import java.util.Set;

/**
 * Vertex Class:
 * Represents a vertex (or node) within the graph structure used for pathfinding.
 * Each vertex corresponds to a navigable cell (row, col) in the maze, identified by a Point object.
 * The Graph and BFS implementations use Vertex instances to store:
 *  - The position of the cell in the maze.
 *  - BFS-related state such as color (discovery state), distance, and predecessor.
 *  - A list (Set) of neighboring vertices that are reachable directly from this vertex.
 *
 * This class is integral to the BFS algorithm, enabling shortest-path calculations.
 */

public class Vertex {

    public Point label;     // The unique identifier for this vertex (e.g., a cell in the maze)
    public Color color;     // The visitation state of the vertex during BFS (WHITE, GRAY, or BLACK)
    public int distance;    // The BFS distance from the start vertex to this vertex
    public Vertex predecessor; // Used by BFS to reconstruct the shortest path (stores which vertex led to this one)

    // The set of adjacent vertices connected via edges.
    // Using a HashSet prevents duplicates and allows fast lookup.
    public Set<Vertex> neighbours;

    /**
     * Constructor:
     * Initializes a new Vertex with default values for BFS:
     * - label is set to the provided Point, identifying its position in the maze.
     * - color is initially WHITE (unvisited).
     * - distance is set to Integer.MAX_VALUE, representing "infinity" before BFS updates it.
     * - predecessor is null, since we don't know how we reached this vertex yet.
     * - neighbours is a new HashSet<> ready to store adjacent vertices.
     *
     * @param label The Point representing the (row, column) coordinates of the cell in the maze.
     */

    public Vertex(Point label) {
        this.label = label;
        color = Color.WHITE;
        distance = Integer.MAX_VALUE;
        predecessor = null;
        neighbours = new HashSet<>();
    }
}