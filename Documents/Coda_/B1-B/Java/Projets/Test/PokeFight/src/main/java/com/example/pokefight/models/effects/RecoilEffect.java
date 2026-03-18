package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import java.util.List;

public class RecoilEffect implements Effect {
    private double fraction; // fraction of current HP lost
    private String message;

    public RecoilEffect(double fraction, String message) {
        this.fraction = fraction;
        this.message = message;
    }

    @Override
    public void onAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (user.getCurrentHp() > 0 && move.getPower() > 0) {
            int recoil = (int) (user.getHp() * fraction);
            if (recoil < 1) recoil = 1;
            user.setCurrentHp(Math.max(0, user.getCurrentHp() - recoil));
            logs.add(user.getName() + " " + message);
        }
    }

    @Override
    public String toString() {
        return "RecoilEffect{" +
                "fraction=" + fraction +
                ", message='" + message + '\'' +
                '}';
    }
}
