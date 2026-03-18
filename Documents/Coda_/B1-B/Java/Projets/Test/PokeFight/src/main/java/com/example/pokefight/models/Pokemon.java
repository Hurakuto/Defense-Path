package com.example.pokefight.models;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.example.pokefight.managers.TypeManager;
import com.example.pokefight.models.effects.Effect;
import com.example.pokefight.models.items.PokemonItem;

public class Pokemon {
    private int id;
    private String sprite;
    private String name;
    private ArrayList<Type> types = new ArrayList<>();
    private List<Integer> typesId;
    private ArrayList<Move> moves = new ArrayList<>();
    private List<Integer> movesId;
    private ArrayList<Move> equippedMoves = new ArrayList<>();
    private int hp;
    private int currentHp;
    private int attack;
    private int defense;
    private int specialAttack;
    private int specialDefense;
    private int speed;
    private ArrayList<Status> statusList;
    private Passive equippedTalent;
    private ArrayList<Passive> talents = new ArrayList<>();
    private List<Integer> talentsId;
    private PokemonItem equippedItem;
    private Map<StatType, Integer> statStages = new EnumMap<>(StatType.class);

    public Pokemon() {
    }

    public Pokemon(int id, String name, List<Integer> typesId,
            List<Integer> talentsId, List<Integer> movesId,
            int hp, int attack, int defense, int spAtk,
            int spDef, int speed) {
        this.id = id;
        this.name = name;
        this.typesId = typesId;
        this.talentsId = talentsId;
        this.movesId = movesId;
        this.hp = hp;
        this.currentHp = hp;
        this.attack = attack;
        this.defense = defense;
        this.specialAttack = spAtk;
        this.specialDefense = spDef;
        this.speed = speed;
    }

    public void resolveMove(List<Move> moves, int index) throws Exception {
        int id = this.movesId.get(index);
        for (Move m : moves) {
            if (m.getId() == id) {
                this.moves.add(m);
                return;
            }
        }
        throw new Exception("Move with ID " + id + " not found for pokemon " + name);
    }

    public void resolveTalent(List<Passive> talents, int index)
            throws Exception {
        int id = this.talentsId.get(index);
        for (Passive p : talents) {
            if (p.getId() == id) {
                this.talents.add(p);
                return;
            }
        }
        throw new Exception("Talent with ID " + id + " not found for pokemon " + name);
    }

