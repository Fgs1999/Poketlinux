# Auditoría técnica de solo lectura del HONOR X5c (Hito 0A)

## Objetivo

Obtener evidencia real de la unidad HONOR X5c (NLA-LX3) antes de implementar
el runtime Linux o experimentar con PanVK. Esta auditoría solo consulta el
estado del dispositivo. No modifica nada y no requiere root.

Este documento es el procedimiento del Hito 0A. Los resultados reales se
registran en [DEVICE_PROFILE.md](DEVICE_PROFILE.md) y las incógnitas que la
auditoría resuelve están en [DECISIONS.md](DECISIONS.md).

## Estado de esta auditoría

La auditoría se ejecutó en la unidad el 2026-12-22 desde aShell con UID
`shell`. Los resultados reales están en
[DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md) y el perfil actualizado en
[DEVICE_PROFILE.md](DEVICE_PROFILE.md).

Observaciones de la ejecución real que conviene revisar en la próxima vuelta:

- `wm size` y `wm density` fallaron con `Failed transaction (2147483646)`.
  Usar `dumpsys display` como alternativa (resolución y densidad aparecen en
  `DisplayDeviceInfo` y `mBaseDisplayInfo`).
- El bucle de `/sys/class/thermal/thermal_zone*` no devolvió zonas.
  `dumpsys thermalservice` y `dumpsys battery` sí dieron temperaturas y
  umbrales.
- El informe original no registró `/proc/self/ns`, `ro.board.platform`,
  `ro.soc.*`, `dalvik.vm.*`, la configuración ICP de Vulkan ni
  `ro.debuggable`/`ro.secure`. Repetir esas consultas con la guía.
- aShell usa UID `shell` (2000) y contexto `u:r:shell:s0`. Los resultados no
  prueban el acceso desde una APK normal.

## Etiquetas de evidencia

Cada resultado de la auditoría se clasifica con una de estas cuatro etiquetas:

| Etiqueta | Significado |
| --- | --- |
| **Comprobado** | La salida del comando en la unidad muestra el dato. |
| **No disponible** | La consulta se ejecutó, pero el dato, el nodo o la herramienta no existe en esta unidad. |
| **No permitido** | La unidad deniega la consulta (por ejemplo, permiso o SELinux). |
| **Pendiente de verificación** | La consulta todavía no se ha ejecutado en la unidad. |

Una salida de error no se interpreta como ausencia del recurso. Primero se
clasifica como **No permitido** o **No disponible** según el mensaje real.

## Restricciones de la auditoría

La auditoría no realiza ninguna de estas acciones:

- Usar root ni invocar `su`.
- Cambiar permisos o propietarios.
- Cambiar el modo de SELinux.
- Escribir en nodos de `/dev` o de `/sys`.
- Ejecutar `ioctl` sobre `mali_kbase`.
- Enviar trabajos a la GPU.
- Instalar controladores, binarios ni aplicaciones.
- Cambiar configuraciones del sistema.
- Escribir archivos en el dispositivo.

Todos los comandos de este documento son de consulta. Si un comando falla, no
se corrige con otro que modifique el sistema. Se registra el error tal cual.

## Diferencia entre el UID shell y una APK

aShell y `adb shell` se ejecutan con el usuario `shell` (UID 2000) y con el
contexto SELinux de shell. Una aplicación Android normal se ejecuta con su
propio UID de aplicación y con otro dominio SELinux, con otro sandbox y otros
grupos suplementarios.

Por eso, lo que vea `shell` **no demuestra** lo que verá la app anfitriona.
Por ejemplo, un nodo que shell puede leer puede estar denegado a una app, y al
revés. Esta auditoría registra el punto de vista de `shell` y marca como
**pendiente de verificación** todo lo que dependa del contexto de una APK.
La comprobación desde una APK real queda fuera del Hito 0A.

## Preparación

Se puede usar cualquiera de estas dos vías:

- **aShell** en el propio teléfono, con depuración inalámbrica activada.
- **ADB desde un PC** con el teléfono conectado.

Ambas vías ejecutan los comandos con el UID `shell`. Para capturar la salida
completa desde un PC sin escribir en el teléfono:

```sh
adb exec-out sh -c 'id; uname -a; getprop ro.product.model' > auditoria-x5c.txt
```

