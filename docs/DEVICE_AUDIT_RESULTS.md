# Resultados de la auditoría del HONOR X5c (Hito 0A)

## Metadatos de la prueba

| Campo | Valor | Estado |
| --- | --- | --- |
| Fecha de la prueba | 2026-12-22, 11:37 CST (hora del sistema) | Comprobado |
| Método | aShell con ADB inalámbrico; UID `shell` (2000) | Comprobado |
| Archivo de salida original | `/storage/emulated/0/POKETLINUX_DEVICE_AUDIT.txt` | Comprobado |
| Contexto SELinux del proceso | `u:r:shell:s0` | Comprobado |
| Modo SELinux | `Enforcing` | Comprobado |
| Capacidades efectivas (`CapEff`) | `0000000000000000` | Comprobado |
| Root | Sin binario `su`; Shizuku en UID `shell` (2000), no root | Comprobado |
| Unidad | HONOR X5c, modelo `NLA-LX3`, dispositivo `HNNLA-M` | Comprobado |

Esta prueba corresponde al UID y al dominio SELinux de `shell`. No demuestra el
acceso desde una APK normal.

## Resumen de hallazgos

- Identidad: HONOR X5c `NLA-LX3`, build `NLA-L03 9.0.0.337(C69E4R1P1)`,
  Android 15 (SDK 35), parche de seguridad 2026-10-01.
- Kernel 6.6.118 ARM64 de 4 KiB de página, build `4k`.
- ABI única: `arm64-v8a`; no se lista ABI de 32 bits.
- CPU: 8 núcleos con dos grupos, `MT6769V/CB`.
- GPU: Mali-G52 MC2, OpenGL ES 3.2 con controlador
  `v1.r49p1-03bet0.19498e0ae1d5dac223383c39a2e58f04`.
- Gráficos: `mali_kbase` propietario visible en sysfs; `/dev/mali0` presente
  con etiqueta `gpu_device`; también existe `/dev/dri/card0` con etiqueta
  `dri_device`. No hay `/dev/kgsl*`.
- Vulkan: `ro.hardware.vulkan=mali`, `/vendor/lib64/hw/vulkan.mali.so`
  presente y cargado 182 veces sin fallos según las estadísticas de GPU del
  sistema. La app `io.github.mekhontsev.magicdesk` creó un dispositivo Vulkan
  en esta unidad.
- Memoria: 3,887,592 kB totales; 1,374,388 kB disponibles en el momento de la
  prueba; zram de 6,291,452 kB con 2,832,800 kB en uso.
- Almacenamiento: 104 GB totales, 76 GB usados, 28 GB libres en `/data`.
- Térmica: estado 0; CPU/GPU/SOC a 55.3 °C en reposo; batería a 38.9 °C.
- Herramientas: `toybox`, `getprop`, `dumpsys`, `mount`, `chroot` y `run-as`
  presentes. No hay `bash`, `busybox`, `proot`, `vulkaninfo`, `glxinfo`,
  `eglinfo` ni `su`.

## Resultados por área

### 1. Identidad y versión

| Dato | Valor real | Estado |
| --- | --- | --- |
| Fabricante (`ro.product.manufacturer`) | HONOR | Comprobado |
| Marca (`ro.product.brand`) | HONOR | Comprobado |
| Modelo (`ro.product.model`) | NLA-LX3 | Comprobado |
| Dispositivo (`ro.product.device`) | HNNLA-M | Comprobado |
| Board (`ro.product.board`) | NLA | Comprobado |
| Android (`ro.build.version.release`) | 15 | Comprobado |
| SDK (`ro.build.version.sdk`) | 35 | Comprobado |
| Parche de seguridad | 2026-10-01 | Comprobado |
| Build (`ro.build.display.id`) | NLA-L03 9.0.0.337(C69E4R1P1) | Comprobado |
| Fingerprint | HONOR/NLA-LX3/HNNLA-M:15/HONORNLA-L03/9.0.0.337C69E4R1P1:user/release-keys | Comprobado |
| Estado de verificación de arranque | green | Comprobado |
| Versión de MagicOS | 9.0.0.337 según la cadena de build; la propiedad concreta de MagicOS no se consultó | Pendiente de verificación |

### 2. Kernel, arquitectura y tamaño de página

