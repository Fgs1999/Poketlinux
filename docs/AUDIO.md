# Audio

## Estado

Objetivo futuro y línea de investigación. En el Hito 0 no se ha instalado ni
probado PipeWire en el HONOR X5c, y no existe puente de audio. Todo lo descrito
aquí son objetivos e hipótesis.

## Objetivo

Permitir que las aplicaciones Linux del runtime reproduzcan sonido a través
del sistema de audio de Android, usando PipeWire dentro de Debian y un puente
IPC hacia la aplicación anfitriona.

La captura de micrófono y la entrada de audio no forman parte del alcance
inicial. Podrán estudiarse más adelante si existen condiciones técnicas y
necesidad real.

## Arquitectura prevista

```text
Aplicaciones Linux (XFCE, terminales, futuras apps)
        |
        v
PipeWire dentro de Debian 13 Trixie
        |
        v
Componente de captura en el runtime Linux
        |
        v
Frontera IPC  (Android/Bionic <-> Linux/glibc)
        |
        v
Aplicación anfitriona Android
        |
        v
API de audio de Android (por ejemplo, AudioTrack o AAudio)
        |
        v
Salida de audio del HONOR X5c
```

Esta arquitectura es una **hipótesis**. No se ha validado que PipeWire pueda
configurarse de forma ligera dentro del runtime ni que el puente IPC tenga la
latencia adecuada.

## Responsabilidades por componente

| Componente | Responsabilidad prevista | Estado |
| --- | --- | --- |
| Aplicaciones Linux | Producir audio mediante las interfaces estándar del escritorio | Objetivo |
| PipeWire | Servir flujos de audio dentro de Debian | Hipótesis |
| Captura Linux | Adaptar los flujos de PipeWire al contrato IPC | Hipótesis |
| Frontera IPC | Transportar muestras y eventos de control entre entornos | Objetivo |
| App anfitriona | Reproducir el flujo con las API de Android y gestionar el foco de audio | Hipótesis |
| Android | Mezclar y enviar el audio a los altavoces o auriculares | Comprobado a nivel de plataforma, no en este proyecto |

## Preguntas abiertas

- ¿Puede PipeWire ejecutarse con bajo consumo de memoria dentro de Debian 13
  Trixie ARM64 en este dispositivo?
- ¿Qué interfaz de audio usarán las aplicaciones iniciales: PipeWire nativo,
  PulseAudio o ALSA mediante módulos de compatibilidad?
- ¿Qué formato de muestreo, canales y tamaño de búfer son adecuados? El valor
  de 48 kHz es una opción frecuente en Android, pero debe confirmarse.
- ¿Qué latencia se obtiene con una tubería IPC entre glibc y Bionic?
- ¿Cómo se gestionan los cambios de ruta (altavoz, auriculares, Bluetooth),
  las llamadas entrantes, las notificaciones y el foco de audio de Android?
- ¿Cómo se evita el conflicto con otras aplicaciones que reproduzcan audio?
- ¿Qué ocurre si la app pasa a segundo plano o MagicOS limita su ejecución?
- ¿Qué implicaciones de licencia y distribución tiene PipeWire?

## Plan de evaluación (H6)

El audio se investigará después de que el runtime y el escritorio básico
funcionen, porque compite por memoria y CPU con ellos. Los pasos previstos
son:

1. Comprobar si PipeWire está disponible en Debian 13 Trixie y cuánto recurso
   consume.
2. Conseguir una salida de audio dentro del runtime, aunque sea con un servidor
   mínimo de prueba.
3. Diseñar un contrato IPC sencillo para enviar muestras PCM y eventos de
   control.
4. Implementar una prueba mínima de reproducción desde la app anfitriona.
5. Medir latencia, consumo y estabilidad con el dispositivo en uso normal.
6. Documentar resultados, limitaciones y decisión.

No hay implementación ni resultados. Cualquier afirmación futura sobre
funcionamiento deberá incluir evidencia medida en el HONOR X5c.

## Riesgos

- Restricciones del ciclo de vida de Android y del ahorro de energía de
  MagicOS 9.
- Latencia excesiva por la frontera IPC.
- Consumo de memoria y batería.
- Conflictos con el foco de audio de Android.
- Dependencia de detalles internos de PipeWire que cambien con el tiempo.
