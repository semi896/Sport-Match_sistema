package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.ActividadRequestDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Entity.DeporteEntity;
import com.example.Sportmatch.Entity.OrganizadorEntity;
import com.example.Sportmatch.Entity.UbicacionEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.AccesoNoPermitidoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.DeporteRepository;
import com.example.Sportmatch.Repository.OrganizadorRepository;
import com.example.Sportmatch.Repository.ParticipacionRepository;
import com.example.Sportmatch.Repository.UbicacionRepository;
import com.example.Sportmatch.Service.Impl.ActividadServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ActividadServiceImplTest {

    @Mock
    private ActividadRepository actividadRepository;

    @Mock
    private ParticipacionRepository participacionRepository;

    @Mock
    private OrganizadorRepository organizadorRepository;

    @Mock
    private DeporteRepository deporteRepository;

    @Mock
    private UbicacionRepository ubicacionRepository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private AuditoriaService auditoriaService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private ActividadServiceImpl actividadService;

    private UsuarioEntity usuarioOrganizador;
    private OrganizadorEntity organizador;

    @BeforeEach
    void preparar() {
        lenient().when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("mensaje");
        lenient().when(participacionRepository.contar_confirmados(anyLong())).thenReturn(0L);

        usuarioOrganizador = new UsuarioEntity();
        usuarioOrganizador.setUsuarioId(1L);
        usuarioOrganizador.setEmail("organizador@sportmatch.pe");

        organizador = new OrganizadorEntity();
        organizador.setUsuarioId(1L);
        organizador.setOrganizacion("Club Deportivo Pichanga");
    }

    private ActividadEntity crearActividad(Long id, Long deporteId, String nombreDeporte, String distrito) {
        DeporteEntity deporte = new DeporteEntity();
        deporte.setDeporteId(deporteId);
        deporte.setNombre(nombreDeporte);

        UbicacionEntity ubicacion = new UbicacionEntity();
        ubicacion.setUbicacionId(id);
        ubicacion.setDistrito(distrito);
        ubicacion.setDireccion("Direccion " + id);

        ActividadEntity actividad = new ActividadEntity();
        actividad.setActividadId(id);
        actividad.setNombre("Actividad " + id);
        actividad.setCupos(10);
        actividad.setNivel("Intermedio");
        actividad.setEstado("Disponible");
        actividad.setFechaHora(LocalDateTime.now().plusDays(3));
        actividad.setDeporte(deporte);
        actividad.setUbicacion(ubicacion);
        actividad.setOrganizador(organizador);
        return actividad;
    }

    @Test
    void registrarConFechaPasadaLanzaError() {
        when(usuarioService.buscarPorEmail("organizador@sportmatch.pe")).thenReturn(usuarioOrganizador);
        when(organizadorRepository.findById(1L)).thenReturn(Optional.of(organizador));

        ActividadRequestDto datos = new ActividadRequestDto();
        datos.setNombre("Partido de prueba");
        datos.setFechaHora(LocalDateTime.now().minusDays(1));
        datos.setCupos(10);
        datos.setDeporteId(1L);
        datos.setUbicacionId(1L);

        assertThrows(ReglaNegocioException.class,
                () -> actividadService.registrar("organizador@sportmatch.pe", datos));
    }

    @Test
    void actualizarActividadDeOtroOrganizadorLanzaError() {
        UsuarioEntity otroUsuario = new UsuarioEntity();
        otroUsuario.setUsuarioId(2L);
        when(usuarioService.buscarPorEmail("raqueta@sportmatch.pe")).thenReturn(otroUsuario);
        when(actividadRepository.findById(1L)).thenReturn(Optional.of(crearActividad(1L, 1L, "Futbol", "Miraflores")));

        assertThrows(AccesoNoPermitidoException.class,
                () -> actividadService.actualizar("raqueta@sportmatch.pe", 1L, new ActividadRequestDto()));
    }

    @Test
    void buscarFiltraPorDeporteYDistrito() {
        when(actividadRepository.listar_actividades_disponibles()).thenReturn(List.of(
                crearActividad(1L, 1L, "Futbol", "Miraflores"),
                crearActividad(2L, 4L, "Voley", "Miraflores"),
                crearActividad(3L, 1L, "Futbol", "Lince")));

        List<ActividadDto> resultado = actividadService.buscar(null, 1L, "Miraflores", null, null, null);

        assertEquals(1, resultado.size());
        assertEquals(1L, resultado.get(0).getActividadId());
    }

    @Test
    void convertirCalculaCuposDisponibles() {
        ActividadEntity actividad = crearActividad(5L, 1L, "Futbol", "Lince");
        when(participacionRepository.contar_confirmados(5L)).thenReturn(7L);

        ActividadDto dto = actividadService.convertirDto(actividad);

        assertEquals(7, dto.getInscritos());
        assertEquals(3, dto.getCuposDisponibles());
    }
}
