package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Type;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Modifies move power or damage based on specific conditions.
 */
public class ConditionalPowerEffect implements Effect {
    public enum Condition {
        LOW_HP_THRESHOLD, // e.g. HP < 1/3 (Brasier/Engrais/Torrent)
        LOW_POWER_THRESHOLD, // e.g. Power <= 60 (Technician)
        SAME_TYPE_MOVE, // e.g. Adaptability
        SUPER_EFFECTIVE // e.g. Expert Belt
    }

    private Condition condition;
    private double multiplier;
    private int typeId; // Optional for SAME_TYPE_MOVE or specific type boosts

    public ConditionalPowerEffect(Condition condition, double multiplier) {
        this.condition = condition;
        this.multiplier = multiplier;
    }

    public ConditionalPowerEffect(Condition condition, double multiplier, int typeId) {
        this.condition = condition;
        this.multiplier = multiplier;
        this.typeId = typeId;
    }

    @Override
    public double getMovePowerMultiplier(Pokemon user, Pokemon target, Move move) {
        switch (condition) {
            case LOW_HP_THRESHOLD:
                if (user.getCurrentHp() <= user.getHp() / 3 && move.getType() != null
                        && move.getType().getId() == typeId) {
                    return multiplier;
                }
                break;
            case LOW_POWER_THRESHOLD:
                if (move.getPower() > 0 && move.getPower() <= 60) {
                    return multiplier;
                }
                break;
            case SAME_TYPE_MOVE:
                if (move.getType() != null) {
                    for (Type t : user.getTypes()) {
                        if (t.getId() == move.getType().getId()) {
                            return multiplier;
                        }
                    }
                }
                break;
            case SUPER_EFFECTIVE:
                // Handled in getDamageMultiplier
                break;
        }
        return 1.0;
    }

    @Override
    public double getDamageMultiplier(Pokemon user, Pokemon target, Move move) {
        if (condition == Condition.SUPER_EFFECTIVE) {
            try {
                if (target.getTypeMultiplier(move.getType()) > 1.0) {
                    return multiplier;
                }
            } catch (Exception e) {
                return 1.0;
            }
        }
        return 1.0;
    }

    @Override
    public String toString() {
        return "ConditionalPowerEffect{" +
                "condition=" + condition +
                ", multiplier=" + multiplier +
                ", typeId=" + typeId +
                '}';
    }
}
