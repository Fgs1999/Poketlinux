# Runtime Linux

## Estado

Diseño objetivo. En el Hito 0 no se ha integrado ni probado ningún runtime
Linux ni imagen de Debian. En el Hito 0B se auditó el código de Shroot 1.2.0 y
de MagicDesk 2.5.0 sin ejecutarlos en el teléfono. Shroot es el candidato
principal y PRoot la alternativa, ambos sin validar todavía en el HONOR X5c.

Evidencia del Hito 0B:

- [SHROOT_AUDIT.md](SHROOT_AUDIT.md): arquitectura, API, requisitos, licencia y
  límites de Shroot.
- [MAGICDESK_AUDIT.md](MAGICDESK_AUDIT.md): cómo integra MagicDesk Shroot y qué
  componentes son reutilizables.

## Requisitos

- Arquitectura ARM64 nativa, sin emulación x86.
- Funcionamiento sin root y sin desbloquear el cargador de arranque.
- Distribución Debian 13 Trixie ARM64 con espacio de usuario glibc.
- Ejecución dentro del sandbox de una aplicación Android normal.
- Separación limpia respecto a Android/Bionic mediante IPC.
- Uso moderado de memoria, almacenamiento y batería.
- Instalación, arranque y parada controlables desde la app anfitriona.

## Distribución base: Debian 13 Trixie ARM64

Debian 13 Trixie es la distribución objetivo del runtime. Se elige porque es
una distribución libre conocida, con soporte ARM64 y con las herramientas
necesarias para XFCE, Thunar y XFCE Terminal.

Pendiente de definir:

- Método de obtención o construcción de la imagen ARM64.
- Tamaño final y forma de empaquetado.
- Estrategia de actualización y copia de seguridad.
- Dónde se almacena la imagen: se prevé el almacenamiento privado de la app,
  como hipótesis a validar.
- Cómo se gestionan los permisos de licencias de los paquetes Debian: cada
  paquete conserva su propia licencia.

La imagen Debian no se almacena en este repositorio.

## Runtime candidato principal: Shroot

**Estado:** candidato principal respaldado por auditoría documental; pendiente
de prueba en el HONOR X5c.

Shroot ejecuta ELF ARM64 sin modificar sobre el kernel del host mediante un
supervisor de espacio de usuario, un bootstrap freestanding y un almacén de
inodos en SQLite. No es una VM ni un emulador. El código del Hito 0B confirma
que soporta Debian con glibc, lanzamientos separados, red, montajes y sockets
enrutados, y que no es un sandbox de seguridad: el invitado conserva la
autoridad del UID anfitrión. El análisis completo está en
[SHROOT_AUDIT.md](SHROOT_AUDIT.md)

No concede acceso a `/dev/mali0`: no contiene soporte Mali ni `mali_kbase`, y su
adaptador DRM virtual depende de KGSL/Adreno. No se asume que funcione en
Android 15 / MagicOS 9 ni en el kernel 6.6.118 del HONOR X5c; debe probarse
primero con `shroot --probe` y un lanzamiento mínimo.

## Alternativa: PRoot

**Estado:** hipótesis, pendiente de prueba.

PRoot es una herramienta de espacio de usuario que intercepta llamadas al
sistema para ofrecer un entorno tipo `chroot` sin privilegios de root. Se
incluye como alternativa porque no requiere root y tiene un enfoque conocido
en entornos Linux sobre Android. Sus detalles y su plan de evaluación están en
[PROOT.md](../research/PROOT.md).

No se asume que sea compatible ni que su rendimiento sea suficiente en el
HONOR X5c.

## Comparación preliminar

La tabla distingue evidencia documental (Hito 0B) de lo que aún requiere
prueba en el HONOR X5c. La auditoría de Shroot está en
[SHROOT_AUDIT.md](SHROOT_AUDIT.md); PRoot se evaluó según su documentación
pública.

| Criterio | Shroot | PRoot |
| --- | --- | --- |
| Enfoque | Runtime nativo ARM64 con supervisor, bootstrap ELF y almacén de inodos; syscalls selectivas con seccomp TRACE/USER_NOTIF o Lazy SVC | Traducción de rutas con `ptrace` y filtro `seccomp-bpf`; sin sistema de archivos ni credenciales propias |
| Requisito de root | No; UID de app, UID 2000 o usuario Linux | No |
| Requisito de kernel | Linux 5.15 o superior según el proyecto; usa `ptrace`, `seccomp`, `pidfd_open` y `memfd` | `ptrace`; el acelerador `seccomp` es opcional |
| Compatibilidad con Android 15 / MagicOS 9 | Evidencia publicada en Android 16; pendiente de prueba | Técnica usada en Termux/Android; pendiente de prueba en esta unidad |
| Compatibilidad con kernel 6.6.118 | Pendiente de prueba (`shroot --probe`) | Pendiente de prueba |
| Rendimiento | En otro Android: 3–8× más lento que chroot en E/S de archivos; ~1,05× en compilación | En otro Android: 12–63× más lento que chroot en E/S de archivos; ~1,004× en compilación |
| Uso de memoria | Pendiente de medir; supervisor y trabajador de archivos en proceso aparte | Pendiente de medir |
| Integración con la app anfitriona | CLI empaquetable en el APK o `libshroot` por JNI; MagicDesk usa CLI y sockets enrutados | Binario externo; sin API de gestión de entornos |
| Acceso a recursos del kernel | Depende del UID y SELinux anfitriones; no añade acceso a `/dev/mali0` | Igual: conserva el acceso del UID anfitrión |
| Gestión de procesos | Guardian subreaper, lanzamientos listables y cancelables, PID 1 invitado, señales aisladas por lanzamiento | Solo supervisa el árbol trazado; no hay catálogo de entornos |
| Seguridad y aislamiento | No es sandbox; separación lógica de invitados bajo el mismo UID anfitrión | No es sandbox; reglas lógicas de permisos simuladas |
| Licencia | GPLv3; enlazar `libshroot` no añade excepción | GPL-2.0 según el repositorio `proot-me/proot` |
| Integración futura con PanVK | Sin soporte Mali; el adaptador DRM virtual es KGSL/Adreno | Sin soporte específico; conserva el acceso del host al nodo |
| Código copiado o integrado en H0/H0B | Ninguno | Ninguno |

