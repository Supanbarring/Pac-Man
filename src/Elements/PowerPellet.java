package Elements;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * PowerPellet Class:
 * PowerPellet class is a child class of GameObject that represents the Power Pellets that Pac-Man can "eat" in the game.
 *
 */

public class PowerPellet extends GameObject {
    private final int value;

    /**
     * Constructor:
     * @param row: row position of the Power Pellet in the maze matrix.
     * @param col: column position of the Power Pellet in the maze matrix.
     * @param image: Image of the Power Pellet
     */
    public PowerPellet(int row, int col, Image image) {
        super(row, col, image);
        value = 50;
    }

    @Override
    public void render(GraphicsContext graphicsContext) {
        graphicsContext.drawImage(this.getImage(), this.getX() + 10, this.getY() + 10);
    }

    /**
     *
     * @return The value of the Power Pellet
     */
    public int getValue() {
        return value;
    }

}