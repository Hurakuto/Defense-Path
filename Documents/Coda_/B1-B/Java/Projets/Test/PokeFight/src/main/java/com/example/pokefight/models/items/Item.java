package com.example.pokefight.models.items;

public class Item extends AbstractItem {

    public Item() {
        super();
    }

    public Item(int id, String name, int passiveId) {
        super(id, name, passiveId);
    }

    public String getName(){return this.name;}

    @Override
    public String toString() {
       return this.getName();
        // return "Item{" +
        //         "name='" + name + '\'' +
        //         ", id=" + id +
        //         ", " + (passive != null ? passive.toString() : "none") +
        //         '}';
    }
}
