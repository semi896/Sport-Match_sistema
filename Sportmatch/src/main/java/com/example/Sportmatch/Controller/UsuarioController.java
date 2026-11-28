package com.example.Sportmatch.Controller;

import com.example.Sportmatch.Dto.*;
import com.example.Sportmatch.Service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("usuarios")
@Tag(name = "Controlador de Usuario", description = "Registro, inicio de sesion y perfil de jugadores y organizadores")
public class UsuarioController {

    @Autowired
    private UsuarioService service;

    @PostMapping("registrar")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una cuenta de jugador u organizador (US01)")
    public UsuarioDto registrar_usuario(@RequestBody RegistroDto registro) {
        return service.registrar(registro);
    }

    @PostMapping("login")
    @Operation(summary = "Iniciar sesion y obtener el token JWT")
    public LoginRespuestaDto login(@RequestBody LoginDto login) {
        return service.login(login);
    }

    @GetMapping("listar_dto")
    @Operation(summary = "Listar usuarios activos sin exponer credenciales")
    public List<UsuarioDto> listar_usuarios_dto() {
        return service.listarActivos();
    }

    @GetMapping("perfil")
    @Operation(summary = "Obtener el perfil del usuario que inicio sesion")
    public PerfilDto mi_perfil(@Parameter(hidden = true) Authentication autenticacion) {
        return service.miPerfil(autenticacion.getName());
    }

    @PutMapping("perfil")
    @Operation(summary = "Actualizar el perfil deportivo del usuario que inicio sesion (US01)")
    public PerfilDto actualizar_perfil(@Parameter(hidden = true) Authentication autenticacion, @RequestBody PerfilRequestDto datos) {
        return service.actualizarPerfil(autenticacion.getName(), datos);
    }

    @GetMapping("{id}/perfil")
    @Operation(summary = "Consultar el perfil publico de un usuario (US07)")
    public PerfilDto perfil_publico(@PathVariable Long id) {
        return service.obtenerPerfil(id);
    }
}
