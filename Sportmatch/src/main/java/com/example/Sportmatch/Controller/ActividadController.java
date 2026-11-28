package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.ActividadRequestDto;
import com.example.Sportmatch.Dto.ClimaDto;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.ClimaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("actividades")
@Tag(name = "Controlador de Actividad", description = "Publicacion, busqueda y gestion de actividades deportivas")
public class ActividadController {

    @Autowired
    private ActividadService service;

    @Autowired
    private ClimaService climaService;

    @GetMapping("listar_disponibles")
    @Operation(summary = "Listar las actividades proximas que no estan canceladas (US03)")
    public List<ActividadDto> listar_actividades() {
        return service.listar();
    }

    @GetMapping("buscar")
    @Operation(summary = "Buscar y filtrar actividades por texto, deporte, distrito, fecha, nivel y cupos (US03, US04)")
    public List<ActividadDto> buscar_actividades(
            @RequestParam(required = false) String texto,
            @RequestParam(required = false) Long deporteId,
            @RequestParam(required = false) String distrito,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required = false) String nivel,
            @RequestParam(required = false) Boolean soloConCupos) {
        return service.buscar(texto, deporteId, distrito, fecha, nivel, soloConCupos);
    }

    @GetMapping("deporte/{deporteId}")
    @Operation(summary = "Filtrar actividades por deporte")
    public List<ActividadDto> filtrar_por_deporte(@PathVariable Long deporteId) {
        return service.filtrarPorDeporte(deporteId);
    }

    @GetMapping("{id}")
    @Operation(summary = "Obtener el detalle de una actividad (US05)")
    public ActividadDto obtener_actividad(@PathVariable Long id) {
        return service.obtenerPorId(id);
    }

    @GetMapping("{id}/clima")
    @Operation(summary = "Consultar el pronostico del clima de la actividad con el servicio externo Open-Meteo")
    public ClimaDto clima_actividad(@PathVariable Long id) {
        return climaService.obtenerClimaActividad(id);
    }

    @PostMapping("registrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Publicar una nueva actividad deportiva (US08)")
    public ActividadDto registrar_actividad(@Parameter(hidden = true) Authentication autenticacion, @RequestBody ActividadRequestDto datos) {
        return service.registrar(autenticacion.getName(), datos);
    }

    @PutMapping("{id}")
    @Operation(summary = "Actualizar o cancelar una actividad publicada (US10)")
    public ActividadDto actualizar_actividad(@Parameter(hidden = true) Authentication autenticacion, @PathVariable Long id, @RequestBody ActividadRequestDto datos) {
        return service.actualizar(autenticacion.getName(), id, datos);
    }

    @GetMapping("organizador/mis_actividades")
    @Operation(summary = "Listar las actividades publicadas por el organizador con sus cupos (US09)")
    public List<ActividadDto> mis_actividades(@Parameter(hidden = true) Authentication autenticacion) {
        return service.listarPorOrganizador(autenticacion.getName());
    }
}
