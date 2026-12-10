

USE loren_nails;

-- Roles actuales: 1=Admin, 2=Empleado, 3=Cliente.
-- Se conserva el ID 2 para no romper las relaciones existentes.
UPDATE rol
SET nombre = 'Vendedor',
    descripcion = 'Gestiona pedidos, cotizaciones y fechas de entrega'
WHERE id_rol = 2
  AND LOWER(nombre) IN ('empleado', 'vendedor');

-- Configuración comercial. El descuento queda NULL hasta que se confirme
-- el valor mayorista (por prenda); el mínimo acordado es de 6 unidades.
CREATE TABLE IF NOT EXISTS regla_venta (
    id_regla TINYINT NOT NULL,
    cantidad_minima_mayorista INT NOT NULL DEFAULT 6,
    descuento_mayorista_por_prenda DECIMAL(10,2) NULL,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_regla)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO regla_venta
    (id_regla, cantidad_minima_mayorista, descuento_mayorista_por_prenda)
VALUES (1, 6, NULL)
ON DUPLICATE KEY UPDATE id_regla = regla_venta.id_regla;

-- Categorías propias del nuevo catálogo. Se separan de las categorías antiguas
-- de uñas para no mezclar información de Loren Nails.
CREATE TABLE IF NOT EXISTS categoria_producto (
    id_categoria_producto INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activa TINYINT NOT NULL DEFAULT 1,
    PRIMARY KEY (id_categoria_producto),
    UNIQUE KEY uq_categoria_producto_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Catálogo comercial. La referencia se guarda como texto para conservar
-- ceros iniciales si una referencia como 001 llega a utilizarse.
CREATE TABLE IF NOT EXISTS producto (
    id_producto INT NOT NULL AUTO_INCREMENT,
    referencia VARCHAR(30) NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion TEXT NULL,
    categoria_producto_id INT NULL,
    precio DECIMAL(10,2) NOT NULL,
    imagen_principal VARCHAR(255) NULL,
    imagen_secundaria VARCHAR(255) NULL,
    activo TINYINT NOT NULL DEFAULT 1,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actualizado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id_producto),
    UNIQUE KEY uq_producto_referencia (referencia),
    KEY idx_producto_categoria (categoria_producto_id),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_producto_id)
        REFERENCES categoria_producto (id_categoria_producto)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Talla y color son variantes del producto. El precio se mantiene en producto,
