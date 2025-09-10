package Elements;

/**
 * Cell Class:
 * The purpose of this class is helping in check collisions with the walls
 * as well as determining if the cell is in the left or right portal
 *
 */
public class Cell {
    private final int row;
    private final int col;

    /**
     * Constructor of the class.
     *
     * @param row: The cell's row
     * @param col: The cell's column
     */
    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Given the maze, check if the cell is a wall.
     *
     * @param maze The game data maze
     * @return boolean
     */
    public boolean isWall(char[][] maze) {
        return maze[row][col] == '#';
    }

    /**
     * Given the maze, check if the cell is a wall of the ghosts' house.
     *
     * @param maze The game data maze
     * @return boolean
     */
    public boolean isGhostHouse(char[][] maze) {
        return maze[row][col] == '*';
    }

    /**
     * Given the maze, check if the cell is the left portal.
     *
     * @param maze The game data maze
     * @return boolean
     */
    public boolean isLeftPortal(char[][] maze) {
        return (row == (maze.length / 2 - 1) && col == 0);
    }

    /**
     * Given the maze, check if the cell is the right portal.
     *
     * @param maze The game data maze
     * @return boolean
     */
    public boolean isRightPortal(char[][] maze) {
        return (row == (maze.length / 2 - 1) && col == maze[0].length - 1);
    }
}