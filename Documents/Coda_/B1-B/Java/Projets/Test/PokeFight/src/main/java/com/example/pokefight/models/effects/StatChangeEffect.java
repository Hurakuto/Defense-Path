package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.StatType;

import java.util.List;

public class StatChangeEffect implements Effect {
    private StatType stat;
    private int delta;
    private boolean onUser;

    public StatChangeEffect(StatType stat, int delta, boolean onUser) {
        this.stat = stat;
        this.delta = delta;
        this.onUser = onUser;
    }

    @Override
    public void onAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        Pokemon affected = onUser ? user : target;
        if (affected != null) {
            affected.changeStatStage(stat, delta, logs);
        }
    }

    @Override
    public String toString() {
        return "StatChangeEffect{" +
                "stat=" + stat +
                ", delta=" + delta +
                ", onUser=" + onUser +
                '}';
    }
}
