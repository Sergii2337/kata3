package software.ulpgc.infrastructure;

import com.google.gson.Gson;
import software.ulpgc.domain.Pokemon;
import software.ulpgc.infrastructure.dto.AbilitySlotDto;
import software.ulpgc.infrastructure.dto.PokemonDto;
import software.ulpgc.infrastructure.dto.TypeSlotDto;

import java.util.ArrayList;
import java.util.List;

public class GsonPokemonParser {

    private static final int CM_PER_DECIMETER = 10;

    public Pokemon parse(String json) {
        try {
            Gson gson = new Gson();
            PokemonDto dto = gson.fromJson(json, PokemonDto.class);
            List<String> typesPokemon = new ArrayList<>();
            for(TypeSlotDto slot : dto.types()) {
                typesPokemon.add(slot.type().name());
            }
            List<String> abilitiesPokemon = new ArrayList<>();
            for(AbilitySlotDto slot : dto.abilities()) {
                abilitiesPokemon.add(slot.ability().name());
            }
            int heightInCm = dto.height() * CM_PER_DECIMETER;
            return new Pokemon(dto.name(), dto.id(), typesPokemon, abilitiesPokemon, heightInCm, dto.weight());
        } catch (RuntimeException e) {
            throw new RuntimeException("The service response does not have the expected format", e);
        }
    }
}
