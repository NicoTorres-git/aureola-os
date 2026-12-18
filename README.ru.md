<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <b>Русский</b> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Спокойный открытый главный экран (лаунчер) для Android TV.</p>

![](docs/img/home.jpg)

## Возможности
- Ряд приложений с сортировкой и скрытием, часы и погода
- Шесть обоев или своя папка (память или USB)
- Настраиваемые снег, рамки, свечение и анимации
- Своя полоса громкости: 9 вариантов
- Заставки: Открытка, Часы, DVD
- Центр управления: сеть, хранилище, память, изображение, входы
- 11 языков
- Город из списка или поиском, меню настроек: 7 расположений и 20 стилей
- 8 стилей погоды, от рождественского до неона

## Снимки экрана
| Настройки | Центр управления |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Первый запуск | Языки |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Рамки и свет | Заставка |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Экран загрузки | Встроенные обои |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Стили настроек
![](docs/img/styles.jpg)

### Выбор города
![](docs/img/cities.jpg)

### Стили погоды
![](docs/img/weather.jpg)

## Установка
**Скачайте** `AureolaOS.apk` из [Releases](https://github.com/NicoTorres-git/aureola-os/releases) и пропустите шаг 1 или соберите сами.

Нужны JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` и `adb`.

1. Соберите. При первой сборке создаётся ключ в `~/.aureola-claves`: **сохраните его**, без него приложение не обновить.
   ```sh
   sh compilar.sh
   ```
2. Включите отладку на телевизоре и подключитесь.
   ```sh
   adb connect TV_IP:5555
   ```
3. Установите.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### По желанию
```sh
# Сделать главным экраном
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Использовать его заставку
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Использовать его громкость (**заменяет** список служб спец. возможностей)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Разрешить панель изображения
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Разрешения
Интернет (погода, поиск города), хранилище (обои, копия настроек), `WRITE_SETTINGS` (задержка заставки), `WRITE_SECURE_SETTINGS` (только параметры изображения) и спец. возможности (рисует громкость; не читает экран и клавиши).

## Отзывы
Нашли ошибку или чего-то не хватает? Создайте issue в этом репозитории.

## Состояние проекта
Ранняя версия. Разработана на Xiaomi Mi TV с Android 9; эта версия проверена на этом телевизоре. Часть ярлыков работает только на Xiaomi/MediaTek. Переводы сделаны ИИ без проверки носителями: исправления приветствуются.

## Авторы и лицензия
Обои созданы программой `extra/paisaje.c`. Логотип создан ИИ (Gemini). Погода: Open-Meteo. Лицензия [MIT](LICENSE).
