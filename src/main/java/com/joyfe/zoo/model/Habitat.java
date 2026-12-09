package com.joyfe.zoo.model;

public record Habitat(
        Long id,
        String name,
        int capacity,
        Climate climate,
        boolean open
) {
}
