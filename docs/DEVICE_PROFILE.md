# Perfil del dispositivo objetivo

## Estado del documento

La auditoría de solo lectura del Hito 0A se ejecutó en la unidad HONOR X5c el
2026-12-22 desde aShell con UID `shell`. Los resultados están en
[DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md) y el procedimiento de
comandos está en [DEVICE_AUDIT.md](DEVICE_AUDIT.md).

Los valores de la primera tabla son los **datos de referencia** del proyecto.
La auditoría los contrastó con la unidad. Los campos de la sección **Resultados
de la auditoría (Hito 0A)** están rellenados con la salida real y clasificados
con su estado de evidencia.

Etiquetas de evidencia usadas en este documento:

- **Comprobado:** verificado en la unidad en la auditoría del 2026-12-22.
- **No disponible:** la consulta se ejecutó y el recurso o la herramienta no
  existe en la unidad.
- **No permitido:** la unidad denegó la consulta desde shell.
- **Pendiente de verificación:** no se consultó o requiere una prueba fuera
  del alcance del Hito 0A.

## Datos de referencia

| Campo | Valor | Estado |
| --- | --- | --- |
| Dispositivo | HONOR X5c | Comprobado (modelo `NLA-LX3`) |
| SoC | MediaTek Helio G81 / MT6769 | Comprobado (`MT6769V/CB`, `mt6768`) |
| CPU | 2× Cortex-A75 y 6× Cortex-A55 | Comprobado (partes `0xd0a` y `0xd05`) |
| GPU | Mali-G52 MC2, arquitectura Bifrost | Comprobado (GLES de SurfaceFlinger) |
| RAM | 4 GB física | Comprobado (3,887,592 kB visibles) |
| Sistema operativo | Android 15 / MagicOS 9 | Comprobado (Android 15, SDK 35; build 9.0.0.337) |
| Kernel | 6.6.118 ARM64 | Comprobado (kernel `4k`) |
| Root | No | Comprobado (sin `su`, Shizuku en UID shell) |

## Implicaciones de diseño

### CPU ARM64 heterogénea

La CPU combina dos núcleos Cortex-A75 de alto rendimiento (núcleos 6 y 7,
hasta 2.0 GHz) con seis núcleos Cortex-A55 de eficiencia energética (núcleos
0 a 5, hasta 1.7 GHz). Las tareas interactivas del escritorio y del runtime
pueden migrar entre núcleos según el planificador de Android. El rendimiento
real, la temperatura bajo carga y la respuesta táctil están pendientes de
medición.

### GPU Mali-G52 MC2

La GPU es una Mali-G52 MC2 de arquitectura Bifrost. La auditoría confirma
`GLES` Mali-G52 MC2 con OpenGL ES 3.2, `/dev/mali0` con etiqueta
`gpu_device` y el driver `mali_kbase` en sysfs. También existe
`/dev/dri/card0` con etiqueta `dri_device`. La compatibilidad de un controlador
Vulkan no depende solo del modelo comercial de GPU: también influyen la
interfaz del kernel, la versión de Android, SELinux y el acceso a dispositivos
gráficos desde una app sin root. Véase [GRAPHICS.md](GRAPHICS.md).

### Memoria limitada

Con 4 GB de RAM física compartida, Android, MagicOS, la app anfitriona, el
runtime Linux y XFCE compiten por el mismo presupuesto. En la auditoría había
1,374,388 kB disponibles de 3,887,592 kB totales, con 6,291,452 kB de zram y
2,832,800 kB de esa zram en uso. Cualquier diseño debe medir el consumo real
antes de fijar expectativas. No se asume que el rendimiento sea equivalente al
de un PC.

### Android 15 y MagicOS 9

La capa del fabricante puede aplicar políticas de ahorro de energía, cierre de
procesos en segundo plano y restricciones sobre la interfaz. La build es
`NLA-L03 9.0.0.337(C69E4R1P1)`. El comportamiento de la app anfitriona y de sus
procesos hijos está pendiente de prueba en esta versión concreta.

### Kernel 6.6.118 ARM64

El kernel implementa ARM64 con tamaño de página de 4096 bytes (`4k`). La
disponibilidad real de espacios de nombres, `ptrace`, interfaces gráficas y
otras capacidades para una aplicación sin root es una hipótesis que debe
comprobarse. La versión del kernel indicada no garantiza por sí sola que una
técnica de runtime funcione.

### Sin root

El proyecto no usa root, no desbloquea el cargador de arranque y no emplea
vulnerabilidades. En la unidad auditada SELinux está en `Enforcing`, el proceso
shell no tiene capacidades (`CapEff=0`) y no existe binario `su`. Shizuku
aparece ejecutándose en UID `shell` (2000), no como root. Todas las funciones
deben caber en las capacidades de una aplicación Android normal y en el runtime
en espacio de usuario.

