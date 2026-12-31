package software.ulpgc.application;

import software.ulpgc.domain.Pokemon;

import java.util.ArrayList;
import java.util.List;

public class PokemonReportCreator {

    public PokemonReport create(List<Pokemon> pokemons) {
        List<String> names = new ArrayList<>();
        List<String> abilities = new ArrayList<>();
        for (Pokemon pokemon : pokemons) {
            names.add(pokemon.name());
            addNewAbilities(pokemon, abilities);
        }
        return new PokemonReport(names, abilities, pokemons.size());
    }

    private void addNewAbilities(Pokemon pokemon, List<String> abilities) {
        for (String ability : pokemon.abilities()) {
            if (!abilities.contains(ability)) {
                abilities.add(ability);
            }
        }
    }
}
