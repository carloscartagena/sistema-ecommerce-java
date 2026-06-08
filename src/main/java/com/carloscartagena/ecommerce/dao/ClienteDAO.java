package com.carloscartagena.ecommerce.dao;

import com.carloscartagena.ecommerce.config.DatabaseConfig;
import com.carloscartagena.ecommerce.model.Cliente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO para operaciones CRUD de clientes con autenticación SHA-256.
 */
public class ClienteDAO {
    private static final Logger logger = LoggerFactory.getLogger(ClienteDAO.class);
    private final DatabaseConfig db = DatabaseConfig.getInstance();

    // ==================== Autenticación ====================
    public Optional<Cliente> autenticar(String email, String password) throws SQLException {
        String passwordHash = hashSHA256(password);
        String sql = "SELECT * FROM clientes WHERE email = ? AND password_hash = ? AND activo = true";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cliente cliente = mapearCliente(rs);
                    logger.info("Login exitoso: {}", email);
                    return Optional.of(cliente);
                }
            }
        }
        logger.warn("Intento de login fallido: {}", email);
        return Optional.empty();
    }

    // ==================== CREATE ====================
    public Cliente registrar(Cliente cliente, String password) throws SQLException {
        cliente.setPasswordHash(hashSHA256(password));
        String sql = """
                INSERT INTO clientes (nombre, apellido, email, password_hash, telefono, direccion, ciudad, rol) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getEmail());
            ps.setString(4, cliente.getPasswordHash());
            ps.setString(5, cliente.getTelefono());
            ps.setString(6, cliente.getDireccion());
            ps.setString(7, cliente.getCiudad());
            ps.setString(8, cliente.getRol().name());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setId(rs.getInt(1));
                }
            }
            logger.info("Cliente registrado: {} (ID: {})", cliente.getEmail(), cliente.getId());
            return cliente;
        }
    }

    // ==================== READ ====================
    public Optional<Cliente> buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Cliente> buscarPorEmail(String email) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE email = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCliente(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Cliente> listarTodos() throws SQLException {
        String sql = "SELECT * FROM clientes WHERE activo = true ORDER BY nombre, apellido";
        List<Cliente> clientes = new ArrayList<>();

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                clientes.add(mapearCliente(rs));
            }
        }
        return clientes;
    }

    // ==================== UPDATE ====================
    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, apellido=?, telefono=?, direccion=?, ciudad=? WHERE id=?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getDireccion());
            ps.setString(5, cliente.getCiudad());
            ps.setInt(6, cliente.getId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean cambiarPassword(int clienteId, String nuevaPassword) throws SQLException {
        String sql = "UPDATE clientes SET password_hash = ? WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, hashSHA256(nuevaPassword));
            ps.setInt(2, clienteId);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== DELETE ====================
    public boolean desactivar(int id) throws SQLException {
        String sql = "UPDATE clientes SET activo = false WHERE id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ==================== Utilidades ====================
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE email = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    public int contarClientes() throws SQLException {
        String sql = "SELECT COUNT(*) FROM clientes WHERE activo = true";

        try (Connection conn = db.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    public static String hashSHA256(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al generar hash SHA-256", e);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        c.setEmail(rs.getString("email"));
        c.setPasswordHash(rs.getString("password_hash"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setCiudad(rs.getString("ciudad"));
        c.setRol(Cliente.Rol.valueOf(rs.getString("rol")));
        c.setActivo(rs.getBoolean("activo"));
        c.setFechaRegistro(rs.getTimestamp("fecha_registro").toLocalDateTime());
        return c;
    }
}
