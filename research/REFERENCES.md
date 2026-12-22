# Referencias externas

Este documento reúne los proyectos y recursos que se usan solo como material
de estudio y consulta. **En el Hito 0 no se ha copiado, integrado ni auditado
código de ninguno de estos proyectos.** Cada proyecto conserva su propia
licencia.

Los metadatos de licencia y las descripciones de los repositorios de GitHub se
consultaron en sus páginas públicas el 2026-12-22. No se ha hecho una
auditoría legal ni técnica.

## Proyectos y recursos

| Recurso | URL | Tipo | Relevancia para PocketLinux G81 | Estado en el Hito 0 |
| --- | --- | --- | --- | --- |
| Shroot | <https://github.com/mekhontsev/shroot> | Runtime Linux ARM64 para Android y Linux | Candidato principal de runtime | Referencia no auditada ni integrada. Licencia GPL-3.0 según metadatos de GitHub. |
| MagicDesk | <https://github.com/mekhontsev/magicdesk> | Entorno de escritorio Linux en Android | Referencia de integración entre Android y escritorio Linux | Referencia no auditada ni integrada. Licencia GPL-3.0 según metadatos de GitHub. |
| mali-panvk | <https://github.com/JimVulkan/mali-panvk> | Port de PanVK para GPU Mali | Investigación de aceleración Vulkan | Referencia no auditada ni integrada. Licencia MIT según metadatos de GitHub. |
| panvk-mali-g52 | <https://github.com/LukeValen/panvk-mali-g52> | Repositorio relacionado con PanVK y Mali-G52 | Investigación de gráficos | Referencia no auditada ni integrada. Sin licencia detectada en metadatos de GitHub. |
| panvk-g52-oppo-a38 | <https://github.com/0x8055/panvk-g52-oppo-a38> | Investigación de PanVK en Oppo A38 con Mali-G52 MC2 | Caso cercano en GPU, pero de otro dispositivo | Referencia no auditada ni integrada. Sin licencia detectada en metadatos de GitHub. Su descripción indica que es investigación asistida por IA. |
| panvk-kbase-android | <https://github.com/zenithblue-oss/panvk-kbase-android> | PanVK que se comunica con el `mali_kbase` propietario de Android | Investigación sobre la interfaz del kernel para gráficos | Referencia no auditada ni integrada. Sin licencia detectada en metadatos de GitHub. |
| Mesa | <https://gitlab.freedesktop.org/mesa/mesa> | Código fuente de Mesa, incluido PanVK | Fuente de referencia de la pila gráfica | Referencia no auditada ni integrada. Contiene archivos con distintas licencias libres; revisar cada componente. |
| Debian 13 Trixie | <https://www.debian.org/releases/trixie/> | Distribución Linux | Sistema base objetivo para el runtime ARM64 | No integrada. Cada paquete conserva su licencia. |

## Advertencia sobre resultados en otros dispositivos

Los resultados obtenidos por estos proyectos o por otras personas en otros
dispositivos **no garantizan compatibilidad con el HONOR X5c**. Aunque otro
teléfono use una GPU Mali-G52 MC2 o una versión parecida de Android, pueden
cambiar:

- El SoC y la revisión de la GPU.
- El kernel y la interfaz gráfica que expone (`mali_kbase` u otra).
- Las políticas SELinux y el sandbox de la aplicación.
- Los blobs y servicios del fabricante.
- El tamaño de página y la gestión de memoria.
- La versión de Android y de MagicOS.

Cualquier afirmación sobre el HONOR X5c requiere una prueba propia,
reproducible y documentada en este repositorio.

## Notas de licencias

- Shroot y MagicDesk declaran GPL-3.0 en los metadatos consultados. Distribuir
  binarios o código derivado puede implicar obligaciones de licencia que deben
  revisarse antes de integrar nada.
- Algunos repositorios de la comunidad no muestran una licencia detectada.
  No deben reutilizarse sin aclarar antes sus condiciones.
- La Apache License 2.0 del código original de este proyecto no cambia las
  licencias de las dependencias o proyectos externos.
- Si en el futuro se incorpora material que requiera aviso de atribución, se
  creará un archivo `NOTICE` y se actualizará [CHANGELOG.md](../CHANGELOG.md).

## Uso previsto

1. Leer y comprender las ideas y enfoques de cada proyecto.
2. Registrar preguntas e hipótesis en `research/`.
3. Probar en el HONOR X5c solo lo que el proyecto decida asumir, con revisión
   previa de licencia.
4. Documentar cualquier código o material que se llegue a incorporar, con
   autoría, licencia y justificación.
