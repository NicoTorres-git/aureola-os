<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <b>Deutsch</b> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Ein ruhiger, offener Startbildschirm (Launcher) für Android TV.</p>

![](docs/img/home.jpg)

## Funktionen
- App-Reihe zum Sortieren und Ausblenden, Uhr und Wetter
- Sechs Hintergründe oder dein eigener Ordner (intern oder USB)
- Schnee, Rahmen, Leuchten und Animationen einstellbar
- Eigene Lautstärkeleiste: 9 Designs
- Bildschirmschoner: Postkarte, Uhr, DVD
- Kontrollzentrum: Netzwerk, Speicher, RAM, Bild, Eingänge
- 11 Sprachen
- Stadt per Liste oder Suche, Einstellungsmenü mit 7 Positionen und 20 Stilen
- 8 Wetterstile, von Weihnachten bis Neon

## Bildschirmfotos
| Einstellungen | Kontrollzentrum |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Erster Start | Sprachen |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Rahmen und Licht | Bildschirmschoner |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Ladebildschirm | Mitgelieferte Hintergründe |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Menüstile
![](docs/img/styles.jpg)

### Stadtauswahl
![](docs/img/cities.jpg)

### Wetterstile
![](docs/img/weather.jpg)

## Installation
**Lade** `AureolaOS.apk` aus den [Releases](https://github.com/NicoTorres-git/aureola-os/releases) und überspringe Schritt 1, oder baue es selbst.

Benötigt: JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` und `adb`.

1. Bauen. Beim ersten Mal entsteht dein Signaturschlüssel in `~/.aureola-claves`: **gut aufbewahren**, ohne ihn keine Updates.
   ```sh
   sh compilar.sh
   ```
2. Debugging am TV aktivieren und verbinden.
   ```sh
   adb connect TV_IP:5555
   ```
3. Installieren.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Optional
```sh
# Als Startbildschirm verwenden
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Seinen Bildschirmschoner verwenden
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Seine Lautstärkeleiste verwenden (**ersetzt** die Liste der Bedienungshilfen)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Bildeinstellungen erlauben
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Berechtigungen
Internet (Wetter, Städtesuche), Speicher (Hintergründe, Sicherung), `WRITE_SETTINGS` (Zeit bis zum Schoner), `WRITE_SECURE_SETTINGS` (nur Bildwerte) und Bedienungshilfe (zeichnet die Leiste; liest weder Bildschirm noch Tasten).

## Feedback
Fehler gefunden oder fehlt etwas? Eröffne ein Issue in diesem Repository.

## Projektstand
Frühe Version. Entwickelt auf einem Xiaomi Mi TV mit Android 9; diese Version wurde auf diesem TV getestet. Manche Funktionen sind Xiaomi/MediaTek-spezifisch. KI-Übersetzungen ohne muttersprachliche Prüfung: Korrekturen willkommen.

## Danksagung und Lizenz
Hintergründe erzeugt mit `extra/paisaje.c`. Logo mit KI (Gemini). Wetter von Open-Meteo. [MIT](LICENSE)-Lizenz.
