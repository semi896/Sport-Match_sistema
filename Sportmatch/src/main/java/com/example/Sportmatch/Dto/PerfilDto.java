package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PerfilDto {
    private Long usuarioId;
    private String nombre;
    private String email;
    private String rol;
    private String nivel;
    private LocalDate fechaNacimiento;
    private Integer edad;
    private String distrito;
    private Long deporteId;
    private String deportePreferido;
    private String organizacion;
    private String telefono;
}
