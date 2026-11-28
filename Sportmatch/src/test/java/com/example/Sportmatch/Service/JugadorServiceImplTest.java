package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.DisponibilidadDto;
import com.example.Sportmatch.Entity.JugadorEntity;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.DisponibilidadRepository;
import com.example.Sportmatch.Repository.JugadorRepository;
import com.example.Sportmatch.Service.Impl.JugadorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;

import java.time.LocalTime;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JugadorServiceImplTest {

    @Mock
    private JugadorRepository jugadorRepository;

    @Mock
    private DisponibilidadRepository disponibilidadRepository;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private JugadorServiceImpl jugadorService;

    @BeforeEach
    void preparar() {
        lenient().when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("mensaje");

        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setUsuarioId(4L);
        JugadorEntity jugador = new JugadorEntity();
        jugador.setUsuarioId(4L);

        when(usuarioService.buscarPorEmail("jugador@sportmatch.pe")).thenReturn(usuario);
        when(jugadorRepository.findById(4L)).thenReturn(Optional.of(jugador));
    }

    @Test
    void registrarHorarioConHoraFinAnteriorLanzaError() {
        DisponibilidadDto datos = new DisponibilidadDto();
        datos.setDiaSemana("LUNES");
        datos.setHoraInicio(LocalTime.of(20, 0));
        datos.setHoraFin(LocalTime.of(18, 0));

        assertThrows(ReglaNegocioException.class,
                () -> jugadorService.agregarDisponibilidad("jugador@sportmatch.pe", datos));
        verify(disponibilidadRepository, never()).save(any());
    }

    @Test
    void registrarHorarioConDiaInvalidoLanzaError() {
        DisponibilidadDto datos = new DisponibilidadDto();
        datos.setDiaSemana("FERIADO");
        datos.setHoraInicio(LocalTime.of(8, 0));
        datos.setHoraFin(LocalTime.of(10, 0));

        assertThrows(ReglaNegocioException.class,
                () -> jugadorService.agregarDisponibilidad("jugador@sportmatch.pe", datos));
    }
}
