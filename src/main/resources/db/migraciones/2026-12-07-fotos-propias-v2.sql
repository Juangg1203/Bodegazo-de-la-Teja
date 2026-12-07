-- Fotos propias mejoradas (recorte limpio, sombra, luz) 2026-12-07.
SET search_path TO bodegazo, public;

UPDATE productos SET imagen_principal = '/images/productos/propia2-asfalto-liquido-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('ASF-LIQ-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia2-cemento-plastico-ipa-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('CEM-IPA-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia2-alumol-ipa-cunete.jpg', fecha_actualizacion = now() WHERE codigo IN ('ALU-IPA-MC', 'ALU-IPA-CU');
UPDATE productos SET imagen_principal = '/images/productos/propia2-emulsion-sika-medio-galon.jpg', fecha_actualizacion = now() WHERE codigo IN ('EMU-SIK-MG');
UPDATE productos SET imagen_principal = '/images/productos/propia2-manto-ipa.jpg', fecha_actualizacion = now() WHERE codigo IN ('MIPA-25', 'MIPA-27');
