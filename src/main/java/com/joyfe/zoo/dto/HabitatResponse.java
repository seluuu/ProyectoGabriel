package com.joyfe.zoo.dto;

import com.joyfe.zoo.model.Climate;

public record HabitatResponse(
        Long id,
        String name,
        int capacity,
        Climate climate,
        boolean open
) {
}
