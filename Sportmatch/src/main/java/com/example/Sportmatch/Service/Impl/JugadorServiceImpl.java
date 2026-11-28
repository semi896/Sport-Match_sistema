package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.DisponibilidadDto;
import com.example.Sportmatch.Dto.MensajeDto;
import com.example.Sportmatch.Dto.RecomendacionDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Entity.DisponibilidadEntity;
import com.example.Sportmatch.Entity.JugadorEntity;
import com.example.Sportmatch.Entity.ParticipacionEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.AccesoNoPermitidoException;
import com.example.Sportmatch.Exceptions.RecursoNoEncontradoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.DisponibilidadRepository;
import com.example.Sportmatch.Repository.JugadorRepository;
import com.example.Sportmatch.Repository.ParticipacionRepository;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.JugadorService;
import com.example.Sportmatch.Service.UsuarioService;
import com.example.Sportmatch.Util.Fechas;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JugadorServiceImpl implements JugadorService {

    @Autowired
    private JugadorRepository jugadorRepository;

    @Autowired
    private DisponibilidadRepository disponibilidadRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private ParticipacionRepository participacionRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ActividadService actividadService;

    @Autowired
    private MessageSource messageSource;

    private String msg(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }

    private JugadorEntity buscarJugador(String email) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        return jugadorRepository.findById(usuario.getUsuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.jugador.no_encontrado")));
    }

    @Override
    public List<DisponibilidadDto> listarDisponibilidad(String email) {
        JugadorEntity jugador = buscarJugador(email);
        List<DisponibilidadDto> lista = new ArrayList<>();
        for (DisponibilidadEntity disponibilidad : disponibilidadRepository.listar_por_jugador(jugador.getUsuarioId())) {
            lista.add(convertir(disponibilidad));
        }
        return lista;
    }

    @Override
    public DisponibilidadDto agregarDisponibilidad(String email, DisponibilidadDto datos) {
        JugadorEntity jugador = buscarJugador(email);
        validar(datos);

        DisponibilidadEntity disponibilidad = new DisponibilidadEntity();
        disponibilidad.setJugador(jugador);
        disponibilidad.setDiaSemana(datos.getDiaSemana().toUpperCase());
        disponibilidad.setHoraInicio(datos.getHoraInicio());
        disponibilidad.setHoraFin(datos.getHoraFin());
        return convertir(disponibilidadRepository.save(disponibilidad));
    }

    @Override
    public DisponibilidadDto actualizarDisponibilidad(String email, Long disponibilidadId, DisponibilidadDto datos) {
        DisponibilidadEntity disponibilidad = buscarPropia(email, disponibilidadId);
        validar(datos);

        disponibilidad.setDiaSemana(datos.getDiaSemana().toUpperCase());
        disponibilidad.setHoraInicio(datos.getHoraInicio());
        disponibilidad.setHoraFin(datos.getHoraFin());
        return convertir(disponibilidadRepository.save(disponibilidad));
    }

    @Override
    public MensajeDto eliminarDisponibilidad(String email, Long disponibilidadId) {
        DisponibilidadEntity disponibilidad = buscarPropia(email, disponibilidadId);
        disponibilidadRepository.delete(disponibilidad);
        return new MensajeDto(msg("mensaje.disponibilidad.eliminada"));
    }

    @Override
    public List<RecomendacionDto> recomendar(String email) {
        JugadorEntity jugador = buscarJugador(email);
        List<DisponibilidadEntity> horarios = disponibilidadRepository.listar_por_jugador(jugador.getUsuarioId());

        List<Long> inscritas = new ArrayList<>();
        for (ParticipacionEntity participacion : participacionRepository.listar_por_jugador(jugador.getUsuarioId())) {
            if ("Confirmado".equals(participacion.getEstado()) || "Retirado".equals(participacion.getEstado())) {
                inscritas.add(participacion.getId().getActividadId());
            }
        }

        List<RecomendacionDto> recomendaciones = new ArrayList<>();
        for (ActividadEntity actividad : actividadRepository.listar_actividades_disponibles()) {
            if (inscritas.contains(actividad.getActividadId())) {
                continue;
            }
            ActividadDto dto = actividadService.convertirDto(actividad);
            if (dto.getCuposDisponibles() <= 0) {
                continue;
            }

            RecomendacionDto recomendacion = new RecomendacionDto();
            int puntaje = 0;

            if (jugador.getDeporte() != null && jugador.getDeporte().getDeporteId().equals(dto.getDeporteId())) {
                puntaje = puntaje + 3;
                recomendacion.getMotivos().add(msg("recomendacion.deporte"));
            }
            if (jugador.getDistrito() != null && jugador.getDistrito().equalsIgnoreCase(dto.getDistrito())) {
                puntaje = puntaje + 2;
                recomendacion.getMotivos().add(msg("recomendacion.distrito"));
            }
            if (jugador.getNivel() != null && jugador.getNivel().equalsIgnoreCase(dto.getNivel())) {
                puntaje = puntaje + 1;
                recomendacion.getMotivos().add(msg("recomendacion.nivel"));
            }
            if (coincideHorario(horarios, actividad)) {
                puntaje = puntaje + 2;
                recomendacion.getMotivos().add(msg("recomendacion.horario"));
            }

            if (puntaje > 0) {
                recomendacion.setActividad(dto);
                recomendacion.setPuntaje(puntaje);
                recomendaciones.add(recomendacion);
            }
        }

        recomendaciones.sort((a, b) -> b.getPuntaje().compareTo(a.getPuntaje()));
        if (recomendaciones.size() > 10) {
            return new ArrayList<>(recomendaciones.subList(0, 10));
        }
        return recomendaciones;
    }

    private boolean coincideHorario(List<DisponibilidadEntity> horarios, ActividadEntity actividad) {
        String dia = Fechas.nombreDia(actividad.getFechaHora().getDayOfWeek());
        LocalTime hora = actividad.getFechaHora().toLocalTime();
        for (DisponibilidadEntity horario : horarios) {
            if (horario.getDiaSemana().equals(dia)
                    && !hora.isBefore(horario.getHoraInicio())
                    && hora.isBefore(horario.getHoraFin())) {
                return true;
            }
        }
        return false;
    }

    private DisponibilidadEntity buscarPropia(String email, Long disponibilidadId) {
        JugadorEntity jugador = buscarJugador(email);
        DisponibilidadEntity disponibilidad = disponibilidadRepository.findById(disponibilidadId)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.disponibilidad.no_encontrada")));
        if (!disponibilidad.getJugador().getUsuarioId().equals(jugador.getUsuarioId())) {
            throw new AccesoNoPermitidoException(msg("error.acceso"));
        }
        return disponibilidad;
    }

    private void validar(DisponibilidadDto datos) {
        if (datos.getDiaSemana() == null || datos.getHoraInicio() == null || datos.getHoraFin() == null) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        if (!Fechas.DIAS.contains(datos.getDiaSemana().toUpperCase())) {
            throw new ReglaNegocioException(msg("error.disponibilidad.dia"));
        }
        if (!datos.getHoraInicio().isBefore(datos.getHoraFin())) {
            throw new ReglaNegocioException(msg("error.disponibilidad.horario"));
        }
    }

    private DisponibilidadDto convertir(DisponibilidadEntity disponibilidad) {
        DisponibilidadDto dto = new DisponibilidadDto();
        dto.setDisponibilidadId(disponibilidad.getDisponibilidadId());
        dto.setDiaSemana(disponibilidad.getDiaSemana());
        dto.setHoraInicio(disponibilidad.getHoraInicio());
        dto.setHoraFin(disponibilidad.getHoraFin());
        return dto;
    }
}
