package com.minimarket.service;

import com.minimarket.model.Inventario;
import com.minimarket.repository.InventarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventarioService {

    @Autowired
    private InventarioRepository inventarioRepository;

    // Solo ADMINISTRADOR o CAJERO pueden registrar movimientos
    public Inventario registrarMovimiento(Inventario movimiento, String rolUsuario) {
        if (!"ADMINISTRADOR".equals(rolUsuario) && !"CAJERO".equals(rolUsuario)) {
            throw new SecurityException("No tiene permisos para registrar movimientos de inventario.");
        }
        if (movimiento.getCantidad() == null || movimiento.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        if (!"ENTRADA".equals(movimiento.getTipoMovimiento()) && !"SALIDA".equals(movimiento.getTipoMovimiento())) {
            throw new IllegalArgumentException("Tipo de movimiento invalido. Use ENTRADA o SALIDA.");
        }
        return inventarioRepository.save(movimiento);
    }

    public List<Inventario> listarMovimientos() {
        return inventarioRepository.findAll();
    }
}
