-- Creación de la tabla mascotas
CREATE TABLE IF NOT EXISTS mascotas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    especie VARCHAR(50) NOT NULL,
    raza VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    peso DECIMAL(5,2) NOT NULL,
    id_cliente BIGINT NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Datos iniciales (id_cliente hace referencia a los clientes del microservicio Cliente)
INSERT INTO mascotas (nombre, especie, raza, fecha_nacimiento, peso, id_cliente, activo) VALUES
('Firulais',  'Perro', 'Labrador Retriever', '2020-03-15', 28.50, 1, TRUE),
('Michi',     'Gato',  'Siamés',             '2021-07-20', 4.20,  2, TRUE),
('Rocky',     'Perro', 'Pastor Alemán',      '2019-11-05', 35.00, 3, TRUE),
('Luna',      'Gato',  'Persa',              '2022-01-10', 3.80,  4, TRUE),
('Max',       'Perro', 'Golden Retriever',   '2021-05-22', 30.10, 5, TRUE),
('Pelusa',    'Gato',  'Angora',             '2023-02-14', 3.50,  1, TRUE);
