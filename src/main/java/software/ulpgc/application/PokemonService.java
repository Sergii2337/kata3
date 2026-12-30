package software.ulpgc.application;

import software.ulpgc.domain.Pokemon;

public interface PokemonService {
    Pokemon findById(int id);
}
