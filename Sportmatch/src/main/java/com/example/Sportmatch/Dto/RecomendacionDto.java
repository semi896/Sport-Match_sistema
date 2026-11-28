package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class RecomendacionDto {
    private ActividadDto actividad;
    private Integer puntaje;
    private List<String> motivos = new ArrayList<>();
}
