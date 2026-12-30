package software.ulpgc.application;

import software.ulpgc.domain.Pokemon;

import java.util.ArrayList;
import java.util.List;

public class PokemonReportCreator {

    public PokemonReport create(List<Pokemon> pokemons) {
        List<String> names = new ArrayList<>();
        List<String> types = new ArrayList<>();
        for (Pokemon pokemon : pokemons) {
            names.add(pokemon.name());
            addNewTypes(pokemon, types);
        }
        return new PokemonReport(names, types, pokemons.size());
    }

    private void addNewTypes(Pokemon pokemon, List<String> types) {
        for (String type : pokemon.types()) {
            if (!types.contains(type)) {
                types.add(type);
            }
        }
    }
}
