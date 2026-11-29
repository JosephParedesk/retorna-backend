-- ============================================================
-- V3: datos maestros. Origen publicado por Lumbre salvo donde se
--     indique "supuesto academico" (seccion 6 del documento).
-- ============================================================

INSERT INTO motivo (descripcion) VALUES
    ('talla'), ('no_me_gusto'), ('defecto'), ('garantia');

INSERT INTO estado (descripcion) VALUES
    ('aprobada'), ('rechazada'), ('en_transito'), ('inspeccionada');

-- Ventana general de 30 dias: politica base, siempre vigente.
INSERT INTO politica_vigente (tipo, fecha_inicio, fecha_fin) VALUES
    ('ventana_general', '2026-01-01', '2026-12-31');

-- Red de tiendas propia: habilita recogida en 24 h (R12).
INSERT INTO tienda (nombre, ciudad) VALUES
    ('Lumbre Centro Mayor',      'Bogotá'),
    ('Lumbre Santafé',           'Medellín'),
    ('Lumbre Unicentro Cali',    'Cali'),
    ('Lumbre Unicentro Pasto',   'Pasto'),
    ('Lumbre Buenavista',        'Barranquilla');

INSERT INTO bodega (nombre, ciudad) VALUES
    ('Bodega Central Permoda', 'Bogotá');

-- Cliente de demostracion: el front no tiene autenticacion todavia.
INSERT INTO cliente (nombre, email, ciudad) VALUES
    ('Cliente demo', 'demo@lumbre.co', 'Bogotá');
