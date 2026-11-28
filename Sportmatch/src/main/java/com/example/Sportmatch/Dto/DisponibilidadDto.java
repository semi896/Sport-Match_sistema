package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
public class DisponibilidadDto {
    private Long disponibilidadId;
    private String diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
}
