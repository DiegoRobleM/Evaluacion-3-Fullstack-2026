-- ============================================================
--  SCRIPT DE CREACIÓN DE BASES DE DATOS - VETERINARIA
--  Ejecutar en Laragon > HeidiSQL o phpMyAdmin
--  Antes de levantar cualquier microservicio (perfil dev / local)
--
--  Este mismo script se monta como script de inicializacion del
--  contenedor de MySQL en docker-compose.yml (perfil prod en Docker).
-- ============================================================

-- Microservicios originales
CREATE DATABASE IF NOT EXISTS clientes_db       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS mascotas_db        CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS trabajadores_db    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS consultas_db       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS fichas_medicas_db  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Microservicios nuevos (Evaluacion 3)
CREATE DATABASE IF NOT EXISTS servicios_db       CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS inventario_db      CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS citas_db           CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS facturacion_db     CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS notificaciones_db  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
