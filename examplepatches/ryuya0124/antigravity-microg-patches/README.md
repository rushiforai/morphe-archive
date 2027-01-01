# Antigravity microG patches

[日本語](#日本語) · [English](#english)

[![Morphe Managerに追加 / Add to Morphe Manager](docs/assets/add-to-morphe-manager.svg)](https://morphe.software/add-source?github=ryuya0124/antigravity-microg-patches)

## 日本語

Android 版 Antigravity 用の Morphe パッチです。**[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** の利用を推奨しています（従来の microG RE 7.x にも対応していますが非推奨です）。安定版 **v0.4.2** では **Android 13 以降** と新しい **Morphe Manager（2.13.0 以降）** に対応し、**1 つのパッチ済み APK** が両方の MicroG に自動で対応します。パッチの適用は Android 端末だけで完結します。

### 主な特徴

- **Android 13 以降** に対応しました（元の Antigravity は Android 14 以降が必須）。Android 14 以降でもこれまで通り動作します。
- **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** に対応し、新規導入・通常利用ともに 8.0+ を推奨しています。特別な設定やパッチオプションは不要で、両方がインストールされている場合は **Morphe MicroG 8.0+ を優先**します。
- **Morphe MicroG の更新通知**に対応しています。新しいバージョンが公開されると自動で検知してアプリ内でお知らせし、そのまま Morphe MicroG の更新画面を開けます（従来の microG RE 7.x をお使いの方には通知されません）。
- 従来の **microG RE 7.x（非推奨）** にも互換対応しています。**v0.3.0 以降でパッチを適用しておけば、あとから 7.x → 8.0+ へ移行しても再パッチは不要です。** Antigravity (Morphe) を再起動すると自動で切り替わります（初回のみ 8.0+ 用のアカウントアクセス権限確認が表示されます）。※v0.2.1 以前から 8.0+ へ移行する場合は、一度最新版のパッチを適用し直してください。
- 起動からメイン画面の表示までの時間は、実測で約 6〜7 秒から **1 秒未満** に短縮されました。
- **Antigravity (Morphe)** は別アプリとしてインストールされるため、元の Antigravity と共存できます。

### 対応環境

- **Android 13 以降**
- 通常配布版の **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)**（`app.morphe.android.gms`）を推奨します。従来の **microG RE 7.x**（`app.revanced.android.gms`）も互換対応していますが**非推奨**です。専用フォークは不要です。
- Morphe Manager で選べるのは Antigravity **`2026.12.18.1048586977`** のみです。
- このバージョンなら、`arm64-v8a`（`1000000144`）や `x86_64`（`1000000145`）など、すべての ABI・バージョンコードで単体 APK と分割 APK の両方に対応します。
- Android 版 [Morphe Manager](https://morphe.software) 2.12.0 以降（2.13.0 以降推奨）、または Morphe Desktop。Android 版 2.13.0 で端末上のパッチ適用と生成したアプリの起動を確認しました。

### Android での導入手順

アプリ本体は配布していません。対象バージョンの APK を未改変の状態でご用意ください。分割 APK の場合は、同じインストールで使われたファイル一式が必要です。

1. Android 端末に [Morphe Manager](https://morphe.software) と **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** をインストールし、有効にします（※従来の microG RE 7.x も動作しますが非推奨です）。
2. 端末でこのページ上部の **Add to Morphe Manager** をタップして、パッチの配布元を登録します。
3. Morphe Manager で Antigravity `2026.12.18.1048586977` を選び、用意した APK を開きます。
4. **Antigravity microG support** が選択されていることを確認し、パッチを適用して、生成されたアプリをインストールします。
5. **Antigravity (Morphe)** を開き、初回の案内に従ってアカウントへのアクセスを許可します。
6. **Sign In** をタップし、表示された画面で Google アカウントを選択または追加して、案内に従います。

起動後の約 5 秒間はバックグラウンドで初期化が続きます。その間に最初の通信を行うと数秒待つことがありますが、初期化が終わると通信は自動で始まります。Morphe MicroG 8.0 でのプッシュ通知の受信は今後の確認予定です。

### ダウンロード（v0.4.2）

[MPP をダウンロード](https://github.com/ryuya0124/antigravity-microg-patches/releases/download/v0.4.2/antigravity-microg-patches-0.4.2.mpp) · [リリースページ](https://github.com/ryuya0124/antigravity-microg-patches/releases/tag/v0.4.2) · [Morphe 用 JSON](https://github.com/ryuya0124/antigravity-microg-patches/releases/download/v0.4.2/patches-bundle.json)

手動で登録する場合は、MPP ファイルを読み込むか、**Morphe 用 JSON** のリンクをコピーして配布元に追加します。Morphe Desktop でも MPP を読み込んでパッチを適用できます。

[検証結果と起動時間](TESTING.md) · [ビルドと開発手順](DEVELOPMENT.md)

本プロジェクトは非公式で、Google とは関係ありません。

---

## English

This Morphe patch lets you run Antigravity on Android. **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** is recommended (legacy microG RE 7.x is still supported for compatibility, but deprecated). The **v0.4.2** stable release supports **Android 13 and later** and is optimized for **Morphe Manager 2.13.0+**, while **one patched APK** automatically works with both MicroG versions. You can apply the patch entirely on Android.

### Features

- **Supports Android 13 and later** (the original app requires Android 14+). Behavior on Android 14+ is unchanged.
- Supports **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** (recommended for new setups and ongoing use). No special settings or patch options are needed—if both are installed, **Morphe MicroG 8.0+ takes priority**.
- **Morphe MicroG update notifications**: automatically checks for newer Morphe MicroG releases without hardcoded version numbers and prompts in-app to open Morphe MicroG's updater (legacy microG RE 7.x users are never notified).
- Legacy **microG RE 7.x (deprecated)** remains supported for compatibility. **Once patched with v0.3.0 or later, you won't need to repatch when upgrading from 7.x to 8.0+ later.** Restart Antigravity (Morphe) to switch automatically (a one-time permission prompt for 8.0+ will appear). *If you are upgrading from v0.2.1 or earlier, patch once with the latest release first.*
- The main screen opens in **under a second**, down from about 6–7 seconds.
- **Antigravity (Morphe)** installs alongside the original Antigravity app.

### Requirements

- **Android 13 or later**
- Use a standard release of **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** (`app.morphe.android.gms`, recommended). Legacy **microG RE 7.x** (`app.revanced.android.gms`) is still supported for compatibility, but **deprecated**. No custom fork is required.
- Morphe Manager only lets you select Antigravity **`2026.12.18.1048586977`**.
- This version supports standalone and split APKs for any ABI and version code, including `arm64-v8a` (`1000000144`) and `x86_64` (`1000000145`).
- [Morphe Manager](https://morphe.software) 2.12.0 or later for Android (2.13.0+ recommended), or Morphe Desktop. We applied the patch directly on Android with Morphe Manager 2.13.0 and successfully launched the resulting app.

### Setup on Android

We do not distribute the app. Supply your own unmodified standalone APK or a complete set of split APKs from a single installation of the supported version.

1. Install [Morphe Manager](https://morphe.software) and **[Morphe MicroG 8.0+](https://github.com/MorpheApp/morphe-microg/releases)** on your Android device and enable MicroG *(legacy microG RE 7.x also works, but is deprecated)*.
2. On your device, tap **Add to Morphe Manager** at the top of this page to register the patch source.
3. In Morphe Manager, select Antigravity `2026.12.18.1048586977` and open your APK.
4. Make sure **Antigravity microG support** is selected, apply the patch, and install the resulting app.
5. Open **Antigravity (Morphe)** and follow the first-launch prompts to grant account access.
6. Tap **Sign In**, select or add a Google account on the screen that opens, and follow the prompts.

Initialization continues in the background for about 5 seconds after launch. The first network request during that time may wait a few seconds and then proceed automatically. Push notifications on Morphe MicroG 8.0+ are still being verified.

### Downloads (v0.4.2)

[Download MPP](https://github.com/ryuya0124/antigravity-microg-patches/releases/download/v0.4.2/antigravity-microg-patches-0.4.2.mpp) · [Release page](https://github.com/ryuya0124/antigravity-microg-patches/releases/tag/v0.4.2) · [Morphe JSON](https://github.com/ryuya0124/antigravity-microg-patches/releases/download/v0.4.2/patches-bundle.json)

For manual setup, import the MPP file or copy the **Morphe JSON** link and add it as a patch source. You can also import the MPP file in Morphe Desktop and apply the patch there.

[Test results and startup times](TESTING.md) · [Build and development guide](DEVELOPMENT.md)

This is an unofficial project with no affiliation to Google.

## 開発を応援する / Support development

このプロジェクトが役に立ったら、[GitHub Sponsors](https://github.com/sponsors/ryuya0124) で開発を応援していただけるとうれしいです。

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![開発を応援する / Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
