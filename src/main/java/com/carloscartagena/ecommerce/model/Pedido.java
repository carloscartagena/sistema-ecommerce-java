package com.carloscartagena.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Modelo que representa un pedido con sus detalles.
 */
public class Pedido {
    private int id;
    private int clienteId;
    private String clienteNombre;
    private LocalDateTime fechaPedido;
    private Estado estado;
    private BigDecimal subtotal;
    private BigDecimal descuento;
    private BigDecimal total;
    private String direccionEnvio;
    private String notas;
    private LocalDateTime fechaActualizacion;
    private List<DetallePedido> detalles;

    public enum Estado {
        PENDIENTE("Pendiente"),
        CONFIRMADO("Confirmado"),
        EN_PROCESO("En Proceso"),
        ENVIADO("Enviado"),
        ENTREGADO("Entregado"),
        CANCELADO("Cancelado");

        private final String descripcion;

        Estado(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() { return descripcion; }
    }

    public Pedido() {
        this.estado = Estado.PENDIENTE;
        this.subtotal = BigDecimal.ZERO;
        this.descuento = BigDecimal.ZERO;
        this.total = BigDecimal.ZERO;
        this.detalles = new ArrayList<>();
    }

    public Pedido(int clienteId, String direccionEnvio) {
        this();
        this.clienteId = clienteId;
        this.direccionEnvio = direccionEnvio;
    }

    // Métodos de negocio
    public void agregarDetalle(DetallePedido detalle) {
        detalle.setPedidoId(this.id);
        this.detalles.add(detalle);
        recalcularTotales();
    }

    public void recalcularTotales() {
        this.subtotal = detalles.stream()
                .map(DetallePedido::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.total = this.subtotal.subtract(this.descuento != null ? this.descuento : BigDecimal.ZERO);
    }

    public boolean puedeSerCancelado() {
        return this.estado == Estado.PENDIENTE || this.estado == Estado.CONFIRMADO;
    }

    public boolean puedeAvanzarEstado() {
        return this.estado != Estado.ENTREGADO && this.estado != Estado.CANCELADO;
    }

    public Estado getSiguienteEstado() {
        return switch (this.estado) {
            case PENDIENTE -> Estado.CONFIRMADO;
            case CONFIRMADO -> Estado.EN_PROCESO;
            case EN_PROCESO -> Estado.ENVIADO;
            case ENVIADO -> Estado.ENTREGADO;
            default -> null;
        };
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public String getClienteNombre() { return clienteNombre; }
    public void setClienteNombre(String clienteNombre) { this.clienteNombre = clienteNombre; }

    public LocalDateTime getFechaPedido() { return fechaPedido; }
    public void setFechaPedido(LocalDateTime fechaPedido) { this.fechaPedido = fechaPedido; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }

    public BigDecimal getDescuento() { return descuento; }
    public void setDescuento(BigDecimal descuento) {
        this.descuento = descuento;
        recalcularTotales();
    }

    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }

    public String getDireccionEnvio() { return direccionEnvio; }
    public void setDireccionEnvio(String direccionEnvio) { this.direccionEnvio = direccionEnvio; }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }

    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) {
        this.detalles = detalles;
        recalcularTotales();
    }

    @Override
    public String toString() {
        return String.format("| Pedido #%-6d | %-12s | %-15s | Bs. %10.2f | %s |",
                id, estado.getDescripcion(),
                clienteNombre != null ? clienteNombre : "Cliente #" + clienteId,
                total, fechaPedido != null ? fechaPedido.toLocalDate() : "N/A");
    }
}
