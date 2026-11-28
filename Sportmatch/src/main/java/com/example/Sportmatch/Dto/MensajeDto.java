package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MensajeDto {
    private String mensaje;

    public MensajeDto(String mensaje) {
        this.mensaje = mensaje;
    }
}
