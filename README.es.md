<p align="center"><a href="README.md">English</a> · <b>Español</b> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Una pantalla de inicio (launcher) tranquila y abierta para Android TV.</p>

![](docs/img/home.jpg)

## Qué tiene
- Fila de apps que puedes ordenar y ocultar, reloj y tiempo
- Seis fondos incluidos, o tu propia carpeta (memoria interna o USB)
- Nieve, bordes, brillo y animaciones que puedes cambiar
- Barra de volumen propia: 9 diseños
- Salvapantallas: Postal, Reloj, DVD
- Centro de control: red, almacenamiento, memoria, imagen, entradas
- 11 idiomas
- Ciudad de una lista o buscada, y menú de ajustes con 7 posiciones y 20 estilos
- 8 estilos para el tiempo, de navideño a neón

## Capturas
| Ajustes | Centro de control |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Primer arranque | Idiomas |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Bordes y luz | Salvapantallas |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Pantalla de carga | Fondos incluidos |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Estilos de ajustes
![](docs/img/styles.jpg)

### Elegir ciudad
![](docs/img/cities.jpg)

### Estilos del tiempo
![](docs/img/weather.jpg)

## Instalación
**Descarga** `AureolaOS.apk` desde [Releases](https://github.com/NicoTorres-git/aureola-os/releases) y sáltate el paso 1, o compílalo.

Necesitas JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` y `adb`.

1. Compila. La primera vez crea tu clave de firma en `~/.aureola-claves`: **guárdala**, sin ella no podrás actualizar la app.
   ```sh
   sh compilar.sh
   ```
2. Activa la depuración en la tele y conecta.
   ```sh
   adb connect TV_IP:5555
   ```
3. Instala.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Opcional
```sh
# Usarlo como pantalla de inicio
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Usar su salvapantallas
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Usar su barra de volumen (**sustituye** la lista de servicios de accesibilidad)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Permitir el panel de imagen
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Permisos
Internet (tiempo y búsqueda de ciudad), almacenamiento (fondos y copia de ajustes), `WRITE_SETTINGS` (minutos del salvapantallas), `WRITE_SECURE_SETTINGS` (solo valores de imagen) y accesibilidad (dibuja el volumen; no puede leer la pantalla ni las teclas).

## Comentarios
¿Algo falla o echas algo en falta? Abre una incidencia en este repositorio.

## Estado del proyecto
Versión temprana. Desarrollada en una Xiaomi Mi TV con Android 9; esta versión se ha probado en esa tele. Algunos accesos son propios de Xiaomi/MediaTek. Las traducciones están hechas con IA, sin revisar por nativos: se agradecen correcciones.

## Créditos y licencia
Fondos generados con `extra/paisaje.c`. Logo creado con IA (Gemini). Tiempo de Open-Meteo. Licencia [MIT](LICENSE).
