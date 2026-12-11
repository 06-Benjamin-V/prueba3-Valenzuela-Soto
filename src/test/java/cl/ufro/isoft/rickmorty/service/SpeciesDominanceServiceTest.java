package cl.ufro.isoft.rickmorty.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import cl.ufro.isoft.rickmorty.client.RickAndMortyClient;
import cl.ufro.isoft.rickmorty.dto.ApiCharacter;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;

class SpeciesDominanceServiceTest {

	private RickAndMortyClient client;
	private SpeciesDominanceService service;

	@BeforeEach
	void setUp() {
		client = mock(RickAndMortyClient.class);
		service = new SpeciesDominanceService(client);
	}

	@Test
	void countsOnlyExactSpeciesAndReturnsMostFrequentCharacter() {
		when(client.getCharactersBySpecies("Human")).thenReturn(List.of(
				new ApiCharacter(1, "Rick Sanchez", "Human", List.of("e1", "e2", "e3")),
				new ApiCharacter(2, "Morty Smith", "Human", List.of("e1")),
				new ApiCharacter(3, "Humanoid Guy", "Humanoid", List.of("e1", "e2", "e3", "e4"))));

		SpeciesDominanceResponse response = service.getSpeciesDominance("Human").orElseThrow();

		assertEquals("Human", response.species());
		assertEquals(2, response.totalCharacters());
		assertEquals(1, response.mostFrequentCharacter().id());
		assertEquals("Rick Sanchez", response.mostFrequentCharacter().name());
		assertEquals(3, response.mostFrequentCharacter().episodes());
	}

	@Test
	void returnsLowestIdWhenEpisodesAreTied() {
		when(client.getCharactersBySpecies("Robot")).thenReturn(List.of(
				new ApiCharacter(20, "Robot B", "Robot", List.of("e1", "e2")),
				new ApiCharacter(10, "Robot A", "Robot", List.of("e1", "e2"))));

		SpeciesDominanceResponse response = service.getSpeciesDominance("Robot").orElseThrow();

		assertEquals(10, response.mostFrequentCharacter().id());
	}

	@Test
	void returnsEmptyWhenSpeciesDoesNotExist() {
		when(client.getCharactersBySpecies("xyz")).thenReturn(List.of());

		assertTrue(service.getSpeciesDominance("xyz").isEmpty());
	}

	@Test
	void usesCacheOnRepeatedQuery() {
		when(client.getCharactersBySpecies("Alien")).thenReturn(List.of(
				new ApiCharacter(47, "Birdperson", "Alien", List.of("e1"))));

		service.getSpeciesDominance("Alien");
		service.getSpeciesDominance("Alien");

		verify(client, times(1)).getCharactersBySpecies("Alien");
	}
}
