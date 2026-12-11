package cl.ufro.isoft.rickmorty.client;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import cl.ufro.isoft.rickmorty.dto.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.ApiCharacterPage;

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
