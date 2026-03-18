package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Type;
import com.example.pokefight.models.Passive;
import com.example.pokefight.models.moveCategories.MoveCategory;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class MoveManager {
    private static ArrayList<Move> moves;

    public MoveManager() throws Exception {
        getMoves();
    }

    public static List<Move> getMoves() throws Exception {
        if (moves == null) {
            loadMovesDB();
        }
        return moves;
    }

    private static void loadMovesDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            moves = mapper.readValue(
                    Main.class.getResourceAsStream("/data/moves.json"),
                    new TypeReference<ArrayList<Move>>() {
                    });

            List<Type> allTypes = TypeManager.getTypes();
            List<Passive> allPassives = PassiveManager.getPassives();
            List<MoveCategory> allMoveCategories = MoveCategoryManager.getMoveCategories();

            for (Move move : moves) {
                move.resolveType(allTypes);
                move.resolvePassive(allPassives);
                move.resolveMoveCategory(allMoveCategories);
            }

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des moves : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Move getMoveById(int id) throws Exception {
        for (Move move : getMoves()) {
            if (id == move.getId()) {
                return move;
            }
        }
        return null;
    }

    public static Move getMoveByName(String name) throws Exception {
        for(Move move : getMoves()){
            if(Objects.equals(name, move.getName())){
                return move;
            }
        }
        return null;
    }

    public void setMoves(ArrayList<Move> moves) {
        MoveManager.moves = moves;
    }

    @Override
    public String toString() {
        System.out.println("Moves chargés :");

        String message = new String("");
        try {
            for (Move move : getMoves()) {
                message += move.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
