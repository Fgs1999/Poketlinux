# Arquitectura objetivo

## Estado

Arquitectura **objetivo**. En el Hito 0 no existe ningún componente
implementado. Este documento describe límites, responsabilidades y decisiones
abiertas; no afirma que el sistema funcione.

## Diagrama general

```mermaid
flowchart TB
    subgraph HOST["Android 15 / MagicOS 9 - Bionic"]
        APP["Aplicación anfitriona Android nativa"]
        IPC["Puente IPC"]
        SYS["Servicios Android: pantalla, entrada, audio, almacenamiento"]
    end
    subgraph LINUX["Runtime Linux ARM64 - Debian 13 Trixie - glibc"]
        RUNTIME["Runtime: Shroot o PRoot - por evaluar"]
        DESK["XFCE Hybrid"]
        APPS["Thunar + XFCE Terminal"]
        GFX["Gráficos: software o PanVK experimental"]
        AUD["PipeWire"]
    end
    APP --> IPC
    IPC --> APP
    APP --> SYS
    IPC <--> RUNTIME
    RUNTIME --> DESK
    DESK --> APPS
    APPS --> GFX
    DESK --> GFX
    APPS --> AUD
    AUD --> IPC
```

## Capas y componentes

| Capa | Componente | Tecnología prevista | Estado | Documento |
| --- | --- | --- | --- | --- |
| Anfitrión | Aplicación anfitriona Android nativa | Android nativo; lenguaje y herramientas por decidir | Objetivo | [ANDROID_INTEGRATION.md](ANDROID_INTEGRATION.md) |
| Anfitrión | Gestión de Ciclo de vida y almacenamiento | Servicios Android, almacenamiento privado de la app | Objetivo | [ANDROID_INTEGRATION.md](ANDROID_INTEGRATION.md) |
| Frontera | Puente IPC | Mecanismo por definir; candidatos: sockets Unix con paso de descriptores, tuberías, PTY y memoria compartida | Objetivo | [ANDROID_INTEGRATION.md](ANDROID_INTEGRATION.md) |
| Runtime | Contenedor Linux sin root | Shroot como candidato principal; PRoot como alternativa | Hipótesis con auditoría documental H0B | [LINUX_RUNTIME.md](LINUX_RUNTIME.md) |
| Runtime | Sistema base | Debian 13 Trixie ARM64 (glibc), sin emulación x86 | Objetivo | [LINUX_RUNTIME.md](LINUX_RUNTIME.md) |
| Escritorio | Entorno gráfico | XFCE Hybrid | Objetivo | [ARCHITECTURE.md](ARCHITECTURE.md) |
| Escritorio | Aplicaciones iniciales | Thunar y XFCE Terminal | Objetivo | — |
| Gráficos | Ruta de compatibilidad | Renderizado por software | Hipótesis | [GRAPHICS.md](GRAPHICS.md) |
| Gráficos | Ruta experimental | PanVK sobre Mali-G52 MC2 | Hipótesis | [GRAPHICS.md](GRAPHICS.md) |
| Audio | Servidor de audio Linux | PipeWire | Objetivo futuro | [AUDIO.md](AUDIO.md) |
| Audio | Puente de audio | IPC hacia las API de audio de Android | Hipótesis | [AUDIO.md](AUDIO.md) |

## Hallazgos del Hito 0B con impacto en la arquitectura

La auditoría de código de Shroot 1.2.0 y MagicDesk 2.5.0 se documenta en
[SHROOT_AUDIT.md](SHROOT_AUDIT.md) y [MAGICDESK_AUDIT.md](MAGICDESK_AUDIT.md).
Solo cambia la arquitectura lo que está respaldado por código o documentación
del proyecto auditado:

- Shroot ejecuta el invitado en un proceso supervisor separado; `libshroot`
  no se carga en el proceso Android ni mezcla glibc con Bionic. Esto refuerza
  la frontera por proceso de esta arquitectura, sin decidir todavía el
  transporte IPC concreto.
- La entrada y salida del invitado pueden cruzar por tuberías, PTY, sockets
  Unix enrutados y descriptores heredados; MagicDesk usa ese patrón con
  autorización por lanzamiento.
- Shroot no concede acceso a `/dev/mali0` ni implementa PanVK o `mali_kbase`.
  Cualquier ruta gráfica con GPU sigue siendo un experimento separado de H5 y
  depende del acceso real del UID de la app al nodo.
- La app anfitriona puede escribirse en Kotlin aunque MagicDesk esté en Java:
  el contrato observado es ejecutar los ayudantes nativos empaquetados en el
  APK como procesos, no cargar bibliotecas de Shroot en ART.
- El runtime se mantiene desacoplado mediante una capa `runtime-core` que
  invoca el CLI o `libshroot` y oculta el mecanismo al resto de módulos.

Ninguno de estos hallazgos demuestra funcionamiento en el HONOR X5c; la prueba
queda para la sonda del Hito 0C.

## Frontera Android/Bionic y Linux/glibc

Android usa la biblioteca C Bionic y su propio modelo de procesos, permisos y
SELinux. Debian usa glibc. Son entornos binarios diferentes.

Reglas de diseño:

- Los binarios Linux de Debian nunca se cargan dentro del proceso Android.
- Los procesos Linux se ejecutan como procesos separados, descendientes del
  componente de runtime de la aplicación anfitriona.
- Ningún componente Android enlaza bibliotecas de Debian ni al revés.
- Toda comunicación cruza una frontera IPC con un contrato explícito y
  versionado.
- La frontera IPC debe transportar datos y eventos, no punteros ni memoria de
  otro entorno sin control.
