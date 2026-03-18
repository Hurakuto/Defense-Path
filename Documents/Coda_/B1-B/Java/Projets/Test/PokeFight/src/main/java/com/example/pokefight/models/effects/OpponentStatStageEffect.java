package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.StatType;
import java.util.List;

public class OpponentStatStageEffect implements Effect {
    private StatType stat;
    private int delta;
    private String talentName;

    public OpponentStatStageEffect(StatType stat, int delta, String talentName) {
        this.stat = stat;
        this.delta = delta;
        this.talentName = talentName;
    }

    @Override
    public void onSwitchIn(Pokemon self, Pokemon opponent, List<String> logs) {
        if (opponent != null && opponent.getCurrentHp() > 0) {
            logs.add("Le talent " + talentName + " de " + self.getName() + " affecte " + opponent.getName() + " !");
            opponent.changeStatStage(stat, delta, logs);
        }
    }

    @Override
    public String toString() {
        return "OpponentStatStageEffect{" +
                "stat=" + stat +
                ", delta=" + delta +
                ", talentName='" + talentName + '\'' +
                '}';
    }
}
