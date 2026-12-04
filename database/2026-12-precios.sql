-- =====================================================================
-- Precios nuevos (lista y respuestas del dueño, 2026-12-04).
-- Correr en el editor SQL de Neon SOLO cuando el dueño lo apruebe.
-- Cada UPDATE revisa id Y nombre, para no tocar el producto equivocado.
-- Todo va en una transacción: si algo falla, no cambia nada.
-- =====================================================================
SET search_path TO bodegazo, public;
BEGIN;

-- 1) Precios
UPDATE productos SET precio_venta = 170000, fecha_actualizacion = now() WHERE id = 57 AND nombre = 'Teja Colonial Naranja 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 340000, fecha_actualizacion = now() WHERE id = 61 AND nombre = 'Teja Colonial Naranja 11.80m';  -- antes $178,000
UPDATE productos SET precio_venta = 170000, fecha_actualizacion = now() WHERE id = 56 AND nombre = 'Teja Colonial Terracota 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 340000, fecha_actualizacion = now() WHERE id = 62 AND nombre = 'Teja Colonial Terracota 11.80m';  -- antes $178,000
UPDATE productos SET precio_venta = 180000, fecha_actualizacion = now() WHERE id = 58 AND nombre = 'Teja Colonial Negra 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 250000, fecha_actualizacion = now() WHERE id = 60 AND nombre = 'Teja Colonial Traslucida 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 300000, fecha_actualizacion = now() WHERE id = 71 AND nombre = 'Teja Trapezoidal Cresta Alta Transparente 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 300000, fecha_actualizacion = now() WHERE id = 72 AND nombre = 'Teja Trapezoidal Cresta Alta Traslucida 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 74 AND nombre = 'Caballete Colonial Naranja';  -- antes $22,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 75 AND nombre = 'Caballete Colonial Terracota';  -- antes $22,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 76 AND nombre = 'Caballete Trapezoidal Blanco';  -- antes $22,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 77 AND nombre = 'Caballete Trapezoidal Azul';  -- antes $22,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 78 AND nombre = 'Limatesa Colonial Naranja';  -- antes $26,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 79 AND nombre = 'Limatesa Colonial Terracota';  -- antes $26,000
UPDATE productos SET precio_venta = 1000, fecha_actualizacion = now() WHERE id = 80 AND nombre = 'Tornillo 2.5 pulgadas';  -- antes $900
UPDATE productos SET precio_venta = 1000, fecha_actualizacion = now() WHERE id = 81 AND nombre = 'Tornillo 3 pulgadas';  -- antes $1,100
UPDATE productos SET precio_venta = 40000, fecha_actualizacion = now() WHERE id = 53 AND nombre = 'Cinta Flanche Edil 10cm';  -- antes $25,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 54 AND nombre = 'Cinta Flanche Edil 15cm';  -- antes $28,500
UPDATE productos SET precio_venta = 100000, fecha_actualizacion = now() WHERE id = 55 AND nombre = 'Cinta Flanche Edil 30cm';  -- antes $39,000
UPDATE productos SET precio_venta = 40000, fecha_actualizacion = now() WHERE id = 49 AND nombre = 'Cinta Flanche Texsa 10cm';  -- antes $25,000
UPDATE productos SET precio_venta = 50000, fecha_actualizacion = now() WHERE id = 50 AND nombre = 'Cinta Flanche Texsa 15cm';  -- antes $28,500
UPDATE productos SET precio_venta = 70000, fecha_actualizacion = now() WHERE id = 51 AND nombre = 'Cinta Flanche Texsa 20cm';  -- antes $32,000
UPDATE productos SET precio_venta = 100000, fecha_actualizacion = now() WHERE id = 52 AND nombre = 'Cinta Flanche Texsa 33cm';  -- antes $41,100
UPDATE productos SET precio_venta = 35000, fecha_actualizacion = now() WHERE id = 15 AND nombre = 'Alumol IPA 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 60000, fecha_actualizacion = now() WHERE id = 16 AND nombre = 'Alumol IPA medio galon';  -- antes $48,000
UPDATE productos SET precio_venta = 110000, fecha_actualizacion = now() WHERE id = 17 AND nombre = 'Alumol IPA galon';  -- antes $88,000
UPDATE productos SET precio_venta = 230000, fecha_actualizacion = now() WHERE id = 18 AND nombre = 'Alumol IPA medio cuñete';  -- antes $260,000
UPDATE productos SET precio_venta = 450000, fecha_actualizacion = now() WHERE id = 19 AND nombre = 'Alumol IPA cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 20000, fecha_actualizacion = now() WHERE id = 20 AND nombre = 'Asfalto Liquido 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 60000, fecha_actualizacion = now() WHERE id = 21 AND nombre = 'Asfalto Liquido 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 220000, fecha_actualizacion = now() WHERE id = 23 AND nombre = 'Asfalto Liquido cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 12000, fecha_actualizacion = now() WHERE id = 7 AND nombre = 'Emulsion Fiberglass 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 40000, fecha_actualizacion = now() WHERE id = 8 AND nombre = 'Emulsion Fiberglass 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 60000, fecha_actualizacion = now() WHERE id = 9 AND nombre = 'Emulsion Fiberglass medio cuñete';  -- antes $260,000
UPDATE productos SET precio_venta = 120000, fecha_actualizacion = now() WHERE id = 10 AND nombre = 'Emulsion Fiberglass cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 35000, fecha_actualizacion = now() WHERE id = 11 AND nombre = 'Emulsion Sika medio galon';  -- antes $48,000
UPDATE productos SET precio_venta = 60000, fecha_actualizacion = now() WHERE id = 12 AND nombre = 'Emulsion Sika 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 105000, fecha_actualizacion = now() WHERE id = 13 AND nombre = 'Emulsion Sika balde';  -- antes $95,000
UPDATE productos SET precio_venta = 190000, fecha_actualizacion = now() WHERE id = 14 AND nombre = 'Emulsion Sika cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 80000, fecha_actualizacion = now() WHERE id = 24 AND nombre = 'Cemento Plastico IPA 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 360000, fecha_actualizacion = now() WHERE id = 25 AND nombre = 'Cemento Plastico IPA cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 80000, fecha_actualizacion = now() WHERE id = 26 AND nombre = 'IMPAC 7000 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 280000, fecha_actualizacion = now() WHERE id = 27 AND nombre = 'IMPAC 7000 cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 70000, fecha_actualizacion = now() WHERE id = 32 AND nombre = 'Impertexas 7 Años Gris 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 270000, fecha_actualizacion = now() WHERE id = 33 AND nombre = 'Impertexas 7 Años Gris cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 110000, fecha_actualizacion = now() WHERE id = 30 AND nombre = 'Sikafill 100 Super Gris 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 430000, fecha_actualizacion = now() WHERE id = 31 AND nombre = 'Sikafill 100 Super Gris cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 98000, fecha_actualizacion = now() WHERE id = 28 AND nombre = 'Sikafill 7 Años 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 380000, fecha_actualizacion = now() WHERE id = 29 AND nombre = 'Sikafill 7 Años cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 230000, fecha_actualizacion = now() WHERE id = 45 AND nombre = 'Manto Adhesivo Negro 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 135000, fecha_actualizacion = now() WHERE id = 36 AND nombre = 'Manto Colombia Fiberglass 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 210000, fecha_actualizacion = now() WHERE id = 34 AND nombre = 'Manto Metalex Fiberglass 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 270000, fecha_actualizacion = now() WHERE id = 47 AND nombre = 'Manto Texsa Aluadhesivo 2mm';  -- antes $96,000
UPDATE productos SET precio_venta = 175000, fecha_actualizacion = now() WHERE id = 37 AND nombre = 'Manto Colombia Fiberglass 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 210000, fecha_actualizacion = now() WHERE id = 43 AND nombre = 'Manto Edil ATV100 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 145000, fecha_actualizacion = now() WHERE id = 38 AND nombre = 'Manto IPA 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 230000, fecha_actualizacion = now() WHERE id = 35 AND nombre = 'Manto Metalex Fiberglass 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 140000, fecha_actualizacion = now() WHERE id = 40 AND nombre = 'Manto Roofer 3000 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 150000, fecha_actualizacion = now() WHERE id = 39 AND nombre = 'Manto IPA 2.7mm';  -- antes $102,300
UPDATE productos SET precio_venta = 270000, fecha_actualizacion = now() WHERE id = 46 AND nombre = 'Manto Fiberglass XT500 2.8mm';  -- antes $103,200
UPDATE productos SET precio_venta = 230000, fecha_actualizacion = now() WHERE id = 44 AND nombre = 'Manto Edil ATV30 3.0mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000, fecha_actualizacion = now() WHERE id = 88 AND nombre = 'Manto Gravillado Rojo 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000, fecha_actualizacion = now() WHERE id = 89 AND nombre = 'Manto Gravillado Verde 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000, fecha_actualizacion = now() WHERE id = 90 AND nombre = 'Manto Gravillado Gris 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 170000, fecha_actualizacion = now() WHERE id = 42 AND nombre = 'Manto Roofer 3500 3.0mm';  -- antes $105,000
UPDATE productos SET precio_venta = 290000, fecha_actualizacion = now() WHERE id = 48 AND nombre = 'Manto Adhesivo Texsa Negro 1.5mm';  -- antes $183,000
UPDATE productos SET precio_venta = 180000, fecha_actualizacion = now() WHERE id = 63 AND nombre = 'Teja Trapezoidal Cresta Alta Azul 5.9m';  -- antes $95,000
UPDATE productos SET precio_venta = 180000, fecha_actualizacion = now() WHERE id = 65 AND nombre = 'Teja Trapezoidal Cresta Alta Roja 5.9m';  -- antes $95,000
UPDATE productos SET precio_venta = 180000, fecha_actualizacion = now() WHERE id = 67 AND nombre = 'Teja Trapezoidal Cresta Alta Verde 5.9m';  -- antes $95,000
UPDATE productos SET precio_venta = 180000, fecha_actualizacion = now() WHERE id = 69 AND nombre = 'Teja Trapezoidal Cresta Alta Blanca 5.9m';  -- antes $95,000
UPDATE productos SET precio_venta = 360000, fecha_actualizacion = now() WHERE id = 64 AND nombre = 'Teja Trapezoidal Cresta Alta Azul 11.8m';  -- antes $178,000
UPDATE productos SET precio_venta = 360000, fecha_actualizacion = now() WHERE id = 66 AND nombre = 'Teja Trapezoidal Cresta Alta Roja 11.8m';  -- antes $178,000
UPDATE productos SET precio_venta = 360000, fecha_actualizacion = now() WHERE id = 68 AND nombre = 'Teja Trapezoidal Cresta Alta Verde 11.8m';  -- antes $178,000
UPDATE productos SET precio_venta = 360000, fecha_actualizacion = now() WHERE id = 70 AND nombre = 'Teja Trapezoidal Cresta Alta Blanca 11.8m';  -- antes $178,000
UPDATE productos SET precio_venta = 450000, fecha_actualizacion = now() WHERE id = 59 AND nombre = 'Teja Colonial Transparente 5.90m';  -- antes $95,000

