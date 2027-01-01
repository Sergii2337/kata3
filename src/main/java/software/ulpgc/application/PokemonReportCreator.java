package software.ulpgc.application;

import software.ulpgc.domain.Pokemon;

import java.util.ArrayList;
import java.util.List;

public class PokemonReportCreator {

    public PokemonReport create(List<Pokemon> pokemons) {
        List<String> names = new ArrayList<>();
        List<Integer> heights = new ArrayList<>();
        for (Pokemon pokemon : pokemons) {
            names.add(pokemon.name());
            heights.add(pokemon.height());
        }
        return new PokemonReport(names, heights, pokemons.size());
    }
}
