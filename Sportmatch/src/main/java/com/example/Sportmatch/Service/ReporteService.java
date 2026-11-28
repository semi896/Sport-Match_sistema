package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.ReporteDto;
import com.example.Sportmatch.Dto.ReporteRequestDto;

import java.util.List;

public interface ReporteService {
    ReporteDto registrar(String email, ReporteRequestDto datos);
    List<ReporteDto> misReportes(String email);
}
