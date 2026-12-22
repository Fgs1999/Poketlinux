# Integración con Android

## Estado

Diseño objetivo. En el Hito 0 no existe proyecto Android, manifiesto,
aplicación ni código. Este documento describe las responsabilidades previstas
de la aplicación anfitriona y la frontera con el runtime Linux.

## Rol de la aplicación anfitriona

La aplicación anfitriona es una aplicación Android nativa. Su función es
gestionar el runtime Linux, presentar el escritorio y actuar como puente con
los servicios de Android, sin mezclar bibliotecas de Android/Bionic con las de
Debian/glibc.

| Responsabilidad | Descripción prevista | Estado |
| --- | --- | --- |
| Interfaz de configuración | Primera experiencia, ajustes, diagnóstico | Objetivo |
| Gestión del runtime | Preparar, arrancar, detener y supervisar el entorno Linux | Objetivo |
| Almacenamiento | Gestionar la imagen del sistema y los datos de usuario con API Android | Objetivo |
| IPC | Enviar y recibir mensajes y flujos con el runtime | Objetivo |
| Presentación | Mostrar la imagen del escritorio en una superficie Android | Objetivo |
| Entrada | Recibir eventos táctiles, de teclado y de ratón y enviarlos al escritorio | Objetivo |
| Modo táctil y modo PC | Adaptar la interacción según el modo elegido | Objetivo |
| Audio | Reproducir el audio enviado desde PipeWire | Objetivo futuro |
| Diagnóstico | Registrar errores y mostrar información útil sin datos sensibles | Objetivo |

## Módulos previstos

La organización modular prevista, sin código todavía, es:

| Módulo | Responsabilidad | Estado |
| --- | --- | --- |
| `app-ui` | Pantallas de configuración, diagnóstico y sesión | Planificado |
| `runtime-core` | Ciclo de vida del runtime y coordinación general | Planificado |
| `rootfs` | Gestión de la imagen Debian 13 Trixie ARM64 | Planificado |
| `ipc-contract` | Contratos y serialización de mensajes y flujos | Planificado |
| `display` | Presentación de la superficie gráfica | Planificado |
| `input` | Entrada táctil, teclado, ratón y modo PC | Planificado |
| `audio` | Puente de audio futuro con PipeWire | Planificado |
| `diagnostics` | Registros, métricas y depuración | Planificado |

Estos nombres son una guía de diseño. Los módulos reales y su estructura se
decidirán en H2 según el lenguaje y las herramientas elegidas.

## Frontera Bionic/glibc

Android usa Bionic y su propio modelo de seguridad. Debian usa glibc. La
separación es obligatoria:

- La aplicación anfitriona y sus bibliotecas se ejecutan en el proceso Android
  con Bionic.
- Debian y sus aplicaciones se ejecutan en procesos Linux separados con glibc.
- No se enlazan bibliotecas de un entorno en el otro.
- No se cargan ejecutables Linux dentro del proceso Android.
- Toda comunicación usa un contrato IPC versionado.

Candidatos de transporte a evaluar, sin decisión tomada:

- Sockets de dominio Unix.
- Tuberías.
- Memoria compartida mediante mecanismos disponibles para la app.

El contrato IPC debe definir mensajes de control, eventos, entrada, imagen y
audio, con tamaños máximos y control de errores. El diseño detallado está
pendiente.

## Ciclo de vida y ejecución en segundo plano

Android puede finalizar procesos en segundo plano. El proyecto prevé:

- Mantener la sesión de escritorio mientras la persona usuaria la esté usando.
- Estudiar si se necesita un servicio en primer plano y cómo lo trata
  MagicOS 9.
- Parar el runtime de forma ordenada para no corromper la imagen Debian.
- Recuperarse de cierres inesperados.

El comportamiento real en Android 15 / MagicOS 9 está **pendiente de prueba**.
No se asume que las políticas del fabricante permitan una ejecución continua
sin ajustes.

## Permisos y seguridad

- La aplicación no solicita root ni usa vulnerabilidades.
- Los permisos de Android se definirán en H2 y se limitarán a lo necesario.
- El acceso al almacenamiento compartido se realizará con las API de Android.
- Los procesos Linux no deben recibir privilegios adicionales.
- Los diagnósticos no deben incluir datos personales ni credenciales.
- Los detalles de SELinux y de las restricciones de ejecución de binarios se
  validarán en el HONOR X5c.

## Entrada táctil y modo PC

El escritorio XFCE Hybrid debe adaptarse a dos formas de uso:

- **Táctil:** toques directos, gestos básicos, controles de ventana
  accesibles y tamaños legibles.
- **Modo PC:** teclado, ratón o panel táctil, ventanas arrastrables y
  atajos de teclado.

La forma de capturar y transformar los eventos, y la posible salida a pantalla
externa por HDMI o inalámbrica, están pendientes de estudio. No se confirma
compatibilidad con pantallas externas.

## Decisiones pendientes (H2)

- Lenguaje y herramientas de la app anfitriona Android.
- Versión mínima y máxima de Android soportada.
- Estructura de módulos y sistema de compilación.
- Mecanismo IPC y formato de serialización.
- Política de ciclo de vida y servicio en primer plano.
- Estrategia de pruebas sin root en el HONOR X5c.

Las decisiones se registrarán en [DECISIONS.md](DECISIONS.md).
