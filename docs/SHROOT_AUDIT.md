# Auditoría de Shroot (Hito 0B)

## Ficha de la auditoría

| Campo | Valor |
| --- | --- |
| Repositorio auditado | <https://github.com/mekhontsev/shroot> |
| Commit auditado | `c18a372060fcc5bfe87d530a9276cadf0a0688b5` (etiqueta `v1.2.0`) |
| Fecha de la revisión | 2026-12-22 |
| Método | Lectura del código fuente, documentación y pruebas del repositorio clonado en el entorno de trabajo |
| Pruebas en el HONOR X5c | Ninguna. El Hito 0B es investigación y documentación |
| Datos de ejecución en el teléfono | Los del Hito 0A ([DEVICE_AUDIT_RESULTS.md](DEVICE_AUDIT_RESULTS.md)); corresponden al UID `shell` |
| Licencia | GNU GPLv3 (`LICENSE`) según [README.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/README.md#L281) |

Etiquetas de evidencia usadas en este documento:

- **VERIFICADO EN CÓDIGO:** comprobado en archivos y líneas del repositorio auditado.
- **DOCUMENTADO POR EL PROYECTO:** afirmación de la documentación oficial de Shroot o MagicDesk, no verificada por ejecución.
- **EXPERIMENTAL:** función o límite que el propio proyecto describe como no completo o no cualificado.
- **HIPÓTESIS:** inferencia razonada de Poketlinux, sin respaldo directo de prueba.
- **PENDIENTE DE PRUEBA EN HONOR X5c:** requiere una ejecución propia en la unidad objetivo.

## Resumen ejecutivo

Shroot es un runtime Linux ARM64 que ejecuta binarios ELF sin modificar sobre el
kernel del host, mediante un supervisor de espacio de usuario, un bootstrap
freestanding y un almacén de archivos en SQLite con datos nativos. No es una
máquina virtual ni un emulador de CPU: el código ARM64 se ejecuta directamente
en el kernel de Android.

Conclusiones principales:

- La arquitectura encaja con los objetivos de Poketlinux: ARM64 nativo, glibc
  de Debian, sin root, sin modificar el kernel ni SELinux, con ejecución fuera
  del proceso Android y comunicación explícita por sockets y descriptores.
- Shroot **no es un sandbox de seguridad** ni un ABI Linux completo. Los
  programas invitados conservan la autoridad del UID anfitrión que los lanza
  (VERIFICADO EN CÓDIGO / DOCUMENTADO POR EL PROYECTO).
- Shroot **no concede acceso a `/dev/mali0`**. No tiene soporte específico para
  Mali ni `mali_kbase`. Su único adaptador de dispositivo gráfico virtual
  (`render_device.c`) está condicionado a `/dev/kgsl-3d0` de Adreno y no aplica
  al HONOR X5c (VERIFICADO EN CÓDIGO).
- El proyecto declara Linux 5.15 como mínimo, pero solo aporta evidencia
  publicada en Android 16 / kernel 6.12.23 (NX809J) y Termux con 6.12.23. No hay
  evidencia publicada de Android 15 / kernel 6.6.118 (DOCUMENTADO POR EL
  PROYECTO; PENDIENTE DE PRUEBA EN HONOR X5c).
- La licencia GPLv3 obliga a publicar el código fuente correspondiente si se
  distribuye una APK que incluya Shroot (VERIFICADO EN CÓDIGO).

## Arquitectura interna

### Componentes

| Componente | Responsabilidad | Evidencia |
| --- | --- | --- |
| `shroot` (CLI) y `libshroot` | Selección de runtime y almacén, peticiones tipadas, E/S, ciclo de vida y espera del proceso exacto | [architecture.md, Ownership](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L83), [embedding.md, Process Boundary](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/embedding.md#L7) |
| Guardian y supervisor nativo | Dueño del árbol de procesos, único `ptrace`, reaparición y cancelación; ejecuta el trabajador de sistema de archivos | [architecture.md, Runtime Model](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L14), [supervisor.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/supervisor.c#L696) |
| Guardian de proceso | Subreaper y sesión propia para no dejar huérfanos | [process_owner.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/process_owner.c#L149) |
| Bootstrap freestanding | Carga el ELF ARM64 y su intérprete, construye pila y `auxv`, y entra en el cargador de glibc o musl | [bootstrap.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/bootstrap.c#L54), [architecture.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L14) |
| Trabajador de namespaces y sistema de archivos | Atiende solicitudes capturadas de montajes, metadatos, inodos y overlays | [architecture.md, Ownership](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L83) |
| Almacén de inodos | SQLite para nombres, identidad y permisos; archivos nativos para el contenido; capas compartidas y copia al escribir | [README.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/README.md#L192) |

### Modelo de ejecución

1. La aplicación lanza un ejecutable del bundle de Shroot (`libshroot_cli.so`
   o los ayudantes `libshroot_guest_*`). El lanzamiento crea su propio
   supervisor y árbol de procesos; `libshroot` no instala el adaptador de
   syscalls en el proceso Android (VERIFICADO EN CÓDIGO en
   [embedding.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/embedding.md#L9)).
2. El supervisor intercepta solo las llamadas que necesitan adaptación y
   reenvía las operaciones de archivo a su trabajador. Las lecturas, escrituras,
   memoria y `futex` ordinarios se ejecutan de forma nativa en el kernel.
3. El invitado es Linux ARM64 real: Debian con glibc se carga con su propio
   cargador. No hay emulación x86 ni virtualización de CPU. QEMU TCG se menciona
   como carga invitada opcional, no como mecanismo del runtime.
4. Cada lanzamiento conserva su identidad de ejecutor y su árbol. Un mismo
   almacén puede tener varios lanzamientos simultáneos.

### Interceptación de syscalls y Lazy SVC

- **Ruta Base:** filtros `seccomp` selectivos con `SECCOMP_RET_TRACE` y
  `SECCOMP_RET_USER_NOTIF`, construidos por
  `md_interception_program_build` en
  [interception_program.h](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/interception_program.h#L93).
  El supervisor es el único `ptrace` del árbol.
- **Lazy SVC:** en la primera interceptación de una instrucción `svc` AArch64
  elegible, Shroot la reescribe en memoria del proceso con
  `PTRACE_POKETEXT`; las llamadas posteriores de ese sitio pueden completarse en
  el hilo invitado o consultar al supervisor por memoria compartida sin parada
  de `ptrace`. No se parchea nada en disco
  ([svc_registry.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/svc_registry.c#L42),
  [README.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/README.md#L159)).
- **Selección:** `SHROOT_MACHINE_ENTRY=0` fuerza la ruta Base en un
  lanzamiento
  ([supervisor.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/supervisor.c#L836)).
- **Políticas del invitado:** los filtros `seccomp` que instale una aplicación
  invitada se respetan en ambas rutas. La política heredada de Android se tiene
  en cuenta para identidades de aplicación; el ejecutor `shell` (UID 2000) no
  activa la traducción de `SIGSYS` del host
  ([host-execution.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/tests/host-execution.md#L35)).

### Namespaces, procesos, señales y credenciales

- Shroot simula namespaces lógicos de usuario, PID, montaje, UTS, IPC, red y
  cgroups, además de vistas privadas de `devpts`. Permite arrancar systemd,
  OpenRC o runit como PID 1 invitado y usar contenedores
  (DOCUMENTADO POR EL PROYECTO en
  [architecture.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L14)).
- Las identidades invitadas (incluido `root` lógico) solo afectan a permisos
  lógicos, montajes y llamadas traducidas. El UID, SELinux y el sandbox reales
  siguen siendo los del proceso anfitrión que ejecuta Shroot.
- Las señales se filtran por pertenencia al lanzamiento: un envío de grupo o de
  difusión solo alcanza a procesos invitados supervisados, nunca a otros
  procesos Android del mismo UID.
- La cancelación y el cierre usan un guardian que espera a que todo el árbol
  termine. Los procesos en segundo plano pueden mantener vivo el lanzamiento;
  detener el lanzamiento mata el árbol exacto.

### Sistema de archivos, montajes y almacenamiento

- El sistema de archivos raíz de Debian vive en el almacén de inodos: SQLite
  guarda nombres, permisos, identidad y relaciones de capas; el contenido de los
  archivos está en archivos nativos. No se necesitan permisos de montaje del
  kernel ni hardlinks del host
  ([architecture.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L221)).
- Los datos de E/S, `mmap` y bloqueos permanecen en el kernel. Las operaciones
  de metadatos, blancos y copia al escribir pasan por el trabajador.
- Montajes y directorios se añaden por opciones de lanzamiento: `--bind`,
  `--bind-ro-create`, `--cwd`, `--home`, etc., con tipos en
  [shroot.h](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/include/shroot.h#L125).
- La biblioteca de entornos (directorio con entornos con nombre) importa
  rootfs, imágenes OCI, archivos por HTTPS con SHA-256, copias de seguridad y
  restauración. El trabajador de imagen usa libcurl y Mbed TLS estáticos; la
  biblioteca de cliente no carga esas dependencias.
- FUSE invitado se atiende en espacio de usuario mediante el protocolo y
  descriptores de Shroot; no requiere `/dev/fuse` del host.

### Red e IPC

- La red nativa de Android es el modo por defecto. Existen perfiles de red
  privada, puente, enrutado y publicación de puertos.
- Los sockets de dominio Unix del invitado pueden enrutarse de forma explícita
  con `--socket-path`, `--socket-abstract`, `--socket-resource-path` y sus
  variantes abstractas
  ([shroot.h](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/include/shroot.h#L128)).
  El tráfico y los descriptores posteriores van directos entre invitado y
  servidor anfitrión; no hay proxy de flujo.
- Shroot no adquiere escritorio, pantalla ni entrada: la aplicación integradora
  aporta las conexiones, la autorización y la presentación
  ([architecture.md, Application Integration](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/architecture.md#L404)).

### Dispositivos gráficos y GPU

Shroot no abre `/dev/mali0` ni contiene lógica de `mali_kbase`. Su módulo
`render_device.c` crea un nodo DRM virtual `renderD*` respaldado por
`/dev/dma_heap/system` solo cuando existe `/dev/kgsl-3d0` (GPU Adreno). El
comentario del código indica que el dispositivo DRM real nunca se sustituye y
que KGSL sigue siendo el dueño de la GPU
([render_device.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/render_device.c#L47)).
El puente de sincronización DMA-BUF (`DMA_BUF_IOCTL_EXPORT_SYNC_FILE`) se probó
para recetas Turnip/Adreno
([kernel-compatibility.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/kernel-compatibility.md#L1144)).

En el HONOR X5c no existe `/dev/kgsl-3d0` (Hito 0A), por lo que ese adaptador
no aplica. Un proceso lanzado con el UID de la app solo podría abrir un nodo
gráfico si SELinux y los permisos de ese UID se lo permiten; eso no lo resuelve
Shroot. **PENDIENTE DE PRUEBA EN HONOR X5c.**

## Requisitos de kernel y compatibilidad con Android 15 / kernel 6.6

| Aspecto | Resultado | Etiqueta |
| --- | --- | --- |
| Kernel mínimo | Linux 5.15 como frontera de diseño y soporte | DOCUMENTADO POR EL PROYECTO ([kernel-compatibility.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/kernel-compatibility.md#L17)) |
| Interfaz del kernel | `ptrace`, `seccomp` con TRACE/USER_NOTIF, `pidfd_open`, `faccessat2`, subreaper, `memfd`, montajes lógicos en espacio de usuario | VERIFICADO EN CÓDIGO ([bootstrap.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/bootstrap.c#L54)) |
| Dependencias posteriores a 5.15 | Solo opcionales con alternativa o fallo explícito; lista en `kernel-compatibility.md` | DOCUMENTADO POR EL PROYECTO |
| Prueba previa en dispositivo | `shroot --probe` ejecuta el bootstrap y comprueba las capacidades del ejecutor actual sin instalar un entorno | VERIFICADO EN CÓDIGO ([cli.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/cli.c#L167)) |
| Evidencia Android publicada | NX809J / RM11, Android 16 (API 36), kernel 6.12.23, páginas de 4 KiB, UID 2000 y UID de app | DOCUMENTADO POR EL PROYECTO ([validation-matrix.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/tests/validation-matrix.md#L14)) |
| Android 15 / kernel 6.6.118 | No hay evidencia publicada; el proyecto indica que un kernel 5.15 real y API 34 siguen sin verificar | DOCUMENTADO POR EL PROYECTO ([kernel-compatibility.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/kernel-compatibility.md#L1172)); PENDIENTE DE PRUEBA EN HONOR X5c |
| Tamaño de página | Se admite de 4 KiB a 64 KiB y potencia de dos; el HONOR X5c usa 4 KiB | VERIFICADO EN CÓDIGO ([supervisor.c](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/src/supervisor.c#L696)); HONOR X5c comprobado en Hito 0A |
| ABI | ARM64 (`arm64-v8a`) | VERIFICADO EN CÓDIGO; HONOR X5c solo `arm64-v8a` |

Shroot puede compilar y operar en Android 15 / kernel 6.6.118 según sus
requisitos declarados, pero eso es una **HIPÓTESIS** hasta ejecutar
`shroot --probe` y un lanzamiento mínimo con el UID real de la app y con UID
2000 en la unidad.

## API pública de `libshroot`

Cabecera pública: [include/shroot.h](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/include/shroot.h).

| Grupo | Funciones representativas | Uso en una app Android |
| --- | --- | --- |
| Contexto | `shroot_context_open`, `shroot_context_close`, `shroot_version` | Fijar el directorio inmutable del bundle de runtime |
| Almacén | `shroot_store_open`, `shroot_store_close` | Abrir un entorno por ruta de directorio |
| Biblioteca de entornos | `shroot_library_open`, `shroot_environment_install`, `shroot_environment_launch`, `shroot_environment_resolve`, `shroot_environment_backup`, `shroot_environment_restore`, `shroot_environment_remove` | Instalar, listar y gestionar Debian por nombre |
| Trabajos | `shroot_job_wait`, `shroot_job_cancel`, `shroot_job_signal`, `shroot_job_close`, `shroot_job_fd`, `shroot_job_pid` | Esperar o cancelar una operación |
| Lanzamiento | `shroot_launch`, `shroot_environment_launch`, `struct shroot_launch_options` | Iniciar `run`, `exec` o `login` con entorno, usuario, directorios, binds, sockets y descriptores propios |
| Lanzamientos activos | `shroot_launches`, `shroot_stop` | Listar y detener árboles por identificador de lanzamiento |
| Imagen y mantenimiento | `shroot_import_oci`, `shroot_import_archive`, `shroot_clone`, `shroot_backup`, `shroot_inspect`, `shroot_maintain`, `shroot_remove` | Preparar y mantener el sistema Debian |
| Diagnóstico | `shroot_os_info`, `shroot_applications`, `shroot_query_files`, `shroot_export_tree` | Leer información del invitado sin arrancarlo |

- La API es C; no hay API Java/Kotlin oficial. Se puede enlazar por JNI o,
  como hace MagicDesk, invocar el ejecutable `shroot` incluido en el APK.
- El bundle se empaqueta con `libshroot.so` o `libshroot.a`, el ejecutable y
  ayudantes con nombre `.so` que son ejecutables, no bibliotecas para cargar
  en ART. `runtime.json` describe el bundle
  ([embedding.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/embedding.md#L35)).
- `libshroot` es solo gestión: no carga el adaptador de syscalls ni el
  supervisor en el proceso llamador. Cada lanzamiento sigue siendo un proceso
  separado.
- Compilación: CMake y Ninja, compilador C, cabeceras UAPI y de DRM. En Android,
  compilación cruzada con NDK, `ANDROID_ABI=arm64-v8a`, `ANDROID_PLATFORM=android-34`.
  SQLite, curl, Mbed TLS, lwIP y compresores se enlazan estáticamente en el
  bundle ([README.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/README.md#L234)).

## Inicio, parada y administración de un entorno

- **Instalar:** `shroot install debian:stable --name debian` importa una
  imagen OCI ARM64 desde Docker Hub; también admite rootfs local o por HTTPS
  con SHA-256.
- **Iniciar:** `shroot login NAME`, `shroot exec NAME -- COMANDO` o
  `shroot run NAME`. Cada llamada crea un árbol de procesos independiente.
- **Detener:** cerrar la entrada estándar o cancelar el trabajo; el guardian
  señaliza y espera al árbol exacto. `shroot_launches` y `shroot_stop`
  permiten listar y parar lanzamientos.
- **Servicios:** el modo de arranque con systemd, OpenRC o runit lo usa
  MagicDesk para iniciar servicios del invitado; Shroot soporta PID 1 invitado.
- **Copia y limpieza:** `backup`, `restore`, `prune`, `remove`; un entorno en
  uso no se puede eliminar.
- **Salida y error:** `struct shroot_result` devuelve código de salida, señal y
  error; la E/S del invitado se entrega por tuberías, PTY o descriptores
  aportados por la aplicación.

## Licencia y obligaciones de distribución

- Shroot se distribuye bajo **GNU GPLv3**; el enlace con `libshroot` no añade
  una excepción de licencia
  ([embedding.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/embedding.md#L53)).
- Si Poketlinux distribuye una APK con Shroot (binarios o código), la APK y su
  código original pasan a formar una obra combinada bajo GPLv3. Debe ofrecerse
  el código fuente correspondiente, incluidos cambios y scripts de
  compilación, a los destinatarios.
- El código original de Poketlinux es Apache 2.0; Apache 2.0 es compatible con
  GPLv3 en el sentido de que se puede incorporar a una obra GPLv3, pero la obra
  combinada distribuida se rige por GPLv3.
- No se hace análisis legal profesional. Antes de publicar una APK deben
  revisarse también las licencias de SQLite (dominio público), lwIP, curl,
  Mbed TLS, libarchive, zlib, Zstandard y liblzma que Shroot incluye.

## Rendimiento documentado y sobrecarga frente a PRoot

Shroot publica una comparación medida el 2026-10-26 en un nubia NX809J con
Android 16, kernel 6.12.23, Alpine 3.23.6 y páginas de 4 KiB
([tests/performance.md](https://github.com/mekhontsev/shroot/blob/c18a372060fcc5bfe87d530a9276cadf0a0688b5/tests/performance.md)).
Son datos de otro dispositivo: **DOCUMENTADO POR EL PROYECTO**, no son prueba
del HONOR X5c.

| Carga | chroot nativo | PRoot | Shroot |
| --- | ---: | ---: | ---: |
| 16.384 llamadas `stat` | 8,11 ms | 510,31 ms (62,9×) | 41,46 ms (5,1×) |
| 16.384 pares `open/close` | 18,32 ms | 877,82 ms (47,9×) | 133,61 ms (7,3×) |
| 16.384 ciclos crear/renombrar/borrar | 251,12 ms | 2.959,39 ms (11,8×) | 828,75 ms (3,3×) |
| 128 ciclos `fork/exec/wait` | 131,37 ms | 718,45 ms (5,5×) | 1.100,13 ms (8,4×) |
| Compilación con SQLite CLI | 37,87 s | 38,02 s (1,004×) | 39,74 s (1,049×) |

El propio proyecto advierte que estos microbenchmarks no predicen la latencia
de interfaz gráfica o entrada, y que Shroot sigue siendo más lento que chroot en
arranque de procesos y compilación. No hay mediciones en el HONOR X5c.

## Evaluación para Poketlinux

| Necesidad | Resultado con Shroot | Etiqueta |
| --- | --- | --- |
| 1. Debian 13 ARM64 con glibc | El soporte de Debian trixie está documentado y probado en Android por MagicDesk | DOCUMENTADO POR EL PROYECTO; PENDIENTE DE PRUEBA EN HONOR X5c |
| 2. Binarios ARM64 sin emulación | Carga directa de ELF ARM64 con el cargador glibc/musl del invitado | VERIFICADO EN CÓDIGO |
| 3. Integración con APK Kotlin | No hay API Kotlin oficial; se integra por CLI empaquetada o por JNI sobre `libshroot` | VERIFICADO EN CÓDIGO para libshroot/CLI; HIPÓTESIS para JNI en Poketlinux |
| 4. IPC Bionic/glibc | Sockets Unix enrutados, descriptores heredados (`owner_fds`), tuberías y PTY; sin cargar glibc en ART | VERIFICADO EN CÓDIGO |
| 5. Sistema de archivos independiente | Almacén de inodos SQLite con datos nativos, capas y copia al escribir, en almacenamiento privado de la app | VERIFICADO EN CÓDIGO |
| 6. Sesiones sin huérfanos | Guardian subreaper, árbol exacto, cancelación y espera; procesos en segundo plano pueden mantener viva la sesión | VERIFICADO EN CÓDIGO |
| 7. Integración futura con X11 | Conexiones X11 por rutas de socket y `Xauthority`; MagicDesk lo usa con su propio servidor X | VERIFICADO EN CÓDIGO (Shroot); DOCUMENTADO POR EL PROYECTO (MagicDesk); PENDIENTE DE PRUEBA EN HONOR X5c |
| 8. Acceso controlado a dispositivos gráficos | Shroot no media ni concede acceso a `/dev/mali0`; el acceso depende del UID y SELinux de la app | VERIFICADO EN CÓDIGO; PENDIENTE DE PRUEBA EN HONOR X5c |
| 9. Integración futura con PanVK-Kbase | Sin soporte Mali/Kbase propio; el adaptador DRM virtual es para KGSL/Adreno | VERIFICADO EN CÓDIGO; requiere diseño propio en H5 |
| 10. Sustituir Shroot por otro runtime | La separación por proceso y CLI/API permite una capa `runtime-core` con adaptadores | HIPÓTESIS de diseño |

## Diferencias de permisos entre ejecutores

| Ejecutor | UID / dominio | Qué implica |
| --- | --- | --- |
| APK normal (ejecutor User de Shroot) | UID de la aplicación (`untrusted_app*`), SELinux de app | Sandbox de Android completo; los ayudantes del APK se ejecutan desde `nativeLibraryDir`; no puede leer datos ni nodos de otros UID |
| UID `shell` (2000) | `shell`, `u:r:shell:s0` | Más acceso a nodos y depuración que una app normal; los resultados del Hito 0A son de este contexto y no se extrapolan a la APK |
| Shizuku con UID 2000 | Proceso `shell` iniciado por ADB | Mismo UID y dominio que `shell`; no es root ni da permisos de app |
| Root | UID 0 | Fuera del alcance y de las reglas de Poketlinux |

## Riesgos y limitaciones

- No es un sandbox: el código invitado de confianza conserva la autoridad del
  UID anfitrión; un binario hostil podría escapar de las restricciones lógicas.
- La cobertura publicada es Android 16 / kernel 6.12.23. Android 15 / kernel
  6.6.118 y las políticas de MagicOS 9 no están verificadas.
- El proyecto es joven (versión 1.2.0) y cambia con rapidez; cada actualización
  puede alterar el bundle y el formato del almacén.
- La licencia GPLv3 condiciona el modelo de distribución de la APK.
- No hay adaptador Mali/Kbase; PanVK exigiría acceso propio al nodo gráfico y a
  DMA-HEAP desde el UID de la app, algo no demostrado.
- El rendimiento en Cortex-A75/A55 y 4 GB de RAM compartida está sin medir.
- El cierre de procesos en segundo plano de MagicOS puede afectar sesiones
  largas; falta probar servicio en primer plano y recuperación.

## Preguntas pendientes y evidencia necesaria

1. Ejecutar `shroot --probe` en el HONOR X5c con UID 2000 y con UID de app.
2. Instalar y ejecutar Debian 13 ARM64 mínimo con `shroot exec` desde una APK
   sonda sin root.
3. Medir arranque, memoria residente, CPU y temperatura con el escritorio
   inactivo y activo.
4. Comprobar si una APK normal puede abrir `/dev/mali0` y `/dev/dri/card0` y
   asignar DMA-HEAP; no se asume que Shroot lo permita.
5. Probar sockets X11 y entrada táctil por IPC con el UID de la app.
6. Definir el modelo de licencia y distribución antes de publicar binarios.
