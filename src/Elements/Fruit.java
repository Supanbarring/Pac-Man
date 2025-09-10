package Elements;

import enums.FruitType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;


/**
 * Fruit Class:
 * The Fruit class is a child class of GameObject that represents the fruits that Pac-Man can eat throughout the game.
 *
 */

public class Fruit extends GameObject {

    public FruitType type;
    public int value;

    /**
     * Constructor of the class.
     *
     * @param row: Row of the fruit in the board.
     * @param col: Column of the fruit in the board.
     * @param type: Fruit type.
     * @param value: Fruit value in terms of score.
     * @param image: Image of the fruit.
     */
    public Fruit(int row, int col, FruitType type, int value, Image image) {
        super(row, col, image);
        this.type = type;
        this.value = value;
    }

    // Getter for type
    public FruitType getType() {
        return type;
    }

    @Override
    public void render(GraphicsContext graphicsContext) {
        graphicsContext.drawImage(this.getImage(), this.getX(), this.getY());
    }

}