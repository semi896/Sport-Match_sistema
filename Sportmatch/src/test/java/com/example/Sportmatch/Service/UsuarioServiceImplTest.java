package com.example.Sportmatch.Service;

import com.example.Sportmatch.Dto.LoginDto;
import com.example.Sportmatch.Dto.RegistroDto;
import com.example.Sportmatch.Entity.UsuarioEntity;
import com.example.Sportmatch.Exceptions.ConflictoException;
import com.example.Sportmatch.Exceptions.CredencialesInvalidasException;
import com.example.Sportmatch.Exceptions.ReglaNegocioException;
import com.example.Sportmatch.Repository.UsuarioRepository;
import com.example.Sportmatch.Service.Impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MessageSource messageSource;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @BeforeEach
    void preparar() {
        lenient().when(messageSource.getMessage(anyString(), any(), any(Locale.class))).thenReturn("mensaje");
    }

    private RegistroDto crearRegistro() {
        RegistroDto registro = new RegistroDto();
        registro.setNombre("Kiara Ortiz");
        registro.setEmail("jugador@sportmatch.pe");
        registro.setContrasena("123456");
        registro.setRol("JUGADOR");
        return registro;
    }

    @Test
    void registrarConEmailExistenteLanzaConflicto() {
        when(usuarioRepository.existsByEmail("jugador@sportmatch.pe")).thenReturn(true);

        assertThrows(ConflictoException.class, () -> usuarioService.registrar(crearRegistro()));
    }

    @Test
    void registrarConRolInvalidoLanzaError() {
        RegistroDto registro = crearRegistro();
        registro.setRol("ADMIN");

        assertThrows(ReglaNegocioException.class, () -> usuarioService.registrar(registro));
    }

    @Test
    void loginConContrasenaIncorrectaLanzaError() {
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setEmail("jugador@sportmatch.pe");
        usuario.setContrasena("hash");
        usuario.setEstado("Activo");
        when(usuarioRepository.findByEmail("jugador@sportmatch.pe")).thenReturn(usuario);
        when(passwordEncoder.matches("incorrecta", "hash")).thenReturn(false);

        LoginDto login = new LoginDto();
        login.setEmail("jugador@sportmatch.pe");
        login.setContrasena("incorrecta");

        assertThrows(CredencialesInvalidasException.class, () -> usuarioService.login(login));
    }
}
