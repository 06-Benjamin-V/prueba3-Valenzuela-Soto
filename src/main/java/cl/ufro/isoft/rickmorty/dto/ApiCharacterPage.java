package cl.ufro.isoft.rickmorty.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiCharacterPage(
		Info info,
		List<ApiCharacter> results) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Info(
			String next) {
	}
}
