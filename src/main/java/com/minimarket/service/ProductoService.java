package com.minimarket.service;

import com.minimarket.model.Producto;
import com.minimarket.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    // Solo el rol ADMINISTRADOR puede modificar productos
    public Producto actualizarProducto(Long id, Producto datosNuevos, String rolUsuario) {
        if (!"ADMINISTRADOR".equals(rolUsuario)) {
            throw new SecurityException("Solo el administrador puede modificar productos.");
        }
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con id: " + id));
        producto.setNombre(datosNuevos.getNombre());
        producto.setPrecio(datosNuevos.getPrecio());
        producto.setStock(datosNuevos.getStock());
        return productoRepository.save(producto);
    }

    public Producto guardarProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public void eliminarProducto(Long id) {
        productoRepository.deleteById(id);
    }
}
