package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Move;
import java.util.List;

public class ThresholdHealEffect implements Effect {
    private double threshold;
    private double healFraction;
    private String message;

    public ThresholdHealEffect(double threshold, double healFraction, String message) {
        this.threshold = threshold;
        this.healFraction = healFraction;
        this.message = message;
    }

    @Override
    public void onAfterMove(Pokemon self, Pokemon opponent, Move move, List<String> logs) {
        checkAndHeal(self, logs);
    }

    @Override
    public void onTurnEnd(Pokemon self, List<String> logs) {
        checkAndHeal(self, logs);
    }

    private void checkAndHeal(Pokemon self, List<String> logs) {
        if (self.getCurrentHp() > 0 && self.getCurrentHp() <= self.getHp() * threshold) {
            if (self.getItem() != null) { // Ensure it's an item to be consumed
                int healAmount = (int) (self.getHp() * healFraction);
                int oldHp = self.getCurrentHp();
                self.setCurrentHp(Math.min(self.getHp(), self.getCurrentHp() + healAmount));
                int healed = self.getCurrentHp() - oldHp;
                
                logs.add(self.getName() + " consomme sa " + self.getItem().getName() + " !");
                if (healed > 0) {
                    logs.add(self.getName() + " " + message + " (" + healed + " PV) !");
                }
                
                // Consume the item
                self.setItem(null);
            }
        }
    }

    @Override
    public String toString() {
        return "ThresholdHealEffect{" +
                "threshold=" + threshold +
                ", healFraction=" + healFraction +
                '}';
    }
}
