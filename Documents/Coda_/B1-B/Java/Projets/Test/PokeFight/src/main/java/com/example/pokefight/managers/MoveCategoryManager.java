package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.moveCategories.MoveCategory;
import com.example.pokefight.models.moveCategories.PhysicalMoveCategory;
import com.example.pokefight.models.moveCategories.SpecialMoveCategory;
import com.example.pokefight.models.moveCategories.StatusMoveCategory;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MoveCategoryManager {
    private static ArrayList<MoveCategory> moveCategories;

    public MoveCategoryManager() throws Exception {
        getMoveCategories();
    }

    public static List<MoveCategory> getMoveCategories() throws Exception {
        if (moveCategories == null) {
            loadMovesDB();
        }
        return moveCategories;
    }

    private static void loadMovesDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootArray = mapper.readTree(
                    Main.class.getResourceAsStream("/data/moveCategories.json"));

            moveCategories = new ArrayList<>();
            for (JsonNode node : rootArray) {
                int id = node.get("id").asInt();
                String name = node.get("name").asText();

                MoveCategory category = null;
                switch (id) {
                    case 1:
                        category = new PhysicalMoveCategory(id, name);
                        break;
                    case 2:
                        category = new SpecialMoveCategory(id, name);
                        break;
                    case 3:
                        category = new StatusMoveCategory(id, name);
                        break;
                    default:
                        System.err.println("Unknown MoveCategory ID: " + id);
                }
                if (category != null) {
                    moveCategories.add(category);
                }
            }

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des moves : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public static MoveCategory getMoveCategoryById(int id) throws Exception {
        for (MoveCategory moveCategory : getMoveCategories()) {
            if (id == moveCategory.getId()) {
                return moveCategory;
            }
        }
        return null;
    }

    public static MoveCategory getMoveCategoryByName(String name) throws Exception {
        for (MoveCategory moveCategory : getMoveCategories()) {
            if (Objects.equals(name, moveCategory.getName())) {
                return moveCategory;
            }
        }
        return null;
    }

    public void setMoves(ArrayList<MoveCategory> moveCategories) {
        MoveCategoryManager.moveCategories = moveCategories;
    }

    @Override
    public String toString() {
        System.out.println("Moves chargés :");

        String message = new String("");
        try {
            for (MoveCategory moveCategory : getMoveCategories()) {
                message += moveCategory.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
