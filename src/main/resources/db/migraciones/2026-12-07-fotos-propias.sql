-- Fotos tomadas en la bodega por el dueño (2026-12-07), reemplazan las de internet.
SET search_path TO bodegazo, public;

UPDATE productos SET imagen_principal = '/images/productos/propia-asfalto-liquido-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('ASF-LIQ-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia-cemento-plastico-ipa-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('CEM-IPA-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia-alumol-ipa-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('ALU-IPA-MC', 'ALU-IPA-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia-emulsion-sika-medio-galon.jpg', fecha_actualizacion = now() WHERE codigo IN ('EMU-SIK-MG');
UPDATE productos SET imagen_principal = '/images/productos/propia-manto-ipa.jpg', fecha_actualizacion = now() WHERE codigo IN ('MIPA-25', 'MIPA-27');
