package com.example.pokefight.managers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.pokefight.models.Move;
import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.StatType;
import com.example.pokefight.models.Team;
import com.example.pokefight.models.effects.Effect;
import com.example.pokefight.models.items.Item;

public class CombatManager {

    private static final Random random = new Random();
    private int turnCount = 0; // Added turnCount field

    /**
     * Executes a single turn of combat where both the player and the enemy choose
     * an action.
     *
     * @param enemyTeam The enemy's team.
     * @return A list of strings representing the combat log for this turn.
     */
    public List<String> executeTurn(Team playerTeam, Move playerMove, 
                                   Team enemyTeam) {
        List<String> logs = new ArrayList<>();
        Pokemon playerPokemon = playerTeam.getActivePokemon();
        Pokemon enemyPokemon = enemyTeam.getActivePokemon();

        if (playerPokemon.getCurrentHp() <= 0) {
            logs.add("\nImpossible : " + playerPokemon.getName() + 
                     " est K.O. et ne peut pas combattre !");
            return logs;
        }

        turnCount++;
        logs.add("\n[Turn " + turnCount + "]");

        triggerTurnStart(playerPokemon, logs);
        if (enemyPokemon.getCurrentHp() > 0) {
            triggerTurnStart(enemyPokemon, logs);
        }

        Move enemyMove = null;
        if (enemyPokemon.getCurrentHp() > 0) {
            enemyMove = getRandomEnemyMove(enemyPokemon, logs);
        }

        boolean playerFirst = determineOrder(playerPokemon, enemyPokemon);
        executeActions(playerTeam, playerMove, enemyTeam, enemyMove, 
                       playerFirst, logs);

        handlePostTurn(playerTeam, enemyTeam, logs);
        return logs;
    }

    private boolean determineOrder(Pokemon p1, Pokemon p2) {
        if (p1.getSpeed() == p2.getSpeed()) {
            return random.nextBoolean();
        }
        return p1.getSpeed() >= p2.getSpeed();
    }

    private void executeActions(Team pTeam, Move pMove, Team eTeam, Move eMove, 
                                boolean pFirst, List<String> logs) {
        Pokemon pPkm = pTeam.getActivePokemon();
        Pokemon ePkm = eTeam.getActivePokemon();
        if (pFirst) {
            resolveAction(pPkm, pMove, ePkm, logs);
            if (ePkm.getCurrentHp() <= 0) {
                checkEnemyAutoSwitch(eTeam, logs);
            } else if (eMove != null) {
                resolveAction(ePkm, eMove, pPkm, logs);
            }
        } else {
            if (ePkm.getCurrentHp() > 0 && eMove != null) {
                resolveAction(ePkm, eMove, pPkm, logs);
            }
            if (pPkm.getCurrentHp() > 0) {
                resolveAction(pPkm, pMove, ePkm, logs);
                checkEnemyAutoSwitch(eTeam, logs);
            }
        }
    }

    private void handlePostTurn(Team pTeam, Team eTeam, List<String> logs) {
        Pokemon pPkm = pTeam.getActivePokemon();
        Pokemon ePkm = eTeam.getActivePokemon();
        if (pPkm.getCurrentHp() > 0) {
            triggerTurnEnd(pPkm, logs);
        }
        ePkm = eTeam.getActivePokemon();
        if (ePkm.getCurrentHp() > 0) {
            triggerTurnEnd(ePkm, logs);
        }
        checkGameEnd(pTeam, eTeam, logs);
    }

    /**
     * Executes a turn where the player switches their active Pokémon.
     */
    public List<String> executeSwitchTurn(Team playerTeam, Pokemon newPokemon, 
                                          Team enemyTeam) {
        List<String> logs = new ArrayList<>();
        if (newPokemon.getCurrentHp() <= 0) {
            logs.add("\nImpossible: " + newPokemon.getName() + 
                     " is fainted and cannot enter the fight!");
            return logs;
        }

        Pokemon active = playerTeam.getActivePokemon();
        boolean mandatorySwitch = active.getCurrentHp() <= 0;
        if (!mandatorySwitch) {
            turnCount++;
            logs.add("\n[Turn " + turnCount + "]");
        }

        logs.add("\n" + active.getName() + " is swapped for " + 
                 newPokemon.getName() + "!");
        playerTeam.setActivePokemon(newPokemon);

        handleSwitchInHooks(newPokemon, enemyTeam.getActivePokemon(), logs);
        if (!mandatorySwitch) {
            handleEnemyMoveAfterSwitch(playerTeam, enemyTeam, logs);
        }

        checkGameEnd(playerTeam, enemyTeam, logs);
        return logs;
    }

    private void handleSwitchInHooks(Pokemon newPkm, Pokemon enemyPkm, 
                                     List<String> logs) {
        triggerSwitchIn(newPkm, enemyPkm, logs);
        if (enemyPkm.getCurrentHp() > 0) {
            triggerSwitchIn(enemyPkm, newPkm, logs);
        }
    }

