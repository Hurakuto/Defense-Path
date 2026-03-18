package com.example.pokefight.models;

import com.example.pokefight.managers.MoveManager;
import com.example.pokefight.managers.PassiveManager;
import com.example.pokefight.managers.PokemonItemManager;
import com.example.pokefight.managers.PokemonManager;
import com.example.pokefight.models.items.PokemonItem;

import java.util.ArrayList;
import java.util.List;

public class Team {
    private ArrayList<Pokemon> pokemons = new ArrayList<>();
    private Pokemon activePokemon;

    public Team() {
    }

    public Team(ArrayList<Pokemon> pokemons) {
        this.pokemons = pokemons;
    }

    public Pokemon getActivePokemon() {
        return activePokemon;
    }

    public void setActivePokemon(Pokemon activePokemon) {
        this.activePokemon = activePokemon;
    }

    public ArrayList<Pokemon> getPokemons() {
        return pokemons;
    }

    public void setPokemons(ArrayList<Pokemon> pokemons) {
        this.pokemons = pokemons;
    }

    public void addPokemon(Pokemon pokemon) {
        this.pokemons.add(pokemon);
    }

    public void removePokemon(Pokemon pokemon) {
        this.pokemons.remove(pokemon);
    }

    public boolean isTeamFull() {
        return this.pokemons.size() == 6;
    }

    public void getRandomTeam() throws Exception {
        PokemonManager pokemonManager = new PokemonManager();
        PassiveManager passiveManager = new PassiveManager();
        PokemonItemManager pokemonItemManager = new PokemonItemManager();

        List<Pokemon> allPokemons = PokemonManager.getPokemons();

        for (int i = 0; i < 6; i++) {
            int randomPIdx = (int) (Math.random() * allPokemons.size());
            Pokemon basePokemon = allPokemons.get(randomPIdx);

            Pokemon pokemon = new Pokemon(
                    basePokemon.getId(), basePokemon.getName(), basePokemon.getTypesId(),
                    basePokemon.getTalentsId(), basePokemon.getMovesId(),
                    basePokemon.getHp(), basePokemon.getAttack(), basePokemon.getDefense(),
                    basePokemon.getSpecialAttack(), basePokemon.getSpecialDefense(), basePokemon.getSpeed());
            pokemon.setSprite(basePokemon.getSprite());
            pokemon.setTypes(basePokemon.getTypes());
            pokemon.setMoves(basePokemon.getMoves());
            pokemon.setTalents(basePokemon.getTalents());

            this.pokemons.add(pokemon);

            ArrayList<Move> legalMoves = pokemon.getMoves();
            if (!legalMoves.isEmpty()) {
                ArrayList<Move> pickedMoves = new ArrayList<>();
                int movesToPick = Math.min(4, legalMoves.size());
                ArrayList<Move> pool = new ArrayList<>(legalMoves);
                for (int j = 0; j < movesToPick; j++) {
                    int idx = (int) (Math.random() * pool.size());
                    pokemon.addMove(pool.remove(idx));
                }
            }

            ArrayList<Passive> legalTalents = pokemon.getTalents();
            if (!legalTalents.isEmpty()) {
                int randomT = (int) (Math.random() * legalTalents.size());
                pokemon.setTalent(legalTalents.get(randomT));
            }

            List<PokemonItem> itemList = pokemonItemManager.getPokemonItems();
            if (!itemList.isEmpty()) {
                int randomI = (int) (Math.random() * itemList.size());
                pokemon.setItem(itemList.get(randomI));
            }
        }
    }

    public boolean isDefeated() {
        for (Pokemon p : pokemons) {
            if (p.getCurrentHp() > 0) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        String message = new String("");
        for (Pokemon pokemon : pokemons)
            message += pokemon + " ";
        System.out.println("Team{" +
                "pokemons=" + message +
                '}');
        return message;
    }
}
