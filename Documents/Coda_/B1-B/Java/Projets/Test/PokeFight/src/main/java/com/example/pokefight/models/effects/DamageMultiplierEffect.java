package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;

public class DamageMultiplierEffect implements Effect {
    private double multiplier;
    private boolean onlyAtFullHp;

    public DamageMultiplierEffect(double multiplier, boolean onlyAtFullHp) {
        this.multiplier = multiplier;
        this.onlyAtFullHp = onlyAtFullHp;
    }

    @Override
    public double getDamageMultiplier(Pokemon user, Pokemon target, Move move) {
        if (onlyAtFullHp && target.getCurrentHp() < target.getHp()) {
            return 1.0;
        }
        return multiplier;
    }

    @Override
    public String toString() {
        return "DamageMultiplierEffect{" +
                "multiplier=" + multiplier +
                ", onlyAtFullHp=" + onlyAtFullHp +
                '}';
    }
}
