package com.example.pokefight.views;

import com.example.pokefight.Main;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.text.Text;

public class StartMenu {
    public Pane buildView(){

        StackPane root = new StackPane();
        root.setId("start-menu-root");

        VBox center = new VBox(30);
        center.setAlignment(Pos.CENTER);
        center.setPadding(new Insets(60));

        Text title = new Text("Pokémon Fight");
        title.setId("game-title");

        Button startButton = new Button("Jouer");
        startButton.setMinWidth(280);
        startButton.getStyleClass().add("start-button");

        startButton.setOnAction(e -> {
            SelectMenu selectMenu = new SelectMenu();
            try {
                Main.setScene(selectMenu.buildView());
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
        });

        center.getChildren().addAll(title, startButton);

        root.getChildren().add(center);

        try {
            root.getStylesheets().add(getClass()
                    .getResource("/style/style.css").toExternalForm());
        } catch (NullPointerException e) {
            System.out.println("Attention : Le fichier style.css est introuvable !");
        }

        return root;
    }
}