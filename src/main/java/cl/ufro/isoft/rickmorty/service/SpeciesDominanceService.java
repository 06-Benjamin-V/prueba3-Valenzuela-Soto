package cl.ufro.isoft.rickmorty.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.ufro.isoft.rickmorty.client.RickAndMortyClient;
import cl.ufro.isoft.rickmorty.dto.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse.PersonajeMasFrecuente;

@Service
public class SpeciesDominanceService {

	private static final int MAX_CACHE_SIZE = 20;

	private final RickAndMortyClient client;

	private final Map<String, SpeciesDominanceResponse> cache = Collections.synchronizedMap(
			new LinkedHashMap<>(16, 0.75f, true) {
				@Override
				protected boolean removeEldestEntry(Map.Entry<String, SpeciesDominanceResponse> eldest) {
					return size() > MAX_CACHE_SIZE;
				}
			});

	public SpeciesDominanceService(RickAndMortyClient client) {
		this.client = client;
	}

	public Optional<SpeciesDominanceResponse> getSpeciesDominance(String species) {
		String key = species.toLowerCase();
		SpeciesDominanceResponse cached = cache.get(key);
		if (cached != null) {
			return Optional.of(cached);
		}

		List<ApiCharacter> characters = client.getCharactersBySpecies(species).stream()
				.filter(character -> character.species().equalsIgnoreCase(species))
				.toList();
		if (characters.isEmpty()) {
			return Optional.empty();
		}

		ApiCharacter mostFrequent = characters.stream()
				.max(Comparator.comparingInt((ApiCharacter character) -> character.episode().size())
						.thenComparing(ApiCharacter::id, Comparator.reverseOrder()))
				.orElseThrow();

		SpeciesDominanceResponse response = new SpeciesDominanceResponse(
				mostFrequent.species(),
				characters.size(),
				new PersonajeMasFrecuente(
						mostFrequent.id(),
						mostFrequent.name(),
						mostFrequent.episode().size()));
		cache.put(key, response);
		return Optional.of(response);
	}
}
