
-- ============================================
-- PROYECTO: FRESKO
-- BASE DE DATOS: fresko_db
-- ============================================

CREATE DATABASE IF NOT EXISTS fresko_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE fresko_db;

-- ============================================
-- TABLA: productos
-- ============================================

CREATE TABLE productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10,2) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    imagen VARCHAR(255),
    stock INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- ============================================
-- TABLA: pedidos
-- ============================================

CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    estado ENUM(
        'pendiente',
        'preparado',
        'enviado',
        'entregado',
        'cancelado'
    ) NOT NULL DEFAULT 'pendiente'
) ENGINE=InnoDB;

-- ============================================
-- TABLA: lineas_pedido
-- ============================================

CREATE TABLE lineas_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,

    CONSTRAINT fk_lineas_pedido
        FOREIGN KEY (pedido_id)
        REFERENCES pedidos(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    CONSTRAINT fk_lineas_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,

    CONSTRAINT uq_pedido_producto
        UNIQUE (pedido_id, producto_id)
) ENGINE=InnoDB;
