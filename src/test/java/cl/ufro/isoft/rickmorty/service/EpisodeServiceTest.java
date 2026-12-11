package cl.ufro.isoft.rickmorty.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import cl.ufro.isoft.rickmorty.client.RickAndMortyClient;
import cl.ufro.isoft.rickmorty.dto.ApiEpisode;
import cl.ufro.isoft.rickmorty.dto.EpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ApiException;

class EpisodeServiceTest {

	private RickAndMortyClient client;
	private EpisodeService service;

	@BeforeEach
	void setUp() {
		client = mock(RickAndMortyClient.class);
		service = new EpisodeService(client);
	}

	@Test
	void mapsSeasonEpisodesToResponse() {
		when(client.getEpisodesBySeason("S01")).thenReturn(List.of(
				new ApiEpisode("Pilot", "December 2, 2013", "S01E01", List.of("c1", "c2", "c3"))));

		List<EpisodeResponse> episodes = service.getEpisodesBySeason("1");

		assertEquals(1, episodes.size());
		assertEquals("S01E01", episodes.get(0).code());
		assertEquals("Pilot", episodes.get(0).name());
		assertEquals("December 2, 2013", episodes.get(0).airDate());
		assertEquals(3, episodes.get(0).totalCharacters());
	}

	@Test
	void throwsNotFoundForInvalidSeason() {
		ApiException exception = assertThrows(ApiException.class, () -> service.getEpisodesBySeason("9"));

		assertEquals(404, exception.status());
		assertEquals("Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5", exception.getMessage());
		verify(client, never()).getEpisodesBySeason(anyString());
	}

	@Test
	void usesCacheOnRepeatedQuery() {
		when(client.getEpisodesBySeason("S02")).thenReturn(List.of());

		service.getEpisodesBySeason("2");
		service.getEpisodesBySeason("2");

		verify(client, times(1)).getEpisodesBySeason("S02");
	}
}
