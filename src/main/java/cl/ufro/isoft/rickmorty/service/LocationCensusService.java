package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyClient;
import cl.ufro.isoft.rickmorty.exception.ApiException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class LocationCensusService {
    private final RickMortyClient client;

    public LocationCensusService(RickMortyClient client) {
        this.client = client;
    }

    public Map<String, Object> census(int id) {
        Map<String, Object> location;
        try {
            if (id < 1) {
                throw new ApiException(404, "Ubicación '" + id + "' no encontrada");
            }
            location = client.location(id);
        } catch (ApiException error) {
            if (error.status() == 404) {
                throw new ApiException(404, "Ubicación '" + id + "' no encontrada");
            }
            throw error;
        }

        List<Integer> residentIds = ((List<?>) location.get("residents")).stream()
            .map(value -> {
                String url = value.toString();
                return Integer.valueOf(url.substring(url.lastIndexOf('/') + 1));
            })
            .toList();

        var residents = client.characters(residentIds);
        var states = new LinkedHashMap<String, Integer>();
        states.put("Alive", 0);
        states.put("Dead", 0);
        states.put("unknown", 0);
        for (var resident : residents) {
            String status = (String) resident.get("status");
            states.computeIfPresent(status, (key, count) -> count + 1);
        }

        return Map.of(
            "id", location.get("id"),
            "nombre", location.get("name"),
            "tipo", location.get("type"),
            "dimension", location.get("dimension"),
            "total_residentes", residents.size(),
            "estado_residentes", states
        );
    }
}
