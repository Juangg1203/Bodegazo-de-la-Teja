-- =====================================================================
-- Tienda en línea: pedidos con domicilio, pagos, rutas y seguimiento.
-- Se aplica sola al publicar (MigracionesInicio), una única vez.
-- Solo AGREGA tablas y una columna; no cambia datos existentes.
-- =====================================================================
SET search_path TO bodegazo, public;

-- Peso y volumen por unidad de venta (para calcular el domicilio)
CREATE TABLE IF NOT EXISTS producto_logistica (
    producto_id BIGINT PRIMARY KEY REFERENCES productos(id) ON DELETE CASCADE,
    peso_kg     NUMERIC(10,3) CHECK (peso_kg IS NULL OR peso_kg >= 0),
    volumen_m3  NUMERIC(10,4) CHECK (volumen_m3 IS NULL OR volumen_m3 >= 0)
);

-- Zonas de cobertura y tarifas
CREATE TABLE IF NOT EXISTS zonas_domicilio (
    id                  BIGSERIAL PRIMARY KEY,
    nombre              VARCHAR(100) NOT NULL,
    ciudad              VARCHAR(80)  NOT NULL,
    barrios             TEXT,
    km_hasta            NUMERIC(8,2),
    tarifa_base         NUMERIC(12,2) NOT NULL DEFAULT 0,
    costo_por_km        NUMERIC(12,2) NOT NULL DEFAULT 0,
    costo_minimo        NUMERIC(12,2) NOT NULL DEFAULT 0,
    gratis_desde        NUMERIC(12,2),
    recargo             NUMERIC(12,2) NOT NULL DEFAULT 0,
    requiere_cotizacion BOOLEAN NOT NULL DEFAULT FALSE,
    activa              BOOLEAN NOT NULL DEFAULT TRUE
);

-- Vehículos y su capacidad
CREATE TABLE IF NOT EXISTS vehiculos (
    id            BIGSERIAL PRIMARY KEY,
    nombre        VARCHAR(100) NOT NULL,
    tipo          VARCHAR(30)  NOT NULL,
    placa         VARCHAR(15),
    capacidad_kg  NUMERIC(10,2) NOT NULL,
    capacidad_m3  NUMERIC(10,3) NOT NULL,
    largo_max_m   NUMERIC(6,2)  NOT NULL,
    tarifa_base   NUMERIC(12,2) NOT NULL DEFAULT 0,
    costo_por_km  NUMERIC(12,2) NOT NULL DEFAULT 0,
    disponible    BOOLEAN NOT NULL DEFAULT TRUE,
    activo        BOOLEAN NOT NULL DEFAULT TRUE
);

-- Domiciliarios / conductores
CREATE TABLE IF NOT EXISTS conductores (
    id        BIGSERIAL PRIMARY KEY,
    nombre    VARCHAR(150) NOT NULL,
    telefono  VARCHAR(20),
    documento VARCHAR(30),
    activo    BOOLEAN NOT NULL DEFAULT TRUE
);

