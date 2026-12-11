package cl.ufro.isoft.rickmorty.service;

import static cl.ufro.isoft.rickmorty.client.RickMortyClient.count;
import static cl.ufro.isoft.rickmorty.client.RickMortyClient.id;
import static cl.ufro.isoft.rickmorty.client.RickMortyClient.object;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import cl.ufro.isoft.rickmorty.client.RickMortyClient;

@Service 
public class MultiverseService {
    private final RickMortyClient client;

    public MultiverseService(RickMortyClient client) {
        this.client = client;
    }

    public List<Map<String, Object>> lost() {
        return client.characters(IntStream.rangeClosed(1, 100).boxed().toList()).stream()
                .filter(c -> "unknown".equals(c.get("status")) && "Alien".equals(c.get("species")))
                .sorted(Comparator.comparingInt(RickMortyClient::id))
                .map(c -> Map.<String, Object>of("id", id(c), "nombre", c.get("name"), "genero", c.get("gender"),
                        "ubicacion_actual", object(c.get("location")).get("name"), "episodios",
                        count(c.get("episode"))))
                .toList();
    }
}
