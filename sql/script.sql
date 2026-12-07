-- ============================================================
-- Proyecto: servicio de streaming musical
-- Base de datos: MySQL
-- Ejecutar con: mysql -u root -p < sql/script.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS musica_app
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE musica_app;

SET FOREIGN_KEY_CHECKS = 0;

SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE administrador (
    id INT AUTO_INCREMENT PRIMARY KEY,
    correo_electronico VARCHAR(120) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL,
    contrasenia VARCHAR(100) NOT NULL,
    CONSTRAINT uq_administrador_correo UNIQUE (correo_electronico),
    CONSTRAINT uq_administrador_usuario UNIQUE (nombre_usuario)
) ENGINE = InnoDB;

CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    correo_electronico VARCHAR(120) NOT NULL,
    nombre_usuario VARCHAR(50) NOT NULL,
    contrasenia VARCHAR(100) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    fecha_nacimiento DATE NOT NULL,
    nacionalidad VARCHAR(50) NOT NULL,
    cedula VARCHAR(30) NOT NULL,
    avatar VARCHAR(255) NULL,
    saldo DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT uq_usuario_correo UNIQUE (correo_electronico),
    CONSTRAINT uq_usuario_usuario UNIQUE (nombre_usuario),
    CONSTRAINT uq_usuario_cedula UNIQUE (cedula)
) ENGINE = InnoDB;

CREATE TABLE genero (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    CONSTRAINT uq_genero_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE artista (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo ENUM('SOLISTA', 'BANDA') NOT NULL DEFAULT 'SOLISTA',
    CONSTRAINT uq_artista_nombre_tipo UNIQUE (nombre, tipo)
) ENGINE = InnoDB;

CREATE TABLE compositor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    CONSTRAINT uq_compositor_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE album (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    ruta_caratula VARCHAR(255) NULL,
    CONSTRAINT uq_album_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE cancion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    fecha_lanzamiento DATE NOT NULL,
    precio DECIMAL(8, 2) NOT NULL,
    ruta_audio VARCHAR(255) NOT NULL,
    genero_id INT NOT NULL,
    artista_id INT NOT NULL,
    compositor_id INT NOT NULL,
    album_id INT NULL,
    veces_comprada INT NOT NULL DEFAULT 0,
    veces_agregada INT NOT NULL DEFAULT 0,
    CONSTRAINT uq_cancion_nombre_artista UNIQUE (nombre, artista_id),
    CONSTRAINT fk_cancion_genero FOREIGN KEY (genero_id)
        REFERENCES genero (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cancion_artista FOREIGN KEY (artista_id)
        REFERENCES artista (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cancion_compositor FOREIGN KEY (compositor_id)
        REFERENCES compositor (id) ON DELETE RESTRICT,
    CONSTRAINT fk_cancion_album FOREIGN KEY (album_id)
        REFERENCES album (id) ON DELETE SET NULL,
    INDEX idx_cancion_genero (genero_id),
    INDEX idx_cancion_artista (artista_id),
    INDEX idx_cancion_album (album_id)
) ENGINE = InnoDB;

CREATE TABLE lista_reproduccion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    fecha_creacion DATE NOT NULL,
    CONSTRAINT uq_lista_usuario_nombre UNIQUE (usuario_id, nombre),
    CONSTRAINT fk_lista_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    INDEX idx_lista_usuario (usuario_id)
) ENGINE = InnoDB;

CREATE TABLE lista_cancion (
    lista_id INT NOT NULL,
    cancion_id INT NOT NULL,
    PRIMARY KEY (lista_id, cancion_id),
    CONSTRAINT fk_lista_cancion_lista FOREIGN KEY (lista_id)
        REFERENCES lista_reproduccion (id) ON DELETE CASCADE,
    CONSTRAINT fk_lista_cancion_cancion FOREIGN KEY (cancion_id)
        REFERENCES cancion (id) ON DELETE CASCADE,
    INDEX idx_lista_cancion_cancion (cancion_id)
) ENGINE = InnoDB;

CREATE TABLE compra (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    cancion_id INT NOT NULL,
    precio DECIMAL(8, 2) NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT uq_compra_usuario_cancion UNIQUE (usuario_id, cancion_id),
    CONSTRAINT fk_compra_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_compra_cancion FOREIGN KEY (cancion_id)
        REFERENCES cancion (id) ON DELETE RESTRICT,
    INDEX idx_compra_cancion (cancion_id)
) ENGINE = InnoDB;

CREATE TABLE recarga (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    monto DECIMAL(10, 2) NOT NULL,
    fecha DATE NOT NULL,
    tipo ENUM('RECARGA', 'BONO_BIENVENIDA') NOT NULL DEFAULT 'RECARGA',
    CONSTRAINT fk_recarga_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    INDEX idx_recarga_usuario (usuario_id)
) ENGINE = InnoDB;

CREATE TABLE calificacion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    usuario_id INT NOT NULL,
    cancion_id INT NOT NULL,
    valor DECIMAL(2, 1) NOT NULL,
    fecha DATE NOT NULL,
    CONSTRAINT uq_calificacion_usuario_cancion UNIQUE (usuario_id, cancion_id),
    CONSTRAINT chk_calificacion_valor CHECK (valor >= 0.0 AND valor <= 5.0),
    CONSTRAINT fk_calificacion_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_calificacion_cancion FOREIGN KEY (cancion_id)
        REFERENCES cancion (id) ON DELETE CASCADE,
    INDEX idx_calificacion_cancion (cancion_id)
) ENGINE = InnoDB;