Para ejecutar la guía completa desde un PC y guardar la salida en el PC:

```sh
# Copiar el bloque "Guía completa para copiar" a un archivo local: guia-x5c.sh
adb exec-out sh < guia-x5c.sh > auditoria-x5c.txt 2>&1
```

El bloque está escrito en `sh` compatible con toybox y no escribe nada en el
dispositivo.

## Guía completa para copiar

Este bloque se puede pegar en aShell o ejecutar con `adb shell`. Cada sección
imprime un separador para facilitar el informe.

```sh
echo "===== [00] ID Y HERRAMIENTAS ====="
id
for t in getprop dumpsys cmd getenforce uname getconf free df ls stat grep head tr wm; do printf '%s: ' "$t"; command -v "$t" 2>&1 || echo "no disponible"; done
command -v vulkaninfo 2>&1 || echo "vulkaninfo: no disponible"
command -v eglinfo 2>&1 || echo "eglinfo: no disponible"

echo "===== [01] IDENTIDAD Y VERSION ====="
getprop ro.product.manufacturer
getprop ro.product.model
getprop ro.product.device
getprop ro.product.name
getprop ro.build.version.release
getprop ro.build.version.sdk
getprop ro.build.version.security_patch
getprop ro.build.display.id
getprop ro.build.fingerprint
getprop ro.build.version.incremental
getprop | grep -iE 'magic|emui|honor|hihonor' 2>&1

echo "===== [02] KERNEL, ARQUITECTURA Y PAGINA ====="
uname -a
cat /proc/version 2>&1
uname -m
getconf LONG_BIT 2>&1
getconf PAGESIZE 2>&1
LD_SHOW_AUXV=1 /system/bin/id 2>&1 | grep AT_PAGESZ
ls -l /proc/self/ns 2>&1
cat /proc/cmdline 2>&1

echo "===== [03] ABI ====="
getprop ro.product.cpu.abi
getprop ro.product.cpu.abilist
getprop ro.product.cpu.abilist64
getprop ro.product.cpu.abilist32

echo "===== [04] SoC Y PLATAFORMA ====="
getprop ro.board.platform
getprop ro.hardware
getprop ro.boot.hardware
getprop ro.soc.manufacturer
getprop ro.soc.model
cat /proc/device-tree/compatible 2>&1
cat /proc/cpuinfo 2>&1
ls /sys/devices/system/cpu 2>&1
cat /sys/devices/system/cpu/possible 2>&1
for c in /sys/devices/system/cpu/cpu*/cpufreq/cpuinfo_max_freq; do echo "$c $(cat "$c" 2>/dev/null)"; done 2>&1

echo "===== [05] GPU, EGL Y LIBRERIAS GRAFICAS ====="
getprop ro.hardware.egl
getprop ro.hardware.vulkan
getprop ro.hardware.gralloc
getprop ro.opengles.version
getprop | grep -iE 'egl|gpu|vulkan|gles|gralloc|mali|drm' 2>&1
ls -l /vendor/lib64/egl /system/lib64/egl 2>&1
ls /vendor/lib64/hw 2>&1 | grep -iE 'gralloc|vulkan|hwcomposer|gpu'
ls /vendor/lib64 2>&1 | grep -iE 'mali|egl|vulkan|gralloc'
ls /system/lib64 2>&1 | grep -iE 'mali|egl|vulkan'

echo "===== [06] VULKAN DISPONIBLE ====="
ls -l /vendor/etc/vulkan /system/etc/vulkan /data/vulkan 2>&1
ls -l /vendor/lib64/vulkan* /vendor/lib64/libvulkan* 2>&1
ls -l /system/lib64/vulkan* /system/lib64/libvulkan* 2>&1
ls -l /vendor/lib64/hw/vulkan* 2>&1

echo "===== [07] SURFACEFLINGER Y PANTALLA ====="
wm size 2>&1
wm density 2>&1
dumpsys SurfaceFlinger 2>&1 | grep -iE 'GLES|Vulkan|Display|refresh|composition|HWC|density|color' | head -n 80
dumpsys display 2>&1 | grep -iE 'mDisplayInfo|real |mode|density' | head -n 40
dumpsys gpu 2>&1 | head -n 80

echo "===== [08] NODOS GRAFICOS Y SELINUX ====="
getenforce 2>&1
getprop ro.boot.selinux
getprop ro.build.selinux
cat /proc/self/attr/current 2>&1
ls -lZ /dev/mali* 2>&1 || ls -l /dev/mali* 2>&1
ls -lZ /dev/dri /dev/dri/* 2>&1 || ls -l /dev/dri /dev/dri/* 2>&1
ls /dev 2>&1 | grep -iE 'ion|dma|mali|dri|kgsl|gpu|ashmem'

echo "===== [09] DMA-HEAP E ION ====="
ls -l /dev/dma_heap 2>&1
ls -lZ /dev/dma_heap 2>&1 || ls -l /dev/dma_heap 2>&1
ls -l /dev/ion 2>&1
ls -lZ /dev/ion 2>&1 || ls -l /dev/ion 2>&1
cat /proc/ion/heaps 2>&1
ls -l /sys/kernel/dma_heap 2>&1

echo "===== [10] MEMORIA ====="
cat /proc/meminfo 2>&1
free -h 2>&1
getprop dalvik.vm.heapsize
getprop dalvik.vm.heapgrowthlimit
getprop dalvik.vm.heapstartsize
cat /proc/swaps 2>&1
cat /sys/block/zram0/disksize 2>&1
dumpsys meminfo 2>&1 | grep -E 'Total RAM|Free RAM|Used RAM|Lost RAM|ZRAM'

echo "===== [11] ALMACENAMIENTO ====="
df -h 2>&1
df -h /data 2>&1
df -h /storage/emulated/0 2>&1

echo "===== [12] TERMICO Y BATERIA ====="
dumpsys battery 2>&1 | grep -iE 'temperature|level|status'
for z in /sys/class/thermal/thermal_zone*; do if [ -e "$z/type" ]; then echo "$z $(cat "$z/type" 2>/dev/null) $(cat "$z/temp" 2>/dev/null)"; fi; done 2>&1
cmd thermalservice get-current-thermal-status 2>&1
dumpsys thermalservice 2>&1 | head -n 80

echo "===== [13] ESTADO DE ROOT Y DEPURACION (SOLO CONSULTA) ====="
getprop ro.debuggable
getprop ro.secure
getprop ro.adb.secure
ls -l /system/bin/su /system/xbin/su /vendor/bin/su 2>&1
```

