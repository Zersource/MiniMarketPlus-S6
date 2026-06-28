package com.minimarket.service;

import com.minimarket.model.Producto;
import com.minimarket.model.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    // Solo el CAJERO puede generar ventas
    public Venta generarVenta(Venta venta, String rolUsuario) {
        if (!"CAJERO".equals(rolUsuario)) {
            throw new SecurityException("Solo el cajero puede generar ventas.");
        }

        // Verificar stock suficiente
        Producto producto = productoRepository.findById(venta.getProducto().getId())
                .orElseThrow(() -> new RuntimeException("Producto no encontrado."));

        if (producto.getStock() < venta.getCantidad()) {
            throw new IllegalStateException("Stock insuficiente para completar la venta.");
        }

        // Calcular total
        double total = producto.getPrecio() * venta.getCantidad();
        venta.setTotal(total);

        // Descontar stock
        producto.setStock(producto.getStock() - venta.getCantidad());
        productoRepository.save(producto);

        return ventaRepository.save(venta);
    }

    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }
}
