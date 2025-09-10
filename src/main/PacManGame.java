package main;
import Elements.*;
import enums.Mode;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;


import Elements.MenuBar;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import Elements.GameBoards;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


/**
 * PacManGame Class:
 * This is the class that runs the whole program and contains the main game loop.
 * <p>
 * Pac-Man Game Description:
 * Pac-Man is a game where the player controls Pac-Man’s movement through a maze.
 * The game’s objective is for Pac-Man to eat all the small pellets scattered across the game board while avoiding collisions with three enemy characters called “ghosts”.
 * The player earns points by consuming these pellets and progressing to the next level upon successfully clearing all the pellets within that level.
 * Additionally, the player can consume larger pellets known as ″power pellets,″ which temporarily gives Pac-Man the ability to eat the ghosts for extra points.
 * The game ends when the player either loses all three of their lives or wins by achieving victory in completing all three levels of the game.
 * Ultimately, the game Pac-Man is about achieving the highest score possible by navigating through mazes without getting caught by the ghosts.
 *
 *
 */

//Initialize the board
//This is the Game loop
public class PacManGame extends Application{

    // Tracking game state variables
    public boolean gameOver = false;
    public int score = 0;
    private int level = 1;
    private ArrayList<Fruit> fruitList;

    private PacMan pacMan;
    private ArrayList<Ghost> ghosts;
    private ArrayList<GameObject> foods;
    private Model gameModel;
    private GameBoards gameBoard;
    private GraphicsContext gc;
    private String username = "Player"; // To store the player's username
    public ArrayList<GameObject> powerUpList;
    private static ArrayList<ImageView> heartIcons;


    @Override
    public void start(Stage primaryStage) {
        initializeMenu(primaryStage);
    } //setting up initial stage (window)


    /**
     * initializeMenu()
     * - initializes main menu
     * - Displays a menu where players can start the game
     * - Calls MenuBar.initializeMenu passing a callback to start the game when player clicks "Start Game"
     */

    private void initializeMenu(Stage primaryStage) {
        MenuBar.initializeMenu(primaryStage, this::startGame);
    }

    private void initializeHearts(StackPane root) {
        heartIcons = new ArrayList<>();
        int lives = 3;
        for (int i = 0; i < lives; i++) {
            Image heartImage = new Image(Objects.requireNonNull(getClass().getResource("/images/heart.png")).toExternalForm());
            ImageView heartIcon = new ImageView(heartImage);
            heartIcon.setFitWidth(30);
            heartIcon.setFitHeight(30);
            heartIcon.setTranslateX(280 + i * 35); // Adjust spacing between hearts
            heartIcon.setTranslateY(-260);         // Place hearts at the top-right corner
            heartIcons.add(heartIcon);
            root.getChildren().add(heartIcon);
        }
    }

    /**
     * startGame():
     * - sets up game screen with a canvas for rendering
     * - Displays background image and asks the player for a username
     * - Removes the username overlay after input and calls initializeGame to prepare the game.
     */
    private void startGame(Stage primaryStage) {
        // Set up the canvas and graphics context
        StackPane root = new StackPane();

        // Background setup
        Image backgroundImage = new Image(Objects.requireNonNull(MenuBar.class.getResource("/images/night_sky.jpg")).toExternalForm());
        ImageView backgroundImageView = new ImageView(backgroundImage);
        backgroundImageView.setFitWidth(1100);
        backgroundImageView.setFitHeight(700);
        backgroundImageView.setPreserveRatio(true);
        root.getChildren().addFirst(backgroundImageView);

        // Transparent overlay for username input
        VBox usernameOverlay = createUsernameOverlay(root, primaryStage);
        root.getChildren().add(usernameOverlay);

        Scene gameScene = new Scene(root, 800, 570);
        primaryStage.setScene(gameScene);
        primaryStage.setTitle("Pac-Man Game");
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    private VBox createUsernameOverlay(StackPane root, Stage primaryStage) {
        VBox usernameOverlay = new VBox(10);
        usernameOverlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5); -fx-padding: 20px;");
        usernameOverlay.setMaxWidth(300);
        usernameOverlay.setMaxHeight(100);
        usernameOverlay.setAlignment(Pos.CENTER);

        // Title label
        Label titleLabel = new Label(" Welcome to Pac-Man!");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: yellow;");
        StackPane.setAlignment(titleLabel,Pos.TOP_CENTER);

        // Description label
        Label descriptionLabel = new Label("Please Enter Your Username");
        descriptionLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white;");
        descriptionLabel.setAlignment(Pos.CENTER);

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        Button okButton = new Button("OK");
        okButton.setOnAction(_ -> {
            username = usernameField.getText().trim().isEmpty() ? "Player" : usernameField.getText().trim();
            root.getChildren().remove(usernameOverlay); // Remove overlay
            initializeGame(root); // Start the game
        });

        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(_ ->{
            root.getChildren().clear();
            initializeMenu(primaryStage); // Return to menu
        }); // Return to menu

        buttonBox.getChildren().addAll(okButton, cancelButton);
        usernameOverlay.getChildren().addAll(titleLabel, descriptionLabel, usernameField, buttonBox);
        return usernameOverlay;
    }

