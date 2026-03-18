package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Status;

import java.util.List;

public class StatusEffect implements Effect {
    private Status status;

    public StatusEffect(Status status) {
        this.status = status;
    }

    @Override
    public void onAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (target != null && !target.hasStatus()) {
            target.addStatus(status);
            logs.add(target.getName() + " s'est fait " + status.getName() + " !");
        }
    }

    @Override
    public String toString() {
        return "StatusEffect{" +
                "status=" + status.toString() +
                '}';
    }
}
