package cl.ufro.isoft.rickmorty.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.ufro.isoft.rickmorty.dto.EpisodeResponse;
import cl.ufro.isoft.rickmorty.service.EpisodeService;

@RestController
@RequestMapping("/episodes")
public class EpisodeController {

	private final EpisodeService episodeService;

	public EpisodeController(EpisodeService episodeService) {
		this.episodeService = episodeService;
	}

	@GetMapping("/season/{season}")
	public List<EpisodeResponse> getEpisodesBySeason(@PathVariable String season) {
		return episodeService.getEpisodesBySeason(season);
	}
}