    /**
     * initializeGame():
     * - Clears and sets up main game screen
     * - adds canvas for drawing game elements
     * - Initializes core game components:
     *      - gameBoard : represents maze and level layout
     *      - dynamicElements : contains Pac-Man, ghosts, and other interactable elements
     *      - pacMan : extracts the Pac-Man instance from dynamicElements
     *      - fruitList and powerUpList : initialize and store fruits and power pellets
     * - sets up game state and starts game loop
     */
    private void initializeGame(StackPane root) {
        // Clear existing children in the root
        root.getChildren().clear();
        gameModel = new Model();

        if (root.getChildren().stream().noneMatch(node -> node instanceof Canvas)) {
            // Add the canvas for rendering
            Canvas canvas = new Canvas(800, 570);
            gc = canvas.getGraphicsContext2D();
            root.getChildren().add(canvas);
        }

        // Initialize game Board
        gameBoard = new GameBoards();
        gameBoard.createCells();
        gameBoard.createMazeGraph();

        pacMan = InitializeElems.addPacMan();
        if (gameBoard == null) {
            System.err.println("Failed to initialize GameBoards!");
            return;
        }

        //initializes dynamic elements i.e, pac-man, ghosts...
        List<GameObject> dynamicElements = InitializeElems.initializeDynamicElements(gameBoard);
        if (dynamicElements == null || dynamicElements.isEmpty()) {
            System.err.println("Failed to initialize dynamic elements!");
            return;
        }

        // Get Pac-Man from dynamic elements
        pacMan = dynamicElements.stream()
                .filter(e -> e instanceof PacMan)
                .map(e -> (PacMan) e)
                .findFirst()
                .orElse(null);

        if (pacMan == null) {
            System.err.println("Failed to initialize Pac-Man!");
            return;
        }

        ghosts = InitializeElems.addGhosts();
        for (Ghost ghost : ghosts) {
            ghost.mode = Mode.NORMAL;
            ghost.path = new ArrayList<>();
            ghost.setGhostSpeed(4.0); // Initial speed factor
            dynamicElements.add(ghost);
        }

        // Initialize power-ups
        powerUpList = new ArrayList<>(InitializeElems.addFoods(gameBoard));
        for (GameObject food : InitializeElems.addFoods(gameBoard)) {
            if (food instanceof PowerPellet) { // Filter only PowerPellet objects
                powerUpList.add(food);
            }
        }

        fruitList = InitializeElems.addFruits(gameBoard);
        if (fruitList == null) {
            fruitList = new ArrayList<>(); // Prevent null references
        }


        gameModel =  new Model();

        initializeHearts(root); // Add heart icons to the UI
        pacMan.setNextDirection(root.getScene());

        // Start the game loop
        System.nanoTime();
        new Thread(this::gameLoop).start();
    }


    /**
     * gameLoop():
     * - tracks the time for each frame using System.nanoTime
     * - Updates game state (update()), redraws the frame (render()) at a consistent interval
     * - Ends loops when gameOver is true
     */

