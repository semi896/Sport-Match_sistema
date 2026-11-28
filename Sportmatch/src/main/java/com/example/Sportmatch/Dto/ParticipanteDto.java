package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ParticipanteDto {
    private Long usuarioId;
    private String nombre;
    private String nivel;
    private Integer edad;
    private String distrito;
    private String deportePreferido;
    private String estado;
    private LocalDateTime fechaInscripcion;
}
