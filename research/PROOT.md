# PRoot — línea de investigación

## Ficha

| Campo | Valor |
| --- | --- |
| Proyecto de referencia | <https://github.com/proot-me/proot> |
| Tipo | Herramienta de espacio de usuario que intercepta llamadas al sistema para ofrecer un entorno tipo `chroot` sin privilegios de root |
| Rol previsto | Alternativa a Shroot para el runtime |
| Licencia | Revisar la del proyecto antes de cualquier reutilización; no auditada en este hito |
| Estado en el repositorio | Referencia externa. No se ha copiado, integrado ni auditado código. |
| Pruebas en el HONOR X5c | Ninguna en el Hito 0 |

## Contexto

PRoot se incluye como alternativa si Shroot no resulta viable. Su enfoque
conocido es la interceptación de llamadas al sistema en espacio de usuario, lo
que permite ejecutar un sistema de archivos Linux sin root. Es una técnica
usada en entornos Linux sobre Android, pero su comportamiento concreto en
Android 15 / MagicOS 9 y en el kernel 6.6.118 del HONOR X5c está pendiente de
prueba.

No se asume que el uso de `ptrace` ni otras capacidades estén permitidos por
las políticas del dispositivo.

## Qué se debe estudiar

- ¿Funciona PRoot en el HONOR X5c sin root y con SELinux activo?
- ¿Qué sobrecarga de rendimiento introduce la interceptación de llamadas al
  sistema en la CPU Cortex-A75/A55?
- ¿Cuánta memoria adicional consume?
- ¿Es compatible con Debian 13 Trixie ARM64 y con XFCE Hybrid?
- ¿Qué diferencias hay frente a Shroot en estabilidad, rendimiento y
  facilidad de integración con la app anfitriona?
- ¿Qué licencia tiene y qué obligaciones implicaría su distribución?
- ¿Cómo se gestionan procesos hijos, señales, red y sistema de archivos?

## Plan de evaluación (H1)

1. Leer la documentación oficial y anotar requisitos.
2. Revisar la licencia del proyecto.
3. Preparar un experimento mínimo en el HONOR X5c sin root con una imagen
   Debian 13 Trixie ARM64.
4. Ejecutar comandos básicos y medir arranque, memoria y rendimiento.
5. Comparar los resultados con los de Shroot, si Shroot también funciona.
6. Registrar resultados con fecha, comandos y evidencia.

## Criterios de evaluación

| Criterio | Resultado |
| --- | --- |
| Funciona sin root en el HONOR X5c | Pendiente de prueba |
| Compatible con Android 15 / MagicOS 9 | Pendiente de prueba |
| Compatible con kernel 6.6.118 ARM64 | Pendiente de prueba |
| Ejecuta Debian 13 Trixie ARM64 | Pendiente de prueba |
| Permite ejecutar XFCE Hybrid con rendimiento aceptable | Pendiente de prueba |
| Consumo de memoria aceptable en 4 GB | Pendiente de medir |
| Licencia compatible con la distribución prevista | Pendiente de revisión |

## Riesgos

- Rendimiento insuficiente por la interceptación de llamadas al sistema.
- Restricciones de `ptrace` o SELinux en Android 15 / MagicOS 9.
- Problemas de compatibilidad con aplicaciones gráficas o con XFCE.
- Mayor consumo de memoria y batería.
- Incertidumbre sobre la licencia y su compatibilidad.

## Decisión

No hay decisión tomada. PRoot se mantiene como alternativa y su evaluación se
hará si Shroot no cumple los criterios o como comparación en H1. La conclusión
se registrará en [DECISIONS.md](../docs/DECISIONS.md).

## Regla del proyecto

PRoot se cita como referencia. En el Hito 0 no se copia ni se integra su
código, y no se afirma que funcione en el HONOR X5c.
