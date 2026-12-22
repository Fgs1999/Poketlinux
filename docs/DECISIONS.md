# Registro de decisiones de arquitectura

Este documento registra decisiones relevantes del proyecto. Cada decisión
tiene un identificador, un estado, un contexto, la decisión tomada y sus
consecuencias.

Estados posibles:

- **Propuesta:** en discusión.
- **Aceptada:** vigente.
- **Sustituida:** reemplazada por otra decisión.
- **Rechazada:** descartada.

## ADR-0001 — Licencia Apache 2.0 para el código original

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el proyecto necesita una licencia abierta para su código
original, incluyendo futura aplicación Android, scripts y documentación.

**Decisión:** publicar el código original bajo Apache License 2.0.

**Consecuencias:**

- Incluye una concesión explícita de patentes.
- Es permisiva y compatible con GPLv3, lo que facilita la convivencia con
  proyectos del ecosistema Linux bajo esa licencia.
- Las dependencias y proyectos externos conservan sus propias licencias.
- Antes de distribuir componentes de terceros se revisarán sus obligaciones.

## ADR-0002 — Documentación en español y nombres en inglés

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el proyecto está dirigido a una comunidad hispanohablante, pero
las herramientas, los repositorios y el código suelen usar inglés.

**Decisión:** toda la documentación se escribe en español técnico claro; los
nombres de archivos, carpetas, ramas, etiquetas y código usan inglés.

**Consecuencias:**

- Se facilita la lectura a personas hispanohablantes.
- La estructura del repositorio sigue convenciones habituales.
- Las traducciones futuras podrán añadirse sin renombrar archivos.

## ADR-0003 — Flujo de ramas y estilo de commits

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el repositorio parte de un único `README.md` y se desarrollará
por hitos progresivos.

**Decisión:** usar `main` como rama estable protegida, ramas descriptivas por
tipo y hito (`feature/hN-descripcion`, `fix/`, `docs/`, `research/`, `ci/`) y
commits con estilo Conventional Commits. Los cambios llegan a `main` solo
mediante revisión y autorización.

**Consecuencias:**

- El historial es legible y trazable por hito.
- Ningún cambio se integra sin revisión.
- Las ramas del Hito 0 deben documentar su alcance en la pull request.

## ADR-0004 — Debian 13 Trixie ARM64 como sistema base

- **Fecha:** 2026-12-22
- **Estado:** Aceptada como objetivo, sujeta a validación en H1

**Contexto:** el runtime necesita una distribución Linux ARM64 con espacio de
usuario glibc y herramientas de escritorio ligeras.

**Decisión:** fijar Debian 13 Trixie ARM64 como sistema base objetivo.

**Consecuencias:**

- Las pruebas de H1 usarán esa distribución.
- Cada paquete Debian conservará su propia licencia.
- La viabilidad de arranque en el HONOR X5c está pendiente de prueba.
- La forma de obtener, almacenar y actualizar la imagen está pendiente.

## ADR-0005 — Shroot como candidato principal y PRoot como alternativa

- **Fecha:** 2026-12-22
- **Estado:** Aceptada como estrategia de investigación

**Contexto:** se necesita un runtime Linux ARM64 sin root y sin emulación x86.

**Decisión:** investigar Shroot como candidato principal y PRoot como
alternativa, sin adoptar ninguno de forma definitiva antes de las pruebas en
el HONOR X5c.

**Consecuencias:**

- Ningún código de Shroot o PRoot se copia o integra en H0.
- Las obligaciones de sus licencias se revisarán antes de cualquier
  distribución conjunta.
- La decisión final del runtime se registrará como nueva ADR tras H1.
- Los resultados en otros dispositivos no se consideran prueba.

## ADR-0006 — Renderizado por software como base y PanVK como experimento

- **Fecha:** 2026-12-22
- **Estado:** Aceptada; elección final aplazada hasta H1/H5

**Contexto:** PanVK para Mali-G52 MC2 es experimental y no está verificado en
el HONOR X5c. El proyecto necesita una ruta de compatibilidad.

**Decisión:** tratar el renderizado por software como alternativa de
compatibilidad y PanVK como línea de investigación aislada. No elegir un
servidor gráfico ni un fork de PanVK en H0.

**Consecuencias:**

- El escritorio debe poder funcionar sin PanVK.
- Cualquier mejora gráfica experimental debe ser opcional y reversible.
- Los resultados negativos de PanVK se documentarán sin ocultarlos.
- Se evita comprometerse con soluciones gráficas no verificadas.

