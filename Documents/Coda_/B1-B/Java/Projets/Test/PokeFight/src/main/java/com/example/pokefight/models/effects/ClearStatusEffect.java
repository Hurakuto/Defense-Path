package com.example.pokefight.models.effects;

import java.util.List;

import com.example.pokefight.models.Pokemon;

/**
 * Clears all status effects from a Pokémon.
 */
public class ClearStatusEffect implements Effect {
    @Override
    public void onTurnStart(Pokemon pokemon, List<String> logs) {
        if (pokemon.getStatusList() != null && !pokemon.getStatusList().isEmpty()) {
            pokemon.getStatusList().clear();
            logs.add(pokemon.getName() + " est complètement soigné de tous les statuts !");
        }
    }

    @Override
    public String toString() {
        return "ClearStatusEffect";
    }
}
