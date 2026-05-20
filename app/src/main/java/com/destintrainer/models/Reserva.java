package com.destintrainer.models;

public class Reserva {
    private String id, nombre, email, telefono, servicio, fecha, disponibilidad, estado, mensaje, hora;

    public Reserva() {
    }

    public Reserva(String id, String nombre, String email, String telefono,
                   String servicio, String fecha, String disponibilidad,
                   String estado, String mensaje, String hora) {
        this.id = id; this.nombre = nombre; this.email = email;
        this.telefono = telefono; this.servicio = servicio;
        this.fecha = fecha; this.disponibilidad = disponibilidad;
        this.estado = estado; this.mensaje = mensaje; this.hora = hora;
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
    public String getServicio() {
        return servicio != null ? servicio : "";
    }
    public String getFecha() {

        return fecha != null ? fecha : "";
    }
    public String getDisponibilidad() {

        return disponibilidad != null ? disponibilidad : "";
    }
    public String getEstado() {
        return estado != null ? estado : "pendiente";
    }
    public String getMensaje() {
        return mensaje != null ? mensaje : "";
    }
    public String getHora() {
        return hora != null ? hora : "";
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