-- de modo que no cambia por talla o color. El stock se controla por variante.
CREATE TABLE IF NOT EXISTS producto_variante (
    id_variante INT NOT NULL AUTO_INCREMENT,
    producto_id_producto INT NOT NULL,
    talla VARCHAR(20) NOT NULL,
    color VARCHAR(40) NOT NULL,
    existencias INT NOT NULL DEFAULT 0,
    activa TINYINT NOT NULL DEFAULT 1,
    PRIMARY KEY (id_variante),
    UNIQUE KEY uq_producto_talla_color
        (producto_id_producto, talla, color),
    KEY idx_variante_busqueda (color, talla),
    CONSTRAINT fk_variante_producto FOREIGN KEY (producto_id_producto)
        REFERENCES producto (id_producto)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pedido: el total debe calcularlo y validarlo el servidor, nunca confiar
-- en los importes enviados por el navegador. estado_seguimiento solo expone
-- ENVIADO/ENTREGADO; estado_pedido permite la gestión interna previa.
CREATE TABLE IF NOT EXISTS pedido (
    id_pedido INT NOT NULL AUTO_INCREMENT,
    cliente_id_usuario INT NOT NULL,
    vendedor_id_usuario INT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_venta ENUM('DETAL','MAYORISTA') NOT NULL DEFAULT 'DETAL',
    estado_pedido VARCHAR(30) NOT NULL DEFAULT 'RECIBIDO',
    estado_seguimiento ENUM('ENVIADO','ENTREGADO') NULL,
    metodo_pago ENUM('CONTRAENTREGA') NOT NULL DEFAULT 'CONTRAENTREGA',
    pago_estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    descuento_total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    costo_envio DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    fecha_entrega_estimada DATE NULL,
    enviado_en DATETIME NULL,
    entregado_en DATETIME NULL,
    destinatario VARCHAR(150) NOT NULL,
    telefono_entrega VARCHAR(30) NOT NULL,
    direccion_entrega VARCHAR(255) NOT NULL,
    ciudad_entrega VARCHAR(100) NULL,
    indicaciones_entrega VARCHAR(255) NULL,
    observaciones TEXT NULL,
    PRIMARY KEY (id_pedido),
    KEY idx_pedido_cliente_fecha (cliente_id_usuario, fecha_pedido),
    KEY idx_pedido_vendedor_estado (vendedor_id_usuario, estado_pedido),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_pedido_vendedor FOREIGN KEY (vendedor_id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Copia de referencia, nombre, talla, color y precio al momento de la compra:
-- los cambios futuros del catálogo no alterarán pedidos históricos.
CREATE TABLE IF NOT EXISTS pedido_detalle (
    id_pedido_detalle INT NOT NULL AUTO_INCREMENT,
    pedido_id_pedido INT NOT NULL,
    variante_id_variante INT NOT NULL,
    referencia_snapshot VARCHAR(30) NOT NULL,
    nombre_producto_snapshot VARCHAR(150) NOT NULL,
    talla_snapshot VARCHAR(20) NOT NULL,
    color_snapshot VARCHAR(40) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    descuento_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_linea DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (id_pedido_detalle),
    KEY idx_detalle_pedido (pedido_id_pedido),
    KEY idx_detalle_variante (variante_id_variante),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (pedido_id_pedido)
        REFERENCES pedido (id_pedido)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_detalle_variante FOREIGN KEY (variante_id_variante)
        REFERENCES producto_variante (id_variante)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Registro interno de cambios. El cliente puede ver únicamente el estado
-- de envío seleccionado; la vendedora conserva el historial operativo.
CREATE TABLE IF NOT EXISTS pedido_historial (
    id_historial INT NOT NULL AUTO_INCREMENT,
    pedido_id_pedido INT NOT NULL,
    usuario_id_usuario INT NULL,
    estado VARCHAR(30) NOT NULL,
    nota VARCHAR(500) NULL,
    creado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_historial),
    KEY idx_historial_pedido_fecha (pedido_id_pedido, creado_en),
    CONSTRAINT fk_historial_pedido FOREIGN KEY (pedido_id_pedido)
        REFERENCES pedido (id_pedido)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_historial_usuario FOREIGN KEY (usuario_id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Reporte de falla asociado a una prenda concreta del pedido.
-- La aplicación debe exigir y guardar al menos una foto antes de aceptar
-- el reporte; la respuesta se registra en un máximo de 4 días hábiles.
CREATE TABLE IF NOT EXISTS reporte_falla (
    id_reporte INT NOT NULL AUTO_INCREMENT,
    pedido_detalle_id_pedido_detalle INT NOT NULL,
    cliente_id_usuario INT NOT NULL,
    descripcion TEXT NOT NULL,
    estado VARCHAR(30) NOT NULL DEFAULT 'RECIBIDO',
    solucion ENUM('CAMBIO','ARREGLO') NULL,
    respuesta_administrador TEXT NULL,
    reportado_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_limite_respuesta DATE NULL,
    respondido_en DATETIME NULL,
    resuelto_en DATETIME NULL,
    PRIMARY KEY (id_reporte),
    KEY idx_reporte_cliente_fecha (cliente_id_usuario, reportado_en),
    KEY idx_reporte_estado (estado),
    CONSTRAINT fk_reporte_detalle FOREIGN KEY (pedido_detalle_id_pedido_detalle)
        REFERENCES pedido_detalle (id_pedido_detalle)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_reporte_cliente FOREIGN KEY (cliente_id_usuario)
        REFERENCES usuario (id_usuario)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Se guarda la ruta segura del archivo, no el binario dentro de MySQL.
CREATE TABLE IF NOT EXISTS reporte_falla_foto (
    id_foto INT NOT NULL AUTO_INCREMENT,
    reporte_id_reporte INT NOT NULL,
    ruta_archivo VARCHAR(500) NOT NULL,
    tipo_mime VARCHAR(100) NOT NULL,
    subido_en DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_foto),
    KEY idx_foto_reporte (reporte_id_reporte),
    CONSTRAINT fk_foto_reporte FOREIGN KEY (reporte_id_reporte)
        REFERENCES reporte_falla (id_reporte)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Permisos nuevos. Se insertan solo si aún no existen.
INSERT INTO permiso (nombre, descripcion)
SELECT 'VER_CATALOGO', 'Consultar el catálogo de prendas'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'VER_CATALOGO');

INSERT INTO permiso (nombre, descripcion)
SELECT 'CREAR_PEDIDOS', 'Crear pedidos al detal o solicitudes mayoristas'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'CREAR_PEDIDOS');

INSERT INTO permiso (nombre, descripcion)
SELECT 'VER_PEDIDOS_PROPIOS', 'Consultar los pedidos propios'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'VER_PEDIDOS_PROPIOS');

INSERT INTO permiso (nombre, descripcion)
SELECT 'GESTIONAR_PEDIDOS', 'Gestionar pedidos, fechas y estados de envío'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'GESTIONAR_PEDIDOS');

INSERT INTO permiso (nombre, descripcion)
SELECT 'GESTIONAR_PRODUCTOS_PRECIOS_INVENTARIO', 'Administrar productos, precios e inventario'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'GESTIONAR_PRODUCTOS_PRECIOS_INVENTARIO');

INSERT INTO permiso (nombre, descripcion)
SELECT 'REPORTAR_FALLAS', 'Crear un reporte de falla con evidencia fotográfica'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'REPORTAR_FALLAS');

