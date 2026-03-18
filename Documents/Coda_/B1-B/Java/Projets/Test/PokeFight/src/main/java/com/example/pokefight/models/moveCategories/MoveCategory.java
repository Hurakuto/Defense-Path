package com.example.pokefight.models.moveCategories;

public abstract class MoveCategory {
    protected int id;
    protected String name;

    public MoveCategory() {
    }

    public MoveCategory(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String toString() {
        return "MoveCategory{" +
                "id=" + id +
                ", name=" + name +
                "}";
    }
}
