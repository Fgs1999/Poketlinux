# PanVK — línea de investigación

## Ficha

| Campo | Valor |
| --- | --- |
| Línea | Aceleración Vulkan experimental para Mali-G52 MC2 |
| Referencia principal | [Mesa](https://gitlab.freedesktop.org/mesa/mesa) y los repositorios citados en [REFERENCES.md](REFERENCES.md) |
| Estado en el repositorio | Referencia externa. No se ha copiado, integrado ni auditado código. |
| Pruebas en el HONOR X5c | Ninguna en el Hito 0 |
| Prioridad | Experimental, supeditada al renderizado por software |

## Qué es PanVK

PanVK es el controlador Vulkan de código abierto de Mesa para GPU Arm Mali de
la familia Panfrost, según la documentación pública de Mesa. El proyecto lo
investiga como posible aceleración Vulkan experimental en la Mali-G52 MC2 del
HONOR X5c. Esta afirmación describe el proyecto de referencia; no demuestra
que funcione en el dispositivo.

## Referencias estudiadas

Las referencias se citan solo como material de lectura. Los metadatos de
licencia y descripción fueron consultados en las páginas públicas de cada
repositorio el 2026-12-22 y no han sido auditados.

| Referencia | Aporte aparente para la investigación | Nota |
| --- | --- | --- |
| [JimVulkan/mali-panvk](https://github.com/JimVulkan/mali-panvk) | Port de Mesa PanVK para GPU Mali | Licencia MIT según metadatos de GitHub |
| [LukeValen/panvk-mali-g52](https://github.com/LukeValen/panvk-mali-g52) | Repositorio relacionado con PanVK y Mali-G52 | Sin licencia detectada en metadatos; revisar antes de cualquier uso |
| [0x8055/panvk-g52-oppo-a38](https://github.com/0x8055/panvk-g52-oppo-a38) | Investigación sobre PanVK en un Oppo A38 con Mali-G52 MC2 | Otro dispositivo. Su descripción indica que es investigación asistida por IA |
| [zenithblue-oss/panvk-kbase-android](https://github.com/zenithblue-oss/panvk-kbase-android) | PanVK que se comunica directamente con el `mali_kbase` propietario de Android | Sin licencia detectada en metadatos; enfoque distinto al de Panfrost en el kernel |
| [Mesa](https://gitlab.freedesktop.org/mesa/mesa) | Fuente de referencia de Mesa y PanVK | Múltiples licencias libres según los archivos; revisar antes de reutilizar |

La descripción de MagicDesk y las notas sobre Shroot se encuentran en
[REFERENCES.md](REFERENCES.md), [SHROOT.md](SHROOT.md) y [PROOT.md](PROOT.md).

## Por qué se considera relevante

La GPU del HONOR X5c es una Mali-G52 MC2, la misma denominación comercial que
aparece en algunas investigaciones de la comunidad. Sin embargo, la
compatibilidad de un controlador Vulkan no depende solo del nombre de la GPU.
Influyen al menos:

- La revisión concreta de la GPU y el número de núcleos.
- La interfaz del kernel: controlador Panfrost en el kernel o el `mali_kbase`
  propietario de Android.
- La versión y las peculiaridades del kernel 6.6.118 del dispositivo.
- La versión de Android 15, las políticas SELinux y el sandbox de la app.
- Los blobs gráficos y las bibliotecas del fabricante.
- El tamaño de página y la gestión de memoria.
- El acceso a nodos de renderizado desde procesos sin root.

Por este motivo, **los resultados publicados en otros dispositivos no
garantizan compatibilidad con el HONOR X5c**.

## Hipótesis a evaluar

- **H1:** es posible acceder a la GPU desde el runtime sin root mediante la
  interfaz que expone el kernel del HONOR X5c. Pendiente de prueba.
- **H2:** un controlador PanVK permitiría crear una instancia y un dispositivo
  Vulkan funcionales en el dispositivo. Pendiente de prueba.
- **H3:** incluso si Vulkan funciona, el escritorio XFCE (X11) necesitaría
  una capa de traducción gráfica para aprovecharlo, por ejemplo un enfoque
  basado en Zink. Hipótesis sin validar.
- **H4:** el rendimiento y la estabilidad serían suficientes para un
  escritorio ligero. Pendiente de medir.

## Preguntas de investigación

1. ¿Qué interfaz gráfica del kernel está activa y accesible en el HONOR X5c?
2. ¿Qué propiedades y capacidades gráficas reporta el dispositivo?
3. ¿Cómo se puede acceder a la GPU desde una app Android sin root y desde el
   runtime Linux?
4. ¿Qué línea de referencia es más adecuada como punto de partida de estudio:
   Panfrost en el kernel, `mali_kbase` propietario u otra?
5. ¿Qué versión de Vulkan y qué extensiones serían necesarias para XFCE y las
   aplicaciones iniciales?
6. ¿Cómo afecta PanVK a la memoria, la temperatura y la batería?
7. ¿Qué obligaciones de licencia tendría una futura distribución de binarios?

## Plan de evaluación (H5, con inventario en H1)

1. **Inventario:** documentar las capacidades gráficas del HONOR X5c y las
   interfaces accesibles sin root.
2. **Estudio:** leer la documentación de Mesa y de los repositorios de
   referencia, sin copiar código.
3. **Selección razonada:** elegir una línea de experimentación concreta y
   documentar por qué.
4. **Prueba mínima:** intentar una prueba Vulkan mínima en un entorno
   aislado, con registro de resultados.
5. **Medición:** si la prueba funciona, medir estabilidad, rendimiento y
   consumo.
6. **Conclusión:** documentar resultado positivo, negativo o bloqueante y
   decidir en [DECISIONS.md](../docs/DECISIONS.md).

## Criterios de salida

- Una conclusión documentada y reproducible sobre la viabilidad de PanVK en el
  HONOR X5c.
- Evidencia de que el renderizado por software sigue disponible como
  alternativa.
- Lista de bloqueos encontrados, si los hay, sin ocultarlos.

## Riesgos

- Bloqueos del compositor o de la GPU que obliguen a reiniciar la sesión.
- Inestabilidad térmica o consumo excesivo de batería.
- Incompatibilidad con SELinux o con el sandbox de Android.
- Complejidad de mantenimiento de controladores experimentales.
- Licencias no claras en algunos repositorios comunitarios.

## Regla del proyecto

No se elige todavía un fork concreto ni se promete aceleración gráfica. El
renderizado por software es la alternativa de compatibilidad y PanVK no debe
bloquear el avance del escritorio básico.
