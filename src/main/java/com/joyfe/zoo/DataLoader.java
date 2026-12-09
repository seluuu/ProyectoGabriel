package com.joyfe.zoo;

import com.joyfe.zoo.model.Animal;
import com.joyfe.zoo.model.Climate;
import com.joyfe.zoo.model.Diet;
import com.joyfe.zoo.model.Habitat;
import com.joyfe.zoo.repository.AnimalRepository;
import com.joyfe.zoo.repository.HabitatRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final HabitatRepository habitatRepository;
    private final AnimalRepository animalRepository;

    public DataLoader(HabitatRepository habitatRepository, AnimalRepository animalRepository) {
        this.habitatRepository = habitatRepository;
        this.animalRepository = animalRepository;
    }

    @Override
    public void run(String... args) {
        Long jungleId = registerHabitat("Selva Tropical", 12, Climate.TROPICAL, true);
        Long savannaId = registerHabitat("Sabana Africana", 10, Climate.TROPICAL, true);
        Long arcticId = registerHabitat("Reino Ártico", 6, Climate.POLAR, true);
        Long saharaId = registerHabitat("Desierto del Sahara", 8, Climate.DESERT, true);
        registerHabitat("Bosque Templado", 10, Climate.TEMPERATE, false);

        registerAnimal("Jaguar", "Panthera onca", 85.0, Diet.CARNIVORE, jungleId);
        registerAnimal("Capuchino", "Sapajus apella", 3.5, Diet.OMNIVORE, jungleId);
        registerAnimal("Perezoso", "Bradypus variegatus", 4.2, Diet.HERBIVORE, jungleId);
        registerAnimal("Simba", "Panthera leo", 190.5, Diet.CARNIVORE, savannaId);
        registerAnimal("Jirafa", "Giraffa camelopardalis", 950.0, Diet.HERBIVORE, savannaId);
        registerAnimal("Oso polar", "Ursus maritimus", 450.0, Diet.CARNIVORE, arcticId);
        registerAnimal("Pingüino emperador", "Aptenodytes forsteri", 30.0, Diet.CARNIVORE, arcticId);
        registerAnimal("Dromedario", "Camelus dromedarius", 600.0, Diet.HERBIVORE, saharaId);
    }

    private Long registerHabitat(String name, int capacity, Climate climate, boolean open) {
        Long assignedId = habitatRepository.nextId();
        Habitat habitat = new Habitat(assignedId, name, capacity, climate, open);
        habitatRepository.save(habitat);
        return assignedId;
    }

    private void registerAnimal(String name, String species, double weightKg, Diet diet, Long habitatId) {
        Long assignedId = animalRepository.nextId();
        Animal animal = new Animal(assignedId, name, species, weightKg, diet, habitatId);
        animalRepository.save(animal);
    }
}
