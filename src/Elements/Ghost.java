package Elements;

import graph.Point;
import enums.GhostType;
import enums.Mode;
import java.util.ArrayList;
import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

/**
 * Ghost Class:
 * Represents the ghosts in the Pac-Man game.
 * Inherits from GameObject, meaning it has position, speed, and an image.
 * The Ghost class adds behavior and states specific to ghosts:
 * - NORMAL mode: Ghost chases Pac-Man with standard speed.
 * - VULNERABLE mode: Ghost is blue and can be eaten by Pac-Man for a limited time.
 * - DIED mode: Ghost returns to its house after being eaten.
 */

public class  Ghost extends GameObject {

    public Mode mode;                // Current mode of the ghost: NORMAL, VULNERABLE, DIED
    public final GhostType type;     // The specific type of ghost (Blinky, Pinky, Inky, Clyde)
    public ArrayList<Point> path;    // The current path the ghost should follow (list of Points in the maze)
    public AnimatedImage animatedImage; // Used for handling animations in VULNERABLE mode
    public Image[] frames;           // Stores the frames for VULNERABLE or DIED animations if used
    public Point graphPosition;      // The ghost's position in the graph (used for pathfinding)
    public long vulnerableTime;      // Timestamp (in ms) when ghost became vulnerable (for timing out VULNERABLE mode)


    // Movement GIFs
    // represent the .gif files for ghost movement in each direction
    // these get passed to the Ghost constructor
    private final Image gifUp;
    private final Image gifDown;
    private final Image gifLeft;
    private final Image gifRight;
    private final Image[] vulnerableImages; // Holds the two VULNERABLE mode images
    private final Image gifDied;     // Holds the DIED GIF image


    /**
     * Constructor of the class.
     * Initializes a ghost of a given type at a specific row and column in the maze.
     * Sets the ghost into NORMAL mode initially and sets its default speed.
     *
     * @param type The type of the ghost.
     * @param row  Row of the ghost in the board.
     * @param col  Column of the ghost in the board.
    /// @param frames All the images for VULNERABLE/DIED animations.
     * @param gifUp The .gif file for moving up.
     * @param gifDown The .gif file for moving down.
     * @param gifLeft The .gif file for moving left.
     * @param gifRight The .gif file for moving right.
     */

    public Ghost(GhostType type, int row, int col, Image[] vulnerableImages, Image gifUp, Image gifDown, Image gifLeft, Image gifRight, Image gifDied) {
        super(row, col, Speed.GHOST_NORMAL_SPEED);
        mode = Mode.NORMAL;
        this.type = type;
        this.vulnerableImages = vulnerableImages;
        path = new ArrayList<>();
        animatedImage = new AnimatedImage(); // needed for VULNERABLE
        this.gifUp = gifUp;
        this.gifDown = gifDown;
        this.gifLeft = gifLeft;
        this.gifRight = gifRight;
        this.gifDied = gifDied;
        this.setFrameAnimation();
        graphPosition = new Point(row, col);
        vulnerableTime = 0;

        // Verify image loading
        if (gifUp == null || gifDown == null || gifLeft == null || gifRight == null) {
            System.err.println("Ghost " + type + " images failed to load!");
            // Load fallback images or throw exception
        }

    }

    /**
     * resetPosition():
     * Resets the ghost's position back to its "home" coordinates in the maze.
     * This is typically called after the ghost has been eaten (DIED mode) and must return to start.
     * It resets other ghost states like direction, mode, path, and vulnerability timer as well.
     */
    public void resetPosition() {
        // Define home positions for each ghost type
        switch (type) {
            case BLINKY:
                setRow(13);
                setColumn(13);
                break;
            case PINKY:
                setRow(13);
                setColumn(14);
                break;
            case INKY:
                setRow(14);
                setColumn(13);
                break;
            case CLYDE:
                setRow(14);
                setColumn(14);
                break;
        }

        // Update the Ghost's screen coordinates based on maze cell
        setX(getColumn() * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING);
        setY(getRow() * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING);

        // Set default direction and mode back to normal chasing behavior
        direction = KeyCode.RIGHT;  // Set default direction
        mode = Mode.NORMAL;        // Return to normal mode
        path.clear();              // Clear any existing path
        vulnerableTime = 0;        // Reset vulnerable timer
        graphPosition = new Point(getRow(), getColumn());  // Update graph position
    }


