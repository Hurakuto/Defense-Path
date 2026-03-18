package com.example.pokefight.views;

import com.example.pokefight.Main;
import com.example.pokefight.managers.*;
import com.example.pokefight.models.*;
import com.example.pokefight.models.items.PokemonItem;
import javafx.animation.PauseTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;

import java.util.*;

public class SelectMenu {

    private VBox selectedPokemonContainer = new VBox(15);
    private boolean updatingAttacks = false;

    public Pane buildView() throws Exception {
        Team team = new Team();
        Text title = createTitle();
        ListView<Pokemon> pkmList = createPokemonListView();
        ListView<PokemonItem> itemList = createItemListView();

        HBox listsBox = new HBox(20, pkmList, itemList);
        listsBox.setAlignment(Pos.CENTER);

        Button addBtn = createAddButton(pkmList, team);
        ScrollPane selectedScroll = createSelectedScrollPane();

        Button startBtn = createStartButton(team, title);

        VBox root = new VBox(20, title, listsBox, new HBox(addBtn), 
                             selectedScroll, startBtn);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        addStylesheets(root);

        return root;
    }

    private Text createTitle() {
        Text title = new Text("Liste des Pokémons");
        title.setId("game-title");
        return title;
    }

    private ListView<Pokemon> createPokemonListView() throws Exception {
        ListView<Pokemon> list = new ListView<>();
        list.setItems(FXCollections.observableArrayList(
            PokemonManager.getPokemons()));
        list.setPrefHeight(200); list.setPrefWidth(450);
        list.setCellFactory(lv -> new PokemonListCell());
        return list;
    }

    private ListView<PokemonItem> createItemListView() throws Exception {
        ListView<PokemonItem> list = new ListView<>();
        list.setItems(FXCollections.observableArrayList(
            PokemonItemManager.getPokemonItems()));
        list.setPrefHeight(200); list.setPrefWidth(450);
        list.setCellFactory(lv -> new ItemListCell());
        return list;
    }

    private Button createAddButton(ListView<Pokemon> list, Team team) {
        Button btn = new Button("Ajouter");
        btn.getStyleClass().add("start-button");
        btn.setOnAction(e -> handleAddPokemon(list, team));
        return btn;
    }

