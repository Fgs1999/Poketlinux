# Visión del proyecto

## Resumen

PocketLinux G81 busca ejecutar un escritorio Linux ARM64 usable en el **HONOR
X5c** sin root, sin emulación x86 y sin modificar el sistema Android del
fabricante. La aplicación anfitriona será Android nativa y el entorno Linux se
ejecutará como un runtime separado basado en Debian 13 Trixie ARM64.

Este documento describe la aspiración a largo plazo. El estado real del
proyecto es el Hito 0: solo existen documentos, plantillas y un workflow de
comprobación. Véase [ROADMAP.md](ROADMAP.md) para ver qué está hecho y qué no.

## Problema que se quiere resolver

Un teléfono Android moderno tiene CPU ARM64 y suficiente memoria para tareas
de escritorio ligeras, pero no ofrece un entorno Linux de escritorio cómodo,
persistente y con herramientas de línea de comandos y gestor de archivos. Las
soluciones habituales suelen requerir root, emulación o soluciones gráficas
difíciles de usar en una pantalla táctil.

PocketLinux G81 se centra en un caso concreto: el HONOR X5c con MediaTek Helio
G81, 4 GB de RAM y Android 15 / MagicOS 9. El enfoque específico permite
documentar limitaciones reales en lugar de promesas genéricas.

## Objetivo general

Proporcionar una forma práctica de iniciar un escritorio Linux ligero en el
HONOR X5c sin root, con una arquitectura modular y con evidencia documentada
de cada decisión técnica.

## Objetivos específicos

1. Definir una base documental y organizativa sólida (Hito 0).
2. Verificar el perfil real del dispositivo y la viabilidad del runtime Linux
   sin root (Hito 1).
3. Construir una aplicación anfitriona Android nativa (Hito 2).
4. Integrar Debian 13 Trixie ARM64 mediante Shroot o PRoot, según los
   resultados obtenidos (Hito 3).
5. Ofrecer XFCE Hybrid con Thunar y XFCE Terminal como únicas aplicaciones de
   escritorio iniciales, adaptado a pantalla táctil y modo PC (Hito 4).
6. Evaluar el renderizado por software como base de compatibilidad y PanVK
   como aceleración Vulkan experimental (Hito 5).
7. Investigar PipeWire y un futuro puente de audio hacia Android (Hito 6).
8. Estabilizar el conjunto y publicar la primera versión cuando exista
   evidencia suficiente (Hito 7).

## Principios

- **Evidencia antes que suposiciones.** Cada afirmación técnica se etiqueta
  como comprobada, dato de referencia, hipótesis o pendiente de prueba.
- **Sin root.** No se usan exploits, no se desbloquea el cargador de arranque
  ni se modifica el sistema del fabricante.
- **Sin emulación x86.** El runtime es ARM64 nativo.
- **Separación de procesos.** Android/Bionic y Linux/glibc no se mezclan; se
  comunican mediante una frontera IPC explícita.
- **Modularidad.** La aplicación anfitriona, el runtime, los gráficos, la
  entrada y el audio se documentan como componentes separados.
- **Compatibilidad primero en gráficos.** El renderizado por software es la
  base de compatibilidad; PanVK es una línea de investigación experimental.
- **Mínimo privilegio.** La aplicación solo debe usar las capacidades que
  necesita y que Android permite a una app normal.
- **Honestidad en la documentación.** No se declara una función implementada
  cuando solo es un objetivo.

## No objetivos

- Rootear el dispositivo o eludir las restricciones del fabricante.
- Reemplazar Android como sistema operativo principal.
- Emular código x86.
- Ofrecer una distribución Linux completa lista para producción en el Hito 0.
- Integrar aplicaciones de escritorio adicionales más allá de Thunar y XFCE
  Terminal en la primera etapa.
- Prometer aceleración gráfica o de audio antes de medirla en el HONOR X5c.
- Copiar o integrar código de los proyectos de referencia sin revisar su
  licencia.

## Público previsto

- Personas con un HONOR X5c interesadas en un entorno Linux de escritorio sin
  root.
- Personas colaboradoras interesadas en runtime Linux sobre Android, gráficos
  Mali, entrada táctil, audio e integración IPC.
- Cualquier persona que quiera reproducir o rebatir los resultados con
  evidencia.

## Criterios de éxito a largo plazo

El proyecto considerará alcanzada su visión cuando, con evidencia reproducible
en el HONOR X5c:

1. La aplicación se instale y arranque en Android 15 / MagicOS 9 sin root.
2. Debian 13 Trixie ARM64 arranque dentro del runtime elegido.
3. XFCE Hybrid sea usable con pantalla táctil y con modo PC.
4. Thunar y XFCE Terminal funcionen como aplicaciones iniciales.
5. El renderizado por software sea una alternativa de compatibilidad estable.
6. PanVK haya sido evaluado y exista una conclusión documentada, sea positiva
   o negativa.
7. El puente de audio con PipeWire funcione o exista una conclusión documentada
   sobre su viabilidad.

Ninguno de estos criterios está cumplido en el Hito 0.

## Alcance del Hito 0

El Hito 0 solo crea el repositorio, su documentación, sus plantillas y su
comprobación automática. No incluye aplicación Android, runtime Linux,
experimentos de gráficos ni audio. Cualquier referencia a esos temas en esta
documentación describe objetivos o preguntas de investigación.
