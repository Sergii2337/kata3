package software.ulpgc.infrastructure;

import software.ulpgc.application.PokemonService;
import software.ulpgc.domain.Pokemon;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

public class HttpPokemonService implements PokemonService {

    private static final int OK = 200;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private final GsonPokemonParser parser;
    private final String url;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    public HttpPokemonService(GsonPokemonParser parser, String url) {
        this.parser = parser;
        this.url = url;
    }

    @Override
    public Pokemon findById(int id) {
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url + "/pokemon/" + id)).timeout(TIMEOUT).GET().build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != OK) {
                throw new RuntimeException("The service responded with code " + response.statusCode());
            }
            return parser.parse(response.body());
        } catch (HttpTimeoutException e) {
            throw new RuntimeException("The service took too long to respond", e);
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Could not connect to the service", e);
        }
    }
}
