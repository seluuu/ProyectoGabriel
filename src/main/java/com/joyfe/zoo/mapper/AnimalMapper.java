package com.joyfe.zoo.mapper;

import com.joyfe.zoo.dto.AnimalRequest;
import com.joyfe.zoo.dto.AnimalResponse;
import com.joyfe.zoo.model.Animal;
import org.springframework.stereotype.Component;

@Component
public class AnimalMapper {

    public Animal toModel(Long id, AnimalRequest request) {
        return new Animal(
                id,
                request.name(),
                request.species(),
                request.weightKg(),
                request.diet(),
                request.habitatId()
        );
    }

    public AnimalResponse toResponse(Animal animal, String habitatName) {
        return new AnimalResponse(
                animal.id(),
                animal.name(),
                animal.species(),
                animal.weightKg(),
                animal.diet(),
                animal.habitatId(),
                habitatName
        );
    }
}