## ADR-0007 — Sin archivo NOTICE en el Hito 0

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** la Apache License 2.0 permite un archivo `NOTICE` para avisos de
atribución de material de terceros. En el Hito 0 no se ha incorporado código,
documentación ni recursos de terceros.

**Decisión:** no crear `NOTICE` todavía. Las referencias externas se citan
solo como enlaces en `research/REFERENCES.md`.

**Consecuencias:**

- No hay obligaciones de atribución de terceros en este hito.
- Si en el futuro se incorpora material que requiera aviso, se añadirá
  `NOTICE` y se actualizarán las licencias y el registro de cambios.

## ADR-0008 — Frontera IPC entre Bionic y glibc

- **Fecha:** 2026-12-22
- **Estado:** Aceptada; mecanismo pendiente

**Contexto:** Android usa Bionic y Debian usa glibc. Mezclar bibliotecas o
cargar binarios Linux en el proceso Android es inviable e inseguro.

**Decisión:** separar ambos entornos en procesos distintos y comunicarlos solo
mediante una frontera IPC con contrato explícito. El mecanismo concreto
(sockets Unix, tuberías, memoria compartida u otros) se decidirá en H2 con
pruebas.

**Consecuencias:**

- No se enlazan bibliotecas entre entornos.
- El contrato IPC debe documentarse y versionarse.
- Las pruebas deben medir latencia y consumo del transporte elegido.

## ADR-0009 — Auditoría de solo lectura antes de implementar el runtime

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** antes de implementar el runtime Linux o experimentar con PanVK
se necesita evidencia real del HONOR X5c. Varias suposiciones del perfil
(kernel, tamaño de página, nodos gráficos, permisos, SELinux, memoria y
librerías Vulkan) pueden cambiar la arquitectura.

**Decisión:** preparar el Hito 0A como una auditoría de solo lectura, con
comandos de consulta ejecutables desde aShell o ADB sin root, y clasificar
cada resultado como **Comprobado**, **No disponible**, **No permitido** o
**Pendiente de verificación**. El procedimiento está en
[DEVICE_AUDIT.md](DEVICE_AUDIT.md).

**Consecuencias:**

- La auditoría no cambia permisos, SELinux, nodos del kernel ni
  configuraciones del sistema.
- Los resultados obtenidos con el UID `shell` no demuestran el acceso desde
  una APK normal; esa comprobación queda pendiente de una app de prueba.
- No se declara ningún dato del dispositivo como **Comprobado** sin salida
  real de la unidad.
- La auditoría no sustituye las pruebas del Hito 1 ni de los hitos
  posteriores.

## Incógnitas que resuelve la auditoría (Hito 0A)

La auditoría se ejecutó en la unidad el 2026-12-22 desde aShell con UID
`shell`. Los resultados completos están en
[DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md). El estado de cada
incógnita se actualizó con la evidencia recibida.

