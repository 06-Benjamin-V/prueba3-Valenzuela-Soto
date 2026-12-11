package cl.ufro.isoft.rickmorty;

import cl.ufro.isoft.rickmorty.client.RickMortyClient;
import cl.ufro.isoft.rickmorty.controller.CharacterController;
import cl.ufro.isoft.rickmorty.exception.ApiExceptionHandler;
import cl.ufro.isoft.rickmorty.service.MultiverseService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LostCharactersApiTest {
    private HttpServer upstream;
    private MockMvc api;
    private final Map<String, Object> responses = new ConcurrentHashMap<>();
    private final Set<String> requestedPaths = ConcurrentHashMap.newKeySet();
    private final JsonMapper json = JsonMapper.builder().build();

    @BeforeEach
    void setup() throws Exception {
        upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        upstream.createContext("/api", exchange -> {
            var path = exchange.getRequestURI().toString();
            requestedPaths.add(path);
            var value = responses.get(path);
            int status = value == null ? 404 : 200;
            byte[] body = json.writeValueAsString(status == 200 ? value : Map.of("error", "upstream error"))
                .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            try (var out = exchange.getResponseBody()) { out.write(body); }
        });
        upstream.start();
        var client = new RickMortyClient("http://127.0.0.1:" + upstream.getAddress().getPort() + "/api", 60);
        var service = new MultiverseService(client);
        api = MockMvcBuilders.standaloneSetup(new CharacterController(service)).setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @AfterEach
    void stop() { upstream.stop(0); }

    private Map<String, Object> character(int id, String species, String status, int episodes) {
        return Map.of("id", id, "name", "Character " + id, "species", species, "status", status,
            "gender", "unknown", "location", Map.of("name", "Citadel of Ricks"),
            "episode", Collections.nCopies(episodes, "https://rickandmortyapi.com/api/episode/1"));
    }

    // Checks the ID range, lost character filters, and response fields.
    @Test
    void returnsLostCharacters() throws Exception {
        String first = batchPath(1, 50);
        String second = batchPath(51, 100);
        responses.put(first, List.of(character(13, "Alien", "unknown", 1), character(14, "Alien", "Alive", 2),
            character(15, "Human", "unknown", 2)));
        responses.put(second, List.of(character(100, "Alien", "unknown", 5)));
        api.perform(get("/characters/lost")).andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].id").value(13)).andExpect(jsonPath("$[0].nombre").value("Character 13"))
            .andExpect(jsonPath("$[0].genero").value("unknown"))
            .andExpect(jsonPath("$[0].ubicacion_actual").value("Citadel of Ricks"))
            .andExpect(jsonPath("$[0].episodios").value(1))
            .andExpect(jsonPath("$[1].id").value(100))
            .andExpect(jsonPath("$[1].episodios").value(5));
        assertThat(requestedPaths).containsExactlyInAnyOrder(first, second);
    }

    // Returns an empty list when no characters match both conditions.
    @Test
    void returnsEmptyList() throws Exception {
        responses.put(batchPath(1, 50), List.of(character(1, "Human", "unknown", 1)));
        responses.put(batchPath(51, 100), List.of(character(51, "Alien", "Alive", 1)));
        api.perform(get("/characters/lost")).andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    private String batchPath(int start, int end) {
        return "/api/character/" + String.join(",", IntStream.rangeClosed(start, end)
            .mapToObj(String::valueOf).toList());
    }
}
