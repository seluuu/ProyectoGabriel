package com.joyfe.zoo.repository;

import com.joyfe.zoo.model.Habitat;

import java.util.Optional;

public interface HabitatRepository extends Repository<Habitat, Long> {

    Optional<Habitat> findByNameIgnoreCase(String name);
}
