package Elements;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


/**
 * Pellet Class:
 * The Pellet class is a child class of GameObject that represents the Pellets that Pac-Man eats throughout the game.
 *
 */

public class Pellet extends GameObject {
    private final int value;

    /**
     * Constructor:
     * @param row: row position of the Pellet within the maze game.
     * @param col: column position of the Pellet in the maze game.
     * @param image: Image of the Pellet
     */
    public Pellet(int row, int col, Image image) {
        super(row, col, image);
        value = 10;
    }

    @Override
    public void render(GraphicsContext graphicsContext) {
        graphicsContext.drawImage(this.getImage(), this.getX() + 14, this.getY() + 14);
    }

    //@return - the value of the food
    public int getValue() {
        return value;
    }
}