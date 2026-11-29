-- ============================================================
-- BLOQUE 1: COMPRA
-- ============================================================

CREATE TABLE cliente (
    id      CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    nombre  VARCHAR(150) NOT NULL,
    email   VARCHAR(150) NOT NULL UNIQUE,
    ciudad  VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE producto (
    id           CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    referencia   VARCHAR(50) NOT NULL UNIQUE,
    nombre       VARCHAR(150) NOT NULL,
    promocional  BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE pedido (
    id            CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    cliente_id    CHAR(36) NOT NULL,
    fecha_pedido  DATE NOT NULL DEFAULT (CURRENT_DATE),
    canal         VARCHAR(50) NOT NULL,  -- 'tienda', 'web', 'app', etc.
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES cliente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE variante (
    id           CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    producto_id  CHAR(36) NOT NULL,
    talla        VARCHAR(20) NOT NULL,
    color        VARCHAR(30) NOT NULL,
    CONSTRAINT fk_variante_producto FOREIGN KEY (producto_id) REFERENCES producto(id),
    UNIQUE (producto_id, talla, color)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE item_pedido (
    id           CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    pedido_id    CHAR(36) NOT NULL,
    variante_id  CHAR(36) NOT NULL,
    cantidad     INT NOT NULL CHECK (cantidad > 0),
    precio       DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    CONSTRAINT fk_item_variante FOREIGN KEY (variante_id) REFERENCES variante(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BLOQUE 2: SOLICITUD DE CAMBIO
-- ============================================================

CREATE TABLE motivo (
    id           CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    descripcion  VARCHAR(150) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE estado (
    id           CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    descripcion  VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE politica_vigente (
    id            CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    tipo          VARCHAR(50) NOT NULL,
    fecha_inicio  DATE NOT NULL,
    fecha_fin     DATE NOT NULL,
    CHECK (fecha_fin >= fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE solicitud_cambio (
    id               CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    item_pedido_id   CHAR(36) NOT NULL,
    motivo_id        CHAR(36) NOT NULL,
    estado_id        CHAR(36) NOT NULL,
    politica_id      CHAR(36) NOT NULL,
    fecha_solicitud  DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_solicitud_item     FOREIGN KEY (item_pedido_id) REFERENCES item_pedido(id),
    CONSTRAINT fk_solicitud_motivo   FOREIGN KEY (motivo_id) REFERENCES motivo(id),
    CONSTRAINT fk_solicitud_estado   FOREIGN KEY (estado_id) REFERENCES estado(id),
    CONSTRAINT fk_solicitud_politica FOREIGN KEY (politica_id) REFERENCES politica_vigente(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- BLOQUE 3: LOGISTICA Y BODEGA
-- ============================================================

CREATE TABLE tienda (
    id      CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    nombre  VARCHAR(150) NOT NULL,
    ciudad  VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE bodega (
    id      CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    nombre  VARCHAR(150) NOT NULL,
    ciudad  VARCHAR(100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE guia_transporte (
    id              CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    solicitud_id    CHAR(36) NOT NULL UNIQUE,  -- 1:1 con solicitud_cambio
    tienda_id       CHAR(36) NOT NULL,
    transportadora  VARCHAR(100) NOT NULL,
    fecha_recogida  DATE,
    CONSTRAINT fk_guia_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud_cambio(id),
    CONSTRAINT fk_guia_tienda    FOREIGN KEY (tienda_id) REFERENCES tienda(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE inspeccion (
    id             CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    solicitud_id   CHAR(36) NOT NULL UNIQUE,  -- 1:1 con solicitud_cambio
    bodega_id      CHAR(36) NOT NULL,
    fecha          DATE NOT NULL DEFAULT (CURRENT_DATE),
    resultado      VARCHAR(20) NOT NULL CHECK (resultado IN ('vendible', 'merma')),
    CONSTRAINT fk_inspeccion_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud_cambio(id),
    CONSTRAINT fk_inspeccion_bodega    FOREIGN KEY (bodega_id) REFERENCES bodega(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE movimiento_inventario (
    id               CHAR(36) PRIMARY KEY DEFAULT (UUID()),
    inspeccion_id    CHAR(36) NOT NULL,
    bodega_id        CHAR(36) NOT NULL,
    tipo_movimiento  VARCHAR(30) NOT NULL, -- 'reintegro', 'merma', 'transito', etc.
    fecha            DATE NOT NULL DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_movimiento_inspeccion FOREIGN KEY (inspeccion_id) REFERENCES inspeccion(id),
    CONSTRAINT fk_movimiento_bodega     FOREIGN KEY (bodega_id) REFERENCES bodega(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Nota: en MySQL/InnoDB no hace falta crear índices aparte para las
-- llaves foráneas: InnoDB crea automáticamente un índice sobre cada
-- columna que participa en un FOREIGN KEY.
