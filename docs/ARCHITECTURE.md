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
| Frontera | Puente IPC | Mecanismo por definir; candidatos: sockets Unix, tuberías y memoria compartida | Objetivo | [ANDROID_INTEGRATION.md](ANDROID_INTEGRATION.md) |
| Runtime | Contenedor Linux sin root | Shroot como candidato principal; PRoot como alternativa | Hipótesis | [LINUX_RUNTIME.md](LINUX_RUNTIME.md) |
| Runtime | Sistema base | Debian 13 Trixie ARM64 (glibc), sin emulación x86 | Objetivo | [LINUX_RUNTIME.md](LINUX_RUNTIME.md) |
| Escritorio | Entorno gráfico | XFCE Hybrid | Objetivo | [ARCHITECTURE.md](ARCHITECTURE.md) |
| Escritorio | Aplicaciones iniciales | Thunar y XFCE Terminal | Objetivo | — |
| Gráficos | Ruta de compatibilidad | Renderizado por software | Hipótesis | [GRAPHICS.md](GRAPHICS.md) |
| Gráficos | Ruta experimental | PanVK sobre Mali-G52 MC2 | Hipótesis | [GRAPHICS.md](GRAPHICS.md) |
| Audio | Servidor de audio Linux | PipeWire | Objetivo futuro | [AUDIO.md](AUDIO.md) |
| Audio | Puente de audio | IPC hacia las API de audio de Android | Hipótesis | [AUDIO.md](AUDIO.md) |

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

- Runtime definitivo: Shroot frente a PRoot.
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
