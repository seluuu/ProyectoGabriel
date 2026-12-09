package com.joyfe.zoo.mapper;

import com.joyfe.zoo.dto.HabitatRequest;
import com.joyfe.zoo.dto.HabitatResponse;
import com.joyfe.zoo.model.Habitat;
import org.springframework.stereotype.Component;

@Component
public class HabitatMapper {

    public Habitat toModel(Long id, HabitatRequest request) {
        return new Habitat(
                id,
                request.name(),
                request.capacity(),
                request.climate(),
                request.open()
        );
    }

    public HabitatResponse toResponse(Habitat habitat) {
        return new HabitatResponse(
                habitat.id(),
                habitat.name(),
                habitat.capacity(),
                habitat.climate(),
                habitat.open()
        );
    }
}