    private void gameLoop() {

        //continuously updates game state and redraws the screen at a consistent frame rate (60 FPS)
        long lastUpdate = System.nanoTime();
        final double nsPerFrame = 1_000_000_000.0 / 10.0; //FPS

        while (!gameOver) {
            long now = System.nanoTime();
            if ((now - lastUpdate) >= nsPerFrame) {
                Platform.runLater(() -> {
                    //gameModel.elementsUpdate(gameBoard, pacMan, ghosts, foods); // This updates ghost positions
                    update(); // Update game logic
                    render(); // Render frame
                });
                lastUpdate = now;
            }

            try {
                Thread.sleep(5); // Prevent CPU overloading
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        Platform.runLater(this::endGame); // Handle end of game
    }

    /**
     * update():
     * - method for updating the game logic
     * - Handles the core game mechanics including:
     *      - Pac-Man's movements (updatePosition)
     *      - Collision with ghosts, pellets, fruits, and power-ups
     *      - Level progression
     * - Ensures the game state reflects user interactions and dynamic behaviours
     *
     */
    private void update() {
        // Handle Pac-Man's respawn buffer
        if (pacMan.mode == Mode.DIED) {
            pacMan.handleRespawnBuffer(); // Manage the delay for respawn
            return; // Skip all other updates
        }

        // Update Pac-Man's position
        pacMan.updatePosition(gameBoard);

        // Check game over conditions
        checkGameOver();

        // Update ghost positions and check for collisions with Pac-Man
        gameModel.updateGhosts(gameBoard, pacMan, ghosts);

        // Now enforce boundaries as a safety net
        enforceGhostBoundaries();

        // Pellet Collision: increases score and clears pellets from the maze
        if (checkCollisionWithPellet()) {
            collisionWithPellet();

            // Fruit Collision: Adds bonus points for consuming fruits
        } else if (checkCollisionWithFruit()) {
            collisionWithFruit();

            // Power-Up Collision: Applies temporary effects (like Pac-Man can eat ghosts)
        } else if (checkCollisionWithPowerUp()) {
            collidedWithPowerUp();
        }

        // Level Progression: Check if all pellets are eaten
        if (allPelletsEaten()) {
            if (level >= 3) {
                gameOver = true;
                endGame();
                return;
            }

            // Level up and reset game elements
            level++;
            Model.levelUp(gameModel, gameBoard, pacMan, ghosts, foods, powerUpList, level);
            System.out.println("Level up!!");

            // Reinitialize game elements for the new level
            foods = new ArrayList<>(InitializeElems.addFoods(gameBoard));
            fruitList = new ArrayList<>(InitializeElems.addFruits(gameBoard));
            powerUpList = new ArrayList<>();

            // Reinitialize power-ups for the new level
            for (GameObject food : InitializeElems.addFoods(gameBoard)) {
                if (food instanceof PowerPellet) {
                    powerUpList.add(food);
                }
            }
        }
    }
    private void enforceGhostBoundaries() {
        for (Ghost ghost : ghosts) {
            int r = ghost.getRow();
            int c = ghost.getColumn();
            char[][] maze = gameBoard.getCurrentMaze();

            // If the ghost somehow went out of bounds, clamp it back
            if (r < 0) r = 0;
            if (r >= maze.length) r = maze.length - 1;
            if (c < 0) c = 0;
            if (c >= maze[0].length) c = maze[0].length - 1;

            ghost.setRow(r);
            ghost.setColumn(c);
            ghost.setX(c * Layout.TILE_SIZE + Layout.EXTRA_HORIZONTAL_PADDING);
            ghost.setY(r * Layout.TILE_SIZE + Layout.BACKGROUND_OFFSET + Layout.EXTRA_VERTICAL_PADDING);
        }
    }



    /**
     * render():
     * - clears the canvas and redraws the game elements
     * - displays dynamic elements like Pac-Man and static elements like the maze
     * - Shows player information (username, score, level) on the screen
     * - Clears the screen with clearRect
     * - calls the render methods for the gameBoard and pacMan
     * - Draws the current score, level, and username
     */
    private void render() {
        gc.clearRect(0, 0, 800, 570); // Clear the screen
        gameBoard.render(gc);         // Render the game board
        pacMan.render(gc);            // Render Pac-Man after the board

        for (Ghost ghost : ghosts) {
            ghost.render(gc);         // Render all ghosts
        }

        // Display the username and score
        gc.setFill(Color.GRAY); // Correct usage of JavaFX's Color class
        gc.setFont(new Font("Arial", 20)); // Set font and size
        gc.fillText("Username: " + username, 10, 20);
        gc.fillText("Score: " + score, 10, 50);
        gc.fillText("Level: " + level, 10, 80);

    }

    // Checks if Pac-Man has no lives and should end the game
    private void checkGameOver() {
        if (Model.getLives() <= 0) {
            gameOver = true;
            endGame();
        }else if (level > 3 || (level == 3 && allPelletsEaten())) {
            gameOver = true;
            endGame();
        }
    }

    /**
     * checkCollisionWithPellet():
     * - Detects pellet consumption
     */
    private boolean checkCollisionWithPellet() {
        char[][] maze = gameBoard.getCurrentMaze();

        // Ensure collision logic only applies to regular pellets
        return maze[pacMan.getRow()][pacMan.getColumn()] == '.'; // Regular pellet collision detected
    }

    /**
     * collisionWithPellet():
     * - increases score and removes pellet from maze
     */
    private void collisionWithPellet() {
        char[][] maze = gameBoard.getCurrentMaze();
        int row = pacMan.getRow();
        int col = pacMan.getColumn();

        maze[row][col] = ' '; // Remove pellet from the maze
        score += 10;
        System.out.println("Pellet eaten! Score: " + score);
    }

    // Check if all pellets are eaten
    private boolean allPelletsEaten() {
        char[][] maze = gameBoard.getCurrentMaze();
        for (char[] row : maze) {
            for (char cell : row) {
                if (cell == '.' || cell == 'O') {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * checkCollisionWithFruit():
     * - Detects collision with fruits
     */
    private boolean checkCollisionWithFruit() {
        if (fruitList == null || fruitList.isEmpty()) {
            // System.out.println("No fruits to check for collision.");
            return false;
        }

        for (Fruit fruit : fruitList) {
            if (pacMan.getRow() == fruit.getRow() && pacMan.getColumn() == fruit.getColumn()) {
                return true;
            }
        }
        return false;
    }

    /**
     * collisionWithFruit():
     * - handles when Pac-Man collides with fruits
     * - increases score based on type of fruit
     */
    private void collisionWithFruit() {
        System.out.println("Pac-Man collided with a fruit!");

        for (int i = 0; i < fruitList.size(); i++) {
            Fruit fruit = fruitList.get(i);

            if (pacMan.getRow() == fruit.getRow() && pacMan.getColumn() == fruit.getColumn()) {
                // Increment score based on the type of fruit
                switch (fruit.getType()) {
                    case CHERRY:
                        score += 100;
                        break;
                    case STRAWBERRY:
                        score += 200;
                        break;
                    case APPLE:
                        score += 300;
                        break;
                    default:
                        break;
                }

                // Remove the fruit from the game state
                fruitList.remove(i);

                // Clear the fruit from the game board (optional, depending on board structure)
                char[][] maze = gameBoard.getCurrentMaze();
                maze[fruit.getRow()][fruit.getColumn()] = ' '; // Mark the cell as empty

                System.out.println("Fruit eaten! New score: " + score);
                break;
            }
        }
    }

    private boolean checkCollisionWithPowerUp() {
        char[][] maze = gameBoard.getCurrentMaze();

        // Ensure collision logic only applies to power pellets
        return maze[pacMan.getRow()][pacMan.getColumn()] == 'O'; // Power pellet collision detected
    }

    private void collidedWithPowerUp() {
        for (int i = 0; i < powerUpList.size(); i++) {
            GameObject powerUp = powerUpList.get(i);
            if (pacMan.getRow() == powerUp.getRow() && pacMan.getColumn() == powerUp.getColumn()) {
                // Apply power-up effect
                System.out.println("Power-Up collected!" + powerUp.getRow() + ", col: " + powerUp.getColumn());

                // Set all ghosts to vulnerable mode
                for (Ghost ghost : ghosts) {
                    ghost.mode = Mode.VULNERABLE;
                    ghost.vulnerableTime = System.currentTimeMillis();
                    ghost.setGhostSpeed(gameModel.getSpeedFactor());
                }

                // Remove power-up from the board
                powerUpList.remove(i);

                // Clear the power pellet from the maze
                char[][] maze = gameBoard.getCurrentMaze();
                maze[powerUp.getRow()][powerUp.getColumn()] = ' '; // Mark as empty
                break;
            }
        }
    }

    public static void removeHeart() {
        if (!heartIcons.isEmpty()) {
            ImageView heartToRemove = heartIcons.removeLast();
            heartToRemove.setVisible(false); // Hide the heart icon
        }
    }


    // Actions to perform when the game ends
    // Output Final Score
    private void endGame() {
        System.out.println("Game Over! Final Score for " + username + " : " + score);
        saveScore(); // Save the score
        gameOverScreen();
    }

    private void gameOverScreen(){
        // Clear the heart icons first
        if (heartIcons != null) {
            for (ImageView heart : heartIcons) {
                // Get the StackPane root
                StackPane root = (StackPane) heart.getParent();
                if (root != null) {
                    // Remove the heart from the root
                    Platform.runLater(() -> root.getChildren().remove(heart));
                }
            }
            // Clear the heart icons list
            heartIcons.clear();
        }

        gc.clearRect(0, 0, 800, 570); // Clear the entire canvas

        // Add a background
        Image gameOverBackground = new Image(Objects.requireNonNull(getClass().getResource("/images/night_sky.jpg")).toExternalForm());
        gc.drawImage(gameOverBackground, 0, 0, 800, 570);

        // Display Game Over message
        gc.setFill(Color.RED);
        gc.setFont(new Font("Arial", 50));
        gc.fillText("GAME OVER", 250, 250);

        // Display final score
        gc.setFill(Color.WHITE);
        gc.setFont(new Font("Arial", 30));
        gc.fillText("Game Over! Final Score for " + username + ": " + score, 150, 300);
    }

    //Adding scores to a file
    private void saveScore() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter("scores.txt", true));
            writer.write(username + ": " + score);
            writer.newLine();
            writer.close();
        } catch (IOException e) {
            System.err.println("Failed to save score: " + e.getMessage());
        }
    }
}