Nota de rendimiento: las cifras de Shroot y PRoot provienen de la misma serie
publicada por el proyecto Shroot el 2026-10-26 en un nubia NX809J con Android 16
y Alpine 3.23.6. No son una medición del HONOR X5c ni predicen la latencia de
interfaz gráfica.

## Riesgos

- **Restricciones de Android:** `ptrace`, espacios de nombres, SELinux y las
  políticas del fabricante pueden impedir o limitar el runtime.
- **Licencias:** si en el futuro se distribuye un binario de Shroot o PRoot
  junto con la aplicación, deben revisarse las obligaciones de su licencia
  (GPL-3.0 en el caso declarado por Shroot). No se ha hecho análisis legal.
- **Rendimiento:** 4 GB de RAM y una CPU de dos núcleos de alto rendimiento
  pueden ser insuficientes para un escritorio completo si el runtime añade
  sobrecarga.
- **Mantenimiento:** los cambios de Android, del kernel o de los proyectos de
  referencia pueden romper la integración.
- **Almacenamiento:** una imagen Debian y las aplicaciones pueden ocupar
  bastante espacio; deben medirse cuotas y espacio libre.
- **Estabilidad:** procesos en segundo plano de Android pueden cerrar el
  runtime si no se gestiona bien el ciclo de vida.

## Plan de evaluación (H1)

1. Leer la documentación de Shroot y PRoot y registrar requisitos.
2. Preparar un experimento mínimo en el HONOR X5c sin root, con una imagen
   Debian 13 Trixie ARM64 en el almacenamiento de la app o un directorio de
   prueba.
3. Ejecutar comandos básicos y medir arranque, memoria y estabilidad.
4. Probar el lanzamiento de XFCE con renderizado por software.
5. Comparar resultados con los criterios anteriores.
6. Registrar la decisión en [DECISIONS.md](DECISIONS.md) y las evidencias en
   `research/`.

Criterios de salida: evidencia reproducible de al menos un runtime que permita
ejecutar Debian 13 Trixie ARM64 y XFCE Hybrid sin root, o un informe que
explique por qué no es viable en este dispositivo.

## Dictamen técnico del Hito 0B

**Propuesta: Shroot como runtime principal y PRoot como alternativa de
respaldo.** No se adopta de forma definitiva hasta completar la sonda del Hito
0C en el HONOR X5c.

Motivos a favor de Shroot:

- Ejecuta Debian 13 ARM64 con glibc de forma nativa, sin emulación.
- Ofrece sistema de archivos propio, lanzamientos aislados, cancelación exacta
  y sockets y descriptores enrutados, que encajan con la frontera Bionic/glibc.
- Tiene API C documentada y un patrón de integración Android ya usado por
  MagicDesk (ayudantes empaquetados en el APK y ejecutados como procesos).
- Su rendimiento documentado es mejor que PRoot en las operaciones de archivos
  medidas, aunque peor en arranque de procesos.

Condiciones y límites:

- Shroot no concede acceso a `/dev/mali0` ni implementa Kbase; PanVK no puede
  plantearse como capacidad de Shroot.
- Shroot no es un sandbox de seguridad; Poketlinux debe tratar las imágenes y
  programas invitados como código de confianza y mantener la separación por UID
  de Android.
- La licencia GPLv3 obliga a publicar las fuentes correspondientes si se
  distribuye una APK con Shroot.
- PRoot se conserva como alternativa si la sonda falla por kernel, SELinux o
  política del fabricante, aceptando su mayor sobrecarga y su menor integración.

No se elige todavía el mecanismo concreto de IPC entre la app Kotlin y el
runtime: la auditoría confirma que Shroot soporta sockets Unix, descriptores
heredados y PTY, y que MagicDesk usa sockets enrutados con autorización por
lanzamiento. La decisión quedará en H2/H3 tras la prueba de la sonda.

## Evidencia que falta antes del Hito 0C

1. Permiso de la unidad para ejecutar el bundle de Shroot en el HONOR X5c con
   UID de app y con UID 2000: `shroot --probe` y creación de un entorno.
2. Un `shroot exec` mínimo con Debian 13 Trixie ARM64 y confirmación de glibc,
   binarios ARM64 y uso de memoria.
3. Resultado de `shroot` con SELinux `Enforcing` y las políticas de MagicOS 9.
4. Comprobación de si la app normal puede abrir `/dev/mali0` o `/dev/dri/card0`;
   no se asume que sea así.
5. Disponibilidad real de espacio y cuota para una imagen Debian en datos de la
   app, con los 28 GB libres medidos.

## Regla de honestidad

Ningún resultado publicado en otro dispositivo se considera prueba para el
HONOR X5c. Toda afirmación sobre el runtime debe estar respaldada por una
prueba propia o etiquetada como hipótesis.
