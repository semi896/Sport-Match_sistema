package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.*;
import com.example.Sportmatch.Entity.UsuarioEntity;

import java.util.List;

public interface UsuarioService {
    UsuarioDto registrar(RegistroDto registro);
    LoginRespuestaDto login(LoginDto login);
    List<UsuarioDto> listarActivos();
    PerfilDto obtenerPerfil(Long usuarioId);
    PerfilDto miPerfil(String email);
    PerfilDto actualizarPerfil(String email, PerfilRequestDto datos);
    UsuarioEntity buscarPorEmail(String email);
}
