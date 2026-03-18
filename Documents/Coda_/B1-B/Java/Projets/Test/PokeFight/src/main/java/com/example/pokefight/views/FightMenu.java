package com.example.pokefight.views;

import com.example.pokefight.managers.CombatManager;
import com.example.pokefight.managers.ItemManager;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Team;
import com.example.pokefight.models.Type;
import com.example.pokefight.models.items.Item;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class FightMenu {

    private final CombatManager combatManager = new CombatManager();
    private Label playerHpLabel;
    private ProgressBar playerHpBar;
    private Label enemyHpLabel;
    private ProgressBar enemyHpBar;
    private VBox consoleBox;
    private ScrollPane scrollPaneConsole;

    private VBox playerStatusBox;
    private VBox enemyStatusBox;

    public Pane buildView(Team playerTeam) throws Exception {
        Team enemyTeam = new Team();
        enemyTeam.getRandomTeam();

        setupInitialActivePokemons(playerTeam, enemyTeam);

        VBox root = new VBox(20);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.getStyleClass().add("fight-root");

        HBox battleArea = createBattleArea(playerTeam, enemyTeam);
        VBox controlsArea = createControlsArea(playerTeam, enemyTeam);
        VBox consoleArea = createConsoleSection();

        root.getChildren().addAll(battleArea, controlsArea, consoleArea);
        addStylesheets(root);

        return root;
    }

    private void setupInitialActivePokemons(Team pTeam, Team eTeam) {
        pTeam.setActivePokemon(pTeam.getPokemons().getFirst());
        eTeam.setActivePokemon(eTeam.getPokemons().getFirst());
    }

    private HBox createBattleArea(Team pTeam, Team eTeam) {
        HBox battleArea = new HBox(10);
        battleArea.setAlignment(Pos.CENTER);
        battleArea.setPrefHeight(300);

        playerStatusBox = createPokemonStatusBox(true, pTeam);
        enemyStatusBox = createPokemonStatusBox(false, eTeam);

        battleArea.getChildren().addAll(playerStatusBox, enemyStatusBox);
        return battleArea;
    }

    private VBox createControlsArea(Team pTeam, Team eTeam) throws Exception {
        VBox controlsArea = new VBox(15);
        controlsArea.setPadding(new Insets(20));
        controlsArea.getStyleClass().add("controls-section");
        controlsArea.setAlignment(Pos.CENTER);

        HBox attacksBox = new HBox(10);
        attacksBox.setAlignment(Pos.CENTER);
        updateAttackButtons(attacksBox, pTeam, eTeam);

        HBox itemsBox = createItemsBox(pTeam, eTeam, attacksBox);
        HBox teamBox = createTeamBox(pTeam, eTeam, attacksBox);

        controlsArea.getChildren().addAll(attacksBox, itemsBox, teamBox);
        return controlsArea;
    }

    private HBox createItemsBox(Team pTeam, Team eTeam, HBox attacksBox) 
            throws Exception {
        HBox itemsBox = new HBox(15);
        itemsBox.setAlignment(Pos.CENTER);

        ComboBox<Item> itemCombo = new ComboBox<>();
        itemCombo.setPromptText("Choisir un objet");
        itemCombo.setPrefWidth(150);
        itemCombo.setItems(FXCollections.observableArrayList(ItemManager.getItems()));

        Button useItemBtn = new Button("Utiliser l'item sélectionné");
        useItemBtn.setOnMouseClicked(e -> {
            Item selected = itemCombo.getValue();
            if (selected != null) {
                List<String> logs = combatManager.executeItemTurn(pTeam, 
                    selected, eTeam);
                updateUI(pTeam, eTeam);
                displayLogs(logs);
            }
        });
        itemsBox.getChildren().addAll(itemCombo, useItemBtn);
        return itemsBox;
    }

    private HBox createTeamBox(Team pTeam, Team eTeam, HBox attacksBox) {
        HBox teamBox = new HBox(10);
        teamBox.setAlignment(Pos.CENTER);
        teamBox.getChildren().add(new Label("Team:"));
        for (Pokemon p : pTeam.getPokemons()) {
            Button pkmBtn = new Button(p.getName());
            pkmBtn.getStyleClass().add("team-button");
            pkmBtn.setOnMouseClicked(e -> handlePokemonSwitch(p, pTeam, 
                eTeam, attacksBox));
            teamBox.getChildren().add(pkmBtn);
        }
        return teamBox;
    }

    private void handlePokemonSwitch(Pokemon p, Team pTeam, Team eTeam, 
                                     HBox attacksBox) {
        if (p == pTeam.getActivePokemon()) return;
        if (p.getCurrentHp() <= 0) {
            displayLogs(List.of("\n" + p.getName() + 
                " is fainted and cannot fight!"));
            return;
        }
        List<String> logs = combatManager.executeSwitchTurn(pTeam, p, eTeam);
        updateUI(pTeam, eTeam);
        updateAttackButtons(attacksBox, pTeam, eTeam);
        displayLogs(logs);
    }

    private VBox createConsoleSection() {
        VBox consoleArea = new VBox(5);
        Label title = new Label("Console :");
        title.setStyle("-fx-font-weight: bold;");

        ScrollPane scrollPane = new ScrollPane();
        this.scrollPaneConsole = scrollPane;
        scrollPane.setPrefHeight(100);
        scrollPane.setFitToWidth(true);
        consoleBox = new VBox(2);
        consoleBox.setPadding(new Insets(5));
        scrollPane.setContent(consoleBox);

        consoleArea.getChildren().addAll(title, scrollPane);
        return consoleArea;
    }

    private void addStylesheets(VBox root) {
        String path = "/style/fight-menu.css";
        root.getStylesheets().add(Objects.requireNonNull(
            getClass().getResource(path)).toExternalForm());
    }

    private void updateAttackButtons(HBox attacksBox, Team playerTeam, Team enemyTeam) {
        attacksBox.getChildren().clear();
        Pokemon active = playerTeam.getActivePokemon();
        ArrayList<Move> choices = active.getEquippedMoves();

        if (choices == null || choices.isEmpty()) {
            attacksBox.getChildren().add(new Label("Aucune attaque sélectionnée"));
        } else {
            for (Move move : choices) {
                if (move != null) {
                    Button btn = new Button(move.getName());
                    btn.setPrefWidth(120);
                    btn.setPrefHeight(40);
                    applyButtonStyle(btn, move);

                    btn.setOnMouseClicked(e -> {
                        List<String> turnLogs = combatManager.executeTurn(playerTeam, move, enemyTeam);
                        updateUI(playerTeam, enemyTeam);
                        displayLogs(turnLogs);
                    });

                    attacksBox.getChildren().add(btn);
                }
            }
        }
    }

    private VBox createPokemonStatusBox(boolean isPlayer, Team team) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10));
        box.getStyleClass().add("pokemon-status-card");
        box.setPrefWidth(450);
        box.setAlignment(isPlayer ? Pos.TOP_LEFT : Pos.TOP_RIGHT);

        refreshPokemonStatus(box, isPlayer, team);

        return box;
    }

    private void refreshPokemonStatus(VBox box, boolean isPlayer, Team team) {
        box.getChildren().clear();
        Pokemon active = team.getActivePokemon();

        HBox header = createStatusHeader(active, team);
        HBox types = createTypeBox(active);
        HBox hpArea = createHpArea(active, isPlayer);
        HBox statusArea = createStatusEffectBox(active);
        StackPane imageArea = createPokemonImageArea(active);

        box.getChildren().addAll(header, types, hpArea, statusArea, imageArea);
    }

    private HBox createStatusHeader(Pokemon active, Team team) {
        HBox header = new HBox(5);
        header.setPadding(new Insets(10));
        Label name = new Label(active.getName());
        name.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        header.getChildren().add(name);
        for (Pokemon p : team.getPokemons()) {
            Circle c = new Circle(8);
            c.setFill(p.getCurrentHp() > 0 ? Color.RED : Color.GRAY);
            header.getChildren().add(c);
        }
        return header;
    }

    private HBox createTypeBox(Pokemon active) {
        HBox types = new HBox(5);
        for (Type t : active.getTypes()) {
            Label tl = new Label(t.getName());
            applyLabelStyle(tl, t);
            types.getChildren().add(tl);
        }
        return types;
    }

    private HBox createHpArea(Pokemon active, boolean isPlayer) {
        Label hpLabel = new Label(active.getCurrentHp() + " / " + active.getHp());
        ProgressBar hpBar = new ProgressBar((double) active.getCurrentHp() / 
                                            active.getHp());
        hpBar.setPrefWidth(200);
        if (isPlayer) {
            playerHpLabel = hpLabel;
            playerHpBar = hpBar;
        } else {
            enemyHpLabel = hpLabel;
            enemyHpBar = hpBar;
        }
        return new HBox(10, hpLabel, hpBar);
    }

    private HBox createStatusEffectBox(Pokemon active) {
        HBox box = new HBox(3);
        if (active.getStatusList() == null) return box;
        for (com.example.pokefight.models.Status s : active.getStatusList()) {
            Label sl = new Label(s.getName().toUpperCase());
            applyStatusLabelStyle(sl, s.getName());
            box.getChildren().add(sl);
        }
        return box;
    }

    private void applyStatusLabelStyle(Label sl, String name) {
        sl.setStyle("-fx-background-color: #555; -fx-text-fill: white; " + 
                    "-fx-padding: 2 5; -fx-font-size: 10px; " + 
                    "-fx-font-weight: bold; -fx-background-radius: 3;");
        if (name.equalsIgnoreCase("Brûlure"))
            sl.setStyle(sl.getStyle() + "-fx-background-color: #F08030;");
        else if (name.equalsIgnoreCase("Gel"))
            sl.setStyle(sl.getStyle() + "-fx-background-color: #98D8D8; " + 
                        "-fx-text-fill: black;");
        else if (name.equalsIgnoreCase("Paralysie"))
            sl.setStyle(sl.getStyle() + "-fx-background-color: #F8D030; " + 
                        "-fx-text-fill: black;");
        else if (name.equalsIgnoreCase("Poison"))
            sl.setStyle(sl.getStyle() + "-fx-background-color: #A040A0;");
        else if (name.equalsIgnoreCase("Confusion"))
            sl.setStyle(sl.getStyle() + "-fx-background-color: #F85888;");
    }

    private StackPane createPokemonImageArea(Pokemon active) {
        ImageView iv = new ImageView();
        iv.setFitWidth(120); iv.setFitHeight(120);
        iv.setPreserveRatio(true);
        String name = active.getSprite();
        try {
            String path = "/image/pokemons/" + name;
            iv.setImage(new Image(Objects.requireNonNull(
                getClass().getResource(path)).toExternalForm()));
        } catch (Exception e) {
            System.err.println("Erreur: Image introuvable pour " + 
                active.getName() + " (" + name + ")");
        }
        StackPane container = new StackPane(iv);
        container.setPrefSize(120, 120);
        return container;
    }

    private void updateUI(Team playerTeam, Team enemyTeam) {
        refreshPokemonStatus(playerStatusBox, true, playerTeam);
        refreshPokemonStatus(enemyStatusBox, false, enemyTeam);
    }

    private void displayLogs(List<String> logs) {
        for (String log : logs) {
            Text logText = new Text(log);
            consoleBox.getChildren().add(logText);
        }
        javafx.application.Platform.runLater(() -> scrollPaneConsole.setVvalue(1.0));
    }

    private void applyButtonStyle(Button btn, Move move) {
        btn.getStyleClass().add("attack-button-fight");
        if (move.getType() != null) {
            String typeName = move.getType().getName().toLowerCase().trim();
            btn.getStyleClass().add("type-" + typeName);
        }
    }

    private void applyLabelStyle(Label label, Type type) {
        label.getStyleClass().add("type-badge");
        if (type != null) {
            String typeName = type.getName().toLowerCase().trim();
            label.getStyleClass().add("type-" + typeName);
        }
    }
}