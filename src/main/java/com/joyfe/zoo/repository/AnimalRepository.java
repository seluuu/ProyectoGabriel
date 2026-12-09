package com.joyfe.zoo.repository;

import com.joyfe.zoo.model.Animal;
import com.joyfe.zoo.model.Diet;

import java.util.List;

public interface AnimalRepository extends Repository<Animal, Long> {

    List<Animal> findByHabitatId(Long habitatId);

    List<Animal> findByDiet(Diet diet);

    boolean existsByHabitatId(Long habitatId);
}