-- 2) Nombres que cambian
UPDATE productos SET nombre = 'Tornillo con capuchón 2.5" colonial (naranja, terracota)', precio_venta = 1000, fecha_actualizacion = now()
 WHERE id = 80 AND nombre = 'Tornillo 2.5 pulgadas';
UPDATE productos SET nombre = 'Tornillo con capuchón 3" cresta alta (azul, blanco, rojo)', precio_venta = 1000, fecha_actualizacion = now()
 WHERE id = 81 AND nombre = 'Tornillo 3 pulgadas';
UPDATE productos SET nombre = 'Sikaflex 1A Plus Gris (tubo)', precio_venta = 60000, fecha_actualizacion = now()
 WHERE id = 91 AND nombre = 'Sikaflex 1A Universal Gris';

-- 3) Se quitan de la página (quedan guardados para el historial, solo se ocultan)
UPDATE productos SET activo = FALSE, fecha_actualizacion = now() WHERE id IN (
    5,  -- Teja Cresta Baja 5.90m
    6,  -- Teja Cresta Baja 11.80m
    73, -- Teja Trapezoidal Cresta Baja Blanca 5.90m
    41, -- Manto Roofer 2500 2.0mm
    22, -- Asfalto Liquido medio cuñete
    82, 83, 84, 85, 86, 87 -- Capuchones sueltos
);

