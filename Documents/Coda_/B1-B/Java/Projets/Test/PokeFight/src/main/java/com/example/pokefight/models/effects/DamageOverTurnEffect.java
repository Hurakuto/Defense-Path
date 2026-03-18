package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;

import java.util.List;

public class DamageOverTurnEffect implements Effect {
    private double fraction;

    public DamageOverTurnEffect(double fraction) {
        this.fraction = fraction;
    }

    @Override
    public void onTurnEnd(Pokemon pokemon, List<String> logs) {
        double absoluteFraction = Math.abs(fraction);
        int amount = (int) (pokemon.getHp() * absoluteFraction);
        if (amount < 1)
            amount = 1;
        System.out.println(fraction);
        System.out.println(amount);
        if (fraction > 0) {
            // Damage
            pokemon.setCurrentHp(Math.max(0, pokemon.getCurrentHp() - amount));
            logs.add(pokemon.getName() + " est blessé par son effet (" + amount + " PV) !");
        } else if (fraction < 0) {
            // Healing
            int oldHp = pokemon.getCurrentHp();
            pokemon.setCurrentHp(Math.min(pokemon.getHp(), pokemon.getCurrentHp() + amount));
            int healed = pokemon.getCurrentHp() - oldHp;
            if (healed > 0) {
                logs.add(pokemon.getName() + " a récupéré " + healed + " PV grâce à son effet !");
            }
        }
    }

    @Override
    public String toString() {
        return "DamageOverTurnEffect{" +
                "fraction=" + fraction +
                '}';
    }
}
