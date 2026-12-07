-- Fotos reales de productos, segunda ronda (2026-12-07).
SET search_path TO bodegazo, public;

UPDATE productos SET imagen_principal = '/images/productos/emulsion-fiberglass-galon.jpg', fecha_actualizacion = now() WHERE codigo IN ('EMU-FIB-14', 'EMU-FIB-1G');
UPDATE productos SET imagen_principal = '/images/productos/emulsion-fiberglass-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('EMU-FIB-MC', 'EMU-FIB-CU');
UPDATE productos SET imagen_principal = '/images/productos/impac-7000-galon.jpg', fecha_actualizacion = now() WHERE codigo IN ('IMPAC7000-1G');
UPDATE productos SET imagen_principal = '/images/productos/manto-metalex-fiberglass.jpg', fecha_actualizacion = now() WHERE codigo IN ('MTX-2', 'MTX-25');
UPDATE productos SET imagen_principal = '/images/productos/manto-adhesivo-negro.jpg', fecha_actualizacion = now() WHERE codigo IN ('MADH-NEGRO');
UPDATE productos SET imagen_principal = '/images/productos/manto-fiberglass-xt500.jpg', fecha_actualizacion = now() WHERE codigo IN ('MFIB-XT500');
UPDATE productos SET imagen_principal = '/images/productos/cinta-flanche-edil.jpg', fecha_actualizacion = now() WHERE codigo IN ('CINTA-EDIL-10', 'CINTA-EDIL-15', 'CINTA-EDIL-20', 'CINTA-EDIL-30');
UPDATE productos SET imagen_principal = '/images/productos/teja-colonial-naranja.jpg', fecha_actualizacion = now() WHERE codigo IN ('TCOL-590-NAR', 'TCOL-1180-NAR');
UPDATE productos SET imagen_principal = '/images/productos/teja-colonial-negra.jpg', fecha_actualizacion = now() WHERE codigo IN ('TCOL-590-NEG', 'TCOL-1180-NEG');
UPDATE productos SET imagen_principal = '/images/productos/teja-colonial-transparente.jpg', fecha_actualizacion = now() WHERE codigo IN ('TCOL-590-TRP');
UPDATE productos SET imagen_principal = '/images/productos/teja-trapezoidal-traslucida.jpg', fecha_actualizacion = now() WHERE codigo IN ('TTA-590-TRL-15');
UPDATE productos SET imagen_principal = '/images/productos/caballete-colonial-naranja.jpg', fecha_actualizacion = now() WHERE codigo IN ('CAB-COL-NAR');
UPDATE productos SET imagen_principal = '/images/productos/caballete-trapezoidal-azul.jpg', fecha_actualizacion = now() WHERE codigo IN ('CAB-TRA-AZU');
UPDATE productos SET imagen_principal = '/images/productos/limatesa-colonial-naranja.jpg', fecha_actualizacion = now() WHERE codigo IN ('LIM-COL-NAR');
UPDATE productos SET imagen_principal = '/images/productos/limatesa-colonial-terracota.jpg', fecha_actualizacion = now() WHERE codigo IN ('LIM-COL-TER');
