package main;
import Elements.*;
import enums.*;
import java.util.ArrayList;

import Elements.GameBoards;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.KeyCode;

/**
 * Model Class:
 * Acts as the core logic handler or "engine" of the Pac-Man game.
 * Responsibilities include:
 * - Managing the player's score and remaining lives
 * - Handling movement and collision logic for Pac-Man and ghosts
 * - Updating game state such as level progression and ghost vulnerabilities
 * - Integrating with GameBoards to ensure movements and collisions respect the maze layout
 */


public class Model {

    public int score;
    private static int lives;
    private int eatenGhosts;
    private double speedFactor;
    public int level;

    /**
     * Constructor of the class.
     * Initializes score, lives, level, and the initial speed factor.
     */
    public Model() {
        score = 0; // Initialize score to zero
        lives = 3; // Start with 3 lives
        level = 1; // Begin at level 1
        eatenGhosts = 0; // No ghosts eaten initially
        this.setSpeedFactor();
    }

    /**
     * updateGhosts():
     * Updates the state and position of all ghosts in the game.
     * Decides how each ghost should move based on its current mode:
     * - NORMAL: Move toward Pac-Man.
     * - VULNERABLE: Move randomly to avoid Pac-Man.
     * - DIED: Return to ghost house.
     * After movement, checks for collisions between Pac-Man and ghosts and handles them appropriately.
     * Also checks whether the ghost should return to NORMAL mode after VULNERABLE time expires.
     *
     * @param board The current game board layout.
     * @param pacMan The Pac-Man object.
     * @param ghosts A list of all the Ghost objects in the game.
     */
    public void updateGhosts(GameBoards board, PacMan pacMan, ArrayList<Ghost> ghosts) {
        for (Ghost ghost : ghosts) {
            // Initialize path if null
            if (ghost.path == null) {
                ghost.path = new ArrayList<>();
            }

            // Update ghost position based on mode
            switch (ghost.mode) {
                case NORMAL:
                    moveGhostTowardsPacman(ghost, pacMan, board);
                    break;
                case VULNERABLE:
                    moveGhostRandomly(ghost, board);
                    break;
                case DIED:
                    moveGhostToHome(ghost, board);
                    break;
            }

            // Check if the ghost collides with Pac-Man after movement
            if (areColliding(pacMan, ghost) && pacMan.mode != Mode.DIED) {
                handleGhostCollision(ghost, pacMan); // Only handle collision if not already in DIED mode
            }

            // Update ghost speed based on current mode and level difficulty
            ghost.setGhostSpeed(speedFactor);

            // If VULNERABLE time expired (8 seconds), revert ghost to NORMAL mode
            if (ghost.mode == Mode.VULNERABLE &&
                    System.currentTimeMillis() - ghost.vulnerableTime > 8000) {
                ghost.mode = Mode.NORMAL;
                ghost.setGhostSpeed(speedFactor);
            }
        }
    }


    /**
     * moveGhostTowardsPacman():
     * Moves a ghost in a direction that brings it closer to Pac-Man.
     * Compares the ghost's row and column to Pac-Man's position and chooses a direction
     * that reduces that distance.
     *
     * If the ghost is at a boundary, it adjusts direction to avoid getting stuck.
     *
     * @param ghost The ghost to move.
     * @param pacMan The Pac-Man object.
     * @param board The current game board.
     */
    private void moveGhostTowardsPacman(Ghost ghost, PacMan pacMan, GameBoards board) {
        int ghostRow = ghost.getRow();
        int ghostCol = ghost.getColumn();
        int pacRow = pacMan.getRow();
        int pacCol = pacMan.getColumn();

        // If near boundary, change direction to move away from edges
        if (ghostRow <= 1 || ghostRow >= board.getCurrentMaze().length - 2 ||
                ghostCol <= 1 || ghostCol >= board.getCurrentMaze()[0].length - 2) {
            // If near boundary, move away from it
            if (ghostRow <= 1) ghost.direction = KeyCode.DOWN;
            if (ghostRow >= board.getCurrentMaze().length - 2) ghost.direction = KeyCode.UP;
            if (ghostCol <= 1) ghost.direction = KeyCode.RIGHT;
            if (ghostCol >= board.getCurrentMaze()[0].length - 2) ghost.direction = KeyCode.LEFT;
        } else {
            // Decide direction based on largest difference (vertical or horizontal)
            if (Math.abs(ghostRow - pacRow) > Math.abs(ghostCol - pacCol)) {
                if (ghostRow < pacRow) {
                    ghost.direction = KeyCode.DOWN;
                } else if (ghostRow > pacRow) {
                    ghost.direction = KeyCode.UP;
                }
            } else {

                // Horizontal difference is greater or equal
                if (ghostCol < pacCol) {
                    ghost.direction = KeyCode.RIGHT;
                } else if (ghostCol > pacCol) {
                    ghost.direction = KeyCode.LEFT;
                }
            }
        }

        move(ghost, board);
    }

