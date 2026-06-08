package com.carloscartagena.ecommerce.dao;

import com.carloscartagena.ecommerce.config.DatabaseConfig;
import com.carloscartagena.ecommerce.model.ItemCarrito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO para operaciones del carrito de compras.
 */
public class CarritoDAO {
    private static final Logger logger = LoggerFactory.getLogger(CarritoDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    // ==================== Agregar al carrito ====================
    public boolean agregarItem(int clienteId, int productoId, int cantidad) throws SQLException {
        String sql = """
                INSERT INTO carrito (cliente_id, producto_id, cantidad) VALUES (?, ?, ?) 
                ON DUPLICATE KEY UPDATE cantidad = cantidad + ?""";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            ps.setInt(2, productoId);
            ps.setInt(3, cantidad);
            ps.setInt(4, cantidad);

            int rows = ps.executeUpdate();
            logger.info("Item agregado al carrito - Cliente: {}, Producto: {}, Cantidad: {}", clienteId, productoId, cantidad);
            return rows > 0;
        }
    }

    // ==================== Listar carrito ====================
    public List<ItemCarrito> obtenerCarrito(int clienteId) throws SQLException {
        String sql = """
                SELECT c.*, p.nombre as producto_nombre, p.precio as precio_unitario, p.stock as stock_disponible 
                FROM carrito c 
                JOIN productos p ON c.producto_id = p.id 
                WHERE c.cliente_id = ? 
                ORDER BY c.fecha_agregado""";

        List<ItemCarrito> items = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemCarrito item = new ItemCarrito();
                    item.setId(rs.getInt("id"));
                    item.setClienteId(rs.getInt("cliente_id"));
                    item.setProductoId(rs.getInt("producto_id"));
                    item.setProductoNombre(rs.getString("producto_nombre"));
                    item.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    item.setCantidad(rs.getInt("cantidad"));
                    item.setStockDisponible(rs.getInt("stock_disponible"));
                    item.setFechaAgregado(rs.getTimestamp("fecha_agregado").toLocalDateTime());
                    items.add(item);
                }
            }
        }
        return items;
    }

    // ==================== Actualizar cantidad ====================
    public boolean actualizarCantidad(int clienteId, int productoId, int nuevaCantidad) throws SQLException {
        if (nuevaCantidad <= 0) {
            return eliminarItem(clienteId, productoId);
        }

        String sql = "UPDATE carrito SET cantidad = ? WHERE cliente_id = ? AND producto_id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, clienteId);
            ps.setInt(3, productoId);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== Eliminar item ====================
    public boolean eliminarItem(int clienteId, int productoId) throws SQLException {
        String sql = "DELETE FROM carrito WHERE cliente_id = ? AND producto_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            ps.setInt(2, productoId);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== Vaciar carrito ====================
    public boolean vaciarCarrito(int clienteId) throws SQLException {
        String sql = "DELETE FROM carrito WHERE cliente_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            int rows = ps.executeUpdate();
            logger.info("Carrito vaciado - Cliente: {}, Items eliminados: {}", clienteId, rows);
            return rows > 0;
        }
    }

    // ==================== Contar items ====================
    public int contarItems(int clienteId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(cantidad), 0) FROM carrito WHERE cliente_id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    // ==================== Verificar stock disponible ====================
    public boolean verificarStockDisponible(int clienteId) throws SQLException {
        List<ItemCarrito> items = obtenerCarrito(clienteId);
        for (ItemCarrito item : items) {
            if (item.excededStock()) {
                return false;
            }
        }
        return !items.isEmpty();
    }
}
