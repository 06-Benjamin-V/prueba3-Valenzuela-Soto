package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SpeciesDominanceResponse(
		@JsonProperty("especie") String species,
		@JsonProperty("total_personajes") int totalCharacters,
		@JsonProperty("personaje_mas_frecuente") MostFrequentCharacter mostFrequentCharacter) {

	public record MostFrequentCharacter(
			@JsonProperty("id") int id,
			@JsonProperty("nombre") String name,
			@JsonProperty("episodios") int episodes) {
	}
}
