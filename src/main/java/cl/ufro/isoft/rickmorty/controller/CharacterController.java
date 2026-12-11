package cl.ufro.isoft.rickmorty.controller;

import cl.ufro.isoft.rickmorty.service.MultiverseService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/characters")
public class CharacterController {
    private final MultiverseService service;
    public CharacterController(MultiverseService service) { this.service = service; }
    @GetMapping("/lost")
    public Object lost() { return service.lost(); }
}
