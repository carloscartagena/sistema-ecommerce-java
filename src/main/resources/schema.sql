-- ============================================
-- Schema: Sistema E-Commerce
-- Base de datos: ecommerce_db
-- Autor: Carlos Cartagena
-- ============================================

CREATE DATABASE IF NOT EXISTS ecommerce_db;
USE ecommerce_db;

-- ============================================
-- Tabla: categorias
-- ============================================
CREATE TABLE IF NOT EXISTS categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    activa BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Tabla: productos
-- ============================================
CREATE TABLE IF NOT EXISTS productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    categoria_id INT NOT NULL,
    imagen_url VARCHAR(255),
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Tabla: clientes
-- ============================================
CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(64) NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(255),
    ciudad VARCHAR(100),
    rol ENUM('CLIENTE', 'ADMIN') DEFAULT 'CLIENTE',
    activo BOOLEAN DEFAULT TRUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Tabla: pedidos
-- ============================================
CREATE TABLE IF NOT EXISTS pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado ENUM('PENDIENTE', 'CONFIRMADO', 'EN_PROCESO', 'ENVIADO', 'ENTREGADO', 'CANCELADO') DEFAULT 'PENDIENTE',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    descuento DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    direccion_envio VARCHAR(255),
    notas TEXT,
    fecha_actualizacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Tabla: detalle_pedidos
-- ============================================
CREATE TABLE IF NOT EXISTS detalle_pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Tabla: carrito
-- ============================================
CREATE TABLE IF NOT EXISTS carrito (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES productos(id),
    UNIQUE KEY uk_cliente_producto (cliente_id, producto_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================
-- Datos iniciales: Categorías (6)
-- ============================================
INSERT INTO categorias (nombre, descripcion) VALUES
('Electrónica', 'Dispositivos electrónicos y gadgets'),
('Ropa y Moda', 'Vestimenta y accesorios de moda'),
('Hogar y Jardín', 'Artículos para el hogar y jardín'),
('Deportes', 'Equipamiento y ropa deportiva'),
('Libros', 'Libros físicos y digitales'),
('Alimentos', 'Productos alimenticios y bebidas');

-- ============================================
-- Datos iniciales: Productos (15) - Precios en Bs.
-- ============================================
INSERT INTO productos (nombre, descripcion, precio, stock, categoria_id) VALUES
-- Electrónica
('Smartphone Samsung Galaxy A54', 'Teléfono inteligente con cámara de 50MP y 128GB', 2450.00, 25, 1),
('Laptop HP Pavilion 15', 'Laptop con procesador Intel i5, 8GB RAM, 512GB SSD', 6500.00, 10, 1),
('Audífonos Bluetooth JBL', 'Audífonos inalámbricos con cancelación de ruido', 350.00, 50, 1),
-- Ropa y Moda
('Camisa Polo Ralph Lauren', 'Camisa polo de algodón premium', 280.00, 40, 2),
('Jeans Levi''s 501', 'Jeans clásicos de corte recto', 450.00, 30, 2),
('Zapatillas Nike Air Max', 'Zapatillas deportivas con tecnología Air', 890.00, 20, 2),
-- Hogar y Jardín
('Juego de Sábanas 2 Plazas', 'Sábanas de algodón egipcio 400 hilos', 320.00, 35, 3),
('Licuadora Oster Pro', 'Licuadora de 10 velocidades con vaso de vidrio', 480.00, 15, 3),
('Set de Herramientas 50 piezas', 'Kit completo de herramientas para el hogar', 250.00, 25, 3),
-- Deportes
('Pelota de Fútbol Adidas', 'Balón oficial FIFA Quality Pro', 180.00, 45, 4),
('Mancuernas Ajustables 20kg', 'Par de mancuernas con discos intercambiables', 550.00, 12, 4),
-- Libros
('Clean Code - Robert C. Martin', 'Libro sobre buenas prácticas de programación', 150.00, 60, 5),
('El Principito - Saint-Exupéry', 'Edición especial ilustrada', 85.00, 100, 5),
-- Alimentos
('Café Orgánico Yungas 1kg', 'Café de especialidad de los Yungas de Bolivia', 120.00, 80, 6),
('Chocolate Para Ti Premium', 'Tableta de chocolate boliviano 70% cacao', 45.00, 150, 6);

-- ============================================
-- Datos iniciales: Clientes (3) - Password: "password123" en SHA-256
-- ============================================
INSERT INTO clientes (nombre, apellido, email, password_hash, telefono, direccion, ciudad, rol) VALUES
('Carlos', 'Cartagena', 'carlos@email.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '77712345', 'Av. Arce #1234', 'La Paz', 'ADMIN'),
('María', 'González', 'maria@email.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '77654321', 'Calle Sucre #567', 'Cochabamba', 'CLIENTE'),
('Juan', 'Pérez', 'juan@email.com', 'ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', '77898765', 'Av. Banzer #890', 'Santa Cruz', 'CLIENTE');
