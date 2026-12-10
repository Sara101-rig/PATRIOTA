-- Alta local de la Camiseta instructor en PATRIOTA.
-- Ejecutar en la base local loren_nails después de copiar las imágenes a static/img.
-- No modifica existencias si las variantes ya existen.
USE loren_nails;

-- Añade la columna para la vista trasera si todavía no existe.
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

INSERT INTO producto
    (referencia, nombre, descripcion, categoria_producto_id, precio, imagen_principal, imagen_secundaria, activo)
SELECT
    'PAT-004',
    'Camiseta instructor',
    'Camiseta azul oscuro con emblema amarillo de instructor.',
    (SELECT id_categoria_producto FROM categoria_producto WHERE nombre = 'Ropa deportiva militar' LIMIT 1),
    30000.00,
    'patriota-camiseta-instructor-frente.png',
    'patriota-camiseta-instructor-espalda.png',
    1
WHERE NOT EXISTS (
    SELECT 1 FROM producto WHERE referencia = 'PAT-004'
);

UPDATE producto
SET imagen_principal = 'patriota-camiseta-instructor-frente.png',
    imagen_secundaria = 'patriota-camiseta-instructor-espalda.png'
WHERE referencia = 'PAT-004' AND nombre = 'Camiseta instructor';

INSERT INTO producto_variante (producto_id_producto, talla, color, existencias, activa)
SELECT p.id_producto, tallas.talla, 'AZUL OSCURO', 0, 1
FROM producto p
CROSS JOIN (
    SELECT 'S' AS talla UNION ALL SELECT 'M' UNION ALL SELECT 'L' UNION ALL SELECT 'XL'
) tallas
WHERE p.referencia = 'PAT-004'
  AND p.nombre = 'Camiseta instructor'
ON DUPLICATE KEY UPDATE activa = 1;