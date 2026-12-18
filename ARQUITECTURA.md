# Aureola OS: arquitectura

Launcher (pantalla de inicio) para Android TV. Desarrollado y probado en **una sola tele**:
una Xiaomi MiTV con Android 9. En otros modelos no está probado.

## Qué tiene
- Inicio con fila de aplicaciones (ordenables y ocultables), reloj, fecha y fondos rotativos.
- El color de la interfaz se adapta al fondo, o se fija a mano.
- Nieve animada en tres niveles.
- Tiempo actual y previsión, con la ciudad elegida de una lista o buscada con el teclado, desde Ajustes (Open-Meteo, sin clave).
- Seis fondos propios incluidos (generados con `extra/paisaje.c`). Desde Ajustes → Apariencia → Fondos se elige la carpeta de tus fotos, en la memoria interna o en un USB.
- 11 idiomas (español, inglés, portugués, francés, alemán, italiano, neerlandés, polaco, ruso, chino y japonés). Traducidos con IA, sin revisar por hablantes nativos.
- El logo del inicio se puede quitar.
- Menú de ajustes: 7 posiciones y 20 estilos, combinables. El estilo puede aplicarse solo a ajustes, a todo el sistema o por zonas.
- Barra de volumen a la derecha, izquierda, arriba o abajo, con ajuste de altura y separación del borde.
- Comentarios: dirección y código QR, configurable en `assets/config.js`.
- Bienvenida la primera vez.
- Los ajustes van en árbol: «Apariencia» reúne fondos (con opción de oscurecerlos), pantalla de inicio (con tamaño de tarjetas), menú de ajustes, bordes y luz, y volumen.
- El tiempo tiene 8 estilos (`tiempo.css`: Clásico, Navidad, Bola de nieve, Guirnalda, Minimalista, Cristal, Postal, Neón) para la pastilla del inicio, la tarjeta del salvapantallas y el panel, con vista previa al elegirlo.
- Bordes y luz: borde, iluminación, animación del foco, color y estilo de las apps sin seleccionar.
- Indicador de volumen propio: 9 diseños y 11 uniones con el marco de la pantalla.
- Salvapantallas: Postal, Reloj, DVD o uno distinto cada vez, con el tiempo en grande.
- Centro de control: volumen, red, temporizador, almacenamiento, memoria, apps, imagen, entradas y mandos.
- Panel de imagen: modo, brillo, contraste, color, nitidez y temperatura.
- Pantalla de carga mientras se prepara el inicio.
- Modo inactivo y copia de los ajustes.

## Cómo está montado
Java nativo para hablar con Android, HTML/CSS/JS en un WebView para la interfaz y OpenGL
para lo que se mueve. Sin bibliotecas externas ni Gradle.

    Mando
      │
      ▼
    Inicio (Activity) ── WebView transparente ── index.html + centro.js + pantalla.js
      │        ▲                                        │
      │        └──────── puente «Tele» ◄────────────────┘
      └── Fondo (OpenGL, detrás del WebView): fotos, fundido y nieve

    Salvapantallas (DreamService) ── Escena ── salva.html + Fondo
    Volumen (servicio de accesibilidad) ── dibuja encima del indicador del sistema

| Fichero | Qué hace |
|---|---|
| `src/.../Inicio.java` | Actividad principal y puente JavaScript: apps, ajustes de la tele, imagen |
| `src/.../Fondo.java` | Fondo y nieve en OpenGL |
| `src/.../Carga.java` | Pantalla de carga con el logo y dos luces (aureola y A): se quita cuando interfaz y fondo están pintados (máximo 12 s) |
| `src/.../Volumen.java` | Indicador de volumen: diseños y uniones |
| `src/.../Salvapantallas.java`, `Escena.java`, `Prueba.java` | Salvapantallas y su vista previa |
| `assets/index.html` | Inicio, ajustes y tiempo |
| `assets/centro.js`, `assets/pantalla.js` | Centro de control y panel de imagen |
| `assets/salva.html` | Contenido de los salvapantallas |
| `assets/config.js` | Ciudad por defecto (opcional) |
| `assets/idioma.js` | Traducción al inglés de lo que se pinta |
| `assets/fondos/`, `assets/logo/` | Fondos incluidos y logo |
| `compilar.sh` | Compila, alinea y firma |
| `monitor/monitor.py` | Monitor de CPU y memoria de la tele por adb, en el navegador |

