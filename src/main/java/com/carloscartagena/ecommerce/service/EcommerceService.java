package com.carloscartagena.ecommerce.service;

import com.carloscartagena.ecommerce.dao.*;
import com.carloscartagena.ecommerce.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Servicio principal del E-Commerce.
 * Contiene la lógica de negocio para autenticación, carrito, checkout y pedidos.
 */
public class EcommerceService {
    private static final Logger logger = LoggerFactory.getLogger(EcommerceService.class);

    private final ClienteDAO clienteDAO;
    private final ProductoDAO productoDAO;
    private final CarritoDAO carritoDAO;
    private final PedidoDAO pedidoDAO;

    private Cliente clienteActual;

    public EcommerceService() {
        this.clienteDAO = new ClienteDAO();
        this.productoDAO = new ProductoDAO();
        this.carritoDAO = new CarritoDAO();
        this.pedidoDAO = new PedidoDAO();
    }

    // ==================== Autenticación ====================
    public boolean iniciarSesion(String email, String password) throws SQLException {
        Optional<Cliente> cliente = clienteDAO.autenticar(email, password);
        if (cliente.isPresent()) {
            this.clienteActual = cliente.get();
            logger.info("Sesión iniciada: {}", clienteActual.getNombreCompleto());
            return true;
        }
        return false;
    }

    public Cliente registrarCliente(String nombre, String apellido, String email,
                                     String password, String telefono, String direccion, String ciudad) throws SQLException {
        if (clienteDAO.existeEmail(email)) {
            throw new IllegalArgumentException("El email ya está registrado: " + email);
        }

        Cliente nuevo = new Cliente(nombre, apellido, email, null);
        nuevo.setTelefono(telefono);
        nuevo.setDireccion(direccion);
        nuevo.setCiudad(ciudad);

        Cliente registrado = clienteDAO.registrar(nuevo, password);
        this.clienteActual = registrado;
        logger.info("Nuevo cliente registrado: {} ({})", registrado.getNombreCompleto(), email);
        return registrado;
    }

    public void cerrarSesion() {
        if (clienteActual != null) {
            logger.info("Sesión cerrada: {}", clienteActual.getEmail());
            this.clienteActual = null;
        }
    }

    public boolean haySesionActiva() {
        return clienteActual != null;
    }

    public Cliente getClienteActual() {
        return clienteActual;
    }

    public boolean esAdmin() {
        return clienteActual != null && clienteActual.esAdmin();
    }

