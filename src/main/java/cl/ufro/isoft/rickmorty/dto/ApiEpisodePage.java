package cl.ufro.isoft.rickmorty.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiEpisodePage(
		List<ApiEpisode> results) {
}
