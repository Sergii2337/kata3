package software.ulpgc.infrastructure.dto;

import java.util.List;

public record PokemonDto(String name, int id, List<TypeSlotDto> types, List<AbilitySlotDto> abilities, int height, int weight) {
}
