package com.techlab.pedidos;

import com.techlab.productos.Producto;

public class LineaPedido {
    private final Producto producto;
    private final int cantidad;

    public LineaPedido(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double subtotal() { return producto.getPrecio() * cantidad; }

    @Override
    public String toString() {
        return String.format("x%d  %-30s  $%.2f  Subtotal: $%.2f",
                cantidad,
                (producto.getMarca() + " " + producto.getModelo() + " " + producto.getNombre()),
                producto.getPrecio(),
                subtotal());
    }
}
