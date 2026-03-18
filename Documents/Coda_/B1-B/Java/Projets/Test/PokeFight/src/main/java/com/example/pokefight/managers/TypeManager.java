package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Type;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class TypeManager {
    private static List<Type> types;

    public TypeManager() throws Exception {
        getTypes();
    }

    public static List<Type> getTypes() throws Exception {
        if (types == null) {
            loadTypesDB();
        }
        return types;
    }

    private static void loadTypesDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            types = mapper.readValue(
                    Main.class.getResourceAsStream("/data/types.json"),
                    new TypeReference<List<Type>>() {
                    });

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des types : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Type getTypeById(int id) throws Exception {
        for (Type type : getTypes()) {
            if (id == type.getId()) {
                return type;
            }
        }
        return null;
    }

    public int typeChecker(Type type1, Type type2) {
        if (isImmune(type1, type2)) return 0;
        if (isStrong(type1, type2)) return 2;
        if (isWeak(type1, type2)) return -1;
        return 1;
    }

    private boolean isImmune(Type type1, Type type2) {
        for (int id : type1.getImmunity()) {
            if (id == type2.getId()) return true;
        }
        return false;
    }

    private boolean isStrong(Type type1, Type type2) {
        for (int id : type1.getStrength()) {
            if (id == type2.getId()) return true;
        }
        return false;
    }

    private boolean isWeak(Type type1, Type type2) {
        for (int id : type1.getWeakness()) {
            if (id == type2.getId()) return true;
        }
        return false;
    }

    public void setTypes(List<Type> types) {
        TypeManager.types = types;
    }

    @Override
    public String toString() {
        System.out.println("Types chargés :");

        String message = new String("");
        try {
            for (Type type : getTypes()) {
                message += type.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
