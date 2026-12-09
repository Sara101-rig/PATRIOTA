-- Ejecutar con el esquema de PATRIOTA seleccionado en MySQL Workbench.
-- Amplía la columna para que acepte valores monetarios con dos decimales
-- (por ejemplo, 80.00), incluso si la tabla ya existía con un tipo más pequeño.
SELECT DATABASE() AS esquema_seleccionado;

ALTER TABLE regla_venta
    MODIFY COLUMN descuento_mayorista_por_prenda DECIMAL(10,2) NULL;

SHOW COLUMNS FROM regla_venta LIKE 'descuento_mayorista_por_prenda';
