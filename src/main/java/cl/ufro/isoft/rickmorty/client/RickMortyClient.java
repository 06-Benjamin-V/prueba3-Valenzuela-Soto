package cl.ufro.isoft.rickmorty.client;

import cl.ufro.isoft.rickmorty.exception.ApiException;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Component
public class RickMortyClient {
    private static final ParameterizedTypeReference<Map<String, Object>> OBJECT = new ParameterizedTypeReference<>() {
    };
    private static final ParameterizedTypeReference<List<Map<String, Object>>> ARRAY = new ParameterizedTypeReference<>() {
    };
    private final RestClient http;
    private final String baseUrl;
    private final long ttl;
    private final Map<String, Entry> cache = new LinkedHashMap<>(32, .75f, true);

    private record Entry(Object value, long expires) {
    }

    public RickMortyClient(@Value("${rickmorty.base-url:https://rickandmortyapi.com/api}") String baseUrl,
            @Value("${rickmorty.cache-seconds:60}") long cacheSeconds) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(15));
        http = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
        this.baseUrl = baseUrl.replaceAll("/+$", "");
        ttl = Duration.ofSeconds(cacheSeconds).toNanos();
    }

    @SuppressWarnings("unchecked")
    private synchronized <T> T get(String path, ParameterizedTypeReference<T> type) {
        var existing = cache.get(path);
        if (existing != null && System.nanoTime() < existing.expires())
            return (T) existing.value();
        cache.remove(path);
        try {
            T body = http.get().uri(java.net.URI.create(baseUrl + path)).retrieve().body(type);
            if (body == null)
                throw new ApiException(502, "La API externa devolvió una respuesta vacía");
            cache.entrySet().removeIf(e -> System.nanoTime() >= e.getValue().expires());
            if (cache.size() >= 256)
                cache.remove(cache.keySet().iterator().next());
            cache.put(path, new Entry(body, System.nanoTime() + ttl));
            return body;
        } catch (HttpClientErrorException.NotFound e) {
            throw new ApiException(404, "Recurso externo no encontrado");
        } catch (RestClientException e) {
            throw new ApiException(502, "No fue posible consultar la Rick and Morty API");
        }
    }

    public Map<String, Object> location(int id) {
        return get("/location/" + id, OBJECT);
    }

    public List<Map<String, Object>> characters(List<Integer> ids) {
        var unique = ids.stream().distinct().toList();
        var result = new ArrayList<Map<String, Object>>();
        for (int start = 0; start < unique.size(); start += 50) {
            var batch = unique.subList(start, Math.min(start + 50, unique.size()));
            var path = "/character/" + batch.stream().map(String::valueOf).collect(Collectors.joining(","));
            if (batch.size() == 1)
                result.add(get(path, OBJECT));
            else
                result.addAll(get(path, ARRAY));
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> object(Object value) {
        return (Map<String, Object>) value;
    }

    public static int id(Map<String, Object> item) {
        return ((Number) item.get("id")).intValue();
    }

    public static int count(Object value) {
        return ((List<?>) value).size();
    }
}
