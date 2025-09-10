package main;
import Elements.*;
import enums.FruitType;
import enums.GhostType;

import java.util.ArrayList;
import java.util.List;

import enums.Mode;
import javafx.scene.image.Image;

/*
  InitializeElems class:
  this is a class that is responsible for setting up and managing the game's dynamic elements.
  It initializes key components like Pac-Man, ghosts, pellets, power pellets, fruits, and their respective graphics and positions.
  Additionally, it provides methods to reset these elements, ensuring that the game state can be refreshed
  (e.g., when starting a new level or after Pac-Man loses a life).

 */


/**
 * InitializeElems:
 * initializes the dynamic elements of the game:
 *      Pac-Man: Spawns Pac-Man at a valid starting position
 *
 */
// InitializeElems method - initializes the dynamic elements of the game
//

public class InitializeElems {
    private static final int GHOST_SIZE = (int) (Layout.TILE_SIZE * 2); // Making ghosts 2x the tile size


    // Movement GIFs for Pac-Man
    private static final Image pacManGifUp = new Image("/images/up.gif");
    private static final Image pacManGifDown = new Image("/images/down.gif");
    private static final Image pacManGifLeft = new Image("/images/left.gif");
    private static final Image pacManGifRight = new Image("/images/right.gif");

    // GIF image for "DIED" mode
    private static final Image pacManGifDied = new Image("/images/gifDied.gif", GHOST_SIZE, GHOST_SIZE, true, true);

