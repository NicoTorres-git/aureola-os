<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <b>中文</b> · <a href="README.ja.md">日本語</a></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">简洁、开放的 Android TV 主屏幕（启动器）。</p>

![](docs/img/home.jpg)

## 功能
- 可排序和隐藏的应用栏、时钟与天气
- 六张内置壁纸，或使用自己的文件夹（内部存储或 U 盘）
- 可调节的下雪、边框、光晕和焦点动画
- 自带音量条：9 种样式
- 屏幕保护：明信片、时钟、DVD
- 控制中心：网络、存储、内存、画面、输入源
- 11 种语言
- 从列表或搜索选择城市；设置菜单有 7 种位置和 20 种样式
- 8 种天气样式，从圣诞到霓虹

## 截图
| 设置 | 控制中心 |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| 首次启动 | 语言 |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| 边框与光效 | 屏幕保护 |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| 启动画面 | 内置壁纸 |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### 设置样式
![](docs/img/styles.jpg)

### 选择城市
![](docs/img/cities.jpg)

### 天气样式
![](docs/img/weather.jpg)

## 安装
从 [Releases](https://github.com/NicoTorres-git/aureola-os/releases) **下载** `AureolaOS.apk` 并跳过第 1 步，或自行编译。

需要 JDK 17+、Android SDK（platform 36、build-tools 36.0.0）、`zip` 和 `adb`。

1. 编译。首次会在 `~/.aureola-claves` 生成签名密钥：**请妥善保存**，否则无法更新应用。
   ```sh
   sh compilar.sh
   ```
2. 在电视上开启调试并连接。
   ```sh
   adb connect TV_IP:5555
   ```
3. 安装。
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### 可选
```sh
# 设为主屏幕
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# 使用其屏幕保护
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# 使用其音量条（会**替换**无障碍服务列表）
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# 允许画面设置面板
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## 权限
网络（天气、城市搜索）、存储（壁纸、设置备份）、`WRITE_SETTINGS`（屏保时间）、`WRITE_SECURE_SETTINGS`（仅画面参数）和无障碍（绘制音量条，不读取屏幕或按键）。

## 反馈
发现问题或缺少功能？请在本仓库提交 issue。

## 项目状态
早期版本。在一台 Android 9 的小米电视上开发；此版本已在该电视上测试。部分入口仅适用于 Xiaomi/MediaTek。翻译由 AI 完成，未经母语者审校，欢迎指正。

## 致谢与许可
壁纸由 `extra/paisaje.c` 生成。标志由 AI（Gemini）制作。天气来自 Open-Meteo。[MIT](LICENSE) 许可证。
