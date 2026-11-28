package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.ActividadRequestDto;
import com.example.Sportmatch.Entity.ActividadEntity;

import java.time.LocalDate;
import java.util.List;

public interface ActividadService {
    List<ActividadDto> listar();
    List<ActividadDto> buscar(String texto, Long deporteId, String distrito, LocalDate fecha, String nivel, Boolean soloConCupos);
    List<ActividadDto> filtrarPorDeporte(Long deporteId);
    ActividadDto obtenerPorId(Long id);
    ActividadDto registrar(String email, ActividadRequestDto datos);
    ActividadDto actualizar(String email, Long id, ActividadRequestDto datos);
    List<ActividadDto> listarPorOrganizador(String email);
    ActividadEntity buscarEntidad(Long id);
    ActividadDto convertirDto(ActividadEntity actividad);
}
