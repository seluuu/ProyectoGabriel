package com.joyfe.zoo.controller;

import com.joyfe.zoo.dto.AnimalResponse;
import com.joyfe.zoo.dto.HabitatRequest;
import com.joyfe.zoo.dto.HabitatResponse;
import com.joyfe.zoo.service.AnimalService;
import com.joyfe.zoo.service.HabitatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/habitats")
public class HabitatController {

    private final HabitatService habitatService;
    private final AnimalService animalService;

    public HabitatController(HabitatService habitatService, AnimalService animalService) {
        this.habitatService = habitatService;
        this.animalService = animalService;
    }

    @GetMapping
    public List<HabitatResponse> listHabitats() {
        return habitatService.findAll();
    }

    @GetMapping("/{id}")
    public HabitatResponse getHabitatById(@PathVariable Long id) {
        return habitatService.findById(id);
    }

    @PostMapping
    public ResponseEntity<HabitatResponse> createHabitat(@RequestBody HabitatRequest habitatRequest) {
        HabitatResponse savedHabitat = habitatService.create(habitatRequest);
        URI resourceLocation = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedHabitat.id())
                .toUri();
        return ResponseEntity.created(resourceLocation).body(savedHabitat);
    }

    @PutMapping("/{id}")
    public HabitatResponse updateHabitat(
            @PathVariable Long id,
            @RequestBody HabitatRequest habitatRequest
    ) {
        return habitatService.replace(id, habitatRequest);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeHabitat(@PathVariable Long id) {
        habitatService.delete(id);
    }

    @GetMapping("/{id}/animals")
    public List<AnimalResponse> listAnimalsByHabitat(@PathVariable Long id) {
        return animalService.findByHabitatId(id);
    }
}
