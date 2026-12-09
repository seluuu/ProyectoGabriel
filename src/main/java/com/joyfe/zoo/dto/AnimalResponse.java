package com.joyfe.zoo.dto;

import com.joyfe.zoo.model.Diet;

public record AnimalResponse(
        Long id,
        String name,
        String species,
        double weightKg,
        Diet diet,
        Long habitatId,
        String habitatName
) {
}
