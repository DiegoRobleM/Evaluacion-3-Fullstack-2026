-- Creación de la tabla fichas_medicas
CREATE TABLE IF NOT EXISTS fichas_medicas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_mascota BIGINT NOT NULL UNIQUE,
    id_consulta_ultima BIGINT,
    grupo_sanguineo VARCHAR(10),
    alergias TEXT,
    enfermedades_cronicas TEXT,
    medicamentos_actuales TEXT,
    vacunas TEXT,
    peso_actual DECIMAL(5,2),
    fecha_ultima_actualizacion DATE NOT NULL,
    observaciones_generales TEXT
);

-- Datos iniciales (una ficha por mascota)
INSERT INTO fichas_medicas (id_mascota, id_consulta_ultima, grupo_sanguineo, alergias, enfermedades_cronicas, medicamentos_actuales, vacunas, peso_actual, fecha_ultima_actualizacion, observaciones_generales) VALUES
(1, 1, 'DEA 1.1+', 'Ninguna conocida',   'Ninguna',         'Ninguno',          'Rabia 2025, Moquillo 2025',  28.50, '2025-01-10', 'Paciente sano y activo'),
(2, 2, 'AB',       'Polen',              'Dermatitis',      'Antihistamínico',  'Triple felina 2025',         4.20,  '2025-01-15', 'Seguimiento dermatológico'),
(3, 3, 'DEA 1.1-', 'Ninguna conocida',   'Ninguna',         'Ninguno',          'Rabia 2024, Moquillo 2024',  35.00, '2025-02-05', 'Esguince resuelto'),
(4, 4, 'A',        'Mariscos',           'Ninguna',         'Ninguno',          'Triple felina 2024',         3.80,  '2025-03-20', 'En evaluación por pérdida de apetito'),
(5, 5, 'DEA 1.1+', 'Ninguna conocida',   'Ninguna',         'Antibiótico (post-op)', 'Rabia 2025',           30.10, '2025-04-01', 'Post-esterilización, evolución favorable');
