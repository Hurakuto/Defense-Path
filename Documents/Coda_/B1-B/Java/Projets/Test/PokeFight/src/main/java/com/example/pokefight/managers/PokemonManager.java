package com.example.pokefight.managers;

import com.example.pokefight.Main;
import com.example.pokefight.models.Move;
import com.example.pokefight.models.Passive;
import com.example.pokefight.models.Pokemon;
import com.example.pokefight.models.Type;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class PokemonManager {
    private static List<Pokemon> pokemons;

    public PokemonManager() throws Exception {
        getPokemons();
    }

    public static List<Pokemon> getPokemons() throws Exception {
        if (pokemons == null) {
            loadPokemonsDB();
        }
        return pokemons;
    }

    private static void loadPokemonsDB() throws Exception {
        try {
            ObjectMapper mapper = new ObjectMapper();
            pokemons = mapper.readValue(
                    Main.class.getResourceAsStream("/data/pokemons.json"),
                    new TypeReference<List<Pokemon>>() {
                    });
            resolveAllDependencies();
        } catch (Exception e) {
            String msg = "Erreur lors du chargement des pokémons : ";
            System.err.println(msg + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void resolveAllDependencies() throws Exception {
        List<Move> allMoves = MoveManager.getMoves();
        List<Type> allTypes = TypeManager.getTypes();
        List<Passive> allTalents = PassiveManager.getTalents();

        for (Pokemon p : pokemons) {
            resolvePokemonDependencies(p, allMoves, allTypes, allTalents);
        }
    }

    private static void resolvePokemonDependencies(Pokemon p, List<Move> moves,
                                                   List<Type> types,
                                                   List<Passive> talents)
            throws Exception {
        for (int j = 0; j < p.getMovesId().size(); j++) {
            p.resolveMove(moves, j);
        }
        for (int i = 0; i < p.getTypesId().size(); i++) {
            p.resolveType(types, i);
        }
        if (p.getTalentsId() != null) {
            for (int k = 0; k < p.getTalentsId().size(); k++) {
                p.resolveTalent(talents, k);
            }
        }
    }

    public static Pokemon getPokemonById(int id) throws Exception {
        for (Pokemon pokemon : getPokemons()) {
            if (id == pokemon.getId()) {
                return pokemon;
            }
        }
        return null;
    }

    public static void setPokemons(List<Pokemon> pokemons) {
        PokemonManager.pokemons = pokemons;
    }


    public List<Pokemon> getSortedPokemons() throws Exception {
        List<Pokemon> sortedList = new ArrayList<>(getPokemons());
        Collections.sort(sortedList, Comparator.comparing(Pokemon::getName));
        return sortedList;
    }

    @Override
    public String toString() {
        System.out.println("Pokemons chargés :");

        String message = new String("");
        try {
            for (Pokemon pokemon : getPokemons()) {
                message += pokemon.toString() + "\n";
            }
        } catch (Exception e) {
            message = "Erreur lors du toString : " + e.getMessage();
        }

        return message;
    }
}