INSERT INTO permiso (nombre, descripcion)
SELECT 'ATENDER_FALLAS', 'Revisar y responder reportes de fallas'
WHERE NOT EXISTS (SELECT 1 FROM permiso WHERE nombre = 'ATENDER_FALLAS');

-- Permisos para Cliente (rol 3).
INSERT IGNORE INTO rol_has_permiso (rol_id_rol, permiso_id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r CROSS JOIN permiso p
WHERE r.id_rol = 3 AND p.nombre IN
    ('VER_CATALOGO','CREAR_PEDIDOS','VER_PEDIDOS_PROPIOS','REPORTAR_FALLAS');

-- Permisos para Vendedor (rol 2).
INSERT IGNORE INTO rol_has_permiso (rol_id_rol, permiso_id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r CROSS JOIN permiso p
WHERE r.id_rol = 2 AND p.nombre IN
    ('VER_CATALOGO','GESTIONAR_PEDIDOS');

-- Administrador (rol 1) conserva acceso total.
INSERT IGNORE INTO rol_has_permiso (rol_id_rol, permiso_id_permiso)
SELECT r.id_rol, p.id_permiso
FROM rol r CROSS JOIN permiso p
WHERE r.id_rol = 1;

-- NOTAS PARA LA IMPLEMENTACIÓN:
-- 1. El servidor clasifica MAYORISTA cuando la cantidad total del pedido >= 6.
-- 2. El descuento está pendiente: configurar regla_venta.descuento_mayorista_por_prenda
--    antes de habilitar el cálculo mayorista; el valor NULL no debe tratarse como precio.
-- 3. La vendedora no modifica producto.precio; solo Administrador tiene ese permiso.
-- 4. El servidor debe validar existencias, calcular subtotal/descuento/envío/total
--    y actualizar inventario dentro de una transacción JDBC.
-- 5. El servidor calcula fecha_limite_respuesta contando días hábiles.
-- 6. La imagen de prueba virtual con IA no se almacena en estas tablas todavía;
--    definir proveedor, consentimiento y retención antes de agregar ese módulo.




