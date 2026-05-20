package com.destintrainer.models;

public class Resena {
    private String id, nombre, texto, estado, hora;
    private long estrellas;

    public Resena() {}

    public Resena(String id, String nombre, long estrellas, String texto, String estado, String hora) {
        this.id = id; this.nombre = nombre; this.estrellas = estrellas;
        this.texto = texto; this.estado = estado; this.hora = hora;
    }

    public String getId() {
        return id;
    }


    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre != null ? nombre : "";
    }

    public long getEstrellas() {
        return estrellas;
    }
    public String getTexto() {
        return texto != null ? texto : "";

    }
    public String getEstado() {
        return estado != null ? estado : "pendiente";
    }
    public String getHora() {
        return hora != null ? hora : "";
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
