-- =====================================================================
-- Proyecto: TecnoFix - Sistema de Gestion de Ordenes de Servicio
-- Asignatura: DSY1102 (Evaluacion Final Transversal - EFT)
-- Integrantes: Gaspar Anavalon, Daniel Quiroz
-- Descripcion: Script de creacion de base de datos normalizada y datos
--              iniciales para persistencia mediante JDBC/DAO.
-- =====================================================================


CREATE DATABASE IF NOT EXISTS tecnofix_eft_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tecnofix_eft_db;

DROP TABLE IF EXISTS ordenes_servicio;
DROP TABLE IF EXISTS clientes;

-- 3FN: Datos del cliente en tabla dedicada (evita redundancia y dependencias parciales)
CREATE TABLE clientes (
    rut VARCHAR(15) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

-- 3FN: Orden de servicio asociada a cliente mediante clave foránea rut_cliente
CREATE TABLE ordenes_servicio (
    id_orden VARCHAR(20) PRIMARY KEY,
    fecha_solicitud DATE NOT NULL,
    rut_cliente VARCHAR(15) NOT NULL,
    tipo_mantenimiento VARCHAR(20) NOT NULL, -- CONSOLA o COMPUTADOR
    marca_consola VARCHAR(30) NULL,
    anios_lanzamiento INT NULL,
    cambio_software TINYINT(1) NULL,
    marca_procesador VARCHAR(20) NULL,
    tipo_computador VARCHAR(20) NULL,
    precio_final DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    CONSTRAINT fk_orden_cliente FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
);