    private void handleAddPokemon(ListView<Pokemon> list, Team team) {
        Pokemon selected = list.getSelectionModel().getSelectedItem();
        if (selected != null && !team.isTeamFull()) {
            Pokemon newPkm = clonePokemon(selected);
            team.addPokemon(newPkm);
            try {
                selectedPokemonContainer.getChildren().add(
                    createPokemonCard(newPkm, team));
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private Pokemon clonePokemon(Pokemon s) {
        Pokemon n = new Pokemon(s.getId(), s.getName(), s.getTypesId(),
            s.getTalentsId(), s.getMovesId(), s.getHp(), s.getAttack(),
            s.getDefense(), s.getSpecialAttack(), s.getSpecialDefense(),
            s.getSpeed());
        n.setSprite(s.getSprite());
        n.setTypes(new ArrayList<>(s.getTypes()));
        n.setMoves(new ArrayList<>(s.getMoves()));
        n.setTalents(new ArrayList<>(s.getTalents()));
        return n;
    }

    private ScrollPane createSelectedScrollPane() {
        selectedPokemonContainer.setAlignment(Pos.TOP_CENTER);
        selectedPokemonContainer.setPadding(new Insets(10));
        ScrollPane scroll = new ScrollPane(selectedPokemonContainer);
        scroll.setFitToWidth(true); scroll.setPrefHeight(260);
        scroll.setStyle("-fx-background-color: transparent; " + 
                        "-fx-background: transparent;");
        return scroll;
    }

    private Button createStartButton(Team team, Text title) {
        Button btn = new Button("Démarrer un combat");
        btn.getStyleClass().add("start-button");
        btn.setMinWidth(300);
        btn.setOnAction(e -> handleStartFight(team, title));
        return btn;
    }

    private void handleStartFight(Team team, Text title) {
        if (team.getPokemons().size() < 3) {
            showTemporaryMessage(title, "Veuillez choisir au moins trois Pokémons");
        } else {
            try {
                Main.setScene(new FightMenu().buildView(team));
            } catch (Exception ex) { throw new RuntimeException(ex); }
        }
    }

    private void showTemporaryMessage(Text title, String msg) {
        String old = title.getText();
        title.setText(msg);
        PauseTransition pause = new PauseTransition(Duration.seconds(2));
        pause.setOnFinished(e -> title.setText(old));
        pause.play();
    }

    private void addStylesheets(VBox root) {
        root.getStylesheets().add(getClass().getResource(
            "/style/select-menu.css").toExternalForm());
    }

    private static class PokemonListCell extends ListCell<Pokemon> {
        @Override
        protected void updateItem(Pokemon p, boolean empty) {
            super.updateItem(p, empty);
            if (empty || p == null) { setGraphic(null); return; }
            HBox box = new HBox(10); box.setAlignment(Pos.CENTER_LEFT);
            ImageView iv = new ImageView();
            iv.setFitHeight(40); iv.setFitWidth(40); iv.setPreserveRatio(true);
            try {
                String path = "/image/pokemons/" + p.getSprite();
                iv.setImage(new Image(getClass().getResource(path).toExternalForm()));
            } catch (Exception e) {}
            box.getChildren().addAll(iv, new Label(p.getName()));
            setGraphic(box);
        }
    }

    private static class ItemListCell extends ListCell<PokemonItem> {
        @Override
        protected void updateItem(PokemonItem item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) { setGraphic(null); return; }
            HBox box = new HBox(); box.setAlignment(Pos.CENTER_LEFT);
            Label name = new Label(item.getName());
            name.setStyle("-fx-font-weight: bold; -fx-min-width: 150px;");
            Label pass = new Label(item.getPassive().getName());
            pass.setStyle("-fx-opacity: 0.7; -fx-font-style: italic;");
            box.getChildren().addAll(name, pass);
            setGraphic(box);
        }
    }
    private HBox createPokemonCard(Pokemon p, Team team) throws Exception {
        VBox spriteBox = createCardSpriteBox(p);
        Label nameLabel = createCardNameLabel(p);
        HBox selectors = createAttackSelectors(p);
        ComboBox<String> talent = createTalentCombo(p);
        ComboBox<String> item = createItemCombo(p);
        Button deleteBtn = createDeleteButton(p, team);

        HBox card = new HBox(4, spriteBox, nameLabel, selectors, talent,
                             item, deleteBtn);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(4));
        card.getStyleClass().add("pokemon-card");

        deleteBtn.setOnAction(e -> {
            team.removePokemon(p);
            selectedPokemonContainer.getChildren().remove(card);
        });
        return card;
    }

    private VBox createCardSpriteBox(Pokemon p) {
        VBox box = new VBox();
        box.setAlignment(Pos.CENTER);
        box.setPrefWidth(60);
        ImageView iv = new ImageView();
        iv.setFitWidth(50); iv.setFitHeight(50); iv.setPreserveRatio(true);
        try {
            String path = "/image/pokemons/" + p.getSprite();
            iv.setImage(new Image(getClass().getResource(path).toExternalForm()));
        } catch (Exception e) {
            System.err.println("Erreur image: " + p.getName());
        }
        box.getChildren().add(iv);
        return box;
    }

    private Label createCardNameLabel(Pokemon p) {
        Label l = new Label(p.getName());
        l.getStyleClass().add("pokemon-name");
        l.setPrefWidth(90); l.setMinWidth(90);
        l.setPadding(new Insets(0, 0, 0, 2));
        return l;
    }

    private Button createDeleteButton(Pokemon p, Team team) {
        Button btn = new Button("X");
        btn.getStyleClass().add("delete-button");
        btn.setPrefWidth(50);
        return btn;
    }

    private HBox createAttackSelectors(Pokemon p) throws Exception {
        HBox box = new HBox(4);
        box.setAlignment(Pos.CENTER);
        List<String> moves = p.getMoves().stream().map(Move::getName).toList();
        List<ComboBox<String>> combos = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            ComboBox<String> combo = createAttackCombo(p, moves, combos, i);
            combos.add(combo);
            box.getChildren().add(combo);
        }
        updateEquippedMoves(combos, p);
        return box;
    }

    private ComboBox<String> createAttackCombo(Pokemon p, List<String> moves,
                                               List<ComboBox<String>> combos,
                                               int i) {
        ComboBox<String> combo = new ComboBox<>();
        combo.getStyleClass().add("attack-combo");
        combo.setPrefWidth(120);
        combo.setCellFactory(lv -> new AttackListCell(p));
        combo.setButtonCell(combo.getCellFactory().call(null));

        if (i == 0 && !moves.isEmpty()) {
            combo.setValue(moves.getFirst());
            refreshAttackStyles(Collections.singletonList(combo), p);
        } else {
            combo.setValue("");
        }

        combo.setOnAction(e -> handleAttackSelection(combo, combos, moves, p));
        updateAttackAvailability(combos, moves);
        return combo;
    }

