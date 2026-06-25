-- Creación de la tabla consultas
CREATE TABLE IF NOT EXISTS consultas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_mascota BIGINT NOT NULL,
    id_trabajador BIGINT NOT NULL,
    fecha_consulta DATE NOT NULL,
    hora_consulta TIME NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    diagnostico VARCHAR(500),
    tratamiento VARCHAR(500),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observaciones VARCHAR(500)
);

-- Datos iniciales
INSERT INTO consultas (id_mascota, id_trabajador, fecha_consulta, hora_consulta, motivo, diagnostico, tratamiento, estado, observaciones) VALUES
(1, 1, '2025-01-10', '09:00:00', 'Control anual',            'Paciente sano',       'Vacunación anual',      'COMPLETADA', 'Sin novedades'),
(2, 2, '2025-01-15', '10:30:00', 'Picazón en la piel',       'Dermatitis leve',     'Crema antiinflamatoria','COMPLETADA', 'Revisión en 2 semanas'),
(3, 1, '2025-02-05', '11:00:00', 'Cojera pata trasera',      'Esguince leve',       'Reposo y antiinflamatorio','COMPLETADA', 'Mejoría esperada en 1 semana'),
(4, 5, '2025-03-20', '14:00:00', 'Pérdida de apetito',       NULL,                  NULL,                    'PENDIENTE',  'En espera de resultados'),
(5, 1, '2025-04-01', '09:30:00', 'Esterilización',           'Procedimiento exitoso','Antibiótico post-op',  'COMPLETADA', 'Alta al día siguiente'),
(6, 2, '2025-04-10', '15:00:00', 'Revisión general',         'Sano',                NULL,                    'COMPLETADA', NULL);
