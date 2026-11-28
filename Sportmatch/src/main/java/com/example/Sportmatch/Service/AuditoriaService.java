package com.example.Sportmatch.Service;

import com.example.Sportmatch.Entity.UsuarioEntity;

public interface AuditoriaService {
    void registrar(UsuarioEntity usuario, String accion, String tabla, Long registroId, String descripcion);
}
