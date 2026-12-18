<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <b>Nederlands</b> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Een rustig, open startscherm (launcher) voor Android TV.</p>

![](docs/img/home.jpg)

## Functies
- Rij apps om te ordenen en verbergen, klok en weer
- Zes achtergronden of je eigen map (intern of USB)
- Sneeuw, randen, gloed en animaties instelbaar
- Eigen volumebalk: 9 ontwerpen
- Screensavers: Ansichtkaart, Klok, DVD
- Bedieningspaneel: netwerk, opslag, geheugen, beeld, ingangen
- 11 talen
- Plaats uit een lijst of zoeken, en instellingenmenu met 7 posities en 20 stijlen
- 8 weerstijlen, van kerst tot neon

## Schermafbeeldingen
| Instellingen | Bedieningspaneel |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Eerste start | Talen |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Randen en licht | Screensaver |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Laadscherm | Meegeleverde achtergronden |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Menustijlen
![](docs/img/styles.jpg)

### Plaats kiezen
![](docs/img/cities.jpg)

### Weerstijlen
![](docs/img/weather.jpg)

## Installatie
**Download** `AureolaOS.apk` bij [Releases](https://github.com/NicoTorres-git/aureola-os/releases) en sla stap 1 over, of bouw het zelf.

Nodig: JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` en `adb`.

1. Bouwen. De eerste keer wordt je sleutel gemaakt in `~/.aureola-claves`: **bewaar die**, zonder kun je niet updaten.
   ```sh
   sh compilar.sh
   ```
2. Zet foutopsporing op de tv aan en verbind.
   ```sh
   adb connect TV_IP:5555
   ```
3. Installeren.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Optioneel
```sh
# Als startscherm gebruiken
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# De screensaver gebruiken
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# De volumebalk gebruiken (**vervangt** de lijst met toegankelijkheidsdiensten)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Het beeldpaneel toestaan
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Machtigingen
Internet (weer, plaats zoeken), opslag (achtergronden, reservekopie), `WRITE_SETTINGS` (wachttijd screensaver), `WRITE_SECURE_SETTINGS` (alleen beeldwaarden) en toegankelijkheid (tekent de balk; leest scherm noch toetsen).

## Feedback
Fout gevonden of mis je iets? Open een issue in deze repository.

## Status
Vroege versie. Ontwikkeld op een Xiaomi Mi TV met Android 9; deze versie is op die tv getest. Sommige snelkoppelingen zijn Xiaomi/MediaTek-specifiek. AI-vertalingen zonder controle door moedertaalsprekers: verbeteringen welkom.

## Credits en licentie
Achtergronden gemaakt met `extra/paisaje.c`. Logo gemaakt met AI (Gemini). Weer van Open-Meteo. [MIT](LICENSE)-licentie.
