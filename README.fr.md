<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <b>Français</b> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Un écran d'accueil (launcher) calme et ouvert pour Android TV.</p>

![](docs/img/home.jpg)

## Fonctions
- Rangée d'applis à réorganiser et masquer, horloge et météo
- Six fonds inclus, ou votre dossier (mémoire interne ou USB)
- Neige, bordures, halo et animations réglables
- Barre de volume maison : 9 styles
- Économiseurs : Carte postale, Horloge, DVD
- Centre de contrôle : réseau, stockage, mémoire, image, entrées
- 11 langues
- Ville par liste ou recherche, et menu de réglages avec 7 positions et 20 styles
- 8 styles pour la météo, de Noël au néon

## Captures
| Réglages | Centre de contrôle |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Premier lancement | Langues |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Bordures et lumière | Économiseur d'écran |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Écran de chargement | Fonds inclus |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Styles des réglages
![](docs/img/styles.jpg)

### Choix de la ville
![](docs/img/cities.jpg)

### Styles de la météo
![](docs/img/weather.jpg)

## Installation
**Téléchargez** `AureolaOS.apk` depuis [Releases](https://github.com/NicoTorres-git/aureola-os/releases) et passez l'étape 1, ou compilez.

Il faut JDK 17+, le SDK Android (platform 36, build-tools 36.0.0), `zip` et `adb`.

1. Compilez. La première fois crée votre clé dans `~/.aureola-claves` : **conservez-la**, sans elle impossible de mettre à jour.
   ```sh
   sh compilar.sh
   ```
2. Activez le débogage sur la télé et connectez-vous.
   ```sh
   adb connect TV_IP:5555
   ```
3. Installez.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Facultatif
```sh
# L'utiliser comme écran d'accueil
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Utiliser son économiseur
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Utiliser sa barre de volume (**remplace** la liste des services d'accessibilité)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Autoriser le panneau d'image
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Autorisations
Internet (météo, recherche de ville), stockage (fonds, sauvegarde), `WRITE_SETTINGS` (délai de veille), `WRITE_SECURE_SETTINGS` (valeurs d'image seulement) et accessibilité (dessine le volume ; ne lit ni l'écran ni les touches).

## Vos retours
Un bug ou un manque ? Ouvrez une issue sur ce dépôt.

## État du projet
Version précoce. Développée sur une Xiaomi Mi TV sous Android 9 ; cette version a été testée sur cette télé. Certains raccourcis sont propres à Xiaomi/MediaTek. Traductions faites par IA, non relues : les corrections sont bienvenues.

## Crédits et licence
Fonds générés par `extra/paisaje.c`. Logo créé par IA (Gemini). Météo Open-Meteo. Licence [MIT](LICENSE).