    /**
     * moveGhostRandomly():
     * Causes a ghost in VULNERABLE mode to move randomly.
     * Occasionally changes direction to create erratic, unpredictable movement.
     *
     * @param ghost The ghost to move randomly.
     * @param board The current game board.
     */
    private void moveGhostRandomly(Ghost ghost, GameBoards board) {
        // Change direction randomly if at intersection or hitting wall
        if (Math.random() < 0.1) {
            int direction = (int)(Math.random() * 4);
            switch(direction) {
                case 0: ghost.direction = KeyCode.UP; break;
                case 1: ghost.direction = KeyCode.DOWN; break;
                case 2: ghost.direction = KeyCode.LEFT; break;
                case 3: ghost.direction = KeyCode.RIGHT; break;
            }
        }

        move(ghost, board);
    }

    /**
     * moveGhostToHome():
     * For a ghost in DIED mode, moves it back to the ghost house position.
     * Once inside the ghost house, tries to move it back out (upwards),
     * eventually returning it to NORMAL mode.
     *
     * @param ghost The ghost returning to home.
     * @param board The current game board.
     */
    private void moveGhostToHome(Ghost ghost, GameBoards board) {
        // Get current positions
        int ghostRow = ghost.getRow();
        int ghostCol = ghost.getColumn();

        // Define ghost house coordinates based on ghost type
        int homeRow; // Default ghost house row
        int homeCol = switch (ghost.type) {
            case BLINKY -> {
                homeRow = 13;
                yield 13;
            }
            case PINKY -> {
                homeRow = 13;
                yield 14;
            }
            case INKY -> {
                homeRow = 14;
                yield 13;
            }
            case CLYDE -> {
                homeRow = 14;
                yield 14;
            }
        }; // Default ghost house column

        // Check if ghost is in ghost house
        boolean inGhostHouse = board.cells.get(28 * ghostRow + ghostCol).isGhostHouse(board.getCurrentMaze());

        if (inGhostHouse) {
            // If in ghost house, first move up to exit
            if (isValidMove(ghostRow - 1, ghostCol, board)) {
                ghost.direction = KeyCode.UP;
            }
        } else {
            // Move towards home coordinates
            if (Math.abs(ghostRow - homeRow) > Math.abs(ghostCol - homeCol)) {
                if (ghostRow < homeRow && isValidMove(ghostRow + 1, ghostCol, board)) {
                    ghost.direction = KeyCode.DOWN;
                } else if (ghostRow > homeRow && isValidMove(ghostRow - 1, ghostCol, board)) {
                    ghost.direction = KeyCode.UP;
                }
            } else {
                if (ghostCol < homeCol && isValidMove(ghostRow, ghostCol + 1, board)) {
                    ghost.direction = KeyCode.RIGHT;
                } else if (ghostCol > homeCol && isValidMove(ghostRow, ghostCol - 1, board)) {
                    ghost.direction = KeyCode.LEFT;
                }
            }
        }

        move(ghost, board);
    }