| Dato | Valor real | Estado |
| --- | --- | --- |
| `uname -a` | `Linux localhost 6.6.118-android15-8-g21be90ecfb5e-ab15480137-4k #1 SMP PREEMPT Fri May 22 09:39:08 UTC 2026 aarch64` | Comprobado |
| Arquitectura | `aarch64` | Comprobado |
| Tamaño de página (`getconf PAGE_SIZE`) | 4096 bytes | Comprobado |
| Compilador del kernel | Clang 18.0.0 / LLD 18.0.0 | Comprobado |
| Espacios de nombres (`/proc/self/ns`) | No se consultó en la primera ejecución | Pendiente de verificación |
| `/proc/cmdline` | No se consultó en la primera ejecución | Pendiente de verificación |

### 3. CPU y ABI

| Dato | Valor real | Estado |
| --- | --- | --- |
| ABI (`ro.product.cpu.abi`) | `arm64-v8a` | Comprobado |
| Lista de ABI (`ro.product.cpu.abilist`) | `arm64-v8a` (sin ABI de 32 bits) | Comprobado |
| `Hardware` en `/proc/cpuinfo` | MT6769V/CB | Comprobado |
| Núcleos 0–5 | `CPU part 0xd05` (Cortex-A55), variante 0x1, de 500 MHz a 1.7 GHz | Comprobado |
| Núcleos 6–7 | `CPU part 0xd0a` (Cortex-A75), variante 0x3, revisión 1, de 850 MHz a 2.0 GHz | Comprobado |
| Feature set | `asimd`, `aes`, `pmull`, `sha1`, `sha2`, `crc32`, `atomics`, `asimddp`, `asimdhp` | Comprobado |

### 4. Plataforma MediaTek

| Dato | Valor real | Estado |
| --- | --- | --- |
| `ro.hardware` | `mt6768` | Comprobado |
| `ro.boot.hardware` | `mt6768` | Comprobado |
| `ro.board.platform`, `ro.soc.model`, `ro.soc.manufacturer` | No se consultaron en la primera ejecución | Pendiente de verificación |
| `/proc/device-tree/compatible` | No se consultó en la primera ejecución | Pendiente de verificación |
| Hardware de CPU | MT6769V/CB | Comprobado |

### 5. GPU, EGL y librerías

| Dato | Valor real | Estado |
| --- | --- | --- |
| `ro.hardware.egl` | `meow` | Comprobado |
| `ro.hardware.vulkan` | `mali` | Comprobado |
| `ro.opengles.version` | `196610` (OpenGL ES 3.2) | Comprobado |
| `GLES` de SurfaceFlinger | `ARM, Mali-G52 MC2, OpenGL ES 3.2 v1.r49p1-03bet0.19498e0ae1d5dac223383c39a2e58f04` | Comprobado |
| Librería EGL de Mali | `/vendor/lib64/egl/libGLES_mali.so` | Comprobado |
| Configuración EGL | `/vendor/lib/egl/egl.cfg` | Comprobado |
| Soporte Mali adicional | `/vendor/lib64/arm.mali.platform-V2-ndk.so`, `libarm_egl_properties_sysprop.so`, `libarm_mali_config_sysprops.so` | Comprobado |
| EGL del sistema | `/system/lib64/libEGL.so`, `/system/lib64/libEGL_angle.so` | Comprobado |
| Driver Vulkan presente | `/vendor/lib64/hw/vulkan.mali.so` | Comprobado |
| Cargador Vulkan | `/system/lib64/libvulkan.so` | Comprobado |

### 6. Vulkan disponible

| Dato | Valor real | Estado |
| --- | --- | --- |
| Implementación declarada | `ro.hardware.vulkan = mali` | Comprobado |
| Carga del cargador Vulkan | `vkLoadingCount = 182`, `vkLoadingFailureCount = 0` (estadísticas de `dumpsys SurfaceFlinger`/gpu) | Comprobado |
| Versión Vulkan cargada por el sistema | `vulkanVersion = 4206592` (1.3.0 según la codificación estándar) | Comprobado |
| Dispositivo Vulkan desde una app | `io.github.mekhontsev.magicdesk` muestra `createdVulkanDevice = 1` | Comprobado |
| Otros apps consultadas | YouTube, Play Store, Bard, FluxLinux, localdesktop muestran `createdVulkanDevice = 0` | Comprobado |
| Archivos ICP `/vendor/etc/vulkan`, `/system/etc/vulkan` | No se consultaron en la primera ejecución | Pendiente de verificación |
| Uso de Vulkan desde una APK propia sin root | Fuera del Hito 0A; requiere app de prueba | Pendiente de verificación |

