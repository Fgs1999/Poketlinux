# Shroot — línea de investigación

## Ficha

| Campo | Valor |
| --- | --- |
| Repositorio de referencia | <https://github.com/mekhontsev/shroot> |
| Tipo | Runtime Linux nativo ARM64 para Android y Linux, según la descripción pública del repositorio |
| Rol previsto | Candidato principal de runtime, sin adoptar todavía |
| Licencia declarada | GPL-3.0 según metadatos de GitHub consultados el 2026-12-22, sin auditar |
| Estado en el repositorio | Referencia externa. No se ha copiado, integrado ni auditado código. |
| Pruebas en el HONOR X5c | Ninguna en el Hito 0 |

## Contexto

El proyecto busca un runtime Linux ARM64 sin root y sin emulación x86. Shroot
se incluye como candidato principal porque su descripción pública apunta a un
runtime Linux nativo ARM64 para Android y Linux, y el proyecto relacionado
MagicDesk describe el uso de Linux con Shroot sin root. Estas afirmaciones
proceden de la documentación pública de esos proyectos y no han sido
verificadas en el HONOR X5c.

MagicDesk se cita como referencia complementaria de entorno de escritorio en
Android en [REFERENCES.md](REFERENCES.md).

## Qué se debe estudiar

El diseño interno de Shroot, sus requisitos y sus límites no se documentan
aquí como hechos porque no se han auditado. La investigación en H1 debe
responder:

- ¿Qué mecanismos usa para ofrecer un sistema de archivos y un entorno Linux
  sin root?
- ¿Qué capacidades del kernel necesita (por ejemplo, espacios de nombres,
  `ptrace` u otras) y están disponibles en el kernel 6.6.118 del HONOR X5c?
- ¿Cómo se comporta con Android 15 / MagicOS 9 y SELinux?
- ¿Cómo se integra con una aplicación anfitriona Android nativa?
- ¿Cómo expone la ejecución de procesos, la entrada y la salida?
- ¿Qué rendimiento y consumo de memoria tiene frente a PRoot?
- ¿Cómo se construye y qué binarios o bibliotecas requiere?
- ¿Qué obligaciones impone la GPL-3.0 si se distribuye junto con la app?
- ¿Cómo se actualiza y qué estabilidad ofrece el proyecto?

## Plan de evaluación (H1)

1. Leer la documentación oficial del repositorio y anotar requisitos.
2. Revisar la licencia y las condiciones de uso.
3. Preparar un experimento mínimo en el HONOR X5c sin root.
4. Intentar ejecutar comandos básicos de Debian 13 Trixie ARM64.
5. Medir arranque, memoria, rendimiento y estabilidad.
6. Probar el lanzamiento de XFCE Hybrid con renderizado por software.
7. Registrar resultados con fecha, comandos y evidencia.

## Criterios de evaluación

| Criterio | Resultado |
| --- | --- |
| Funciona sin root en el HONOR X5c | Pendiente de prueba |
| Compatible con Android 15 / MagicOS 9 | Pendiente de prueba |
| Compatible con kernel 6.6.118 ARM64 | Pendiente de prueba |
| Ejecuta Debian 13 Trixie ARM64 | Pendiente de prueba |
| Permite ejecutar XFCE Hybrid | Pendiente de prueba |
| Consumo de memoria aceptable en 4 GB | Pendiente de medir |
| Estabilidad | Pendiente de medir |
| Licencia compatible con la distribución prevista | Pendiente de revisión |

## Riesgos

- Incompatibilidad con las restricciones de Android 15 o de MagicOS 9.
- Dependencia de capacidades del kernel no disponibles para apps sin root.
- Sobrecarga de rendimiento o memoria.
- Obligaciones de la licencia GPL-3.0 si se distribuye como parte del proyecto;
  se requiere revisión antes de decidir el modelo de distribución.
- Madurez y ritmo de cambios del proyecto de referencia.

## Decisión

No hay decisión tomada. Si las pruebas son favorables, se propondrá Shroot
como runtime en [DECISIONS.md](../docs/DECISIONS.md). Si no lo son, se
evaluará PRoot según [PROOT.md](PROOT.md) y se documentará el motivo.

## Regla del proyecto

Shroot se cita como referencia. En el Hito 0 no se copia ni se integra su
código, y no se afirma que funcione en el HONOR X5c.
