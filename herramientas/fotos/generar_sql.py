"""Arma la migracion que asigna a cada producto su foto real.

Uso:  python3 herramientas/fotos/generar_sql.py
Lee herramientas/fotos/fotos.tsv y solo usa las fotos que existan en
src/main/webapp/images/productos/<archivo>.jpg. Los productos sin foto
conservan su icono actual.
"""
import os

RAIZ = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
CARPETA = os.path.join(RAIZ, 'src', 'main', 'webapp', 'images', 'productos')
SALIDA = os.path.join(RAIZ, 'src', 'main', 'resources', 'db', 'migraciones', '2026-12-05-fotos-productos.sql')

lineas = ['-- Fotos reales de los productos (2026-12-05).',
          '-- Generado por herramientas/fotos/generar_sql.py: no editar a mano.',
          'SET search_path TO bodegazo, public;', '']
faltan = []
for ln in open(os.path.join(RAIZ, 'herramientas', 'fotos', 'fotos.tsv'), encoding='utf-8'):
    ln = ln.rstrip('\n')
    if not ln.strip() or ln.startswith('#'):
        continue
    archivo, codigos = ln.split('\t')[:2]
    if not os.path.exists(os.path.join(CARPETA, archivo + '.jpg')):
        faltan.append(archivo)
        continue
    lista = ', '.join("'" + c.strip() + "'" for c in codigos.split(','))
    lineas.append(f"UPDATE productos SET imagen_principal = '/images/productos/{archivo}.jpg', "
                  f"fecha_actualizacion = now() WHERE codigo IN ({lista});")
open(SALIDA, 'w', encoding='utf-8').write('\n'.join(lineas) + '\n')
print('Fotos usadas:', len(lineas) - 4)
print('Sin foto (quedan con icono):', ', '.join(faltan) or 'ninguna')
