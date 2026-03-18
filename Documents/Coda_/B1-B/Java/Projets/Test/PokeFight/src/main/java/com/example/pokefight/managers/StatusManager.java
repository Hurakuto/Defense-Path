package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Status;
import com.example.pokefight.models.Passive;
import com.example.pokefight.models.Type;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

public class StatusManager {
    private static List<Status> statusList;

    public StatusManager() throws Exception {
        getStatusList();
    }

    public static List<Status> getStatusList() throws Exception {
        if (statusList == null) {
            loadStatusDB();
        }
        return statusList;
    }

    public static void loadStatusDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            statusList = mapper.readValue(
                    Main.class.getResourceAsStream("/data/status.json"),
                    new TypeReference<List<Status>>() {
                    });

            List<Passive> allPassives = PassiveManager.getPassives();

            for (Status status : statusList) {
                status.resolvePassive(allPassives);
            }

        } catch (Exception e) {
            String msg = "Erreur lors du chargement des status : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Status getStatusById(int id) throws Exception {
        for (Status status : getStatusList()) {
            if (status.getId() == id) {
                return status;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        System.out.println("Status chargés :");

        String message = new String("");
        try {
            for (Status status : getStatusList()) {
                message += status.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
