package com.example.Sportmatch.Dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReporteRequestDto {
    private String tipo;
    private Long referenciaId;
    private String motivo;
    private String descripcion;
}