## Verificación pendiente en el HONOR X5c

Las siguientes comprobaciones son de solo lectura y están previstas para el
Hito 1. No se han ejecutado en el Hito 0.

| Comprobación | Comando de referencia | Resultado |
| --- | --- | --- |
| Modelo y build | `getprop ro.product.model`, `getprop ro.build.display.id` | Comprobado en Hito 0A (`NLA-LX3`, `NLA-L03 9.0.0.337(C69E4R1P1)`) |
| Versión de Android | `getprop ro.build.version.release`, `getprop ro.build.version.sdk` | Comprobado en Hito 0A (15, SDK 35, parche 2026-10-01) |
| SoC y plataforma | `getprop ro.hardware`, `getprop ro.board.platform`, `getprop ro.soc.model` | Parcial: `ro.hardware=mt6768` y `MT6769V/CB`; `ro.board.platform` y `ro.soc.*` pendientes |
| Kernel y arquitectura | `uname -a` | Comprobado en Hito 0A (`6.6.118-android15-8-...-4k`, `aarch64`, página 4096) |
| CPU | `cat /proc/cpuinfo` | Comprobado en Hito 0A (6× Cortex-A55 y 2× Cortex-A75) |
| Memoria | `cat /proc/meminfo`, `getprop dalvik.vm.heapsize` | Parcial: `meminfo` comprobado; `dalvik.vm.*` pendiente |
| Almacenamiento disponible | `df -h` | Comprobado en Hito 0A (`/data` 104G, 28G libres) |
| ABI y librerías | `getprop ro.product.cpu.abi`, `ls /system/lib64` | Comprobado en Hito 0A (`arm64-v8a`; `libvulkan.so`, `libEGL.so`) |
| SELinux y estado de root | `getenforce`, `id` | Comprobado en Hito 0A (`Enforcing`, UID 2000, sin `su`) |
| Capacidades del kernel relevantes | `ls /proc/self/ns` y pruebas de `ptrace` en H1 | Pendiente (`/proc/self/ns` no se consultó; `ptrace` en H1) |
| Soporte gráfico reportado | Propiedades y pruebas de Vulkan/GLES en H1 | Parcial: Mali-G52 MC2, GLES 3.2 y Vulkan Mali presentes; pruebas de app propias pendientes |

Cada resultado se documenta con el estado de evidencia correspondiente y con
la fecha de la prueba. No se copian datos personales ni identificadores del
dispositivo innecesarios.

## Resultados de la auditoría (Hito 0A)

Fecha de la prueba: 2026-12-22. Método: aShell con UID `shell` (2000) y
contexto `u:r:shell:s0`. Los resultados completos están en
[DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md).

### Identidad y sistema

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| Fabricante (`ro.product.manufacturer`) | HONOR | Comprobado | 2026-12-22 |
| Modelo comercial (`ro.product.model`) | NLA-LX3 | Comprobado | 2026-12-22 |
| Nombre de dispositivo (`ro.product.device`) | HNNLA-M | Comprobado | 2026-12-22 |
| Build (`ro.build.display.id`) | NLA-L03 9.0.0.337(C69E4R1P1) | Comprobado | 2026-12-22 |
| Fingerprint (`ro.build.fingerprint`) | HONOR/NLA-LX3/HNNLA-M:15/HONORNLA-L03/9.0.0.337C69E4R1P1:user/release-keys | Comprobado | 2026-12-22 |
| Versión de Android (`ro.build.version.release`) | 15 | Comprobado | 2026-12-22 |
| Nivel de API (`ro.build.version.sdk`) | 35 | Comprobado | 2026-12-22 |
| Parche de seguridad (`ro.build.version.security_patch`) | 2026-10-01 | Comprobado | 2026-12-22 |
| Versión de MagicOS | 9.0.0.337 según la build; propiedad `magic` no consultada | Pendiente de verificación | 2026-12-22 |

### Kernel, CPU y ABI

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| Kernel (`uname -a`) | `6.6.118-android15-8-g21be90ecfb5e-ab15480137-4k #1 SMP PREEMPT Fri May 22 09:39:08 UTC 2026` | Comprobado | 2026-12-22 |
| Arquitectura (`uname -m`) | `aarch64` | Comprobado | 2026-12-22 |
| Tamaño de página (bytes) | 4096 | Comprobado | 2026-12-22 |
| Espacios de nombres visibles (`/proc/self/ns`) | No consultado | Pendiente de verificación | — |
| Núcleos de CPU y frecuencias | 6× Cortex-A55 (`0xd05`, 500 MHz–1.7 GHz) y 2× Cortex-A75 (`0xd0a`, 850 MHz–2.0 GHz) | Comprobado | 2026-12-22 |
| ABI principal (`ro.product.cpu.abi`) | `arm64-v8a` | Comprobado | 2026-12-22 |
| Lista de ABI (`ro.product.cpu.abilist64`, `abilist32`) | Solo `arm64-v8a`; no se lista ABI de 32 bits | Comprobado | 2026-12-22 |

