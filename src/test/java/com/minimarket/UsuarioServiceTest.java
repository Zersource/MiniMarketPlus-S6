package com.minimarket;

import com.minimarket.model.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - UsuarioService")
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuarioAdmin;
    private Usuario usuarioCajero;

    @BeforeEach
    void setUp() {
        usuarioAdmin = new Usuario(1L, "admin@minimarket.cl", "clave123", "ADMINISTRADOR");
        usuarioCajero = new Usuario(2L, "cajero@minimarket.cl", "pass456", "CAJERO");
    }

    // ------------------------------------------------------------------
    // Prueba 12: Autenticacion valida retorna usuario correcto
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 12: Autenticacion exitosa con credenciales correctas")
    void testAutenticacionExitosa() {
        when(usuarioRepository.findByEmail("admin@minimarket.cl"))
                .thenReturn(Optional.of(usuarioAdmin));

        Usuario resultado = usuarioService.autenticar("admin@minimarket.cl", "clave123");

        assertNotNull(resultado, "El usuario autenticado no debe ser null");
        assertEquals("admin@minimarket.cl", resultado.getEmail());
        assertEquals("ADMINISTRADOR", resultado.getRol());
    }

    // ------------------------------------------------------------------
    // Prueba 13: Autenticacion con password incorrecto lanza excepcion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 13: Autenticacion falla con password incorrecto")
    void testAutenticacionPasswordIncorrecto() {
        when(usuarioRepository.findByEmail("admin@minimarket.cl"))
                .thenReturn(Optional.of(usuarioAdmin));

        SecurityException excepcion = assertThrows(SecurityException.class,
                () -> usuarioService.autenticar("admin@minimarket.cl", "claveERRONEA"),
                "Debe lanzar SecurityException con password incorrecto");

        assertTrue(excepcion.getMessage().contains("invalidas"));
    }

    // ------------------------------------------------------------------
    // Prueba 14: Autenticacion con email inexistente lanza excepcion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 14: Autenticacion falla con email no registrado")
    void testAutenticacionEmailInexistente() {
        when(usuarioRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> usuarioService.autenticar("noexiste@correo.cl", "clave"),
                "Debe lanzar excepcion si el email no existe");
    }

    // ------------------------------------------------------------------
    // Prueba 15: Registrar usuario nuevo exitosamente
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 15: Registro de usuario nuevo exitoso")
    void testRegistrarUsuarioNuevo() {
        Usuario nuevoUsuario = new Usuario("nuevo@minimarket.cl", "pass789", "CLIENTE");

        when(usuarioRepository.findByEmail("nuevo@minimarket.cl")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(nuevoUsuario);

        Usuario resultado = usuarioService.registrar(nuevoUsuario);

        assertNotNull(resultado);
        assertEquals("CLIENTE", resultado.getRol());
        verify(usuarioRepository, times(1)).save(nuevoUsuario);
    }

    // ------------------------------------------------------------------
    // Prueba 16: Registrar usuario con email duplicado lanza excepcion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 16: Registro falla si email ya esta en uso")
    void testRegistrarEmailDuplicado() {
        when(usuarioRepository.findByEmail("cajero@minimarket.cl"))
                .thenReturn(Optional.of(usuarioCajero));

        Usuario duplicado = new Usuario("cajero@minimarket.cl", "otraClave", "CAJERO");

        assertThrows(IllegalArgumentException.class,
                () -> usuarioService.registrar(duplicado),
                "Debe rechazar email duplicado");

        verify(usuarioRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 17: Buscar usuario por email retorna resultado correcto
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 17: Busqueda por email retorna usuario existente")
    void testBuscarPorEmailExistente() {
        when(usuarioRepository.findByEmail("cajero@minimarket.cl"))
                .thenReturn(Optional.of(usuarioCajero));

        Optional<Usuario> resultado = usuarioService.buscarPorEmail("cajero@minimarket.cl");

        assertTrue(resultado.isPresent(), "Debe encontrar el usuario");
        assertEquals("CAJERO", resultado.get().getRol());
    }
}
