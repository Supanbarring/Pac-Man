package Elements;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;

/**
 * GameObject Class:
 * This abstract class is a base for most of the classes within the game.
 *
 */

public abstract class GameObject {

    private Image image;
    private int row;
    private int col;
    private double x;
    private double y;
    private double speed;
    private final int proportionX = 28;
    private final int proportionY = 28;

    public double doubleRow;
    public double doubleCol;
    public KeyCode direction;
    public KeyCode nextDirection;

    /**
     * Constructor of the class.
     *
     * @param row: Row of the element in the 2D array maze.
     * @param col: Column of the element in the 2D array maze.
     * @param image: Image of the element.
     */
    public GameObject(int row, int col, Image image) {
        this.row = row;
        this.col = col;
        doubleRow = row;
        doubleCol = col;
        x = this.proportionX * col;
        y = this.proportionY * row + Layout.BACKGROUND_OFFSET;
        this.speed = 0;
        this.image = image;
        direction = KeyCode.UNDEFINED;
        nextDirection = KeyCode.UNDEFINED;
    }

    /**
     * Constructor for the dynamic elements.
     *
     * @param row Row of the element in the 2D array maze.
     * @param col Column of the element in the 2D array maze.
     * @param speed Initial speed of the element.
     */
    public GameObject(int row, int col, double speed) {
        this.row = row;
        this.col = col;
        doubleRow = row;
        doubleCol = col;
        x = this.proportionX * col;
        y = this.proportionY * row + Layout.BACKGROUND_OFFSET;
        this.speed = speed;
        direction = KeyCode.UNDEFINED;
        nextDirection = direction;
    }


    //Overloaded constructor
    public GameObject(int row, int col) {
        this.row = row;
        this.col = col;
        doubleRow = row;
        doubleCol = col;
        x = this.proportionX * col;
        y = this.proportionY * row + Layout.BACKGROUND_OFFSET;
        this.speed = 0;
        direction = KeyCode.UNDEFINED;
        nextDirection = KeyCode.UNDEFINED;
    }




    //Getter: (getImage):
    // @returns: the Image object that represents
    // the visual appearance of the game object
    //Used for rendering the object on the screen

    public Image getImage() {
        return image;
    }

    //Setter: (setImage):
    //sets a new Image for the game object
    // allows the object's appearance to be changes dynamically
    //This will be served useful for animations or state changes

    public void setImage(Image image) {
        this.image = image;
    }

    //Getter: (getX):
    //@returns: the horizontal screen coordinate (x)
    // where the object is rendered

    public double getX() {
        return x;
    }

    //Setter: (setX):
    //Updates the horizontal screen coordinate of the object
    //enables movement/repositioning

    public void setX(double x) {
        this.x = x;
    }

    //Getter: (getY):
    //@returns: vertical screen coordinate (y) where the object
    //is rendered

    public double getY() {
        return y;
    }

    //Setter: (setY):
    // updates vertical screen coordinate of the object

    public void setY(double y) {
        this.y = y;
    }

    //Getter: (getSpeed):
    //@returns: the current speed of the game object

    public double getSpeed() {
        return speed;
    }

    //Setter: (setSpeed):
    // updates object's speed
    //useful for dynamic elements like Pac-Man and Ghosts

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    //Row Getter: (getRow):
    //@returns: row index of the object in the maze grid

    public int getRow() {
        return row;
    }

    //Row Setter: (setRow):
    //updates row index of the object
    //useful for when an object moves within the maze grid

    public void setRow(int row) {
        this.row = row;
    }

    //Column Getter: (getColumn):
    //@returns: column index of the object in the maze grid

    public int getColumn() {
        return col;
    }

    //Column Setter: (setColumn):
    //updates column index of the object

    public void setColumn(int col) {
        this.col = col;
    }

    // ProportionX:
    // @returns horizontal scaling factor
    // maps grid positions (col) to screen coordinates (x)

    public int getProportionX() {
        return proportionX;
    }

    // ProportionY:
    // @returns vertical scaling factor
    // maps grid positions (row) to screen coordinates (y)

    public int getProportionY() {
        return proportionY;
    }

    // draws the object in the canvas
    public abstract void render(GraphicsContext graphicsContext);
}