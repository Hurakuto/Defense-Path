package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import java.util.List;

public class ContactEffect implements Effect {
    private Effect sideEffect;
    private double chance;
    private double recoilFraction; // Peau Dure

    public ContactEffect(Effect sideEffect, double chance) {
        this.sideEffect = sideEffect;
        this.chance = chance;
    }

    public ContactEffect(double recoilFraction) {
        this.recoilFraction = recoilFraction;
    }

    @Override
    public void onAfterMove(Pokemon attacker, Pokemon target, Move move, List<String> logs) {
        if (move != null && move.getCategory() != null && move.getCategory().getId() == 1) {
            if (recoilFraction > 0 && attacker.getCurrentHp() > 0) {
                int recoil = (int) (attacker.getHp() * recoilFraction);
                attacker.setCurrentHp(Math.max(0, attacker.getCurrentHp() - recoil));
                logs.add(attacker.getName() + " est blessé par le talent de " + target.getName() + " !");
            }
            if (sideEffect != null && Math.random() < chance && attacker.getCurrentHp() > 0) {
                sideEffect.onAfterMove(target, attacker, move, logs);
            }
        }
    }

    @Override
    public String toString() {
        return "ContactEffect{" +
                "sideEffect=" + (sideEffect != null ? sideEffect.toString() : "none") +
                ", chance=" + chance +
                ", recoilFraction=" + recoilFraction +
                '}';
    }
}
