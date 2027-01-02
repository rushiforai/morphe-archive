<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-dark.svg">
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner-light.svg">
  <img alt="Ayufa Patches" src=".github/assets/banner-dark.png" width="540">
</picture>

<br>

Morphe 向けの個人パッチ集です。広告を消したり、細かい使い勝手を整えたりしています。

<br>

<a href="https://morphe.software/add-source?github=Ayufa/ayufa-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Morphe に追加" height="48">
</a>

<br>
<br>

[English](README.md) &nbsp;/&nbsp; **日本語** &nbsp;·&nbsp; [Releases](https://github.com/Ayufa/ayufa-patches/releases) &nbsp;·&nbsp; [Changelog](CHANGELOG.md) &nbsp;·&nbsp; [Issues](https://github.com/Ayufa/ayufa-patches/issues) &nbsp;·&nbsp; [Sponsors](https://github.com/sponsors/Ayufa)

</div>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

> 公式の [Morphe パッチ](https://github.com/MorpheApp/morphe-patches) ではなく、個人が趣味で作っているものです。自分の端末で動作確認していますが、すべての環境での動作は保証できません。

## 使い方

1. 上の **Add to Morphe** から、このリポジトリを Morphe のパッチソースに追加する
2. 下の表にある**対応バージョンの APK** を用意する（バージョン違いは非対応）
3. 使いたいパッチを選んで適用する（本家パッチは不要・単体で動作）

## 対応アプリ

| アプリ | バージョン | パッチ数 |
| :--- | :---: | :---: |
| **Simeji** | `24.0.1` | 15 |
| **Kakao Talk** | `26.10.1` | 79 |
| **Twitch** | `32.5.0` | 31 |
| **Yahoo!乗換案内** | `8.6.2` | 2 |

<sub>※ ほかに汎用パッチ（Disable Sentry telemetry）を 1 件含みます。</sub>

<sub>バージョンは「対応アプリ数.新機能.不具合」の形式です（4 アプリなら `4.0.0`、新機能は真ん中、不具合は末尾、新アプリは先頭が増えます）。</sub>

### メモ・注意点

**Simeji (`24.0.1`)**
- 「アプリ内設定画面を追加」を当てると、Simeji の **設定タブ一番下** に「Ayufaパッチ設定」が出て、再パッチなしでオン／オフできます（初期値は VIP 偽装のみオフ）。
- 24.0.1 では「変換エンジンの署名検証を回避」を有効にしてください（オフだと変換候補が出ません）。
- Google アカウントでログインするには、MicroG RE 8.0 以降をインストールし、「MicroG で Google ログイン」を有効にしてパッチしてください（このパッチは初期状態でオンです）。Baidu アカウント（ID／パスワード）はそのまま使えます。
- 「VIPを偽装」で動くのは端末内で完結する機能だけです（クラウドきせかえ・バックアップ・翻訳・AI 枠などサーバー判定の特典は使えません）。

**Kakao Talk (`26.10.1`)**
- チャット・オープンチャット・プロフィール・広告／テレメトリ周りなど 79 件。詳細は下のパッチ一覧から確認できます。

**Twitch (`32.5.0`)**
- `Ayufa Twitch settings` を当てると、Twitch の設定画面に「Ayufa設定」が追加されます。各機能のオン／オフや広告回避の状態確認、サーバーURLの変更をアプリ内から行え、表示言語は端末に合わせて自動で切り替わります（10言語・手動切替も可）。
- 広告回避（`Turbo playlist proxy`）は、追加のサーバーなしで端末内だけでライブ配信の広告を飛ばします。通常は画質を落とさずに広告部分だけ別の映像に差し替え、うまくいかないときは 360p の予備リレーに切り替えます。自前のプロキシサーバーを使う設定もあり、`Auto fallback relay` を一緒に当てると、サーバーが使えないときは自動で端末内の方式に切り替わり、復旧すると元に戻ります。現在の状態は「Ayufa設定」またはリロードボタンの長押しで確認できます。
- 31 個のパッチを個別に選んで適用できます。主な機能は、広告ブロック、チャンネルポイント／Drops の自動受け取り、7TV エモート、チャットの制限通知・削除済みメッセージの表示・伏字の解除・タイムスタンプ、ネイティブプレイヤー、バックグラウンド音声再生、長押し 2 倍速、リロードボタン、共有／クリップ／キャスト／プロモーション非表示、ランキングや空のヘッダー帯の非表示、ホームの「＋」ボタン非表示、起動時のタブ選択、視聴者数の正確な表示、更新通知の抑止などです（配布形式は APKM）。
- チャットの制限表示（フォロワー限定・スローモードなど）は、配信を開いたときだけチャット入力欄の上に表示され、しばらくすると入力欄へ収まります。情報アイコンから詳しい内容を確認できます。Twitch 標準の制限ラベルは重複するので非表示にしています。
- 7TV エモートの表示、削除されたコメントのハイライト、伏字にされた文字の元テキスト表示、空のグレーの帯の非表示、ホームの「＋」ボタン非表示も追加しています（いずれも「Ayufa設定」からオン／オフ可能）。

**Yahoo!乗換案内 (`8.6.2`)**
- バナー・ネイティブ広告、全画面オーバーレイ広告、LY 連携モーダルを消します。動画広告は対象外です（配布形式は分割 APK）。

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

## パッチ一覧

<!-- PATCHES_START -->
> **[v4.3.1](https://github.com/Ayufa/ayufa-patches/releases/tag/v4.3.1)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;128 patches total
<details>
<summary>📦 Twitch&nbsp;&nbsp;•&nbsp;&nbsp;31 patches</summary>
<br>

**Package name:** `tv.twitch.android.app`

**🎯 Supported versions:**

| 32.5.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [7TV emotes](#7tv-emotes) | 7TV のグローバルエモートと視聴中チャンネルのエモート名を、ライブチャット内で画像に置き換えて表示します。 |  |
| [Auto fallback relay](#auto-fallback-relay) | プライマリのプロキシサーバーが使えないとき、端末内の予備リレーへ自動で切り替えます。サーバーが復旧すると自動で戻ります。 |  |
| [Auto-claim Drops](#auto-claim-drops) | チャンネル通知に受け取り可能な Drops が表示されたら自動で受け取ります。 |  |
| [Auto-claim channel points](#auto-claim-channel-points) | チャットにボーナス宝箱が表示されたら、チャンネルポイントを自動で受け取ります。 |  |
| [Ayufa Twitch settings](#ayufa-twitch-settings) | Twitch の設定画面に「Ayufa設定」を追加します。各機能のオン／オフや広告回避の状態確認、サーバーURLの変更をアプリ内から行え、表示言語は端末に合わせて自動で切り替わります（10言語・手動切替も可）。 |  |
| [Background audio](#background-audio) | 配信を離れたときのバックグラウンド音声再生の設定（常に再生／ヘッドホン・スピーカー接続時／オフ）を変更します。 |  |
| [Block display & tracker ads](#block-display-tracker-ads) | ディスプレイ広告・フィード広告・音声広告・トラッカーなどの広告リクエストをブロックします。 |  |
| [Block update prompts](#block-update-prompts) | アプリの更新通知ダイアログを非表示にします。 |  |
| [Chat restriction notices](#chat-restriction-notices) | フォロワー限定・サブスク限定・エモート限定・スローモードなどのチャット制限を、チャット入力欄の上に通知として表示します。情報アイコンから詳細を確認できます。 |  |
| [Chat timestamps](#chat-timestamps) | ライブチャットの各メッセージの前に送信時刻を表示します。 |  |
| [Decline client-side ads](#decline-client-side-ads) | クライアント側の動画広告リクエストを拒否して、Twitch が広告を挿入しないようにします。 |  |
| [Hide Bits buttons](#hide-bits-buttons) | チャットの「ビッツを購入」ボタンを非表示にします。 |  |
| [Hide Cast button](#hide-cast-button) | プレイヤー画面のキャストボタンを非表示にします。 |  |
| [Hide Clip button](#hide-clip-button) | ライブ配信・VOD／クリップ・縦画面のクリップボタンを非表示にします。 |  |
| [Hide Share button](#hide-share-button) | ライブ配信・VOD／クリップ・縦画面の共有ボタンを非表示にします。 |  |
| [Hide content classification notices](#hide-content-classification-notices) | コンテンツ分類ラベル（「一部の視聴者向け」など）や、成熟したコンテンツの警告を非表示にします。 |  |
| [Hide empty chat header band](#hide-empty-chat-header-band) | ランキング欄などに表示する内容がないとき、チャット上部に出る空のグレーの帯を非表示にします。 |  |
| [Hide gift & Turbo promotions](#hide-gift-turbo-promotions) | 配信画面のギフト・アップグレード・Turbo などの案内を非表示にします（Subscribe ボタンは残ります）。 |  |
| [Hide home create button](#hide-home-create-button) | ホーム画面の下部中央にある「＋」ボタンを非表示にします。 |  |
| [Hide leaderboards](#hide-leaderboards) | チャット上のギフト・チア・クリップのランキングを非表示にします。 |  |
| [Highlight deleted messages](#highlight-deleted-messages) | 「削除されたメッセージを表示」で残したコメントに、薄い赤の背景を付けて目立たせます。 |  |
| [Hold for 2x speed](#hold-for-2x-speed) | アーカイブ動画（VOD）やクリップを長押ししている間だけ 2 倍速で再生します。指を離すと元の速度に戻ります。 |  |
| [Ignore chat clears](#ignore-chat-clears) | チャットが一括で消去されても、表示中の履歴を残します。 |  |
| [Native player for live streams](#native-player-for-live-streams) | ライブ配信を Twitch のネイティブプレイヤーで再生するようにします。ネイティブの操作や他のパッチがライブ配信でも使えるようになります。 |  |
| [Reveal censored messages](#reveal-censored-messages) | Twitch のチャットフィルターで伏字にされたメッセージの元の文字を表示します。 |  |
| [Show deleted messages](#show-deleted-messages) | 削除されたチャットメッセージを、取り消し線付きで残します。 |  |
| [Show exact counts](#show-exact-counts) | 視聴者数・フォロワー数を「24.2K」ではなく「24,213」のように省略せず表示します。 |  |
| [Show reload stream button](#show-reload-stream-button) | プレイヤーのミュートボタンの横にリロードボタンを追加し、ワンタップで配信や VOD を再読み込みできるようにします。 |  |
| [Startup tab](#startup-tab) | Twitch を起動したときに最初に開く画面（ホーム／ブラウズ／フォロー中／アクティビティ）を選べます。 | • Startup Tab |
| [Suppress player tooltips](#suppress-player-tooltips) | プレイヤーをタップしたときに出るツールチップやヒントを非表示にします。 |  |
| [Turbo playlist proxy](#turbo-playlist-proxy) | 端末内だけでライブ配信の広告を回避します。通常は画質を落とさずに広告部分だけ差し替え、うまくいかないときは 360p の予備リレーに切り替えます。自前のプロキシサーバーを使う設定も可能です。 | • Turbo Proxy Server URL |

</details>

<details>
<summary>📦 Simeji&nbsp;&nbsp;•&nbsp;&nbsp;15 patches</summary>
<br>

**Package name:** `com.adamrocker.android.input.simeji`

**🎯 Supported versions:**

| 24.0.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [AIアシスタントのアイコンを非表示](#ai) | キーボード右上に表示されるロボット（AIアシスタント）のアイコンと吹き出しメッセージを非表示にします。アイコンがあった一番上の帯も畳むので、空の帯は残りません。入力・変換には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [MicroG で Google ログイン](#microg-google) | Google Play サービスの代わりに MicroG RE を使って、Google アカウントで Simeji にログインできるようにします。MicroG RE 8.0 以降がインストールされている必要があります。 |  |
| [VIPを偽装](#vip) | 端末内のVIP判定を有効化します。ツールバーのカスタマイズや自作きせかえのVIPパーツなど、端末内で完結する機能が使えるようになります。クラウドきせかえ・クラウド定型文・AIチャットなど、サーバー側で判定される特典は使えません。有効・無効はアプリ内設定（Ayufaパッチ設定）で切り替えます（初期値はオフです）。 |  |
| [VIP案内画面をブロック](#vip) | VIPの案内画面を開かないようにします。注意: この画面はアプリ内のサブスクリプション購入画面も兼ねているため、ブロック中はアプリ内から契約できなくなります。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [アプリ内設定画面を追加](#) | Simeji の設定タブの一覧に「Ayufaパッチ設定」の入口を追加します。各 Simeji パッチの有効・無効や VIP偽装を、再パッチなしでアプリ内から切り替えられるようになります。他の Simeji パッチを切り替えるには、このパッチの適用が必要です（未適用の場合は各パッチの初期値どおりに動作します）。 |  |
| [カーソル移動パッド用リソース](#) | 「コントロールパネルにカーソル移動を追加」がツールバー設定に項目を表示するために必要な文字列とアイコンを、アプリに追加します。このパッチ単体では何も変わりません。 |  |
| [コントロールパネルにカーソル移動を追加](#) | コントロールパネルのツールバーカスタマイズに「カーソル移動」の項目を追加します（iPhone版 Simeji のカーソルキーと同じ機能です）。ツールバー設定で配置すると、他の項目と同じように並び替えられます。置いた項目を押したまま左右にスライドすると、スライドした分だけテキストのカーソルが左右に動きます。日本語の変換中に使うと、方向キーと同じく文節の移動になります。 |  |
| [プッシュポップアップを無効化](#) | プッシュキャンペーンのポップアップダイアログを表示しなくします。通常の通知には影響しません。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [プロモーションを非表示](#) | 全画面のプロモーション画面（キャンペーンやアップセルのページ）を開かないようにします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [ポイント入口を非表示](#) | ポイントストアやキャンペーンへの入口となる Simejiポイントの入口を非表示にします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [レビュー依頼を無効化](#) | Google Play の評価依頼を無効化します。Simeji 独自のガイドダイアログと、Play のアプリ内レビューの両方が対象です。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [変換エンジンの署名検証を回避](#) | Simeji 22.6 以降のネイティブ変換エンジン（libbaiduime.so）が再署名ビルドで初期化を拒否し変換候補が出なくなる問題を回避します。Simeji 24.0.1 をパッチして使う場合はこのパッチを有効にしてください。 |  |
| [広告を非表示](#) | Simeji の広告（候補欄の広告、ストア入口の全画面広告、Webキャンペーンのポップアップ）を非表示にします。リワード広告もブロックします。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |
| [解析レポートを無効化](#) | Simeji の利用状況イベント送信を止めます。AppsFlyer 向けの入口と、自社統計の送信処理が、アプリ内設定（Ayufaパッチ設定）のトグルがオンの間だけ無効になります。統計モジュールの初期化には触りません（キーボード表示時に設定オブジェクトを参照するため、潰すとキーボードが落ちます）。 |  |
| [解約時の引き止め画面をスキップ](#) | VIPサブスクリプション解約時に表示される引き止め画面をスキップし、そのまま解約フローへ進みます。有効・無効はアプリ内設定（Ayufaパッチ設定）でいつでも切り替えられます。 |  |

</details>

<details>
<summary>📦 Kakao Talk&nbsp;&nbsp;•&nbsp;&nbsp;79 patches</summary>
<br>

**Package name:** `com.kakao.talk`

**🎯 Supported versions:**

| 26.10.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Add Packet Handler](#add-packet-handler) | Adding the Loco Packet Handler allows external applications to handle the app's packets, which may compromise security.<br>Conflicts may occur on some systems. |  |
| [Add Pine Lib](#add-pine-lib) | add libpine.so to the app's native libraries |  |
| [Add settings resources](#add-settings-resources) | Adds Morphe settings layout resources to the app. |  |
| [Add settings tab](#add-settings-tab) | Adds a settings tab to the app. |  |
| [Allow Hide on Any Chat](#allow-hide-on-any-chat) | Users with hiding privileges can hide any chat, including their own messages. |  |
| [Allow Open Chat Managers To Block Members](#allow-open-chat-managers-to-block-members) | Shows the personal block button for eligible members alongside Open Chat host actions. |  |
| [Allow custom profile images](#allow-custom-profile-images) | Adds a photo picker and adjustable images to the custom profile editor. |  |
| [Allow direct thread reply editing](#allow-direct-thread-reply-editing) | Shows the edit action when long-pressing your own thread replies in the main chat. |  |
| [Allow invisible characters](#allow-invisible-characters) | Stops zero width and other invisible characters from being stripped out of the chat input and out of the messages shown in a chat room. |  |
| [Allow open chat media bundle](#allow-open-chat-media-bundle) | Removes the open chat restriction that stops webp, gif and other media from being bundled into a single multi-photo message. |  |
| [Allow profile media download](#allow-profile-media-download) | Adds the save option of the profile media viewer to the profile pictures and background images of other people. |  |
| [Allow reply to feed](#allow-reply-to-feed) | Adds a setting to allow swiping feed messages to reply, or to comment where chat room comments are enabled. |  |
| [Always Show Kick Button](#always-show-kick-button) | Always shows the kick button in group member management. |  |
| [Block reactions on deleted or hidden messages](#block-reactions-on-deleted-or-hidden-messages) | Stops reactions, including the double tap gesture, from being sent on messages that the server considers deleted or hidden and that are only still visible because they are kept by a patch. |  |
| [Block replies on deleted or hidden messages](#block-replies-on-deleted-or-hidden-messages) | Stops the swipe gesture, and any reply or comment send, from targeting messages that the server considers deleted or hidden and that are only still visible because they are kept by a patch. |  |
| [Bypass Moat check](#bypass-moat-check) | Adds a setting to prevent KakaoPay Moat initialization, network requests, scans, security information sharing, telemetry, and force-off reports while returning benign integrity results. Payments on a modified build are still risky. |  |
| [Bypass input mention limit in non-multichat](#bypass-input-mention-limit-in-non-multichat) | Bypass the limit of input mentions in non-multichat rooms |  |
| [Change model](#change-model) | Changes the device model to supporting subdevice features | • Brand<br>• Manufacturer<br>• Model<br>• Device<br>• Product<br>• Board<br>• Hardware<br>• CPU ABI<br>• SoC manufacturer<br>• SoC model<br>• Fingerprint<br>• Build ID<br>• Display<br>• Build type<br>• Tags |
| [Change package name](#change-package-name) | Appends ".revanced" to the package name by default. For KakaoTalk only | • Package name<br>• Update permissions<br>• Update providers |
| [Custom branding](#custom-branding) | Customize app branding (name) | • Custom app name |
| [Default external browser](#default-external-browser) | Sets the default external browser for KakaoTalk to the system's default browser. |  |
| [Disable 300+ unread limit](#disable-300-unread-limit) | Always show the real unread count instead of '300+' in chatroom list |  |
| [Disable 99 unread limit](#disable-99-unread-limit) | Skip the 99-cap so unread count shows full value |  |
| [Disable AdFit environment detection](#disable-adfit-environment-detection) | Stops the AdFit ad SDK from reporting a root or emulator verdict to its telemetry and ad request endpoints. |  |
| [Disable ChatRoomAdController](#disable-chatroomadcontroller) | Disables the open-link chat room BizBoard ad controller. |  |
| [Disable Collapse Button](#disable-collapse-button) | Disable collapse button on OpenChatList |  |
| [Disable Community Tab](#disable-community-tab) | Disables Community Tab |  |
| [Disable Friend Feed tab](#disable-friend-feed-tab) | Adds an option to replace the Friend Feed tab with the classic Friends tab. |  |
| [Disable Friend Lists ad](#disable-friend-lists-ad) | Disables the friend tab BizBoard and global-region ads in KakaoTalk. |  |
| [Disable OpenChat feed ad](#disable-openchat-feed-ad) | Disables the OpenChat tab feed ad load and render paths. |  |
| [Disable Pay banner ad](#disable-pay-banner-ad) | Disables the KakaoPay banner ad load and render paths. |  |
| [Disable S2Event](#disable-s2event) | Disables Tracker |  |
| [Disable SDK Tracker](#disable-sdk-tracker) | Disables the SDK Tracker in KakaoTalk. |  |
| [Disable SSL pinning](#disable-ssl-pinning) | Adds a debug option to inspect OkHttp and WebView HTTPS traffic using an installed proxy CA certificate. |  |
| [Disable Sentry](#disable-sentry) | Disables Sentry error reporting in KakaoTalk. |  |
| [Disable ShortForm ad](#disable-shortform-ad) | Disables the shortform ad load and render paths. |  |
| [Disable Talk Share Log](#disable-talk-share-log) | Disable talk share log |  |
| [Disable abuse detection report](#disable-abuse-detection-report) | Answers the startup and login integrity challenge with an empty token and a benign Play Integrity failure code instead of a Google-signed token that would expose the re-signed certificate. The report itself is still sent, so the client does not go conspicuously silent on the server's nonce the way suppressing it entirely would. |  |
| [Disable chat room list ad](#disable-chat-room-list-ad) | Disables chat room list and Call filter ads, including reserved ad rows. |  |
| [Disable navigation bar animation](#disable-navigation-bar-animation) | Adds an option to enter chats without transition delays and show the bottom bar immediately on return. |  |
| [Disable open chat room comments](#disable-open-chat-room-comments) | Adds a setting to disable comments in open chat rooms. |  |
| [Disable verifying signature](#disable-verifying-signature) | Disables the signature verification check that prevents the app from running. |  |
| [Enable Markdown](#enable-markdown) | Render plain text messages with markdown-style formatting. |  |
| [Enable send big text](#enable-send-big-text) | Allows sending big text messages in KakaoTalk. |  |
| [Force enable debug mode](#force-enable-debug-mode) | Enables debug mode in the app. |  |
| [Force enable emoticon plus feature](#force-enable-emoticon-plus-feature) | Force enable emoticon plus feature (Unpurchased emoticon can be sent once per day) |  |
| [Ghost Mode](#ghost-mode) | Adds options to hide your typing status and to keep chats from being marked as read. |  |
| [Hide More tab Game tab](#hide-more-tab-game-tab) | Hides the Game tab from the More tab. |  |
| [Hide More tab components](#hide-more-tab-components) | Adds options to hide components from the More tab. |  |
| [Hook Package Manager](#hook-package-manager) | Hooks the Package Manager to bypass integrity checks. |  |
| [Ignore forward restriction](#ignore-forward-restriction) | Ignores the restrictions that stop messages such as KakaoLink from being forwarded to another chatroom. |  |
| [Open chat member memo](#open-chat-member-memo) | Adds a private memo to open chat members, shown on their profile and next to their nickname. |  |
| [Open profile from open chat feed](#open-profile-from-open-chat-feed) | Opens open chat member profiles from join and leave feed messages. |  |
| [Override feature flag](#override-feature-flag) | Overrides the feature flag to enable the feature. | • Feature flag overrides |
| [Register settings activity](#register-settings-activity) | Registers the Morphe settings activity in the app manifest. |  |
| [Remove BizBoard ads](#remove-bizboard-ads) | Removes the BizBoard ad by forcing its dimensions to 0x0 and visibility to GONE in onMeasure. |  |
| [Remove More tab ad](#remove-more-tab-ad) | Removes the ad from the More tab. |  |
| [Remove OpenLink chat room list ad](#remove-openlink-chat-room-list-ad) | Removes the OpenLink chat room list ad. |  |
| [Remove Short-form Tab](#remove-short-form-tab) | Removes the Short-form tab from the now screen. |  |
| [Remove feed ad](#remove-feed-ad) | Removes the feed ad from the app. |  |
| [Remove focus ad](#remove-focus-ad) | Removes the focus ad from the app. |  |
| [Remove local connect tab](#remove-local-connect-tab) | Adds an option to remove the local connect tab from the bottom navigation bar. |  |
| [Remove native ad](#remove-native-ad) | Removes the native ad from the app. |  |
| [Remove shop tab](#remove-shop-tab) | Adds an option to remove the shop tab from the bottom navigation bar. |  |
| [Remove tab banner ads](#remove-tab-banner-ads) | Removes main tab banners and disables AdFit talk banners. |  |
| [Restore keyword notification log](#restore-keyword-notification-log) | Restores the removed keyword notification collection view along with its chat list entry. |  |
| [Show chatroom channel ID](#show-chatroom-channel-id) | Shows the channel ID in chatroom settings and copies it when tapping the chat side title. |  |
| [Show deleted, hidden, or edited messages](#show-deleted-hidden-or-edited-messages) | Allows you to see deleted, hidden, and edited message history in chat logs. | • Deleted color<br>• Hidden color |
| [Show message details](#show-message-details) | Adds a long-press action to inspect the complete ChatLog object, including inherited and message-specific fields, as JSON. |  |
| [Show message read receipts](#show-message-read-receipts) | Shows the members who have or have not read each chat message. |  |
| [Show messages restricted to mobile](#show-messages-restricted-to-mobile) | Shows the content of AlimTalk, Leverage and Universal messages that are replaced with a placeholder asking to open them on mobile while signed in on a sub device. |  |
| [Show who hid messages or removed members](#show-who-hid-messages-or-removed-members) | Shows the nickname of the host or staff member who hid messages or removed members in open chats. |  |
| [Spoof App ID](#spoof-app-id) | Spoofs the App ID to bypass integrity checks. (to bypass biometric auth etc.) |  |
| [Spoof apk checksums](#spoof-apk-checksums) | Spoofs the apk checksums to pass integrity checks. |  |
| [Spoof attestation package name](#spoof-attestation-package-name) | Reports the original package name in the attestation report, which otherwise reveals a renamed install. Only the report is affected, so the app keeps using its real package name everywhere else. |  |
| [Spoof installer package name](#spoof-installer-package-name) | Reports Google Play as the install source in the integrity report, which otherwise reveals a sideloaded install. |  |
| [Spoof signature](#spoof-signature) | Spoofs the app signature to pass integrity checks. |  |
| [Strip image metadata](#strip-image-metadata) | Removes EXIF metadata, including the GPS capture location, from images sent in original quality, while keeping the picture and its orientation intact. |  |
| [Version info patch](#version-info-patch) | Patches the version info to include '(ReVanced)' in the version string. |  |

</details>

<details>
<summary>📦 Yahoo!乗換案内&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**Package name:** `jp.co.yahoo.android.apps.transit`

**🎯 Supported versions:**

| 8.6.2 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [プロモーションを非表示](#) | Yahoo!乗換案内のLY連携プロモーションモーダルを表示しません。 |  |
| [広告を非表示](#) | Yahoo!乗換案内の広告（各画面のバナー・ネイティブ広告、全画面のオーバーレイ広告）を非表示にします。 |  |

</details>

<details>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable Sentry telemetry](#disable-sentry-telemetry) | Disables Sentry telemetry. See https://sentry.io/for/android/ for more information. |  |

</details>

<!-- PATCHES_END -->

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

## よくある質問

<details>
<summary>対応バージョン以外の APK にも当てられますか？</summary>
<br>

当てられません。バージョンごとに動作を確認しているため、対応バージョンの APK を用意してください。

</details>

<details>
<summary>Simeji で Google ログインが失敗します</summary>
<br>

再署名されたアプリは Google Play サービスの署名照合（パッケージ名＋証明書）を通りません。Google アカウントでログインするには、MicroG RE 8.0 以降をインストールし、「MicroG で Google ログイン」を有効にしてパッチしてください（初期状態ではオンです）。Baidu アカウント（ID／パスワード）でのログインは、このパッチなしでも使えます。

</details>

<details>
<summary>「VIPを偽装」をオンにしてもクラウドきせかえが使えません</summary>
<br>

端末内で完結する判定（ツールバーカスタマイズ、自作きせかえの VIP パーツなど）のみ対象です。クラウドきせかえ・バックアップ・翻訳・AI 枠などサーバー側で管理される特典は使えません。

</details>

<details>
<summary>本家の Morphe パッチと一緒に使う必要がありますか？</summary>
<br>

不要です。このリポジトリのパッチは単体で動作します。

</details>

## 不具合の報告・ビルド

不具合は [Issues](https://github.com/Ayufa/ayufa-patches/issues) へどうぞ。**アプリ名とバージョン / 使ったリリース（例: `v1.8.1`） / APK の形式（単一 APK・XAPK 等） / 可能ならログ** を添えてもらえると助かります。

自分でビルドする場合は次を実行すると `patches/build/libs/` に `.mpp` が生成されます。

```bash
./gradlew :patches:buildAndroid
```

<sub>開発は `dev` ブランチで行い、`main` へのマージで安定版リリースが作られます（[docs/UPSTREAM.md](docs/UPSTREAM.md)）。</sub>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-dark.svg">
    <source media="(prefers-color-scheme: light)" srcset=".github/assets/divider-light.svg">
    <img alt="" src=".github/assets/divider-dark.svg" width="560">
  </picture>
</p>

<p align="center">
  <sub>
    Based on <a href="https://github.com/MorpheApp/">Morphe</a> &amp; <a href="https://github.com/MorpheApp/morphe-patches-template">morphe-patches-template</a>
    &nbsp;·&nbsp; <a href="LICENSE">GPL-3.0</a> (<a href="NOTICE">NOTICE</a>)
    &nbsp;·&nbsp; <a href="https://github.com/sponsors/Ayufa">GitHub Sponsors</a>
  </sub>
</p>
