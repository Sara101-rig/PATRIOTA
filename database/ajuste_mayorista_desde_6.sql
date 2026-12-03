-- Ajusta la regla existente de PATRIOTA: desde 6 prendas es venta mayorista.
-- Ejecutar manualmente solo si la tabla regla_venta ya existe en loren_nails.
-- No crea, elimina ni reemplaza tablas o datos.
USE loren_nails;

UPDATE regla_venta
SET cantidad_minima_mayorista = 6
WHERE id_regla = 1;