-- Direcciones de entrega (quedan ligadas al cliente)
CREATE TABLE IF NOT EXISTS direcciones_entrega (
    id              BIGSERIAL PRIMARY KEY,
    cliente_id      BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    nombre_contacto VARCHAR(150) NOT NULL,
    celular         VARCHAR(20)  NOT NULL,
    correo          VARCHAR(150) NOT NULL,
    departamento    VARCHAR(80),
    ciudad          VARCHAR(80),
    barrio          VARCHAR(100),
    direccion       VARCHAR(200),
    complemento     VARCHAR(150),
    indicaciones    VARCHAR(500),
    latitud         NUMERIC(10,7),
    longitud        NUMERIC(10,7),
    fecha_creacion  TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_direcciones_cliente ON direcciones_entrega(cliente_id);

-- Pedidos: los productos y precios están en la cotización asociada
CREATE TABLE IF NOT EXISTS pedidos (
    id                    BIGSERIAL PRIMARY KEY,
    cotizacion_id         BIGINT NOT NULL UNIQUE REFERENCES cotizaciones(id) ON DELETE RESTRICT,
    cliente_id            BIGINT NOT NULL REFERENCES clientes(id) ON DELETE RESTRICT,
    direccion_id          BIGINT REFERENCES direcciones_entrega(id) ON DELETE SET NULL,
    venta_id              BIGINT REFERENCES ventas(id) ON DELETE SET NULL,
    estado                VARCHAR(30) NOT NULL DEFAULT 'RECIBIDO',
    estado_pago           VARCHAR(30) NOT NULL DEFAULT 'PENDIENTE',
    metodo_pago           VARCHAR(20),
    medio_pago_registrado VARCHAR(30),
    tipo_entrega          VARCHAR(20) NOT NULL DEFAULT 'DOMICILIO',
    estado_domicilio      VARCHAR(30) NOT NULL DEFAULT 'NO_APLICA',
    costo_domicilio       NUMERIC(12,2) NOT NULL DEFAULT 0,
    detalle_domicilio     VARCHAR(500),
    zona_id               BIGINT REFERENCES zonas_domicilio(id) ON DELETE SET NULL,
    vehiculo_sugerido_id  BIGINT REFERENCES vehiculos(id) ON DELETE SET NULL,
    peso_total_kg         NUMERIC(12,2),
    volumen_total_m3      NUMERIC(12,3),
    distancia_km          NUMERIC(8,2),
    subtotal_productos    NUMERIC(12,2) NOT NULL,
    total                 NUMERIC(12,2) NOT NULL,
    nota_bodega           VARCHAR(500),
    fecha_creacion        TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_actualizacion   TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_pedidos_cliente ON pedidos(cliente_id);
CREATE INDEX IF NOT EXISTS idx_pedidos_estado ON pedidos(estado);
CREATE INDEX IF NOT EXISTS idx_pedidos_fecha ON pedidos(fecha_creacion);

-- Historial de estados (quién, cuándo, por qué)
CREATE TABLE IF NOT EXISTS pedido_historial (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    estado_anterior VARCHAR(30),
    estado_nuevo    VARCHAR(30) NOT NULL,
    nota            VARCHAR(500),
    usuario_id      BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    fecha           TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_historial_pedido ON pedido_historial(pedido_id);

-- Cotizaciones manuales de domicilio
CREATE TABLE IF NOT EXISTS cotizaciones_domicilio (
    id              BIGSERIAL PRIMARY KEY,
    pedido_id       BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE CASCADE,
    motivo          VARCHAR(500) NOT NULL,
    valor           NUMERIC(12,2),
    estado          VARCHAR(20) NOT NULL DEFAULT 'SOLICITADA',
    nota_bodega     VARCHAR(500),
    vehiculo_id     BIGINT REFERENCES vehiculos(id) ON DELETE SET NULL,
    usuario_id      BIGINT REFERENCES usuarios(id) ON DELETE SET NULL,
    fecha_solicitud TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_respuesta TIMESTAMPTZ,
    fecha_decision  TIMESTAMPTZ
);
CREATE INDEX IF NOT EXISTS idx_cotdomi_pedido ON cotizaciones_domicilio(pedido_id);

-- Rutas y entregas
CREATE TABLE IF NOT EXISTS rutas (
    id             BIGSERIAL PRIMARY KEY,
    fecha_salida   DATE NOT NULL,
    conductor_id   BIGINT NOT NULL REFERENCES conductores(id) ON DELETE RESTRICT,
    vehiculo_id    BIGINT NOT NULL REFERENCES vehiculos(id) ON DELETE RESTRICT,
    estado         VARCHAR(20) NOT NULL DEFAULT 'PLANEADA',
    notas          VARCHAR(500),
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_inicio   TIMESTAMPTZ,
    fecha_fin      TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS entregas (
    id            BIGSERIAL PRIMARY KEY,
    ruta_id       BIGINT NOT NULL REFERENCES rutas(id) ON DELETE CASCADE,
    pedido_id     BIGINT NOT NULL REFERENCES pedidos(id) ON DELETE RESTRICT,
    orden         INTEGER NOT NULL DEFAULT 1,
    estado        VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_entrega TIMESTAMPTZ,
    nota          VARCHAR(500)
);
CREATE INDEX IF NOT EXISTS idx_entregas_ruta ON entregas(ruta_id);
CREATE INDEX IF NOT EXISTS idx_entregas_pedido ON entregas(pedido_id);

-- Avisos dentro de la web (campanita)
CREATE TABLE IF NOT EXISTS notificaciones (
    id            BIGSERIAL PRIMARY KEY,
    usuario_id    BIGINT REFERENCES usuarios(id) ON DELETE CASCADE,
    para_personal BOOLEAN NOT NULL DEFAULT FALSE,
    pedido_id     BIGINT REFERENCES pedidos(id) ON DELETE CASCADE,
    tipo          VARCHAR(40)  NOT NULL,
    titulo        VARCHAR(150) NOT NULL,
    mensaje       VARCHAR(500) NOT NULL,
    leida         BOOLEAN NOT NULL DEFAULT FALSE,
    fecha         TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_notif_usuario ON notificaciones(usuario_id, leida);
CREATE INDEX IF NOT EXISTS idx_notif_personal ON notificaciones(para_personal, leida);

-- Los pagos de Wompi ahora pueden pertenecer a un pedido
ALTER TABLE pagos_wompi ADD COLUMN IF NOT EXISTS pedido_id BIGINT REFERENCES pedidos(id) ON DELETE SET NULL;
CREATE INDEX IF NOT EXISTS idx_pagos_wompi_pedido ON pagos_wompi(pedido_id);

-- Reglas generales del domicilio (el administrador las cambia en "Configurar domicilios").
-- La ubicación de la bodega es aproximada (centro de Bucaramanga) hasta que el administrador la confirme en el mapa.
INSERT INTO configuraciones (clave, valor, descripcion) VALUES
    ('DOMICILIO_ACTIVO', 'true', 'Domicilios: cálculo automático activo'),
    ('DOMICILIO_BODEGA_LAT', '7.1193', 'Domicilios: latitud de la bodega'),
    ('DOMICILIO_BODEGA_LNG', '-73.1227', 'Domicilios: longitud de la bodega'),
    ('DOMICILIO_BODEGA_CONFIRMADA', 'false', 'Domicilios: ubicación de la bodega confirmada'),
    ('DOMICILIO_FACTOR_RUTA', '1.35', 'Domicilios: factor para pasar de línea recta a distancia por calles'),
    ('DOMICILIO_COSTO_MINIMO', '8000', 'Domicilios: costo mínimo de cualquier domicilio'),
    ('DOMICILIO_COSTO_POR_KG', '0', 'Domicilios: recargo por cada kg del pedido'),
    ('DOMICILIO_MAX_PESO_KG', '500', 'Domicilios: más de este peso requiere cotización manual'),
    ('DOMICILIO_MAX_VOLUMEN_M3', '3', 'Domicilios: más de este volumen requiere cotización manual'),
    ('DOMICILIO_MAX_UNIDADES', '80', 'Domicilios: más de estas unidades requiere cotización manual'),
    ('DOMICILIO_REDONDEO', '500', 'Domicilios: el valor se redondea hacia arriba a este múltiplo')
ON CONFLICT (clave) DO NOTHING;
