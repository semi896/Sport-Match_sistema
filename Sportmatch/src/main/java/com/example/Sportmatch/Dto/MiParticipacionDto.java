package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MiParticipacionDto {
    private Long actividadId;
    private String nombreActividad;
    private String nombreDeporte;
    private LocalDateTime fechaHora;
    private String direccionUbicacion;
    private String distrito;
    private String estadoParticipacion;
    private String estadoActividad;
    private LocalDateTime fechaInscripcion;
}
