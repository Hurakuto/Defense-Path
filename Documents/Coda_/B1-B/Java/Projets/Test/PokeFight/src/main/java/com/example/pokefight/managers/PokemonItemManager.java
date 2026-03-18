package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Passive;
import com.example.pokefight.models.items.PokemonItem;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class PokemonItemManager {
    private static List<PokemonItem> pItems;

    public PokemonItemManager() throws Exception {
        getPokemonItems();
    }

    public static List<PokemonItem> getPokemonItems() throws Exception {
        if (pItems == null) {
            loadPokemonItemsDB();
        }
        return pItems;
    }

    public static void loadPokemonItemsDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            pItems = mapper.readValue(
                    Main.class.getResourceAsStream("/data/pokemonItems.json"),
                    new TypeReference<List<PokemonItem>>() {
                    });

            List<Passive> allPassives = PassiveManager.getPassives();

            for (PokemonItem pokemonItem : pItems) {
                pokemonItem.resolvePassive(allPassives);
            }

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des pokemon items : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public void setPokemonItems(List<PokemonItem> items) {
        PokemonItemManager.pItems = items;
    }

    public static PokemonItem getPokemonItemById(int id) throws Exception {
        for (PokemonItem pokemonItem : getPokemonItems())
            if (pokemonItem.getId() == id)
                return pokemonItem;
        return null;
    }

    @Override
    public String toString() {
        System.out.println("Pokemon items chargés :");

        String message = new String("");
        try {
            for (PokemonItem pokemonItem : getPokemonItems()) {
                message += pokemonItem.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