| ID | Incógnita | Resultado de la auditoría | Estado |
| --- | --- | --- | --- |
| Q-001 | Modelo, build exacta y versión de MagicOS de la unidad | HONOR `NLA-LX3`, dispositivo `HNNLA-M`, build `NLA-L03 9.0.0.337(C69E4R1P1)`. La propiedad `magic` no se consultó | Comprobado (build); versión de MagicOS pendiente de verificación |
| Q-002 | Versión exacta de Android y parche de seguridad | Android 15, SDK 35, parche 2026-10-01 | Comprobado |
| Q-003 | Versión y arquitectura reales del kernel | `6.6.118-android15-8-g21be90ecfb5e-ab15480137-4k`, `aarch64` | Comprobado |
| Q-004 | Tamaño de página del kernel | 4096 bytes | Comprobado |
| Q-005 | ABI soportadas en 64 y 32 bits | Solo `arm64-v8a`; no se lista ABI de 32 bits | Comprobado |
| Q-006 | SoC y plataforma declarados por Android | `ro.hardware=mt6768`, `/proc/cpuinfo` `MT6769V/CB`; `ro.board.platform` y `ro.soc.*` no consultados | Comprobado (parcial); pendiente de verificación |
| Q-007 | Si `/dev/mali0` existe y qué permisos tiene | Existe, `crw-rw-rw- system graphics` | Comprobado |
| Q-008 | Contexto SELinux de `/dev/mali0` y nodos gráficos | `/dev/mali0`: `u:object_r:gpu_device:s0`; `/dev/dri/card0`: `u:object_r:dri_device:s0` | Comprobado |
| Q-009 | Modo de SELinux y contexto del proceso shell | `Enforcing`; shell `u:r:shell:s0`, UID 2000, sin capacidades | Comprobado |
| Q-010 | Nodos DMA-HEAP e ION disponibles | `/dev/dma_heap` con 12 nodos; `/dev/ion` no existe; `/sys/kernel/dmabuf/buffers` existe | Comprobado |
| Q-011 | Implementación de EGL, GLES y gralloc del fabricante | `ro.hardware.egl=meow`, GLES 3.2 Mali-G52 MC2, `libGLES_mali.so`; gralloc no consultado | Comprobado (parcial); gralloc pendiente de verificación |
| Q-012 | Configuración y bibliotecas Vulkan instaladas | `ro.hardware.vulkan=mali`, `vulkan.mali.so` y `libvulkan.so`; carga 182 sin fallos; configuración ICP no consultada | Comprobado (parcial); ICP pendiente de verificación |
| Q-013 | Versión gráfica y composición reportadas por SurfaceFlinger | Composer 3.3, RenderEngine GLES, `vulkan_renderengine=false`, HWC activo | Comprobado |
| Q-014 | Resolución y densidad de pantalla | 720×1600, densidad 320, 60/90 Hz; `wm` falla desde shell | Comprobado |
| Q-015 | Memoria total y disponible reales | 3,887,592 kB totales; 1,374,388 kB disponibles en reposo | Comprobado |
| Q-016 | Swap, zram y límites de heap de Android | zram 6,291,452 kB con 2,832,800 kB en uso; límites `dalvik.vm.*` no consultados | Comprobado (zram); heap pendiente de verificación |
| Q-017 | Almacenamiento libre para datos y almacenamiento compartido | 104G totales, 76G usados, 28G libres | Comprobado |
| Q-018 | Estado térmico y temperaturas en reposo | Estado 0; CPU/GPU/SOC 55.3 °C; batería 38.9 °C; skin 37.946 °C; zonas sysfs sin capturar | Comprobado (HAL); sysfs pendiente de verificación |
| Q-019 | Espacios de nombres visibles y estado de root/depuración | Sin `su`, `CapEff=0`, Shizuku en UID shell; `/proc/self/ns` y `ro.debuggable`/`ro.secure` no consultados | Comprobado (root); espacios de nombres y props pendientes de verificación |
| Q-020 | Si una APK normal puede acceder a los mismos nodos que shell | Sin prueba desde APK; MagicDesk creó un dispositivo Vulkan en esta unidad | Pendiente de verificación |

Las decisiones de runtime, sistema base y PanVK (ADR-0004, ADR-0005 y
ADR-0006) no se cierran con esta auditoría. La auditoría aporta la base de
evidencias para revisarlas en H1. En particular, la existencia de Vulkan Mali
funcional en otra app no demuestra que PanVK funcione en esta unidad.

## ADR-0010 — Shroot como runtime principal propuesto y PRoot como respaldo

- **Fecha:** 2026-12-22
- **Estado:** Aceptada como estrategia; sujeta a la sonda del Hito 0C

**Contexto:** el Hito 0B auditó el código de Shroot 1.2.0 y MagicDesk 2.5.0.
Shroot ejecuta ELF ARM64 nativos sobre el kernel anfitrión con un supervisor
independiente, almacén de inodos SQLite, lanzamientos aislados y sockets
enrutados. Declara Linux 5.15 como mínimo y no tiene evidencia publicada en
Android 15 ni en kernel 6.6.118. No concede acceso a `/dev/mali0` y no es un
sandbox de seguridad.

**Decisión:** proponer Shroot como runtime principal de Poketlinux y conservar
PRoot como alternativa si la sonda falla por kernel, SELinux o políticas del
fabricante. La adopción definitiva se decidirá con evidencia del HONOR X5c.

**Consecuencias:**

- El Hito 0C debe probar primero `shroot --probe` y un lanzamiento mínimo con
  Debian 13 Trixie ARM64 en el HONOR X5c.
- La app Kotlin no cargará bibliotecas de Shroot en ART; el runtime se invoca
  como proceso separado mediante una capa `runtime-core`.
- No se incluirá PanVK-Kbase como capacidad de Shroot; el acceso a
  `/dev/mali0` se estudiará aparte en H5.
