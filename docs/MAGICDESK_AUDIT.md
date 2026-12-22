# Auditoría de MagicDesk (Hito 0B)

## Ficha de la auditoría

| Campo | Valor |
| --- | --- |
| Repositorio auditado | <https://github.com/mekhontsev/magicdesk> |
| Commit auditado | `0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7` (MagicDesk 2.5.0) |
| Fecha de la revisión | 2026-12-22 |
| Método | Lectura de código, Gradle, documentación y pruebas del repositorio clonado |
| Pruebas en el HONOR X5c | Ninguna. No se compiló ni instaló MagicDesk |
| Licencia | GPL-3.0-only; conserva avisos MIT anteriores en `LICENSES/MIT-MagicDesk.txt` ([licensing.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/licensing.md#L1)) |
| Requisitos | Android 14 (API 34) o superior; ARM64; Shroot requiere kernel Linux 5.15 o superior ([docs/shroot.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/shroot.md#L15)) |
| Relación con Shroot | Submódulo Git `native/shroot` en `.gitmodules`; se compila y empaqueta como ayudantes del APK |

Etiquetas de evidencia usadas:

- **VERIFICADO EN CÓDIGO:** comprobado en archivos y líneas del repositorio.
- **DOCUMENTADO POR EL PROYECTO:** afirmación de la documentación oficial.
- **EXPERIMENTAL:** función descrita como no completa o no cualificada.
- **HIPÓTESIS:** inferencia de Poketlinux sin prueba propia.
- **PENDIENTE DE PRUEBA EN HONOR X5c:** requiere ejecución en la unidad.

## Resumen ejecutivo

MagicDesk es una aplicación Android de escritorio y contenedor Linux que usa
Shroot para ejecutar distribuciones ARM64. Es una referencia técnica madura en
cuatro áreas útiles para Poketlinux:

1. Cómo empaquetar y ejecutar los ayudantes nativos de Shroot dentro de una APK
   sin cargarlos en ART.
2. Cómo lanzar procesos Linux, gestionar su ciclo de vida y detenerlos.
3. Cómo conectar el invitado con Android mediante sockets enrutados,
   descriptores y autorización por lanzamiento.
4. Cómo presentar X11/Wayland, audio y archivos de Android.

No conviene copiar MagicDesk como base: es una aplicación GPL-3.0-only de gran
tamaño (más de mil clases Android y varios módulos nativos) con funciones de
escritorio gestionado, automatización y servicios privilegiados que Poketlinux
no necesita. La estrategia recomendada es reutilizar **patrones y unos pocos
módulos concretos** con revisión de licencia, no la aplicación completa.

## Integración de Shroot en el APK

### Compilación y empaquetado

- MagicDesk incluye Shroot como submódulo `native/shroot`
  ([.gitmodules](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/.gitmodules)).
- Gradle invoca CMake sobre `native/shroot` con el NDK y compila los objetivos
  `shroot-cli`, `bootstrap`, `supervisor`, `run`, `service`, `image` y `curl`
  ([gradle/native-helpers.gradle](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/gradle/native-helpers.gradle#L186)).
- Los ejecutables se renombran a `libshroot_guest_*.so` y `libshroot_cli.so`, y
  se empaquetan en `jniLibs` con `useLegacyPackaging = true` para que Android
  extraiga archivos ejecutables en `nativeLibraryDir`
  ([app/build.gradle](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/build.gradle#L99)).
- También se empaqueta `libmagicdesk_command_client.so` como
  `commands/magicdesk` dentro del bundle
  ([GuestRuntimeArtifacts.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestRuntimeArtifacts.java#L23)).
- Los ayudantes se tratan como inmutables: se verifica su hash SHA-256 y los
  del UID de app se ejecutan directamente desde el APK; los UID 0 y 2000 los
  copian a un almacén privado con permisos `r-x------`
  ([GuestRuntimeMain.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestRuntimeMain.java#L8),
  [GuestRuntimeArtifacts.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestRuntimeArtifacts.java#L44)).
- La aplicación anfitriona está escrita en **Java**, no en Kotlin. Usa el
  ejecutable `shroot` como proceso hijo; no hay JNI que cargue `libshroot` en
  ART. El mismo patrón es válido para una APK Kotlin.
- Compilación de MagicDesk: `compileSdk = 37`, `minSdk = 34`, `targetSdk = 37`,
  NDK `27.3.13750724`, solo `arm64-v8a`
  ([app/build.gradle](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/build.gradle#L68)).

### Identidades de ejecución

| Consola | Identidad | Almacén de Linux |
| --- | --- | --- |
| User | UID de la app MagicDesk, sin Shizuku ni root | `~/linux` en datos privados de la app |
| Shell | Servicio autorizado, normalmente UID 2000 | `/data/local/tmp/magicdesk/linux` para UID 2000 |

- `GuestLaunchPlan.requireIdentity` acepta UID 2000, UID 0 o UID de aplicación
  en el rango 10000–19999 de Android
  ([GuestLaunchPlan.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestLaunchPlan.java#L70)).
- La documentación de límites de privilegio indica que Shroot no cambia la
  identidad del host ni eleva el renderizador; los usuarios invitados solo
  afectan a permisos lógicos
  ([privilege-modes.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/privilege-modes.md#L25)).

## Inicialización, lanzamiento y ciclo de vida

- `GuestLaunchPlan` construye los argumentos del CLI: `shroot login/exec STORE`,
  `--cwd`, `--home`, `--env`, `--user`, opciones de red y comando absoluto
  ([GuestLaunchPlan.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestLaunchPlan.java#L10)).
- `GuestSessionOptions` permite lanzar el programa como usuario elegido o
  arrancar antes systemd/OpenRC/runit como PID 1 invitado y luego ejecutar el
  programa
  ([GuestSessionOptions.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestSessionOptions.java)).
- `GuestRuntimeMain` prepara el bundle, la biblioteca y el directorio de
  comandos antes de lanzar el invitado
  ([GuestRuntimeMain.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestRuntimeMain.java#L13)).
- `GuestTmux` mantiene sesiones de terminal persistentes en el invitado y
  permite adjuntarse desde otra ventana; no crea un daemon en el host
  ([GuestTmux.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestTmux.java)).
- La consola ofrece `magicdesk linux launches NAME` y
  `magicdesk linux stop NAME ID` para listar y cancelar lanzamientos sin borrar
  el entorno ([docs/shroot.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/shroot.md#L231)).
- Las ventanas que se cierran pueden conservar la sesión X11 o tmux; la
  finalización ordenada usa la acción de cierre de la sesión o el servicio en
  primer plano. La documentación advierte que las políticas de batería y
  procesos de Android siguen aplicando y que el ajuste de límite de procesos
  puede afectar a cargas grandes
  ([linux-applications.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/linux-applications.md#L12)).

## Gestión de errores y cierre

- Las operaciones usan objetos de recursos que liberan sockets, sockets de
  servicio y procesos al cerrar; por ejemplo, `LinuxAudio.close` cierra el
  endpoint nativo y el Binder al fallar o terminar
  ([LinuxAudio.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/LinuxAudio.java#L130)).
- Las conexiones tienen tiempos de espera acotados (por ejemplo, 30 s para
  enlazar audio y 15 s para consultar tmux) y registran diagnósticos.
- El código de mando de MagicDesk conserva el descriptor de propietario del
  lanzamiento hasta que termina todo el árbol invitado
  ([native/command-client/README.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/native/command-client/README.md)).
- MagicDesk no recupera automáticamente un invitado matado por Android más allá
  de detectar el cierre del socket o servicio; Poketlinux deberá definir su
  propia política de recuperación.

## Integración gráfica y presentación de ventanas

MagicDesk separa tres capas:

| Módulo | Función | Licencia y origen |
| --- | --- | --- |
| `x11-runtime` | Servidor X11 embebido, conexión Binder autenticada, entrada y adaptadores de contenido | GPLv3; motor nativo de `magicdesk-x11`, fork de Termux:X11 |
| `wayland-runtime` | Compositor Wayland embebido con soporte de clientes y DMA-BUF | GPLv3; código propio de MagicDesk |
| `hosted-runtime` | Transporte de búferes, escenas y presentación en superficies Android | GPLv3; código propio |

- El servidor X11 se inicia con el UID de la app, nunca con root; los clientes
  invitados pueden usar otro ejecutor autorizado
  ([docs/x11.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/x11.md#L9)).
- Los clientes Shroot reciben conexiones X11 por rutas de socket enrutadas y un
  archivo `Xauthority` privado; no se expone el directorio privado del servidor
  ([docs/x11.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/x11.md#L15)).
- La presentación final en ventanas Android usa tareas y superficies de Android,
  con adaptadores de Framework en la app principal.
- **Gráficos con GPU:** MagicDesk ofrece renderizado por software de la
  distribución y, de forma opcional, Venus (Mesa) usando el Vulkan del sistema
  Android para sesiones X11. La documentación dice que **Mali no está probado**
  y que la cobertura es Adreno 840
  ([docs/graphics.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/graphics.md#L36)).
  No contiene PanVK ni usa `/dev/mali0`.

## Entrada táctil y periféricos

- La entrada táctil, teclado y ratón se capturan en Android y se entregan a la
  ventana o sesión; el teclado y el ratón forman parte de la capa de
  presentación y de los adaptadores de Framework, no de Shroot.
- Los mandos se exponen como un socket privado por lanzamiento gráfico; el
  invitado lo consume por el contrato `--gamepad-endpoint`
  ([LinuxGamepads.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/LinuxGamepads.java#L24)).
- Existe un puente `uinput` nativo (`native/magicdesk_uinput_bridge.c`) para
  inyectar eventos de entrada virtuales.

## Almacenamiento e intercambio de archivos

- El invitado vive en el almacenamiento privado de la app; las carpetas de
  Android se conceden por el selector de documentos y se publican en el
  invitado, sin asumir acceso directo al almacenamiento compartido.
- MagicDesk exporta e importa copias `.tar.zst` con metadatos de inodos y puede
  generar una APK cápsula independiente que incluye el bundle de Shroot y una
  terminal, con un almacén privado bajo su propio UID
  ([docs/linux-applications.md](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/docs/linux-applications.md#L1)).
- El intercambio de archivos en ejecución usa un ayudante dentro del invitado y
  sockets autenticados por lanzamiento; el invitado no recibe acceso a rutas del
  almacén del host.

## Audio

- `LinuxAudio` es una capacidad propiedad de cada lanzamiento. Al cerrar, los
  endpoints se liberan
  ([LinuxAudio.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/LinuxAudio.java)).
- El servicio Android `LinuxAudioService` (tipo `mediaPlayback`) atiende las
  conexiones de PipeWire y PulseAudio del invitado a través de sockets
  enrutados
  ([AndroidManifest.xml](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/AndroidManifest.xml#L567)).
- El invitado recibe variables `PIPEWIRE_REMOTE`, `PULSE_SERVER` y sockets
  dedicados; para el ejecutor User se enrutan direcciones abstractas, y para
  PRoot o nativo se usan rutas de archivo
  ([LinuxAudioEnvironment.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/LinuxAudioEnvironment.java#L10)).
- `audio-runtime` incluye el código nativo de captura/reproducción y una
  configuración de PipeWire. Poketlinux no debe asumir que ese puente funcione
  en el HONOR X5c sin prueba.

## Comunicación Android/Linux

- **Conexiones de aplicaciones:** cada lanzamiento recibe rutas de socket
  explícitas que Shroot traduce a conexiones autenticadas del lado Android; por
  ejemplo, `--socket-resource-path` para X11 y `--socket-path` para Wayland
  ([GuestGraphicalConnection.java](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/app/src/main/java/io/github/mekhontsev/magicdesk/GuestGraphicalConnection.java#L54)).
- **Comandos de automatización:** el cliente nativo añade al invitado
  `--owner-fd`, `--bind-ro-create DIRECTORIO /run/magicdesk`, `--path-prefix` y
  variables de entorno, y luego ejecuta `execv` sobre `shroot`. El supervisor
  conserva el descriptor de propietario hasta que muere el árbol
  ([native/command-client/shroot.c](https://github.com/mekhontsev/magicdesk/blob/0493f6dfca9e5e3b22eabcf88eedd8e6a35b59a7/native/command-client/shroot.c#L69)).
- **Datos y archivos:** los helpers se montan solo en lectura y las operaciones
  se autorizan con un token de un solo uso por lanzamiento.
- No hay daemon residente de Shroot: cada lanzamiento es independiente y
  MagicDesk añade los servicios Android que necesite (audio, automatización,
  sesiones gráficas).

## Componentes reutilizables frente a componentes propios de MagicDesk

| Componente | Reutilizable como referencia o código | Observaciones |
| --- | --- | --- |
| Patrón de compilación NDK de Shroot en Gradle | Sí, cómo referencia | `gradle/native-helpers.gradle` líneas 186–231; adaptar a Kotlin/Gradle de Poketlinux |
| Empaquetado seguro de ayudantes del APK | Sí, con revisión de licencia | `GuestRuntimeArtifacts.java`: hash SHA-256, permiso `r-x------`, ejecución desde el APK |
| Construcción de argumentos de lanzamiento | Sí, como referencia | `GuestLaunchPlan.java`: usuario, directorio, entorno, red, comando |
| Contrato de conexión X11/Wayland por sockets enrutados | Sí, como referencia | `GuestGraphicalConnection.java`; X11 requiere `Xauthority` |
| Patrón de puente PipeWire/PulseAudio | Sí, como referencia; código GPLv3 | `LinuxAudio*` y `audio-runtime`; requiere revisión de licencia |
| Cliente y protocolo de comandos con `owner-fd` | Parcial: solo la idea de autorización por lanzamiento | `native/command-client`; no es necesario para el primer hito de Poketlinux |
| Servidor X11 y compositor Wayland | No para H3; posible base en H4 | Gran tamaño y GPLv3; evaluar en H4 |
| Escritorio gestionado, automatización MCP, ventanas múltiples, cápsulas | No | Propios de MagicDesk y fuera del alcance de Poketlinux |

No se ha copiado código de MagicDesk en este hito. Cualquier reutilización
futura debe conservar avisos de autoría, cumplir GPLv3 y revisar los avisos de
`THIRD_PARTY_NOTICES.md` y `LICENSES/`.

## Riesgos y limitaciones para Poketlinux

- Dependencia fuerte de la versión de Shroot y de Android 14+/API 34; el APK de
  Poketlinux deberá fijar una revisión concreta.
- MagicDesk incluye rutas privilegiadas (Shell/Shizuku) que Poketlinux no debe
  presentar como requisito.
- La integración gráfica de MagicDesk está probada en Adreno y Android 16; Mali
  y Android 15 no están cualificados.
- El código es GPLv3; mezclar código de MagicDesk en el módulo Apache 2.0 de
  Poketlinux cambia la licencia de la obra combinada distribuida.
- La terminación de procesos en segundo plano depende de Android y de la
  política del fabricante; MagicDesk no la resuelve por completo.

## Preguntas pendientes

1. ¿Basta el ejecutor User (UID de app) para Debian + XFCE en el HONOR X5c o
   se necesita Shizuku? **PENDIENTE DE PRUEBA EN HONOR X5c.**
2. ¿El patrón de sockets enrutados de Shroot funciona con el servidor X11
   propio de Poketlinux en Android 15 / MagicOS 9? **PENDIENTE DE PRUEBA.**
3. ¿Es viable usar código GPLv3 de MagicDesk en H4 o conviene implementar una
   presentación mínima propia desde el principio?
4. ¿Qué módulos de presentación mínimos necesita Poketlinux frente a la
   superficie gráfica de Android?
5. ¿Se puede obtener audio de PipeWire sin copiar `audio-runtime` completo?
