# Perfil del dispositivo objetivo

## Estado del documento

El Hito 0 no ha ejecutado ninguna prueba en un HONOR X5c físico. Los valores
de la tabla son **datos de referencia** del dispositivo objetivo. La
verificación directa en la unidad está **pendiente de prueba**.

## Datos de referencia

| Campo | Valor | Estado |
| --- | --- | --- |
| Dispositivo | HONOR X5c | Dato de referencia |
| SoC | MediaTek Helio G81 / MT6769 | Dato de referencia |
| CPU | 2× Cortex-A75 y 6× Cortex-A55 | Dato de referencia |
| GPU | Mali-G52 MC2, arquitectura Bifrost | Dato de referencia |
| RAM | 4 GB física | Dato de referencia |
| Sistema operativo | Android 15 / MagicOS 9 | Dato de referencia |
| Kernel | 6.6.118 ARM64 | Dato de referencia |
| Root | No | Requisito del proyecto y dato de referencia |

## Implicaciones de diseño

### CPU ARM64 heterogénea

La CPU combina dos núcleos Cortex-A75 de alto rendimiento con seis núcleos
Cortex-A55 de eficiencia energética. Las tareas interactivas del escritorio y
del runtime pueden migrar entre núcleos según el planificador de Android. El
rendimiento real, la temperatura y la respuesta táctil están pendientes de
medición.

### GPU Mali-G52 MC2

La GPU es una Mali-G52 MC2 de arquitectura Bifrost. Es relevante para la
investigación de PanVK, pero la compatibilidad de un controlador Vulkan no
depende solo del modelo comercial de GPU: también influyen la interfaz del
kernel, la versión de Android, SELinux y el acceso a dispositivos gráficos
desde una app sin root. Véase [GRAPHICS.md](GRAPHICS.md).

### Memoria limitada

Con 4 GB de RAM física compartida, Android, MagicOS, la app anfitriona, el
runtime Linux y XFCE compiten por el mismo presupuesto. Cualquier diseño debe
medir el consumo real antes de fijar expectativas. No se asume que el
rendimiento sea equivalente al de un PC.

### Android 15 y MagicOS 9

La capa del fabricante puede aplicar políticas de ahorro de energía, cierre de
procesos en segundo plano y restricciones sobre la interfaz. El comportamiento
de la app anfitriona y de sus procesos hijos está pendiente de prueba en esta
versión concreta.

### Kernel 6.6.118 ARM64

El kernel implementa ARM64. La disponibilidad real de espacios de nombres,
`ptrace`, interfaces gráficas y otras capacidades para una aplicación sin root
es una hipótesis que debe comprobarse. La versión del kernel indicada no
garantiza por sí sola que una técnica de runtime funcione.

### Sin root

El proyecto no usa root, no desbloquea el cargador de arranque y no emplea
vulnerabilidades. Todas las funciones deben caber en las capacidades de una
aplicación Android normal y en el runtime en espacio de usuario.

## Verificación pendiente en el HONOR X5c

Las siguientes comprobaciones son de solo lectura y están previstas para el
Hito 1. No se han ejecutado en el Hito 0.

| Comprobación | Comando de referencia | Resultado |
| --- | --- | --- |
| Modelo y build | `getprop ro.product.model`, `getprop ro.build.display.id` | Pendiente |
| Versión de Android | `getprop ro.build.version.release`, `getprop ro.build.version.sdk` | Pendiente |
| SoC y plataforma | `getprop ro.hardware`, `getprop ro.board.platform`, `getprop ro.soc.model` | Pendiente |
| Kernel y arquitectura | `uname -a` | Pendiente |
| CPU | `cat /proc/cpuinfo` | Pendiente |
| Memoria | `cat /proc/meminfo`, `getprop dalvik.vm.heapsize` | Pendiente |
| Almacenamiento disponible | `df -h` | Pendiente |
| ABI y librerías | `getprop ro.product.cpu.abi`, `ls /system/lib64` | Pendiente |
| SELinux y estado de root | `getenforce`, `id` | Pendiente |
| Capacidades del kernel relevantes | `ls /proc/self/ns` y pruebas de `ptrace` en H1 | Pendiente |
| Soporte gráfico reportado | Propiedades y pruebas de Vulkan/GLES en H1 | Pendiente |

Cada resultado se documentará con el estado de evidencia correspondiente y
con la fecha de la prueba. No se copiarán datos personales ni identificadores
del dispositivo que no sean necesarios.

## Preguntas abiertas

- ¿Qué versión exacta de Android y parche de seguridad tiene la unidad
  objetivo?
- ¿Qué peculiaridades tiene MagicOS 9 con procesos en segundo plano y
  servicios en primer plano?
- ¿Qué interfaces expone el kernel para gráficos y cómo se puede acceder a
  ellas desde una app sin root?
- ¿Cuánta memoria queda realmente disponible para la app y el runtime?
- ¿Qué rendimiento térmico mantiene el dispositivo con el escritorio activo?

Las respuestas se registrarán en este documento, en [GRAPHICS.md](GRAPHICS.md),
en [LINUX_RUNTIME.md](LINUX_RUNTIME.md) o en nuevas notas de `research/`.
