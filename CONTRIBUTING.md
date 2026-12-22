# Cómo contribuir a PocketLinux G81

Gracias por tu interés en PocketLinux G81. El proyecto está en su Hito 0:
todavía no existe aplicación Android ni runtime Linux. Las contribuciones
actuales se centran en documentación, investigación, estructura y herramientas
del repositorio.

## Principios de trabajo

- Escribe documentación en español técnico claro.
- Usa nombres de archivos y carpetas en inglés.
- No inventes información ni declares funciones implementadas cuando solo son
  objetivos.
- Distingue siempre entre **comprobado**, **dato de referencia**, **hipótesis**
  y **pendiente de prueba**.
- No añadas dependencias innecesarias.
- Mantén una arquitectura modular.
- No te comprometas prematuramente con soluciones gráficas no verificadas.
- No copies ni integres código de terceros sin revisar antes su licencia y
  dejar constancia en la documentación.

## Idioma y estilo

- Documentación, issues y descripciones de cambios: español técnico claro.
- Nombres de archivos, carpetas, ramas, etiquetas y código: inglés.
- Markdown legible: encabezados jerárquicos, párrafos cortos, listas y tablas
  cuando aporten claridad.
- Enlaces relativos para archivos del repositorio y URLs completas para
  recursos externos.
- Sigue las reglas de [.editorconfig](.editorconfig).

## Ramas

La rama `main` es la rama estable y está protegida.

| Tipo de cambio | Patrón de rama | Ejemplo |
| --- | --- | --- |
| Funcionalidad o hito | `feature/hN-descripcion` | `feature/h2-android-host` |
| Corrección | `fix/descripcion` | `fix/enlace-roto` |
| Documentación | `docs/descripcion` | `docs/perfil-dispositivo` |
| Investigación | `research/descripcion` | `research/panvk-g52` |
| Integración continua | `ci/descripcion` | `ci/check-markdown` |

Reglas:

- Crea cada rama a partir de `main` actualizada.
- Usa minúsculas y guiones en el nombre.
- Una rama debe resolver un objetivo concreto.
- No hagas merge a `main` sin autorización ni revisión.

## Commits

Se sigue el estilo de Conventional Commits, con el mensaje en español o en
inglés técnico claro y en modo imperativo.

Formato:

```text
<tipo>(<alcance opcional>): <descripción breve>

<cuerpo opcional>
```

Tipos permitidos:

| Tipo | Uso |
| --- | --- |
| `docs` | Documentación |
| `research` | Notas y avances de investigación |
| `ci` | Integración continua |
| `feat` | Funcionalidad nueva (solo si el hito lo permite) |
| `fix` | Corrección |
| `chore` | Tareas de mantenimiento |
| `refactor` | Reestructuración sin cambio de comportamiento |
| `test` | Pruebas |

Ejemplos:

```text
docs(device): describe el perfil pendiente de verificar del HONOR X5c
ci: añade comprobación de estructura y Markdown
research(panvk): recopila preguntas abiertas sobre Mali-G52 MC2
```

Un commit debe contener un único cambio lógico y explicar el motivo.

## Pull requests

Antes de abrir una pull request:

1. Actualiza tu rama con `main`.
2. Comprueba que el workflow `repository-check` pasa.
3. Completa la plantilla de pull request.
4. Indica el hito o issue relacionado.
5. Explica qué está comprobado, qué es hipótesis y qué falta por probar.

La pull request debe incluir:

- Resumen del cambio y su motivo.
- Lista de archivos afectados si el cambio no es evidente.
- Evidencia reproducibles cuando aplique (comandos, salida o enlaces).
- Riesgos, limitaciones y trabajo pendiente.

## Revisión de cambios

- Todo cambio requiere revisión antes de llegar a `main`.
- Quien revisa comprueba la exactitud técnica, la honestidad de las
  afirmaciones, el idioma y las convenciones del repositorio.
- Un cambio debe resolverse con un mínimo de una aprobación.
- Las discusiones técnicas se documentan en la pull request o en un ADR en
  [docs/DECISIONS.md](docs/DECISIONS.md) cuando afecten a la arquitectura.
- No se hace merge sin autorización expresa.

## Issues

Usa las plantillas disponibles:

- [Informe de error](.github/ISSUE_TEMPLATE/bug_report.md)
- [Solicitud de característica](.github/ISSUE_TEMPLATE/feature_request.md)
- [Investigación técnica](.github/ISSUE_TEMPLATE/technical_research.md)

Antes de abrir un issue, busca si ya existe uno similar. Para problemas de
seguridad, sigue [SECURITY.md](SECURITY.md) y no publiques detalles
sensibles.

## Licencia de las contribuciones

Al contribuir, aceptas que tus aportaciones se publiquen bajo la licencia
Apache License 2.0 del proyecto (ver [LICENSE](LICENSE)). El proyecto no
incluye actualmente un acuerdo de licencia de contribuyente (CLA).

No envíes código de terceros sin antes confirmar que su licencia es compatible
y dejar constancia de la autoría y la licencia.

## Comportamiento

Todas las personas que participan en el proyecto deben respetar el
[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
