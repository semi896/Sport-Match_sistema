package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.MiParticipacionDto;
import com.example.Sportmatch.Dto.ParticipanteDto;
import com.example.Sportmatch.Dto.UnirseDto;
import com.example.Sportmatch.Service.ParticipacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("participaciones")
@Tag(name = "Controlador de Participacion", description = "Inscripcion de jugadores y gestion de participantes")
public class ParticipacionController {

    @Autowired
    private ParticipacionService service;

    @PostMapping("unirse")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Solicitar una plaza en una actividad con cupos disponibles (US06)")
    public MiParticipacionDto unirse_actividad(@Parameter(hidden = true) Authentication autenticacion, @RequestBody UnirseDto datos) {
        return service.unirse(autenticacion.getName(), datos.getActividadId());
    }

    @DeleteMapping("actividad/{actividadId}")
    @Operation(summary = "Cancelar la inscripcion del jugador en una actividad")
    public MensajeDto cancelar_inscripcion(@Parameter(hidden = true) Authentication autenticacion, @PathVariable Long actividadId) {
        return service.cancelar(autenticacion.getName(), actividadId);
    }

    @GetMapping("actividad/{actividadId}")
    @Operation(summary = "Listar la informacion basica de los participantes confirmados (US07, US09)")
    public List<ParticipanteDto> listar_por_actividad(@PathVariable Long actividadId) {
        return service.listarPorActividad(actividadId);
    }

    @GetMapping("mis_participaciones")
    @Operation(summary = "Listar las actividades en las que participa el jugador")
    public List<MiParticipacionDto> mis_participaciones(@Parameter(hidden = true) Authentication autenticacion) {
        return service.misParticipaciones(autenticacion.getName());
    }

    @PutMapping("actividad/{actividadId}/jugador/{jugadorId}/retirar")
    @Operation(summary = "Retirar a un participante de una actividad para liberar el cupo (US09)")
    public MensajeDto retirar_participante(@Parameter(hidden = true) Authentication autenticacion, @PathVariable Long actividadId, @PathVariable Long jugadorId) {
        return service.retirarParticipante(autenticacion.getName(), actividadId, jugadorId);
    }
}
