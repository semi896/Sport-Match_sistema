package com.example.Sportmatch.Integracion;

import com.example.Sportmatch.Dto.ActividadDto;
import com.example.Sportmatch.Dto.LoginDto;
import com.example.Sportmatch.Dto.LoginRespuestaDto;
import com.example.Sportmatch.Security.JwtUtil;
import com.example.Sportmatch.Service.ActividadService;
import com.example.Sportmatch.Service.CatalogoService;
import com.example.Sportmatch.Service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class SportmatchIntegracionTest {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private ActividadService actividadService;

    @Autowired
    private CatalogoService catalogoService;

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    void loginConUsuarioDePruebaDevuelveTokenValido() {
        LoginDto login = new LoginDto();
        login.setEmail("jugador@sportmatch.pe");
        login.setContrasena("123456");

        LoginRespuestaDto respuesta = usuarioService.login(login);

        assertNotNull(respuesta.getToken());
        assertEquals("JUGADOR", respuesta.getRol());
        assertTrue(jwtUtil.validarToken(respuesta.getToken()));
        assertEquals("jugador@sportmatch.pe", jwtUtil.extraerEmail(respuesta.getToken()));
    }

    @Test
    void listarActividadesDevuelveDatosDeLaBaseDeDatos() {
        List<ActividadDto> actividades = actividadService.listar();

        assertFalse(actividades.isEmpty());
        for (ActividadDto actividad : actividades) {
            assertNotNull(actividad.getNombreDeporte());
            assertTrue(actividad.getCuposDisponibles() >= 0);
        }
    }

    @Test
    void catalogosTienenDeportesYUbicaciones() {
        assertFalse(catalogoService.listarDeportes().isEmpty());
        assertFalse(catalogoService.listarUbicaciones().isEmpty());
    }
}
