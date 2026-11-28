package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.MiParticipacionDto;
import com.example.Sportmatch.Dto.ParticipanteDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Entity.JugadorEntity;
import com.example.Sportmatch.Entity.ParticipacionEntity;
import com.example.Sportmatch.Entity.ParticipacionId;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.AccesoNoPermitidoException;
import com.example.Sportmatch.Exceptions.ConflictoException;
import com.example.Sportmatch.Exceptions.RecursoNoEncontradoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.JugadorRepository;
import com.example.Sportmatch.Repository.ParticipacionRepository;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.AuditoriaService;
import com.example.Sportmatch.Service.ParticipacionService;
import com.example.Sportmatch.Service.UsuarioService;
import com.example.Sportmatch.Util.Fechas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ParticipacionServiceImpl implements ParticipacionService {

    @Autowired
    private ParticipacionRepository participacionRepository;

    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private ActividadService actividadService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private MessageSource messageSource;

    private String msg(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }

    private ParticipacionId crearId(Long jugadorId, Long actividadId) {
        ParticipacionId id = new ParticipacionId();
        id.setUsuarioId(jugadorId);
        id.setActividadId(actividadId);
        return id;
    }

    @Override
    @Transactional
    public MiParticipacionDto unirse(String email, Long actividadId) {
        if (actividadId == null) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        JugadorEntity jugador = jugadorRepository.findById(usuario.getUsuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.jugador.no_encontrado")));
        ActividadEntity actividad = actividadService.buscarEntidad(actividadId);

        if (!"Disponible".equals(actividad.getEstado()) || !actividad.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException(msg("error.participacion.no_disponible"));
        }

        ParticipacionEntity participacion = participacionRepository.findById(crearId(jugador.getUsuarioId(), actividadId)).orElse(null);
        if (participacion != null && "Confirmado".equals(participacion.getEstado())) {
            throw new ConflictoException(msg("error.participacion.ya_inscrito"));
        }
        if (participacion != null && "Retirado".equals(participacion.getEstado())) {
            throw new AccesoNoPermitidoException(msg("error.acceso"));
        }

        long confirmados = participacionRepository.contar_confirmados(actividadId);
        if (confirmados >= actividad.getCupos()) {
            throw new ReglaNegocioException(msg("error.participacion.sin_cupos"));
        }

        if (participacion == null) {
            participacion = new ParticipacionEntity();
            participacion.setId(crearId(jugador.getUsuarioId(), actividadId));
        }
        participacion.setFechaInscripcion(LocalDateTime.now());
        participacion.setEstado("Confirmado");
        participacion.setJugador(jugador);
        participacion.setActividad(actividad);
        participacion = participacionRepository.save(participacion);

        if (confirmados + 1 >= actividad.getCupos()) {
            actividad.setEstado("Cupos Llenos");
            actividadRepository.save(actividad);
        }

        auditoriaService.registrar(usuario, "INSCRIPCION", "participacion", actividadId, "Inscripcion en actividad");
        return convertirMiParticipacion(participacion, actividad);
    }

    @Override
    @Transactional
    public MensajeDto cancelar(String email, Long actividadId) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        ParticipacionEntity participacion = participacionRepository.findById(crearId(usuario.getUsuarioId(), actividadId))
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.participacion.no_encontrada")));
        if (!"Confirmado".equals(participacion.getEstado())) {
            throw new RecursoNoEncontradoException(msg("error.participacion.no_encontrada"));
        }

        participacion.setEstado("Cancelado");
        participacionRepository.save(participacion);
        liberarCupo(actividadService.buscarEntidad(actividadId));

        auditoriaService.registrar(usuario, "CANCELACION", "participacion", actividadId, "Cancelacion de inscripcion");
        return new MensajeDto(msg("mensaje.participacion.cancelada"));
    }

    @Override
    public List<ParticipanteDto> listarPorActividad(Long actividadId) {
        actividadService.buscarEntidad(actividadId);
        List<ParticipanteDto> lista = new ArrayList<>();
        for (ParticipacionEntity participacion : participacionRepository.listar_participantes_confirmados(actividadId)) {
            JugadorEntity jugador = participacion.getJugador();
            ParticipanteDto dto = new ParticipanteDto();
            dto.setUsuarioId(jugador.getUsuarioId());
            dto.setNombre(jugador.getUsuario() != null ? jugador.getUsuario().getNombre() : null);
            dto.setNivel(jugador.getNivel());
            dto.setEdad(Fechas.calcularEdad(jugador.getFechaNacimiento()));
            dto.setDistrito(jugador.getDistrito());
            dto.setDeportePreferido(jugador.getDeporte() != null ? jugador.getDeporte().getNombre() : null);
            dto.setEstado(participacion.getEstado());
            dto.setFechaInscripcion(participacion.getFechaInscripcion());
            lista.add(dto);
        }
        return lista;
    }

    @Override
    public List<MiParticipacionDto> misParticipaciones(String email) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        List<MiParticipacionDto> lista = new ArrayList<>();
        for (ParticipacionEntity participacion : participacionRepository.listar_por_jugador(usuario.getUsuarioId())) {
            lista.add(convertirMiParticipacion(participacion, participacion.getActividad()));
        }
        return lista;
    }

    @Override
    @Transactional
    public MensajeDto retirarParticipante(String email, Long actividadId, Long jugadorId) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        ActividadEntity actividad = actividadService.buscarEntidad(actividadId);
        if (actividad.getOrganizador() == null || !actividad.getOrganizador().getUsuarioId().equals(usuario.getUsuarioId())) {
            throw new AccesoNoPermitidoException(msg("error.actividad.no_propietario"));
        }

        ParticipacionEntity participacion = participacionRepository.findById(crearId(jugadorId, actividadId))
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.participacion.no_encontrada")));
        participacion.setEstado("Retirado");
        participacionRepository.save(participacion);
        liberarCupo(actividad);

        auditoriaService.registrar(usuario, "RETIRO", "participacion", actividadId, "Retiro del jugador " + jugadorId);
        return new MensajeDto(msg("mensaje.participante.retirado"));
    }

    private void liberarCupo(ActividadEntity actividad) {
        if ("Cupos Llenos".equals(actividad.getEstado())) {
            actividad.setEstado("Disponible");
            actividadRepository.save(actividad);
        }
    }

    private MiParticipacionDto convertirMiParticipacion(ParticipacionEntity participacion, ActividadEntity actividad) {
        MiParticipacionDto dto = new MiParticipacionDto();
        dto.setActividadId(actividad.getActividadId());
        dto.setNombreActividad(actividad.getNombre());
        dto.setNombreDeporte(actividad.getDeporte() != null ? actividad.getDeporte().getNombre() : null);
        dto.setFechaHora(actividad.getFechaHora());
        if (actividad.getUbicacion() != null) {
            dto.setDireccionUbicacion(actividad.getUbicacion().getDireccion());
            dto.setDistrito(actividad.getUbicacion().getDistrito());
        }
        dto.setEstadoParticipacion(participacion.getEstado());
        dto.setEstadoActividad(actividad.getEstado());
        dto.setFechaInscripcion(participacion.getFechaInscripcion());
        return dto;
    }
}