    /**
     * isValidMove():
     * Checks if a given cell in the maze can be moved into by a ghost or other element.
     * Ensures the position is not out-of-bounds and not a wall boundary that blocks movement.
     *
     * @param row The target row index.
     * @param col The target column index.
     * @param board The GameBoards object to access the maze.
     * @return true if the move is valid (no wall or boundary blocking), false otherwise.
     */
    private boolean isValidMove(int row, int col, GameBoards board) {
        // Check basic boundaries
        if (row <= 0 || row >= board.getCurrentMaze().length - 1 ||
                col <= 0 || col >= board.getCurrentMaze()[0].length - 1) {
            System.out.println("Move blocked by boundary");
            return false;
        }

        // Get the cell content
        char cell = board.getCurrentMaze()[row][col];

        // Allow movement through any cell except boundary walls
        boolean isBoundaryWall = (row == 0 || row == board.getCurrentMaze().length - 1 ||
                col == 0 || col == board.getCurrentMaze()[0].length - 1) &&
                cell == '#';

        return !isBoundaryWall;
    }

    /**
     * handleGhostCollision():
     * Handles what happens when Pac-Man and a ghost collide:
     * - If ghost is NORMAL, Pac-Man loses a life and enters DIED mode.
     * - If ghost is VULNERABLE, Pac-Man eats the ghost, earns points, and the ghost enters DIED mode.
     *
     * @param ghost The ghost involved in the collision.
     * @param pacMan The Pac-Man object.
     */
    private void handleGhostCollision(Ghost ghost, PacMan pacMan) {
        if (ghost.mode == Mode.NORMAL) {
            pacMan.enterDiedMode(); // Enter "DIED" mode
            PacManGame.removeHeart(); // Remove a life
            lives--;
        } else if (ghost.mode == Mode.VULNERABLE) {
            eatenGhosts++;

            // Eating a ghost yields increasing points each time during the same power-up
            score += 200 * ((int) Math.pow(2, eatenGhosts - 1));
            ghost.mode = Mode.DIED;
            ghost.resetPosition();  // This will send each ghost back home
        }
    }

    /**
     * move():
     * Moves a given GameObject (Pac-Man or ghost) one step in its current direction,
     * considering its speed and the maze configuration.
     * Checks portal wrap-around and updates position if the move is valid.
     *
     * @param elem The element (Pac-Man or Ghost) to move.
     * @param board The game board used to check walls and portals.
     */
    public void move(GameObject elem, GameBoards board) {
        // Get the current position of the element
        int col = elem.getColumn();
        int row = elem.getRow();
        double x = elem.getX();
        double y = elem.getY();
        boolean isGhost = (elem instanceof Ghost);
        int propX = elem.getProportionX();
        int propY = elem.getProportionY();

        // Calculate potential next position
        int nextRow = row;
        int nextCol = col;
        double nextX = x;
        double nextY = y;

        // Get the speed of the element
        double speed = elem.getSpeed();

        // Determine next position based on direction and speed
        switch (elem.direction) {
            case LEFT:
                if (board.cells.get(28 * row + col).isLeftPortal(board.getCurrentMaze())) {
                    nextCol = board.getCurrentMaze()[0].length;
                    elem.doubleCol = nextCol;
                    nextX = propX * nextCol;
                } else {
                    elem.doubleCol -= speed;
                    nextCol = (elem.doubleCol > col - 1) ? col : col - 1;
                    nextX = x - propX * speed;
                }
                break;

            case RIGHT:
                if (board.cells.get(28 * row + col).isRightPortal(board.getCurrentMaze())) {
                    nextCol = -1;
                    elem.doubleCol = nextCol;
                    nextX = propX * nextCol;
                } else {
                    elem.doubleCol += speed;
                    nextCol = (elem.doubleCol < col + 1) ? col : col + 1;
                    nextX = x + propX * speed;
                }
                break;

            case UP:
                elem.doubleRow -= speed;
                nextRow = (elem.doubleRow > row - 1) ? row : row - 1;
                nextY = y - propY * speed;
                break;

            case DOWN:
                elem.doubleRow += speed;
                nextRow = (elem.doubleRow < row + 1) ? row : row + 1;
                nextY = y + propY * speed;
                break;
        }

        // If a ghost, verify the move is valid. If not, don't move.
        if (!isGhost || (isGhost && isValidMove(nextRow, nextCol, board))) {
            elem.setColumn(nextCol);
            elem.setRow(nextRow);
            elem.setX(nextX);
            elem.setY(nextY);
        } else {
            System.out.println("Move blocked - invalid position"); // Debug
        }
    }


