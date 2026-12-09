package com.joyfe.zoo.model;

public record Animal(
        Long id,
        String name,
        String species,
        double weightKg,
        Diet diet,
        Long habitatId
) {
}
