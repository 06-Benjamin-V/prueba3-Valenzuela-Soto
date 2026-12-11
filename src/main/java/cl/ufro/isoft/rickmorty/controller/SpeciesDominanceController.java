package cl.ufro.isoft.rickmorty.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.ufro.isoft.rickmorty.service.SpeciesDominanceService;

@RestController
@RequestMapping("/characters")
public class SpeciesDominanceController {

	private final SpeciesDominanceService speciesDominanceService;

	public SpeciesDominanceController(SpeciesDominanceService speciesDominanceService) {
		this.speciesDominanceService = speciesDominanceService;
	}

	@GetMapping("/species-dominance/{species}")
	public ResponseEntity<?> getSpeciesDominance(@PathVariable String species) {
		return speciesDominanceService.getSpeciesDominance(species)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("error", "Especie '" + species + "' no encontrada: no hay personajes de esa especie en la API")));
	}
}
