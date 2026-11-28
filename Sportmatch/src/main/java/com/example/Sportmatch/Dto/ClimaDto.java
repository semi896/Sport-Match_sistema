package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ClimaDto {
    private Boolean disponible;
    private String mensaje;
    private LocalDate fecha;
    private Double temperaturaMaxima;
    private Double temperaturaMinima;
    private Integer probabilidadLluvia;
    private Integer codigoClima;
    private String fuente;
}
