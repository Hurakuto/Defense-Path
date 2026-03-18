package com.example.pokefight;

import com.example.pokefight.views.StartMenu;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class Main extends Application {
    private static final int HEIGHT = 700;
    private static final int WIDTH = 1000;
    private static Stage primaryStage;
    private static double xOffset = 0;
    private static double yOffset = 0;

    private static StackPane rootContainer;

    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("Pokémon Fight");
        stage.initStyle(javafx.stage.StageStyle.TRANSPARENT);
        rootContainer = new StackPane();
        rootContainer.setId("global-background");
        rootContainer.getStylesheets().add(
                getClass().getResource("/style/style.css").toExternalForm());
        rootContainer.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });
        rootContainer.setOnMouseDragged(event -> {
            primaryStage.setX(event.getScreenX() - xOffset);
            primaryStage.setY(event.getScreenY() - yOffset);
        });
        Scene scene = new Scene(rootContainer, WIDTH, HEIGHT);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        primaryStage.setScene(scene);

        showMainMenu();
        stage.show();
    }

    public static void showMainMenu() {
        StartMenu menu = new StartMenu();
        setScene(menu.buildView());
    }

    public static void setScene(Parent content) {
        StackPane micaPane = new StackPane(content);

        micaPane.setStyle("-fx-background-color: rgba(240, 240, 240, 0.75); " +
                "-fx-background-radius: 15;");

        DropShadow dropShadow = new DropShadow();
        dropShadow.setColor(Color.rgb(0, 0, 0, 0.3));
        dropShadow.setRadius(25);
        micaPane.setEffect(dropShadow);

        StackPane.setMargin(micaPane, new Insets(30));

        rootContainer.getChildren().clear();
        rootContainer.getChildren().add(micaPane);
    }

    public static void main(String[] args) throws Exception {
        // Pour debug
        //new GameController();

        launch();
    }
}