Nota: `createdVulkanDevice = 1` corresponde a una app instalada en la unidad y
se observó desde shell en las estadísticas del sistema. No es una prueba de
nuestro proyecto ni de PanVK.

### 7. Pantalla y SurfaceFlinger

| Dato | Valor real | Estado |
| --- | --- | --- |
| `wm size` / `wm density` | Fallan con `Failed transaction (2147483646)` | No permitido desde shell en esta ejecución |
| Resolución (`dumpsys display`) | 720 × 1600 (real, app y estable) | Comprobado |
| Densidad | 320 (app), 261.26 × 260.51 dpi físicos | Comprobado |
| Modos de refresco | 60 Hz y 90 Hz; modo activo 60 Hz | Comprobado |
| Composer HWC | `android.hardware.graphics.composer3`, versión 3, `active_config 0` | Comprobado |
| Pantalla | `MTKDEV`, integrada, 1 display | Comprobado |
| RenderEngine | GLES; `vulkan_renderengine = false`, `graphite_renderengine = false` | Comprobado |
| HDR | `supportedHdrTypes=[]`, `hdrCapabilities` vacías | Comprobado |
| Uso de `dumpsys SurfaceFlinger` | Salida extensa; se capturó el bloque inicial | Comprobado |

### 8. Nodos gráficos y SELinux

| Dato | Valor real | Estado |
| --- | --- | --- |
| `/dev/mali0` | `crw-rw-rw- 1 system graphics 10, 281`, `u:object_r:gpu_device:s0` | Comprobado |
| `/dev/dri/card0` | `crw-rw-rw- 1 root graphics 226, 0`, `u:object_r:dri_device:s0` | Comprobado |
| `/dev/kgsl*` | No existe | No disponible |
| `/dev/mali*` (otros) | No existe `/dev/mali` | No disponible |
| Driver en sysfs | `/sys/class/misc/mali0`, `/sys/devices/platform/13040000.mali` | Comprobado |
| Apertura real de `/dev/mali0` desde shell | No se abrió ni se ejecutó `ioctl` | Pendiente de verificación |
| Acceso desde una APK normal | El UID y el dominio de shell no prueban el acceso de una app | Pendiente de verificación |

### 9. DMA-HEAP e ION

| Dato | Valor real | Estado |
| --- | --- | --- |
| `/dev/dma_heap` | Existe como directorio `root root` | Comprobado |
| Heaps estándar | `system` (249,0), `system-uncached` (249,1), permisos `cr--r--r-- system system` | Comprobado |
| Heaps MediaTek | `mtk_mm` (249,2), `mtk_mm-uncached` (249,3), `mtk_prot_region` (249,10), `mtk_prot_region-aligned` (249,11), `mtk_svp_region` (249,8), `mtk_svp_region-aligned` (249,9), `mtk_wfd_region` (249,6), `mtk_wfd_region-aligned` (249,7), todos `cr--r--r-- system system` | Comprobado |
| Heaps TUI | `mtk_tui_region` (249,4), `mtk_tui_region-aligned` (249,5), permisos `crw------- root root` | Comprobado |
| `/dev/ion` | No existe | No disponible |
| `/sys/kernel/dmabuf/buffers` | Existe | Comprobado |
| `/proc/ion/heaps` | No se consultó (no hay nodo ION) | No disponible |

### 10. Memoria

| Dato | Valor real | Estado |
| --- | --- | --- |
| `MemTotal` | 3,887,592 kB | Comprobado |
| `MemFree` | 120,904 kB | Comprobado |
| `MemAvailable` | 1,374,388 kB | Comprobado |
| `Cached` | 1,253,356 kB | Comprobado |
| `SwapTotal` | 6,291,452 kB | Comprobado |
| `SwapFree` | 3,429,768 kB (2,832,800 kB en swap, según `dumpsys meminfo`) | Comprobado |
| `Dmabuf-used` | 72,124 kB | Comprobado |
| `CmaTotal` / `CmaFree` | 294,912 kB / 0 kB | Comprobado |
| Límites de heap de Android (`dalvik.vm.*`) | No se consultaron en la primera ejecución | Pendiente de verificación |
| Presupuesto de RAM | 4 GB física declarados; 3.67 GiB visibles en kernel | Comprobado |

### 11. Almacenamiento

