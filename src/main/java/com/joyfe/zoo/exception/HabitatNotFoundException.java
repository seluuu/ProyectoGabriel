package com.joyfe.zoo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class HabitatNotFoundException extends RuntimeException {

    public HabitatNotFoundException(Long id) {
        super("No existe el hábitat con id " + id);
    }
}
