package software.ulpgc.infrastructure;

import com.google.gson.Gson;
import software.ulpgc.domain.Pokemon;
import software.ulpgc.infrastructure.dto.AbilitySlotDto;
import software.ulpgc.infrastructure.dto.PokemonDto;
import software.ulpgc.infrastructure.dto.TypeSlotDto;

import java.util.ArrayList;
import java.util.List;

public class GsonPokemonParser {

    private static final int CM_IN_DECIMETER = 10;

    public Pokemon parse(String json) {
        try {
            PokemonDto dto = new Gson().fromJson(json, PokemonDto.class);
            List<String> types = new ArrayList<>();
            for(TypeSlotDto slot: dto.types()){
                types.add(slot.type().name());
            }
            List<String> abilities = new ArrayList<>();
            for(AbilitySlotDto slot: dto.abilities()){
                abilities.add(slot.ability().name());
            }
            return new Pokemon(dto.name(), dto.id(),types, abilities, dto.height()*CM_IN_DECIMETER, dto.weight());
        } catch (RuntimeException e) {
            throw new RuntimeException("The service response does not have the expected format", e);
        }
    }
}