    // ==================== Catálogo ====================
    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarTodos();
    }

    public List<Producto> listarProductosPorCategoria(int categoriaId) throws SQLException {
        return productoDAO.listarPorCategoria(categoriaId);
    }

    public List<Producto> buscarProductos(String termino) throws SQLException {
        return productoDAO.buscar(termino);
    }

    public Optional<Producto> obtenerProducto(int id) throws SQLException {
        return productoDAO.buscarPorId(id);
    }

    public List<String[]> listarCategorias() throws SQLException {
        return productoDAO.listarCategorias();
    }

    // ==================== Carrito ====================
    public boolean agregarAlCarrito(int productoId, int cantidad) throws SQLException {
        if (clienteActual == null) {
            throw new IllegalStateException("Debe iniciar sesión para agregar al carrito");
        }

        // Validar stock
        Optional<Producto> producto = productoDAO.buscarPorId(productoId);
        if (producto.isEmpty()) {
            throw new IllegalArgumentException("Producto no encontrado: ID " + productoId);
        }

        if (!producto.get().tieneStock(cantidad)) {
            throw new IllegalStateException(
                    String.format("Stock insuficiente para '%s'. Disponible: %d, Solicitado: %d",
                            producto.get().getNombre(), producto.get().getStock(), cantidad));
        }

        return carritoDAO.agregarItem(clienteActual.getId(), productoId, cantidad);
    }

    public List<ItemCarrito> obtenerCarrito() throws SQLException {
        if (clienteActual == null) {
            throw new IllegalStateException("Debe iniciar sesión para ver el carrito");
        }
        return carritoDAO.obtenerCarrito(clienteActual.getId());
    }

    public boolean actualizarCantidadCarrito(int productoId, int nuevaCantidad) throws SQLException {
        if (clienteActual == null) throw new IllegalStateException("Debe iniciar sesión");
        return carritoDAO.actualizarCantidad(clienteActual.getId(), productoId, nuevaCantidad);
    }

    public boolean eliminarDelCarrito(int productoId) throws SQLException {
        if (clienteActual == null) throw new IllegalStateException("Debe iniciar sesión");
        return carritoDAO.eliminarItem(clienteActual.getId(), productoId);
    }

    public boolean vaciarCarrito() throws SQLException {
        if (clienteActual == null) throw new IllegalStateException("Debe iniciar sesión");
        return carritoDAO.vaciarCarrito(clienteActual.getId());
    }

    public int contarItemsCarrito() throws SQLException {
        if (clienteActual == null) return 0;
        return carritoDAO.contarItems(clienteActual.getId());
    }

    public BigDecimal calcularTotalCarrito() throws SQLException {
        List<ItemCarrito> items = obtenerCarrito();
        return items.stream()
                .map(ItemCarrito::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ==================== Checkout (Transaccional) ====================
    public Pedido realizarCheckout(String direccionEnvio, String notas) throws SQLException {
        if (clienteActual == null) {
            throw new IllegalStateException("Debe iniciar sesión para realizar el checkout");
        }

        List<ItemCarrito> items = obtenerCarrito();
        if (items.isEmpty()) {
            throw new IllegalStateException("El carrito está vacío");
        }

        // Validar stock disponible para todos los items
        for (ItemCarrito item : items) {
            if (item.excededStock()) {
                throw new IllegalStateException(
                        String.format("Stock insuficiente para '%s'. Disponible: %d, En carrito: %d",
                                item.getProductoNombre(), item.getStockDisponible(), item.getCantidad()));
            }
        }

        // Crear pedido
        Pedido pedido = new Pedido(clienteActual.getId(), direccionEnvio);
        pedido.setNotas(notas);

        // Convertir items del carrito a detalles del pedido
        for (ItemCarrito item : items) {
            DetallePedido detalle = new DetallePedido(
                    item.getProductoId(),
                    item.getCantidad(),
                    item.getPrecioUnitario()
            );
            detalle.setProductoNombre(item.getProductoNombre());
            pedido.agregarDetalle(detalle);
        }

        pedido.recalcularTotales();

        // Ejecutar transacción (crear pedido + descontar stock)
        Pedido pedidoCreado = pedidoDAO.crearPedido(pedido);

        // Vaciar carrito
        carritoDAO.vaciarCarrito(clienteActual.getId());

        logger.info("Checkout completado - Pedido #{} - Total: Bs. {}",
                pedidoCreado.getId(), pedidoCreado.getTotal());

        return pedidoCreado;
    }

    // ==================== Pedidos ====================
    public List<Pedido> misPedidos() throws SQLException {
        if (clienteActual == null) throw new IllegalStateException("Debe iniciar sesión");
        return pedidoDAO.listarPorCliente(clienteActual.getId());
    }

    public Optional<Pedido> obtenerPedido(int pedidoId) throws SQLException {
        return pedidoDAO.buscarPorId(pedidoId);
    }

    public boolean cancelarPedido(int pedidoId) throws SQLException {
        Optional<Pedido> pedido = pedidoDAO.buscarPorId(pedidoId);
        if (pedido.isEmpty()) {
            throw new IllegalArgumentException("Pedido no encontrado: #" + pedidoId);
        }

        if (!pedido.get().puedeSerCancelado()) {
            throw new IllegalStateException("El pedido no puede ser cancelado en su estado actual: "
                    + pedido.get().getEstado().getDescripcion());
        }

        return pedidoDAO.cancelarPedido(pedidoId);
    }

    // ==================== Admin ====================
    public List<Pedido> listarTodosPedidos() throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return pedidoDAO.listarTodos();
    }

    public boolean actualizarEstadoPedido(int pedidoId, Pedido.Estado nuevoEstado) throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return pedidoDAO.actualizarEstado(pedidoId, nuevoEstado);
    }

    public Producto crearProducto(Producto producto) throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return productoDAO.crear(producto);
    }

    public boolean actualizarProducto(Producto producto) throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return productoDAO.actualizar(producto);
    }

    public boolean eliminarProducto(int productoId) throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return productoDAO.eliminar(productoId);
    }

    public List<Cliente> listarClientes() throws SQLException {
        if (!esAdmin()) throw new IllegalStateException("Se requieren permisos de administrador");
        return clienteDAO.listarTodos();
    }

    // ==================== Estadísticas ====================
    public String obtenerResumenSistema() throws SQLException {
        int totalProductos = productoDAO.contarProductos();
        int totalClientes = clienteDAO.contarClientes();
        int totalPedidos = pedidoDAO.contarPedidos();
        int pedidosPendientes = pedidoDAO.contarPedidosPorEstado(Pedido.Estado.PENDIENTE);

        return String.format("""
                ╔══════════════════════════════════════╗
                ║       RESUMEN DEL SISTEMA            ║
                ╠══════════════════════════════════════╣
                ║  Productos activos:  %-5d           ║
                ║  Clientes:           %-5d           ║
                ║  Total pedidos:      %-5d           ║
                ║  Pedidos pendientes: %-5d           ║
                ╚══════════════════════════════════════╝
                """, totalProductos, totalClientes, totalPedidos, pedidosPendientes);
    }
}
