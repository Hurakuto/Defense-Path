package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.items.Item;
import com.example.pokefight.models.Passive;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class ItemManager {
    private static List<Item> items;

    public ItemManager() throws Exception {
        getItems();
    }

    public static List<Item> getItems() throws Exception {
        if (items == null) {
            loadItemsDB();
        }
        return items;
    }

    public static void loadItemsDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            items = mapper.readValue(
                    Main.class.getResourceAsStream("/data/items.json"),
                    new TypeReference<List<Item>>() {
                    });

            List<Passive> allPassives = PassiveManager.getPassives();

            for (Item item : items) {
                item.resolvePassive(allPassives);
            }

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des items : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Item getItemById(int id) throws Exception {
        for (Item item : getItems())
            if (id == item.getId())
                return item;
        return null;
    }

    public void setItems(List<Item> items) {
        ItemManager.items = items;
    }

    @Override
    public String toString() {
        System.out.println("Items chargés :");

        String message = new String("");
        try {
            for (Item item : getItems()) {
                message += item.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
