package cl.ufro.isoft.rickmorty.controller;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import cl.ufro.isoft.rickmorty.dto.EpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ApiException;
import cl.ufro.isoft.rickmorty.exception.ApiExceptionHandler;
import cl.ufro.isoft.rickmorty.service.EpisodeService;

class EpisodeControllerTest {

	private EpisodeService service;
	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		service = mock(EpisodeService.class);
		mockMvc = MockMvcBuilders.standaloneSetup(new EpisodeController(service))
				.setControllerAdvice(new ApiExceptionHandler())
				.build();
	}

	@Test
	void returnsEpisodesWithExpectedJsonFormat() throws Exception {
		when(service.getEpisodesBySeason("1")).thenReturn(List.of(
				new EpisodeResponse("S01E01", "Pilot", "December 2, 2013", 19)));

		mockMvc.perform(get("/episodes/season/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].codigo").value("S01E01"))
				.andExpect(jsonPath("$[0].nombre").value("Pilot"))
				.andExpect(jsonPath("$[0].fecha_emision").value("December 2, 2013"))
				.andExpect(jsonPath("$[0].total_personajes").value(19));
	}

	@Test
	void returnsNotFoundWithErrorMessage() throws Exception {
		String message = "Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5";
		when(service.getEpisodesBySeason("9")).thenThrow(new ApiException(404, message));

		mockMvc.perform(get("/episodes/season/9"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value(message));
	}
}
