package Elements;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class LeaderBoard extends Application {


    public LeaderBoard() {
        super();
    }

    @Override
    public void start(Stage stage) {
        initializeLeaderBoard(stage, (prevStage) -> {
            MenuBar menu = new MenuBar();
            try {
                menu.start(prevStage);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void initializeLeaderBoard(Stage stage, Consumer<Stage> backToMenuCallback) {
        VBox content = new VBox(20);
        content.setAlignment(javafx.geometry.Pos.CENTER);

        // Title
        Label title = new Label("Leader Board");
        title.setFont(new Font("Arial", 36));
        title.setStyle("-fx-text-fill: yellow;");

        // Scores
        List<String> scores = getTopScores(); // Fetch top scores
        VBox scoreBox = new VBox(10);
        scoreBox.setAlignment(javafx.geometry.Pos.CENTER);

        for (String score : scores) {
            Label scoreLabel = new Label(score);
            scoreLabel.setFont(new Font("Arial", 25));
            scoreLabel.setStyle("-fx-text-fill: white;");
            scoreBox.getChildren().add(scoreLabel);
        }

        //Scroll Pane for Scores
        ScrollPane scrollPane = new ScrollPane(scoreBox);
        scrollPane.setFitToHeight(true);
        scrollPane.setPrefHeight(400); // Set the height of the scrollable area
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        scoreBox.setStyle("-fx-background-color: transparent;"); // Ensure the content area is also transparent

        // Back Button
        Button backButton = new Button("Back to Menu");
        backButton.setFont(new Font("Arial", 16));
        backButton.setOnAction(_ -> backToMenuCallback.accept(stage));

        content.getChildren().addAll(title, scrollPane, backButton);

        // Set the background image
        Image backgroundImage = new Image(Objects.requireNonNull(LeaderBoard.class.getResource("/images/night_sky.jpg")).toExternalForm());
        ImageView backgroundImageView = new ImageView(backgroundImage);
        backgroundImageView.setFitWidth(1100);
        backgroundImageView.setFitHeight(700);
        backgroundImageView.setPreserveRatio(false);

        // Use a StackPane to combine the background and the content
        StackPane root = new StackPane();
        root.getChildren().addAll(backgroundImageView, content);

        Scene scene = new Scene(root, 800, 570);
        stage.setTitle("Leader Board");
        stage.setScene(scene);
        stage.show();
    }

    private static List<String> getTopScores() {
        List<String[]> scoreList = new ArrayList<>();

        try {
            // Read the scores from the file
            List<String> lines = java.nio.file.Files.readAllLines(java.nio.file.Paths.get("scores.txt"));

            // Parse and collect the scores
            for (String line : lines) {
                String[] parts = line.split(": "); // Split into username and score
                if (parts.length == 2) {
                    try {
                        scoreList.add(new String[]{parts[0], parts[1]}); // Add username and score as array
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            // Sort the scores in descending order
            scoreList.sort((a, b) -> Integer.compare(Integer.parseInt(b[1]), Integer.parseInt(a[1])));

            // Write top 5 scores back to file
            try (BufferedWriter writer = new BufferedWriter(new FileWriter("scores.txt"))) {
                for (int i = 0; i < Math.min(5, scoreList.size()); i++) {
                    writer.write(scoreList.get(i)[0] + ": " + scoreList.get(i)[1]);
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load scores: " + e.getMessage());
        }

        // Prepare the list for display with numbering
        List<String> displayList = new ArrayList<>();
        int rank = 1;
        for (String[] entry : scoreList) {
            displayList.add(String.format("%-4d%-15s%-10s", rank++, entry[0], entry[1])); // Format to align left
        }

        return displayList;
    }

}