| Dato | Valor real | Estado |
| --- | --- | --- |
| `/data` | 104G totales, 76G usados, 28G libres (74 % usado) | Comprobado |
| `/storage/emulated` | 104G totales, 76G usados, 28G libres (74 % usado) | Comprobado |
| Sistema de archivos de `/data` | f2fs | Comprobado |

### 12. Térmica y energía

| Dato | Valor real | Estado |
| --- | --- | --- |
| Estado térmico Android (`Thermal Status`) | 0 | Comprobado |
| CPU / GPU / NPU / TPU / SOC (HAL actual) | 55.3 °C | Comprobado |
| Batería (HAL actual) | 38.9 °C; `dumpsys battery` informa 389 (38.9 °C) | Comprobado |
| Batería en reposo (caché) | 33.9 °C | Comprobado |
| Skin | 37.946 °C (estado 1 en HAL) | Comprobado |
| Power amplifier | 42.011 °C | Comprobado |
| Umbrales de CPU/GPU/SOC | 85 / 90 / 100 / 117 °C | Comprobado |
| Umbrales de batería | 50 / 55 / 59 / 68 °C | Comprobado |
| Umbrales de skin | 37 / 40 / 43 / 48 / 52 °C | Comprobado |
| Batería | Nivel 19 %, cargando por AC | Comprobado |
| Zonas térmicas en sysfs | El bucle no devolvió ninguna zona en esta ejecución | Pendiente de verificación |

### 13. Root, depuración y herramientas

| Dato | Valor real | Estado |
| --- | --- | --- |
| `getenforce` | Enforcing | Comprobado |
| Contexto de shell | `u:r:shell:s0` | Comprobado |
| `id` | `uid=2000(shell) gid=2000(shell)` con grupos de shell, input, log, adb, sdcard, inet, readproc, uhid y readtracefs | Comprobado |
| Capacidades | `CapEff=0`, `CapBnd=0x8000c0`, `Seccomp=0` | Comprobado |
| `su` | No existe en las rutas comprobadas | No disponible |
| Shizuku | `shizuku_server`, `in.hridayan.ashell:shizuku_shell` y `rikka.appops:remote` en UID `shell` (2000) | Comprobado |
| `ro.debuggable`, `ro.secure`, `ro.adb.secure` | No se consultaron en la primera ejecución | Pendiente de verificación |
| Herramientas disponibles | `sh`, `toybox`, `getprop`, `dumpsys`, `mount`, `chroot`, `run-as` | Comprobado |
| Herramientas ausentes | `bash`, `busybox`, `proot`, `vulkaninfo`, `glxinfo`, `eglinfo`, `su` | No disponible |
| Virtualización | `/dev/kvm` y `/dev/gunyah` ausentes; `/dev/gzvm` existe `crw-rw-rw- root root`; `ro.boot.hypervisor.vm.supported=1`; `virtualizationservice` no existe | Comprobado |

## Datos que faltan para cerrar la auditoría

La primera ejecución usó un script distinto a la guía del repositorio y dejó
estos huecos. No son fallos del dispositivo, sino consultas que no se
registraron:

- Propiedad concreta de versión de MagicOS.
- `ro.board.platform`, `ro.soc.manufacturer`, `ro.soc.model`.
- `/proc/device-tree/compatible` y `/proc/cmdline`.
- `/proc/self/ns` (espacios de nombres).
- `dalvik.vm.heapsize`, `heapgrowthlimit`, `heapstartsize`.
- Listado de `/vendor/etc/vulkan`, `/system/etc/vulkan` y `/data/vulkan`.
- Zonas de `/sys/class/thermal/thermal_zone*`.
- `ro.debuggable`, `ro.secure`, `ro.adb.secure`.
- Prueba de acceso a nodos desde el contexto de una APK normal.

Estas consultas se pueden repetir más adelante con la guía
[DEVICE_AUDIT.md](DEVICE_AUDIT.md). No bloquean las conclusiones parciales de
este informe, pero deben marcarse como **pendiente de verificación**.

## Límites del informe

- No se abrió `/dev/mali0` ni `/dev/dri/card0` y no se ejecutó ningún `ioctl`.
- No se enviaron trabajos a la GPU.
- No se cambió SELinux, permisos, propietarios ni configuraciones.
- No se instalaron controladores ni herramientas.
- No se copió al repositorio el archivo bruto de 471 kB porque incluye
  nombres de paquetes instalados, actividad de audio y nombres de pantallas
  externas que no son necesarios para el perfil técnico.
- Los resultados de shell no sustituyen las pruebas del Hito 1 ni las pruebas
  desde una APK.