## Qué mide cada comando

### 00. Identidad del proceso y herramientas

| Comando | Qué mide |
| --- | --- |
| `id` | UID, GID y grupos del proceso que ejecuta la auditoría. Debe mostrar `shell` (UID 2000). |
| `command -v <herramienta>` | Si la herramienta existe en el `PATH` actual. |
| `command -v vulkaninfo` / `eglinfo` | Si existen utilidades de diagnóstico gráfico. Normalmente no existen en Android y no se instalan. |

### 01. Identidad, versión y build

| Comando | Qué mide |
| --- | --- |
| `getprop ro.product.manufacturer`, `ro.product.model` | Fabricante y modelo comercial. |
| `getprop ro.product.device`, `ro.product.name` | Nombre interno del dispositivo y de la variante. |
| `getprop ro.build.version.release`, `ro.build.version.sdk` | Versión de Android y nivel de API. |
| `getprop ro.build.version.security_patch` | Parche de seguridad de Android. |
| `getprop ro.build.display.id`, `ro.build.fingerprint`, `ro.build.version.incremental` | Build de fábrica y número de compilación. |
| `getprop \| grep -iE 'magic\|emui\|honor\|hihonor'` | Propiedades de la capa del fabricante para localizar la versión de MagicOS. |

### 02. Kernel, arquitectura y tamaño de página

| Comando | Qué mide |
| --- | --- |
| `uname -a` / `cat /proc/version` | Versión y compilación del kernel. |
| `uname -m` | Arquitectura de la máquina (`aarch64`). |
| `getconf LONG_BIT` | Ancho de palabra del espacio de usuario. |
| `getconf PAGESIZE` | Tamaño de página del kernel visto por el espacio de usuario. |
| `LD_SHOW_AUXV=1 /system/bin/id \| grep AT_PAGESZ` | Alternativa para obtener el tamaño de página desde el vector auxiliar del proceso. |
| `ls -l /proc/self/ns` | Espacios de nombres visibles para el proceso (puede denegarse el acceso a los destinos). |
| `cat /proc/cmdline` | Línea de arranque del kernel. Puede estar restringida. |

