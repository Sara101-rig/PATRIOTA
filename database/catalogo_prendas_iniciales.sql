-- Datos iniciales de PATRIOTA para las dos prendas aprobadas.
-- Ejecuta este archivo después de migracion_pedidos_loren_nails.sql en la BD loren_nails.
-- Se puede volver a ejecutar: conserva el inventario existente de cada variante.

USE loren_nails;

INSERT INTO categoria_producto (nombre, descripcion, activa)
VALUES ('Ropa deportiva militar', 'Prendas deportivas y tácticas PATRIOTA', 1)
ON DUPLICATE KEY UPDATE activa = 1;

INSERT INTO producto
    (referencia, nombre, descripcion, categoria_producto_id, precio, imagen_principal, activo)
VALUES
    ('PAT-001', 'Camiseta Deportiva', 'Camiseta blanca con franja roja y detalles negros, confeccionada para entrenar.',
     (SELECT id_categoria_producto FROM categoria_producto WHERE nombre = 'Ropa deportiva militar'),
     20000.00, 'pat-001-camiseta-deportiva.png', 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), descripcion = VALUES(descripcion),
    categoria_producto_id = VALUES(categoria_producto_id), precio = VALUES(precio),
    imagen_principal = VALUES(imagen_principal), activo = 1;

INSERT INTO producto
    (referencia, nombre, descripcion, categoria_producto_id, precio, imagen_principal, activo)
VALUES
    ('PAT-002', 'Polo Táctico Militar', 'Polo verde militar de manga larga con mangas estampadas en camuflado.',
     (SELECT id_categoria_producto FROM categoria_producto WHERE nombre = 'Ropa deportiva militar'),
     30000.00, 'pat-002-polo-tactico-militar.png', 1)
ON DUPLICATE KEY UPDATE
    nombre = VALUES(nombre), descripcion = VALUES(descripcion),
    categoria_producto_id = VALUES(categoria_producto_id), precio = VALUES(precio),
    imagen_principal = VALUES(imagen_principal), activo = 1;

INSERT INTO producto_variante (producto_id_producto, talla, color, existencias, activa)
SELECT p.id_producto, tallas.talla, 'ROJO / BLANCO', 0, 1
FROM producto p
CROSS JOIN (SELECT 'S' talla UNION ALL SELECT 'M' UNION ALL SELECT 'L' UNION ALL SELECT 'XL') tallas
WHERE p.referencia = 'PAT-001'
ON DUPLICATE KEY UPDATE activa = 1;

INSERT INTO producto_variante (producto_id_producto, talla, color, existencias, activa)
SELECT p.id_producto, tallas.talla, 'VERDE MILITAR / CAMUFLADO', 0, 1
FROM producto p
CROSS JOIN (SELECT 'S' talla UNION ALL SELECT 'M' UNION ALL SELECT 'L' UNION ALL SELECT 'XL') tallas
WHERE p.referencia = 'PAT-002'
ON DUPLICATE KEY UPDATE activa = 1;
