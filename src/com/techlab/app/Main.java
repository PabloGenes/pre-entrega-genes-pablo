package com.techlab.app;

import com.techlab.excepciones.StockInsuficienteException;
import com.techlab.pedidos.Pedido;
import com.techlab.productos.Categoria;
import com.techlab.productos.Producto;
import com.techlab.servicios.PedidoService;
import com.techlab.servicios.ProductoService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in).useLocale(Locale.US);

    public static void main(String[] args) {
        ProductoService productoService = new ProductoService();
        PedidoService pedidoService = new PedidoService(productoService);

        productoService.agregar(new Producto("Placa de Video", "NVIDIA", "RTX 3080", Categoria.COMPONENTE, 599.99, 8, 24));
        productoService.agregar(new Producto("SSD NVMe 1TB", "Samsung", "980 PRO", Categoria.ALMACENAMIENTO, 149.90, 15, 36));
        productoService.agregar(new Producto("Teclado Mecánico", "HyperX", "Alloy Origins", Categoria.PERIFERICO, 89.50, 20, 12));
        productoService.agregar(new Producto("Fuente 650W 80+ Bronze", "Corsair", "CV650", Categoria.FUENTE, 75.00, 12, 24));
        productoService.agregar(new Producto("Motherboard", "ASUS", "TUF B660M-PLUS", Categoria.COMPONENTE, 210.00, 7, 36));
        productoService.agregar(new Producto("Mouse Gamer", "Logitech", "G502 Hero", Categoria.PERIFERICO, 59.99, 25, 18));
        int opcion;
        do {
            mostrarMenu();
            opcion = leerInt("Elija una opción: ");
            switch (opcion) {
                case 1 -> agregarProducto(productoService);
                case 2 -> listarProductos(productoService);
                case 3 -> buscarActualizar(productoService);
                case 4 -> eliminarProducto(productoService);
                case 5 -> crearPedido(productoService, pedidoService);
                case 6 -> listarPedidos(pedidoService);
                case 7 -> System.out.println("¡Hasta luego!");
                default -> System.out.println("Opción inválida.");
            }
            System.out.println();
        } while (opcion != 7);
    }

    private static void mostrarMenu() {
        System.out.println("""
                ================== TECHLAB PC STORE ==================
                1) Agregar producto
                2) Listar productos
                3) Buscar/Actualizar producto
                4) Eliminar producto
                5) Crear un pedido
                6) Listar pedidos
                7) Salir
                =======================================================
                """);
    }

    private static void agregarProducto(ProductoService ps) {
        System.out.println("== Agregar producto ==");
        String nombre = leerStr("Nombre (ej: 'Placa de Video'): ");
        String marca = leerStr("Marca (ej: 'MSI'): ");
        String modelo = leerStr("Modelo (ej: 'B550 Tomahawk'): ");
        Categoria cat = elegirCategoria();
        double precio = leerDouble("Precio (ej: 199.99): ");
        int stock = leerInt("Stock (ej: 10): ");
        int garantia = leerInt("Garantía (meses): ");

        Producto p = new Producto(nombre, marca, modelo, cat, precio, stock, garantia);
        ps.agregar(p);
        System.out.println("Producto agregado: " + p.resumen());
    }

    private static Categoria elegirCategoria() {
        System.out.println("Categorías:");
        for (int i = 0; i < Categoria.values().length; i++) {
            System.out.printf("%d) %s%n", i + 1, Categoria.values()[i]);
        }
        int idx = leerInt("Elija categoría: ") - 1;
        if (idx < 0 || idx >= Categoria.values().length) return Categoria.OTRO;
        return Categoria.values()[idx];
    }

    private static void listarProductos(ProductoService ps) {
        System.out.println("== Listado de productos ==");
        if (ps.listar().isEmpty()) {
            System.out.println("(sin productos)");
            return;
        }
        ps.listar().forEach(p ->
                System.out.printf("#%d | %-12s %-16s %-20s | $%8.2f | stk:%3d | %s | %d m%n",
                        p.getId(), p.getMarca(), p.getModelo(), p.getNombre(),
                        p.getPrecio(), p.getStock(), p.getCategoria(), p.getGarantiaMeses()));
    }

    private static void buscarActualizar(ProductoService ps) {
        System.out.println("== Buscar/Actualizar ==");
        String q = leerStr("Buscar por nombre/marca/modelo o ID (#123): ");
        if (q.startsWith("#")) {
            try {
                int id = Integer.parseInt(q.substring(1));
                ps.buscarPorId(id).ifPresentOrElse(
                        p -> menuActualizar(ps, p.getId()),
                        () -> System.out.println("No existe el producto con id " + id)
                );
            } catch (NumberFormatException e) {
                System.out.println("ID inválido.");
            }
        } else {
            var encontrados = ps.buscarPorNombre(q);
            if (encontrados.isEmpty()) {
                System.out.println("Sin coincidencias.");
                return;
            }
            encontrados.forEach(p -> System.out.println(p.resumen()));
            int idSel = leerInt("Ingrese ID para actualizar (o 0 para salir): ");
            if (idSel != 0) menuActualizar(ps, idSel);
        }
    }

    private static void menuActualizar(ProductoService ps, int id) {
        ps.buscarPorId(id).ifPresentOrElse(p -> {
            System.out.println("Seleccionado: " + p.resumen());
            System.out.println("1) Cambiar precio  2) Cambiar stock  0) Volver");
            int op = leerInt("Opción: ");
            switch (op) {
                case 1 -> {
                    double nuevo = leerDouble("Nuevo precio: ");
                    if (ps.actualizarPrecio(id, nuevo)) System.out.println("Precio actualizado.");
                }
                case 2 -> {
                    int nuevo = leerInt("Nuevo stock: ");
                    if (nuevo < 0) {
                        System.out.println("El stock no puede ser negativo.");
                    } else if (ps.actualizarStock(id, nuevo)) {
                        System.out.println("Stock actualizado.");
                    }
                }
                default -> System.out.println("Volviendo...");
            }
        }, () -> System.out.println("No existe el producto #" + id));
    }

    private static void eliminarProducto(ProductoService ps) {
        int id = leerInt("ID a eliminar: ");
        String conf = leerStr("Confirmar (s/n): ");
        if (conf.equalsIgnoreCase("s")) {
            boolean ok = ps.eliminar(id);
            System.out.println(ok ? "Eliminado." : "No existe el producto.");
        } else {
            System.out.println("Cancelado.");
        }
    }

    private static void crearPedido(ProductoService ps, PedidoService pedSrv) {
        System.out.println("== Crear pedido ==");
        listarProductos(ps);
        int n = leerInt("¿Cuántas líneas tendrá el pedido?: ");
        if (n <= 0) {
            System.out.println("Nada para agregar.");
            return;
        }
        List<int[]> lineas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            int id = leerInt("ID producto (" + i + "/" + n + "): ");
            int cant = leerInt("Cantidad: ");
            lineas.add(new int[]{id, cant});
        }
        try {
            Pedido pedido = pedSrv.crearPedido(lineas);
            System.out.println("Pedido creado con éxito:");
            System.out.println(pedido);
        } catch (StockInsuficienteException e) {
            System.out.println("No se pudo crear el pedido: " + e.getMessage());
        }
    }

    private static void listarPedidos(PedidoService pedSrv) {
        System.out.println("== Pedidos realizados ==");
        var todos = pedSrv.listarPedidos();
        if (todos.isEmpty()) {
            System.out.println("(sin pedidos)");
            return;
        }
        todos.forEach(p -> {
            System.out.println(p);
            System.out.println("----------------------------------------");
        });
    }

    // --- helpers input ---
    private static int leerInt(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String s = sc.nextLine().trim();
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número entero válido.");
            }
        }
    }
    private static double leerDouble(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                String s = sc.nextLine().trim();
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número (use punto para decimales).");
            }
        }
    }
    private static String leerStr(String msg) {
        System.out.print(msg);
        return sc.nextLine().trim();
    }
}
