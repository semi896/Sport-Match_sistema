package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.UbicacionEntity;
import com.example.Sportmatch.Service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Tag(name = "Controlador de Catalogos", description = "Deportes y ubicaciones disponibles en Sport Match")
public class CatalogoController {

    @Autowired
    private CatalogoService service;

    @GetMapping("deportes/listar")
    @Operation(summary = "Listar los deportes disponibles")
    public List<DeporteEntity> listar_deportes() {
        return service.listarDeportes();
    }

    @GetMapping("ubicaciones/listar")
    @Operation(summary = "Listar las ubicaciones y recintos deportivos")
    public List<UbicacionEntity> listar_ubicaciones() {
        return service.listarUbicaciones();
    }
}