### 03. ABI

| Comando | Qué mide |
| --- | --- |
| `getprop ro.product.cpu.abi` | ABI principal del dispositivo. |
| `getprop ro.product.cpu.abilist`, `abilist64`, `abilist32` | Lista de ABI soportadas en 64 y 32 bits. |

### 04. SoC y plataforma MediaTek

| Comando | Qué mide |
| --- | --- |
| `getprop ro.board.platform`, `ro.hardware`, `ro.boot.hardware` | Plataforma y hardware declarados por Android. |
| `getprop ro.soc.manufacturer`, `ro.soc.model` | Fabricante y modelo del SoC declarados (disponible desde Android 12). |
| `cat /proc/device-tree/compatible` | Cadenas de compatibilidad del árbol de dispositivos. |
| `cat /proc/cpuinfo` | Núcleos y modelo de CPU visibles desde shell. Android puede ocultar parte de la información. |
| `ls /sys/devices/system/cpu`, `cat .../possible` | Núcleos presentes y posibles. |
| `for c in .../cpuinfo_max_freq` | Frecuencia máxima declarada por núcleo. |

### 05. GPU, EGL y librerías gráficas

| Comando | Qué mide |
| --- | --- |
| `getprop ro.hardware.egl`, `ro.hardware.vulkan`, `ro.hardware.gralloc` | Implementación de EGL, Vulkan y gralloc declarada por el sistema. |
| `getprop ro.opengles.version` | Versión de OpenGL ES declarada. |
| `getprop \| grep -iE 'egl\|gpu\|vulkan\|gles\|gralloc\|mali\|drm'` | Propiedades gráficas y de DRM. |
| `ls -l /vendor/lib64/egl /system/lib64/egl` | Bibliotecas EGL del fabricante y del sistema. |
| `ls /vendor/lib64/hw \| grep ...` | Módulos HAL de gralloc, Vulkan y compositor. |
| `ls /vendor/lib64 \| grep ...`, `ls /system/lib64 \| grep ...` | Bibliotecas gráficas instaladas (`libmali`, `libvulkan`, `libEGL`). |

### 06. Vulkan disponible

| Comando | Qué mide |
| --- | --- |
| `ls -l /vendor/etc/vulkan /system/etc/vulkan /data/vulkan` | Archivos de configuración ICP de Vulkan. |
| `ls -l .../libvulkan*`, `.../vulkan*` | Bibliotecas del cargador Vulkan y controladores instalados. Recorre rutas de `vendor` y `system`, no ejecuta Vulkan. |

No se envía ningún trabajo Vulkan. Solo se comprueba qué archivos y
bibliotecas existen. Una prueba de creación de instancia pertenece a un hito
posterior.

### 07. SurfaceFlinger y pantalla

| Comando | Qué mide |
| --- | --- |
| `wm size`, `wm density` | Resolución y densidad lógica actuales. |
| `dumpsys SurfaceFlinger \| grep ...` | Versión de GLES/Vulkan reportada, displays, refresco, composición y HWC. |
| `dumpsys display \| grep ...` | Modos de pantalla y densidad reportados. |
| `dumpsys gpu \| head` | Estado del servicio GPU y del compositor. |

Si `grep` no está disponible, ejecutar `dumpsys SurfaceFlinger` completo y
copiar las líneas relevantes.

### 08. Nodos gráficos y SELinux

| Comando | Qué mide |
| --- | --- |
| `getenforce` | Modo de SELinux (`Enforcing` o `Permissive`). |
| `getprop ro.boot.selinux`, `ro.build.selinux` | Modo de SELinux configurado en el arranque. |
| `cat /proc/self/attr/current` | Contexto SELinux del proceso shell. |
| `ls -lZ /dev/mali*` | Existencia, permisos, propietario y contexto SELinux de `/dev/mali0`. |
| `ls -lZ /dev/dri /dev/dri/*` | Nodos DRM existentes y su contexto. |
| `ls /dev \| grep ...` | Nodos relacionados con memoria y GPU presentes en `/dev`. |

