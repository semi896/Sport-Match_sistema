package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ActividadDto {
    private Long actividadId;
    private String nombre;
    private String descripcion;
    private LocalDateTime fechaHora;
    private Integer cupos;
    private Integer inscritos;
    private Integer cuposDisponibles;
    private String nivel;
    private String estado;
    private Long deporteId;
    private String nombreDeporte;
    private Long organizadorId;
    private String nombreOrganizacion;
    private Long ubicacionId;
    private String direccionUbicacion;
    private String distrito;
    private BigDecimal latitud;
    private BigDecimal longitud;
}
