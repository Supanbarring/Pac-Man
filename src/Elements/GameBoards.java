package Elements;

import graph.Graph;
import graph.Point;
import java.util.ArrayList;
import java.util.HashMap;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * GameBoards class:
 * The GameBoards class serves as the blueprint for managing the maze layouts, levels, and navigational structure of the game.
 * It extends the GameObject class and encapsulates features such as storing dynamic level configurations,
 * rendering the game board, and creating a graph representation of the maze for pathfinding.
 * This class dynamically processes multiple levels stored in a map, allowing transitions between levels and
 * enables features such as portal wrap-around and navigable cell identification. By leveraging encapsulation and reusability,
 * GameBoards provides methods for setting the current level, accessing maze data, and integrating gameplay elements such
 * as walls, pellets, fruits, and power-ups. Additionally, the class supports rendering each level with graphics,
 * making it an integral part to the visual and functional core of the game.*
 * Key Features of GameBoards class:
 *      1.Inheritance - the GameBoards class inherits the constructor and other attributes from GameObject
 *      2.Dynamic levels - Levels are stored in a HashMap for easy access and setting
 *      3.createMazeGraph method dynamically processes the current maze
 *      4.Encapsulation - methods like setCurrentLevel and getCurrentMaze provide controlled access to levels
 *
 */

public class GameBoards extends GameObject {
    public HashMap<Integer, char[][]> levels; // Maps each level number to its corresponding 2D char array maze
    private char[][] currentMaze;         // Represents the current active level
    public ArrayList<Cell> cells;       // A list of Cell objects representing each position in the current maze
    public Graph mazeGraph;             // Graph representation of the maze for pathfinding
    // Represents Pac-Man on the board

    /**
     * Constructor:
     * Initializes the GameBoards object, sets default positions, loads all predefined levels,
     * and chooses level 1 by default. Also creates the cells list and builds the graph.
     *
     * Super(0, 0) calls the GameObject constructor with a default row and column (not particularly used here).
     */
    public GameBoards() {
        super(0, 0); // Initialize GameObject with default row and col
        levels = new HashMap<>();
        initializeLevels();
        setCurrentLevel(1); // Default to level 1
        cells = new ArrayList<>();
        createCells();
        createMazeGraph();

    }

    /**
     * initializeLevels():
     * Loads multiple maze configurations (level layouts) into the HashMap 'levels'.
     * Each entry maps an integer (level number) to a 2D char array representing the maze.
     * The maze uses specific characters to represent walls (#), pellets (.), power pellets (O),
     * fruits (a, c, s), ghost house (*), empty spaces (' '), and portals ('$').
     *
     * This method hardcodes three different level layouts, providing variety and complexity.
     */

