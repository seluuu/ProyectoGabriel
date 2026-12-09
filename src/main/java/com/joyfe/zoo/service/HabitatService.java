package com.joyfe.zoo.service;

import com.joyfe.zoo.dto.HabitatRequest;
import com.joyfe.zoo.dto.HabitatResponse;
import com.joyfe.zoo.exception.HabitatAlreadyExistsException;
import com.joyfe.zoo.exception.HabitatHasAnimalsException;
import com.joyfe.zoo.exception.HabitatNotFoundException;
import com.joyfe.zoo.mapper.HabitatMapper;
import com.joyfe.zoo.model.Habitat;
import com.joyfe.zoo.repository.AnimalRepository;
import com.joyfe.zoo.repository.HabitatRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class HabitatService {

    private final HabitatRepository habitatRepository;
    private final AnimalRepository animalRepository;
    private final HabitatMapper habitatMapper;

    public HabitatService(HabitatRepository habitatRepository,
                          AnimalRepository animalRepository,
                          HabitatMapper habitatMapper) {
        this.habitatRepository = habitatRepository;
        this.animalRepository = animalRepository;
        this.habitatMapper = habitatMapper;
    }

    public List<HabitatResponse> findAll() {
        return habitatRepository.findAll()
                .stream()
                .map(habitatMapper::toResponse) //Formato lambda: habitat -> habitatMapper.toResponse(habitat)
                .toList();
    }

    public HabitatResponse findById(Long id) {
        Habitat habitat = habitatRepository.findById(id)
                .orElseThrow(() -> new HabitatNotFoundException(id));
        return habitatMapper.toResponse(habitat);
    }

    public HabitatResponse create(HabitatRequest request) {
        ensureUniqueName(request.name(), null);

        Long generatedId = habitatRepository.nextId();
        Habitat newHabitat = habitatMapper.toModel(generatedId, request);
        return habitatMapper.toResponse(habitatRepository.save(newHabitat));
    }

    public HabitatResponse replace(Long id, HabitatRequest request) {
        if (!habitatRepository.existsById(id)) {
            throw new HabitatNotFoundException(id);
        }
        ensureUniqueName(request.name(), id);

        Habitat updatedHabitat = habitatMapper.toModel(id, request);
        return habitatMapper.toResponse(habitatRepository.save(updatedHabitat));
    }

    public void delete(Long id) {
        if (!habitatRepository.existsById(id)) {
            throw new HabitatNotFoundException(id);
        }
        if (animalRepository.existsByHabitatId(id)) {
            throw new HabitatHasAnimalsException(id);
        }
        habitatRepository.deleteById(id);
    }

    private void ensureUniqueName(String name, Long currentHabitatId) {
        Optional<Habitat> duplicate = habitatRepository.findByNameIgnoreCase(name);
        if (duplicate.isPresent() && !duplicate.get().id().equals(currentHabitatId)) {
            throw new HabitatAlreadyExistsException(name);
        }
    }
}