    private void handleEnemyMoveAfterSwitch(Team pTeam, Team eTeam, 
                                            List<String> logs) {
        Pokemon enemyPokemon = eTeam.getActivePokemon();
        if (enemyPokemon.getCurrentHp() > 0) {
            Move enemyMove = getRandomEnemyMove(enemyPokemon, logs);
            if (enemyMove != null) {
                resolveAction(enemyPokemon, enemyMove, 
                              pTeam.getActivePokemon(), logs);
            }
        }
        if (pTeam.getActivePokemon().getCurrentHp() > 0) {
            triggerTurnEnd(pTeam.getActivePokemon(), logs);
        }
        checkEnemyAutoSwitch(eTeam, logs);
        if (eTeam.getActivePokemon().getCurrentHp() > 0) {
            triggerTurnEnd(eTeam.getActivePokemon(), logs);
        }
    }

    private void checkGameEnd(Team playerTeam, Team enemyTeam, List<String> logs) {
        if (playerTeam.isDefeated()) {
            logs.add("\n\nVOUS AVEZ PERDU ! Tous vos Pokémon sont K.O. !");
        } else if (enemyTeam.isDefeated()) {
            logs.add("\n\nVOUS AVEZ GAGNÉ ! Tous les Pokémon ennemis sont K.O. !");
        }
    }

    /**
     * Executes a turn where the player uses an item.
     */
    public List<String> executeItemTurn(Team playerTeam, Item item, 
                                        Team enemyTeam) {
        List<String> logs = new ArrayList<>();
        Pokemon playerPokemon = playerTeam.getActivePokemon();

        turnCount++;
        logs.add("\n[Tour " + turnCount + "]");

        logs.add(item.getName() + " a été utilisé sur " + playerPokemon.getName() + " !");
        applyItemEffect(playerPokemon, item, logs);

        handleEnemyMoveAfterItem(playerPokemon, enemyTeam, logs);
        checkGameEnd(playerTeam, enemyTeam, logs);

        return logs;
    }

    private void handleEnemyMoveAfterItem(Pokemon playerPkm, Team enemyTeam, 
                                          List<String> logs) {
        Pokemon enemyPokemon = enemyTeam.getActivePokemon();
        if (enemyPokemon.getCurrentHp() > 0) {
            Move enemyMove = getRandomEnemyMove(enemyPokemon, logs);
            if (enemyMove != null) {
                resolveAction(enemyPokemon, enemyMove, playerPkm, logs);
            }
        }
        if (playerPkm.getCurrentHp() > 0) {
            triggerTurnEnd(playerPkm, logs);
        }
        checkEnemyAutoSwitch(enemyTeam, logs);
        if (enemyTeam.getActivePokemon().getCurrentHp() > 0) {
            triggerTurnEnd(enemyTeam.getActivePokemon(), logs);
        }
    }

    private Move getRandomEnemyMove(Pokemon enemyPokemon, List<String> logs) {
        if (enemyPokemon.getCurrentHp() <= 0) {
            return null;
        }
        List<Move> enemyMoves = enemyPokemon.getEquippedMoves();
        if (enemyMoves == null || enemyMoves.isEmpty()) {
            logs.add(enemyPokemon.getName() + " n'a aucune attaque !");
            return null;
        }
        return enemyMoves.get(random.nextInt(enemyMoves.size()));
    }

    private void applyItemEffect(Pokemon pokemon, Item item, 
                                 List<String> logs) {
        int pId = item.getPassiveId();
        if (pId >= 13 && pId <= 16) {
            handleHealingItem(pokemon, pId, logs);
        } else if (pId == 17) {
            handleReviveItem(pokemon, logs);
        } else if (pId == 18) {
            handleCureStatusItem(pokemon, logs);
        } else if (pId >= 32 && pId <= 36) {
            handleStatBoostItem(pokemon, pId, logs);
        } else if (pId == 38){
            handleDropItem(pokemon, logs);
        } else {
            logs.add("L'objet n'a pas d'effet.");
        }
    }

    private void handleDropItem(Pokemon pokemon, List<String> logs){
        logs.add(pokemon.getName() + " a laché " + pokemon.getItem().getName() + " !");
        pokemon.setItem(null);
    }

    private void handleHealingItem(Pokemon pokemon, int pId, List<String> logs) {
        switch (pId) {
            case 13 -> heal(pokemon, 20, logs);
            case 14 -> heal(pokemon, 50, logs);
            case 15 -> heal(pokemon, 200, logs);
            case 16 -> heal(pokemon, pokemon.getHp(), logs);
        }
    }

    private void handleReviveItem(Pokemon p, List<String> logs) {
        if (p.getCurrentHp() <= 0) {
            p.setCurrentHp(p.getHp() / 2);
            logs.add(p.getName() + " a été réanimé avec 50% PV!");
        } else {
            logs.add("Ça n'a pas eu d'effet.");
        }
    }

    private void handleCureStatusItem(Pokemon p, List<String> logs) {
        if (p.getStatusList() != null && !p.getStatusList().isEmpty()) {
            p.getStatusList().clear();
            logs.add(p.getName() + " a été soigné de tous les statuts !");
        } else {
            logs.add(p.getName() + " n'a aucun statut à soigner.");
        }
    }

