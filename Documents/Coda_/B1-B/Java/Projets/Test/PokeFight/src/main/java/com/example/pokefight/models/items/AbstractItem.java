package com.example.pokefight.models.items;

import java.util.List;

import com.example.pokefight.models.Passive;

public abstract class AbstractItem {
    protected int id;
    protected String name;
    protected int passiveId;
    protected Passive passive = new Passive();

    public AbstractItem() {
    }

    public AbstractItem(int id, String name, int passiveId) {
        this.id = id;
        this.name = name;
        this.passiveId = passiveId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPassiveId() {
        return passiveId;
    }

    public void setPassiveId(int passiveId) {
        this.passiveId = passiveId;
    }

    public Passive getPassive() {
        return passive;
    }

    public void setPassive(Passive passive) {
        this.passive = passive;
    }

    public void resolvePassive(List<Passive> allPassives) throws Exception {
        for (Passive p : allPassives) {
            if (p.getId() == this.passiveId) {
                this.passive = p;
                return;
            }
        }
        throw new Exception("Passive with ID " + passiveId + " not found for item " + name);
    }
}
