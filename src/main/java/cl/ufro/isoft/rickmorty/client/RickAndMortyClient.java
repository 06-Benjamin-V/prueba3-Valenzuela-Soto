package cl.ufro.isoft.rickmorty.client;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import cl.ufro.isoft.rickmorty.dto.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.ApiCharacterPage;
import cl.ufro.isoft.rickmorty.dto.ApiEpisode;
import cl.ufro.isoft.rickmorty.dto.ApiEpisodePage;

@Component
public class RickAndMortyClient {

	private static final String BASE_URL = "https://rickandmortyapi.com/api";

	private final RestClient restClient = RestClient.create(BASE_URL);

	public List<ApiCharacter> getCharactersBySpecies(String species) {
		List<ApiCharacter> characters = new ArrayList<>();
		int pageNumber = 1;
		ApiCharacterPage page;
		try {
			do {
				page = getCharacterPage(species, pageNumber);
				characters.addAll(page.results());
				pageNumber++;
			} while (page.info().next() != null);
		} catch (HttpClientErrorException.NotFound e) {
			return List.of();
		}
		return characters;
	}

	public List<ApiEpisode> getEpisodesBySeason(String seasonCode) {
		return restClient.get()
				.uri(uriBuilder -> uriBuilder.path("/episode/")
						.queryParam("episode", seasonCode)
						.build())
				.retrieve()
				.body(ApiEpisodePage.class)
				.results();
	}

	private ApiCharacterPage getCharacterPage(String species, int pageNumber) {
		return restClient.get()
				.uri(uriBuilder -> uriBuilder.path("/character/")
						.queryParam("species", species)
						.queryParam("page", pageNumber)
						.build())
				.retrieve()
				.body(ApiCharacterPage.class);
	}
}
