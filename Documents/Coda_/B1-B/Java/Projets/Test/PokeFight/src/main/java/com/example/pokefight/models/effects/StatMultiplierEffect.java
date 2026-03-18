package com.example.pokefight.models.effects;

import com.example.pokefight.models.StatType;

public class StatMultiplierEffect implements Effect {
    private StatType statType;
    private double multiplier;

    public StatMultiplierEffect(StatType statType, double multiplier) {
        this.statType = statType;
        this.multiplier = multiplier;
    }

    @Override
    public double getStatMultiplier(StatType stat) {
        if (this.statType == stat) {
            return multiplier;
        }
        return 1.0;
    }

    @Override
    public String toString() {
        return "StatMultiplierEffect{" +
                "statType=" + statType +
                ", multiplier=" + multiplier +
                '}';
    }
}
