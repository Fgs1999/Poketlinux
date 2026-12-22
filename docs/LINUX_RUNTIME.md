# Runtime Linux

## Estado

Diseño objetivo. En el Hito 0 no se ha descargado, integrado ni probado ningún
runtime Linux ni imagen de Debian. Shroot es el candidato principal y PRoot es
la alternativa, ambos sin validar en el HONOR X5c.

## Requisitos

- Arquitectura ARM64 nativa, sin emulación x86.
- Funcionamiento sin root y sin desbloquear el cargador de arranque.
- Distribución Debian 13 Trixie ARM64 con espacio de usuario glibc.
- Ejecución dentro del sandbox de una aplicación Android normal.
- Separación limpia respecto a Android/Bionic mediante IPC.
- Uso moderado de memoria, almacenamiento y batería.
- Instalación, arranque y parada controlables desde la app anfitriona.

## Distribución base: Debian 13 Trixie ARM64

Debian 13 Trixie es la distribución objetivo del runtime. Se elige porque es
una distribución libre conocida, con soporte ARM64 y con las herramientas
necesarias para XFCE, Thunar y XFCE Terminal.

Pendiente de definir:

- Método de obtención o construcción de la imagen ARM64.
- Tamaño final y forma de empaquetado.
- Estrategia de actualización y copia de seguridad.
- Dónde se almacena la imagen: se prevé el almacenamiento privado de la app,
  como hipótesis a validar.
- Cómo se gestionan los permisos de licencias de los paquetes Debian: cada
  paquete conserva su propia licencia.

La imagen Debian no se almacena en este repositorio.

## Runtime candidato principal: Shroot

**Estado:** hipótesis, pendiente de prueba.

Según la descripción pública de su repositorio, Shroot es un runtime Linux
nativo ARM64 para Android y Linux. El proyecto lo considera el candidato
principal porque busca ejecutar Linux sin emulación en ARM64 y está orientado
al uso sin root. El estudio de su funcionamiento interno, sus requisitos y sus
limitaciones se encuentra en [SHROOT.md](../research/SHROOT.md).

No se asume que funcione en Android 15 / MagicOS 9 ni en el kernel 6.6.118 del
HONOR X5c. Debe probarse.

## Alternativa: PRoot

**Estado:** hipótesis, pendiente de prueba.

PRoot es una herramienta de espacio de usuario que intercepta llamadas al
sistema para ofrecer un entorno tipo `chroot` sin privilegios de root. Se
incluye como alternativa porque no requiere root y tiene un enfoque conocido
en entornos Linux sobre Android. Sus detalles y su plan de evaluación están en
[PROOT.md](../research/PROOT.md).

No se asume que sea compatible ni que su rendimiento sea suficiente en el
HONOR X5c.

## Comparación preliminar

La tabla recoge criterios a evaluar; no contiene resultados.

| Criterio | Shroot | PRoot |
| --- | --- | --- |
| Enfoque | Runtime nativo ARM64 orientado a Android (según descripción pública) | Interceptación de llamadas al sistema en espacio de usuario |
| Requisito de root | Sin root como objetivo | Sin root como objetivo |
| Compatibilidad con Android 15 / MagicOS 9 | Pendiente de prueba | Pendiente de prueba |
| Compatibilidad con kernel 6.6.118 | Pendiente de prueba | Pendiente de prueba |
| Rendimiento y latencia | Pendiente de medir | Pendiente de medir |
| Uso de memoria | Pendiente de medir | Pendiente de medir |
| Integración con la app anfitriona | Pendiente de estudiar | Pendiente de estudiar |
| Licencia del proyecto de referencia | GPL-3.0 según metadatos de GitHub (no auditada) | Revisar antes de cualquier reutilización |
| Código copiado o integrado en H0 | Ninguno | Ninguno |

## Riesgos

- **Restricciones de Android:** `ptrace`, espacios de nombres, SELinux y las
  políticas del fabricante pueden impedir o limitar el runtime.
- **Licencias:** si en el futuro se distribuye un binario de Shroot o PRoot
  junto con la aplicación, deben revisarse las obligaciones de su licencia
  (GPL-3.0 en el caso declarado por Shroot). No se ha hecho análisis legal.
- **Rendimiento:** 4 GB de RAM y una CPU de dos núcleos de alto rendimiento
  pueden ser insuficientes para un escritorio completo si el runtime añade
  sobrecarga.
- **Mantenimiento:** los cambios de Android, del kernel o de los proyectos de
  referencia pueden romper la integración.
- **Almacenamiento:** una imagen Debian y las aplicaciones pueden ocupar
  bastante espacio; deben medirse cuotas y espacio libre.
- **Estabilidad:** procesos en segundo plano de Android pueden cerrar el
  runtime si no se gestiona bien el ciclo de vida.

## Plan de evaluación (H1)

1. Leer la documentación de Shroot y PRoot y registrar requisitos.
2. Preparar un experimento mínimo en el HONOR X5c sin root, con una imagen
   Debian 13 Trixie ARM64 en el almacenamiento de la app o un directorio de
   prueba.
3. Ejecutar comandos básicos y medir arranque, memoria y estabilidad.
4. Probar el lanzamiento de XFCE con renderizado por software.
5. Comparar resultados con los criterios anteriores.
6. Registrar la decisión en [DECISIONS.md](DECISIONS.md) y las evidencias en
   `research/`.

Criterios de salida: evidencia reproducible de al menos un runtime que permita
ejecutar Debian 13 Trixie ARM64 y XFCE Hybrid sin root, o un informe que
explique por qué no es viable en este dispositivo.

## Regla de honestidad

Ningún resultado publicado en otro dispositivo se considera prueba para el
HONOR X5c. Toda afirmación sobre el runtime debe estar respaldada por una
prueba propia o etiquetada como hipótesis.
