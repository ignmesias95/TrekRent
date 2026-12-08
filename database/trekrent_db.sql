CREATE DATABASE IF NOT EXISTS trekrent_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE trekrent_db;

CREATE TABLE IF NOT EXISTS cliente (
                                       codigo VARCHAR(10) NOT NULL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(30) NOT NULL
    );

CREATE TABLE IF NOT EXISTS arriendo (
                                        codigo VARCHAR(10) NOT NULL PRIMARY KEY,
    cliente_codigo VARCHAR(10) NOT NULL,
    tipo_equipo VARCHAR(20) NOT NULL,
    dias INT NOT NULL,
    tarifa_diaria INT NOT NULL,
    capacidad_personas INT NULL,
    aro INT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'SOLICITADO',
    CONSTRAINT fk_arriendo_cliente FOREIGN KEY (cliente_codigo)
    REFERENCES cliente(codigo)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );

-- Datos de prueba iniciales (idempotente para re-ejecución)
INSERT IGNORE INTO cliente (codigo, nombre, telefono) VALUES
    ('CL-001', 'Camila Soto', '+56987654321'),
    ('CL-002', 'Matías Rojas', '+56912345678');

INSERT IGNORE INTO arriendo (codigo, cliente_codigo, tipo_equipo, dias, tarifa_diaria, capacidad_personas, aro, estado) VALUES
    ('ARR-001', 'CL-001', 'CARPA', 3, 15000, 4, NULL, 'SOLICITADO'),
    ('ARR-002', 'CL-002', 'BICICLETA', 2, 20000, NULL, 29, 'ENTREGADO');                                                                                                                     ('ARR-002', 'CL-002', 'BICICLETA', 2, 20000, NULL, 29, 'ENTREGADO');