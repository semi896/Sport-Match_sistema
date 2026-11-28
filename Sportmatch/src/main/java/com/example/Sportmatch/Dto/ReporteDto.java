package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class ReporteDto {
    private Long reporteId;
    private String tipo;
    private Long referenciaId;
    private String motivo;
    private String descripcion;
    private LocalDateTime fecha;
    private String estado;
    private String mensaje;
}
