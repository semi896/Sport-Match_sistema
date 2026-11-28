package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.*;
import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.JugadorEntity;
import com.example.Sportmatch.Entity.OrganizadorEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.ConflictoException;
import com.example.Sportmatch.Exceptions.CredencialesInvalidasException;
import com.example.Sportmatch.Exceptions.RecursoNoEncontradoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.DeporteRepository;
import com.example.Sportmatch.Repository.JugadorRepository;
import com.example.Sportmatch.Repository.OrganizadorRepository;
import com.example.Sportmatch.Repository.UsuarioRepository;
import com.example.Sportmatch.Security.JwtUtil;
import com.example.Sportmatch.Service.AuditoriaService;
import com.example.Sportmatch.Service.UsuarioService;
import com.example.Sportmatch.Util.Fechas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private OrganizadorRepository organizadorRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private MessageSource messageSource;

    private String msg(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }

    private boolean vacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    @Override
    @Transactional
    public UsuarioDto registrar(RegistroDto registro) {
        if (vacio(registro.getNombre()) || vacio(registro.getEmail()) || vacio(registro.getContrasena()) || vacio(registro.getRol())) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        String rol = registro.getRol().trim().toUpperCase();
        if (!rol.equals("JUGADOR") && !rol.equals("ORGANIZADOR")) {
            throw new ReglaNegocioException(msg("error.usuario.rol"));
        }
        if (registro.getContrasena().length() < 6) {
            throw new ReglaNegocioException(msg("error.usuario.contrasena"));
        }
        String email = registro.getEmail().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException(msg("error.usuario.email_existe"));
        }

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setNombre(registro.getNombre().trim());
        usuario.setEmail(email);
        usuario.setContrasena(passwordEncoder.encode(registro.getContrasena()));
        usuario.setRol(rol);
        usuario.setFechaRegistro(LocalDateTime.now());
        usuario.setEstado("Activo");
        usuario = usuarioRepository.save(usuario);

        if (rol.equals("JUGADOR")) {
            JugadorEntity jugador = new JugadorEntity();
            jugador.setUsuarioId(usuario.getUsuarioId());
            jugador.setNivel(vacio(registro.getNivel()) ? "Principiante" : registro.getNivel());
            jugador.setFechaNacimiento(registro.getFechaNacimiento());
            jugador.setDistrito(registro.getDistrito());
            jugador.setDeporte(buscarDeporte(registro.getDeporteId()));
            jugador.setEstado("Activo");
            jugadorRepository.save(jugador);
        } else {
            OrganizadorEntity organizador = new OrganizadorEntity();
            organizador.setUsuarioId(usuario.getUsuarioId());
            organizador.setOrganizacion(vacio(registro.getOrganizacion()) ? usuario.getNombre() : registro.getOrganizacion());
            organizador.setTelefono(registro.getTelefono());
            organizador.setEstado("Activo");
            organizadorRepository.save(organizador);
        }

        auditoriaService.registrar(usuario, "REGISTRO", "usuario", usuario.getUsuarioId(), "Registro de cuenta " + rol);
        return convertirUsuario(usuario);
    }

    @Override
    public LoginRespuestaDto login(LoginDto login) {
        if (vacio(login.getEmail()) || vacio(login.getContrasena())) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        UsuarioEntity usuario = usuarioRepository.findByEmail(login.getEmail().trim().toLowerCase());
        if (usuario == null || !"Activo".equals(usuario.getEstado())
                || !passwordEncoder.matches(login.getContrasena(), usuario.getContrasena())) {
            throw new CredencialesInvalidasException(msg("error.login"));
        }

        LoginRespuestaDto respuesta = new LoginRespuestaDto();
        respuesta.setToken(jwtUtil.generarToken(usuario.getEmail(), usuario.getRol()));
        respuesta.setUsuarioId(usuario.getUsuarioId());
        respuesta.setNombre(usuario.getNombre());
        respuesta.setEmail(usuario.getEmail());
        respuesta.setRol(usuario.getRol());
        return respuesta;
    }

    @Override
    public List<UsuarioDto> listarActivos() {
        List<UsuarioDto> lista = new ArrayList<>();
        for (UsuarioEntity usuario : usuarioRepository.listar_usuarios_activos()) {
            lista.add(convertirUsuario(usuario));
        }
        return lista;
    }

    @Override
    public PerfilDto obtenerPerfil(Long usuarioId) {
        UsuarioEntity usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.usuario.no_encontrado")));
        return convertirPerfil(usuario);
    }

    @Override
    public PerfilDto miPerfil(String email) {
        return convertirPerfil(buscarPorEmail(email));
    }

    @Override
    @Transactional
    public PerfilDto actualizarPerfil(String email, PerfilRequestDto datos) {
        UsuarioEntity usuario = buscarPorEmail(email);
        if (!vacio(datos.getNombre())) {
            usuario.setNombre(datos.getNombre().trim());
            usuarioRepository.save(usuario);
        }

        if (usuario.getRol().equals("JUGADOR")) {
            JugadorEntity jugador = jugadorRepository.findById(usuario.getUsuarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.jugador.no_encontrado")));
            if (!vacio(datos.getNivel())) {
                jugador.setNivel(datos.getNivel());
            }
            jugador.setFechaNacimiento(datos.getFechaNacimiento());
            jugador.setDistrito(datos.getDistrito());
            jugador.setDeporte(buscarDeporte(datos.getDeporteId()));
            jugadorRepository.save(jugador);
        } else {
            OrganizadorEntity organizador = organizadorRepository.findById(usuario.getUsuarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.organizador.no_encontrado")));
            if (!vacio(datos.getOrganizacion())) {
                organizador.setOrganizacion(datos.getOrganizacion());
            }
            organizador.setTelefono(datos.getTelefono());
            organizadorRepository.save(organizador);
        }

        auditoriaService.registrar(usuario, "ACTUALIZACION", "usuario", usuario.getUsuarioId(), "Actualizacion de perfil");
        return convertirPerfil(usuario);
    }

    @Override
    public UsuarioEntity buscarPorEmail(String email) {
        UsuarioEntity usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) {
            throw new RecursoNoEncontradoException(msg("error.usuario.no_encontrado"));
        }
        return usuario;
    }

    private DeporteEntity buscarDeporte(Long deporteId) {
        if (deporteId == null) {
            return null;
        }
        return deporteRepository.findById(deporteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.deporte.no_encontrado")));
    }

    private UsuarioDto convertirUsuario(UsuarioEntity usuario) {
        UsuarioDto dto = new UsuarioDto();
        dto.setUsuarioId(usuario.getUsuarioId());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setRol(usuario.getRol());
        dto.setEstado(usuario.getEstado());
        return dto;
    }

    private PerfilDto convertirPerfil(UsuarioEntity usuario) {
        PerfilDto dto = new PerfilDto();
        dto.setUsuarioId(usuario.getUsuarioId());
        dto.setNombre(usuario.getNombre());
        dto.setEmail(usuario.getEmail());
        dto.setRol(usuario.getRol());

        if ("JUGADOR".equals(usuario.getRol())) {
            JugadorEntity jugador = jugadorRepository.findById(usuario.getUsuarioId()).orElse(null);
            if (jugador != null) {
                dto.setNivel(jugador.getNivel());
                dto.setFechaNacimiento(jugador.getFechaNacimiento());
                dto.setEdad(Fechas.calcularEdad(jugador.getFechaNacimiento()));
                dto.setDistrito(jugador.getDistrito());
                if (jugador.getDeporte() != null) {
                    dto.setDeporteId(jugador.getDeporte().getDeporteId());
                    dto.setDeportePreferido(jugador.getDeporte().getNombre());
                }
            }
        } else {
            OrganizadorEntity organizador = organizadorRepository.findById(usuario.getUsuarioId()).orElse(null);
            if (organizador != null) {
                dto.setOrganizacion(organizador.getOrganizacion());
                dto.setTelefono(organizador.getTelefono());
            }
        }
        return dto;
    }
}