    // Movement GIFs for each ghost
    private static final Image blinkyGifUp = new Image("/images/ghost_blinky_up.gif", GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image blinkyGifDown = new Image("/images/ghost_blinky_down.gif", GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image blinkyGifLeft = new Image("/images/ghost_blinky_left.gif", GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image blinkyGifRight = new Image("/images/ghost_blinky_right.gif", GHOST_SIZE, GHOST_SIZE, true, true);

    private static final Image pinkyGifUp = new Image("/images/ghost_pinky_up.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image pinkyGifDown = new Image("/images/ghost_pinky_down.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image pinkyGifLeft = new Image("/images/ghost_pinky_left.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image pinkyGifRight = new Image("/images/ghost_pinky_right.gif",GHOST_SIZE, GHOST_SIZE, true, true);

    private static final Image inkyGifUp = new Image("/images/ghost_inky_up.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image inkyGifDown = new Image("/images/ghost_inky_down.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image inkyGifLeft = new Image("/images/ghost_inky_left.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image inkyGifRight = new Image("/images/ghost_inky_right.gif",GHOST_SIZE, GHOST_SIZE, true, true);

    private static final Image clydeGifUp = new Image("/images/ghost_clyde_up.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image clydeGifDown = new Image("/images/ghost_clyde_down.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image clydeGifLeft = new Image("/images/ghost_clyde_left.gif",GHOST_SIZE, GHOST_SIZE, true, true);
    private static final Image clydeGifRight = new Image("/images/ghost_clyde_right.gif",GHOST_SIZE, GHOST_SIZE, true, true);

    // Static images for VULNERABLE mode
    private static final Image[] vulnerableImages = {
            new Image("/images/ghost_vulnerable_blue.gif",GHOST_SIZE, GHOST_SIZE, true, true),
            new Image("/images/ghost_vulnerable_white.gif",GHOST_SIZE, GHOST_SIZE, true, true)
    };

    // GIF image for "DIED" mode
    private static final Image ghostDied = new Image("/images/gifDied.gif",GHOST_SIZE, GHOST_SIZE, true, true);

    /**
     * addFoods():
     * populates the game board with pellets and power pellets.
     *
     * @param gameBoards where the food will be added.
     * @return ArrayList comprising the food (pellets and power pellets).
     */

    //Add pellets and power pellets to the board
    static public ArrayList<GameObject> addFoods(GameBoards gameBoards) {

        // Get the current maze from the GameBoards class
        char[][] maze = gameBoards.getCurrentMaze();

        // Images for pellets and power pellets
        Image pelletImage = new Image("/images/pellet.png", 7, 7, true, true);
        Image powerPelletImage = new Image("/images/powerpellet.png", 14, 14, true, true);

        // Instantiate the foods' list
        ArrayList<GameObject> foodList = new ArrayList<>();

        // Loop through the maze and add pellets and power pellets
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[0].length; j++) {
                if (maze[i][j] == '.') {
                    foodList.add(new Pellet(i, j, pelletImage));
                }
                if (maze[i][j] == 'O') {
                    foodList.add(new PowerPellet(i, j, powerPelletImage));
                }
            }
        }
        return foodList;
    }

    /**
     * ArrayList<Ghost> addGhosts():
     * a method in which adds the ghosts to the game.
     * Adds the four ghosts with movement animations and vulnerability states.
     * Sets their initial positions near the ghost house.
     *
     * @return ArrayList containing the ghosts.
     */
    static public ArrayList<Ghost> addGhosts() {
        ArrayList<Ghost> ghostList = new ArrayList<>();

        // Create ghosts with their initial positions
        Ghost blinky = new Ghost(GhostType.BLINKY, 14, 13, vulnerableImages,
                blinkyGifUp, blinkyGifDown, blinkyGifLeft, blinkyGifRight, ghostDied);
        setGhostPosition(blinky, 13);

        Ghost pinky = new Ghost(GhostType.PINKY, 14, 14, vulnerableImages,
                pinkyGifUp, pinkyGifDown, pinkyGifLeft, pinkyGifRight, ghostDied);
        setGhostPosition(pinky, 14);

        Ghost inky = new Ghost(GhostType.INKY, 14, 12, vulnerableImages,
                inkyGifUp, inkyGifDown, inkyGifLeft, inkyGifRight, ghostDied);
        setGhostPosition(inky, 12);

        Ghost clyde = new Ghost(GhostType.CLYDE, 14, 15, vulnerableImages,
                clydeGifUp, clydeGifDown, clydeGifLeft, clydeGifRight, ghostDied);
        setGhostPosition(clyde, 15);

        // Add all ghosts to the list
        ghostList.add(blinky);
        ghostList.add(pinky);
        ghostList.add(inky);
        ghostList.add(clyde);

        // Initialize each ghost's state
        for (Ghost ghost : ghostList) {
            ghost.setGhostSpeed(1.0);
            ghost.mode = Mode.NORMAL;
            ghost.path = new ArrayList<>();
        }

        return ghostList;
    }

    // Helper method to set ghost positions
    private static void setGhostPosition(Ghost ghost, int col) {
        ghost.setRow(14);
        ghost.setColumn(col);
        ghost.setX(col * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING);
        ghost.setY(14 * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING);
    }

    /**
     * addPacMan() method:
     * a method in which adds Pac-Man to the game.
     * This method includes spawning Pac-Man at a valid starting position
     * It also initializes Pac-Man with movement and death animations
     *
     * @return pacMan.
     */
    static public PacMan addPacMan() {
        PacMan pacMan = new PacMan(pacManGifUp, pacManGifDown, pacManGifLeft, pacManGifRight, pacManGifDied);

        // Ensure Pac-Man spawns in an open, valid cell
        char[][] maze = new GameBoards().getCurrentMaze();
        for (int row = 0; row < maze.length; row++) {
            for (int col = 0; col < maze[row].length; col++) {
                if (maze[row][col] == '.') {
                    pacMan.setRow(row);
                    pacMan.setColumn(col);
                    pacMan.setX(col * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING);
                    pacMan.setY(row * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING);
                    //  System.out.println("Pac-Man initialized at Row: " + row + ", Col: " + col);
                    return pacMan;
                }
            }
        }

        throw new IllegalStateException("No valid cell found for Pac-Man to spawn!");

    }

    /**
     * addFruits() method:
     * Dynamically places fruits (cherry, strawberry, apple)
     * on the maze based on predefined markers as well as the current level's layout.
     *
     * @param gameBoards The game board where fruits will be added.
     * @return An ArrayList of Fruit objects added to the game.
     */
    static ArrayList<Fruit> addFruits(GameBoards gameBoards) {
        ArrayList<Fruit> fruitList = new ArrayList<>();

        //  Images for the different types of fruits
        Image cherryImage = new Image("/images/cherry.png", 36, 36, true, true);
        Image strawberryImage = new Image("/images/strawberry.png", 36, 36, true, true);
        Image appleImage = new Image("/images/apple.png", 36, 36, true, true);

        // Get the current maze from GameBoards
        char[][] maze = gameBoards.getCurrentMaze();

        // Loop through the maze to add fruits based on specific markers
        for (int i = 0; i < maze.length; i++) {
            for (int j = 0; j < maze[0].length; j++) {
                if (maze[i][j] == 'c') {  // Cherry location in the maze
                    fruitList.add(new Fruit(i, j, FruitType.CHERRY, 100, cherryImage));
                } else if (maze[i][j] == 's') {  // Strawberry location
                    fruitList.add(new Fruit(i, j, FruitType.STRAWBERRY, 200, strawberryImage));
                } else if (maze[i][j] == 'a') {  // Apple location
                    fruitList.add(new Fruit(i, j, FruitType.APPLE, 300, appleImage));
                }
            }
        }

        return fruitList;
    }




    /**
     * initializeDynamicElements() method:
     * Responsible for creating and aggregating all the dynamic elements
     * within the game into a single list.
     * This list contains all the game objects that are active, interactive,
     * or capable of changing state during gameplay.
     * Reasons for Aggregating a List:
     * 1. Centralizing Management:
     *      - creating a single list makes it easier to iterate through and manage the elements within a game loop
     *      - examples: collision detection, rendering, updating their states
     * 2. Simplifies Rendering:
     *      - game engine is able to loop through gameElements to render all visible objects on the screen,
     *        rather than managing separate lists for each type of object.
     * 3. Game Logic Handling:
     *      - allows to process each type of element together
     *        instead of handling them separately in various parts of the code.
     *      - ensures all dynamic elements follow the same rules for updates, collisions, and rendering
     *
     * @param gameBoards The game board containing all the dynamic elements
     * @return An Arraylist containing all the active, interactive game objects
     */

    static public List<GameObject> initializeDynamicElements(GameBoards gameBoards) {

        // List that holds all dynamic elements in the game
        // of the type "GameObject" because all the dynamic elements (Pac-Man, ghosts, pellets, fruits)
        // either directly inherit or are compatible with GameObject.
        List<GameObject> gameElements = new ArrayList<>();

        // Initialize Pac-Man
        PacMan pacMan = addPacMan(); // addPacMan() is called to create a new PacMan object
        gameElements.add(pacMan); // adding all ghosts to the aggregated list

        // Initialize Ghosts
        ArrayList<Ghost> ghosts = addGhosts(); // creating an ArrayList<Ghost> with all the ghost objects
        gameElements.addAll(ghosts); // adding all ghosts to the aggregated list

        // Initialize Fruits
        // adding fruits (like cherries, strawberries, apples)
        // based on current level layout defined in GameBoards class
        // Fruits are added to the list as they can be collected by Pac-Man
        // and contribute to the gameplay and score.
        ArrayList<Fruit> fruits = addFruits(gameBoards);
        gameElements.addAll(fruits);

        // Initialize Pellets and Power Pellets
        // creating the list of pellets and power pellets
        // by iterating through the maze layout defined in GameBoards class
        ArrayList<GameObject> foods = addFoods(gameBoards);
        gameElements.addAll(foods); //added to the list as they are consumable by Pac-Man and contribute to the score

        // returning the list
        return gameElements;
    }

    /**
     * resetAllElements() method:
     * Resets all dynamic elements in the game to their initial positions.
     * This is useful when starting a new level or after Pac-Man loses a life.
     *
     */
    static public void resetAllElements() {

        // Reset Pac-Man to initial position and reset lives
        PacMan pacMan = addPacMan(); // Re-initialize Pac-Man
        pacMan.resetPosition();

        // Reset Ghosts to their initial positions
        ArrayList<Ghost> ghosts = addGhosts();  // Re-initialize ghosts
        for (Ghost ghost : ghosts) {
            ghost.resetPosition();  // Reset each ghost to its initial position
        }

    }
}

