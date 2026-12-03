-- Ejecutar una sola vez sobre la base de datos que usa PATRIOTA.
-- Guarda el nombre de quien llevará el pedido para mostrarlo al cliente.
ALTER TABLE pedido
    ADD COLUMN conductor_entrega VARCHAR(150) NULL AFTER fecha_entrega_estimada;