    /**
     * render(GraphicsContext graphicsContext):
     * Renders the ghost on the canvas based on its current mode and direction.
     * - NORMAL: Show direction-specific GIF (up/down/left/right).
     * - VULNERABLE: Show one of the two vulnerable images, alternating every 500ms for a "flashing" effect.
     * - DIED: Show the died GIF image.
     *
     * @param graphicsContext The GraphicsContext used to draw on the canvas.
     */
    @Override
    public void render(GraphicsContext graphicsContext) {
        switch (mode) {
            case NORMAL:
                //Used GIFs for movement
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
                        this.setImage(gifRight); // Default to RIGHT
                        break;
                }
                break;

            case VULNERABLE:
                // Alternate between the two VULNERABLE images
                this.setImage(getAlternatingImage(vulnerableImages));
                break;

            case DIED:
                // Display the GIF image for death
                this.setImage(gifDied);

                break;
        }

        // Draw the final selected image at the ghost's current coordinates
        graphicsContext.drawImage(this.getImage(), this.getX(), this.getY());
    }

    /**
     * getAlternatingImage(Image[] images):
     * Utility method used in VULNERABLE mode to alternate between two images based on time.
     * This creates a flashing effect indicating that vulnerability will end soon.
     *
     * @param images An array of two images to alternate between.
     * @return The currently chosen image based on elapsed time.
     */
    private Image getAlternatingImage(Image[] images) {
        long currentTime = System.currentTimeMillis();
        int index = (int) ((currentTime / 500) % 2); // Alternate every 500ms
        return images[index];
    }

    /**
     * setFrameAnimation():
     * Sets up the frames for the ghost's animation based on its mode.
     * For NORMAL and DIED, we rely on GIF images that self-animate.
     * For VULNERABLE mode, this method could be used to switch the image frames after certain time intervals.
     *
     * Currently, this method is a no-op for NORMAL/DIED since they don't require this logic;
     * it mainly updates the vulnerable frames if needed.
     */
    public void setFrameAnimation() {
        long currMilliTime = System.currentTimeMillis();

        // No-op for NORMAL or DIED since GIFs handle animation
        if (Objects.requireNonNull(mode) == Mode.VULNERABLE) {
            System.arraycopy(frames, (currMilliTime - vulnerableTime < 5000) ? 8 : 16, animatedImage.frames, 0, 8);
            animatedImage.frames = vulnerableImages;
        }
    }

    /**
     * setGhostSpeed(double speedFactor):
     * Adjusts the ghost's speed based on its mode and a level-dependent speed factor.
     * - NORMAL: Use base normal speed (with a slight reduction for Pinky).
     * - VULNERABLE: Slower than normal, making them easier for Pac-Man to chase.
     * - DIED: Uses a special faster speed to return to the ghost house quickly.
     *
     * @param speedFactor A multiplier that scales speeds depending on the current level or difficulty.
     */
    public void setGhostSpeed(double speedFactor) {
        switch (mode) {
            case NORMAL:
                if (type.equals(GhostType.PINKY))
                    this.setSpeed(speedFactor * Speed.GHOST_NORMAL_SPEED - 0.008);
                else
                    this.setSpeed(speedFactor * Speed.GHOST_NORMAL_SPEED);
                break;
            case VULNERABLE:
                this.setSpeed(speedFactor * Speed.GHOST_VULNERABLE_SPEED);
                break;
            case DIED:
                this.setSpeed(Speed.GHOST_DIED_SPEED);
                break;
            default:
                this.setSpeed(0);
                break;
        }
    }

    /**
     * AnimatedImage inner class:
     * A helper class that can store a set of frames and a duration.
     * Primarily intended for handling animations (e.g., for VULNERABLE mode)
     * and could be extended for more complex frame-by-frame animations if needed.
     */
    public static class AnimatedImage {
        public Image[] frames;
        public double duration;

        public AnimatedImage() {
            this.frames = new Image[0];
            this.duration = 0;
        }

    }
}

