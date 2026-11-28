package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.DisponibilidadDto;
import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.RecomendacionDto;

import java.util.List;

public interface JugadorService {
    List<DisponibilidadDto> listarDisponibilidad(String email);
    DisponibilidadDto agregarDisponibilidad(String email, DisponibilidadDto datos);
    DisponibilidadDto actualizarDisponibilidad(String email, Long disponibilidadId, DisponibilidadDto datos);
    MensajeDto eliminarDisponibilidad(String email, Long disponibilidadId);
    List<RecomendacionDto> recomendar(String email);
}
