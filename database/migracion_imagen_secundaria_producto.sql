-- Agrega un segundo ángulo de producto para cambiar la foto al pasar el cursor.
-- Puede ejecutarse más de una vez en la base local loren_nails.
USE loren_nails;

SET @patriota_secondary_image_sql = IF(
    EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'producto'
          AND COLUMN_NAME = 'imagen_secundaria'
    ),
    'SELECT 1',
    'ALTER TABLE producto ADD COLUMN imagen_secundaria VARCHAR(255) NULL AFTER imagen_principal'
);
PREPARE patriota_add_secondary_image FROM @patriota_secondary_image_sql;
EXECUTE patriota_add_secondary_image;
DEALLOCATE PREPARE patriota_add_secondary_image;