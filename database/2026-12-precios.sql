-- =====================================================================
-- Precios nuevos (lista enviada por el dueño el 2026-12-04).
-- Correr en el editor SQL de Neon SOLO cuando el dueño lo apruebe.
-- Cada UPDATE revisa id Y nombre, para no cambiar el producto equivocado.
-- =====================================================================
SET search_path TO bodegazo, public;
BEGIN;
UPDATE productos SET precio_venta = 170000 WHERE id = 57 AND nombre = 'Teja Colonial Naranja 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 340000 WHERE id = 61 AND nombre = 'Teja Colonial Naranja 11.80m';  -- antes $178,000
UPDATE productos SET precio_venta = 170000 WHERE id = 56 AND nombre = 'Teja Colonial Terracota 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 340000 WHERE id = 62 AND nombre = 'Teja Colonial Terracota 11.80m';  -- antes $178,000
UPDATE productos SET precio_venta = 180000 WHERE id = 58 AND nombre = 'Teja Colonial Negra 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 250000 WHERE id = 60 AND nombre = 'Teja Colonial Traslucida 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 300000 WHERE id = 71 AND nombre = 'Teja Trapezoidal Cresta Alta Transparente 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 300000 WHERE id = 72 AND nombre = 'Teja Trapezoidal Cresta Alta Traslucida 5.90m';  -- antes $95,000
UPDATE productos SET precio_venta = 50000 WHERE id = 74 AND nombre = 'Caballete Colonial Naranja';  -- antes $22,000
UPDATE productos SET precio_venta = 50000 WHERE id = 75 AND nombre = 'Caballete Colonial Terracota';  -- antes $22,000
UPDATE productos SET precio_venta = 50000 WHERE id = 76 AND nombre = 'Caballete Trapezoidal Blanco';  -- antes $22,000
UPDATE productos SET precio_venta = 50000 WHERE id = 77 AND nombre = 'Caballete Trapezoidal Azul';  -- antes $22,000
UPDATE productos SET precio_venta = 50000 WHERE id = 78 AND nombre = 'Limatesa Colonial Naranja';  -- antes $26,000
UPDATE productos SET precio_venta = 50000 WHERE id = 79 AND nombre = 'Limatesa Colonial Terracota';  -- antes $26,000
UPDATE productos SET precio_venta = 1000 WHERE id = 80 AND nombre = 'Tornillo 2.5 pulgadas';  -- antes $900
UPDATE productos SET precio_venta = 1000 WHERE id = 81 AND nombre = 'Tornillo 3 pulgadas';  -- antes $1,100
UPDATE productos SET precio_venta = 40000 WHERE id = 53 AND nombre = 'Cinta Flanche Edil 10cm';  -- antes $25,000
UPDATE productos SET precio_venta = 50000 WHERE id = 54 AND nombre = 'Cinta Flanche Edil 15cm';  -- antes $28,500
UPDATE productos SET precio_venta = 100000 WHERE id = 55 AND nombre = 'Cinta Flanche Edil 30cm';  -- antes $39,000
UPDATE productos SET precio_venta = 40000 WHERE id = 49 AND nombre = 'Cinta Flanche Texsa 10cm';  -- antes $25,000
UPDATE productos SET precio_venta = 50000 WHERE id = 50 AND nombre = 'Cinta Flanche Texsa 15cm';  -- antes $28,500
UPDATE productos SET precio_venta = 70000 WHERE id = 51 AND nombre = 'Cinta Flanche Texsa 20cm';  -- antes $32,000
UPDATE productos SET precio_venta = 100000 WHERE id = 52 AND nombre = 'Cinta Flanche Texsa 33cm';  -- antes $41,100
UPDATE productos SET precio_venta = 35000 WHERE id = 15 AND nombre = 'Alumol IPA 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 60000 WHERE id = 16 AND nombre = 'Alumol IPA medio galon';  -- antes $48,000
UPDATE productos SET precio_venta = 110000 WHERE id = 17 AND nombre = 'Alumol IPA galon';  -- antes $88,000
UPDATE productos SET precio_venta = 230000 WHERE id = 18 AND nombre = 'Alumol IPA medio cuñete';  -- antes $260,000
UPDATE productos SET precio_venta = 450000 WHERE id = 19 AND nombre = 'Alumol IPA cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 20000 WHERE id = 20 AND nombre = 'Asfalto Liquido 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 60000 WHERE id = 21 AND nombre = 'Asfalto Liquido 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 220000 WHERE id = 23 AND nombre = 'Asfalto Liquido cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 12000 WHERE id = 7 AND nombre = 'Emulsion Fiberglass 1/4 galon';  -- antes $28,000
UPDATE productos SET precio_venta = 40000 WHERE id = 8 AND nombre = 'Emulsion Fiberglass 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 60000 WHERE id = 9 AND nombre = 'Emulsion Fiberglass medio cuñete';  -- antes $260,000
UPDATE productos SET precio_venta = 120000 WHERE id = 10 AND nombre = 'Emulsion Fiberglass cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 35000 WHERE id = 11 AND nombre = 'Emulsion Sika medio galon';  -- antes $48,000
UPDATE productos SET precio_venta = 60000 WHERE id = 12 AND nombre = 'Emulsion Sika 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 105000 WHERE id = 13 AND nombre = 'Emulsion Sika balde';  -- antes $95,000
UPDATE productos SET precio_venta = 190000 WHERE id = 14 AND nombre = 'Emulsion Sika cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 80000 WHERE id = 24 AND nombre = 'Cemento Plastico IPA 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 360000 WHERE id = 25 AND nombre = 'Cemento Plastico IPA cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 80000 WHERE id = 26 AND nombre = 'IMPAC 7000 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 280000 WHERE id = 27 AND nombre = 'IMPAC 7000 cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 70000 WHERE id = 32 AND nombre = 'Impertexas 7 Años Gris 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 270000 WHERE id = 33 AND nombre = 'Impertexas 7 Años Gris cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 110000 WHERE id = 30 AND nombre = 'Sikafill 100 Super Gris 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 430000 WHERE id = 31 AND nombre = 'Sikafill 100 Super Gris cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 98000 WHERE id = 28 AND nombre = 'Sikafill 7 Años 1 galon';  -- antes $88,000
UPDATE productos SET precio_venta = 380000 WHERE id = 29 AND nombre = 'Sikafill 7 Años cuñete';  -- antes $460,000
UPDATE productos SET precio_venta = 42000 WHERE id = 91 AND nombre = 'Sikaflex 1A Universal Gris';  -- antes $42,000
UPDATE productos SET precio_venta = 230000 WHERE id = 45 AND nombre = 'Manto Adhesivo Negro 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 135000 WHERE id = 36 AND nombre = 'Manto Colombia Fiberglass 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 210000 WHERE id = 34 AND nombre = 'Manto Metalex Fiberglass 2.0mm';  -- antes $96,000
UPDATE productos SET precio_venta = 270000 WHERE id = 47 AND nombre = 'Manto Texsa Aluadhesivo 2mm';  -- antes $96,000
UPDATE productos SET precio_venta = 175000 WHERE id = 37 AND nombre = 'Manto Colombia Fiberglass 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 210000 WHERE id = 43 AND nombre = 'Manto Edil ATV100 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 145000 WHERE id = 38 AND nombre = 'Manto IPA 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 230000 WHERE id = 35 AND nombre = 'Manto Metalex Fiberglass 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 140000 WHERE id = 40 AND nombre = 'Manto Roofer 3000 2.5mm';  -- antes $100,500
UPDATE productos SET precio_venta = 150000 WHERE id = 39 AND nombre = 'Manto IPA 2.7mm';  -- antes $102,300
UPDATE productos SET precio_venta = 270000 WHERE id = 46 AND nombre = 'Manto Fiberglass XT500 2.8mm';  -- antes $103,200
UPDATE productos SET precio_venta = 230000 WHERE id = 44 AND nombre = 'Manto Edil ATV30 3.0mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000 WHERE id = 88 AND nombre = 'Manto Gravillado Rojo 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000 WHERE id = 89 AND nombre = 'Manto Gravillado Verde 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 300000 WHERE id = 90 AND nombre = 'Manto Gravillado Gris 3mm';  -- antes $105,000
UPDATE productos SET precio_venta = 170000 WHERE id = 42 AND nombre = 'Manto Roofer 3500 3.0mm';  -- antes $105,000
UPDATE productos SET precio_venta = 290000 WHERE id = 48 AND nombre = 'Manto Adhesivo Texsa Negro 1.5mm';  -- antes $183,000

-- PENDIENTES (esperando respuesta del dueño):
--   Trapezoidal Cresta Alta colores 5.9m (63,65,67,69) y 11.8m (64,66,68,70): ¿5.9m=180.000 y 11.8m=360.000?
--   59 Colonial Transparente 5.90m: ¿450.000 o 250.000?
--   5/6 Cresta Baja, 73 Cresta Baja Blanca, 22 Asfalto medio cuñete, 41 Roofer 2500: sin precio
--   82-87 capuchones sueltos, 1-4 tejas repetidas: ¿ocultar (activo = false)?
--   Nuevos: Sikaflex Universal 60.000, Cinta Flanche Edil 20cm 70.000
COMMIT;
