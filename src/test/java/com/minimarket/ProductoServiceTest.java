package com.minimarket;

import com.minimarket.model.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.ProductoService;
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
@DisplayName("Pruebas unitarias - ProductoService")
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoService productoService;

    private Producto productoExistente;

    @BeforeEach
    void setUp() {
        productoExistente = new Producto(1L, "Leche", 1500.0, 50);
    }

    // ------------------------------------------------------------------
    // Prueba 1: ADMINISTRADOR puede modificar un producto (escenario exitoso)
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 1: ADMINISTRADOR actualiza producto correctamente")
    void testAdministradorPuedeActualizarProducto() {
        Producto datosNuevos = new Producto("Leche Descremada", 1800.0, 40);

        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoExistente));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto resultado = productoService.actualizarProducto(1L, datosNuevos, "ADMINISTRADOR");

        assertNotNull(resultado, "El producto actualizado no debe ser null");
        assertEquals("Leche Descremada", resultado.getNombre(), "El nombre debe actualizarse");
        assertEquals(1800.0, resultado.getPrecio(), "El precio debe actualizarse");
        assertEquals(40, resultado.getStock(), "El stock debe actualizarse");
        verify(productoRepository, times(1)).save(any(Producto.class));
    }

    // ------------------------------------------------------------------
    // Prueba 2: CAJERO NO puede modificar un producto (escenario de error)
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 2: CAJERO no tiene permiso para actualizar producto")
    void testCajeroNoPuedeActualizarProducto() {
        Producto datosNuevos = new Producto("Leche Descremada", 1800.0, 40);

        SecurityException excepcion = assertThrows(SecurityException.class,
                () -> productoService.actualizarProducto(1L, datosNuevos, "CAJERO"),
                "Debe lanzar SecurityException cuando el rol no es ADMINISTRADOR");

        assertTrue(excepcion.getMessage().contains("administrador"),
                "El mensaje debe mencionar al administrador");
        verify(productoRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 3: CLIENTE NO puede modificar un producto
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 3: CLIENTE no tiene permiso para actualizar producto")
    void testClienteNoPuedeActualizarProducto() {
        Producto datosNuevos = new Producto("Leche", 1600.0, 30);

        assertThrows(SecurityException.class,
                () -> productoService.actualizarProducto(1L, datosNuevos, "CLIENTE"));

        verify(productoRepository, never()).findById(any());
        verify(productoRepository, never()).save(any());
    }

    // ------------------------------------------------------------------
    // Prueba 4: Listar todos los productos
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 4: Listar productos retorna lista completa")
    void testListarProductos() {
        List<Producto> listaEsperada = Arrays.asList(
                new Producto(1L, "Leche", 1500.0, 50),
                new Producto(2L, "Pan", 800.0, 100)
        );
        when(productoRepository.findAll()).thenReturn(listaEsperada);

        List<Producto> resultado = productoService.listarProductos();

        assertEquals(2, resultado.size(), "Debe retornar 2 productos");
        assertEquals("Leche", resultado.get(0).getNombre());
    }

    // ------------------------------------------------------------------
    // Prueba 5: Buscar producto por ID inexistente lanza excepcion
    // ------------------------------------------------------------------
    @Test
    @DisplayName("Prueba 5: Actualizar producto inexistente lanza RuntimeException")
    void testActualizarProductoInexistente() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        Producto datosNuevos = new Producto("X", 100.0, 1);

        assertThrows(RuntimeException.class,
                () -> productoService.actualizarProducto(99L, datosNuevos, "ADMINISTRADOR"),
                "Debe lanzar excepcion si el producto no existe");
    }
}
