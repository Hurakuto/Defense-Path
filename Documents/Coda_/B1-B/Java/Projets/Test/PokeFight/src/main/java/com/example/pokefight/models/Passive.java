package com.example.pokefight.models;

import com.example.pokefight.models.effects.Effect;
import java.util.ArrayList;
import java.util.List;

public class Passive {
    private int id;
    private String name;
    
    private List<Effect> effects = new ArrayList<>();

    public Passive() {}

    public Passive(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public List<Effect> getEffects() { return effects; }
    public void addEffect(Effect effect) { this.effects.add(effect); }

    @Override
    public String toString() {
        String effectsMessage = new String("");
        for(Effect effect : effects){
            effectsMessage += effect + " ";
        }

        return "Passive{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", effects=" + effectsMessage +
                '}';
    }
}
