package com.example.pokefight.models;

import java.util.List;

public class Status {
    private int id;
    private String name;
    private int passiveId;
    private Passive passive;

    public Status() {}

    public Status(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public void resolvePassive(List<Passive> allPassives) throws Exception {
        for (Passive p : allPassives) {
            if (p.getId() == this.passiveId) {
                this.passive = p;
                return;
            }
        }
        throw new Exception("Passive with ID " + passiveId + " not found for status " + name);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getPassiveId() { return passiveId; }
    public void setPassiveId(int passiveId) { this.passiveId = passiveId; }
    public Passive getPassive() { return passive; }
    public void setPassive(Passive passive) { this.passive = passive; }

    @Override
    public String toString() {
        return "Status{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", " + (passive != null ? passive.toString() : "none") +
                '}';
    }

    
}
