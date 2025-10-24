package com.techlab.productos;

public class Producto {
    private static int SEQ = 1;

    private final int id;
    private String nombre;
    private String marca;
    private String modelo;
    private Categoria categoria;
    private double precio;
    private int stock;
    private int garantiaMeses;

    public Producto(String nombre, String marca, String modelo, Categoria categoria,
                    double precio, int stock, int garantiaMeses) {
        this.id = SEQ++;
        this.nombre = nombre;
        this.marca = marca;
        this.modelo = modelo;
        this.categoria = categoria;
        this.precio = precio;
        this.stock = stock;
        this.garantiaMeses = garantiaMeses;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public Categoria getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public int getGarantiaMeses() { return garantiaMeses; }

    public void setPrecio(double precio) { this.precio = precio; }
    public void setStock(int stock) { this.stock = stock; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setMarca(String marca) { this.marca = marca; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public void setGarantiaMeses(int garantiaMeses) { this.garantiaMeses = garantiaMeses; }

    public String resumen() {
        return String.format("#%d | %s %s %s | $%.2f | stock: %d | %s | %d meses garantía",
                id, marca, modelo, nombre, precio, stock, categoria, garantiaMeses);
    }
}
