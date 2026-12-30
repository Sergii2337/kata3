package software.ulpgc;

import software.ulpgc.application.PokemonReport;
import software.ulpgc.application.PokemonReportCreator;
import software.ulpgc.application.PokemonService;
import software.ulpgc.application.ReportWriter;
import software.ulpgc.domain.Pokemon;
import software.ulpgc.infrastructure.GsonPokemonParser;
import software.ulpgc.infrastructure.GsonReportWriter;
import software.ulpgc.infrastructure.HttpPokemonService;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final String BASE_URL = "https://pokeapi.co/api/v2";
    private static final String UNAVAILABLE_URL = "http://localhost:9999";
    private static final Path REPORT_PATH = Path.of("report.json");
    private static final Path EXAMPLE_REPORT_PATH = Path.of("example_report.json");
    private static final String EXPECTED_REPORT = "/expected_report.json";
    private static final int SNORLAX = 143;
    private static final int GENGAR = 94;
    private static final int NONEXISTENT = 99999;

    static void main(String[] args) {
        PokemonService service = serviceAt(BASE_URL);
        PokemonService unavailable = serviceAt(UNAVAILABLE_URL);
        // Simulates a service that answers with JSON that is not a Pokémon
        PokemonService wrongFormat = id -> new GsonPokemonParser().parse("{}");
        // Answers with the JSON files in resources, without using the network
        PokemonService example = id -> new GsonPokemonParser().parse(readResource("/example_" + id + ".json"));

        System.out.println("--- Pokémon with one type ---");
        show(service, SNORLAX);

        System.out.println("--- Pokémon with two types ---");
        show(service, GENGAR);

        System.out.println("--- Nonexistent Pokémon ---");
        show(service, NONEXISTENT);

        System.out.println("--- Response with another format ---");
        show(wrongFormat, SNORLAX);

        System.out.println("--- Service unavailable ---");
        show(unavailable, SNORLAX);

        System.out.println("--- Report from known responses ---");
        saveReport(example, EXAMPLE_REPORT_PATH);

        System.out.println("--- Report from the service ---");
        saveReport(service, REPORT_PATH);
    }

    private static PokemonService serviceAt(String url) {
        return new HttpPokemonService(new GsonPokemonParser(), url);
    }

    private static void show(PokemonService service, int id) {
        try {
            System.out.println(format(service.findById(id)));
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void saveReport(PokemonService service, Path destination) {
        try {
            List<Pokemon> pokemons = List.of(service.findById(SNORLAX), service.findById(GENGAR));
            PokemonReport report = new PokemonReportCreator().create(pokemons);
            ReportWriter writer = new GsonReportWriter(destination);
            writer.write(report);
            checkReport(destination);
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void checkReport(Path destination) {
        String saved = readFile(destination);
        System.out.println(destination + ": " + saved);
        if (saved.equals(readResource(EXPECTED_REPORT).strip())) {
            System.out.println("OK: matches the expected report");
        } else {
            System.out.println("ERROR: does not match the expected report");
        }
    }

    private static String readFile(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + path, e);
        }
    }

    private static String readResource(String name) {
        try (InputStream input = Main.class.getResourceAsStream(name)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + name, e);
        }
    }

    // Height is already in centimeters; weight is in hectograms, as the API returns it
    private static String format(Pokemon pokemon) {
        return "Name: " + pokemon.name() + "\n"
                + "Pokédex ID: " + pokemon.pokedexId() + "\n"
                + "Types: " + String.join(", ", pokemon.types()) + "\n"
                + "Abilities: " + String.join(", ", pokemon.abilities()) + "\n"
                + "Height: " + pokemon.height() + " cm\n"
                + "Weight: " + pokemon.weight() / 10.0 + " kg";
    }
}