- La app anfitriona no necesita root para hablar con sus procesos hijos; los
  detalles de permisos y SELinux deben validarse en el HONOR X5c.

El mecanismo concreto de IPC (sockets Unix, tuberías, memoria compartida u
otros) está pendiente de decisión. Véase [DECISIONS.md](DECISIONS.md).

## Flujos previstos

### Visualización

1. XFCE Hybrid y sus aplicaciones generan imágenes mediante el servidor
   gráfico que se elija.
2. El renderizado se realiza por software o, de forma experimental, mediante
   PanVK.
3. La imagen se entrega a la aplicación anfitriona a través de la frontera IPC.
4. La app anfitriona la presenta en una superficie Android.

El servidor gráfico concreto y el formato de compartición de imágenes están
pendientes de investigación.

### Entrada

1. Android recibe eventos táctiles, de teclado o de ratón.
2. La app anfitriona los normaliza y los envía por IPC.
3. El lado Linux los entrega al escritorio como eventos de entrada.
4. XFCE Hybrid adapta la interfaz al modo táctil o al modo PC.

La asignación táctil y el modo PC son objetivos de diseño; no hay
implementación.

### Almacenamiento

- El sistema de archivos raíz de Debian se prevé dentro del almacenamiento
  privado de la aplicación anfitriona. Es una hipótesis que debe validarse en
  cuanto a espacio, rendimiento y cuotas de Android 15.
- El acceso a almacenamiento compartido del usuario debe hacerse con las API
  y permisos de Android, no asumiendo acceso directo al sistema de archivos.
- La estrategia de descarga, creación, actualización y copia de seguridad de la
  imagen Debian está pendiente.

### Audio

1. Las aplicaciones Linux escriben en PipeWire.
2. Un componente del lado Linux captura el flujo de audio.
3. El flujo cruza la frontera IPC.
4. La app anfitriona lo reproduce con las API de audio de Android.

Los formatos, la latencia y el control de focos de audio están pendientes.
Véase [AUDIO.md](AUDIO.md).

## Presupuesto de recursos

El dispositivo objetivo tiene 4 GB de RAM física compartida entre Android,
MagicOS, la aplicación anfitriona, el runtime Linux y XFCE. Por tanto:

- El diseño debe priorizar bajo consumo de memoria y arranque rápido.
- Las aplicaciones de escritorio iniciales se limitan a Thunar y XFCE
  Terminal.
- El uso real de memoria debe medirse en el HONOR X5c antes de fijar
  requisitos.

## Decisiones abiertas

- Runtime definitivo: Shroot frente a PRoot (dictamen del Hito 0B: Shroot
  principal y PRoot de respaldo, pendiente de la sonda en el HONOR X5c).
- Servidor gráfico y protocolo de compartición de la superficie.
- Uso o no de PanVK y capa de traducción gráfica necesaria.
- Mecanismo de IPC y formato del contrato.
- Mecanismo de captura y reproducción de audio.
- Estrategia de distribución y actualización de la imagen Debian.
- Lenguaje, versión mínima de Android y herramientas de compilación de la app
  anfitriona.

Las decisiones ya tomadas se registran en [DECISIONS.md](DECISIONS.md).

## No objetivos de la arquitectura

- Ejecutar binarios x86 mediante emulación.
- Sustituir el kernel de Android.
- Usar root o vulnerabilidades del dispositivo.
- Depender de servicios propietarios del fabricante más allá de las API
  públicas de Android.
- Cargar código de terceros sin revisar su licencia.

## Prototipo funcional V0.1 (Fase A)

### Modulos

```
+------------------+     +------------------+     +------------------+
|   Android Host   |---->| Shroot Manager   |---->|  Shroot CLI      |
|   (Kotlin)       |     | (Kotlin)         |     | (libshroot.so)   |
+------------------+     +------------------+     +------------------+
         |                        |                        |
         v                        v                        v
+------------------+     +------------------+     +------------------+
|   UI minima      |     | Extraccion       |     | Runtime bundle   |
| (Inicio, iniciar,|     | bundle a filesDir|     | (libexec/shroot) |
|  detener, estado,|     +------------------+     +------------------+
|  terminal, files)|              |                        |
+------------------+              v                        v
                          +------------------+     +------------------+
                          | ProcessBuilder   |---->| shroot exec      |
                          | (stdout/stderr)  |     | debian -- cmd     |
                          +------------------+     +------------------+
```

### Componentes implementados (Fase A)

- **Android Host** (`:host`): APK anfitriona con UI minima.
- **ShrootManager**: extrae el bundle de assets a filesDir, ejecuta el CLI via ProcessBuilder, captura stdout/stderr/exit code.
- **Shroot bundle**: `shroot-1.2.0-android-aarch64` incluido en assets (bin/shroot, lib/libshroot.so, libexec/shroot/*.so).
- **Fase A checks**: uname -a, id, getconf GNU_LIBC_VERSION, ls / ejecutados en Debian via shroot exec.

### Dependencias

- Shroot 1.2.0 (bundle precompilado Android ARM64, GPLv3).
- Android SDK 35, minSdk 28 (Shroot requiere posix_spawn, API 28+).
- Kotlin 2.0.21, AGP 8.5.2, Java 17.

### Bloqueos tecnicos pendientes

- Instalacion de Debian requiere red y puede tardar (shroot install debian:stable).
- X11 (Fase C) y XFCE Terminal (Fase D) no implementados todavia.
- Sin dispositivo Android no se pudo verificar la ejecucion real de Shroot.
- Shroot puede requerir permisos que Android no concede (a verificar en dispositivo).