    public void resolveType(List<Type> types, int index) throws Exception {
        int id = this.typesId.get(index);
        for (Type t : types) {
            if (t.getId() == id) {
                this.types.add(t);
                return;
            }
        }
        throw new Exception("Type with ID " + id + " not found for pokemon " + name);
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setMoves(ArrayList<Move> moves) {
        this.moves = moves;
    }

    public ArrayList<Move> getMoves() {
        return this.moves;
    }

    public void setHp(int hp) {
        this.hp = hp;
        this.currentHp = hp;
    }

    public int getHp() {
        return this.hp;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public int getAttack() {
        return (int) (this.attack * getStatMultiplier(StatType.ATTACK));
    }

    public void setDefense(int defense) {
        this.defense = defense;
    }

    public int getDefense() {
        return (int) (this.defense * getStatMultiplier(StatType.DEFENSE));
    }

    public void setSpecialAttack(int specialAttack) {
        this.specialAttack = specialAttack;
    }

    public int getSpecialAttack() {
        return (int) (this.specialAttack *
                getStatMultiplier(StatType.SPECIAL_ATTACK));
    }

    public void setSpecialDefense(int specialDefense) {
        this.specialDefense = specialDefense;
    }

    public int getSpecialDefense() {
        return (int) (this.specialDefense *
                getStatMultiplier(StatType.SPECIAL_DEFENSE));
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getSpeed() {
        return (int) (this.speed * getStatMultiplier(StatType.SPEED));
    }

    public List<Integer> getMovesId() {
        return movesId;
    }

    public void setMovesId(List<Integer> movesId) {
        this.movesId = movesId;
    }

    public List<Integer> getTypesId() {
        return typesId;
    }

    public void setTypesId(List<Integer> typesId) {
        this.typesId = typesId;
    }

    public List<Integer> getTalentsId() {
        return talentsId;
    }

    public void setTalentsId(List<Integer> talentsId) {
        this.talentsId = talentsId;
    }

    public String getSprite() {
        return sprite;
    }

    public void setSprite(String sprite) {
        this.sprite = sprite;
    }

    public boolean hasStatus() {
        return statusList != null && !statusList.isEmpty();
    }

    public void addStatus(Status status) {
        if (status == null) return;

        // Type-based status immunity
        for (Type t : this.getTypes()) {
            int typeId = t.getId();
            int statusId = status.getId();

            if (statusId == 1 && typeId == 2) return; // Fire immune to Burn
            if (statusId == 2 && (typeId == 4 || typeId == 9)) return; // Electric and Ground immune to Paralysis
            if (statusId == 3 && (typeId == 8 || typeId == 17)) return; // Poison/Steel immune to Poison
            if (statusId == 4 && typeId == 6) return; // Ice immune to Freeze
        }

        if (this.statusList == null) {
            this.statusList = new ArrayList<>();
        }
        this.statusList.add(status);
    }

    public ArrayList<Status> getStatus() {
        return statusList;
    }

    public void setStatus(ArrayList<Status> statusList) {
        this.statusList = statusList;
    }

    public Passive getTalent() {
        return equippedTalent;
    }

    public void setTalent(Passive talent) {
        this.equippedTalent = talent;
    }

    public ArrayList<Passive> getTalents() {
        return talents;
    }

    public void setItem(PokemonItem item) {
        this.equippedItem = item;
    }

    public PokemonItem getItem() {
        return this.equippedItem;
    }

    public ArrayList<Type> getTypes() {
        return types;
    }

    public void setTypes(ArrayList<Type> types) {
        this.types = types;
    }

    public ArrayList<Move> getEquippedMoves() {
        return equippedMoves;
    }

    public void setEquippedMoves(ArrayList<Move> equippedMoves) {
        this.equippedMoves = equippedMoves;
    }

    public void addMove(Move move) {
        this.equippedMoves.add(move);
    }

    public ArrayList<Status> getStatusList() {
        return statusList;
    }

    public void setStatusList(ArrayList<Status> statusList) {
        this.statusList = statusList;
    }

    public void setTalents(ArrayList<Passive> talents) {
        this.talents = talents;
    }

    public PokemonItem getEquippedItem() {
        return equippedItem;
    }

    public void setEquippedItem(PokemonItem equippedItem) {
        this.equippedItem = equippedItem;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public void setCurrentHp(int currentHp) {
        this.currentHp = currentHp;
    }

    public Passive getEquippedTalent() {
        return equippedTalent;
    }

    public void setEquippedTalent(Passive equippedTalent) {
        this.equippedTalent = equippedTalent;
    }

    public List<Effect> getAllActiveEffects() {
        List<Effect> effects = new ArrayList<>();
        if (equippedTalent != null) {
            effects.addAll(equippedTalent.getEffects());
        }
        if (statusList != null) {
            for (Status status : statusList) {
                if (status != null && status.getPassive() != null) {
                    effects.addAll(status.getPassive().getEffects());
                }
            }
        }
        if (equippedItem != null && equippedItem.getPassive() != null) {
            effects.addAll(equippedItem.getPassive().getEffects());
        }
        return effects;
    }

    private double getStatMultiplier(StatType stat) {
        double multiplier = getStageMultiplier(stat);
        for (Effect effect : getAllActiveEffects()) {
            multiplier *= effect.getStatMultiplier(stat);
        }
        return multiplier;
    }

    public void changeStatStage(StatType stat, int delta, List<String> logs) {
        if (stat == StatType.HP)
            return;
        int current = statStages.getOrDefault(stat, 0);
        int next = Math.max(-6, Math.min(6, current + delta));
        statStages.put(stat, next);

        if (current == next) {
            if (delta > 0)
                logs.add("La stat " + stat + " de " + name + " ne peut plus augmenter !");
            else
                logs.add("La stat " + stat + " de " + name + " ne peut plus baisser !");
            return;
        }

        String direction = delta > 0 ? "augmente" : "baisse";
        if (Math.abs(delta) >= 2)
            direction = delta > 0 ? "augmente beaucoup" : "baisse beaucoup";

        logs.add("La stat " + stat + " de " + name + " " + direction + " !");
    }

    private double getStageMultiplier(StatType stat) {
        int stage = statStages.getOrDefault(stat, 0);
        if (stage >= 0) {
            return (2.0 + stage) / 2.0;
        } else {
            return 2.0 / (2.0 - stage);
        }
    }

    public double getTypeMultiplier(Type moveType) throws Exception {
        double multiplier = 1;
        TypeManager typeManager = new TypeManager();
        for (Type enemyType : this.getTypes()) {
            switch (typeManager.typeChecker(moveType, enemyType)) {
                case -1:
                    multiplier *= 0.5;
                    break;
                case 0:
                    return 0;
                case 2:
                    multiplier *= 2;
                    break;
            }
        }
        return multiplier;
    }

    public double attack(Pokemon target, Move move, List<String> logs) {
        for (Effect e : target.getAllActiveEffects()) {
            if (e.isImmune(target, move)) {
                logs.add(target.getName() + " est immunisé à " + move.getName() + " !");
                return 0;
            }
        }

        double powerMult = 1.0;
        List<Effect> activeEffects = getAllActiveEffects();
        if (move.getPassive() != null) {
            activeEffects.addAll(move.getPassive().getEffects());
        }

        for (Effect e : activeEffects) {
            powerMult *= e.getMovePowerMultiplier(this, target, move);
        }

        try {
            double typeMult = target.getTypeMultiplier(move.getType());
            if (typeMult > 1) {
                logs.add("C'est très efficace !");
            } else if (typeMult > 0 && typeMult < 1) {
                logs.add("Ce n'est pas très efficace...");
            } else if (typeMult == 0) {
                logs.add("Ça n'affecte pas " + target.getName() + "...");
                return 0;
            }

            double damage = switch (move.getCategory().getId()) {
                case 1 ->
                    (((double) this.getAttack() / target.getDefense()) * (move.getPower() * powerMult)
                            * typeMult * (0.85 + (Math.random() * 0.16)));
                case 2 ->
                    (((double) this.getSpecialAttack() / target.getSpecialDefense()) * (move.getPower() * powerMult)
                            * typeMult * (0.85 + (Math.random() * 0.16)));
                case 3 -> 0;
                default -> 0;
            };
//            System.out.println("case 1 : ("+this.getAttack()+"/"+target.getDefense()+") * ("+move.getPower()+"*"+powerMult+") *" + typeMult+"* ("+(0.85+(Math.random()*0.16))+") = "+(((double) this.getAttack() / target.getDefense()) * (move.getPower() * powerMult)
//                    * typeMult * (0.85 + (Math.random() * 0.16))));
//            System.out.println("case 2 : ("+this.getSpecialAttack()+"/"+target.getSpecialDefense()+") * ("+move.getPower()+"*"+powerMult+") *" + typeMult+"* ("+(0.85+(Math.random()*0.16))+") = "+(((double) this.getSpecialAttack() / target.getSpecialDefense()) * (move.getPower() * powerMult)
//                    * typeMult * (0.85 + (Math.random() * 0.16))));;

            double damageMult = 1.0;
            for (Effect e : activeEffects) {
                damageMult *= e.getDamageMultiplier(this, target, move);
            }
            for (Effect e : target.getAllActiveEffects()) {
                damageMult *= e.getDamageMultiplier(this, target, move);
            }

            return damage * damageMult;
        } catch (Exception e) {
            System.out.println(e);
        }
        return 0;
    }

    @Override
    public String toString() {
        String typesMessage = new String("");
        for (Type type : types)
            typesMessage += type.getName() + " ";
        String movesMessage = new String("");
        for (Move move : moves)
            movesMessage += move.getName() + " ";
        String talentsMessage = new String("");
        for (Passive talent : talents)
            talentsMessage += talent.getName() + " ";

        return "Pokemon{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", types=" + typesMessage +
                ", moves=" + movesMessage +
                ", hp=" + hp +
                ", currentHp=" + currentHp +
                ", attack=" + attack +
                ", defense=" + defense +
                ", specialAttack=" + specialAttack +
                ", specialDefense=" + specialDefense +
                ", speed=" + speed +
                ", talents=" + talentsMessage +
                '}';
    }
}
