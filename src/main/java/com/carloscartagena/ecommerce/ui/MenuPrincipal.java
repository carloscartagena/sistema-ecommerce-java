package com.carloscartagena.ecommerce.ui;

import com.carloscartagena.ecommerce.model.*;
import com.carloscartagena.ecommerce.service.EcommerceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/**
 * Interfaz de usuario por consola del Sistema E-Commerce.
 */
public class MenuPrincipal {
    private static final Logger logger = LoggerFactory.getLogger(MenuPrincipal.class);
    private final EcommerceService service;
    private final Scanner scanner;
    private boolean ejecutando;

    public MenuPrincipal() {
        this.service = new EcommerceService();
        this.scanner = new Scanner(System.in);
        this.ejecutando = true;
    }

    public void iniciar() {
        mostrarBienvenida();
        while (ejecutando) {
            try {
                if (service.haySesionActiva()) {
                    mostrarMenuPrincipal();
                } else {
                    mostrarMenuLogin();
                }
            } catch (Exception e) {
                System.out.println("\n⚠️  Error: " + e.getMessage());
                logger.error("Error en menú: ", e);
            }
        }
        System.out.println("\n👋 ¡Gracias por usar nuestro E-Commerce! Hasta pronto.");
    }

    // ==================== Menú Login/Registro ====================
    private void mostrarMenuLogin() throws SQLException {
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║     🛒 SISTEMA E-COMMERCE            ║
                ╠══════════════════════════════════════╣
                ║  1. Iniciar Sesión                   ║
                ║  2. Registrarse                      ║
                ║  3. Ver Catálogo (sin login)         ║
                ║  0. Salir                            ║
                ╚══════════════════════════════════════╝
                """);
        System.out.print("  Seleccione una opción: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> iniciarSesion();
            case 2 -> registrarse();
            case 3 -> verCatalogo();
            case 0 -> ejecutando = false;
            default -> System.out.println("  ❌ Opción no válida");
        }
    }

    private void iniciarSesion() throws SQLException {
        System.out.println("\n  ═══ INICIAR SESIÓN ═══");
        System.out.print("  📧 Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("  🔑 Contraseña: ");
        String password = scanner.nextLine().trim();

        if (service.iniciarSesion(email, password)) {
            Cliente cliente = service.getClienteActual();
            System.out.printf("\n  ✅ ¡Bienvenido/a, %s!%n", cliente.getNombreCompleto());
            if (cliente.esAdmin()) {
                System.out.println("  🔐 Acceso de administrador activado");
            }
        } else {
            System.out.println("\n  ❌ Credenciales incorrectas. Intente nuevamente.");
        }
    }

    private void registrarse() throws SQLException {
        System.out.println("\n  ═══ REGISTRO DE NUEVO CLIENTE ═══");
        System.out.print("  Nombre: ");
        String nombre = scanner.nextLine().trim();
        System.out.print("  Apellido: ");
        String apellido = scanner.nextLine().trim();
        System.out.print("  Email: ");
        String email = scanner.nextLine().trim();
        System.out.print("  Contraseña: ");
        String password = scanner.nextLine().trim();
        System.out.print("  Teléfono: ");
        String telefono = scanner.nextLine().trim();
        System.out.print("  Dirección: ");
        String direccion = scanner.nextLine().trim();
        System.out.print("  Ciudad: ");
        String ciudad = scanner.nextLine().trim();

        try {
            service.registrarCliente(nombre, apellido, email, password, telefono, direccion, ciudad);
            System.out.println("\n  ✅ ¡Registro exitoso! Sesión iniciada automáticamente.");
        } catch (IllegalArgumentException e) {
            System.out.println("\n  ❌ " + e.getMessage());
        }
    }

    // ==================== Menú Principal ====================
    private void mostrarMenuPrincipal() throws SQLException {
        Cliente cliente = service.getClienteActual();
        int itemsCarrito = service.contarItemsCarrito();

        System.out.printf("""
                
                ╔══════════════════════════════════════╗
                ║  👤 %s
                ║  🛒 Carrito: %d items
                ╠══════════════════════════════════════╣
                ║  1. 📦 Ver Catálogo                  ║
                ║  2. 🔍 Buscar Productos              ║
                ║  3. 🛒 Mi Carrito                    ║
                ║  4. 💳 Realizar Pedido (Checkout)    ║
                ║  5. 📋 Mis Pedidos                   ║
                ║  6. 👤 Mi Perfil                     ║
                """, cliente.getNombreCompleto(), itemsCarrito);

        if (service.esAdmin()) {
            System.out.println("""
                ║  ─────── ADMINISTRACIÓN ──────────   ║
                ║  7. 📊 Panel de Administración       ║
                """);
        }

        System.out.println("""
                ║  0. 🚪 Cerrar Sesión                 ║
                ╚══════════════════════════════════════╝
                """);
        System.out.print("  Seleccione una opción: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> verCatalogo();
            case 2 -> buscarProductos();
            case 3 -> verCarrito();
            case 4 -> realizarCheckout();
            case 5 -> verMisPedidos();
            case 6 -> verPerfil();
            case 7 -> {
                if (service.esAdmin()) menuAdministracion();
                else System.out.println("  ❌ Acceso denegado");
            }
            case 0 -> {
                service.cerrarSesion();
                System.out.println("\n  ✅ Sesión cerrada correctamente");
            }
            default -> System.out.println("  ❌ Opción no válida");
        }
    }

    // ==================== Catálogo ====================
    private void verCatalogo() throws SQLException {
        System.out.println("\n  ═══════════════════════════════════════════");
        System.out.println("         📦 CATÁLOGO DE PRODUCTOS");
        System.out.println("  ═══════════════════════════════════════════");

        // Mostrar categorías
        List<String[]> categorias = service.listarCategorias();
        System.out.println("\n  Categorías disponibles:");
        for (String[] cat : categorias) {
            System.out.printf("    %s. %s%n", cat[0], cat[1]);
        }
        System.out.println("    0. Todas las categorías");

        System.out.print("\n  Seleccione categoría: ");
        int catId = leerEntero();

        List<Producto> productos;
        if (catId > 0) {
            productos = service.listarProductosPorCategoria(catId);
        } else {
            productos = service.listarProductos();
        }

        mostrarListaProductos(productos);

        if (service.haySesionActiva() && !productos.isEmpty()) {
            System.out.print("\n  ¿Agregar producto al carrito? (ID o 0 para volver): ");
            int productoId = leerEntero();
            if (productoId > 0) {
                agregarAlCarrito(productoId);
            }
        }
    }

    private void buscarProductos() throws SQLException {
        System.out.print("\n  🔍 Ingrese término de búsqueda: ");
        String termino = scanner.nextLine().trim();

        if (termino.isEmpty()) {
            System.out.println("  ❌ Debe ingresar un término de búsqueda");
            return;
        }

        List<Producto> resultados = service.buscarProductos(termino);
        System.out.printf("\n  📋 Resultados para \"%s\" (%d encontrados):%n", termino, resultados.size());
        mostrarListaProductos(resultados);

        if (!resultados.isEmpty() && service.haySesionActiva()) {
            System.out.print("\n  ¿Agregar producto al carrito? (ID o 0 para volver): ");
            int productoId = leerEntero();
            if (productoId > 0) {
                agregarAlCarrito(productoId);
            }
        }
    }

    private void agregarAlCarrito(int productoId) throws SQLException {
        System.out.print("  Cantidad: ");
        int cantidad = leerEntero();
        if (cantidad <= 0) cantidad = 1;

        try {
            service.agregarAlCarrito(productoId, cantidad);
            System.out.println("  ✅ Producto agregado al carrito");
        } catch (Exception e) {
            System.out.println("  ❌ " + e.getMessage());
        }
    }

    // ==================== Carrito ====================
    private void verCarrito() throws SQLException {
        List<ItemCarrito> items = service.obtenerCarrito();

        System.out.println("\n  ═══════════════════════════════════════════");
        System.out.println("             🛒 MI CARRITO");
        System.out.println("  ═══════════════════════════════════════════");

        if (items.isEmpty()) {
            System.out.println("  El carrito está vacío 🛒");
            return;
        }

        System.out.println("  ┌────────────────────────────────┬─────┬────────────┬──────────────┐");
        System.out.println("  │ Producto                        │ Qty │ P.Unitario │   Subtotal   │");
        System.out.println("  ├────────────────────────────────┼─────┼────────────┼──────────────┤");
        for (ItemCarrito item : items) {
            System.out.println("  " + item);
            if (item.excededStock()) {
                System.out.printf("  │ ⚠️  Stock insuficiente (disp: %d)%n", item.getStockDisponible());
            }
        }
        System.out.println("  └────────────────────────────────┴─────┴────────────┴──────────────┘");

        BigDecimal total = service.calcularTotalCarrito();
        System.out.printf("  💰 TOTAL: Bs. %.2f%n", total);

        System.out.println("""
                
                  Opciones:
                  1. Actualizar cantidad
                  2. Eliminar producto
                  3. Vaciar carrito
                  0. Volver
                """);
        System.out.print("  Seleccione: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> {
                System.out.print("  ID del producto: ");
                int prodId = leerEntero();
                System.out.print("  Nueva cantidad: ");
                int cant = leerEntero();
                service.actualizarCantidadCarrito(prodId, cant);
                System.out.println("  ✅ Cantidad actualizada");
            }
            case 2 -> {
                System.out.print("  ID del producto a eliminar: ");
                int prodId = leerEntero();
                service.eliminarDelCarrito(prodId);
                System.out.println("  ✅ Producto eliminado del carrito");
            }
            case 3 -> {
                service.vaciarCarrito();
                System.out.println("  ✅ Carrito vaciado");
            }
        }
    }

    // ==================== Checkout ====================
    private void realizarCheckout() throws SQLException {
        List<ItemCarrito> items = service.obtenerCarrito();
        if (items.isEmpty()) {
            System.out.println("\n  ❌ El carrito está vacío. Agregue productos primero.");
            return;
        }

        BigDecimal total = service.calcularTotalCarrito();
        System.out.println("\n  ═══════════════════════════════════════════");
        System.out.println("            💳 CHECKOUT");
        System.out.println("  ═══════════════════════════════════════════");
        System.out.printf("  Items: %d | Total: Bs. %.2f%n", items.size(), total);

        System.out.print("\n  📍 Dirección de envío: ");
        String direccion = scanner.nextLine().trim();
        System.out.print("  📝 Notas adicionales (Enter para omitir): ");
        String notas = scanner.nextLine().trim();

        System.out.print("\n  ¿Confirmar pedido? (S/N): ");
        String confirmacion = scanner.nextLine().trim().toUpperCase();

        if (confirmacion.equals("S")) {
            try {
                Pedido pedido = service.realizarCheckout(direccion, notas.isEmpty() ? null : notas);
                System.out.printf("""
                        
                          ╔══════════════════════════════════════╗
                          ║     ✅ ¡PEDIDO REALIZADO!            ║
                          ╠══════════════════════════════════════╣
                          ║  Número: #%-6d                     ║
                          ║  Total:  Bs. %-10.2f              ║
                          ║  Estado: %s                     ║
                          ╚══════════════════════════════════════╝
                        """, pedido.getId(), pedido.getTotal(), pedido.getEstado().getDescripcion());
            } catch (Exception e) {
                System.out.println("  ❌ Error en checkout: " + e.getMessage());
            }
        } else {
            System.out.println("  ↩️  Checkout cancelado");
        }
    }

    // ==================== Mis Pedidos ====================
    private void verMisPedidos() throws SQLException {
        List<Pedido> pedidos = service.misPedidos();

        System.out.println("\n  ═══════════════════════════════════════════");
        System.out.println("             📋 MIS PEDIDOS");
        System.out.println("  ═══════════════════════════════════════════");

        if (pedidos.isEmpty()) {
            System.out.println("  No tiene pedidos registrados.");
            return;
        }

        for (Pedido p : pedidos) {
            System.out.println("  " + p);
        }

        System.out.println("\n  Opciones:");
        System.out.println("  1. Ver detalle de pedido");
        System.out.println("  2. Cancelar pedido");
        System.out.println("  0. Volver");
        System.out.print("  Seleccione: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> {
                System.out.print("  Número de pedido: ");
                int id = leerEntero();
                verDetallePedido(id);
            }
            case 2 -> {
                System.out.print("  Número de pedido a cancelar: ");
                int id = leerEntero();
                try {
                    service.cancelarPedido(id);
                    System.out.println("  ✅ Pedido cancelado y stock restaurado");
                } catch (Exception e) {
                    System.out.println("  ❌ " + e.getMessage());
                }
            }
        }
    }

    private void verDetallePedido(int pedidoId) throws SQLException {
        Optional<Pedido> pedidoOpt = service.obtenerPedido(pedidoId);
        if (pedidoOpt.isEmpty()) {
            System.out.println("  ❌ Pedido no encontrado");
            return;
        }

        Pedido pedido = pedidoOpt.get();
        System.out.printf("""
                
                  ╔══════════════════════════════════════╗
                  ║  PEDIDO #%-6d                       ║
                  ╠══════════════════════════════════════╣
                  ║  Cliente: %-25s   ║
                  ║  Estado:  %-15s             ║
                  ║  Fecha:   %s             ║
                  ║  Envío:   %-25s   ║
                  ╠══════════════════════════════════════╣
                """, pedido.getId(), pedido.getClienteNombre(),
                pedido.getEstado().getDescripcion(),
                pedido.getFechaPedido().toLocalDate(),
                pedido.getDireccionEnvio());

        System.out.println("  │ Producto                        │ Qty │ P.Unit     │ Subtotal     │");
        System.out.println("  ├────────────────────────────────┼─────┼────────────┼──────────────┤");
        for (DetallePedido d : pedido.getDetalles()) {
            System.out.println("  " + d);
        }
        System.out.printf("  ╠══════════════════════════════════════════╣%n");
        System.out.printf("  ║  TOTAL: Bs. %-10.2f                  ║%n", pedido.getTotal());
        System.out.printf("  ╚══════════════════════════════════════════╝%n");
    }

    // ==================== Perfil ====================
    private void verPerfil() {
        Cliente c = service.getClienteActual();
        System.out.printf("""
                
                  ═══ 👤 MI PERFIL ═══
                  Nombre:    %s
                  Email:     %s
                  Teléfono:  %s
                  Dirección: %s
                  Ciudad:    %s
                  Rol:       %s
                  Registro:  %s
                """, c.getNombreCompleto(), c.getEmail(), c.getTelefono(),
                c.getDireccion(), c.getCiudad(), c.getRol(),
                c.getFechaRegistro() != null ? c.getFechaRegistro().toLocalDate() : "N/A");
    }

    // ==================== Panel de Administración ====================
    private void menuAdministracion() throws SQLException {
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║     🔐 PANEL DE ADMINISTRACIÓN       ║
                ╠══════════════════════════════════════╣
                ║  1. 📊 Resumen del Sistema           ║
                ║  2. 📦 Gestionar Productos           ║
                ║  3. 📋 Ver Todos los Pedidos         ║
                ║  4. 🔄 Actualizar Estado de Pedido   ║
                ║  5. 👥 Ver Clientes                  ║
                ║  0. ↩️  Volver                        ║
                ╚══════════════════════════════════════╝
                """);
        System.out.print("  Seleccione: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> System.out.println(service.obtenerResumenSistema());
            case 2 -> gestionarProductos();
            case 3 -> {
                List<Pedido> pedidos = service.listarTodosPedidos();
                System.out.println("\n  ═══ TODOS LOS PEDIDOS ═══");
                for (Pedido p : pedidos) {
                    System.out.println("  " + p);
                }
            }
            case 4 -> {
                System.out.print("  ID del pedido: ");
                int pedidoId = leerEntero();
                System.out.println("  Estados: PENDIENTE, CONFIRMADO, EN_PROCESO, ENVIADO, ENTREGADO, CANCELADO");
                System.out.print("  Nuevo estado: ");
                String estado = scanner.nextLine().trim().toUpperCase();
                try {
                    service.actualizarEstadoPedido(pedidoId, Pedido.Estado.valueOf(estado));
                    System.out.println("  ✅ Estado actualizado");
                } catch (Exception e) {
                    System.out.println("  ❌ " + e.getMessage());
                }
            }
            case 5 -> {
                List<Cliente> clientes = service.listarClientes();
                System.out.println("\n  ═══ CLIENTES REGISTRADOS ═══");
                for (Cliente c : clientes) {
                    System.out.println("  " + c);
                }
            }
        }
    }

    private void gestionarProductos() throws SQLException {
        System.out.println("""
                
                  ═══ GESTIÓN DE PRODUCTOS ═══
                  1. Agregar nuevo producto
                  2. Modificar producto
                  3. Eliminar producto
                  0. Volver
                """);
        System.out.print("  Seleccione: ");
        int opcion = leerEntero();

        switch (opcion) {
            case 1 -> {
                System.out.println("\n  ═══ NUEVO PRODUCTO ═══");
                System.out.print("  Nombre: ");
                String nombre = scanner.nextLine().trim();
                System.out.print("  Descripción: ");
                String desc = scanner.nextLine().trim();
                System.out.print("  Precio (Bs.): ");
                BigDecimal precio = new BigDecimal(scanner.nextLine().trim());
                System.out.print("  Stock inicial: ");
                int stock = leerEntero();
                System.out.print("  ID Categoría: ");
                int catId = leerEntero();

                Producto producto = new Producto(nombre, desc, precio, stock, catId);
                service.crearProducto(producto);
                System.out.printf("  ✅ Producto creado con ID: %d%n", producto.getId());
            }
            case 2 -> {
                System.out.print("  ID del producto a modificar: ");
                int id = leerEntero();
                Optional<Producto> pOpt = service.obtenerProducto(id);
                if (pOpt.isEmpty()) {
                    System.out.println("  ❌ Producto no encontrado");
                    return;
                }
                Producto p = pOpt.get();
                System.out.printf("  Nombre actual: %s%n", p.getNombre());
                System.out.print("  Nuevo nombre (Enter para mantener): ");
                String nombre = scanner.nextLine().trim();
                if (!nombre.isEmpty()) p.setNombre(nombre);

                System.out.printf("  Precio actual: Bs. %.2f%n", p.getPrecio());
                System.out.print("  Nuevo precio (Enter para mantener): ");
                String precioStr = scanner.nextLine().trim();
                if (!precioStr.isEmpty()) p.setPrecio(new BigDecimal(precioStr));

                System.out.printf("  Stock actual: %d%n", p.getStock());
                System.out.print("  Nuevo stock (Enter para mantener): ");
                String stockStr = scanner.nextLine().trim();
                if (!stockStr.isEmpty()) p.setStock(Integer.parseInt(stockStr));

                service.actualizarProducto(p);
                System.out.println("  ✅ Producto actualizado");
            }
            case 3 -> {
                System.out.print("  ID del producto a eliminar: ");
                int id = leerEntero();
                service.eliminarProducto(id);
                System.out.println("  ✅ Producto desactivado");
            }
        }
    }

    // ==================== Utilidades ====================
    private void mostrarListaProductos(List<Producto> productos) {
        if (productos.isEmpty()) {
            System.out.println("  No se encontraron productos.");
            return;
        }

        System.out.println("  ┌──────┬─────────────────────────────────────┬──────────────┬───────┐");
        System.out.println("  │  ID  │ Producto                             │    Precio    │ Stock │");
        System.out.println("  ├──────┼─────────────────────────────────────┼──────────────┼───────┤");
        for (Producto p : productos) {
            System.out.printf("  │ %-4d │ %-35s │ Bs. %8.2f │  %-4d │%n",
                    p.getId(), p.getNombre(), p.getPrecio(), p.getStock());
        }
        System.out.println("  └──────┴─────────────────────────────────────┴──────────────┴───────┘");
    }

    private void mostrarBienvenida() {
        System.out.println("""
                
                ╔══════════════════════════════════════════════════════╗
                ║                                                      ║
                ║   🛒  SISTEMA E-COMMERCE v1.0                        ║
                ║   ─────────────────────────────────                  ║
                ║   Java 17 | JDBC | MySQL | HikariCP                  ║
                ║                                                      ║
                ║   Desarrollado por: Carlos Cartagena                  ║
                ║                                                      ║
                ╚══════════════════════════════════════════════════════╝
                """);
    }

    private int leerEntero() {
        try {
            String input = scanner.nextLine().trim();
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
