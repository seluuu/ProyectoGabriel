package com.joyfe.zoo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidAnimalWeightException extends RuntimeException {

    public InvalidAnimalWeightException(double weightKg) {
        super("El peso del animal debe ser mayor que 0 (valor recibido: " + weightKg + ")");
    }
}
