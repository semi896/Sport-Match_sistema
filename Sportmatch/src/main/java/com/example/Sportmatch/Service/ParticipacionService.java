package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.MiParticipacionDto;
import com.example.Sportmatch.Dto.ParticipanteDto;

import java.util.List;

public interface ParticipacionService {
    MiParticipacionDto unirse(String email, Long actividadId);
    MensajeDto cancelar(String email, Long actividadId);
    List<ParticipanteDto> listarPorActividad(Long actividadId);
    List<MiParticipacionDto> misParticipaciones(String email);
    MensajeDto retirarParticipante(String email, Long actividadId, Long jugadorId);
}
