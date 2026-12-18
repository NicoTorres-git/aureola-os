<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <b>Polski</b> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Spokojny, otwarty ekran główny (launcher) dla Android TV.</p>

![](docs/img/home.jpg)

## Funkcje
- Rząd aplikacji do układania i ukrywania, zegar i pogoda
- Sześć tapet lub własny folder (pamięć wewnętrzna albo USB)
- Śnieg, ramki, blask i animacje do ustawienia
- Własny pasek głośności: 9 wzorów
- Wygaszacze: Pocztówka, Zegar, DVD
- Centrum sterowania: sieć, pamięć, obraz, wejścia
- 11 języków
- Miasto z listy lub z wyszukiwarki oraz menu ustawień: 7 położeń i 20 stylów
- 8 stylów pogody, od świątecznego po neon

## Zrzuty ekranu
| Ustawienia | Centrum sterowania |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Pierwsze uruchomienie | Języki |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Ramki i światło | Wygaszacz |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Ekran ładowania | Dołączone tapety |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Style ustawień
![](docs/img/styles.jpg)

### Wybór miasta
![](docs/img/cities.jpg)

### Style pogody
![](docs/img/weather.jpg)

## Instalacja
**Pobierz** `AureolaOS.apk` z [Releases](https://github.com/NicoTorres-git/aureola-os/releases) i pomiń krok 1 albo zbuduj sam.

Potrzebne: JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` i `adb`.

1. Zbuduj. Za pierwszym razem powstaje klucz w `~/.aureola-claves`: **zachowaj go**, bez niego nie zaktualizujesz aplikacji.
   ```sh
   sh compilar.sh
   ```
2. Włącz debugowanie na telewizorze i połącz się.
   ```sh
   adb connect TV_IP:5555
   ```
3. Zainstaluj.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Opcjonalnie
```sh
# Ustaw jako ekran główny
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Użyj jego wygaszacza
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Użyj jego paska głośności (**zastępuje** listę usług ułatwień dostępu)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Zezwól na panel obrazu
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Uprawnienia
Internet (pogoda, wyszukiwanie miasta), pamięć (tapety, kopia ustawień), `WRITE_SETTINGS` (czas do wygaszacza), `WRITE_SECURE_SETTINGS` (tylko wartości obrazu) i ułatwienia dostępu (rysuje pasek; nie czyta ekranu ani klawiszy).

## Opinie
Błąd albo czegoś brakuje? Otwórz zgłoszenie (issue) w tym repozytorium.

## Stan projektu
Wczesna wersja. Rozwijana na Xiaomi Mi TV z Androidem 9; tę wersję przetestowano na tym telewizorze. Część skrótów działa tylko na Xiaomi/MediaTek. Tłumaczenia AI bez weryfikacji: poprawki mile widziane.

## Autorzy i licencja
Tapety wygenerowane przez `extra/paisaje.c`. Logo stworzone z AI (Gemini). Pogoda: Open-Meteo. Licencja [MIT](LICENSE).
