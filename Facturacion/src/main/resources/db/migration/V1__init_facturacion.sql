-- Creacion de la tabla facturas (boletas emitidas por consulta)
-- Los datos de prueba se generan con Faker, ver Veterinaria.Facturacion.config.DataLoader
CREATE TABLE IF NOT EXISTS facturas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente BIGINT NOT NULL,
    id_consulta BIGINT NOT NULL UNIQUE,
    id_servicio BIGINT NOT NULL,
    monto_neto DECIMAL(10,2) NOT NULL,
    iva DECIMAL(10,2) NOT NULL,
    monto_total DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL,
    fecha_emision DATE NOT NULL,
    estado VARCHAR(20) NOT NULL
);
