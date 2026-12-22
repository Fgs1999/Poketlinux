# Registro de decisiones de arquitectura

Este documento registra decisiones relevantes del proyecto. Cada decisión
tiene un identificador, un estado, un contexto, la decisión tomada y sus
consecuencias.

Estados posibles:

- **Propuesta:** en discusión.
- **Aceptada:** vigente.
- **Sustituida:** reemplazada por otra decisión.
- **Rechazada:** descartada.

## ADR-0001 — Licencia Apache 2.0 para el código original

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el proyecto necesita una licencia abierta para su código
original, incluyendo futura aplicación Android, scripts y documentación.

**Decisión:** publicar el código original bajo Apache License 2.0.

**Consecuencias:**

- Incluye una concesión explícita de patentes.
- Es permisiva y compatible con GPLv3, lo que facilita la convivencia con
  proyectos del ecosistema Linux bajo esa licencia.
- Las dependencias y proyectos externos conservan sus propias licencias.
- Antes de distribuir componentes de terceros se revisarán sus obligaciones.

## ADR-0002 — Documentación en español y nombres en inglés

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el proyecto está dirigido a una comunidad hispanohablante, pero
las herramientas, los repositorios y el código suelen usar inglés.

**Decisión:** toda la documentación se escribe en español técnico claro; los
nombres de archivos, carpetas, ramas, etiquetas y código usan inglés.

**Consecuencias:**

- Se facilita la lectura a personas hispanohablantes.
- La estructura del repositorio sigue convenciones habituales.
- Las traducciones futuras podrán añadirse sin renombrar archivos.

## ADR-0003 — Flujo de ramas y estilo de commits

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** el repositorio parte de un único `README.md` y se desarrollará
por hitos progresivos.

**Decisión:** usar `main` como rama estable protegida, ramas descriptivas por
tipo y hito (`feature/hN-descripcion`, `fix/`, `docs/`, `research/`, `ci/`) y
commits con estilo Conventional Commits. Los cambios llegan a `main` solo
mediante revisión y autorización.

**Consecuencias:**

- El historial es legible y trazable por hito.
- Ningún cambio se integra sin revisión.
- Las ramas del Hito 0 deben documentar su alcance en la pull request.

## ADR-0004 — Debian 13 Trixie ARM64 como sistema base

- **Fecha:** 2026-12-22
- **Estado:** Aceptada como objetivo, sujeta a validación en H1

**Contexto:** el runtime necesita una distribución Linux ARM64 con espacio de
usuario glibc y herramientas de escritorio ligeras.

**Decisión:** fijar Debian 13 Trixie ARM64 como sistema base objetivo.

**Consecuencias:**

- Las pruebas de H1 usarán esa distribución.
- Cada paquete Debian conservará su propia licencia.
- La viabilidad de arranque en el HONOR X5c está pendiente de prueba.
- La forma de obtener, almacenar y actualizar la imagen está pendiente.

## ADR-0005 — Shroot como candidato principal y PRoot como alternativa

- **Fecha:** 2026-12-22
- **Estado:** Aceptada como estrategia de investigación

**Contexto:** se necesita un runtime Linux ARM64 sin root y sin emulación x86.

**Decisión:** investigar Shroot como candidato principal y PRoot como
alternativa, sin adoptar ninguno de forma definitiva antes de las pruebas en
el HONOR X5c.

**Consecuencias:**

- Ningún código de Shroot o PRoot se copia o integra en H0.
- Las obligaciones de sus licencias se revisarán antes de cualquier
  distribución conjunta.
- La decisión final del runtime se registrará como nueva ADR tras H1.
- Los resultados en otros dispositivos no se consideran prueba.

## ADR-0006 — Renderizado por software como base y PanVK como experimento

- **Fecha:** 2026-12-22
- **Estado:** Aceptada; elección final aplazada hasta H1/H5

**Contexto:** PanVK para Mali-G52 MC2 es experimental y no está verificado en
el HONOR X5c. El proyecto necesita una ruta de compatibilidad.

**Decisión:** tratar el renderizado por software como alternativa de
compatibilidad y PanVK como línea de investigación aislada. No elegir un
servidor gráfico ni un fork de PanVK en H0.

**Consecuencias:**

- El escritorio debe poder funcionar sin PanVK.
- Cualquier mejora gráfica experimental debe ser opcional y reversible.
- Los resultados negativos de PanVK se documentarán sin ocultarlos.
- Se evita comprometerse con soluciones gráficas no verificadas.

## ADR-0007 — Sin archivo NOTICE en el Hito 0

- **Fecha:** 2026-12-22
- **Estado:** Aceptada

**Contexto:** la Apache License 2.0 permite un archivo `NOTICE` para avisos de
atribución de material de terceros. En el Hito 0 no se ha incorporado código,
documentación ni recursos de terceros.

**Decisión:** no crear `NOTICE` todavía. Las referencias externas se citan
solo como enlaces en `research/REFERENCES.md`.

**Consecuencias:**

- No hay obligaciones de atribución de terceros en este hito.
- Si en el futuro se incorpora material que requiera aviso, se añadirá
  `NOTICE` y se actualizarán las licencias y el registro de cambios.

## ADR-0008 — Frontera IPC entre Bionic y glibc

- **Fecha:** 2026-12-22
- **Estado:** Aceptada; mecanismo pendiente

**Contexto:** Android usa Bionic y Debian usa glibc. Mezclar bibliotecas o
cargar binarios Linux en el proceso Android es inviable e inseguro.

**Decisión:** separar ambos entornos en procesos distintos y comunicarlos solo
mediante una frontera IPC con contrato explícito. El mecanismo concreto
(sockets Unix, tuberías, memoria compartida u otros) se decidirá en H2 con
pruebas.

**Consecuencias:**

- No se enlazan bibliotecas entre entornos.
- El contrato IPC debe documentarse y versionarse.
- Las pruebas deben medir latencia y consumo del transporte elegido.
