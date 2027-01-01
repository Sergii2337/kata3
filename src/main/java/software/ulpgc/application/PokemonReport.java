package software.ulpgc.application;

import java.util.List;

public record PokemonReport(List<String> names, List<Integer> heights, int total) {
}
