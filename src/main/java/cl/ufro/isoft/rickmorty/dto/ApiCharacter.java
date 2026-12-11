package cl.ufro.isoft.rickmorty.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiCharacter(
		int id,
		String name,
		String species,
		List<String> episode) {
}
