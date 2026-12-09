package com.joyfe.zoo.controller;

import com.joyfe.zoo.dto.AnimalRequest;
import com.joyfe.zoo.dto.AnimalResponse;
import com.joyfe.zoo.model.Diet;
import com.joyfe.zoo.service.AnimalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping
    public List<AnimalResponse> listAnimals(@RequestParam(required = false) Diet diet) {
        return animalService.findAll(diet);
    }

    @GetMapping("/{id}")
    public AnimalResponse getAnimalById(@PathVariable Long id) {
        return animalService.findById(id);
    }

    @PostMapping
    public ResponseEntity<AnimalResponse> createAnimal(@RequestBody AnimalRequest animalRequest) {
        AnimalResponse savedAnimal = animalService.create(animalRequest);
        URI resourceLocation = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{id}")
                .buildAndExpand(savedAnimal.id())
                .toUri();
        return ResponseEntity.created(resourceLocation).body(savedAnimal);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAnimal(@PathVariable Long id) {
        animalService.delete(id);
    }
}
