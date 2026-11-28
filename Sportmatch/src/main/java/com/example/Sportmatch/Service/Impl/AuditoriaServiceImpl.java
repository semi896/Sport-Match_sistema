package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Entity.AuditoriaEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Repository.AuditoriaRepository;
import com.example.Sportmatch.Service.AuditoriaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditoriaServiceImpl implements AuditoriaService {

    @Autowired
    private AuditoriaRepository auditoriaRepository;

    @Override
    public void registrar(UsuarioEntity usuario, String accion, String tabla, Long registroId, String descripcion) {
        AuditoriaEntity auditoria = new AuditoriaEntity();
        auditoria.setUsuario(usuario);
        auditoria.setAccion(accion);
        auditoria.setTabla(tabla);
        auditoria.setRegistroId(registroId == null ? null : registroId.intValue());
        auditoria.setDescripcion(descripcion);
        auditoria.setFechaHora(LocalDateTime.now());
        auditoria.setEstado("Registrado");
        auditoriaRepository.save(auditoria);
    }
}
