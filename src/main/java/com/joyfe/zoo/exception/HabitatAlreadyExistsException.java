package com.joyfe.zoo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class HabitatAlreadyExistsException extends RuntimeException {

    public HabitatAlreadyExistsException(String name) {
        super("Ya existe un hábitat con el nombre '" + name + "'");
    }
}