### 09. DMA-HEAP e ION

| Comando | Qué mide |
| --- | --- |
| `ls -l /dev/dma_heap`, `ls -lZ /dev/dma_heap` | Nodos DMA-HEAP, permisos y contexto SELinux. |
| `ls -l /dev/ion`, `ls -lZ /dev/ion` | Nodo ION clásico si existe. |
| `cat /proc/ion/heaps` | Lista de heaps ION del kernel, si están expuestos. |
| `ls -l /sys/kernel/dma_heap` | Información de DMA-HEAP en sysfs, si existe. |

### 10. Memoria

| Comando | Qué mide |
| --- | --- |
| `cat /proc/meminfo` | Memoria total, libre, disponible, cachés y swap. |
| `free -h` | Resumen de memoria si `free` existe. |
| `getprop dalvik.vm.heapsize`, `heapgrowthlimit`, `heapstartsize` | Límites de heap de la máquina virtual Android. |
| `cat /proc/swaps` | Swap activa, si existe. |
| `cat /sys/block/zram0/disksize` | Tamaño del dispositivo zram. |
| `dumpsys meminfo \| grep ...` | Resumen de RAM total, libre, usada, perdida y ZRAM. |

### 11. Almacenamiento

| Comando | Qué mide |
| --- | --- |
| `df -h` | Espacio libre y usado por punto de montaje. |
| `df -h /data`, `df -h /storage/emulated/0` | Espacio libre para datos y almacenamiento compartido. |

### 12. Estado térmico y batería

| Comando | Qué mide |
| --- | --- |
| `dumpsys battery \| grep ...` | Temperatura de batería en décimas de grado, nivel y estado. |
| Bucle sobre `/sys/class/thermal/thermal_zone*` | Tipo y temperatura en milésimas de grado de cada zona térmica visible. |
| `cmd thermalservice get-current-thermal-status` | Estado térmico actual según el servicio de Android. |
| `dumpsys thermalservice \| head -n 80` | Estado del servicio térmico y umbrales de estrangulamiento. |

### 13. Estado de root y depuración

| Comando | Qué mide |
| --- | --- |
| `getprop ro.debuggable`, `ro.secure`, `ro.adb.secure` | Configuración de depuración y seguridad y del build. |
| `ls -l .../su` | Solo comprueba si existe el binario `su`; no se ejecuta. |

## Resultados esperados y posibles errores

| Comando o bloque | Resultado esperado | Errores posibles y cómo registrarlos |
| --- | --- | --- |
| `getprop` | Valores no vacíos. | Propiedad vacía: conflicto entre el dato de referencia y la unidad. Registrar como **No disponible** y anotar el valor real. |
| `uname`, `getconf PAGESIZE` | `aarch64` y tamaño de página en bytes. | `getconf: not found`: usar la alternativa `LD_SHOW_AUXV`. Registrar `AT_PAGESZ`. |
| `cat /proc/cpuinfo` | Listado de núcleos. | Salida vacía o genérica: registrar **No permitido** o dato parcial y apoyarse en `/sys/devices/system/cpu`. |
| `cat /proc/cmdline` | Línea de arranque. | `Permission denied`: **No permitido**. |
| `getprop ro.soc.*` | Fabricante y modelo del SoC. | Vacío en algunas builds: **No disponible**; usar `ro.board.platform`, `ro.hardware` y el árbol de dispositivos. |
| `ls -Z` | Contextos SELinux de los nodos. | `ls: unknown option` o error de permiso: probar `ls -l` y registrar el contexto como **No disponible** desde shell. No intentar otro método que cambie el sistema. |
| `dumpsys SurfaceFlinger` | Bloque con versión gráfica, display y composición. | `Can't find service` o salida vacía: **No disponible**. `grep: not found`: ejecutar `dumpsys` completo. |
| `dumpsys gpu` | Estado del servicio GPU. | `Unknown dumpsys option` o servicio ausente: **No disponible**. |
| `/dev/mali0` | Nodo de dispositivo con permisos y contexto. | `No such file or directory`: **No disponible** (revisar `/dev/mali*`). `Permission denied`: **No permitido**. |
| `/dev/dma_heap`, `/dev/ion` | Directorio o nodo con permisos. | Ausencia de uno de los dos es un hallazgo válido: **No disponible** para ese nodo. |
| `dumpsys thermalservice` | Zonas y estado térmico. | Salida grande o error: guardar solo las primeras líneas y el resultado de `dumpsys battery`. |
| `/sys/class/thermal/*` | Zonas con tipo y temperatura. | `Permission denied` o lectura vacía en algunas zonas: **No permitido** o **No disponible** por zona. |
| `vulkaninfo`, `eglinfo` | No existen en Android. | Registrar **No disponible**; no instalar herramientas. |
| Cualquier comando | Salida normal. | Si falla, copiar el mensaje exacto y el código de salida. No repetir con variantes que modifiquen el sistema. |

