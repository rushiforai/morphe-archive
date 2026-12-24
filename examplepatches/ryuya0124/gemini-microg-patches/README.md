# Gemini microG patches

[日本語](#日本語) · [English](#english) · [GitHub](https://github.com/ryuya0124/gemini-microg-patches) · [GitLab](https://gitlab.com/ryuya0124/gemini-microg-patches) · [Forgejo](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches)

[![Morphe Managerに追加 / Add to Morphe Manager](docs/assets/add-to-morphe-manager.svg)](https://morphe.software/add-source?github=ryuya0124/gemini-microg-patches)

Morphe登録用JSON / Morphe source JSON · [GitLab](https://gitlab.com/ryuya0124/gemini-microg-patches/-/raw/mirror-feed/patches-bundle.json) · [Forgejo](https://forgejo.ryuya-dev.net/patches-bundle.json)

## 日本語

標準のGeminiアプリは、Samsungのセキュアフォルダ内では仕事用プロファイル向けの利用制限にかかります。このMorpheパッチ集を使うと、セキュアフォルダ内でもmicroG経由でGeminiにログインしてチャットできます。Geminiランチャー、パッチ済みGoogleアプリ、microGを同じプロファイルにインストールします。

### できること

- **microGでログインしてチャット**。通常領域やSamsungセキュアフォルダで、microGに追加したGoogleアカウントを使えます。初回に権限が必要な場合は、アプリが用途を案内します。
- **公式アプリと併用**。標準のパッチ選択でGoogleとGeminiのクローンが作成され、端末標準のGoogleアプリと並べてインストールできます。
- **Geminiの単体APKに対応**。対応版のGeminiは分割APKをそろえずにインストールできます。
- **振動を個別に切り替え**。Geminiの設定に「Geminiの振動」と「Googleアプリの振動」があります。チャットの送信や回答時の振動と、Google検索やLensの振動を別々にオン／オフにできます。
- **アプリアイコンの変更**。Morphe Manager で A・B・C・E から選べます。初期値は元のアイコンです。Gemini の「Gemini launcher icon」と Google の「Google and Gemini icons」内の「Gemini in Recents」を同じデザインにすると、ホーム画面と履歴がそろいます。Google の「G」は別に選べます。
- **Google（Morphe）のアイコンを非表示**。初期設定はオフです。Geminiの設定で切り替えると、アプリ一覧からGoogle（Morphe）だけを隠せます。初回インストール後はGemini（Morphe）を一度開いてください。
- **Google ドライブからファイルを選択**。Geminiの「＋」から「ドライブ」→「microG で開く」を選びます。ドライブ全体の読み取り専用権限を使い、選択画面ではファイル情報だけを取得します。編集権限は求めません。
- **Chat / Taskの切り替えを表示**。MorpheでGoogle APKに「Show Chat / Task switch」を追加すると、Taskを利用できるアカウントで切り替えを表示できます。
- **Geminiのオーバーレイを表示**。端末のアシスタント操作からGeminiを呼び出せます。
- **既存チャットの更新警告を軽減**。会話を続けるときにアプリの更新を促されるケースを減らします。

### インストール

1. **Morphe Manager 2.7.1以降**を用意します。Android端末でこのページの **Add to Morphe Manager** をタップし、安定版のパッチソースを追加します。
2. Google **17.86.10.ve.arm64 / 17.86.10.sa.arm64**（ベータ版）または **17.84.16.ve.arm64 / 17.84.16.sa.arm64**（安定版）の単体APKと Gemini **1.0.411.1041356000.0-release**（444）の元APKを用意し、両方を **標準のパッチ選択** で処理します。Android 12（API 31）では、GoogleはAndroid 11以降向け、Geminiは444のAndroid 9以降向けまたは10以降向けを選びます。Android 12L以降向けの444はAndroid 12では使えません。[対応APKとバリアント](docs/setup-en.md#input-versions-and-variants)
   - Gemini 444を使う場合、Managerが361を案内しても「いいえ、すでに持っています」を選んで444の元APKを指定できます。
3. 端末標準のGoogleアプリを残した状態で、使用するプロファイルにmicroG、パッチ済みGoogle、パッチ済みGeminiをインストールします。セキュアフォルダで使う場合は、3つともフォルダ内にインストールします。microGにアカウントを追加してからGemini (Morphe)を開き、案内に沿ってアカウントへのアクセスを許可します。

Google と Gemini は同じ MPP でパッチしてください。Gemini のアイコンから起動したときに Google 側のパッチが古い、または不明と表示されたら、同じ MPP で Google の元 APK を再パッチして上書きしてください。v0.3.22 以前の Google 側のパッチは「不明」と表示されます。

Geminiと同じプロファイルにmicroG REが見つからない場合は[配布ページ](https://github.com/MorpheApp/MicroG-RE/releases/latest)を、無効な場合はアプリ情報を案内します。有効な場合は起動時に最新安定版を確認し、新しい版ごとに一度だけ更新を案内します。更新は任意です。

ミラーを使う場合は、上のGitLabまたはForgejoのJSON URLを **Sources → Remote** に入力してください。MPPを手動で追加する場合は、リリースから `.mpp` を取得して **Sources → Local** で開けます。 [GitHubの安定版](https://github.com/ryuya0124/gemini-microg-patches/releases/latest) · [GitLabのリリース](https://gitlab.com/ryuya0124/gemini-microg-patches/-/releases) · [Forgejoのリリース](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches/releases)

更新時は前回と同じ署名キーを使ってください。起動・ログイン・インストールで困ったときは、詳細手順を参照してください。[セットアップ詳細（英語）](docs/setup-en.md) · [トラブルシューティング](docs/troubleshooting.md)

## English

Gemini’s work-profile restrictions limit use of the official app inside Samsung Secure Folder. These Morphe patches let you sign in and chat with Gemini inside Secure Folder using microG. Install the Gemini launcher, the patched Google app, and microG in the same Android profile.

### What the patches do

- **Sign in and chat with microG.** Use the Google account added to microG in your regular profile or Samsung Secure Folder. The app explains why it needs account access before requesting permission.
- **Install alongside the official apps.** The default selection creates separate Google and Gemini clones that can coexist with the system Google app.
- **Use a single Gemini APK.** Supported Gemini versions can be installed without their resource splits.
- **Control vibration separately.** In Gemini settings, use separate switches for Gemini vibration during chats and for Google app vibration in Search and Lens.
- **Custom app icons.** Choose A, B, C or E in Morphe Manager, or keep the original icons by default. Match “Gemini launcher icon” on Gemini with “Gemini in Recents” under “Google and Gemini icons” on Google. You can choose a separate design for the Google G.
- **Hide the Google (Morphe) icon.** Open Gemini (Morphe) once after installing. The icon is shown by default. You can hide it and restore it in Gemini settings.
- **Choose files from Google Drive.** In Gemini, select **+ → Drive → Browse with microG**. The picker requests read-only access to all Drive files and retrieves only file details. It does not request permission to edit files.
- **Show the Chat / Task switch.** Enable “Show Chat / Task switch” when patching the Google APK in Morphe. Task availability depends on your account.
- **Open the Gemini overlay** with your device’s assistant shortcut.
- **Reduce the update warning for existing chats.** The patches mitigate the “Conversation requires an update” warning that can interrupt some conversations.

### Installation

1. Use **Morphe Manager 2.7.1 or newer**. Tap **Add to Morphe Manager** at the top of this page on your Android device to add the stable patch source.
2. Patch the standalone Google APK **17.86.10.ve.arm64 / 17.86.10.sa.arm64** (beta) or **17.84.16.ve.arm64 / 17.84.16.sa.arm64** (stable) and Gemini **1.0.411.1041356000.0-release** (444) using the **default patch selection**. On Android 12 (API 31), choose the Google variant for Android 11+ and a Gemini 444 variant for Android 9+ or 10+. The 12L+ variant requires API 32. [Supported APK variants](docs/setup-en.md#input-versions-and-variants)
   - If Manager suggests Gemini 361 and you want 444, choose **No, I already have it** and select the original 444 APK.
3. Keep the system Google app installed. Install microG and both patched apps in the profile you want to use. For Secure Folder, install all three inside the folder. Add your account to microG, open Gemini (Morphe), and follow the prompts to grant account access.

Patch Google and Gemini with the same MPP. If launching Gemini from its icon shows an old or unknown Google patch version, repatch the original Google APK with the same MPP and install it over the patched Google app. Google apps patched with v0.3.22 or earlier show an unknown version.

Gemini offers to open the [microG RE release page](https://github.com/MorpheApp/MicroG-RE/releases/latest) if microG RE is missing from your profile, or App info if it is disabled. When microG RE is enabled, Gemini checks for stable updates at launch. You can dismiss the prompt for each new version. Updating is optional.

To use a mirror, paste the GitLab or Forgejo JSON URL above into **Sources → Remote**. To add an MPP manually, download the `.mpp` from a release and open it via **Sources → Local**. [Stable release on GitHub](https://github.com/ryuya0124/gemini-microg-patches/releases/latest) · [GitLab releases](https://gitlab.com/ryuya0124/gemini-microg-patches/-/releases) · [Forgejo releases](https://forgejo.ryuya-dev.net/ryuya0124/gemini-microg-patches/releases)

Keep the same signing key when updating an existing installation. See the setup guide for help with APK variants, account permissions, and optional Play Store update blocking. [Detailed setup guide](docs/setup-en.md)

## 開発 / Development

[開発ガイド / Developer guide](docs/development.md)

## Credits

[Morphe Desktop](https://github.com/MorpheApp/morphe-desktop) · [Morphe patches](https://github.com/MorpheApp/morphe-patches) · [microG](https://github.com/microg/GmsCore)

## ライセンス / License

ryuya0124 が権利を持つ独自のコードと文書は [MIT ライセンス](LICENSE) で提供します。外部からの寄稿（PR #14）と関連ソフトウェアについては[適用範囲](THIRD_PARTY_NOTICES.md)をご覧ください。

Original code and documentation owned by ryuya0124 are available under the [MIT License](LICENSE). See [license scope and third-party notices](THIRD_PARTY_NOTICES.md) for PR #14 and external software.
