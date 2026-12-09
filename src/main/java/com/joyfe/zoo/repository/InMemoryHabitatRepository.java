package com.joyfe.zoo.repository;

import com.joyfe.zoo.model.Habitat;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryHabitatRepository implements HabitatRepository {

    private final ConcurrentHashMap<Long, Habitat> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Habitat> findAll() {
        return storage.values().stream()
                .sorted(Comparator.comparing(Habitat::id))
                .toList();
    }

    @Override
    public Optional<Habitat> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public Habitat save(Habitat habitat) {
        storage.put(habitat.id(), habitat);
        return habitat;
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
    public Optional<Habitat> findByNameIgnoreCase(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return storage.values().stream()
                .filter(habitat -> habitat.name() != null && habitat.name().equalsIgnoreCase(name))
                .findFirst();
    }
}
