# PocketLinux G81

> Nota de continuidad: el repositorio conectado es `Fgs1999/Poketlinux` y su
> `README.md` inicial contenía solo el título `Poketlinux`. Este documento lo
> amplía y conserva esa referencia.

PocketLinux G81 es un proyecto de código abierto para ejecutar un entorno de
escritorio Linux ARM64 en el **HONOR X5c** sin root, con una aplicación
anfitriona Android nativa y un runtime Linux separado.

**Estado actual: Hito 0 (cimientos del repositorio).** Todavía no existe una
aplicación Android, no se ha integrado ningún runtime Linux y no hay funciones
experimentales implementadas. Este hito solo crea la base documental,
organizativa y de integración continua.

## Visión

Llevar un escritorio Linux usable a un teléfono ARM64 sin root, sin emulación
x86 y sin modificar el sistema Android del fabricante, manteniendo una
separación limpia entre Android y Linux.

La visión completa está en [docs/VISION.md](docs/VISION.md).

## Objetivos

- Crear una base documental y organizativa sólida antes de escribir código.
- Ejecutar Debian 13 Trixie ARM64 en el HONOR X5c sin root ni emulación x86.
- Ofrecer un escritorio XFCE Hybrid adaptable a pantalla táctil y a modo PC.
- Incluir Thunar y XFCE Terminal como únicas aplicaciones de escritorio
  iniciales.
- Separar Android/Bionic y Linux/glibc mediante una frontera IPC clara.
- Investigar PanVK como aceleración Vulkan experimental, con renderizado por
  software como alternativa de compatibilidad.
- Documentar con honestidad qué está comprobado, qué es una hipótesis y qué
  requiere pruebas en el dispositivo.

## Características previstas

Todas las características de la tabla son objetivos, no funciones
implementadas.

| Área | Característica prevista | Estado |
| --- | --- | --- |
| Anfitrión | Aplicación anfitriona Android nativa | Objetivo (H2) |
| Runtime | Runtime Linux ARM64 sin emulación x86 | Objetivo (H3) |
| Runtime | Shroot como candidato principal | Hipótesis, pendiente de evaluar |
| Runtime | PRoot como alternativa | Hipótesis, pendiente de evaluar |
| Sistema base | Debian 13 Trixie ARM64 | Objetivo, pendiente de prueba |
| Escritorio | XFCE Hybrid para uso táctil y modo PC | Objetivo (H4) |
| Aplicaciones | Thunar y XFCE Terminal | Objetivo (H4) |
| Gráficos | Renderizado por software como alternativa de compatibilidad | Hipótesis, pendiente de prueba |
| Gráficos | PanVK para aceleración Vulkan experimental | Hipótesis, pendiente de prueba |
| Audio | PipeWire con un futuro puente de audio hacia Android | Objetivo futuro (H6) |
| Integración | Frontera IPC entre Android/Bionic y Linux/glibc | Objetivo (H3) |
| Sistema | Funcionamiento sin root | Requisito del proyecto |

## Dispositivo objetivo

| Componente | Dato de referencia |
| --- | --- |
| Dispositivo | HONOR X5c |
| SoC | MediaTek Helio G81 / MT6769 |
| CPU | 2× Cortex-A75 y 6× Cortex-A55 |
| GPU | Mali-G52 MC2, arquitectura Bifrost |
| RAM | 4 GB física |
| Sistema | Android 15 / MagicOS 9 |
| Kernel | 6.6.118 ARM64 |
| Root | No |

Estos valores son **datos de referencia** del dispositivo objetivo. En el Hito
0 no se ha ejecutado ninguna prueba en la unidad física; la verificación
directa está pendiente. Los detalles y las comprobaciones previstas están en
[docs/DEVICE_PROFILE.md](docs/DEVICE_PROFILE.md).

## Arquitectura objetivo

```text
┌──────────────────────────────────────────────┐
│ Aplicación anfitriona Android nativa (Bionic) │
└───────────────────┬──────────────────────────┘
                    │ Frontera IPC
┌───────────────────┴──────────────────────────┐
│ Runtime Linux ARM64 (glibc)                   │
│ Debian 13 Trixie + XFCE Hybrid                │
│ Thunar + XFCE Terminal                        │
│ Gráficos: software / PanVK (experimental)     │
│ Audio: PipeWire                               │
└──────────────────────────────────────────────┘
```

