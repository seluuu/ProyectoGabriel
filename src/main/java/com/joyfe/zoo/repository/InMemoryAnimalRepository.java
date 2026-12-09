package com.joyfe.zoo.repository;

import com.joyfe.zoo.model.Animal;
import com.joyfe.zoo.model.Diet;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryAnimalRepository implements AnimalRepository {

    private final ConcurrentHashMap<Long, Animal> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Animal> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Animal::id))
                .toList();
    }

    @Override
    public Optional<Animal> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Animal save(Animal animal) {
        storage.put(animal.id(), animal);
        return animal;
    }

    @Override
    public void deleteById(Long id) {
        if (id != null) {
            storage.remove(id);
        }
    }

    @Override
    public boolean existsById(Long id) {
        return id != null && storage.containsKey(id);
    }

    @Override
    public Long nextId() {
        return sequence.incrementAndGet();
    }

    @Override
    public List<Animal> findByHabitatId(Long habitatId) {
        if (habitatId == null) {
            return List.of();
        }
        return storage.values().stream()
                .filter(animal -> Objects.equals(animal.habitatId(), habitatId))
                .sorted(Comparator.comparing(Animal::id))
                .toList();
    }

    @Override
    public List<Animal> findByDiet(Diet diet) {
        if (diet == null) {
            return findAll();
        }
        return storage.values().stream()
                .filter(animal -> animal.diet() == diet)
                .sorted(Comparator.comparing(Animal::id))
                .toList();
    }

    @Override
    public boolean existsByHabitatId(Long habitatId) {
        if (habitatId == null) {
            return false;
        }
        return storage.values().stream()
                .anyMatch(animal -> Objects.equals(animal.habitatId(), habitatId));
    }
}
