package cl.ufro.isoft.rickmorty.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import cl.ufro.isoft.rickmorty.client.RickAndMortyClient;
import cl.ufro.isoft.rickmorty.dto.EpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ApiException;

@Service
public class EpisodeService {

	private static final List<String> VALID_SEASONS = List.of("1", "2", "3", "4", "5");

	private final RickAndMortyClient client;

	private final Map<String, List<EpisodeResponse>> cache = new ConcurrentHashMap<>();

	public EpisodeService(RickAndMortyClient client) {
		this.client = client;
	}

	public List<EpisodeResponse> getEpisodesBySeason(String season) {
		if (!VALID_SEASONS.contains(season)) {
			throw new ApiException(404, "Temporada '" + season + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");
		}
		return cache.computeIfAbsent(season, key -> client.getEpisodesBySeason("S0" + key).stream()
				.map(episode -> new EpisodeResponse(
						episode.episode(),
						episode.name(),
						episode.airDate(),
						episode.characters().size()))
				.toList());
	}
}
