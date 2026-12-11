package cl.ufro.isoft.rickmorty;

import cl.ufro.isoft.rickmorty.client.RickMortyClient;
import cl.ufro.isoft.rickmorty.controller.LocationController;
import cl.ufro.isoft.rickmorty.exception.ApiExceptionHandler;
import cl.ufro.isoft.rickmorty.service.LocationCensusService;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.json.JsonMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LocationCensusApiTest {
    private HttpServer upstream;
    private MockMvc api;
    private final Map<String, Object> responses = new ConcurrentHashMap<>();
    private final JsonMapper json = JsonMapper.builder().build();

    @BeforeEach
    void setup() throws Exception {
        upstream = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        upstream.createContext("/api", exchange -> {
            Object value = responses.get(exchange.getRequestURI().toString());
            int status = value == null ? 404 : 200;
            byte[] body = json.writeValueAsString(value == null ? Map.of("error", "Not found") : value)
                .getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, body.length);
            try (var output = exchange.getResponseBody()) {
                output.write(body);
            }
        });
        upstream.start();

        var client = new RickMortyClient("http://127.0.0.1:" + upstream.getAddress().getPort() + "/api", 0);
        var service = new LocationCensusService(client);
        api = MockMvcBuilders.standaloneSetup(new LocationController(service))
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
    }

    @AfterEach
    void stop() {
        upstream.stop(0);
    }

    // Checks location details, total residents, and all three status counts.
    @Test
    void returnsCensus() throws Exception {
        responses.put("/api/location/1", Map.of(
            "id", 1,
            "name", "Earth (C-137)",
            "type", "Planet",
            "dimension", "Dimension C-137",
            "residents", List.of(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2",
                "https://rickandmortyapi.com/api/character/3"
            )
        ));
        responses.put("/api/character/1,2,3", List.of(
            Map.of("id", 1, "status", "Alive"),
            Map.of("id", 2, "status", "Dead"),
            Map.of("id", 3, "status", "unknown")
        ));

        api.perform(get("/locations/1/census"))
            .andExpect(status().isOk())
            .andExpect(content().json("""
                {
                  "id": 1,
                  "nombre": "Earth (C-137)",
                  "tipo": "Planet",
                  "dimension": "Dimension C-137",
                  "total_residentes": 3,
                  "estado_residentes": {"Alive": 1, "Dead": 1, "unknown": 1}
                }
                """));
    }

    // Returns 404 with the required message when the location does not exist.
    @Test
    void returnsNotFound() throws Exception {
        api.perform(get("/locations/999/census"))
            .andExpect(status().isNotFound())
            .andExpect(content().json("""
                {"error": "Ubicación '999' no encontrada"}
                """));
    }
}
