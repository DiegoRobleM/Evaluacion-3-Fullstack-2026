-- Creación de la tabla trabajadores
CREATE TABLE IF NOT EXISTS trabajadores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    rut VARCHAR(12) NOT NULL UNIQUE,
    cargo VARCHAR(50) NOT NULL,
    especialidad VARCHAR(100),
    telefono VARCHAR(15) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    fecha_contratacion DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Datos iniciales
INSERT INTO trabajadores (nombre, rut, cargo, especialidad, telefono, email, fecha_contratacion, activo) VALUES
('Dr. Roberto Sánchez',   '15234567-8', 'Veterinario',   'Cirugía',              '+56915234567', 'r.sanchez@vet.cl',    '2020-01-15', TRUE),
('Dra. Claudia Herrera',  '16789012-3', 'Veterinaria',   'Dermatología',         '+56916789012', 'c.herrera@vet.cl',    '2020-06-01', TRUE),
('José Morales',          '17890123-4', 'Técnico Vet.',  NULL,                   '+56917890012', 'j.morales@vet.cl',    '2021-03-10', TRUE),
('Sofía Navarro',         '18901234-5', 'Recepcionista', NULL,                   '+56918901234', 's.navarro@vet.cl',    '2022-09-01', TRUE),
('Dr. Miguel Fuentes',    '19012345-6', 'Veterinario',   'Medicina Interna',     '+56919012345', 'm.fuentes@vet.cl',    '2019-08-20', TRUE);
