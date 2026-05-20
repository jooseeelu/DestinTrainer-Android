package com.destintrainer.models;

public class Cliente {
    private String id;
    private String nombre;
    private String email;
    private String telefono;
    private long totalSesiones;
    private long nivel; // 1-5

    public Cliente() {}

    public Cliente(String id, String nombre, String email, String telefono,
                   long totalSesiones, long nivel) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.totalSesiones = totalSesiones;
        this.nivel = nivel;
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

    public String getEmail() {
        return email != null ? email : "";
    }

    public String getTelefono() {
        return telefono != null ? telefono : "";
    }

    public long getTotalSesiones() {
        return totalSesiones;
    }

    public long getNivel() {
        return nivel;
    }
}
