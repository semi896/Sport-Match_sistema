package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.ActividadRequestDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.OrganizadorEntity;
import com.example.Sportmatch.Entity.UbicacionEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.AccesoNoPermitidoException;
import com.example.Sportmatch.Exceptions.RecursoNoEncontradoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.DeporteRepository;
import com.example.Sportmatch.Repository.OrganizadorRepository;
import com.example.Sportmatch.Repository.ParticipacionRepository;
import com.example.Sportmatch.Repository.UbicacionRepository;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.AuditoriaService;
import com.example.Sportmatch.Service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ActividadServiceImpl implements ActividadService {

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private ParticipacionRepository participacionRepository;

    @Autowired
    private OrganizadorRepository organizadorRepository;

    @Autowired
    private DeporteRepository deporteRepository;

    @Autowired
    private UbicacionRepository ubicacionRepository;

    @Autowired
    private UsuarioService usuarioService;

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
    public List<ActividadDto> listar() {
        List<ActividadDto> lista = new ArrayList<>();
        for (ActividadEntity actividad : actividadRepository.listar_actividades_disponibles()) {
            lista.add(convertirDto(actividad));
        }
        return lista;
    }

    @Override
    public List<ActividadDto> buscar(String texto, Long deporteId, String distrito, LocalDate fecha, String nivel, Boolean soloConCupos) {
        List<ActividadDto> resultado = new ArrayList<>();
        String textoBuscado = vacio(texto) ? null : texto.trim().toLowerCase();

        for (ActividadDto actividad : listar()) {
            if (textoBuscado != null) {
                String contenido = (actividad.getNombre() + " " + actividad.getNombreDeporte() + " "
                        + actividad.getDistrito() + " " + actividad.getDireccionUbicacion()).toLowerCase();
                if (!contenido.contains(textoBuscado)) {
                    continue;
                }
            }
            if (deporteId != null && !deporteId.equals(actividad.getDeporteId())) {
                continue;
            }
            if (!vacio(distrito) && !distrito.equalsIgnoreCase(actividad.getDistrito())) {
                continue;
            }
            if (fecha != null && !fecha.equals(actividad.getFechaHora().toLocalDate())) {
                continue;
            }
            if (!vacio(nivel) && !nivel.equalsIgnoreCase(actividad.getNivel())) {
                continue;
            }
            if (Boolean.TRUE.equals(soloConCupos) && actividad.getCuposDisponibles() <= 0) {
                continue;
            }
            resultado.add(actividad);
        }
        return resultado;
    }

    @Override
    public List<ActividadDto> filtrarPorDeporte(Long deporteId) {
        List<ActividadDto> lista = new ArrayList<>();
        for (ActividadEntity actividad : actividadRepository.filtrar_por_deporte(deporteId)) {
            lista.add(convertirDto(actividad));
        }
        return lista;
    }

    @Override
    public ActividadDto obtenerPorId(Long id) {
        return convertirDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public ActividadDto registrar(String email, ActividadRequestDto datos) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        OrganizadorEntity organizador = organizadorRepository.findById(usuario.getUsuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.organizador.no_encontrado")));

        if (vacio(datos.getNombre()) || datos.getFechaHora() == null || datos.getCupos() == null
                || datos.getDeporteId() == null || datos.getUbicacionId() == null) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        validarFechaYCupos(datos.getFechaHora(), datos.getCupos());

        ActividadEntity actividad = new ActividadEntity();
        actividad.setNombre(datos.getNombre().trim());
        actividad.setDescripcion(datos.getDescripcion());
        actividad.setFechaHora(datos.getFechaHora());
        actividad.setCupos(datos.getCupos());
        actividad.setNivel(vacio(datos.getNivel()) ? "Principiante" : datos.getNivel());
        actividad.setEstado("Disponible");
        actividad.setOrganizador(organizador);
        actividad.setDeporte(buscarDeporte(datos.getDeporteId()));
        actividad.setUbicacion(buscarUbicacion(datos.getUbicacionId()));
        actividad = actividadRepository.save(actividad);

        auditoriaService.registrar(usuario, "REGISTRO", "actividad", actividad.getActividadId(), "Publicacion de actividad");
        return convertirDto(actividad);
    }

    @Override
    @Transactional
    public ActividadDto actualizar(String email, Long id, ActividadRequestDto datos) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        ActividadEntity actividad = buscarEntidad(id);

        if (actividad.getOrganizador() == null || !actividad.getOrganizador().getUsuarioId().equals(usuario.getUsuarioId())) {
            throw new AccesoNoPermitidoException(msg("error.actividad.no_propietario"));
        }

        if (!vacio(datos.getNombre())) {
            actividad.setNombre(datos.getNombre().trim());
        }
        if (datos.getDescripcion() != null) {
            actividad.setDescripcion(datos.getDescripcion());
        }
        if (datos.getFechaHora() != null) {
            validarFechaYCupos(datos.getFechaHora(), 1);
            actividad.setFechaHora(datos.getFechaHora());
        }
        int inscritos = participacionRepository.contar_confirmados(id).intValue();
        if (datos.getCupos() != null) {
            if (datos.getCupos() <= 0) {
                throw new ReglaNegocioException(msg("error.actividad.cupos"));
            }
            if (datos.getCupos() < inscritos) {
                throw new ReglaNegocioException(msg("error.actividad.cupos_menor"));
            }
            actividad.setCupos(datos.getCupos());
        }
        if (!vacio(datos.getNivel())) {
            actividad.setNivel(datos.getNivel());
        }
        if (datos.getDeporteId() != null) {
            actividad.setDeporte(buscarDeporte(datos.getDeporteId()));
        }
        if (datos.getUbicacionId() != null) {
            actividad.setUbicacion(buscarUbicacion(datos.getUbicacionId()));
        }

        if ("Cancelada".equalsIgnoreCase(datos.getEstado())) {
            actividad.setEstado("Cancelada");
        } else if (inscritos >= actividad.getCupos()) {
            actividad.setEstado("Cupos Llenos");
        } else {
            actividad.setEstado("Disponible");
        }

        actividad = actividadRepository.save(actividad);
        auditoriaService.registrar(usuario, "ACTUALIZACION", "actividad", actividad.getActividadId(), "Actualizacion de actividad");
        return convertirDto(actividad);
    }

    @Override
    public List<ActividadDto> listarPorOrganizador(String email) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        List<ActividadDto> lista = new ArrayList<>();
        for (ActividadEntity actividad : actividadRepository.listar_por_organizador(usuario.getUsuarioId())) {
            lista.add(convertirDto(actividad));
        }
        return lista;
    }

    @Override
    public ActividadEntity buscarEntidad(Long id) {
        return actividadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.actividad.no_encontrada")));
    }

    @Override
    public ActividadDto convertirDto(ActividadEntity actividad) {
        ActividadDto dto = new ActividadDto();
        dto.setActividadId(actividad.getActividadId());
        dto.setNombre(actividad.getNombre());
        dto.setDescripcion(actividad.getDescripcion());
        dto.setFechaHora(actividad.getFechaHora());
        dto.setCupos(actividad.getCupos());
        dto.setNivel(actividad.getNivel());
        dto.setEstado(actividad.getEstado());

        Long confirmados = participacionRepository.contar_confirmados(actividad.getActividadId());
        int inscritos = confirmados == null ? 0 : confirmados.intValue();
        dto.setInscritos(inscritos);
        dto.setCuposDisponibles(Math.max(actividad.getCupos() - inscritos, 0));

        if (actividad.getDeporte() != null) {
            dto.setDeporteId(actividad.getDeporte().getDeporteId());
            dto.setNombreDeporte(actividad.getDeporte().getNombre());
        }
        if (actividad.getOrganizador() != null) {
            dto.setOrganizadorId(actividad.getOrganizador().getUsuarioId());
            dto.setNombreOrganizacion(actividad.getOrganizador().getOrganizacion());
        }
        if (actividad.getUbicacion() != null) {
            dto.setUbicacionId(actividad.getUbicacion().getUbicacionId());
            dto.setDireccionUbicacion(actividad.getUbicacion().getDireccion());
            dto.setDistrito(actividad.getUbicacion().getDistrito());
            dto.setLatitud(actividad.getUbicacion().getLatitud());
            dto.setLongitud(actividad.getUbicacion().getLongitud());
        }
        return dto;
    }

    private void validarFechaYCupos(LocalDateTime fechaHora, Integer cupos) {
        if (!fechaHora.isAfter(LocalDateTime.now())) {
            throw new ReglaNegocioException(msg("error.actividad.fecha"));
        }
        if (cupos <= 0) {
            throw new ReglaNegocioException(msg("error.actividad.cupos"));
        }
    }

    private DeporteEntity buscarDeporte(Long deporteId) {
        return deporteRepository.findById(deporteId)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.deporte.no_encontrado")));
    }

    private UbicacionEntity buscarUbicacion(Long ubicacionId) {
        return ubicacionRepository.findById(ubicacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException(msg("error.ubicacion.no_encontrada")));
    }
}