### Plataforma MediaTek

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| Plataforma (`ro.board.platform`) | No consultado | Pendiente de verificación | — |
| Hardware (`ro.hardware`, `ro.boot.hardware`) | `mt6768` | Comprobado | 2026-12-22 |
| SoC declarado (`ro.soc.model`, `ro.soc.manufacturer`) | No consultado; `/proc/cpuinfo` indica `MT6769V/CB` | Pendiente de verificación | — |
| Compatible del árbol de dispositivos | No consultado | Pendiente de verificación | — |

### GPU, EGL, Vulkan y SurfaceFlinger

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| EGL declarado (`ro.hardware.egl`) | `meow` | Comprobado | 2026-12-22 |
| GLES declarado (`ro.opengles.version`) | `196610` (OpenGL ES 3.2) | Comprobado | 2026-12-22 |
| Gralloc declarado (`ro.hardware.gralloc`) | No consultado | Pendiente de verificación | — |
| Vulkan declarado (`ro.hardware.vulkan`) | `mali` | Comprobado | 2026-12-22 |
| Librerías Mali/EGL instaladas | `/vendor/lib64/egl/libGLES_mali.so`, `/vendor/lib/egl/egl.cfg`, `/vendor/lib64/arm.mali.platform-V2-ndk.so` | Comprobado | 2026-12-22 |
| GLES de SurfaceFlinger | ARM Mali-G52 MC2, OpenGL ES 3.2 `v1.r49p1-03bet0.19498e0ae1d5dac223383c39a2e58f04` | Comprobado | 2026-12-22 |
| Configuración Vulkan (`/vendor/etc/vulkan`, `/system/etc/vulkan`) | No consultada | Pendiente de verificación | — |
| Bibliotecas Vulkan instaladas | `/vendor/lib64/hw/vulkan.mali.so`, `/system/lib64/libvulkan.so`, `/system/lib64/libHssFeature.vulkan.so` | Comprobado | 2026-12-22 |
| Carga de Vulkan en el sistema | `vkLoadingCount=182`, fallos 0; `vulkanVersion=4206592` (1.3.0); MagicDesk creó un dispositivo Vulkan | Comprobado | 2026-12-22 |
| Resolución y densidad | `wm` falla; `dumpsys display`: 720×1600, densidad 320, 60/90 Hz | Comprobado | 2026-12-22 |
| SurfaceFlinger (GLES/Vulkan/HWC/composición) | Composer 3.3, RenderEngine GLES, `vulkan_renderengine=false`, HWC activo | Comprobado | 2026-12-22 |

### Nodos gráficos y SELinux (vistos desde shell)

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| Modo SELinux (`getenforce`) | Enforcing | Comprobado | 2026-12-22 |
| Contexto SELinux de shell (`/proc/self/attr/current`) | `u:r:shell:s0` | Comprobado | 2026-12-22 |
| `/dev/mali0` existe / permisos / propietario | Existe; `crw-rw-rw- system graphics` (10, 281) | Comprobado | 2026-12-22 |
| Contexto SELinux de `/dev/mali0` | `u:object_r:gpu_device:s0` | Comprobado | 2026-12-22 |
| Nodos DRM (`/dev/dri/*`) | `/dev/dri/card0`, `crw-rw-rw- root graphics` (226, 0) | Comprobado | 2026-12-22 |
| Contexto SELinux de nodos gráficos | `/dev/dri/card0`: `u:object_r:dri_device:s0`; `/dev/kgsl*` y `/dev/mali` no existen | Comprobado | 2026-12-22 |
| Nodos DMA-HEAP (`/dev/dma_heap/*`) | 12 nodos: `system`, `system-uncached`, `mtk_mm`, `mtk_mm-uncached`, `mtk_prot_region`, `mtk_prot_region-aligned`, `mtk_svp_region`, `mtk_svp_region-aligned`, `mtk_wfd_region`, `mtk_wfd_region-aligned`, `mtk_tui_region`, `mtk_tui_region-aligned` | Comprobado | 2026-12-22 |
| Permisos DMA-HEAP | Los 10 nodos system/MTK no TUI son `cr--r--r-- system system`; los dos TUI son `crw------- root root` | Comprobado | 2026-12-22 |
| Nodo ION (`/dev/ion`, `/proc/ion/heaps`) | `/dev/ion` no existe; `/sys/kernel/dmabuf/buffers` existe | No disponible | 2026-12-22 |
| Otros nodos de memoria o GPU en `/dev` | `/dev/kgsl*` no existe; no se verificó apertura real de nodos | Pendiente de verificación | — |
| Acceso desde una APK normal | El UID shell no demuestra el acceso de una app | Pendiente de verificación | — |
| Driver Mali en sysfs | `/sys/class/misc/mali0`, `/sys/devices/platform/13040000.mali` | Comprobado | 2026-12-22 |

