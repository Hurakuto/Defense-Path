package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;

import java.util.List;
import java.util.Random;

public class ChanceEffect implements Effect {
    private Effect effect;
    private double chance;
    private Random random = new Random();

    public ChanceEffect(Effect effect, double chance) {
        this.effect = effect;
        this.chance = chance;
    }

    @Override
    public void onTurnStart(Pokemon pokemon, List<String> logs) {
        if (random.nextDouble() < chance) {
            effect.onTurnStart(pokemon, logs);
        }
    }

    @Override
    public void onTurnEnd(Pokemon pokemon, List<String> logs) {
        if (random.nextDouble() < chance) {
            effect.onTurnEnd(pokemon, logs);
        }
    }

    @Override
    public void onBeforeMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (random.nextDouble() < chance) {
            effect.onBeforeMove(user, target, move, logs);
        }
    }

    @Override
    public void onAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (random.nextDouble() < chance) {
            effect.onAfterMove(user, target, move, logs);
        }
    }

    @Override
    public String toString() {
        return "ChanceEffect{" +
                "chance=" + chance +
                '}';
    }
}
