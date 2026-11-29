-- ============================================================
-- V4: catalogo de la tienda Lumbre (coleccion Brisa, 20 referencias).
--     Las fotos viven en el front, en public/products/.
-- ============================================================

INSERT INTO producto (referencia, nombre, tipo, categoria, genero, precio, precio_original, imagen_url, promocional) VALUES
('LB-001', 'Pantalón bota recta jogger unicolor',            'prenda', 'pantalón', 'hombre', 107910, 119900, '/products/product-01.svg', FALSE),
('LB-002', 'Camiseta oversize unicolor manga corta',          'prenda', 'camiseta', 'hombre',  46710,  51900, '/products/product-02.svg', FALSE),
('LB-003', 'Camiseta oversize unicolor manga corta gris',     'prenda', 'camiseta', 'hombre',  46710,  51900, '/products/product-03.svg', TRUE),
('LB-004', 'Chaqueta cuello trucker en PU negra',             'prenda', 'chaqueta', 'hombre', 215910, 239900, '/products/product-04.svg', FALSE),
('LB-005', 'Buzo unicolor tie dye oversize con capota',       'prenda', 'buzo',     'hombre', 125910, 139900, '/products/product-05.svg', FALSE),
('LB-006', 'Camiseta manga corta negra oversize con textos',  'prenda', 'camiseta', 'hombre',  66510,  73900, '/products/product-06.svg', FALSE),
('LB-007', 'Camiseta unicolor oversize cuello redondo',       'prenda', 'camiseta', 'hombre',  66510,  73900, '/products/product-07.svg', FALSE),
('LB-008', 'Camiseta polo unicolor con contrastes y texturas','prenda', 'camiseta', 'hombre',  71910,  79900, '/products/product-08.svg', FALSE),
('LB-009', 'Camiseta polo unicolor con texturas y franjas',   'prenda', 'camiseta', 'hombre',  71910,  79900, '/products/product-09.svg', FALSE),
('LB-010', 'Chaqueta cuello trucker negra en PU',             'prenda', 'chaqueta', 'mujer',  215910, 239900, '/products/product-10.svg', FALSE),
('LB-011', 'Falda larga crema clara con rayas, tiro bajo',    'prenda', 'falda',    'mujer',   80910,  89900, '/products/product-11.svg', FALSE),
('LB-012', 'Camiseta café con rayas y manga sisa',            'prenda', 'camiseta', 'mujer',   57510,  63900, '/products/product-12.svg', FALSE),
('LB-013', 'Blusa manga larga café oscura con rayas',         'prenda', 'blusa',    'mujer',  113310, 125900, '/products/product-13.svg', FALSE),
('LB-014', 'Blusa strapless unicolor, borde tipo globo',      'prenda', 'blusa',    'mujer',  104310, 115900, '/products/product-14.svg', FALSE),
('LB-015', 'Body manga corta crema, efecto drapeado',         'prenda', 'camiseta', 'mujer',   57510,  63900, '/products/product-15.svg', FALSE),
('LB-016', 'Camiseta café oscura, manga corta tipo globo',    'prenda', 'camiseta', 'mujer',   57510,  63900, '/products/product-16.svg', FALSE),
('LB-017', 'Vestido largo café oscuro con diseños',           'prenda', 'vestido',  'mujer',  113310, 125900, '/products/product-17.svg', TRUE),
('LB-018', 'Blusa manga corta kaki clara con cinturón',       'prenda', 'blusa',    'mujer',  113310, 125900, '/products/product-18.svg', FALSE),
('LB-019', 'Short de jean gris con diseños, tiro alto',       'prenda', 'short',    'mujer',   95310, 105900, '/products/product-19.svg', FALSE),
('LB-020', 'Jean súper open leg azul intenso',                'prenda', 'jean',     'mujer',  114210, 126900, '/products/product-20.svg', FALSE);

-- Tallas alfa para la parte de arriba, numericas para la de abajo.
INSERT INTO variante (producto_id, talla, color, stock)
SELECT p.id, t.talla, 'único', 12
FROM producto p
JOIN (SELECT 'XS' AS talla UNION ALL SELECT 'S' UNION ALL SELECT 'M'
      UNION ALL SELECT 'L' UNION ALL SELECT 'XL') t
WHERE p.categoria NOT IN ('pantalón', 'jean', 'short');

INSERT INTO variante (producto_id, talla, color, stock)
SELECT p.id, t.talla, 'único', 12
FROM producto p
JOIN (SELECT '28' AS talla UNION ALL SELECT '30' UNION ALL SELECT '32'
      UNION ALL SELECT '34' UNION ALL SELECT '36') t
WHERE p.categoria IN ('pantalón', 'jean', 'short');

-- Agotados deliberados: dejan la regla R26 (sin stock en la talla
-- solicitada) verificable contra datos reales, no simulados.
UPDATE variante v
   JOIN producto p ON p.id = v.producto_id
   SET v.stock = 0
 WHERE (p.referencia = 'LB-002' AND v.talla = 'XS')
    OR (p.referencia = 'LB-020' AND v.talla = '36');
