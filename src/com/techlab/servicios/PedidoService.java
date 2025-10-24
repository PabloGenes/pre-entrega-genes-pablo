package com.techlab.servicios;

import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.LineaPedido;
import com.techlab.pedidos.Pedido;
import com.techlab.productos.Producto;

import java.util.ArrayList;
import java.util.List;

public class PedidoService {
    private final ProductoService productoService;
    private final List<Pedido> pedidos = new ArrayList<>();

    public PedidoService(ProductoService productoService) {
        this.productoService = productoService;
    }

    public Pedido crearPedido(List<int[]> paresIdCantidad) throws StockInsuficienteException {
        Pedido pedido = new Pedido();

        for (int[] par : paresIdCantidad) {
            int id = par[0], cant = par[1];
            Producto p = productoService.buscarPorId(id)
                    .orElseThrow(() -> new StockInsuficienteException("Producto #" + id + " no existe"));
            if (cant <= 0) throw new StockInsuficienteException("Cantidad inválida para #" + id);
            if (p.getStock() < cant)
                throw new StockInsuficienteException("Stock insuficiente de #" + id + " (" + p.getNombre() + ")");
        }

        for (int[] par : paresIdCantidad) {
            int id = par[0], cant = par[1];
            Producto p = productoService.buscarPorId(id).get();
            p.setStock(p.getStock() - cant);
            pedido.agregarLinea(new LineaPedido(p, cant));
        }

        pedidos.add(pedido);
        return pedido;
    }

    public List<Pedido> listarPedidos() {
        return pedidos;
    }
}
