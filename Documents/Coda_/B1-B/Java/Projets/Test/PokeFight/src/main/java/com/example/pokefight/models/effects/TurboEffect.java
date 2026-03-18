package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.StatType;
import java.util.List;

public class TurboEffect implements Effect {
    @Override
    public void onTurnEnd(Pokemon pokemon, List<String> logs) {
        pokemon.changeStatStage(StatType.SPEED, 1, logs);
    }

    @Override
    public String toString() {
        return "TurboEffect";
    }
}
