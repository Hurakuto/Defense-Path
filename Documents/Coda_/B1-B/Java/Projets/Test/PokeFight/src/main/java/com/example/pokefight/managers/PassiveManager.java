package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Passive;
import com.example.pokefight.models.StatType;
import com.example.pokefight.models.Status;
import com.example.pokefight.models.effects.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

public class PassiveManager {
    private static List<Passive> passives;
    private static List<Passive> talents;

    public PassiveManager() throws Exception {
        getPassives();
        getTalents();
    }

    public static List<Passive> getPassives() throws Exception {
        if (passives == null) {
            loadPassivesDB();
        }
        return passives;
    }

    public static List<Passive> getTalents() throws Exception {
        if (talents == null) {
            loadPassivesDB();
        }
        return talents;
    }

    private static void loadPassivesDB() throws Exception {
        try {
            loadPassives();
            loadTalents();
        } catch (Exception e) {
            String msg = "Erreur chargement passives : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void loadPassives() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        passives = mapper.readValue(
                Main.class.getResourceAsStream("/data/passives.json"),
                new TypeReference<List<Passive>>() {
                });
        resolveEffects(passives, false);
    }

    private static void loadTalents() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        talents = mapper.readValue(
                Main.class.getResourceAsStream("/data/talents.json"),
                new TypeReference<List<Passive>>() {
                });
        resolveEffects(talents, true);
    }

    private static void resolveEffects(List<Passive> passiveList, boolean isTalent) {
        for (Passive passive : passiveList) {
            if (isTalent) {
                Effect effect = createTalentEffectById(passive.getId());
                if (effect != null) passive.addEffect(effect);
            } else {
                List<Effect> effects = createEffectsById(passive.getId());
                for (Effect e : effects) {
                    passive.addEffect(e);
                }
            }
        }
    }

    private static List<Effect> createEffectsById(int id) {
        List<Effect> effects = new ArrayList<>();
        if (id >= 1 && id <= 10) {
            handleBasicEffects(id, effects);
        } else if (id >= 11 && id <= 25) {
            handleStatusAndMiscEffects(id, effects);
        } else if (id >= 26 && id <= 37) {
            handleStatAndBattleEffects(id, effects);
        }
        return effects;
    }

    private static void handleBasicEffects(int id, List<Effect> effects) {
        switch (id) {
            case 1 -> {
                effects.add(new DamageOverTurnEffect(1.0 / 16.0));
                effects.add(new StatMultiplierEffect(StatType.ATTACK, 0.5));
            }
            case 2 -> {
                effects.add(new StatMultiplierEffect(StatType.SPEED, 0.5));
                effects.add(new ChanceToSkipTurnEffect(0.25, 
                    "est paralysé et ne peut pas attaquer !"));
            }
            case 3 -> effects.add(new DamageOverTurnEffect(1.0 / 8.0));
            case 4 -> effects.add(new DamageOverTurnEffect(-1.0 / 16.0));
            case 5 -> effects.add(new StatMultiplierEffect(StatType.ATTACK, 1.5));
            case 6 -> effects.add(new StatMultiplierEffect(StatType.SPEED, 1.5));
            case 7 -> effects.add(new StatMultiplierEffect(StatType.SPECIAL_ATTACK, 1.5));
            case 8 -> effects.add(new StatMultiplierEffect(StatType.SPECIAL_DEFENSE, 1.5));
            case 9 -> effects.add(new TypeImmunityEffect(9));
            case 10 -> effects.add(new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.SAME_TYPE_MOVE, 1.2, 16));
        }
    }

    private static void handleStatusAndMiscEffects(int id, List<Effect> effects) {
        switch (id) {
            case 11 -> effects.add(new ThresholdHealEffect(0.5, 0.25, 
                "a récupéré des PV"));
            case 12 -> effects.add(new FocusSashEffect());
            case 13 -> effects.add(new DamageOverTurnEffect(-1.0 / 20.0));
            case 14 -> effects.add(new DamageOverTurnEffect(-1.0 / 8.0));
            case 15 -> effects.add(new DamageOverTurnEffect(-3.0 / 8.0));
            case 16 -> effects.add(new DamageOverTurnEffect(-1.0));
            case 17 -> effects.add(new DamageOverTurnEffect(-1.0 / 4.0));
            case 18 -> effects.add(new ClearStatusEffect());
            case 19 -> effects.add(new ChanceEffect(
                new StatusEffect(resolveStatus(1)), 0.3));
            case 20 -> effects.add(new ChanceEffect(
                new StatusEffect(resolveStatus(2)), 0.3));
            case 21 -> effects.add(new ChanceEffect(
                new StatusEffect(resolveStatus(4)), 0.1));
            case 22 -> effects.add(new StatChangeEffect(StatType.DEFENSE, -1, true));
            case 23 -> effects.add(new ChanceEffect(
                new StatusEffect(resolveStatus(3)), 0.3));
            case 24 -> effects.add(new ChanceToSkipTurnEffect(0.33, 
                "est confus et se blesse dans sa folie !"));
            case 25 -> effects.add(new StatChangeEffect(StatType.SPEED, 1, true));
        }
    }

    private static void handleStatAndBattleEffects(int id, List<Effect> effects) {
        switch (id) {
            case 26 -> effects.add(new StatChangeEffect(StatType.DEFENSE, -1, false));
            case 27 -> effects.add(new StatChangeEffect(StatType.ATTACK, -1, false));
            case 28 -> effects.add(new StatChangeEffect(StatType.SPECIAL_DEFENSE, -1, false));
            case 29 -> {
                effects.add(new DamageMultiplierEffect(1.3, false));
                effects.add(new RecoilEffect(0.1, "est blessé par son Orbe Vie !"));
            }
            case 30 -> effects.add(new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.SUPER_EFFECTIVE, 1.2));
            case 31 -> effects.add(new ContactEffect(1.0 / 6.0));
            case 32 -> effects.add(new StatChangeEffect(StatType.ATTACK, 1, true));
            case 33 -> effects.add(new StatChangeEffect(StatType.DEFENSE, 1, true));
            case 34 -> effects.add(new StatChangeEffect(StatType.SPECIAL_ATTACK, 1, true));
            case 35 -> effects.add(new StatChangeEffect(StatType.SPECIAL_DEFENSE, 1, true));
            case 36 -> effects.add(new StatChangeEffect(StatType.SPEED, 1, true));
            case 37 -> effects.add(new ChanceToSkipTurnEffect(0.8, "est gelé et ne peut pas attaquer !"));
        }
    }

    private static Effect createTalentEffectById(int id) {
        if (id >= 1 && id <= 9) {
            return handleBasicTalents(id);
        } else if (id >= 10 && id <= 19) {
            return handleIntermediateTalents(id);
        } else if (id >= 20 && id <= 27) {
            return handleAdvancedTalents(id);
        }
        return null;
    }

    private static Effect handleBasicTalents(int id) {
        switch (id) {
            case 1 -> { return new OpponentStatStageEffect(StatType.ATTACK, -1, 
                "Intimidation"); }
            case 2 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.LOW_HP_THRESHOLD, 1.5, 2); }
            case 3 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.LOW_HP_THRESHOLD, 1.5, 3); }
            case 4 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.LOW_HP_THRESHOLD, 1.5, 5); }
            case 5 -> { return new ContactEffect(
                new StatusEffect(resolveStatus(2)), 0.3); }
            case 6 -> { return new TypeImmunityEffect(3, 0.25); }
            case 7 -> { return new TypeImmunityEffect(9); }
            case 8 -> { return new ContactEffect(
                new StatusEffect(resolveStatus(1)), 0.3); }
            case 9 -> { return new StatMultiplierEffect(
                StatType.SPECIAL_DEFENSE, 1.1); }
            default -> { return null; }
        }
    }

    private static Effect handleIntermediateTalents(int id) {
        switch (id) {
            case 10 -> { return new DamageMultiplierEffect(0.5, true); }
            case 11 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.LOW_POWER_THRESHOLD, 1.5); }
            case 12 -> { return new DamageMultiplierEffect(1.0, false); }
            case 13 -> { return new TurboEffect(); }
            case 14 -> { return new ContactEffect(1.0 / 8.0); }
            case 15 -> { return new DamageOverTurnEffect(-1.0 / 16.0); }
            case 16 -> { return new DamageMultiplierEffect(1.0, false); }
            case 17 -> { return new StatMultiplierEffect(StatType.SPEED, 1.25); }
            case 18 -> { return new DamageMultiplierEffect(1.0, false); }
            case 19 -> { return new StatMultiplierEffect(StatType.ATTACK, 1.5); }
            default -> { return null; }
        }
    }

    private static Effect handleAdvancedTalents(int id) {
        switch (id) {
            case 20 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.SAME_TYPE_MOVE, 1.33); }
            case 21, 22 -> { return new DamageMultiplierEffect(1.0, false); }
            case 23 -> { return new StatMultiplierEffect(StatType.ATTACK, 2.0); }
            case 24 -> { return new ConditionalPowerEffect(
                ConditionalPowerEffect.Condition.SAME_TYPE_MOVE, 1.33); }
            case 25 -> { return new DamageMultiplierEffect(1.0, false); }
            case 26 -> { return new StatMultiplierEffect(StatType.DEFENSE, 1.25); }
            case 27 -> { return new DamageOverTurnEffect(-1.0 / 16.0); }
            default -> { return null; }
        }
    }

    private static Status resolveStatus(int id) {
        try {
            return StatusManager.getStatusById(id);
        } catch (Exception e) {
            return null;
        }
    }

    public static Passive getPassiveById(int id) throws Exception {
        for (Passive p : getPassives()) {
            if (p.getId() == id)
                return p;
        }
        return null;
    }

    @Override
    public String toString() {
        String message = "";
        try {
            message += "Passives chargés : " + getPassives().size() + "\n";
            for (Passive passive : getPassives())
                message += passive.toString() + "\n";
            message += "\nTalents chargés : " + getTalents().size() + "\n";
            for (Passive talent : getTalents())
                message += talent.toString() + "\n";
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
