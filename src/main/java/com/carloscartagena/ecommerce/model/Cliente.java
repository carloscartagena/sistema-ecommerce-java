package com.carloscartagena.ecommerce.model;

import java.time.LocalDateTime;

/**
 * Modelo que representa un cliente del sistema.
 */
public class Cliente {
    private int id;
    private String nombre;
    private String apellido;
    private String email;
    private String passwordHash;
    private String telefono;
    private String direccion;
    private String ciudad;
    private Rol rol;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    public enum Rol {
        CLIENTE, ADMIN
    }

    public Cliente() {
        this.rol = Rol.CLIENTE;
        this.activo = true;
    }

    public Cliente(String nombre, String apellido, String email, String passwordHash) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.email = email;
        this.passwordHash = passwordHash;
        this.rol = Rol.CLIENTE;
        this.activo = true;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getApellido() { return apellido; }
    public void setApellido(String apellido) { this.apellido = apellido; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public boolean esAdmin() {
        return this.rol == Rol.ADMIN;
    }

    @Override
    public String toString() {
        return String.format("| %-4d | %-25s | %-30s | %-15s | %s |",
                id, getNombreCompleto(), email, ciudad, rol);
    }
}
