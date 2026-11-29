-- ============================================================
-- V2: lo que el MER original no cubria y el sistema necesita
--   a) atributos comerciales del catalogo (precio, foto, tipo)
--   b) stock por variante -> regla R26
--   c) condiciones declaradas y veredicto de cada solicitud
--   d) traza regla por regla -> "Modulo de reglas" (seccion 5)
-- ============================================================

-- a) Catalogo -------------------------------------------------
ALTER TABLE producto
    ADD COLUMN tipo            VARCHAR(20)    NOT NULL DEFAULT 'prenda',
    ADD COLUMN categoria       VARCHAR(30)    NOT NULL DEFAULT 'general',
    ADD COLUMN genero          VARCHAR(10)    NOT NULL DEFAULT 'unisex',
    ADD COLUMN precio          DECIMAL(10,2)  NOT NULL DEFAULT 0,
    ADD COLUMN precio_original DECIMAL(10,2)  NOT NULL DEFAULT 0,
    ADD COLUMN imagen_url      VARCHAR(255),
    ADD COLUMN personalizada   BOOLEAN        NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT chk_producto_tipo   CHECK (tipo IN ('prenda', 'calzado')),
    ADD CONSTRAINT chk_producto_precio CHECK (precio >= 0 AND precio_original >= precio);

-- b) Stock: la regla R26 pregunta stock(variante_destino) = 0 --
ALTER TABLE variante
    ADD COLUMN stock INT NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_variante_stock CHECK (stock >= 0);

-- c) Solicitud: condiciones declaradas por el cliente + veredicto
ALTER TABLE solicitud_cambio
    ADD COLUMN variante_destino_id CHAR(36),
    ADD COLUMN dias_desde_entrega  INT           NOT NULL DEFAULT 0,
    ADD COLUMN campana_vigente     BOOLEAN       NOT NULL DEFAULT FALSE,
    ADD COLUMN sin_uso             BOOLEAN       NOT NULL DEFAULT TRUE,
    ADD COLUMN etiqueta_original   BOOLEAN       NOT NULL DEFAULT TRUE,
    ADD COLUMN soporte             VARCHAR(20)   NOT NULL DEFAULT 'factura',
    ADD COLUMN modalidad           VARCHAR(30)   NOT NULL DEFAULT 'domicilio',
    ADD COLUMN ciudad              VARCHAR(100),
    ADD COLUMN aprobada            BOOLEAN       NOT NULL DEFAULT FALSE,
    ADD COLUMN regla_rechazo       VARCHAR(20),
    ADD COLUMN motivo_rechazo      VARCHAR(255),
    ADD COLUMN costo_envio         DECIMAL(10,2) NOT NULL DEFAULT 0,
    ADD COLUMN creado_en           TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD CONSTRAINT fk_solicitud_variante_destino
        FOREIGN KEY (variante_destino_id) REFERENCES variante(id),
    ADD CONSTRAINT chk_solicitud_soporte
        CHECK (soporte IN ('factura', 'certificado', 'ninguno')),
    ADD CONSTRAINT chk_solicitud_modalidad
        CHECK (modalidad IN ('domicilio', 'recogida_tienda'));

-- d) Traza: que regla se evaluo, si la supero y por que ---------
CREATE TABLE evaluacion_regla (
    id            CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    solicitud_id  CHAR(36)     NOT NULL,
    orden         INT          NOT NULL,
    regla_id      VARCHAR(20)  NOT NULL,
    descripcion   VARCHAR(255) NOT NULL,
    cumple        BOOLEAN      NOT NULL,
    nota          VARCHAR(255),
    CONSTRAINT fk_evaluacion_solicitud
        FOREIGN KEY (solicitud_id) REFERENCES solicitud_cambio(id) ON DELETE CASCADE,
    UNIQUE (solicitud_id, orden)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
