package com.example.pokefight.models;

import com.example.pokefight.managers.TypeManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;

public class Type {
    private String name;
    private int id;
    private List<Integer> strength;
    private List<Integer> weakness;
    private List<Integer> immunity;

    public Type() {}

    public Type(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public List<Integer> getStrength() {
        return strength;
    }

    public void setStrength(List<Integer> strength) {
        this.strength = strength;
    }

    public List<Integer> getWeakness() {
        return weakness;
    }

    public void setWeakness(List<Integer> weakness) {
        this.weakness = weakness;
    }

    public List<Integer> getImmunity() {
        return immunity;
    }

    public void setImmunity(List<Integer> immunity) {
        this.immunity = immunity;
    }

    public String toString() {
        String strengthMessage = new String("");
        String weaknessMessage = new String("");
        String immunityMessage = new String("");
        try {
            TypeManager typeManager = new TypeManager();
            for(int id : strength) strengthMessage += typeManager.getTypeById(id).getName() + " ";
            for(int id : weakness) weaknessMessage += typeManager.getTypeById(id).getName() + " ";
            for(int id : immunity) immunityMessage += typeManager.getTypeById(id).getName() + " ";

            return "Type{" +
                    "name='" + name + '\'' +
                    ", id=" + id +
                    ", strength=" + strengthMessage +
                    ", weakness=" + weaknessMessage +
                    ", immunity=" + immunityMessage +
                    '}';

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
