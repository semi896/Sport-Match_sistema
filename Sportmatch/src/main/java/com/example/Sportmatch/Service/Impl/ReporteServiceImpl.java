package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.ReporteDto;
import com.example.Sportmatch.Dto.ReporteRequestDto;
import com.example.Sportmatch.Entity.ReporteEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.RecursoNoEncontradoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.ReporteRepository;
import com.example.Sportmatch.Repository.UsuarioRepository;
import com.example.Sportmatch.Service.AuditoriaService;
import com.example.Sportmatch.Service.ReporteService;
import com.example.Sportmatch.Service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReporteServiceImpl implements ReporteService {

    @Autowired
    private ReporteRepository reporteRepository;

    @Autowired
    private ActividadRepository actividadRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private AuditoriaService auditoriaService;

    @Autowired
    private MessageSource messageSource;

    private String msg(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }

    @Override
    public ReporteDto registrar(String email, ReporteRequestDto datos) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);

        if (datos.getTipo() == null || datos.getReferenciaId() == null
                || datos.getMotivo() == null || datos.getMotivo().trim().isEmpty()) {
            throw new ReglaNegocioException(msg("error.datos_obligatorios"));
        }
        String tipo = datos.getTipo().toUpperCase();
        if (tipo.equals("ACTIVIDAD")) {
            if (!actividadRepository.existsById(datos.getReferenciaId())) {
                throw new RecursoNoEncontradoException(msg("error.reporte.referencia"));
            }
        } else if (tipo.equals("USUARIO")) {
            if (!usuarioRepository.existsById(datos.getReferenciaId())) {
                throw new RecursoNoEncontradoException(msg("error.reporte.referencia"));
            }
        } else {
            throw new ReglaNegocioException(msg("error.reporte.tipo"));
        }

        ReporteEntity reporte = new ReporteEntity();
        reporte.setUsuario(usuario);
        reporte.setTipo(tipo);
        reporte.setReferenciaId(datos.getReferenciaId());
        reporte.setMotivo(datos.getMotivo());
        reporte.setDescripcion(datos.getDescripcion());
        reporte.setFecha(LocalDateTime.now());
        reporte.setEstado("Pendiente");
        reporte = reporteRepository.save(reporte);

        auditoriaService.registrar(usuario, "REPORTE", "reporte", reporte.getReporteId(), "Reporte de " + tipo);
        ReporteDto dto = convertir(reporte);
        dto.setMensaje(msg("mensaje.reporte.registrado"));
        return dto;
    }

    @Override
    public List<ReporteDto> misReportes(String email) {
        UsuarioEntity usuario = usuarioService.buscarPorEmail(email);
        List<ReporteDto> lista = new ArrayList<>();
        for (ReporteEntity reporte : reporteRepository.listar_por_usuario(usuario.getUsuarioId())) {
            lista.add(convertir(reporte));
        }
        return lista;
    }

    private ReporteDto convertir(ReporteEntity reporte) {
        ReporteDto dto = new ReporteDto();
        dto.setReporteId(reporte.getReporteId());
        dto.setTipo(reporte.getTipo());
        dto.setReferenciaId(reporte.getReferenciaId());
        dto.setMotivo(reporte.getMotivo());
        dto.setDescripcion(reporte.getDescripcion());
        dto.setFecha(reporte.getFecha());
        dto.setEstado(reporte.getEstado());
        return dto;
    }
}
