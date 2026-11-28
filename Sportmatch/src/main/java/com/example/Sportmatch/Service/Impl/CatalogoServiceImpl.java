package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.UbicacionEntity;
import com.example.Sportmatch.Repository.DeporteRepository;
import com.example.Sportmatch.Repository.UbicacionRepository;
import com.example.Sportmatch.Service.CatalogoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogoServiceImpl implements CatalogoService {

    @Autowired
    private DeporteRepository deporteRepository;

    @Autowired
    private UbicacionRepository ubicacionRepository;

    @Override
    public List<DeporteEntity> listarDeportes() {
        return deporteRepository.listar_deportes_ordenados();
    }

    @Override
    public List<UbicacionEntity> listarUbicaciones() {
        return ubicacionRepository.listar_ubicaciones_ordenadas();
    }
}
