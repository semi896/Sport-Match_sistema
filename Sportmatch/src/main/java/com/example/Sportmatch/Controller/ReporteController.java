package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Dto.ReporteDto;
import com.example.Sportmatch.Dto.ReporteRequestDto;
import com.example.Sportmatch.Service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("reportes")
@Tag(name = "Controlador de Reporte", description = "Reporte de actividades o perfiles inadecuados")
public class ReporteController {

    @Autowired
    private ReporteService service;

    @PostMapping("registrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Reportar una actividad o un perfil indicando el motivo (US12)")
    public ReporteDto registrar_reporte(@Parameter(hidden = true) Authentication autenticacion, @RequestBody ReporteRequestDto datos) {
        return service.registrar(autenticacion.getName(), datos);
    }

    @GetMapping("mis_reportes")
    @Operation(summary = "Listar los reportes enviados por el usuario")
    public List<ReporteDto> mis_reportes(@Parameter(hidden = true) Authentication autenticacion) {
        return service.misReportes(autenticacion.getName());
    }
}
