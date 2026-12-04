# Ventas del cuaderno por foto y Facturas de ingreso

## Dónde están
- **Ventas → Cargar ventas del cuaderno (foto)** (`/ventas/cuaderno`): foto de la página del día → el sistema la lee → revisas/corriges → al confirmar se registra la venta con la fecha de esa página y se descuenta el stock.
- **Bodega → Facturas de ingreso** (`/inventario/facturas`): foto de la factura del proveedor → se leen proveedor, número, fecha y productos → revisas → al confirmar se suma el stock. Una misma factura no se puede registrar dos veces.

## Activar la lectura automática (gratis)
1. Entra a https://aistudio.google.com/apikey con una cuenta de Google y crea una clave (no pide tarjeta).
2. En Render → tu servicio → **Environment** → agrega `GEMINI_API_KEY` con esa clave → guarda (se redepliega solo).
3. En local (Eclipse/terminal) define la misma variable de entorno antes de arrancar.

Sin la clave todo funciona igual, pero los renglones se escriben a mano mirando la foto.

Opcional: `GEMINI_MODEL` (por defecto `gemini-2.5-flash`, sin "razonamiento" para que sea rápido) si Google cambia el nombre del modelo.

Nota: en el plan gratuito de Gemini, Google puede usar las imágenes enviadas para mejorar sus modelos.
Las fotos no se guardan en el servidor del sistema.

## Si no lee la foto
En "Ventas del cuaderno" usa **Probar conexión con Google**: dice si la clave funciona y cuánto tarda Google en responder.
