package com.example.pokefight.models.effects;

import com.example.pokefight.models.Pokemon;
import java.util.List;

public class FocusSashEffect implements Effect {
    @Override
    public int onDamaged(Pokemon self, int damage, List<String> logs) {

        if (damage >= self.getCurrentHp() && self.getCurrentHp() > 0) {
            String name = "sa Ceinture Force";
            if (self.getItem() != null) {
                name = self.getItem().getName();
                self.setItem(null); // Consume
            }
            logs.add("--- " + self.getName() + " survit grâce à " + name + " ! ---");
            return self.getCurrentHp() - 1;
        }
        return damage;
    }

    @Override
    public String toString() {
        return "FocusSashEffect";
    }
}
