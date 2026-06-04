package com.tuapp.gastosvehiculo.models;

public class Vehiculo {
    private int id;
    private String nombre;
    private String placa;
    private String tipo; // "Carro" o "Moto"
    private String color;
    private String marca;
    private String modelo;
    private long fechaRegistro;

    public Vehiculo() {}

    public Vehiculo(String nombre, String placa, String tipo, String color, String marca, String modelo) {
        this.nombre = nombre;
        this.placa = placa;
        this.tipo = tipo;
        this.color = color;
        this.marca = marca;
        this.modelo = modelo;
        this.fechaRegistro = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public long getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(long fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getEmoji() {
        return tipo != null && tipo.equals("Moto") ? "🏍️" : "🚗";
    }
}