-- Creacion de la tabla servicios (catalogo de tratamientos de la veterinaria)
-- Los datos de prueba NO se cargan aqui: se generan al iniciar la app
-- mediante el DataLoader (Faker), ver Veterinaria.Servicios.config.DataLoader
CREATE TABLE IF NOT EXISTS servicios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(300) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    duracion_minutos INT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);
