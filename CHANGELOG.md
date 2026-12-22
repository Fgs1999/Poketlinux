# Registro de cambios

Todos los cambios relevantes del proyecto se documentan en este archivo.

El formato sigue las recomendaciones de
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa
versionado semántico cuando existan versiones publicadas. En el Hito 0 no hay
código ejecutable ni versiones publicadas.

## [Sin publicar]

### Añadido

- Estructura documental inicial en `docs/` y `research/`.
- Plantillas de issue y de pull request en `.github/`.
- Workflow de integración continua `repository-check.yml`.
- `docs/DEVICE_AUDIT.md` y `docs/DEVICE_AUDIT_RESULTS.md`: auditoría de solo
  lectura del HONOR X5c (Hito 0A).
- `docs/SHROOT_AUDIT.md`: auditoría de código de Shroot 1.2.0 (Hito 0B).
- `docs/MAGICDESK_AUDIT.md`: análisis de la integración de Shroot en MagicDesk
  2.5.0 y componentes reutilizables (Hito 0B).
- Proyecto Android `Poketlinux Probe`: primera APK sonda de diagnóstico
  (Hito 0C / H1a), con diagnósticos de dispositivo, gráficos, nodos gráficos,
  identidad de proceso y comparación con Shizuku.
- Workflow `android-build.yml` para compilar la APK ARM64 y publicar el
  artefacto.

### Cambiado

- `docs/DEVICE_PROFILE.md` y `docs/DECISIONS.md`: resultados del Hito 0A.
- `docs/LINUX_RUNTIME.md`: comparación Shroot/PRoot y dictamen del Hito 0B.
- `docs/ARCHITECTURE.md`: hallazgos del Hito 0B con impacto arquitectónico.
- `docs/DECISIONS.md`: ADR-0010 a ADR-0012 e incógnitas Q-021 a Q-035.

## [0.1.0] - 2026-12-22

Primer hito documental: Hito 0, inicialización del repositorio. No incluye
aplicación Android, runtime Linux ni funciones experimentales.

### Añadido

- `README.md`: presentación, visión, objetivos, características previstas,
  dispositivo objetivo, estado actual, hoja de ruta y licencia.
- `LICENSE`: Apache License 2.0 para el código original del proyecto.
- `.gitignore`: reglas para Android Studio, Kotlin, Gradle, compilaciones y
  archivos temporales.
- `.editorconfig`: convenciones básicas de edición.
- `CONTRIBUTING.md`: normas de contribución, ramas, commits y revisión.
- `SECURITY.md`: procedimiento para informar vulnerabilidades.
- `CODE_OF_CONDUCT.md`: normas de colaboración.
- `CHANGELOG.md`: este registro.
- `docs/VISION.md`: visión, principios y no objetivos.
- `docs/ARCHITECTURE.md`: arquitectura objetivo y frontera IPC.
- `docs/ROADMAP.md`: hitos H0 a H7 y criterios de salida.
- `docs/DEVICE_PROFILE.md`: perfil del HONOR X5c y verificación pendiente.
- `docs/GRAPHICS.md`: renderizado por software y PanVK experimental.
- `docs/LINUX_RUNTIME.md`: Debian 13 Trixie, Shroot y PRoot.
- `docs/AUDIO.md`: PipeWire y futuro puente de audio hacia Android.
- `docs/ANDROID_INTEGRATION.md`: aplicación anfitriona y separación
  Bionic/glibc.
- `docs/DECISIONS.md`: registro de decisiones de arquitectura.
- `research/PANVK.md`: preguntas y plan de evaluación de PanVK.
- `research/SHROOT.md`: preguntas y plan de evaluación de Shroot.
- `research/PROOT.md`: preguntas y plan de evaluación de PRoot.
- `research/REFERENCES.md`: referencias externas y advertencia sobre resultados
  en otros dispositivos.
- Plantillas `.github/ISSUE_TEMPLATE/bug_report.md`,
  `feature_request.md` y `technical_research.md`.
- `.github/PULL_REQUEST_TEMPLATE.md` y
  `.github/workflows/repository-check.yml`.

### Notas

- No se ha copiado ni integrado código de terceros.
- No se crea `NOTICE` porque no hay material de terceros incorporado.
- Las referencias externas se incluyen solo con fines de investigación.
