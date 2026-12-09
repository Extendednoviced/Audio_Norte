DROP DATABASE IF EXISTS audionorte_db;
CREATE DATABASE audionorte_db;
USE audionorte_db;

CREATE USER IF NOT EXISTS 'alumno_java'@'localhost' IDENTIFIED BY 'Examen2026';
GRANT SELECT, INSERT, UPDATE, DELETE ON audionorte_db.* TO 'alumno_java'@'localhost';
FLUSH PRIVILEGES;

CREATE TABLE artista (
    codigo VARCHAR(8) PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE orden_audio (
    codigo VARCHAR(8) PRIMARY KEY,
    descripcion VARCHAR(255) NOT NULL,
    cantidad_sesiones INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo_orden VARCHAR(20) NOT NULL,
    artista_codigo VARCHAR(8) NOT NULL,
    FOREIGN KEY (artista_codigo) REFERENCES artista(codigo)
);

CREATE TABLE grabacion (
    orden_codigo VARCHAR(8) PRIMARY KEY,
    pistas INT NOT NULL,
    formato VARCHAR(20) NOT NULL,
    FOREIGN KEY (orden_codigo) REFERENCES orden_audio(codigo) ON DELETE CASCADE
);

CREATE TABLE mezcla (
    orden_codigo VARCHAR(8) PRIMARY KEY,
    genero VARCHAR(20) NOT NULL,
    entrega VARCHAR(20) NOT NULL,
    FOREIGN KEY (orden_codigo) REFERENCES orden_audio(codigo) ON DELETE CASCADE
);

INSERT INTO artista (codigo, nombre, correo) VALUES
('ENT-0001', 'Los Bunkers', 'contacto@losbunkers.cl'),
('ENT-0002', 'Francisca Valenzuela', 'info@franciscavalenzuela.cl');

INSERT INTO orden_audio (codigo, descripcion, cantidad_sesiones, estado, tipo_orden, artista_codigo) VALUES
('AUD-0001', 'Grabación de maqueta EP acústico', 2, 'Pendiente', 'GRABACION', 'ENT-0001'),
('AUD-0002', 'Mezcla final sencillo promocional', 3, 'En proceso', 'MEZCLA', 'ENT-0002');

INSERT INTO grabacion (orden_codigo, pistas, formato) VALUES
('AUD-0001', 10, 'estéreo');

INSERT INTO mezcla (orden_codigo, genero, entrega) VALUES
('AUD-0002', 'instrumental', 'masterizada');

SELECT * FROM artista;
SELECT * FROM orden_audio;
SELECT * FROM grabacion;
SELECT * FROM mezcla;