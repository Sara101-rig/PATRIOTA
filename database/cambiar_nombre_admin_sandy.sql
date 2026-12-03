USE loren_nails;

START TRANSACTION;

SET @admin_loren_count := (
    SELECT COUNT(*)
    FROM usuario
    WHERE id_rol = 1
      AND LOWER(TRIM(nombre)) = 'loren'
);

UPDATE usuario
SET nombre = 'Sandy'
WHERE id_rol = 1
  AND LOWER(TRIM(nombre)) = 'loren'
  AND @admin_loren_count = 1;

SET @admin_rows_updated := ROW_COUNT();

SELECT
    @admin_loren_count AS administradoras_loren_encontradas,
    @admin_rows_updated AS cuentas_actualizadas,
    CASE
        WHEN @admin_loren_count = 1 AND @admin_rows_updated = 1 THEN 'Nombre cambiado a Sandy'
        WHEN @admin_loren_count = 0 THEN 'No se encontró una administradora llamada Loren; no hubo cambios'
        ELSE 'Hay varias cuentas administradoras llamadas Loren; no hubo cambios'
    END AS resultado;

COMMIT;