- Las imágenes y programas invitados se tratan como código de confianza.
- El análisis completo está en [SHROOT_AUDIT.md](SHROOT_AUDIT.md) y
  [MAGICDESK_AUDIT.md](MAGICDESK_AUDIT.md).

## ADR-0011 — Obligaciones GPLv3 si se distribuye Shroot

- **Fecha:** 2026-12-22
- **Estado:** Propuesta; requiere revisión antes de distribuir una APK

**Contexto:** Shroot y MagicDesk se publican bajo GPLv3 (MagicDesk como
GPL-3.0-only, con avisos MIT anteriores conservados). El código propio de
Poketlinux es Apache 2.0. `libshroot` no ofrece una excepción de enlace.

**Propuesta:** si Poketlinux distribuye una APK con Shroot, aceptar que la obra
combinada se distribuye bajo GPLv3 y publicar el código fuente correspondiente,
incluidos cambios, dependencias fijadas y scripts de compilación. No copiar
código de MagicDesk sin revisar antes la licencia y el alcance de la obra
combinada. El código original de Poketlinux mantiene su licencia fuera de esa
combinación.

**Consecuencias:**

- Antes de publicar binarios hay que decidir el modelo de licencia del proyecto
  y actualizar README, LICENSE/NOTICE y CHANGELOG.
- No se copia código de terceros en este hito.

## ADR-0012 — El acceso a `/dev/mali0` no forma parte de Shroot

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** la auditoría de código confirma que Shroot no contiene lógica de
Mali ni `mali_kbase`. Su único adaptador DRM virtual (`render_device.c`) está
condicionado a `/dev/kgsl-3d0` de Adreno y no aplica al HONOR X5c.

**Decisión:** no asumir que Shroot concede acceso a `/dev/mali0`. Mantener el
acceso a dispositivos gráficos como pregunta abierta del Hito 0C/H5 y probar el
acceso real desde una APK con su UID y SELinux.

## Incógnitas abiertas del Hito 0B

| ID | Incógnita | Estado |
| --- | --- | --- |
| Q-021 | ¿`shroot --probe` pasa con UID de app en el HONOR X5c (Android 15, kernel 6.6.118)? | Pendiente de prueba en HONOR X5c |
| Q-022 | ¿`shroot --probe` pasa con UID 2000 en el HONOR X5c? | Pendiente de prueba en HONOR X5c |
| Q-023 | ¿Shroot crea un entorno Debian 13 Trixie ARM64 en datos privados de la app con los 28 GB libres? | Pendiente de prueba en HONOR X5c |
| Q-024 | ¿Shroot ejecuta `shroot exec` con Debian glibc sin root en el HONOR X5c? | Pendiente de prueba en HONOR X5c |
| Q-025 | ¿Cuánto consumen Shroot y Debian en RAM y batería en reposo y con XFCE? | Pendiente de medir |
| Q-026 | ¿Funcionan los sockets enrutados de Shroot con el UID de la app y SELinux `Enforcing`? | Pendiente de prueba en HONOR X5c |
| Q-027 | ¿Puede una APK normal abrir `/dev/mali0` o `/dev/dri/card0`? | Pendiente de prueba en HONOR X5c |
| Q-028 | ¿Qué sobrecarga real tiene Shroot frente a PRoot en Cortex-A75/A55? | Pendiente de medir; solo hay datos de otro dispositivo |
| Q-029 | ¿Cómo trata MagicOS 9 los procesos invitados en segundo plano y el servicio en primer plano? | Pendiente de prueba en HONOR X5c |
| Q-030 | ¿Se usará el CLI empaquetado de Shroot o `libshroot` por JNI en la app Kotlin? | Pendiente de decidir en H2/H3 |
| Q-031 | ¿Qué modelo de licencia y distribución se adopta si se incluye Shroot GPLv3? | Pendiente de decisión |
| Q-032 | ¿Es viable reutilizar módulos gráficos de MagicDesk en H4 o conviene una presentación mínima propia? | Pendiente de evaluar en H4 |
| Q-033 | ¿El patrón de audio PipeWire/Pulse de MagicDesk funciona en el HONOR X5c? | Pendiente de prueba |
| Q-034 | ¿El kernel 6.6.118 admite todas las interfaces que Shroot necesita (`seccomp` notificación, `pidfd_open`, `memfd`, `ptrace` con UID de app)? | Pendiente de prueba en HONOR X5c |
| Q-035 | ¿Shroot y PRoot pueden coexistir como adaptadores de `runtime-core` sin duplicar la frontera IPC? | Hipótesis de diseño, evaluar en H3 |
