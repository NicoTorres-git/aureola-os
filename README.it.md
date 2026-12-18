<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <b>Italiano</b> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Una schermata home (launcher) tranquilla e aperta per Android TV.</p>

![](docs/img/home.jpg)

## Funzioni
- Fila di app da riordinare e nascondere, orologio e meteo
- Sei sfondi inclusi o la tua cartella (memoria interna o USB)
- Neve, bordi, bagliore e animazioni regolabili
- Barra del volume propria: 9 stili
- Salvaschermo: Cartolina, Orologio, DVD
- Centro di controllo: rete, archivio, memoria, immagine, ingressi
- 11 lingue
- Città da elenco o ricerca, e menu impostazioni con 7 posizioni e 20 stili
- 8 stili per il meteo, dal natalizio al neon

## Schermate
| Impostazioni | Centro di controllo |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Primo avvio | Lingue |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Bordi e luce | Salvaschermo |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Schermata di avvio | Sfondi inclusi |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Stili del menu
![](docs/img/styles.jpg)

### Scelta della città
![](docs/img/cities.jpg)

### Stili del meteo
![](docs/img/weather.jpg)

## Installazione
**Scarica** `AureolaOS.apk` da [Releases](https://github.com/NicoTorres-git/aureola-os/releases) e salta il passo 1, oppure compila.

Servono JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` e `adb`.

1. Compila. La prima volta crea la tua chiave in `~/.aureola-claves`: **conservala**, senza non potrai aggiornare l'app.
   ```sh
   sh compilar.sh
   ```
2. Attiva il debug sulla TV e connettiti.
   ```sh
   adb connect TV_IP:5555
   ```
3. Installa.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Facoltativo
```sh
# Usarlo come home
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Usare il suo salvaschermo
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Usare la sua barra del volume (**sostituisce** l'elenco dei servizi di accessibilità)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Consentire il pannello immagine
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Permessi
Internet (meteo, ricerca città), archivio (sfondi, copia impostazioni), `WRITE_SETTINGS` (attesa del salvaschermo), `WRITE_SECURE_SETTINGS` (solo valori immagine) e accessibilità (disegna il volume; non legge schermo né tasti).

## Feedback
Un errore o qualcosa che manca? Apri una issue in questo repository.

## Stato del progetto
Versione iniziale. Sviluppata su una Xiaomi Mi TV con Android 9; questa versione è stata provata su quella TV. Alcune scorciatoie sono specifiche di Xiaomi/MediaTek. Traduzioni fatte con IA, non riviste da madrelingua: correzioni benvenute.

## Crediti e licenza
Sfondi generati da `extra/paisaje.c`. Logo creato con IA (Gemini). Meteo Open-Meteo. Licenza [MIT](LICENSE).
