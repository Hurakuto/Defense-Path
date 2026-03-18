package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Type;
import java.util.List;

/**
 * Provides immunity to a specific type and optionally heals the user or performs another action.
 */
public class TypeImmunityEffect implements Effect {
    private int typeId;
    private double healFraction; // 0.0 if no healing

    public TypeImmunityEffect(int typeId) {
        this(typeId, 0.0);
    }

    public TypeImmunityEffect(int typeId, double healFraction) {
        this.typeId = typeId;
        this.healFraction = healFraction;
    }

    @Override
    public boolean isImmune(Pokemon target, Move move) {
        return move.getType() != null && move.getType().getId() == typeId;
    }

    @Override
    public void onBeforeMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (isImmune(target, move)) {
            if (healFraction > 0 && target.getCurrentHp() < target.getHp()) {
                int heal = (int) (target.getHp() * healFraction);
                target.setCurrentHp(Math.min(target.getHp(), target.getCurrentHp() + heal));
                logs.add(target.getName() + " a regagné " + heal + " PV grâce à son talent !");
            }
        }
    }

    @Override
    public String toString() {
        return "TypeImmunityEffect{" +
                "healFraction=" + healFraction +
                ", typeId=" + typeId +
                '}';
    }
}