-- 4) Productos nuevos (copian categoría, marca e imagen de uno parecido)
INSERT INTO productos (codigo, nombre, descripcion, tipo_producto, categoria_id, marca_id, precio_venta, costo, unidad_medida, largo_m, ancho_m, grosor_mm, imagen_principal, activo)
SELECT 'TCOL-1180-NEG', 'Teja Colonial Negra 11.80m', 'Teja UPVC estilo colonial, color negra, 11.80 x 1.05 m.', tipo_producto, categoria_id, marca_id, 360000, costo, unidad_medida, 11.8, ancho_m, grosor_mm, imagen_principal, TRUE
FROM productos WHERE codigo = 'TCOL-1180-NAR' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'TCOL-1180-NEG');

INSERT INTO productos (codigo, nombre, descripcion, tipo_producto, categoria_id, marca_id, precio_venta, costo, unidad_medida, largo_m, ancho_m, grosor_mm, imagen_principal, activo)
SELECT 'SIKAFLEX-UNIV', 'Sikaflex Universal', 'Sellante Sikaflex Universal para juntas y sellado de techos y superficies. Presentacion en tubo/cartucho.', tipo_producto, categoria_id, marca_id, 45000, costo, unidad_medida, largo_m, ancho_m, grosor_mm, imagen_principal, TRUE
FROM productos WHERE codigo = 'SIKAFLEX-1A-GRIS' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'SIKAFLEX-UNIV');

INSERT INTO productos (codigo, nombre, descripcion, tipo_producto, categoria_id, marca_id, precio_venta, costo, unidad_medida, largo_m, ancho_m, grosor_mm, imagen_principal, activo)
SELECT 'CINTA-EDIL-20', 'Cinta Flanche Edil 20cm', 'Cinta flanche autoadhesiva Edil, 20 cm de ancho x 10 m de largo.', tipo_producto, categoria_id, marca_id, 70000, costo, unidad_medida, largo_m, 0.2, grosor_mm, imagen_principal, TRUE
FROM productos WHERE codigo = 'CINTA-EDIL-30' AND NOT EXISTS (SELECT 1 FROM productos WHERE codigo = 'CINTA-EDIL-20');

INSERT INTO inventario (producto_id, stock_actual, stock_minimo, ubicacion)
SELECT p.id, 30, 5, 'Bodega principal' FROM productos p
WHERE p.codigo IN ('TCOL-1180-NEG', 'SIKAFLEX-UNIV', 'CINTA-EDIL-20')
  AND NOT EXISTS (SELECT 1 FROM inventario i WHERE i.producto_id = p.id);

-- PENDIENTE: tejas repetidas sin color (ids 1, 2, 3, 4), esperando respuesta del dueño.

COMMIT;
