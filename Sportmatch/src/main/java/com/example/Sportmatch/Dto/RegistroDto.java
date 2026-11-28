package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RegistroDto {
    private String nombre;
    private String email;
    private String contrasena;
    private String rol;
    private String nivel;
    private LocalDate fechaNacimiento;
    private String distrito;
    private Long deporteId;
    private String organizacion;
    private String telefono;
}
