package com.example.pokefight.models;

import com.example.pokefight.models.moveCategories.MoveCategory;

import java.util.List;

public class Move {

    private int id;
    private String name;
    private int typeId;
    private int passiveId;
    private int power;
    private int categoryId;
    private Type type;
    private Passive passive;
    private MoveCategory category;

    public Move() throws Exception {
    }

    public Move(int id, String name, int typeId, int passiveId, int power, int categoryId) throws Exception {
        this.id = id;
        this.name = name;
        this.typeId = typeId;
        this.passiveId = passiveId;
        this.power = power;
        this.categoryId = categoryId;
    }

    public void resolveType(List<Type> types) throws Exception {
        for (Type t : types) {
            if (t.getId() == typeId) {
                this.type = t;
                return;
            }
        }
        throw new Exception("Type with ID " + typeId + " not found for move " + name);
    }

    public void resolvePassive(List<Passive> passives) throws Exception {
        if (passiveId == 0)
            return;
        for (Passive p : passives) {
            if (p.getId() == passiveId) {
                this.passive = p;
                return;
            }
        }
        throw new Exception("Passive with ID " + passiveId + " not found for move " + name);
    }

    public void resolveMoveCategory(List<MoveCategory> allMoveCategories) throws Exception {
        if (categoryId == 0)
            return;
        for (MoveCategory mC : allMoveCategories) {
            if (mC.getId() == categoryId) {
                this.category = mC;
                return;
            }
        }
        throw new Exception("MoveCategory with ID " + categoryId + " not found for move " + name);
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

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public int getTypeId() {
        return typeId;
    }

    public void setTypeId(int typeId) {
        this.typeId = typeId;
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

    public void setCategoryId(int id) {
        this.categoryId = id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getPower() {
        return power;
    }

    public void setCategory(MoveCategory moveCategory) {
        this.category = moveCategory;
    }

    public MoveCategory getCategory() {
        return this.category;
    }

    @Override
    public String toString() {
        return "Move{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", moveCategory=" + category +
                ", type=" + type +
                ", passive=" + passive +
                '}';
    }
}