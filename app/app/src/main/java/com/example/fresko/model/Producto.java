package com.example.fresko.model;

public class Producto {
    private final int id;
    private final String nombre, categoria, imagenUrl;
    private final double precio;
    private final int stock;
    private boolean favorito;

    public Producto(int id, String nombre, String categoria, double precio, int stock, String imagenUrl) {
        this.id = id; this.nombre = nombre; this.categoria = categoria;
        this.precio = precio; this.stock = stock; this.imagenUrl = imagenUrl;
    }
    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public double getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagenUrl() { return imagenUrl; }
    public boolean isFavorito() { return favorito; }
    public void setFavorito(boolean favorito) { this.favorito = favorito; }
}
