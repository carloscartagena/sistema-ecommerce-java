# 🛒 Sistema E-Commerce - Java

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-3.9-C71A36?style=for-the-badge&logo=apache-maven&logoColor=white)
![HikariCP](https://img.shields.io/badge/HikariCP-5.1.0-green?style=for-the-badge)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

## 📋 Descripción

Sistema de comercio electrónico completo desarrollado en **Java 17** con acceso a datos mediante **JDBC**, base de datos **MySQL** y pool de conexiones **HikariCP**. Incluye gestión completa de catálogo, carrito de compras, procesamiento de pedidos y panel de administración.

## ✨ Características

### 🔐 Autenticación y Seguridad
- Registro e inicio de sesión de clientes
- Hash de contraseñas con **SHA-256**
- Roles de usuario (CLIENTE / ADMIN)
- Control de acceso a funcionalidades de administración

### 📦 Catálogo de Productos
- Listado por categorías (6 categorías)
- Búsqueda por nombre, descripción y categoría
- 15 productos precargados con precios en Bolivianos (Bs.)
- Gestión de stock en tiempo real

### 🛒 Carrito de Compras
- Agregar/eliminar productos
- Actualizar cantidades
- Validación de stock disponible
- Cálculo automático de totales

### 💳 Procesamiento de Pedidos
- Checkout transaccional (atomicidad garantizada)
- Descuento automático de stock
- Estados del pedido: PENDIENTE → CONFIRMADO → EN_PROCESO → ENVIADO → ENTREGADO
- Cancelación con restauración de stock

### 🔐 Panel de Administración
- Resumen del sistema (dashboard)
- CRUD completo de productos
- Gestión de estados de pedidos
- Listado de clientes

## 🏗️ Arquitectura

```
src/main/java/com/carloscartagena/ecommerce/
├── Main.java                    # Punto de entrada
├── config/
│   └── DatabaseConfig.java      # Singleton HikariCP
├── model/
│   ├── Producto.java            # Modelo de producto
│   ├── Cliente.java             # Modelo de cliente
│   ├── Pedido.java              # Modelo de pedido con estados
│   ├── DetallePedido.java       # Línea de detalle
│   └── ItemCarrito.java         # Item del carrito
├── dao/
│   ├── ProductoDAO.java         # CRUD + búsqueda
│   ├── ClienteDAO.java          # CRUD + autenticación SHA-256
│   ├── PedidoDAO.java           # Transacciones
│   └── CarritoDAO.java          # Operaciones del carrito
├── service/
│   └── EcommerceService.java    # Lógica de negocio
└── ui/
    └── MenuPrincipal.java       # Interfaz de consola
```

## 🛠️ Tecnologías

| Tecnología | Versión | Uso |
|------------|---------|-----|
| Java | 17 | Lenguaje principal |
| MySQL | 8.0+ | Base de datos |
| mysql-connector-j | 8.2.0 | Driver JDBC |
| HikariCP | 5.1.0 | Pool de conexiones |
| Logback | 1.4.14 | Logging |
| JUnit 5 | 5.10.1 | Testing |
| Maven | 3.9+ | Build system |

## 🚀 Instalación y Configuración

### Prerrequisitos
- Java 17+
- MySQL 8.0+
- Maven 3.9+

### 1. Clonar el repositorio
```bash
git clone https://github.com/carloscartagena/sistema-ecommerce-java.git
cd sistema-ecommerce-java
```

### 2. Configurar la base de datos
```bash
mysql -u root -p < src/main/resources/schema.sql
```

### 3. Configurar conexión
Editar `src/main/resources/database.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/ecommerce_db
db.username=root
db.password=tu_password
```

### 4. Compilar y ejecutar
```bash
mvn clean compile exec:java -Dexec.mainClass="com.carloscartagena.ecommerce.Main"
```

## 👤 Usuarios de Prueba

| Email | Contraseña | Rol |
|-------|-----------|-----|
| carlos@email.com | password123 | ADMIN |
| maria@email.com | password123 | CLIENTE |
| juan@email.com | password123 | CLIENTE |

## 📊 Base de Datos

### Esquema
- **categorias** - 6 categorías de productos
- **productos** - 15 productos con precios en Bs.
- **clientes** - Usuarios con autenticación
- **pedidos** - Órdenes de compra
- **detalle_pedidos** - Líneas de cada pedido
- **carrito** - Carrito persistente por cliente

## 📝 Patrones de Diseño

- **Singleton** - DatabaseConfig (pool de conexiones)
- **DAO Pattern** - Separación de acceso a datos
- **Service Layer** - Lógica de negocio centralizada
- **MVC** - Separación de responsabilidades

## 👨‍💻 Autor

**Carlos Cartagena**

- GitHub: [@carloscartagena](https://github.com/carloscartagena)

## 📄 Licencia

Este proyecto está bajo la Licencia MIT.