## Qué NO demuestra esta auditoría

- No demuestra que una APK normal pueda abrir `/dev/mali0` o los nodos
  DMA-HEAP. Eso depende del dominio SELinux y del sandbox de la app y queda
  **pendiente de verificación**.
- No demuestra que Vulkan funcione ni que PanVK sea compatible. Solo inventaría
  archivos y propiedades.
- No demuestra que el runtime Shroot o PRoot funcione.
- No mide rendimiento ni temperatura bajo carga; solo el estado en reposo y los
  límites declarados.
- No sustituye las pruebas del Hito 1 ni de los hitos posteriores.

## Cómo devolver el informe

1. Ejecutar el bloque completo en aShell o ADB y guardar la salida tal cual en
   un archivo de texto.
2. Revisar que la salida no contenga datos personales innecesarios, como
   número de serie, IMEI, cuentas o rutas con nombres de usuario. Si aparecen,
   eliminarlos antes de compartir.
3. Rellenar la siguiente plantilla con los valores reales. No rellenar ningún
   campo de memoria. Cada fila lleva su etiqueta de evidencia y la fecha de la
   prueba.

### Plantilla de informe

```text
Fecha de la prueba:
Método (aShell / ADB):
Unidad: HONOR X5c NLA-LX3 (indicar si difiere)

[01] Fabricante:                | Estado:
[01] Modelo:                    | Estado:
[01] Nombre de dispositivo:     | Estado:
[01] Android (release / SDK):   | Estado:
[01] Parche de seguridad:       | Estado:
[01] Build / fingerprint:       | Estado:
[01] Versión de MagicOS:        | Estado:

[02] Kernel (uname -a):         | Estado:
[02] Arquitectura:              | Estado:
[02] Tamaño de página (bytes):  | Estado:
[02] Espacios de nombres:       | Estado:

[03] ABI principal / lista:     | Estado:

[04] Plataforma / hardware:     | Estado:
[04] SoC (compatible):          | Estado:
[04] Núcleos de CPU:            | Estado:

[05] EGL / GLES declarado:      | Estado:
[05] Gralloc declarado:         | Estado:
[05] Librerías Mali/EGL:        | Estado:

[06] Configuración Vulkan:      | Estado:
[06] Bibliotecas Vulkan:        | Estado:

[07] Resolución / densidad:     | Estado:
[07] SurfaceFlinger (GLES/Vulkan/HWC): | Estado:

[08] SELinux (getenforce):      | Estado:
[08] Contexto de shell:         | Estado:
[08] /dev/mali0 (existe/permisos/contexto): | Estado:
[08] Contexto de nodos DRM/GPU: | Estado:

[09] /dev/dma_heap:             | Estado:
[09] /dev/ion:                  | Estado:
[09] Otros nodos de memoria:    | Estado:

[10] Memoria total / disponible:| Estado:
[10] Swap / zram:               | Estado:

[11] Almacenamiento libre:      | Estado:

[12] Temperatura (batería/zonas): | Estado:
[12] Estado térmico Android:    | Estado:

[13] root / debuggable / secure:| Estado:
```

4. Entregar el informe de una de estas dos formas:
   - Enviarlo en la conversación de trabajo para incorporarlo en
     [DEVICE_PROFILE.md](DEVICE_PROFILE.md).
   - Abrir una pull request que añada `docs/DEVICE_AUDIT_RESULTS.md` con la
     plantilla rellenada y la salida en bruto revisada.

No se declara ningún valor como **Comprobado** hasta que exista una salida real
de la unidad.
