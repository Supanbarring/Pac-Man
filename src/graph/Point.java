package graph;

/**
 * Point Class:
 * Represents a coordinate pair (x, y) in the maze grid.
 *
 * The Point class is fundamental for identifying and working with positions in the maze.
 * It serves as a simple data structure to store and retrieve the row and column (or x and y) indices
 * of any cell in the maze.
 *
 * This is especially important when building a graph representation of the maze, where each node in the graph
 * corresponds to a Point. Ghosts use these points during BFS (Breadth-First Search) to find the shortest path
 * to Pac-Man.
 */
public class Point {

    /**
     * x and y store the horizontal and vertical coordinates, respectively.
     * Typically, in a maze represented as a 2D array, x can correspond to the row index
     * and y can correspond to the column index (or vice versa), depending on the convention chosen.
     */
    private int x;
    private int y;

    /**
     * Constructor:
     * Initializes a Point with the given coordinates.
     *
     * @param x The horizontal coordinate (often corresponds to the row index)
     * @param y The vertical coordinate (often corresponds to the column index)
     */
    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * setX(int x):
     * Updates the horizontal coordinate of this point.
     * This can be used if the position of a node or object changes and you need to reflect that change.
     *
     * @param x The new horizontal coordinate
     */
    public void setX(int x) {
        this.x = x;
    }

    /**
     * setY(int y):
     * Updates the vertical coordinate of this point.
     * Similar to setX, this is useful for dynamically changing the position as the game progresses.
     *
     * @param y The new vertical coordinate
     */
    public void setY(int y) {
        this.y = y;
    }

    /**
     * getX():
     * Retrieves the horizontal coordinate.
     * Called by other classes to determine the row or x-position of this node within the maze.
     *
     * @return The horizontal coordinate x
     */
    public int getX() {
        return x;
    }

    /**
     * getY():
     * Retrieves the vertical coordinate.
     * Used by other classes to find the column or y-position of this node in the maze.
     *
     * @return The vertical coordinate y
     */
    public int getY() {
        return y;
    }

}