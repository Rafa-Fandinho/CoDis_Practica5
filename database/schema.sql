
CREATE DATABASE IF NOT EXISTS mensaxeria
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE mensaxeria;

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS amizades (
    usuario1_id BIGINT NOT NULL,
    usuario2_id BIGINT NOT NULL,

    PRIMARY KEY (usuario1_id, usuario2_id),

    CONSTRAINT fk_amizade_usuario1
    FOREIGN KEY (usuario1_id)
    REFERENCES usuarios(id)
    ON DELETE CASCADE,

    CONSTRAINT fk_amizade_usuario2
    FOREIGN KEY (usuario2_id)
    REFERENCES usuarios(id)
    ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS solicitudes (
    id CHAR(36) PRIMARY KEY,
    emisor_id BIGINT NOT NULL,
    destinatario_id BIGINT NOT NULL,
    momento_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_solicitude_emisor
    FOREIGN KEY (emisor_id)
    REFERENCES usuarios(id)
    ON DELETE CASCADE,

    CONSTRAINT fk_solicitude_destinatario
    FOREIGN KEY (destinatario_id)
    REFERENCES usuarios(id)
    ON DELETE CASCADE,

    INDEX idx_solicitudes_destinatario (destinatario_id)
) ENGINE=InnoDB;
