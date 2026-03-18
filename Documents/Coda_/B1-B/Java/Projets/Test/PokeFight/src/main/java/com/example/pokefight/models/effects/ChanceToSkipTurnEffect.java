package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import java.util.List;

public class ChanceToSkipTurnEffect implements Effect {
    private double chance;
    private String message;

    public ChanceToSkipTurnEffect(double chance, String message) {
        this.chance = chance;
        this.message = message;
    }

    @Override
    public boolean canAttack(Pokemon user, Move move, List<String> logs) {
        if (Math.random() < chance) {
            logs.add(user.getName() + " " + message);
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "ChanceToSkipTurnEffect{" +
                "chance=" + chance +
                ", message='" + message + '\'' +
                '}';
    }
}