    private void handleAttackSelection(ComboBox<String> c,
                                        List<ComboBox<String>> cs,
                                        List<String> ms, Pokemon p) {
        if (updatingAttacks) return;
        if (c.getValue() == null || c.getValue().isEmpty()) {
            applyAttackStyle(c, null);
            return;
        }
        updateAttackAvailability(cs, ms);
        try {
            updateEquippedMoves(cs, p);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        refreshAttackStyles(Collections.singletonList(c), p);
    }

    private ComboBox<String> createTalentCombo(Pokemon p) {
        ComboBox<String> cb = new ComboBox<>();
        List<String> talents = p.getTalents().stream()
            .map(Passive::getName).toList();
        cb.getItems().addAll(talents);
        cb.setPrefWidth(110);
        if (!talents.isEmpty()) {
            cb.setValue(talents.getFirst());
            p.setTalent(p.getTalents().getFirst());
        }
        cb.setOnAction(e -> {
            int idx = cb.getSelectionModel().getSelectedIndex();
            if (idx >= 0) p.setTalent(p.getTalents().get(idx));
        });
        return cb;
    }

    private ComboBox<String> createItemCombo(Pokemon p) throws Exception {
        ComboBox<String> cb = new ComboBox<>();
        List<String> items = PokemonItemManager.getPokemonItems().stream()
            .map(PokemonItem::getName).toList();
        cb.getItems().addAll(items);
        cb.setPrefWidth(110);
        cb.setOnAction(e -> handleItemSelection(cb, p));
        if (!items.isEmpty()) cb.setValue(items.getFirst());
        p.setItem(PokemonItemManager.getPokemonItems().getFirst());
        return cb;
    }

    private void handleItemSelection(ComboBox<String> cb, Pokemon p) {
        int idx = cb.getSelectionModel().getSelectedIndex();
        if (idx >= 0) {
            try {
                p.setItem(new PokemonItemManager().getPokemonItemById(idx + 1));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private static class AttackListCell extends ListCell<String> {
        private final Pokemon p;
        AttackListCell(Pokemon p) { this.p = p; }
        @Override
        protected void updateItem(String name, boolean empty) {
            super.updateItem(name, empty);
            if (empty || name == null || name.isEmpty()) {
                setText(""); setStyle("");
                getStyleClass().removeIf(s -> s.startsWith("type-"));
            } else {
                setText(name);
                Move m = p.getMoves().stream().filter(mv ->
                    mv.getName().equals(name)).findFirst().orElse(null);
                getStyleClass().removeIf(s -> s.startsWith("type-") ||
                                              s.equals("attack-option"));
                if (m != null && m.getType() != null) {
                    getStyleClass().add("attack-option");
                    getStyleClass().add("type-" +
                        m.getType().getName().toLowerCase().trim());
                }
            }
        }
    }

    private void updateEquippedMoves(List<ComboBox<String>> combos, 
                                     Pokemon pkm) throws Exception {
        ArrayList<Move> newMoves = new ArrayList<>();
        for (ComboBox<String> combo : combos) {
            String val = combo.getValue();
            if (val != null && !val.trim().isEmpty()) {
                Move m = MoveManager.getMoveByName(val);
                if (m != null) newMoves.add(m);
            }
        }
        pkm.setEquippedMoves(newMoves);
    }

    private void updateAttackAvailability(List<ComboBox<String>> combos, 
                                          List<String> moves) {
        if (updatingAttacks) return;
        updatingAttacks = true;
        try {
            List<String> currentValues = new ArrayList<>();
            for (ComboBox<String> combo : combos) {
                currentValues.add(combo.getValue() != null ? combo.getValue() : "");
            }
            for (int i = 0; i < combos.size(); i++) {
                updateSingleCombo(combos.get(i), moves, currentValues, i);
            }
        } finally {
            updatingAttacks = false;
        }
    }

    private void updateSingleCombo(ComboBox<String> combo, List<String> moves,
                                   List<String> currentValues, int index) {
        String current = currentValues.get(index);
        List<String> available = new ArrayList<>();
        for (String move : moves) {
            if (!currentValues.contains(move) || move.equals(current)) {
                available.add(move);
            }
        }
        combo.getItems().setAll(available);
        if (!current.equals(combo.getValue())) {
            combo.setValue(current);
        }
    }

    private void refreshAttackStyles(List<ComboBox<String>> combos, 
                                     Pokemon pkm) {
        for (ComboBox<String> combo : combos) {
            String moveName = combo.getValue();
            if (moveName == null || moveName.isEmpty()) {
                combo.getStyleClass().removeIf(s -> s.startsWith("type-") && 
                    !s.equals("attack-combo"));
                applyAttackStyle(combo, null);
                continue;
            }
            Move move = pkm.getMoves().stream()
                .filter(m -> m.getName().equals(moveName))
                .findFirst().orElse(null);
            if (move != null) applyAttackStyle(combo, move.getType());
        }
    }

    private void applyAttackStyle(ComboBox<String> combo, Type type) {
        combo.getStyleClass().removeIf(s -> s.startsWith("type-") && 
            !s.equals("attack-combo"));
        if (type != null) {
            String typeName = type.getName().toLowerCase().trim();
            combo.getStyleClass().add("type-" + typeName);
        } else {
            combo.getStyleClass().add("type-default");
        }
    }
}
