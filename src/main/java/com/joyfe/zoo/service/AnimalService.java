package com.joyfe.zoo.service;

import com.joyfe.zoo.dto.AnimalRequest;
import com.joyfe.zoo.dto.AnimalResponse;
import com.joyfe.zoo.exception.AnimalNotFoundException;
import com.joyfe.zoo.exception.HabitatNotFoundException;
import com.joyfe.zoo.exception.InvalidAnimalWeightException;
import com.joyfe.zoo.mapper.AnimalMapper;
import com.joyfe.zoo.model.Animal;
import com.joyfe.zoo.model.Diet;
import com.joyfe.zoo.model.Habitat;
import com.joyfe.zoo.repository.AnimalRepository;
import com.joyfe.zoo.repository.HabitatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final HabitatRepository habitatRepository;
    private final AnimalMapper animalMapper;

    public AnimalService(AnimalRepository animalRepository,
                         HabitatRepository habitatRepository,
                         AnimalMapper animalMapper) {
        this.animalRepository = animalRepository;
        this.habitatRepository = habitatRepository;
        this.animalMapper = animalMapper;
    }

    public List<AnimalResponse> findAll(Diet diet) {
        List<Animal> animals = diet == null
                ? animalRepository.findAll()
                : animalRepository.findByDiet(diet);
        return animals.stream()
                .map(this::buildResponse)
                .toList();
    }

    public List<AnimalResponse> findByHabitatId(Long habitatId) {
        Habitat habitat = habitatRepository.findById(habitatId)
                .orElseThrow(() -> new HabitatNotFoundException(habitatId));
        return animalRepository.findByHabitatId(habitatId)
                .stream()
                .map(animal -> animalMapper.toResponse(animal, habitat.name()))
                .toList();
    }

    public AnimalResponse findById(Long id) {
        Animal animal = animalRepository.findById(id)
                .orElseThrow(() -> new AnimalNotFoundException(id));
        return buildResponse(animal);
    }

    public AnimalResponse create(AnimalRequest request) {
        Habitat habitat = habitatRepository.findById(request.habitatId())
                .orElseThrow(() -> new HabitatNotFoundException(request.habitatId()));

        if (request.weightKg() <= 0) {
            throw new InvalidAnimalWeightException(request.weightKg());
        }

        Long generatedId = animalRepository.nextId();
        Animal newAnimal = animalMapper.toModel(generatedId, request);
        Animal saved = animalRepository.save(newAnimal);
        return animalMapper.toResponse(saved, habitat.name());
    }

    public void delete(Long id) {
        if (!animalRepository.existsById(id)) {
            throw new AnimalNotFoundException(id);
        }
        animalRepository.deleteById(id);
    }

    private AnimalResponse buildResponse(Animal animal) {
        String habitatName = habitatRepository.findById(animal.habitatId())
                .map(Habitat::name)
                .orElse("Desconocido");
        return animalMapper.toResponse(animal, habitatName);
    }
}
