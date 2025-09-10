package Elements;

import main.PacManGame;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.geometry.Pos;

import java.util.function.Consumer;

public class MenuBar extends Application {

    public MenuBar() {
        super();
    }

    @Override
    public void start(Stage stage) {
        initializeMenu(stage, (existingStage) -> {
            PacManGame game = new PacManGame();
            game.start(existingStage); // Use the same stage
        });
    }

    public static void initializeMenu(Stage stage, Consumer<Stage> startGameCallback) {
        // Root pane
        StackPane root = new StackPane();

        // Setting up the background image for the night sky
        Image backgroundImage = new Image(MenuBar.class.getResource("/images/night_sky.jpg").toExternalForm());
        ImageView backgroundImageView = new ImageView(backgroundImage);
        backgroundImageView.setFitWidth(1100);
        backgroundImageView.setFitHeight(700);
        backgroundImageView.setPreserveRatio(true);

        // Menu title
        Label title = new Label("Pac-Man");
        title.setFont(new Font("Arial", 36));
        title.setStyle("-fx-text-fill: yellow;");

        // Pac-Man image
        Image pacManImage = new Image(MenuBar.class.getResource("/images/right.gif").toExternalForm());
        ImageView pacManImageView = new ImageView(pacManImage);
        pacManImageView.setFitWidth(40);
        pacManImageView.setFitHeight(40);
        pacManImageView.setPreserveRatio(true);

        // Buttons
        Button startButton = new Button("Start Game");
        startButton.setFont(new Font("Arial", 16));

        // Use the callback to start the game with the existing stage
        startButton.setOnAction(_ -> startGameCallback.accept(stage));

        Button toggleMusicButton = new Button("Toggle Music");
        toggleMusicButton.setFont(new Font("Arial", 16));

        Button leaderBoardButton = new Button("Leader Board");
        leaderBoardButton.setFont(new Font("Arial", 16));
        leaderBoardButton.setOnAction(_ -> {

            // Navigate to LeaderBoard screen
            LeaderBoard leaderBoard = new LeaderBoard();
            try {
                leaderBoard.start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        // VBox for buttons and title
        VBox menuBox = new VBox(20, title, startButton, toggleMusicButton, leaderBoardButton);
        menuBox.setAlignment(Pos.CENTER);
        menuBox.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5);");

        // Adding background and menu box to root
        root.getChildren().addAll(backgroundImageView, menuBox, pacManImageView);
        pacManImageView.setTranslateX(-100.0); // X-coordinate
        pacManImageView.setTranslateY(-75.0); // Y-coordinate

        // Scene setup
        Scene scene = new Scene(root, 800, 570);
        stage.setTitle("Pac-Man Menu");
        stage.setScene(scene);
        stage.show();
    }
}

