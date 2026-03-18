package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.StatType;

import java.util.List;

public interface Effect {
    default void onSwitchIn(Pokemon self, Pokemon opponent, List<String> logs) {
    }

    default void onTurnStart(Pokemon pokemon, List<String> logs) {
    }

    default void onTurnEnd(Pokemon pokemon, List<String> logs) {
    }

    default void onBeforeMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
    }

    default void onAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
    }

    default double getStatMultiplier(StatType stat) {
        return 1.0;
    }

    default double getMovePowerMultiplier(Pokemon user, Pokemon target, Move move) {
        return 1.0;
    }

    default double getDamageMultiplier(Pokemon user, Pokemon target, Move move) {
        return 1.0;
    }

    default boolean isImmune(Pokemon target, Move move) {
        return false;
    }

    default boolean canAttack(Pokemon user, Move move, List<String> logs) {
        return true;
    }

    default int onDamaged(Pokemon self, int damage, List<String> logs) {
        return damage;
    }
}
