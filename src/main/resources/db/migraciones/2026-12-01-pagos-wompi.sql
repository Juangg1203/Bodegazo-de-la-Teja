-- =====================================================================
-- Pagos en línea con Wompi. Correr UNA vez en el editor SQL de Neon
-- ANTES de publicar la versión que trae el botón "Pagar con Wompi".
-- =====================================================================
SET search_path TO bodegazo, public;

CREATE TABLE IF NOT EXISTS pagos_wompi (
    id                  BIGSERIAL PRIMARY KEY,
    cotizacion_id       BIGINT NOT NULL REFERENCES cotizaciones(id) ON DELETE RESTRICT,
    referencia          VARCHAR(60) NOT NULL UNIQUE,
    monto_centavos      BIGINT NOT NULL CHECK (monto_centavos > 0),     -- lo que paga el cliente (incluye comisión)
    comision_centavos   BIGINT NOT NULL DEFAULT 0,                      -- comisión de Wompi sumada al cliente
    estado              VARCHAR(20) NOT NULL DEFAULT 'PENDING',  -- PENDING, APPROVED, DECLINED, VOIDED, ERROR
    transaccion_id      VARCHAR(60),
    metodo              VARCHAR(30),
    venta_id            BIGINT REFERENCES ventas(id) ON DELETE SET NULL,
    observacion         VARCHAR(255),
    fecha_creacion      TIMESTAMPTZ NOT NULL DEFAULT now(),
    fecha_actualizacion TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_pagos_wompi_cotizacion ON pagos_wompi(cotizacion_id);
