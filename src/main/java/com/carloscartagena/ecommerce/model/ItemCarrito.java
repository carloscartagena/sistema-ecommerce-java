package com.carloscartagena.ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo que representa un item en el carrito de compras.
 */
public class ItemCarrito {
    private int id;
    private int clienteId;
    private int productoId;
    private String productoNombre;
    private BigDecimal precioUnitario;
    private int cantidad;
    private int stockDisponible;
    private LocalDateTime fechaAgregado;

    public ItemCarrito() {}

    public ItemCarrito(int clienteId, int productoId, int cantidad) {
        this.clienteId = clienteId;
        this.productoId = productoId;
        this.cantidad = cantidad;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }

    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }

    public String getProductoNombre() { return productoNombre; }
    public void setProductoNombre(String productoNombre) { this.productoNombre = productoNombre; }

    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stockDisponible) { this.stockDisponible = stockDisponible; }

    public LocalDateTime getFechaAgregado() { return fechaAgregado; }
    public void setFechaAgregado(LocalDateTime fechaAgregado) { this.fechaAgregado = fechaAgregado; }

    public BigDecimal getSubtotal() {
        if (precioUnitario != null) {
            return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
        }
        return BigDecimal.ZERO;
    }

    public boolean excededStock() {
        return cantidad > stockDisponible;
    }

    @Override
    public String toString() {
        return String.format("| %-30s | %3d | Bs. %8.2f | Bs. %10.2f |",
                productoNombre != null ? productoNombre : "Producto #" + productoId,
                cantidad, precioUnitario, getSubtotal());
    }
}