    /**
     * areColliding(GameObject o1, GameObject o2):
     * Checks if two game objects (e.g., Pac-Man and a ghost) collide.
     * Uses bounding rectangles and intersection checks to determine if their areas overlap.
     *
     * @param o1 First game object.
     * @param o2 Second game object.
     * @return true if the objects' bounding boxes intersect, false otherwise.
     */
    public boolean areColliding(GameObject o1, GameObject o2) {

        int propX, propY;
        double x1, y1, x2, y2;

        propX = o1.getProportionX() - 10;
        propY = o1.getProportionY() - 10;

        x1 = o1.getX() + 10;
        y1 = o1.getY() + 10;
        x2 = o2.getX() + 10;
        y2 = o2.getY() + 10;

        return (new Rectangle2D(x1, y1, propX, propY).intersects(
                x2, y2, propX, propY));
    }

    /**
     * getLives():
     * Returns the number of remaining lives.
     *
     * @return The number of lives Pac-Man currently has.
     */
    public static int getLives() {
        return lives;
    }

    /**
     * @return The current level of the game.
     */
    public int getLevel() {
        return level;
    }

    /**
     * Set a new level for the game.
     *
     * @param level New level.
     */
    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * setSpeedFactor():
     * Adjusts the speed factor based on the current level.
     * As the level increases, the speed factor grows, making ghosts and Pac-Man move faster and thus increasing difficulty.
     */
    public void setSpeedFactor() {
        speedFactor = 1 + level * 0.02;
    }

    /**
     * Get the current speed factor.
     *
     * @return The speed factor.
     */
    public double getSpeedFactor() {
        return speedFactor;
    }

    /**
     * levelUp():
     * Handles logic when the player moves to the next level:
     * - Updates the level number
     * - Changes the maze to the new level layout
     * - Resets elements like Pac-Man and ghosts to their initial states
     * - Re-adds foods and power pellets
     *
     * @param gameModel  The Model object controlling game state.
     * @param board      The GameBoards object.
     * @param pacMan     The PacMan object.
     * @param ghosts     The list of Ghosts.
     * @param foods      The list of foods (pellets, power pellets).
     * @param powerUpList The list of power pellets.
     * @param level      The current level (unused in some conditions here).
     */
    public static void levelUp(Model gameModel, GameBoards board, PacMan pacMan,
                               ArrayList<Ghost> ghosts, ArrayList<GameObject> foods, ArrayList<GameObject> powerUpList, int level) {
        // Update to the next level
        int newLevel = gameModel.getLevel() + 1;
        gameModel.setLevel(newLevel);

        // Check if the new level exists in GameBoards
        if (board.levels.containsKey(newLevel)) {
            // Switch to the next level
            board.setCurrentLevel(newLevel);
            board.createCells(); // Refresh the cell structure for the new maze
            board.createMazeGraph(); // Recreate the graph for the new level

            // Reset and adjust game elements
            InitializeElems.resetAllElements();
            if (foods == null) {
                foods = new ArrayList<>();
            }
            foods.clear();
            foods.addAll(InitializeElems.addFoods(board)); // Add new foods for the level
            pacMan.resetPosition();// Reset Pac-Man's position


            // Increases ghost speed for the new level
            if (ghosts != null) {
                for (Ghost ghost : ghosts) {
                    ghost.setSpeed(gameModel.getSpeedFactor() * Speed.GHOST_NORMAL_SPEED);
                    ghost.resetPosition();
                }
            }

            // If at level 3, reinitialize power-ups
            if (level == 3) {
                powerUpList.clear();
                for (GameObject food : InitializeElems.addFoods(board)) {
                    if (food instanceof PowerPellet) {
                        powerUpList.add(food);
                    }
                }
            }


            // Reset Pac-Man's eaten pellet count
            pacMan.eatenPacPellets = 0;

        } else {
            // No more levels, end the game
            System.out.println("Congratulations! You've completed all levels!");
        }
    }

}