El runtime previsto es Shroot como candidato principal y PRoot como
alternativa. Ninguno de los dos está integrado. La arquitectura completa está
en [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Estado de la evidencia

Este proyecto usa cuatro etiquetas para evitar afirmaciones sin respaldo:

| Etiqueta | Significado |
| --- | --- |
| **Comprobado** | Verificado directamente o presente en el repositorio. |
| **Dato de referencia** | Especificación reportada del dispositivo o de una fuente externa; falta verificarla en la unidad objetivo. |
| **Hipótesis** | Propuesta técnica razonable, todavía sin validar. |
| **Pendiente de prueba** | Requiere un experimento en el HONOR X5c. |

| Afirmación | Etiqueta |
| --- | --- |
| El repositorio tiene la estructura documental, la licencia y el workflow `repository-check` | Comprobado |
| El repositorio remoto solo contenía un `README.md` con el título `Poketlinux` | Comprobado |
| Las especificaciones del HONOR X5c son las indicadas en la tabla anterior | Dato de referencia |
| Shroot funciona en Android 15 / MagicOS 9 sin root en este dispositivo | Pendiente de prueba |
| PRoot es viable como alternativa en este dispositivo | Pendiente de prueba |
| Debian 13 Trixie ARM64 arranca en el HONOR X5c | Pendiente de prueba |
| XFCE Hybrid funciona con renderizado por software en este dispositivo | Pendiente de prueba |
| PanVK ofrece aceleración Vulkan utilizable en la Mali-G52 MC2 del HONOR X5c | Hipótesis, pendiente de prueba |
| PipeWire puede enviar audio al dispositivo mediante un puente IPC | Hipótesis, pendiente de prueba |
| Los resultados de otros dispositivos con Mali-G52 MC2 garantizan compatibilidad con el HONOR X5c | No asumido; debe probarse |

## Hoja de ruta

| Hito | Contenido | Estado |
| --- | --- | --- |
| H0 | Inicialización del repositorio | En revisión |
| H1 | Investigación y validación en el HONOR X5c | Planificado |
| H2 | Aplicación anfitriona Android mínima | Planificado |
| H3 | Integración del runtime Linux y base IPC | Planificado |
| H4 | Escritorio XFCE Hybrid, entrada táctil y modo PC | Planificado |
| H5 | Gráficos: base por software y experimento PanVK | Planificado |
| H6 | Audio: PipeWire y futuro puente hacia Android | Planificado |
| H7 | Estabilización y primera versión | Planificado |

El detalle está en [docs/ROADMAP.md](docs/ROADMAP.md). No hay fechas
comprometidas.

## Estructura del repositorio

```text
PocketLinux-G81/
├── README.md
├── LICENSE
├── CONTRIBUTING.md
├── SECURITY.md
├── CODE_OF_CONDUCT.md
├── CHANGELOG.md
├── .gitignore
├── .editorconfig
├── docs/
│   ├── VISION.md
│   ├── ARCHITECTURE.md
│   ├── ROADMAP.md
│   ├── DEVICE_PROFILE.md
│   ├── GRAPHICS.md
│   ├── LINUX_RUNTIME.md
│   ├── AUDIO.md
│   ├── ANDROID_INTEGRATION.md
│   └── DECISIONS.md
├── research/
│   ├── PANVK.md
│   ├── SHROOT.md
│   ├── PROOT.md
│   └── REFERENCES.md
└── .github/
    ├── ISSUE_TEMPLATE/
    │   ├── bug_report.md
    │   ├── feature_request.md
    │   └── technical_research.md
    ├── PULL_REQUEST_TEMPLATE.md
    └── workflows/
        └── repository-check.yml
```

## Documentación

- [docs/VISION.md](docs/VISION.md): visión, principios y no objetivos.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md): arquitectura objetivo y fronteras.
- [docs/ROADMAP.md](docs/ROADMAP.md): hitos y criterios de salida.
- [docs/DEVICE_PROFILE.md](docs/DEVICE_PROFILE.md): hardware objetivo y verificación pendiente.
- [docs/GRAPHICS.md](docs/GRAPHICS.md): renderizado por software y PanVK.
- [docs/LINUX_RUNTIME.md](docs/LINUX_RUNTIME.md): Shroot, PRoot y Debian Trixie.
- [docs/AUDIO.md](docs/AUDIO.md): PipeWire y futuro puente de audio.
- [docs/ANDROID_INTEGRATION.md](docs/ANDROID_INTEGRATION.md): app anfitriona e IPC.
- [docs/DECISIONS.md](docs/DECISIONS.md): registro de decisiones de arquitectura.

Investigación y referencias:

- [research/PANVK.md](research/PANVK.md)
- [research/SHROOT.md](research/SHROOT.md)
- [research/PROOT.md](research/PROOT.md)
- [research/REFERENCES.md](research/REFERENCES.md)

## Integración continua

El workflow [repository-check.yml](.github/workflows/repository-check.yml)
comprueba la existencia de los archivos principales, la estructura documental,
el formato básico de Markdown y la integridad básica del repositorio. Todavía
no compila Android porque no existe un proyecto de aplicación.

## Licencia

El código original de PocketLinux G81 se publica bajo la **Apache License
2.0** (ver [LICENSE](LICENSE)). Se elige esta licencia porque:

- Incluye una concesión explícita de patentes, útil en un proyecto de
  integración de sistemas.
- Es permisiva y permite reutilización y distribución amplias.
- Es compatible con GPLv3, lo que facilita una futura colaboración con
  proyectos del ecosistema Linux bajo esa licencia.

Las dependencias y proyectos externos conservarán sus propias licencias. En el
Hito 0 no se ha copiado ni integrado código de terceros, por lo que no existe
un archivo `NOTICE`. Si en el futuro se incorpora material que lo requiera, se
añadirá y se revisarán las obligaciones de cada licencia.

## Cómo contribuir

Consulta [CONTRIBUTING.md](CONTRIBUTING.md), el
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) y [SECURITY.md](SECURITY.md). Los
cambios se registran en [CHANGELOG.md](CHANGELOG.md).
