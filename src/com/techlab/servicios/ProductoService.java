package com.techlab.servicios;

import com.techlab.productos.Producto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductoService {
    private final List<Producto> productos = new ArrayList<>();

    public Producto agregar(Producto p) {
        productos.add(p);
        return p;
    }

    public List<Producto> listar() {
        return productos;
    }

    public Optional<Producto> buscarPorId(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst();
    }

    public List<Producto> buscarPorNombre(String texto) {
        String q = texto.toLowerCase();
        List<Producto> res = new ArrayList<>();
        for (Producto p : productos) {
            if ((p.getNombre() + " " + p.getMarca() + " " + p.getModelo()).toLowerCase().contains(q)) {
                res.add(p);
            }
        }
        return res;
    }

    public boolean eliminar(int id) {
        return productos.removeIf(p -> p.getId() == id);
    }

    public boolean actualizarPrecio(int id, double nuevo) {
        return buscarPorId(id).map(p -> { p.setPrecio(nuevo); return true; }).orElse(false);
    }

    public boolean actualizarStock(int id, int nuevo) {
        if (nuevo < 0) return false;
        return buscarPorId(id).map(p -> { p.setStock(nuevo); return true; }).orElse(false);
    }
}
