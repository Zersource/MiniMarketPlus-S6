package com.minimarket;

import com.minimarket.model.Producto;
import com.minimarket.model.Usuario;
import com.minimarket.model.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.VentaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas unitarias - VentaService")
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaService ventaService;

    private Producto producto;
    private Usuario cajero;
    private Usuario cliente;

    @BeforeEach
    void setUp() {
        producto = new Producto(1L, "Aceite", 2500.0, 20);
        cajero = new Usuario(1L, "cajero@minimarket.cl", "pass", "CAJERO");
        cliente = new Usuario(2L, "cliente@minimarket.cl", "pass", "CLIENTE");
    }

    // ------------------------------------------------------------------
    // Prueba 18: CAJERO genera venta exitosamente con stock suficiente
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 18: CAJERO genera venta correctamente")
    void testCajeroGeneraVentaExitosa() {
        Venta venta = new Venta(null, cajero, producto, 3, null);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(any(Producto.class))).thenReturn(producto);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setId(1L);
            return v;
        });

        Venta resultado = ventaService.generarVenta(venta, "CAJERO");

        assertNotNull(resultado, "La venta no debe ser null");
        assertEquals(7500.0, resultado.getTotal(), 0.01, "El total debe ser 3 * 2500 = 7500");
        assertEquals(17, producto.getStock(), "El stock debe reducirse de 20 a 17");
        verify(ventaRepository, times(1)).save(venta);
    }

    // ------------------------------------------------------------------
    // Prueba 19: ADMINISTRADOR NO puede generar ventas
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 19: ADMINISTRADOR no puede generar ventas")
    void testAdministradorNoPuedeGenerarVenta() {
        Venta venta = new Venta(null, cajero, producto, 2, null);

        SecurityException excepcion = assertThrows(SecurityException.class,
                () -> ventaService.generarVenta(venta, "ADMINISTRADOR"),
                "Debe rechazar al administrador en ventas");

        assertTrue(excepcion.getMessage().contains("cajero"));
        verify(ventaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 20: CLIENTE no puede generar ventas
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 20: CLIENTE no puede generar ventas")
    void testClienteNoPuedeGenerarVenta() {
        Venta venta = new Venta(null, cliente, producto, 1, null);

        assertThrows(SecurityException.class,
                () -> ventaService.generarVenta(venta, "CLIENTE"));

        verify(ventaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 21: Stock insuficiente lanza IllegalStateException
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 21: Venta rechazada por stock insuficiente")
    void testVentaConStockInsuficiente() {
        Venta venta = new Venta(null, cajero, producto, 25, null); // pide 25, hay 20

        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));

        IllegalStateException excepcion = assertThrows(IllegalStateException.class,
                () -> ventaService.generarVenta(venta, "CAJERO"),
                "Debe lanzar excepcion si el stock es insuficiente");

        assertTrue(excepcion.getMessage().contains("insuficiente"));
        verify(ventaRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 22: Producto inexistente en venta lanza RuntimeException
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 22: Venta con producto inexistente lanza RuntimeException")
    void testVentaProductoInexistente() {
        Producto productoFalso = new Producto(99L, "X", 100.0, 10);
        Venta venta = new Venta(null, cajero, productoFalso, 1, null);

        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> ventaService.generarVenta(venta, "CAJERO"));
    }

    // ------------------------------------------------------------------
    // Prueba 23: Listar ventas retorna lista completa
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 23: Listar ventas retorna todos los registros")
    void testListarVentas() {
        List<Venta> ventas = Arrays.asList(
                new Venta(1L, cajero, producto, 2, 5000.0),
                new Venta(2L, cajero, producto, 1, 2500.0)
        );
        when(ventaRepository.findAll()).thenReturn(ventas);

        List<Venta> resultado = ventaService.listarVentas();

        assertEquals(2, resultado.size());
        assertEquals(5000.0, resultado.get(0).getTotal(), 0.01);
    }
}
