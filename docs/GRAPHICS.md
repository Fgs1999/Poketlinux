# Gráficos

## Estado

Línea de investigación. En el Hito 0 no se ha implementado ni probado ningún
sistema gráfico en el HONOR X5c. Este documento describe dos rutas que deben
evaluarse por separado y una regla del proyecto: **el renderizado por software
es la alternativa de compatibilidad; PanVK es la línea experimental.**

## Objetivo

Mostrar el escritorio XFCE Hybrid dentro de la aplicación anfitriona Android
con una calidad y una respuesta suficientes para pantalla táctil y modo PC,
usando solo capacidades disponibles sin root.

## Ruta A: renderizado por software

**Estado:** hipótesis, pendiente de prueba.

La ruta de compatibilidad usa rasterización por software en el lado Linux, por
ejemplo mediante los rasterizadores por software de Mesa (como `llvmpipe` o
`swrast`, candidatos a evaluar). Ventajas esperadas:

- No depende de controladores Vulkan experimentales ni de acceso directo a la
  GPU desde la app.
- Reduce el riesgo de fallos o bloqueos por controlador gráfico.
- Permite que XFCE y las aplicaciones funcionen en el entorno sin root.

Preguntas abiertas:

- ¿Qué servidor gráfico y qué mecanismo de presentación son viables dentro de
  la app sin root?
- ¿Qué rendimiento ofrece la CPU Cortex-A75/A55 con 4 GB de RAM compartida?
- ¿Cuánto consume el renderizado por software y cuánto calienta el
  dispositivo?
- ¿Qué resolución y escala son usables en la pantalla del HONOR X5c?

Estas preguntas se responderán en H1 y H5 mediante mediciones reproducibles,
no por estimaciones.

## Ruta B: PanVK experimental

**Estado:** hipótesis, pendiente de prueba.

PanVK es el controlador Vulkan de código abierto de Mesa para GPU Arm Mali de
la familia Panfrost, según la documentación pública de Mesa. La aceleración
Vulkan para la Mali-G52 MC2 del HONOR X5c es una línea de investigación
experimental.

Referencias relacionadas (solo estudio, sin integración):

- [Mesa](../research/REFERENCES.md) y su documentación pública.
- [PANVK.md](../research/PANVK.md) en este repositorio, con las referencias
  externas y las preguntas abiertas.

Aspectos que condicionan la viabilidad:

- **Interfaz del kernel:** los proyectos comunitarios difieren entre usar el
  controlador Panfrost en el kernel o comunicarse con el `mali_kbase`
  propietario de Android. Debe identificarse qué interfaz expone el kernel
  6.6.118 del HONOR X5c.
- **Acceso desde la app sin root:** obtener acceso a los nodos de
  renderizado y a la memoria gráfica desde el sandbox de una aplicación
  Android es un interrogante pendiente de prueba.
- **Integración con XFCE:** XFCE es un escritorio X11; usar Vulkan como
  aceleración del escritorio requeriría una capa de traducción gráfica (por
  ejemplo, un enfoque basado en Zink), lo cual es una hipótesis adicional.
- **Estabilidad:** los controladores experimentales pueden causar bloqueos,
  reinicios del compositor o fallos de la GPU.
- **Seguridad y SELinux:** las políticas de Android pueden impedir el acceso
  aunque el controlador sea técnicamente compatible.
- **Recursos:** el uso de memoria de un controlador Vulkan compite con el
  presupuesto de 4 GB.

Ninguno de estos puntos está resuelto. La existencia de forks para Mali-G52 no
demuestra que funcionen en el HONOR X5c.

## Advertencia sobre otros dispositivos

Los resultados publicados en otros teléfonos, incluso con una GPU Mali-G52
MC2, **no garantizan compatibilidad con el HONOR X5c**. Cambian el SoC, la
revisión de la GPU, el kernel, la interfaz `mali_kbase`, la versión de
Android, las políticas SELinux, los blobs del fabricante, el tamaño de página
y el estado de la pantalla. Cualquier referencia externa debe tratarse como
pista de investigación, no como prueba.

## Plan de evaluación

1. **Inventario (H1):** documentar las capacidades gráficas reportadas por el
   dispositivo y las interfaces accesibles desde una app sin root.
2. **Base por software (H1/H5):** demostrar un escritorio XFCE mínimo con
   renderizado por software y medir respuesta y memoria.
3. **Estudio de PanVK (H5):** revisar las referencias, elegir la línea más
   prometedora y aislar el experimento.
4. **Prueba mínima (H5):** intentar una prueba Vulkan mínima que cree una
   instancia y un dispositivo, si el entorno lo permite.
5. **Criterios de decisión:** la aceleración solo se adoptará si es estable,
   reproduce resultados, no rompe la seguridad y no degrada la experiencia
   general. Si no se cumple, se mantiene el renderizado por software y se
   documenta el bloqueo.

## No compromisos

El proyecto no elige todavía un servidor gráfico concreto, un fork de PanVK ni
una capa de traducción. Tampoco promete aceleración gráfica. La decisión final
se registrará en [DECISIONS.md](DECISIONS.md) cuando exista evidencia.
