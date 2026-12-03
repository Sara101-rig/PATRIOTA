USE loren_nails;

-- Guarda evidencia de la aceptación explícita dada durante el registro.
-- Ejecutar una sola vez antes de habilitar los nuevos registros.
ALTER TABLE usuario
    ADD COLUMN autorizacion_datos_en DATETIME NULL,
    ADD COLUMN autorizacion_datos_version VARCHAR(30) NULL;
