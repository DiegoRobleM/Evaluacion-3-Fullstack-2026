-- Creacion de la tabla notificaciones (avisos enviados a clientes)
-- Los datos de prueba se generan con Faker, ver Veterinaria.Notificaciones.config.DataLoader
CREATE TABLE IF NOT EXISTS notificaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente BIGINT NOT NULL,
    titulo VARCHAR(100) NOT NULL,
    mensaje VARCHAR(500) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_creacion DATETIME NOT NULL,
    fecha_envio DATETIME NULL
);