    private void handleStatBoostItem(Pokemon p, int pId, List<String> logs) {
        switch (pId) {
            case 32 -> p.changeStatStage(StatType.ATTACK, 1, logs);
            case 33 -> p.changeStatStage(StatType.DEFENSE, 1, logs);
            case 34 -> p.changeStatStage(StatType.SPECIAL_ATTACK, 1, logs);
            case 35 -> p.changeStatStage(StatType.SPECIAL_DEFENSE, 1, logs);
            case 36 -> p.changeStatStage(StatType.SPEED, 1, logs);
        }
    }

    private void heal(Pokemon pokemon, int amount, List<String> logs) {
        if (pokemon.getCurrentHp() <= 0) {
            logs.add("\nLa cible n'est plus en capacité de se battre, impossible de la soigner.");
            return;
        }
        int oldHp = pokemon.getCurrentHp();
        int newHp = Math.min(pokemon.getHp(), oldHp + amount);
        pokemon.setCurrentHp(newHp);
        logs.add(pokemon.getName() + " a récupéré " + (newHp - oldHp) + " PV !");
    }

    private void resolveAction(Pokemon attacker, Move move, Pokemon target, 
                               List<String> logs) {
        if (move == null || attacker.getCurrentHp() <= 0)
            return;

        triggerBeforeMove(attacker, target, move, logs);

        if (!checkCanAttack(attacker, move, logs)) {
            return;
        }

        logs.add(attacker.getName() + " utilise " + move.getName() + " !");
        int damage = calculateDamage(attacker, target, move, logs);
        applyDamage(target, damage, logs);

        if (target.getCurrentHp() > 0) {
            triggerAfterMove(attacker, target, move, logs);
        }
    }

    private boolean checkCanAttack(Pokemon attacker, Move move, 
                                   List<String> logs) {
        for (Effect e : attacker.getAllActiveEffects()) {
            if (!e.canAttack(attacker, move, logs)) {
                return false;
            }
        }
        return true;
    }

    private int calculateDamage(Pokemon attacker, Pokemon target, Move move, 
                                List<String> logs) {
        int damage = (int) attacker.attack(target, move, logs);
        for (Effect e : target.getAllActiveEffects()) {
            damage = e.onDamaged(target, damage, logs);
        }
        return damage;
    }

    private void applyDamage(Pokemon target, int damage, List<String> logs) {
        int newHp = Math.max(0, target.getCurrentHp() - damage);
        target.setCurrentHp(newHp);
        logs.add("Ça inflige " + damage + " dégâts à " + target.getName() + ".");
        if (target.getCurrentHp() <= 0) {
            logs.add(target.getName() + " est K.O. !");
        }
    }

    private void triggerSwitchIn(Pokemon self, Pokemon opponent, List<String> logs) {
        if (self.getCurrentHp() <= 0)
            return;
        List<Effect> effects = new ArrayList<>(self.getAllActiveEffects());
        for (Effect e : effects) {
            e.onSwitchIn(self, opponent, logs);
        }
    }

    private void triggerTurnStart(Pokemon p, List<String> logs) {
        if (p.getCurrentHp() <= 0)
            return;
        for (Effect e : p.getAllActiveEffects()) {
            e.onTurnStart(p, logs);
        }
    }

    private void triggerTurnEnd(Pokemon p, List<String> logs) {
        if (p.getCurrentHp() <= 0)
            return;
        for (Effect e : p.getAllActiveEffects()) {
            e.onTurnEnd(p, logs);
        }
    }

    private void checkEnemyAutoSwitch(Team enemyTeam, List<String> logs) {
        Pokemon active = enemyTeam.getActivePokemon();
        if (active.getCurrentHp() <= 0) {
            for (Pokemon p : enemyTeam.getPokemons()) {
                if (p.getCurrentHp() > 0) {
                    enemyTeam.setActivePokemon(p);
                    logs.add("\nEnemy sends out " + p.getName() + "!");
                    triggerSwitchIn(p, null, logs);
                    return;
                }
            }
        }
    }

    private void triggerBeforeMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (user.getCurrentHp() <= 0)
            return;
        List<Effect> effects = new ArrayList<>(user.getAllActiveEffects());
        if (move.getPassive() != null) {
            effects.addAll(move.getPassive().getEffects());
        }
        for (Effect e : effects) {
            e.onBeforeMove(user, target, move, logs);
        }
    }

    private void triggerAfterMove(Pokemon user, Pokemon target, Move move, List<String> logs) {
        if (user.getCurrentHp() <= 0)
            return;

        List<Effect> userEffects = new ArrayList<>(user.getAllActiveEffects());
        if (move.getPassive() != null) {
            userEffects.addAll(move.getPassive().getEffects());
        }
        for (Effect e : userEffects) {
            e.onAfterMove(user, target, move, logs);
        }

        if (target != null && target.getCurrentHp() > 0) {
            for (Effect e : target.getAllActiveEffects()) {
                e.onAfterMove(user, target, move, logs);
            }
        }
    }
}
