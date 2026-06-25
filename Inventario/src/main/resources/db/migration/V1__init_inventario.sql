-- Creacion de la tabla productos (control de stock de insumos)
-- Los datos de prueba se generan con Faker, ver Veterinaria.Inventario.config.DataLoader
CREATE TABLE IF NOT EXISTS productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    categoria VARCHAR(50) NOT NULL,
    stock_actual INT NOT NULL,
    stock_minimo INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);
