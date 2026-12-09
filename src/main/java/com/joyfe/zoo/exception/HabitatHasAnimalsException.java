package com.joyfe.zoo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class HabitatHasAnimalsException extends RuntimeException {

    public HabitatHasAnimalsException(Long id) {
        super("No se puede eliminar el hábitat con id " + id + " porque tiene animales asociados");
    }
}
