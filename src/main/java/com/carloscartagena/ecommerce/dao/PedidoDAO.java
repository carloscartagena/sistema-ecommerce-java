package com.carloscartagena.ecommerce.dao;

import com.carloscartagena.ecommerce.config.DatabaseConfig;
import com.carloscartagena.ecommerce.model.DetallePedido;
import com.carloscartagena.ecommerce.model.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones de pedidos con soporte transaccional.
 */
public class PedidoDAO {
    private static final Logger logger = LoggerFactory.getLogger(PedidoDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    // ==================== CREATE (Transaccional) ====================
    public Pedido crearPedido(Pedido pedido) throws SQLException {
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            // 1. Insertar pedido
            String sqlPedido = """
                    INSERT INTO pedidos (cliente_id, estado, subtotal, descuento, total, direccion_envio, notas) 
                    VALUES (?, ?, ?, ?, ?, ?, ?)""";

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, pedido.getClienteId());
                ps.setString(2, pedido.getEstado().name());
                ps.setBigDecimal(3, pedido.getSubtotal());
                ps.setBigDecimal(4, pedido.getDescuento());
                ps.setBigDecimal(5, pedido.getTotal());
                ps.setString(6, pedido.getDireccionEnvio());
                ps.setString(7, pedido.getNotas());

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        pedido.setId(rs.getInt(1));
                    }
                }
            }

            // 2. Insertar detalles
            String sqlDetalle = "INSERT INTO detalle_pedidos (pedido_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlDetalle)) {
                for (DetallePedido detalle : pedido.getDetalles()) {
                    ps.setInt(1, pedido.getId());
                    ps.setInt(2, detalle.getProductoId());
                    ps.setInt(3, detalle.getCantidad());
                    ps.setBigDecimal(4, detalle.getPrecioUnitario());
                    ps.setBigDecimal(5, detalle.getSubtotal());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // 3. Actualizar stock de productos
            String sqlStock = "UPDATE productos SET stock = stock - ? WHERE id = ? AND stock >= ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                for (DetallePedido detalle : pedido.getDetalles()) {
                    ps.setInt(1, detalle.getCantidad());
                    ps.setInt(2, detalle.getProductoId());
                    ps.setInt(3, detalle.getCantidad());
                    ps.addBatch();
                }
                int[] results = ps.executeBatch();
                for (int result : results) {
                    if (result == 0) {
                        throw new SQLException("Stock insuficiente para uno de los productos");
                    }
                }
            }

            conn.commit();
            logger.info("Pedido #{} creado exitosamente", pedido.getId());
            return pedido;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
                logger.error("Rollback en creación de pedido: {}", e.getMessage());
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // ==================== READ ====================
    public Optional<Pedido> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT p.*, CONCAT(c.nombre, ' ', c.apellido) as cliente_nombre 
                FROM pedidos p 
                JOIN clientes c ON p.cliente_id = c.id 
                WHERE p.id = ?""";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido pedido = mapearPedido(rs);
                    pedido.setDetalles(obtenerDetalles(pedido.getId()));
                    return Optional.of(pedido);
                }
            }
        }
        return Optional.empty();
    }

    public List<Pedido> listarPorCliente(int clienteId) throws SQLException {
        String sql = """
                SELECT p.*, CONCAT(c.nombre, ' ', c.apellido) as cliente_nombre 
                FROM pedidos p 
                JOIN clientes c ON p.cliente_id = c.id 
                WHERE p.cliente_id = ? 
                ORDER BY p.fecha_pedido DESC""";

        List<Pedido> pedidos = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, clienteId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    pedidos.add(mapearPedido(rs));
                }
            }
        }
        return pedidos;
    }

    public List<Pedido> listarTodos() throws SQLException {
        String sql = """
                SELECT p.*, CONCAT(c.nombre, ' ', c.apellido) as cliente_nombre 
                FROM pedidos p 
                JOIN clientes c ON p.cliente_id = c.id 
                ORDER BY p.fecha_pedido DESC""";

        List<Pedido> pedidos = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                pedidos.add(mapearPedido(rs));
            }
        }
        return pedidos;
    }

    public List<DetallePedido> obtenerDetalles(int pedidoId) throws SQLException {
        String sql = """
                SELECT dp.*, pr.nombre as producto_nombre 
                FROM detalle_pedidos dp 
                JOIN productos pr ON dp.producto_id = pr.id 
                WHERE dp.pedido_id = ?""";

        List<DetallePedido> detalles = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, pedidoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setId(rs.getInt("id"));
                    d.setPedidoId(rs.getInt("pedido_id"));
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setProductoNombre(rs.getString("producto_nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setSubtotal(rs.getBigDecimal("subtotal"));
                    detalles.add(d);
                }
            }
        }
        return detalles;
    }

    // ==================== UPDATE ====================
    public boolean actualizarEstado(int pedidoId, Pedido.Estado nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, pedidoId);

            int rows = ps.executeUpdate();
            logger.info("Pedido #{} - Estado actualizado a: {}", pedidoId, nuevoEstado);
            return rows > 0;
        }
    }

    // ==================== CANCELAR (Transaccional - restaurar stock) ====================
    public boolean cancelarPedido(int pedidoId) throws SQLException {
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            // 1. Obtener detalles para restaurar stock
            List<DetallePedido> detalles = obtenerDetalles(pedidoId);

            // 2. Restaurar stock
            String sqlStock = "UPDATE productos SET stock = stock + ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlStock)) {
                for (DetallePedido detalle : detalles) {
                    ps.setInt(1, detalle.getCantidad());
                    ps.setInt(2, detalle.getProductoId());
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            // 3. Actualizar estado a CANCELADO
            String sqlEstado = "UPDATE pedidos SET estado = 'CANCELADO' WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlEstado)) {
                ps.setInt(1, pedidoId);
                ps.executeUpdate();
            }

            conn.commit();
            logger.info("Pedido #{} cancelado y stock restaurado", pedidoId);
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
                logger.error("Rollback en cancelación de pedido #{}: {}", pedidoId, e.getMessage());
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    // ==================== Estadísticas ====================
    public int contarPedidos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos";
        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public int contarPedidosPorEstado(Pedido.Estado estado) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pedidos WHERE estado = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Pedido mapearPedido(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setId(rs.getInt("id"));
        p.setClienteId(rs.getInt("cliente_id"));
        p.setClienteNombre(rs.getString("cliente_nombre"));
        p.setFechaPedido(rs.getTimestamp("fecha_pedido").toLocalDateTime());
        p.setEstado(Pedido.Estado.valueOf(rs.getString("estado")));
        p.setSubtotal(rs.getBigDecimal("subtotal"));
        p.setDescuento(rs.getBigDecimal("descuento"));
        p.setTotal(rs.getBigDecimal("total"));
        p.setDireccionEnvio(rs.getString("direccion_envio"));
        p.setNotas(rs.getString("notas"));
        Timestamp updTs = rs.getTimestamp("fecha_actualizacion");
        if (updTs != null) p.setFechaActualizacion(updTs.toLocalDateTime());
        return p;
    }
}
