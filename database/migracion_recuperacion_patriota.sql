USE loren_nails;

-- Almacena hashes de tokens de recuperación. Los tokens vencen a los 30 minutos
-- y se invalidan al usarse. El script no modifica usuarios ni datos existentes.
CREATE TABLE IF NOT EXISTS recuperacion_password (
    id_recuperacion INT NOT NULL AUTO_INCREMENT,
    usuario_id_usuario INT NOT NULL,
    token_hash CHAR(64) NOT NULL,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expira_en DATETIME NOT NULL,
    usado_en DATETIME NULL,
    intentos TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (id_recuperacion),
    UNIQUE KEY uq_recuperacion_token (token_hash),
    KEY idx_recuperacion_usuario (usuario_id_usuario, usado_en, expira_en),
    CONSTRAINT fk_recuperacion_usuario FOREIGN KEY (usuario_id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
