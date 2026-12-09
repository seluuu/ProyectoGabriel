package com.joyfe.zoo.dto;

import com.joyfe.zoo.model.Diet;

public record AnimalRequest(
        String name,
        String species,
        double weightKg,
        Diet diet,
        Long habitatId
) {
}
