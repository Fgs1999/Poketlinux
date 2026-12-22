# Política de seguridad

## Alcance

En el estado actual (Hito 0), PocketLinux G81 contiene documentación, plantillas
y un workflow de comprobación. No existe todavía aplicación Android, runtime
Linux, código ejecutable ni binarios distribuidos.

Cuando existan, esta política cubrirá:

- La aplicación anfitriona Android.
- Los scripts y componentes del runtime Linux.
- El puente IPC entre Android y Linux.
- Los workflows del repositorio.

Quedan fuera de alcance:

- Vulnerabilidades del sistema Android, del fabricante o del kernel, que deben
  informarse a HONOR, MediaTek o Google según corresponda.
- Vulnerabilidades de proyectos de terceros citados como referencia, que deben
  informarse a sus propios responsables.
- Cambios que impliquen root, desbloqueo del cargador de arranque o
  explotación de vulnerabilidades del dispositivo. El proyecto no usa ni
  recomienda esas técnicas.

## Versiones soportadas

| Versión | Soporte de seguridad |
| --- | --- |
| Sin publicar (Hito 0) | Solo revisión de documentación y workflows |
| 0.1.x | Pendiente de definir cuando exista código ejecutable |

## Cómo informar de una vulnerabilidad

No publiques detalles de una vulnerabilidad en un issue público.

1. Entra en la pestaña **Security** del repositorio en GitHub.
2. Selecciona **Report a vulnerability** para abrir un aviso privado.
3. Describe el problema con el mayor detalle posible y de forma privada.

Si el aviso privado no está disponible, abre un issue público muy breve
indicando que necesitas contactar en privado con la persona mantenedora, sin
incluir detalles técnicos ni datos sensibles.

No hay una dirección de correo publicada en este repositorio. Si el canal
privado de GitHub no está disponible, pide un canal privado en el issue
descrito.

## Qué incluir en el informe

- Descripción clara del problema y su impacto.
- Componente, archivo o flujo afectado.
- Pasos para reproducirlo o prueba de concepto, si existe.
- Versión o commit afectado.
- Entorno probado (solo describe tu propio dispositivo).
- Posible mitigación o corrección sugerida.
- Si deseas reconocimiento público y con qué nombre.

No incluyas datos personales, credenciales ni información de terceros.

## Procedimiento

1. **Acuse de recibo:** se intentará responder en un plazo orientativo de 7
   días naturales. Es un proyecto sin dedicación a tiempo completo y no se
   garantiza un plazo de respuesta.
2. **Evaluación:** se confirmará el problema y se valorará su impacto.
3. **Corrección:** se preparará una solución o mitigación cuando sea posible.
4. **Divulgación coordinada:** se acordará con quien informa una fecha
   razonable para publicar los detalles después de la corrección. Se propone
   como orientación 90 días, ajustable según la gravedad y la complejidad.
5. **Reconocimiento:** se dará crédito en el registro de cambios o en la nota
   de seguridad salvo que se prefiera el anonimato.

## Buenas prácticas para pruebas

- Prueba solo en dispositivos propios o con autorización expresa.
- No pruebes técnicas que requieran root, explotación de vulnerabilidades ni
  modificación del sistema del fabricante.
- No ataques servicios, cuentas ni dispositivos de terceros.
- No adjuntes datos personales en pruebas de concepto.

## Limitación de responsabilidad

Esta política describe el proceso deseado del proyecto. No constituye una
garantía legal ni ofrece recompensas económicas. La licencia del proyecto
incluye sus propias cláusulas de exención de garantía y responsabilidad en
[LICENSE](LICENSE).
