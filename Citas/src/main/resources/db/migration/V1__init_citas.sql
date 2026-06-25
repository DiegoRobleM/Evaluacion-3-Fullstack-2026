-- Creacion de la tabla citas (agendamiento de horas)
-- Los datos de prueba se generan con Faker, ver Veterinaria.Citas.config.DataLoader
CREATE TABLE IF NOT EXISTS citas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_mascota BIGINT NOT NULL,
    id_trabajador BIGINT NOT NULL,
    fecha_hora DATETIME NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    estado VARCHAR(20) NOT NULL
);
