package com.example.Sportmatch.Service;

import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.UbicacionEntity;

import java.util.List;

public interface CatalogoService {
    List<DeporteEntity> listarDeportes();
    List<UbicacionEntity> listarUbicaciones();
}