La interfaz pide cosas al sistema solo a través del puente, que valida lo que recibe
(listas cerradas de claves y rangos para imagen, minutos y volumen). El WebView bloquea la navegación.

## Instalación
Requisitos: JDK 17 o posterior, Android SDK (platform 36, build-tools 36.0.0), `zip` y `adb`.

1. `sh compilar.sh` (la primera vez crea tu clave en `~/.aureola-claves`; **guárdala**: sin ella
   no podrás actualizar la app sin desinstalarla).
2. Activar la depuración en la tele y `adb connect IP_DE_LA_TELE:5555`.
3. `adb install -r -g build/Aureola OS.apk`
4. Opcional: copiar fotos `.jpg` (1920×1080) a `/sdcard/Pictures/FondosAureola/`.

### Opcional, por adb
| Para | Orden |
|---|---|
| Que sea la pantalla de inicio | `cmd package set-home-activity org.aureolaos.launcher/.Inicio` |
| Salvapantallas | `settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas` |
| Cambiar los minutos del salvapantallas | `appops set org.aureolaos.launcher WRITE_SETTINGS allow` |
| Panel de imagen | `pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS` |
| Volumen propio | `settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen` y `settings put secure accessibility_enabled 1` |

Todas van precedidas de `adb shell`. La orden de accesibilidad **sustituye** la lista de servicios
activos: si usas otros, añádelos separados por `:`. Antes de cambiar el inicio o el salvapantallas,
apunta los actuales para poder volver. Al terminar, desactiva la depuración.

## Permisos
| Permiso | Para qué |
|---|---|
| Internet y estado de la red | El tiempo y la tarjeta de red |
| Almacenamiento | Leer los fondos; guardar y restaurar los ajustes |
| `WRITE_SETTINGS` | Minutos hasta el salvapantallas |
| `WRITE_SECURE_SETTINGS` | Solo los valores de imagen |
| Accesibilidad | Dibujar el volumen encima. Declarado sin leer pantalla ni teclas |

## Lo que hemos aprendido (MiTV, Android 9)
- **Nieve:** dibujada con OpenGL a 30 fps, la CPU en el inicio bajó del 32 % al 10 %. A 60 fps daba tirones.
- **Animaciones:** solo `transform` y `opacity`. Animar `box-shadow` o usar canvas en bucle va mal.
- **Fluidez:** fotogramas lentos al moverse, del 37,7 % al 2,2 % (`dumpsys gfxinfo`).
- **Iconos:** cacheados en disco, de 590 a 55 ms.
- **Volumen:** las teclas no se pueden interceptar. Se escucha el cambio de volumen y se dibuja
  encima con una ventana de accesibilidad creada de antemano, para que no asome la original.
- **Texto muy grande:** la GPU lo dibujaba sin suavizado; se genera como imagen.
- **Imagen:** tocar un valor de un modo de fábrica salta a «Personalizado»; antes se copian los valores visibles.
- **Red:** por wifi esta tele perdía muchos paquetes y adb se caía; por cable, no.
- **Emojis:** faltan algunos, como el de niebla.

## Limitaciones
- Algunas pantallas usan accesos propios de Xiaomi/MediaTek (imagen, temporizador, TDT).
- La barra de volumen está medida para tapar la de Xiaomi.
- No es transparente de verdad: simula el cristal con una copia del fondo.
- La interfaz está pensada para 1080p.
- Los avisos de Android y el nombre del servicio de volumen siguen en español.
