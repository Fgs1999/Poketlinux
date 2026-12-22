# Hoja de ruta

La hoja de ruta es una guía de trabajo, no un compromiso de fechas. Cada hito
tiene un objetivo, entregables y criterios de salida. Un hito solo se marca
como completado cuando sus criterios se cumplen con evidencia.

## Resumen

| Hito | Nombre | Estado |
| --- | --- | --- |
| H0 | Inicialización del repositorio | En revisión |
| H1 | Investigación y validación en el HONOR X5c | Planificado |
| H2 | Aplicación anfitriona Android mínima | Planificado |
| H3 | Runtime Linux e IPC | Planificado |
| H4 | Escritorio XFCE Hybrid y entrada | Planificado |
| H5 | Gráficos: software y experimento PanVK | Planificado |
| H6 | Audio con PipeWire | Planificado |
| H7 | Estabilización y primera versión | Planificado |

## H0 — Inicialización del repositorio

**Estado:** en revisión.

**Objetivo:** crear una base documental, organizativa y de integración
continua antes de escribir código de aplicación.

**Entregables:**

- Archivos principales: `README.md`, `LICENSE`, `.gitignore`,
  `.editorconfig`, `CONTRIBUTING.md`, `SECURITY.md`,
  `CODE_OF_CONDUCT.md` y `CHANGELOG.md`.
- Documentación en `docs/` y notas de investigación en `research/`.
- Plantillas de issue y de pull request.
- Workflow `repository-check.yml` que valida archivos, estructura, Markdown e
  integridad básica.

**Criterios de salida:**

- Todos los archivos de la estructura existen y el workflow pasa.
- La documentación distingue lo comprobado, las hipótesis y lo pendiente de
  prueba.
- No se incluye aplicación Android ni runtime Linux.
- La pull request del hito recibe revisión y no se hace merge sin autorización.

## H1 — Investigación y validación en el HONOR X5c

**Estado:** planificado.

**Objetivo:** convertir los datos de referencia del dispositivo y las
hipótesis de runtime en evidencia reproducible.

**Líneas de trabajo:**

1. Verificar el perfil real del dispositivo: CPU, GPU, kernel, memoria,
   almacenamiento, ABI y propiedades relevantes.
2. Estimar la disponibilidad y el comportamiento de Shroot en Android 15 /
   MagicOS 9 usando solo procedimientos permitidos sin root.
3. Estimar la viabilidad de PRoot como alternativa.
4. Probar el arranque de Debian 13 Trixie ARM64 en un entorno controlado.
5. Medir el uso de memoria y el rendimiento básico.
6. Documentar los resultados y cerrar las preguntas abiertas de
   [LINUX_RUNTIME.md](LINUX_RUNTIME.md) y [DEVICE_PROFILE.md](DEVICE_PROFILE.md).

**Criterios de salida:**

- Informe de resultados con comandos y observaciones, etiquetado con el estado
  de evidencia.
- Decisión documentada en [DECISIONS.md](DECISIONS.md) sobre el runtime
  candidato.
- Lista explícita de lo que no funciona o no se pudo probar.

**Nota:** la mera existencia de un proyecto o de resultados en otros
dispositivos no cumple este hito. Se requiere evidencia sobre el HONOR X5c.

## H2 — Aplicación anfitriona Android mínima

**Estado:** planificado.

**Objetivo:** crear la aplicación Android nativa mínima que sirva de anfitrión
del runtime, todavía sin escritorio completo.

**Entregables previstos:**

- Proyecto Android nativo con estructura modular.
- Pantalla inicial de configuración y diagnóstico.
- Gestión básica del ciclo de vida y del almacenamiento de la imagen del
  sistema.
- Esqueleto de la frontera IPC.
- Registro de diagnósticos visible para la persona usuaria.

**Criterios de salida:**

- La aplicación compila, se instala y arranca en el HONOR X5c sin root.
- Las acciones básicas de almacenamiento funcionan y están documentadas.
- Las pruebas en el dispositivo se registran sin declarar funciones aún no
  implementadas.

## H3 — Runtime Linux e IPC

**Estado:** planificado.

**Objetivo:** integrar el runtime seleccionado en H1 con Debian 13 Trixie
ARM64 y una primera comunicación IPC entre Android y Linux.

**Entregables previstos:**

- Gestión de la imagen Debian: preparación, arranque y parada.
- Proceso Linux ejecutando comandos básicos de Debian.
- Contrato IPC inicial documentado y versionado.
- Diagnóstico de errores y registro de eventos.

**Criterios de salida:**

- Debian 13 Trixie ARM64 arranca desde la aplicación en el HONOR X5c.
- La comunicación IPC básica funciona de forma reproducible.
- El consumo de memoria y el tiempo de arranque están medidos.

## H4 — Escritorio XFCE Hybrid y entrada

**Estado:** planificado.

**Objetivo:** mostrar XFCE Hybrid en la aplicación anfitriona con Thunar y
XFCE Terminal como únicas aplicaciones iniciales.

**Entregables previstos:**

- Presentación de la superficie del escritorio Linux en Android.
- Entrada táctil básica y modo PC con teclado y ratón o panel táctil.
- Lanzamiento de Thunar y XFCE Terminal.
- Ajustes mínimos de escala y visibilidad.

**Criterios de salida:**

- El escritorio es usable en el HONOR X5c con pantalla táctil.
- El modo PC funciona con el método de entrada que se documente.
- Thunar y XFCE Terminal abren y responden.
- La estabilidad y el consumo se documentan.

## H5 — Gráficos: software y experimento PanVK

**Estado:** planificado.

**Objetivo:** consolidar el renderizado por software como alternativa de
compatibilidad y evaluar PanVK como aceleración Vulkan experimental.

**Entregables previstos:**

- Base de renderizado por software medida en el HONOR X5c.
- Revisión de referencias PanVK y selección razonada de la línea a probar.
- Experimento aislado y reproducible con PanVK, si las condiciones del
  dispositivo lo permiten.
- Informe con resultados positivos, negativos o bloqueantes.

**Criterios de salida:**

- El renderizado por software funciona de forma usable.
- Existe una conclusión documentada sobre PanVK en el HONOR X5c.
- La alternativa por software sigue disponible si PanVK falla.

## H6 — Audio con PipeWire

**Estado:** planificado.

**Objetivo:** investigar PipeWire dentro del runtime y un futuro puente de
audio hacia Android.

**Entregables previstos:**

- PipeWire funcionando dentro de Debian, si es viable.
- Prueba de reproducción de audio mediante un puente IPC hacia Android.
- Medición de latencia y estabilidad básicas.
- Documento de limitaciones y decisiones.

**Criterios de salida:**

- Existe una prueba reproducible de audio o una conclusión documentada de
  inviabilidad.
- La reproducción no interfiere de forma grave con el audio de Android.

## H7 — Estabilización y primera versión

**Estado:** planificado.

**Objetivo:** consolidar lo validado en una primera versión documentada.

**Entregables previstos:**

- Corrección de errores conocidos y mejora de diagnósticos.
- Guía de instalación y uso basada en pruebas reales.
- Registro de cambios con versiones.
- Revisión de licencias de todo componente distribuido.

**Criterios de salida:**

- La versión cumple los criterios que se definan al inicio de H7.
- No quedan afirmaciones sin evidencia en la documentación.
- Las licencias de terceros distribuidas están revisadas y documentadas.
