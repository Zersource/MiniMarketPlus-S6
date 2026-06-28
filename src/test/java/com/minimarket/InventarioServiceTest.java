package com.minimarket;

import com.minimarket.model.Inventario;
import com.minimarket.model.Producto;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.InventarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - InventarioService")
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioService inventarioService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto(1L, "Arroz", 900.0, 200);
    }

    // ------------------------------------------------------------------
    // Prueba 6: ADMINISTRADOR registra movimiento de ENTRADA exitosamente
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 6: ADMINISTRADOR registra movimiento ENTRADA correctamente")
    void testAdministradorRegistraEntrada() {
        Inventario movimiento = new Inventario(null, producto, "ENTRADA", 50);
        Inventario movimientoGuardado = new Inventario(1L, producto, "ENTRADA", 50);

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoGuardado);

        Inventario resultado = inventarioService.registrarMovimiento(movimiento, "ADMINISTRADOR");

        assertNotNull(resultado);
        assertEquals("ENTRADA", resultado.getTipoMovimiento());
        assertEquals(50, resultado.getCantidad());
        verify(inventarioRepository, times(1)).save(movimiento);
    }

    // ------------------------------------------------------------------
    // Prueba 7: CAJERO registra movimiento de SALIDA exitosamente
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 7: CAJERO registra movimiento SALIDA correctamente")
    void testCajeroRegistraSalida() {
        Inventario movimiento = new Inventario(null, producto, "SALIDA", 10);
        Inventario movimientoGuardado = new Inventario(2L, producto, "SALIDA", 10);

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoGuardado);

        Inventario resultado = inventarioService.registrarMovimiento(movimiento, "CAJERO");

        assertNotNull(resultado);
        assertEquals("SALIDA", resultado.getTipoMovimiento());
        assertEquals(10, resultado.getCantidad());
    }

    // ------------------------------------------------------------------
    // Prueba 8: CLIENTE no puede registrar movimientos (sin permiso)
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 8: CLIENTE no tiene permiso para registrar movimientos")
    void testClienteSinPermiso() {
        Inventario movimiento = new Inventario(null, producto, "ENTRADA", 20);

        SecurityException excepcion = assertThrows(SecurityException.class,
                () -> inventarioService.registrarMovimiento(movimiento, "CLIENTE"));

        assertTrue(excepcion.getMessage().contains("permisos"));
        verify(inventarioRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 9: Cantidad cero lanza excepcion de validacion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 9: Cantidad cero lanza IllegalArgumentException")
    void testCantidadCeroLanzaExcepcion() {
        Inventario movimiento = new Inventario(null, producto, "ENTRADA", 0);

        assertThrows(IllegalArgumentException.class,
                () -> inventarioService.registrarMovimiento(movimiento, "ADMINISTRADOR"),
                "Cantidad 0 debe rechazarse");
    }

    // ------------------------------------------------------------------
    // Prueba 10: Tipo de movimiento invalido lanza excepcion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 10: Tipo de movimiento invalido lanza IllegalArgumentException")
    void testTipoMovimientoInvalido() {
        Inventario movimiento = new Inventario(null, producto, "DEVOLUCION", 5);

        IllegalArgumentException excepcion = assertThrows(IllegalArgumentException.class,
                () -> inventarioService.registrarMovimiento(movimiento, "ADMINISTRADOR"));

        assertTrue(excepcion.getMessage().contains("ENTRADA o SALIDA"));
    }

    // ------------------------------------------------------------------
    // Prueba 11: Listar movimientos retorna lista correcta
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 11: Listar movimientos retorna todos los registros")
    void testListarMovimientos() {
        List<Inventario> movimientos = Arrays.asList(
                new Inventario(1L, producto, "ENTRADA", 100),
                new Inventario(2L, producto, "SALIDA", 30)
        );
        when(inventarioRepository.findAll()).thenReturn(movimientos);

        List<Inventario> resultado = inventarioService.listarMovimientos();

        assertEquals(2, resultado.size());
    }
}
