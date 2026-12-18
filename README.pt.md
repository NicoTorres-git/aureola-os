<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <b>Português</b> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">Uma tela inicial (launcher) calma e aberta para Android TV.</p>

![](docs/img/home.jpg)

## Recursos
- Fileira de apps que você pode ordenar e ocultar, relógio e clima
- Seis planos de fundo incluídos ou sua própria pasta (memória interna ou USB)
- Neve, bordas, brilho e animações ajustáveis
- Barra de volume própria: 9 modelos
- Protetores de tela: Cartão-postal, Relógio, DVD
- Central de controle: rede, armazenamento, memória, imagem, entradas
- 11 idiomas
- Cidade por lista ou busca, e menu de ajustes com 7 posições e 20 estilos
- 8 estilos para o clima, do natalino ao neon

## Capturas
| Ajustes | Central de controle |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| Primeira execução | Idiomas |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| Bordas e luz | Protetor de tela |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| Tela de carregamento | Fundos incluídos |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### Estilos dos ajustes
![](docs/img/styles.jpg)

### Escolher cidade
![](docs/img/cities.jpg)

### Estilos do clima
![](docs/img/weather.jpg)

## Instalação
**Baixe** `AureolaOS.apk` em [Releases](https://github.com/NicoTorres-git/aureola-os/releases) e pule o passo 1, ou compile.

Você precisa de JDK 17+, Android SDK (platform 36, build-tools 36.0.0), `zip` e `adb`.

1. Compile. A primeira vez cria sua chave em `~/.aureola-claves`: **guarde-a**, sem ela não dá para atualizar o app.
   ```sh
   sh compilar.sh
   ```
2. Ative a depuração na TV e conecte.
   ```sh
   adb connect TV_IP:5555
   ```
3. Instale.
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### Opcional
```sh
# Usar como tela inicial
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# Usar o protetor de tela
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# Usar a barra de volume (**substitui** a lista de serviços de acessibilidade)
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# Permitir o painel de imagem
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## Permissões
Internet (clima e busca de cidade), armazenamento (fundos e cópia dos ajustes), `WRITE_SETTINGS` (tempo do protetor), `WRITE_SECURE_SETTINGS` (só valores de imagem) e acessibilidade (desenha o volume; não lê a tela nem as teclas).

## Feedback
Algo falha ou faz falta? Abra uma issue neste repositório.

## Estado do projeto
Versão inicial. Desenvolvida numa Xiaomi Mi TV com Android 9; esta versão foi testada nessa TV. Alguns atalhos são específicos de Xiaomi/MediaTek. Traduções feitas com IA, sem revisão nativa: correções são bem-vindas.

## Créditos e licença
Fundos gerados por `extra/paisaje.c`. Logo criado com IA (Gemini). Clima por Open-Meteo. Licença [MIT](LICENSE).