### Memoria, almacenamiento y térmica

| Campo | Valor real | Estado | Fecha |
| --- | --- | --- | --- |
| Memoria total (`MemTotal`) | 3,887,592 kB | Comprobado | 2026-12-22 |
| Memoria disponible (`MemAvailable`) | 1,374,388 kB en el momento de la prueba | Comprobado | 2026-12-22 |
| Swap / zram | Total 6,291,452 kB; libre 3,429,768 kB; 2,832,800 kB en uso | Comprobado | 2026-12-22 |
| Dmabuf / CMA | Dmabuf usado 72,124 kB; CMA total 294,912 kB, libre 0 kB | Comprobado | 2026-12-22 |
| Límites de heap de Android | No consultados | Pendiente de verificación | — |
| Almacenamiento libre (`/data`, `/storage/emulated/0`) | 104G totales, 76G usados, 28G libres (74 % usado) | Comprobado | 2026-12-22 |
| Temperatura de batería (`dumpsys battery`) | 38.9 °C (valor 389); nivel 19 %, cargando por AC | Comprobado | 2026-12-22 |
| Zonas térmicas (`/sys/class/thermal/thermal_zone*`) | El bucle no devolvió zonas en esta ejecución | Pendiente de verificación | — |
| Estado térmico Android (`thermalservice`) | Estado 0; CPU/GPU/NPU/TPU/SOC 55.3 °C, skin 37.946 °C, PA 42.011 °C | Comprobado | 2026-12-22 |
| Umbrales térmicos HAL | CPU/GPU/SOC 85/90/100/117 °C; batería 50/55/59/68 °C; skin 37/40/43/48/52 °C | Comprobado | 2026-12-22 |
| Estado de root y depuración (`ro.debuggable`, `ro.secure`, `su`) | Sin binario `su`; `ro.debuggable`, `ro.secure` y `ro.adb.secure` no consultados | Pendiente de verificación | — |

### Herramientas disponibles (desde shell)

| Herramienta | Resultado | Estado |
| --- | --- | --- |
| `toybox`, `getprop`, `dumpsys`, `mount`, `chroot`, `run-as` | Presentes | Comprobado |
| `bash`, `busybox`, `proot` | Ausentes | No disponible |
| `vulkaninfo`, `glxinfo`, `eglinfo` | Ausentes | No disponible |
| `su` | Ausente | No disponible |

## Preguntas abiertas

- ¿Qué versión exacta de Android y parche de seguridad tiene la unidad
  objetivo? **Respondida:** Android 15 (SDK 35), parche 2026-10-01.
- ¿Qué peculiaridades tiene MagicOS 9 con procesos en segundo plano y
  servicios en primer plano? Pendiente de prueba con la app anfitriona.
- ¿Qué interfaces expone el kernel para gráficos y cómo se puede acceder a
  ellas desde una app sin root? Parcial: `mali_kbase` en sysfs, `/dev/mali0`
  (`gpu_device`) y `/dev/dri/card0` (`dri_device`); el acceso desde app sigue
  pendiente.
- ¿Cuánta memoria queda realmente disponible para la app y el runtime?
  Medido en reposo: 1,374,388 kB disponibles; falta medir con el escritorio
  activo.
- ¿Qué rendimiento térmico mantiene el dispositivo con el escritorio activo?
  Pendiente de medición; en reposo, 55.3 °C en CPU/GPU/SOC y estado térmico 0.
- ¿Qué nodos gráficos y de memoria existen y con qué permisos y contexto
  SELinux? **Respondida** para `/dev/mali0`, `/dev/dri/card0` y
  `/dev/dma_heap/*`.
- ¿Qué tamaño de página usa el kernel y qué espacios de nombres existen para
  shell? Tamaño de página 4096 bytes; espacios de nombres pendientes.
- ¿Qué bibliotecas EGL y Vulkan del fabricante están instaladas?
  **Respondida:** `libGLES_mali.so`, `vulkan.mali.so`, `libvulkan.so` y
  otras listadas arriba.

Las respuestas se registran en este documento, en
[DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md), en
[GRAPHICS.md](GRAPHICS.md), en [LINUX_RUNTIME.md](LINUX_RUNTIME.md) o en
nuevas notas de `research/`.
