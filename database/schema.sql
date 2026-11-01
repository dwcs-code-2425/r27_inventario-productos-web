-- Script de creación de la base de datos del módulo de Gestión de Productos
CREATE DATABASE IF NOT EXISTS inventario_db
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE inventario_db;

CREATE TABLE IF NOT EXISTS producto (
    id_producto  INT AUTO_INCREMENT PRIMARY KEY,
    codigo       VARCHAR(20)   NOT NULL UNIQUE,
    nombre       VARCHAR(100)  NOT NULL,
    descripcion  VARCHAR(255)  NULL,
    precio       DECIMAL(12,2) NOT NULL CHECK (precio >= 0),
    stock        INT           NOT NULL DEFAULT 0 CHECK (stock >= 0),
    fecha_registro TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Usuario de aplicación con privilegios mínimos (no usar root)
CREATE USER IF NOT EXISTS 'inventario_user'@'localhost' IDENTIFIED BY 'Inventario2024*';
GRANT SELECT, INSERT, UPDATE, DELETE ON inventario_db.* TO 'inventario_user'@'localhost';
FLUSH PRIVILEGES;
