package software.ulpgc.domain;

import java.util.List;

public record Pokemon(String name, int pokedexId, List<String> types, List<String> abilities, int height, int weight) {
}
