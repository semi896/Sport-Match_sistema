package com.example.Sportmatch.Service.Impl;

import com.example.Sportmatch.Dto.ClimaDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.ClimaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@Service
public class ClimaServiceImpl implements ClimaService {

    @Autowired
    private ActividadService actividadService;

    @Autowired
    private MessageSource messageSource;

    @Value("${clima.url}")
    private String urlClima;

    private final RestClient restClient = RestClient.create();

    private String msg(String clave) {
        return messageSource.getMessage(clave, null, LocaleContextHolder.getLocale());
    }

    @Override
    public ClimaDto obtenerClimaActividad(Long actividadId) {
        ActividadEntity actividad = actividadService.buscarEntidad(actividadId);
        LocalDate fecha = actividad.getFechaHora().toLocalDate();

        ClimaDto dto = new ClimaDto();
        dto.setFecha(fecha);
        dto.setFuente("Open-Meteo");
        dto.setDisponible(false);

        long dias = ChronoUnit.DAYS.between(LocalDate.now(), fecha);
        if (dias < 0 || dias > 15 || actividad.getUbicacion() == null
                || actividad.getUbicacion().getLatitud() == null || actividad.getUbicacion().getLongitud() == null) {
            dto.setMensaje(msg("clima.fuera_rango"));
            return dto;
        }

        String url = urlClima
                + "?latitude=" + actividad.getUbicacion().getLatitud()
                + "&longitude=" + actividad.getUbicacion().getLongitud()
                + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,weathercode"
                + "&timezone=auto"
                + "&start_date=" + fecha
                + "&end_date=" + fecha;

        try {
            Map respuesta = restClient.get().uri(url).retrieve().body(Map.class);
            Map diario = (Map) respuesta.get("daily");

            dto.setTemperaturaMaxima(leerDecimal(diario, "temperature_2m_max"));
            dto.setTemperaturaMinima(leerDecimal(diario, "temperature_2m_min"));
            Double lluvia = leerDecimal(diario, "precipitation_probability_max");
            dto.setProbabilidadLluvia(lluvia == null ? null : lluvia.intValue());
            Double codigo = leerDecimal(diario, "weathercode");
            dto.setCodigoClima(codigo == null ? null : codigo.intValue());
            dto.setDisponible(true);
            dto.setMensaje(msg("clima.disponible"));
        } catch (Exception e) {
            dto.setMensaje(msg("clima.no_disponible"));
        }
        return dto;
    }

    private Double leerDecimal(Map diario, String campo) {
        List valores = (List) diario.get(campo);
        if (valores == null || valores.isEmpty() || valores.get(0) == null) {
            return null;
        }
        return ((Number) valores.get(0)).doubleValue();
    }
}
