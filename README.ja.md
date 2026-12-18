<p align="center"><a href="README.md">English</a> · <a href="README.es.md">Español</a> · <a href="README.pt.md">Português</a> · <a href="README.fr.md">Français</a> · <a href="README.de.md">Deutsch</a> · <a href="README.it.md">Italiano</a> · <a href="README.nl.md">Nederlands</a> · <a href="README.pl.md">Polski</a> · <a href="README.ru.md">Русский</a> · <a href="README.zh.md">中文</a> · <b>日本語</b></p>

<p align="center"><img src="docs/img/logo.png" width="130" alt="Aureola OS"></p>
<h1 align="center">Aureola OS</h1>
<p align="center">落ち着いたオープンな Android TV 用ホーム画面（ランチャー）。</p>

![](docs/img/home.jpg)

## 機能
- 並べ替え・非表示ができるアプリ列、時計と天気
- 内蔵の壁紙 6 枚、または自分のフォルダ（内部ストレージ／USB）
- 雪、枠、光、フォーカス動作を変更可能
- 独自の音量バー：9 デザイン
- スクリーンセーバー：ポストカード、時計、DVD
- コントロールセンター：ネットワーク、ストレージ、メモリ、映像、入力
- 11 言語
- 都市は一覧か検索で選択。設定メニューは 7 つの位置と 20 のスタイル
- クリスマスからネオンまで、8 種の天気スタイル

## スクリーンショット
| 設定 | コントロールセンター |
|---|---|
| ![](docs/img/settings.jpg) | ![](docs/img/control.jpg) |

| 初回起動 | 言語 |
|---|---|
| ![](docs/img/welcome.jpg) | ![](docs/img/languages.jpg) |

| 枠と光 | スクリーンセーバー |
|---|---|
| ![](docs/img/borders.jpg) | ![](docs/img/screensaver.jpg) |

| 起動画面 | 内蔵の壁紙 |
|---|---|
| ![](docs/img/boot.jpg) | ![](docs/img/wallpapers.jpg) |

### 設定のスタイル
![](docs/img/styles.jpg)

### 都市の選択
![](docs/img/cities.jpg)

### 天気のスタイル
![](docs/img/weather.jpg)

## インストール
[Releases](https://github.com/NicoTorres-git/aureola-os/releases) から `AureolaOS.apk` を**ダウンロード**すれば手順 1 は不要です。自分でビルドもできます。

JDK 17 以上、Android SDK（platform 36、build-tools 36.0.0）、`zip`、`adb` が必要です。

1. ビルドします。初回に署名キーが `~/.aureola-claves` に作られます。**必ず保管してください**。ないと更新できません。
   ```sh
   sh compilar.sh
   ```
2. テレビでデバッグを有効にして接続します。
   ```sh
   adb connect TV_IP:5555
   ```
3. インストールします。
   ```sh
   adb install -r -g build/AureolaOS.apk
   ```

### 任意
```sh
# ホーム画面にする
adb shell cmd package set-home-activity org.aureolaos.launcher/.Inicio
# スクリーンセーバーを使う
adb shell settings put secure screensaver_components org.aureolaos.launcher/.Salvapantallas
adb shell appops set org.aureolaos.launcher WRITE_SETTINGS allow
# 音量バーを使う（ユーザー補助サービス一覧を**置き換えます**）
adb shell settings put secure enabled_accessibility_services org.aureolaos.launcher/org.aureolaos.launcher.Volumen
adb shell settings put secure accessibility_enabled 1
# 映像パネルを許可する
adb shell pm grant org.aureolaos.launcher android.permission.WRITE_SECURE_SETTINGS
```

## 権限
インターネット（天気、都市検索）、ストレージ（壁紙、設定の保存）、`WRITE_SETTINGS`（開始時間）、`WRITE_SECURE_SETTINGS`（映像の値のみ）、ユーザー補助（音量バーの描画。画面やキーは読みません）。

## フィードバック
不具合やご要望は、このリポジトリの issue へ。

## 開発状況
初期版です。Android 9 の Xiaomi Mi TV で開発しました。この版はそのテレビで動作確認済みです。一部のショートカットは Xiaomi/MediaTek 専用です。翻訳は AI によるもので、ネイティブの確認はしていません。修正を歓迎します。

## クレジットとライセンス
壁紙は `extra/paisaje.c` で生成。ロゴは AI（Gemini）で作成。天気は Open-Meteo。[MIT](LICENSE) ライセンス。
