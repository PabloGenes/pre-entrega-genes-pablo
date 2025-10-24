package com.techlab.pedidos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Pedido {
    private static int SEQ = 1;

    private final int id;
    private final LocalDateTime fecha;
    private final List<LineaPedido> lineas = new ArrayList<>();

    public Pedido() {
        this.id = SEQ++;
        this.fecha = LocalDateTime.now();
    }

    public int getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public List<LineaPedido> getLineas() { return lineas; }

    public void agregarLinea(LineaPedido lp) { lineas.add(lp); }

    public double total() {
        return lineas.stream().mapToDouble(LineaPedido::subtotal).sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Pedido #" + id + " - " + fecha + "\n");
        for (LineaPedido lp : lineas) sb.append("  ").append(lp).append("\n");
        sb.append(String.format("TOTAL: $%.2f", total()));
        return sb.toString();
    }
}
