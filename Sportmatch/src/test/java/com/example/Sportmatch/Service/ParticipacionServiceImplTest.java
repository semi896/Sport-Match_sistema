package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.MiParticipacionDto;
import com.example.Sportmatch.Entity.ActividadEntity;
import com.example.Sportmatch.Entity.JugadorEntity;
import com.example.Sportmatch.Entity.ParticipacionEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.ConflictoException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.ActividadRepository;
import com.example.Sportmatch.Repository.JugadorRepository;
import com.example.Sportmatch.Repository.ParticipacionRepository;
import com.example.Sportmatch.Service.Impl.ParticipacionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParticipacionServiceImplTest {

    @Mock
    private ParticipacionRepository participacionRepository;

    @Mock
    private JugadorRepository jugadorRepository;

    @Mock
    private ActividadRepository actividadRepository;

    @Mock
    private ActividadService actividadService;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private AuditoriaService auditoriaService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private ParticipacionServiceImpl participacionService;

    private UsuarioEntity usuario;
    private JugadorEntity jugador;
    private ActividadEntity actividad;

    @BeforeEach
    void preparar() {
        lenient().when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("mensaje");

        usuario = new UsuarioEntity();
        usuario.setUsuarioId(4L);
        usuario.setEmail("jugador@sportmatch.pe");

        jugador = new JugadorEntity();
        jugador.setUsuarioId(4L);

        actividad = new ActividadEntity();
        actividad.setActividadId(1L);
        actividad.setNombre("Pichanga de futbol 7");
        actividad.setCupos(2);
        actividad.setEstado("Disponible");
        actividad.setFechaHora(LocalDateTime.now().plusDays(2));

        when(usuarioService.buscarPorEmail("jugador@sportmatch.pe")).thenReturn(usuario);
        when(jugadorRepository.findById(4L)).thenReturn(Optional.of(jugador));
        when(actividadService.buscarEntidad(1L)).thenReturn(actividad);
    }

    @Test
    void unirseSinCuposLanzaError() {
        when(participacionRepository.findById(any())).thenReturn(Optional.empty());
        when(participacionRepository.contar_confirmados(1L)).thenReturn(2L);

        assertThrows(ReglaNegocioException.class,
                () -> participacionService.unirse("jugador@sportmatch.pe", 1L));
        verify(participacionRepository, never()).save(any());
    }

    @Test
    void unirseDosVecesLanzaConflicto() {
        ParticipacionEntity existente = new ParticipacionEntity();
        existente.setEstado("Confirmado");
        when(participacionRepository.findById(any())).thenReturn(Optional.of(existente));

        assertThrows(ConflictoException.class,
                () -> participacionService.unirse("jugador@sportmatch.pe", 1L));
    }

    @Test
    void unirseOcupandoUltimoCupoCambiaEstadoACuposLlenos() {
        when(participacionRepository.findById(any())).thenReturn(Optional.empty());
        when(participacionRepository.contar_confirmados(1L)).thenReturn(1L);
        when(participacionRepository.save(any(ParticipacionEntity.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        MiParticipacionDto resultado = participacionService.unirse("jugador@sportmatch.pe", 1L);

        assertEquals("Confirmado", resultado.getEstadoParticipacion());
        assertEquals("Cupos Llenos", actividad.getEstado());
        verify(actividadRepository).save(actividad);
    }

    @Test
    void unirseActividadCanceladaLanzaError() {
        actividad.setEstado("Cancelada");

        assertThrows(ReglaNegocioException.class,
                () -> participacionService.unirse("jugador@sportmatch.pe", 1L));
    }
}
