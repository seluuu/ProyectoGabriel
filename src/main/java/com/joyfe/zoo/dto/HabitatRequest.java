package com.joyfe.zoo.dto;

import com.joyfe.zoo.model.Climate;

public record HabitatRequest(
        String name,
        int capacity,
        Climate climate,
        boolean open
) {
}
