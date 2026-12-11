package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.service.LocationCensusService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/locations")
public class LocationController {
    private final LocationCensusService service;

    public LocationController(LocationCensusService service) {
        this.service = service;
    }

    @GetMapping("/{id}/census")
    public Map<String, Object> census(@PathVariable int id) {
        return service.census(id);
    }
}
