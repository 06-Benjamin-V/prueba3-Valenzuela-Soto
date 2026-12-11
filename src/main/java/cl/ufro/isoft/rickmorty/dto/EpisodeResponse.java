package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EpisodeResponse(
		@JsonProperty("codigo") String code,
		@JsonProperty("nombre") String name,
		@JsonProperty("fecha_emision") String airDate,
		@JsonProperty("total_personajes") int totalCharacters) {
}
