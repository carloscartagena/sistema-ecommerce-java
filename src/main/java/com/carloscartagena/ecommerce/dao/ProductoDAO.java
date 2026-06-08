package com.carloscartagena.ecommerce.dao;

import com.carloscartagena.ecommerce.config.DatabaseConfig;
import com.carloscartagena.ecommerce.model.Producto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones CRUD de productos.
 */
public class ProductoDAO {
    private static final Logger logger = LoggerFactory.getLogger(ProductoDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    // ==================== CREATE ====================
    public Producto crear(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre, descripcion, precio, stock, categoria_id, imagen_url) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getCategoriaId());
            ps.setString(6, producto.getImagenUrl());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setId(rs.getInt(1));
                }
            }
            logger.info("Producto creado: {} (ID: {})", producto.getNombre(), producto.getId());
            return producto;
        }
    }

    // ==================== READ ====================
    public Optional<Producto> buscarPorId(int id) throws SQLException {
        String sql = """
                SELECT p.*, c.nombre as categoria_nombre 
                FROM productos p 
                LEFT JOIN categorias c ON p.categoria_id = c.id 
                WHERE p.id = ?""";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProducto(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Producto> listarTodos() throws SQLException {
        String sql = """
                SELECT p.*, c.nombre as categoria_nombre 
                FROM productos p 
                LEFT JOIN categorias c ON p.categoria_id = c.id 
                WHERE p.activo = true 
                ORDER BY p.nombre""";

        List<Producto> productos = new ArrayList<>();
        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                productos.add(mapearProducto(rs));
            }
        }
        return productos;
    }

    public List<Producto> listarPorCategoria(int categoriaId) throws SQLException {
        String sql = """
                SELECT p.*, c.nombre as categoria_nombre 
                FROM productos p 
                LEFT JOIN categorias c ON p.categoria_id = c.id 
                WHERE p.categoria_id = ? AND p.activo = true 
                ORDER BY p.nombre""";

        List<Producto> productos = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoriaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }
        return productos;
    }

    public List<Producto> buscar(String termino) throws SQLException {
        String sql = """
                SELECT p.*, c.nombre as categoria_nombre 
                FROM productos p 
                LEFT JOIN categorias c ON p.categoria_id = c.id 
                WHERE p.activo = true AND (p.nombre LIKE ? OR p.descripcion LIKE ? OR c.nombre LIKE ?)
                ORDER BY p.nombre""";

        List<Producto> productos = new ArrayList<>();
        String busqueda = "%" + termino + "%";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, busqueda);
            ps.setString(2, busqueda);
            ps.setString(3, busqueda);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapearProducto(rs));
                }
            }
        }
        return productos;
    }

    // ==================== UPDATE ====================
    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET nombre=?, descripcion=?, precio=?, stock=?, categoria_id=?, imagen_url=?, activo=? WHERE id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getDescripcion());
            ps.setBigDecimal(3, producto.getPrecio());
            ps.setInt(4, producto.getStock());
            ps.setInt(5, producto.getCategoriaId());
            ps.setString(6, producto.getImagenUrl());
            ps.setBoolean(7, producto.isActivo());
            ps.setInt(8, producto.getId());

            int rows = ps.executeUpdate();
            logger.info("Producto actualizado: {} (filas afectadas: {})", producto.getNombre(), rows);
            return rows > 0;
        }
    }

    public boolean actualizarStock(int productoId, int nuevoStock) throws SQLException {
        String sql = "UPDATE productos SET stock = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, nuevoStock);
            ps.setInt(2, productoId);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================
    public boolean eliminar(int id) throws SQLException {
        String sql = "UPDATE productos SET activo = false WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            logger.info("Producto desactivado: ID {} (filas: {})", id, rows);
            return rows > 0;
        }
    }

    // ==================== Utilidades ====================
    public List<String[]> listarCategorias() throws SQLException {
        String sql = "SELECT id, nombre FROM categorias WHERE activa = true ORDER BY nombre";
        List<String[]> categorias = new ArrayList<>();

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                categorias.add(new String[]{String.valueOf(rs.getInt("id")), rs.getString("nombre")});
            }
        }
        return categorias;
    }

    public int contarProductos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM productos WHERE activo = true";

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setStock(rs.getInt("stock"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoriaNombre(rs.getString("categoria_nombre"));
        p.setImagenUrl(rs.getString("imagen_url"));
        p.setActivo(rs.getBoolean("activo"));
        p.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
        Timestamp updTs = rs.getTimestamp("fecha_actualizacion");
        if (updTs != null) p.setFechaActualizacion(updTs.toLocalDateTime());
        return p;
    }
}
