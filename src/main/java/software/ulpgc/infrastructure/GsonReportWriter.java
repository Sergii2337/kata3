package software.ulpgc.infrastructure;

import com.google.gson.Gson;
import software.ulpgc.application.PokemonReport;
import software.ulpgc.application.ReportWriter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class GsonReportWriter implements ReportWriter {

    private final Path destination;

    public GsonReportWriter(Path destination) {
        this.destination = destination;
    }

    @Override
    public void write(PokemonReport report) {
        try {
            Files.writeString(destination, new Gson().toJson(report), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write the report in " + destination, e);
        }
    }
}
