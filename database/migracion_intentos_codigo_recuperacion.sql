USE loren_nails;

-- Ejecutar una sola vez: permite limitar códigos de recuperación a cinco intentos.
ALTER TABLE recuperacion_password
    ADD COLUMN intentos TINYINT UNSIGNED NOT NULL DEFAULT 0;
