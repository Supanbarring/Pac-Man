package Elements;

import enums.Mode;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

/**
 * PacMan Class:
 * PacMan class is a child class of GameObject that represents the ghosts that are within the Pac-Man game.
 *
 */
public class PacMan extends GameObject {

    // GIFs for movement
    private final Image gifUp;
    private final Image gifDown;
    private final Image gifLeft;
    private final Image gifRight;

    //GIF for PacMan dying
    private final Image gifDied;


    public Mode mode;
    public long diedTime;
    public int eatenPacPellets;


    /**
     * The class constructor.
     *
     * @param gifUp Pac-Man's movement animation when moving up.
     * @param gifDown Pac-Man's movement animation when moving down.
     * @param gifLeft Pac-Man's movement animation when moving left.
     * @param gifRight Pac-Man's movement animation when moving right.
     * @param gifDied Pac-Man's "DIED" animation when colliding with a ghost.
     */
    public PacMan(Image gifUp, Image gifDown, Image gifLeft, Image gifRight, Image gifDied) {
        super(23, 14, 0.11); // Starting position and speed
        this.gifUp = gifUp;
        this.gifDown = gifDown;
        this.gifLeft = gifLeft;
        this.gifRight = gifRight;
        this.gifDied = gifDied;
        this.mode = Mode.NORMAL;
        this.eatenPacPellets = 0;
    }

    @Override
    public void render(GraphicsContext graphicsContext) {
        switch (mode) {
            case NORMAL:
                // Update image based on current direction
                updateDirectionImage();
                break;
            case DIED:
                this.setImage(gifDied);
                break;
        }

        graphicsContext.drawImage(this.getImage(), this.getX(), this.getY());
    }

    /**
     * Updates Pac-Man's position on the board.
     *
     * @param gameBoard The current game board.
     */
    public void updatePosition(GameBoards gameBoard) {
        int newRow = getRow();
        int newCol = getColumn();

        // Determine the new position based on direction
        switch (nextDirection != null ? nextDirection : direction) {
            case UP -> newRow--;
            case DOWN -> newRow++;
            case LEFT -> newCol--;
            case RIGHT -> newCol++;
        }

        if (newRow == 14 && newCol == 0) { // Wrap from left to right
            newCol = 27;
        } else if (newRow == 14 && newCol == 27) { // Wrap from right to left
            newCol = 0;
        }

        // Check if the new position is valid
        if (gameBoard.isNavigable(newRow, newCol)) {
            setRow(newRow);
            setColumn(newCol);

            // Calculate new X and Y based on layout
            setX(getColumn() * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING);
            setY(getRow() * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING);
        } else {
            System.out.println("Pac-Man tried to move to an invalid cell.");
        }

        // Reset nextDirection
        nextDirection = null;
    }

    /*
      Resets Pac-Man's position after losing a life.
     */

    /**
     * Get the key pressed by the player and store it in the nextDirection attribute.
     *
     * @param scene: The game scene.
     **/
    public void setNextDirection(Scene scene) {
        scene.setOnKeyPressed((KeyEvent e) -> {
            KeyCode key = e.getCode();
            if (key == KeyCode.LEFT || key == KeyCode.RIGHT
                    || key == KeyCode.UP || key == KeyCode.DOWN) {
                nextDirection = key;
                direction = key;  // Add this line to update direction immediately
                // Update image based on new direction
                updateDirectionImage();
            }
        });
    }

    private void updateDirectionImage() {
        switch (direction) {
            case LEFT:
                this.setImage(gifLeft);
                break;
            case RIGHT:
                this.setImage(gifRight);
                break;
            case UP:
                this.setImage(gifUp);
                break;
            case DOWN:
                this.setImage(gifDown);
                break;
            default:
                this.setImage(gifRight); // Default to right
                break;
        }
    }

    public void resetPosition() {
        setRow(23);
        setColumn(14);
        setX(getColumn() * getProportionX());
        setY(getRow() * getProportionY());
        direction = KeyCode.UNDEFINED;
        nextDirection = KeyCode.UNDEFINED;
    }


    /**
     * Enters "DIED" mode for Pac-Man.
     * This method changes Pac-Man's mode to "DIED" and records the time of death.
     * The "DIED" mode indicates that Pac-Man has collided with a ghost and needs to
     * wait for a buffer period before respawning.
     */
    public void enterDiedMode() {
        mode = Mode.DIED;
        diedTime = System.currentTimeMillis(); // Record the current time
    }

    /**
     * Handles the respawn buffer for Pac-Man.
     * This method checks if the buffer period (2 seconds) after entering "DIED" mode has passed.
     * If the buffer period is complete, it calls the method to exit "DIED" mode and resets Pac-Man's position.
     */
    public void handleRespawnBuffer() {
        if (mode == Mode.DIED) {
            long currentTime = System.currentTimeMillis();
            if (currentTime - diedTime >= 2000) { // 2-second buffer
                exitDiedMode();
            }
        }
    }

    /**
     * Exits "DIED" mode and resets Pac-Man's position.
     * This method changes Pac-Man's mode back to "NORMAL" and resets his position
     * on the game board, preparing him to re-enter gameplay.
     */
    public void exitDiedMode() {
        mode = Mode.NORMAL;
        resetPosition(); // Reset Pac-Man's position
    }

}

