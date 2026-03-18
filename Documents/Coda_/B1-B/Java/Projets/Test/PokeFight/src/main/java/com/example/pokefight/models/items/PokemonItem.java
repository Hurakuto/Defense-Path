package com.example.pokefight.models.items;

public class PokemonItem extends AbstractItem {

    public PokemonItem() {
        super();
    }

    public PokemonItem(int id, String name, int passiveId) {
        super(id, name, passiveId);
    }

    @Override
    public String toString() {
        return "PokemonItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", " + (passive != null ? passive.toString() : "none") +
                '}';
    }
}