    private void initializeLevels() {
        levels.put(1, new char[][] {
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', 'O', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', 'a', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', 'O', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', ' ', ' ', '.', ' ', ' ', '.', ' ', ' ', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '*', '*', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '*', '*', '*', '*', '*', '*', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'$', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '*', '*', '*', '*', '*', '*', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '$'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '*', '*', '*', '*', '*', '*', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '#', '#', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', 'c', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', 'O', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', 'O', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', 's', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'}
        });

        levels.put(2, new char[][] {
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#', '.', '.', '.', '.', '.', '#', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', 'O', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', 'O', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '.', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', ' ', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '.', 'a', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#', '.', '#'},
                {'#', '.', '.', '.', '#', '#', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '#', '#', '.', '.', '.', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', ' ', ' ', ' ', ' ', ' ', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '*', '*', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'$', ' ', ' ', ' ', ' ', ' ', '.', ' ', ' ', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', ' ', ' ', '.', ' ', ' ', ' ', ' ', ' ', '$'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '#', '#', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', 'O', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', 'c', ' ', ' ', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', 'O', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', 's', '#'},
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'}
        });


        levels.put(3, new char[][] {
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '#', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', 'a', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '.', '.', '.', '.', '.', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', ' ', '#', '#', ' ', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', ' ', '#', '#', ' ', '#', '#', '#', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '*', '*', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '.', '#'},
                {'$', ' ', ' ', ' ', ' ', ' ', '.', ' ', ' ', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', ' ', ' ', '.', ' ', ' ', ' ', ' ', ' ', '$'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '*', '*', '*', '*', '*', '*', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', '#', '#', '#', '#', '#', '#', '#', '#', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', ' ', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#'},
                {'#', '.', 'c', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', 'O', '.', '.', '#', '#', '.', '.', '.', '.', '.', '.', '.', ' ', ' ', '.', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', 'O', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '.', '#', '#', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', '.', '.', '.', '.', '#', '#', 's', '.', '.', '.', '.', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#', '#', '.', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '.', '#'},
                {'#', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '.', '#'},
                {'#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#', '#'}
        });
    }

    /**
     * setCurrentLevel(int level):
     * Updates 'currentMaze' to the specified level's maze layout.
     * Throws an exception if the requested level doesn't exist.
     *
     * @param level The level number to switch to.
     */
    public void setCurrentLevel(int level) {
        if (levels.containsKey(level)) {
            currentMaze = levels.get(level);
        } else {
            throw new IllegalArgumentException("Level " + level + " does not exist.");
        }
    }

    /**
     * getCurrentMaze():
     * Provides read-only access to the currently active maze (2D char array).
     * Useful for other classes (e.g., PacManGame, Model, or rendering code) to know the layout.
     *
     * @return The currentMaze 2D char array.
     */
    public char[][] getCurrentMaze() {
        return currentMaze;
    }

    /**
     * createMazeGraph():
     * Constructs a graph representation (mazeGraph) of the current maze.
     * Iterates over every cell in currentMaze and checks if it's navigable.
     * If so, calls addEdges() to connect it to its navigable neighbors.
     *
     * The resulting graph is used by ghosts (via BFS or shortest path algorithms)
     * to find paths through the maze.
     */
    public void createMazeGraph() {
        mazeGraph = new Graph();
        for (int i = 0; i < currentMaze.length; i++) {
            for (int j = 0; j < currentMaze[0].length; j++) {
                if (isNavigable(i, j)) {
                    Point p = new Point(i, j);
                    addEdges(p, i, j); //Adds edges, including wrap-around
                }
            }
        }
    }

    /**
     * isNavigable(int row, int col):
     * Determines if a given cell is passable by Pac-Man or ghosts.
     * Non-navigable cells are typically walls (#) or the ghost house walls (*),
     * while navigable cells include pellets (.), power pellets (O), fruits (a,c,s), empty spaces (' '),
     * and portals ($).
     *
     * Checks bounds first to avoid index errors.
     *
     * @param row The row index of the cell.
     * @param col The column index of the cell.
     * @return true if the cell can be traversed, false otherwise.
     */
    public boolean isNavigable(int row, int col) {
        //Ensuring the row and column are within bounds
        if (row < 0 || col < 0 || row >= currentMaze.length || col >= currentMaze[0].length) {
            return false; //Out of bounds
        }
        char cell = currentMaze[row][col];
        return cell == '.'|| cell == 'O' || cell == 'a'|| cell == 'c'|| cell == 's'|| cell == ' ' || cell =='$';
    }

    /**
     * addEdges method:
     * A method that adds edges to the graph representation of the maze (mazeGraph)
     * It is based on whether the neighbouring cells are navigable (we defined whether a cell is navigable in an earlier method)
     * Essentially, the method will connect the current cell to its navigable neighbours.
     * This method also includes the Wrap-Around logic:
     *     - for the left portal, an edge is added to the right portal
     *     - for the right portal, an edge is added to the left portal
     * This method in building a graph representation of the maze will be useful in enable the BFS algorithm,
     * which will be used to determine efficient paths for the Ghosts to move
     * @param p,i,j:
     *             Point "p" = represents the contents of a cell in the maze (like a wall or pellet)
     *             int i, int j = row (i) and column (j) coordinates the current cell in the maze
     */

    private void addEdges(Point p, int i, int j) {
        // Add edge to the cell above, if navigable
        if (i > 0 && isNavigable(i - 1, j)) {
            mazeGraph.addEdge(p, new Point(i - 1, j));
        }
        // Add edge to the cell below, if navigable
        if (i < currentMaze.length - 1 && isNavigable(i + 1, j)) {
            mazeGraph.addEdge(p, new Point(i + 1, j));
        }
        // Add edge to the cell to the left, if navigable
        if (j > 0 && isNavigable(i,j - 1)) {
            mazeGraph.addEdge(p, new Point(i, j - 1));
        }
        // Add edge to the cell to the right, if navigable
        if (j < currentMaze[0].length - 1 && isNavigable(i,j + 1)) {
            mazeGraph.addEdge(p, new Point(i, j + 1));
        }

        // Wrap-around logic for portals
        if (isLeftPortal(i, j)) {
            Point rightPortal = new Point(i, currentMaze[0].length - 1);
            mazeGraph.addEdge(p, rightPortal);
        } else if (isRightPortal(i, j)) {
            Point leftPortal = new Point(i, 0);
            mazeGraph.addEdge(p, leftPortal);
        }
    }

    // Helper method to check if the cell is the left portal
    //The left portal is located at the middle-left of the maze, enabling wrap-around travel.
    private boolean isLeftPortal(int i, int j) {
        return i == (currentMaze.length / 2 - 1) && j == 0;
    }

    // Helper method to check if the cell is the right portal
    // The right portal is located at the middle-right of the maze, mirroring the left portal.
    private boolean isRightPortal(int i, int j) {
        return i == (currentMaze.length / 2 - 1) && j == currentMaze[0].length - 1;
    }


    /**
     * createCells():
     * Builds the 'cells' ArrayList by iterating over the current maze and creating a Cell object for each position.
     * This structure can help with collision detection, checking if a cell is a wall, etc.
     *
     * Each Cell stores row and column indices, allowing other parts of the code to quickly access cell properties.
     */
    public void createCells() {
        cells.clear();
        for (int i = 0; i < currentMaze.length; i++) {             // i -> rows
            for (int j = 0; j < currentMaze[0].length; j++) {      //j -> Columns
                cells.add(new Cell(i, j));
            }
        }
    }

    /**
     * render(GraphicsContext graphicsContext):
     * Draws the current maze on screen.
     *
     * For each cell, determines what type of object or wall is at that position and selects the appropriate image.
     * Pellets, power pellets, fruits, and walls are all rendered according to their character codes.
     *
     * @param graphicsContext The GraphicsContext for drawing on the canvas.
     */
    @Override
    public void render(GraphicsContext graphicsContext) {
        // Load images
        Image wall = new Image("/images/wall.png");
        Image apple = new Image("/images/apple.png");
        Image strawberry = new Image("/images/strawberry.png");
        Image cherry = new Image("/images/cherry.png");
        Image pellets = new Image("/images/download.png");
        Image powerPellet = new Image("/images/superpellet.png");

        // Loop through every cell in the current maze and draw the corresponding image
        for (int i = 0; i < currentMaze.length; i++) {
            for (int j = 0; j < currentMaze[i].length; j++) {
                char cell = currentMaze[i][j];
               // System.out.println("Rendering cell [" + i + "][" + j + "] = " + cell);

                // Calculate position on canvas
                double x = j * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING;
                double y = i * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING;

                // Match characters to images
                if (cell == '#') {
                    graphicsContext.drawImage(wall, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                }else if (cell== 'O') {
                    graphicsContext.drawImage(powerPellet, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                } else if (cell == 'a') {
                    graphicsContext.drawImage(apple, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                } if (cell == '.') {
                    graphicsContext.drawImage(pellets, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                }else if (cell== 'c') {
                    graphicsContext.drawImage(cherry, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                }else if (cell== 's') {
                    graphicsContext.drawImage(strawberry, x, y, Layout.TILE_SIZE, Layout.TILE_SIZE);
                }
            }
        }
    }

}
