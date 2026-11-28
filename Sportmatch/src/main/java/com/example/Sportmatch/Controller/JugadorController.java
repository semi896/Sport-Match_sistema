package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Dto.DisponibilidadDto;
import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.RecomendacionDto;
import com.example.Sportmatch.Service.JugadorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("jugadores")
@Tag(name = "Controlador de Jugador", description = "Disponibilidad horaria y recomendaciones del jugador")
public class JugadorController {

    @Autowired
    private JugadorService service;

    @GetMapping("disponibilidad")
    @Operation(summary = "Consultar los horarios disponibles del jugador (US02)")
    public List<DisponibilidadDto> listar_disponibilidad(@Parameter(hidden = true) Authentication autenticacion) {
        return service.listarDisponibilidad(autenticacion.getName());
    }

    @PostMapping("disponibilidad")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar un horario disponible del jugador (US02)")
    public DisponibilidadDto registrar_disponibilidad(@Parameter(hidden = true) Authentication autenticacion, @RequestBody DisponibilidadDto datos) {
        return service.agregarDisponibilidad(autenticacion.getName(), datos);
    }

    @PutMapping("disponibilidad/{id}")
    @Operation(summary = "Actualizar un horario disponible del jugador (US02)")
    public DisponibilidadDto actualizar_disponibilidad(@Parameter(hidden = true) Authentication autenticacion, @PathVariable Long id, @RequestBody DisponibilidadDto datos) {
        return service.actualizarDisponibilidad(autenticacion.getName(), id, datos);
    }

    @DeleteMapping("disponibilidad/{id}")
    @Operation(summary = "Eliminar un horario disponible del jugador (US02)")
    public MensajeDto eliminar_disponibilidad(@Parameter(hidden = true) Authentication autenticacion, @PathVariable Long id) {
        return service.eliminarDisponibilidad(autenticacion.getName(), id);
    }

    @GetMapping("recomendaciones")
    @Operation(summary = "Obtener actividades recomendadas segun deporte, distrito, nivel y horario (US11)")
    public List<RecomendacionDto> recomendaciones(@Parameter(hidden = true) Authentication autenticacion) {
        return service.recomendar(autenticacion.getName());
    }
}
