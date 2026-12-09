<div align="center">

# KazeXor Patches

### Enterprise-Grade, 100% Non-Root Android Patch Ecosystem for Morphe

<p>
  <a href="https://github.com/k4z3x0r/kazexor-patches/releases/latest">
    <img src="https://img.shields.io/github/v/release/k4z3x0r/kazexor-patches?style=for-the-badge&logo=github&color=6366F1&label=Release" alt="Latest Release">
  </a>
  <a href="https://github.com/k4z3x0r/kazexor-patches/actions/workflows/ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/k4z3x0r/kazexor-patches/ci.yml?branch=main&style=for-the-badge&logo=githubactions&label=CI%20%E2%80%A2%209%20Gates" alt="CI Status">
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/k4z3x0r/kazexor-patches?style=for-the-badge&color=10B981&label=License" alt="GPL-3.0 License">
  </a>
  <a href="#supported-apps">
    <img src="https://img.shields.io/badge/Apps-48%20(%2051%20Packages%20)-06B6D4?style=for-the-badge&logo=android" alt="48 Apps">
  </a>
  <a href="PATCHES.md">
    <img src="https://img.shields.io/badge/Patches-2%2C306%20Unique-8B5CF6?style=for-the-badge" alt="2,306 Unique Patches">
  </a>
</p>

<p>
  <img src="https://img.shields.io/badge/Production-100%25%20Non--Root-10B981?style=flat-square" alt="100% Non-Root">
  <img src="https://img.shields.io/badge/UI-Aurora%20X0R%20v4.0%20Adaptive-6366F1?style=flat-square" alt="Aurora X0R v4.0">
  <img src="https://img.shields.io/badge/Localization-96%20Languages%20%E2%80%A2%209%20RTL-06B6D4?style=flat-square" alt="96 Languages">
  <img src="https://img.shields.io/badge/Android-API%2026%2B%20(7%E2%80%9318)-3B82F6?style=flat-square" alt="Android API 26+">
  <img src="https://img.shields.io/badge/Provenance-SLSA%20Attested-0F172A?style=flat-square&logo=github" alt="Attested Build Provenance">
</p>

<br>

<a href="https://morphe.software/add-source?github=K4Z3X0R/kazexor-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="52">
</a>

<p>
  <strong>
    <a href="#vi">Tiếng Việt</a> &nbsp;&middot;&nbsp;
    <a href="#en">English</a> &nbsp;&middot;&nbsp;
    <a href="#quick-start">Quick Start</a> &nbsp;&middot;&nbsp;
    <a href="#supported-apps">Live App Index</a> &nbsp;&middot;&nbsp;
    <a href="#architecture">Architecture</a> &nbsp;&middot;&nbsp;
    <a href="PATCHES.md">Full Catalog</a>
  </strong>
</p>

<p>
  <sub>
    <a href=".github/CONTRIBUTING.md">Contributing</a> &middot;
    <a href=".github/CODE_OF_CONDUCT.md">Code of Conduct</a> &middot;
    <a href=".github/SECURITY.md">Security</a> &middot;
    <a href=".github/SUPPORT.md">Support</a> &middot;
    <a href="LICENSE">GPL-3.0 License</a> &middot;
    <a href="NOTICE">Third-Party Notice</a>
  </sub>
</p>

</div>

---

| Pillar | Live Verified Specification |
| :--- | :--- |
| **Portfolio Scale** | **48 Android Apps** (`51` package channels) &middot; **2,306 unique non-root patches** (**2,374** catalog entries) |
| **Adaptive UI Engine** | **Aurora X0R v4.0** across all 48 apps &middot; `0.25×` AGSL GPU shader &middot; **14 Themes** &middot; **WCAG 2.2 AA** &middot; `AuroraPerformanceGovernor` &middot; `X0R1` CRC32 share codes |
| **Global Localization** | **96 Languages** including **9 full RTL scripts** (`ar`, `ckb`, `fa`, `he`, `ps`, `sd`, `ug`, `ur`, `yi`) &middot; **18,432** validated strings |
| **Privacy & Diagnostics** | Zero telemetry &middot; In-app **Smart Support Center** &middot; Linear $O(N)$ **`AuroraRedactor`** PII scrubber &middot; TXT/JSON/ZIP exports &middot; Safe Recovery |
| **Verification & Trust** | **9 automated CI gates** &middot; `AnimalSniffer` API 26 (`0` violations) &middot; D8 `RETURN_VOID` safety &middot; Dual-device ART (`0` `VerifyError`) &middot; **GitHub Build Attestation** |

> [!IMPORTANT]
> **100% Non-Root & Policy-Compliant by Design:** Every stable patch runs natively on ordinary non-root Android devices (`su = NO_SU`, zero Magisk/KernelSU/LSPosed/Xposed). KazeXor strictly preserves paid subscriptions, Widevine DRM, Play Billing, Play Integrity, licensed watermarks, View-Once privacy boundaries, and Chess.com live-match fair play.

---

<a id="quick-start"></a>

## Quick Start / Hướng Dẫn Cài Đặt Nhanh

### Step 1 — Add KazeXor Source to Morphe Manager
Tap the **Add to Morphe** button above, or open **Morphe Manager → Sources → `+`** and enter:

```text
https://github.com/K4Z3X0R/kazexor-patches
```

### Step 2 — Acquire a Verified Stock APK & Patch
1. Download the official stock APK / split bundle matching the exact supported version in the [Live App Index](#supported-apps) from **Google Play** or **APKMirror**.
2. Select the app in **Morphe Manager**, toggle desired patches (every optional feature also has a live in-app **ON/OFF** switch inside **Aurora X0R** without repatching), and tap **Patch**.
3. Install the signed output APK normally — **no root required**.

### Step 3 — Verify Cryptographic Provenance *(Recommended)*
Every official `.mpp` bundle released from `main` is cryptographically attested via **GitHub Artifact Attestations**:

```bash
# Verify official release bundle provenance via GitHub CLI
gh attestation verify patches-<version>.mpp --repo k4z3x0r/kazexor-patches
```

> [!TIP]
> **Need side-by-side coexistence?** Enable the app's **Clone / Change package name** patch (e.g., `com.instagram.x0r`, `com.facebook.katana.x0r`, `com.zing.zalo` coexistence) and **Disable Play Store auto-updates** to keep your patched build isolated from stock Play Store updates.

---

<a id="supported-apps"></a>

## Supported Applications & Live Patch Index

<details open>
<summary><strong>Click to expand / collapse the live 51-package index (auto-synced from <code>patches-list.json</code> on every release)</strong></summary>

<!-- PATCHES_START -->
> **[v1.80.0](https://github.com/k4z3x0r/kazexor-patches/releases/tag/v1.80.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**2385 patches** across **51 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | <img src="https://publicmetadata.co.uk/com.cloudflare.onedotonedotonedotone" width="24" height="24" align="absmiddle" alt=""> [**1.1.1.1**](PATCHES.md#1111-comcloudflareonedotonedotonedotone) | 8 | `6.38.12`, `6.38.11` | [`com.cloudflare.onedotonedotonedotone`](https://play.google.com/store/apps/details?id=com.cloudflare.onedotonedotonedotone) |
| 2 | <img src="https://publicmetadata.co.uk/com.alightcreative.motion" width="24" height="24" align="absmiddle" alt=""> [**Alight Motion**](PATCHES.md#alight-motion-comalightcreativemotion) | 9 | `5.0.273.1028425`, `5.0.270.1002578` | [`com.alightcreative.motion`](https://play.google.com/store/apps/details?id=com.alightcreative.motion) |
| 3 | <img src="https://publicmetadata.co.uk/com.brave.browser_beta" width="24" height="24" align="absmiddle" alt=""> [**Brave Beta**](PATCHES.md#brave-beta-combravebrowser_beta) | 26 | `1.102.64` | [`com.brave.browser_beta`](https://play.google.com/store/apps/details?id=com.brave.browser_beta) |
| 4 | <img src="https://publicmetadata.co.uk/com.brave.browser" width="24" height="24" align="absmiddle" alt=""> [**Brave Browser**](PATCHES.md#brave-browser-combravebrowser) | 26 | `1.100.62` | [`com.brave.browser`](https://play.google.com/store/apps/details?id=com.brave.browser) |
| 5 | <img src="https://publicmetadata.co.uk/com.brave.browser_nightly" width="24" height="24" align="absmiddle" alt=""> [**Brave Nightly**](PATCHES.md#brave-nightly-combravebrowser_nightly) | 26 | `1.103.19` | [`com.brave.browser_nightly`](https://play.google.com/store/apps/details?id=com.brave.browser_nightly) |
| 6 | <img src="https://publicmetadata.co.uk/com.intsig.camscanner" width="24" height="24" align="absmiddle" alt=""> [**CamScanner**](PATCHES.md#camscanner-comintsigcamscanner) | 10 | `7.29.6.2611250000`, `7.27.0.2609220000`, `7.24.5.2608200000` | [`com.intsig.camscanner`](https://play.google.com/store/apps/details?id=com.intsig.camscanner) |
| 7 | <img src="https://publicmetadata.co.uk/com.king.candycrushsaga" width="24" height="24" align="absmiddle" alt=""> [**Candy Crush Saga**](PATCHES.md#candy-crush-saga-comkingcandycrushsaga) | 12 | `1.342.1.1`, `1.341.2.1`, `1.340.0.1` | [`com.king.candycrushsaga`](https://play.google.com/store/apps/details?id=com.king.candycrushsaga) |
| 8 | <img src="https://publicmetadata.co.uk/com.lemon.lvoverseas" width="24" height="24" align="absmiddle" alt=""> [**CapCut**](PATCHES.md#capcut-comlemonlvoverseas) | 90 | `20.5.0`, `20.3.0`, `20.0.0` | [`com.lemon.lvoverseas`](https://play.google.com/store/apps/details?id=com.lemon.lvoverseas) |
| 9 | <img src="https://publicmetadata.co.uk/com.chess" width="24" height="24" align="absmiddle" alt=""> [**Chess.com**](PATCHES.md#chesscom-comchess) | 61 | `4.10.33-googleplay` | [`com.chess`](https://play.google.com/store/apps/details?id=com.chess) |
| 10 | <img src="https://publicmetadata.co.uk/deezer.android.app" width="24" height="24" align="absmiddle" alt=""> [**Deezer**](PATCHES.md#deezer-deezerandroidapp) | 9 | `9.0.27.3`, `9.0.26.3`, `1.0.1.1` | [`deezer.android.app`](https://play.google.com/store/apps/details?id=deezer.android.app) |
| 11 | <img src="https://publicmetadata.co.uk/com.discord" width="24" height="24" align="absmiddle" alt=""> [**Discord**](PATCHES.md#discord-comdiscord) | 219 | `356.11 - Stable` | [`com.discord`](https://play.google.com/store/apps/details?id=com.discord) |
| 12 | <img src="https://publicmetadata.co.uk/com.duolingo" width="24" height="24" align="absmiddle" alt=""> [**Duolingo**](PATCHES.md#duolingo-comduolingo) | 11 | `6.107.4`, `6.106.7`, `6.106.6` | [`com.duolingo`](https://play.google.com/store/apps/details?id=com.duolingo) |
| 13 | <img src="https://publicmetadata.co.uk/com.facebook.katana" width="24" height="24" align="absmiddle" alt=""> [**Facebook**](PATCHES.md#facebook-comfacebookkatana) | 171 | `589.0.0.103.55` | [`com.facebook.katana`](https://play.google.com/store/apps/details?id=com.facebook.katana) |
| 14 | <img src="https://publicmetadata.co.uk/com.facebook.lite" width="24" height="24" align="absmiddle" alt=""> [**Facebook Lite**](PATCHES.md#facebook-lite-comfacebooklite) | 9 | `536.0.0.11.107` | [`com.facebook.lite`](https://play.google.com/store/apps/details?id=com.facebook.lite) |
| 15 | <img src="https://publicmetadata.co.uk/com.google.android.inputmethod.latin" width="24" height="24" align="absmiddle" alt=""> [**Gboard**](PATCHES.md#gboard-comgoogleandroidinputmethodlatin) | 48 | `18.8.3.1022711984-release-arm64-v8a` | [`com.google.android.inputmethod.latin`](https://play.google.com/store/apps/details?id=com.google.android.inputmethod.latin) |
| 16 | <img src="https://publicmetadata.co.uk/com.google.android.apps.maps" width="24" height="24" align="absmiddle" alt=""> [**Google Maps**](PATCHES.md#google-maps-comgoogleandroidappsmaps) | 107 | `26.49.00.1032234246`, `26.47.00.1022347503`, `26.44.06.1006895251` | [`com.google.android.apps.maps`](https://play.google.com/store/apps/details?id=com.google.android.apps.maps) |
| 17 | <img src="https://publicmetadata.co.uk/com.google.android.apps.photos" width="24" height="24" align="absmiddle" alt=""> [**Google Photos**](PATCHES.md#google-photos-comgoogleandroidappsphotos) | 60 | `8.3.0.1035852144` | [`com.google.android.apps.photos`](https://play.google.com/store/apps/details?id=com.google.android.apps.photos) |
| 18 | <img src="https://publicmetadata.co.uk/com.camerasideas.instashot" width="24" height="24" align="absmiddle" alt=""> [**InShot**](PATCHES.md#inshot-comcamerasideasinstashot) | 9 | `2.243.1555`, `2.214.1539` | [`com.camerasideas.instashot`](https://play.google.com/store/apps/details?id=com.camerasideas.instashot) |
| 19 | <img src="https://publicmetadata.co.uk/com.instagram.android" width="24" height="24" align="absmiddle" alt=""> [**Instagram**](PATCHES.md#instagram-cominstagramandroid) | 302 | `457.0.0.55.73` | [`com.instagram.android`](https://play.google.com/store/apps/details?id=com.instagram.android) |
| 20 | <img src="https://publicmetadata.co.uk/com.nexstreaming.app.kinemasterfree" width="24" height="24" align="absmiddle" alt=""> [**KineMaster**](PATCHES.md#kinemaster-comnexstreamingappkinemasterfree) | 9 | `8.2.20.37538.GP` | [`com.nexstreaming.app.kinemasterfree`](https://play.google.com/store/apps/details?id=com.nexstreaming.app.kinemasterfree) |
| 21 | <img src="https://publicmetadata.co.uk/com.adobe.lrmobile" width="24" height="24" align="absmiddle" alt=""> [**Lightroom Mobile**](PATCHES.md#lightroom-mobile-comadobelrmobile) | 10 | `12.0.02`, `11.5.31`, `6.2.1` | [`com.adobe.lrmobile`](https://play.google.com/store/apps/details?id=com.adobe.lrmobile) |
| 22 | <img src="https://publicmetadata.co.uk/jp.naver.line.android" width="24" height="24" align="absmiddle" alt=""> [**LINE**](PATCHES.md#line-jpnaverlineandroid) | 9 | `26.19.2`, `26.19.0`, `26.18.2` | [`jp.naver.line.android`](https://play.google.com/store/apps/details?id=jp.naver.line.android) |
| 23 | <img src="https://publicmetadata.co.uk/com.locket.Locket" width="24" height="24" align="absmiddle" alt=""> [**Locket Widget**](PATCHES.md#locket-widget-comlocketlocket) | 141 | `1.247.3`, `1.247.2`, `1.247.1` | [`com.locket.Locket`](https://play.google.com/store/apps/details?id=com.locket.Locket) |
| 24 | <img src="https://publicmetadata.co.uk/com.facebook.orca" width="24" height="24" align="absmiddle" alt=""> [**Messenger**](PATCHES.md#messenger-comfacebookorca) | 175 | `589.0.0.118.98`, `588.1.0.66.98` | [`com.facebook.orca`](https://play.google.com/store/apps/details?id=com.facebook.orca) |
| 25 | <img src="https://publicmetadata.co.uk/com.netflix.mediaclient" width="24" height="24" align="absmiddle" alt=""> [**Netflix**](PATCHES.md#netflix-comnetflixmediaclient) | 76 | `experimental 9.96.0 build 10 74962`, `experimental 9.96.0 build 7 74946`, `9.95.0 build 3 74918`, `9.95.0 build 3 74917`, `9.95.0 build 3 74836`, `9.94.0 build 2 74898`, `9.94.0 build 2 74816`, `9.93.0 build 8 74889`, `9.93.0 build 8 74808`, `experimental 9.93.0 build 7 74878`, `9.92.0 build 9 74772`, `9.91.0 build 10 74833`, `9.91.0 build 10 74752`, `9.90.1 build 12 74736`, `9.90.0 build 10 74793`, `9.90.0 build 10 74712`, `9.89.0 build 14 74684`, `9.88.0 build 7 74729` | [`com.netflix.mediaclient`](https://play.google.com/store/apps/details?id=com.netflix.mediaclient) |
| 26 | <img src="https://publicmetadata.co.uk/com.netflix.ninja" width="24" height="24" align="absmiddle" alt=""> [**Netflix (Android TV)**](PATCHES.md#netflix-android-tv-comnetflixninja) | 7 | `13.2.2 build 27250`, `13.0.1 build 25028` | [`com.netflix.ninja`](https://play.google.com/store/apps/details?id=com.netflix.ninja) |
| 27 | <img src="https://publicmetadata.co.uk/com.picsart.studio" width="24" height="24" align="absmiddle" alt=""> [**PicsArt**](PATCHES.md#picsart-compicsartstudio) | 8 | `30.9.5`, `30.7.8` | [`com.picsart.studio`](https://play.google.com/store/apps/details?id=com.picsart.studio) |
| 28 | <img src="https://publicmetadata.co.uk/com.pinterest" width="24" height="24" align="absmiddle" alt=""> [**Pinterest**](PATCHES.md#pinterest-compinterest) | 16 | `14.46.0`, `14.45.0`, `14.44.0`, `14.30.0`, `14.25.0` | [`com.pinterest`](https://play.google.com/store/apps/details?id=com.pinterest) |
| 29 | <img src="https://publicmetadata.co.uk/com.reddit.frontpage" width="24" height="24" align="absmiddle" alt=""> [**Reddit**](PATCHES.md#reddit-comredditfrontpage) | 31 | `2026.49.0`, `2026.48.2`, `2026.48.0`, `2026.47.0`, `2026.46.0`, `2026.44.0` | [`com.reddit.frontpage`](https://play.google.com/store/apps/details?id=com.reddit.frontpage) |
| 30 | <img src="https://publicmetadata.co.uk/com.bigwinepot.nwdn.international" width="24" height="24" align="absmiddle" alt=""> [**Remini**](PATCHES.md#remini-combigwinepotnwdninternational) | 9 | `3.7.1481.202527932` | [`com.bigwinepot.nwdn.international`](https://play.google.com/store/apps/details?id=com.bigwinepot.nwdn.international) |
| 31 | <img src="https://publicmetadata.co.uk/com.snapchat.android" width="24" height="24" align="absmiddle" alt=""> [**Snapchat**](PATCHES.md#snapchat-comsnapchatandroid) | 10 | `14.35.1.0`, `14.33.1.0` | [`com.snapchat.android`](https://play.google.com/store/apps/details?id=com.snapchat.android) |
| 32 | <img src="https://publicmetadata.co.uk/com.soundcloud.android" width="24" height="24" align="absmiddle" alt=""> [**SoundCloud**](PATCHES.md#soundcloud-comsoundcloudandroid) | 79 | `2026.12.03-release`, `2026.11.20-release`, `2026.11.02-release`, `2026.10.28-release`, `2026.09.09-release`, `2026.08.26-release` | [`com.soundcloud.android`](https://play.google.com/store/apps/details?id=com.soundcloud.android) |
| 33 | <img src="https://publicmetadata.co.uk/com.spotify.music" width="24" height="24" align="absmiddle" alt=""> [**Spotify**](PATCHES.md#spotify-comspotifymusic) | 69 | `9.2.6.2785`, `9.2.4.2659`, `9.2.4.2644` | [`com.spotify.music`](https://play.google.com/store/apps/details?id=com.spotify.music) |
| 34 | <img src="https://publicmetadata.co.uk/com.kiloo.subwaysurf" width="24" height="24" align="absmiddle" alt=""> [**Subway Surfers**](PATCHES.md#subway-surfers-comkiloosubwaysurf) | 10 | `3.72.10`, `3.72.0`, `3.71.0` | [`com.kiloo.subwaysurf`](https://play.google.com/store/apps/details?id=com.kiloo.subwaysurf) |
| 35 | <img src="https://publicmetadata.co.uk/org.telegram.messenger" width="24" height="24" align="absmiddle" alt=""> [**Telegram**](PATCHES.md#telegram-orgtelegrammessenger) | 16 | `13.4.6`, `13.4.4`, `13.3.1` | [`org.telegram.messenger`](https://play.google.com/store/apps/details?id=org.telegram.messenger) |
| 36 | <img src="https://publicmetadata.co.uk/org.telegram.messenger.web" width="24" height="24" align="absmiddle" alt=""> [**Telegram (Direct Web APK)**](PATCHES.md#telegram-direct-web-apk-orgtelegrammessengerweb) | 16 | `13.4.6`, `13.4.4` | [`org.telegram.messenger.web`](https://play.google.com/store/apps/details?id=org.telegram.messenger.web) |
| 37 | <img src="https://publicmetadata.co.uk/com.instagram.barcelona" width="24" height="24" align="absmiddle" alt=""> [**Threads**](PATCHES.md#threads-cominstagrambarcelona) | 74 | `457.0.0.57.74` | [`com.instagram.barcelona`](https://play.google.com/store/apps/details?id=com.instagram.barcelona) |
| 38 | <img src="https://publicmetadata.co.uk/com.zhiliaoapp.musically" width="24" height="24" align="absmiddle" alt=""> [**TikTok**](PATCHES.md#tiktok-comzhiliaoappmusically) | 20 | `48.1.3`, `47.9.3`, `47.4.3` | [`com.zhiliaoapp.musically`](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically) |
| 39 | <img src="https://publicmetadata.co.uk/com.zhiliaoapp.musically.go" width="24" height="24" align="absmiddle" alt=""> [**TikTok Lite**](PATCHES.md#tiktok-lite-comzhiliaoappmusicallygo) | 14 | `48.1.2`, `47.8.2` | [`com.zhiliaoapp.musically.go`](https://play.google.com/store/apps/details?id=com.zhiliaoapp.musically.go) |
| 40 | <img src="https://publicmetadata.co.uk/com.tinder" width="24" height="24" align="absmiddle" alt=""> [**Tinder**](PATCHES.md#tinder-comtinder) | 57 | `17.46.1`, `17.45.0` | [`com.tinder`](https://play.google.com/store/apps/details?id=com.tinder) |
| 41 | <img src="https://publicmetadata.co.uk/com.truecaller" width="24" height="24" align="absmiddle" alt=""> [**Truecaller**](PATCHES.md#truecaller-comtruecaller) | 14 | `26.47.6`, `26.46.7` | [`com.truecaller`](https://play.google.com/store/apps/details?id=com.truecaller) |
| 42 | <img src="https://publicmetadata.co.uk/tv.twitch.android.app" width="24" height="24" align="absmiddle" alt=""> [**Twitch**](PATCHES.md#twitch-tvtwitchandroidapp) | 10 | `32.3.0`, `32.0.0`, `31.9.0` | [`tv.twitch.android.app`](https://play.google.com/store/apps/details?id=tv.twitch.android.app) |
| 43 | <img src="https://publicmetadata.co.uk/com.vsco.cam" width="24" height="24" align="absmiddle" alt=""> [**VSCO**](PATCHES.md#vsco-comvscocam) | 10 | `501.2`, `489.1` | [`com.vsco.cam`](https://play.google.com/store/apps/details?id=com.vsco.cam) |
| 44 | <img src="https://publicmetadata.co.uk/com.whatsapp" width="24" height="24" align="absmiddle" alt=""> [**WhatsApp**](PATCHES.md#whatsapp-comwhatsapp) | 36 | `2.26.48.75`, `2.26.47.82` | [`com.whatsapp`](https://play.google.com/store/apps/details?id=com.whatsapp) |
| 45 | <img src="https://publicmetadata.co.uk/com.twitter.android" width="24" height="24" align="absmiddle" alt=""> [**X (Twitter)**](PATCHES.md#x-twitter-comtwitterandroid) | 15 | `12.48.1-prod.01`, `12.46.1-prod.01`, `12.19.1-release.0` | [`com.twitter.android`](https://play.google.com/store/apps/details?id=com.twitter.android) |
| 46 | <img src="https://publicmetadata.co.uk/com.google.android.youtube.tv" width="24" height="24" align="absmiddle" alt=""> [**YouTube for Android TV**](PATCHES.md#youtube-for-android-tv-comgoogleandroidyoutubetv) | 18 | `8.03.302`, `8.03.300`, `8.02.300`, `7.31.300` | [`com.google.android.youtube.tv`](https://play.google.com/store/apps/details?id=com.google.android.youtube.tv) |
| 47 | <img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.kids" width="24" height="24" align="absmiddle" alt=""> [**YouTube Kids**](PATCHES.md#youtube-kids-comgoogleandroidappsyoutubekids) | 18 | `11.47.542`, `11.47.541` | [`com.google.android.apps.youtube.kids`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.kids) |
| 48 | <img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.unplugged" width="24" height="24" align="absmiddle" alt=""> [**YouTube TV**](PATCHES.md#youtube-tv-comgoogleandroidappsyoutubeunplugged) | 22 | `10.49.0`, `10.47.0`, `10.46.0` | [`com.google.android.apps.youtube.unplugged`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.unplugged) |
| 49 | <img src="https://publicmetadata.co.uk/com.google.android.youtube.tvunplugged" width="24" height="24" align="absmiddle" alt=""> [**YouTube TV (Android TV)**](PATCHES.md#youtube-tv-android-tv-comgoogleandroidyoutubetvunplugged) | 14 | `4.01.03`, `3.83.01` | [`com.google.android.youtube.tvunplugged`](https://play.google.com/store/apps/details?id=com.google.android.youtube.tvunplugged) |
| 50 | <img src="https://publicmetadata.co.uk/com.google.android.apps.youtube.vr.oculus" width="24" height="24" align="absmiddle" alt=""> [**YouTube VR**](PATCHES.md#youtube-vr-comgoogleandroidappsyoutubevroculus) | 17 | `1.92.11`, `1.91.10` | [`com.google.android.apps.youtube.vr.oculus`](https://play.google.com/store/apps/details?id=com.google.android.apps.youtube.vr.oculus) |
| 51 | <img src="https://publicmetadata.co.uk/com.zing.zalo" width="24" height="24" align="absmiddle" alt=""> [**Zalo**](PATCHES.md#zalo-comzingzalo) | 142 | `26.12.01` | [`com.zing.zalo`](https://play.google.com/store/apps/details?id=com.zing.zalo) |
<!-- PATCHES_END -->

</details>

---

<a id="architecture"></a>

## Engineering Architecture & Verification Pipeline

```mermaid
flowchart LR
    A["Official Stock APK<br/>(Play / APKMirror)"] --> B["Morphe Patcher 2.7<br/>Structural Fingerprints<br/>(Zero R8 / Hex IDs)"]
    B --> C["R8 Java Extensions<br/>API 26+ Outlined<br/>+ Aurora X0R v4.0"]
    C --> D["9 Automated CI Gates<br/>AnimalSniffer & D8 Safety<br/>96 Locales • 0 Secrets"]
    D --> E["Semantic Release<br/>Signed .mpp Bundle<br/>+ SLSA Attestation"]
    E --> F["Dual-Device Acceptance<br/>ART dex2oat 0 VerifyError<br/>Genuine Non-Root Verified"]
```

### Shared Platform Capabilities (All 48 Applications)

| Module | Specification & Documentation |
| :--- | :--- |
| **Aurora X0R v4.0 Design System** | Quarter-resolution `0.25×` **AGSL `RuntimeShader`** (`16×` lower fragment cost on Android 13–18; zero-allocation `RadialGradient` fallback on Android 8–12), **Bento Ring Gauge**, **14 WCAG 2.2 AA Themes** (Follow System / Aurora Frost / Midnight Aurora / Obsidian AMOLED `#000000` / Personal Studio), **5 Adaptive Rendering Profiles** (*Ultra / Balanced / Performance / Minimal / Custom*), **`AuroraPerformanceGovernor`** thermal-aware throttle, and **`X0R1` CRC32** compact theme share codes. &rarr; [`docs/AURORA_DESIGN_SYSTEM.md`](docs/AURORA_DESIGN_SYSTEM.md) |
| **Universal 96-Language Engine** | **96 global locales** including **9 full RTL scripts** (`ar`, `ckb`, `fa`, `he`, `ps`, `sd`, `ug`, `ur`, `yi`), **18,432** CI-validated strings (`96 × 192`), diacritic-free multi-script search, BiDi isolation (`\u2066...\u2069`) for numeric/version strings, and live zero-restart language switching. &rarr; [`docs/LOCALIZATION_GUIDE.md`](docs/LOCALIZATION_GUIDE.md) |
| **Smart Support & Diagnostics Center** | Built directly into 48/48 apps: `ApplicationExitInfo` API 30+ crash history, Safe Recovery Mode, exportable **TXT / JSON / ZIP** diagnostics scrubbed through linear $O(N)$ **`AuroraRedactor`** (strips Bearer/JWT/Cookies/Auth/PII), one-tap GitHub Issue forms, and explicit user-initiated `ACTION_SENDTO` email drafts (`nguyenngocanhtuwork@gmail.com`). Zero background telemetry. &rarr; [`docs/SUPPORT_CENTER.md`](docs/SUPPORT_CENTER.md) &middot; [`docs/PRIVACY_AND_DIAGNOSTICS.md`](docs/PRIVACY_AND_DIAGNOSTICS.md) |
| **Security & Bytecode Hardening** | `FLAG_SECURE` dialog propagation, fail-closed **PBKDF2-HMAC-SHA256 (`100k` iter) + `BIOMETRIC_STRONG`** App Lock across security-locked apps, automated **D8 `RETURN_VOID` register-clobber auditing** (`ReturnVoidSafety` / `ReturnHookSafety`), `AnimalSniffer` API 26 enforcement, and pure 7-bit ASCII ES5 Hermes `HBC98` JS bridge for Discord. &rarr; [`docs/ANDROID_COMPATIBILITY_MATRIX.md`](docs/ANDROID_COMPATIBILITY_MATRIX.md) |

---

<a id="vi"></a>

## Tiếng Việt — Tổng Quan Hệ Sinh Thái (48 Ứng Dụng · 2.308 Bản Vá)

**KazeXor Patches** mang lại trải nghiệm sạch quảng cáo, bảo vệ quyền riêng tư tuyệt đối, tối ưu hiệu năng **120–144Hz** và tùy biến sâu **100% không cần Root** cho **48 ứng dụng Android (`2.308` bản vá duy nhất / `2.376` lượt gán trên `51` gói ứng dụng)**. Mọi tính năng tùy chọn đều có công tắc **Bật/Tắt sống** trong hệ giao diện **Aurora X0R v4.0** (hỗ trợ **96 ngôn ngữ / 9 RTL**, tạm dừng tổng `Master Pause`, sao lưu/khôi phục JSON đã lọc bí mật, và Trung tâm Hỗ trợ & Chẩn đoán Thông minh).

<details>
<summary><strong>Mạng Xã Hội & Nhắn Tin</strong> — Instagram (302) · Discord (219) · Messenger (175) · Facebook (171) · Zalo (142) · Locket (141) · Threads (74) · Tinder (57) · WhatsApp (36) · Reddit (31) · Telegram (16×2) · X/Twitter (15) · Snapchat (10) · Facebook Lite (9) · LINE (9)</summary>

- **Instagram (`302` bản vá · `457.0.0.55.73` — [`Catalog`](docs/instagram/PATCH_CATALOG.md) · [`Hướng dẫn VI`](docs/instagram/HUONG_DAN_VI.md) · [`Test`](docs/instagram/TEST_RESULTS.md)):** Trung tâm `Instagram X0R` Obsidian Aurora, Ghost Mode DM/Story/Live, giữ tin đã thu hồi (`KeepInChat` an toàn bộ nhớ), xóa EXIF/GPS không mất chất lượng khi đăng tải, khóa PBKDF2-100k + `BIOMETRIC_STRONG`, chặn toàn bộ quảng cáo Feed/Reels/Stories/Explore/Bình luận & bề mặt Meta AI, tải ảnh/video/carousel/voice note HD, chế độ `Following-only`, Conscious Gate, `TextMark`, AMOLED/120Hz, chặn nhảy cuộn Home, chạy trên x86 và nhân bản song song (`com.instagram.x0r`).
- **Discord (`219` bản vá · `356.11 - Stable` — [`Catalog`](docs/discord/PATCH_CATALOG.md) · [`Test`](docs/discord/TEST_RESULTS.md)):** Cầu nối JS **Hermes `HBC98` ES5 7-bit ASCII** động không hardcode ID, sửa triệt để lỗi crash sau đăng nhập Issue #26 (`AdCreativeType.NO_FILL`), dọn sạch upsell Nitro/Shop/Quests, ẩn đang nhập, lọc từ khóa chống ReDoS, thống kê thoại cục bộ, bộ công cụ soạn thảo/markdown/role/thread, làm sạch link theo dõi, AMOLED/120Hz, khóa sinh trắc học/PIN và nhân bản song song (`com.discord.x0r`). *(Tuyệt đối không giả mạo Nitro trả phí hay công cụ vi phạm ToS.)*
- **Messenger (`175` bản vá · `589.0.0.118.98` — [`Catalog`](docs/messenger/PATCH_CATALOG.md) · [`Hướng dẫn VI`](docs/messenger/HUONG_DAN_VI.md) · [`Test`](docs/messenger/TEST_RESULTS.md)):** Studio `Messenger X0R`, Ghost Mode toàn diện (ẩn Đã xem chuẩn & E2EE MSYS, đánh dấu đã đọc cục bộ không gửi Seen, ẩn Đã nhận & đang gõ, Appear Offline 4 kênh), giữ tin đã thu hồi + nhật ký tin nhắn cục bộ, **đã sửa dứt điểm lỗi cảm ứng Mini Chat / Bong bóng chat**, chặn quảng cáo Inbox `589+` & Meta AI, lưu media/Story/voice note, ảnh/video chất lượng gốc, sửa âm thanh `xHE-AAC`, khóa sinh trắc học/PIN và đồng tồn tại với Facebook/Instagram.
- **Facebook (`171` bản vá · `589.0.0.103.55` — [`Catalog`](docs/facebook/PATCH_CATALOG.md) · [`Test`](docs/facebook/TEST_RESULTS.md)):** `Facebook X0R` không hardcode Redex `LX/*`, lọc quảng cáo/tài trợ/gợi ý & Meta AI, chế độ `Following`, mở liên kết bằng trình duyệt ngoài (`BrowserLite`), sửa liên kết nội bộ sau ký lại (`TrustedApp` own-UID), đồng tồn tại ứng dụng Meta + nhân bản `com.facebook.katana.x0r`, thanh điều hướng đáy tùy biến, tắt tăng sáng HDR, khóa sinh trắc học/PIN và 120Hz AMOLED.
- **Zalo (`142` bản vá · `26.12.01` — [`Docs`](docs/zalo/)):** Thông báo nhanh chống trễ Doze (`Fast notifications`), **đã sửa lỗi đơ vùng chạm xung quanh Mini Chat**, Khóa sinh trắc học/PIN cho App & từng đoạn chat, xóa EXIF/GPS/Motion Photo trước khi gửi, Ghost Mode 1 chạm, giữ tin thu hồi & tự hủy, **Khiên tin nhắn làm mờ 3 mức**, dịch tin nhắn trực tiếp, ghi âm cuộc gọi + thư viện, sao lưu Google Drive qua microG, chặn quảng cáo/OA/zStyle, ảnh gốc / HD, 120–144Hz AMOLED, 9 bộ icon ứng dụng và nhân bản `Zalo X0R`.
- **Locket Widget (`141` bản vá · `1.247.3` — [`Báo cáo kỹ thuật`](docs/LOCKET_ENGINEERING_REPORT.md)):** 22 Studio tương tác 100% Tiếng Việt — **Camera Studio Pro** (15 bộ lọc GPU, **3D LUT `.cube`**, Media3 Video tốc độ `0.5×–2.0×`, Burst Photobooth, Ring Light RGB, Dual-Cam PiP, Half-Frame 35mm, CineStill 800T), Locket Wrapped & Lịch Ký Ức Heatmap ngoại tuyến, vượt lỗi Play Integrity khi tìm `@username`, giữ Locket đã xóa, xóa EXIF/GPS, kho 35 icon, phông chữ `.ttf`/`.otf`, tăng tốc lịch sử 5.000 ảnh 120Hz và khóa sinh trắc học/PIN.
- **Threads (`74` bản vá · `457.0.0.57.74` — [`Catalog`](docs/threads/PATCH_CATALOG.md) · [`Hướng dẫn VI`](docs/threads/HUONG_DAN_VI.md)):** Ghost Mode DM 3 lớp, lọc bài viết đa quy tắc (từ khóa/hashtag/regex/AI/repost), chặn quảng cáo & Meta AI, tải ảnh/video/carousel, đổi tên miền chia sẻ (`vxthreads.net`), 6 bảng màu OLED + 120Hz + khóa SDR và nhân bản song song.
- **Tinder (`57` bản vá · `17.46.1` — [`Catalog`](docs/tinder/PATCH_CATALOG.md) · [`Test`](docs/tinder/TEST_RESULTS.md)):** Sửa lỗi crash WebView Preconnect, chặn quảng cáo swipe/chat/upsell/banner, Unlimited Rewind, Distance First, nút Chặn ngay trên thẻ quẹt, Ghost Typing, chặn phát hiện chụp màn hình Android 14/15, khóa PIN/sinh trắc học và 120Hz AMOLED. *(Bảo toàn ranh giới xác thực máy chủ Gold/Platinum.)*
- **WhatsApp (`36` bản vá · [`Docs`](docs/whatsapp/README.md)), Reddit (`31` bản vá · [`Docs`](docs/reddit/README.md)), Telegram (`16×2` bản vá · [`Docs`](docs/telegram/README.md)), X/Twitter (`15` bản vá · [`Docs`](docs/twitter/README.md)), Snapchat (`10` bản vá · [`Docs`](docs/snapchat/README.md)), Facebook Lite (`9` bản vá · [`Docs`](docs/facebooklite/README.md)), LINE (`9` bản vá · [`Docs`](docs/line/README.md)):** Sạch quảng cáo/telemetry, lọc từ khóa & liên kết theo dõi, AMOLED/120Hz và đầy đủ Aurora X0R v4.0 (tuyệt đối không vượt View-Once/Premium trả phí).

</details>

<details>
<summary><strong>Âm Thanh, Video & Giải Trí</strong> — SoundCloud (79) · Netflix (76) · Spotify (69) · Chess.com (61) · YouTube Family (5 ứng dụng: 89 lượt gán) · TikTok (20) · Pinterest (16) · TikTok Lite (14) · Candy Crush (12) · Subway Surfers (10) · Twitch (10) · Deezer (9) · Netflix TV (7)</summary>

- **SoundCloud (`79` bản vá · `2026.12.03` — [`Test`](docs/soundcloud/TEST_RESULTS.md)):** EQ Biquad phần mềm 10 băng tần + tự đổi cấu hình theo thiết bị (Bluetooth / USB-C DAC / Loa), chuẩn hóa âm lượng **ITU-R BS.1770 (`-14 LUFS`)**, bỏ qua khoảng lặng DSP, lời bài hát đồng bộ LRCLIB + tìm bài theo lời, tự nối tiếp mix dài, bỏ qua bản nghe thử 30s Go+, AGSL Liquid Glass, Android Auto SDUI, 5 bảng màu tối và khóa sinh trắc học/PIN.
- **Netflix (`76` bản vá · `9.88.0–9.96.0` — [`Test`](docs/netflix/TEST_RESULTS.md)):** Bảo toàn **Widevine L1**, tự bỏ qua quảng cáo/intro/recap/"Bạn vẫn đang xem?", PiP & phát nền, khuếch đại âm lượng & Cinema Audio DSP, cử chỉ vuốt kiểu MX Player, vòng lặp A-B, tùy chỉnh phụ đề toàn diện, mở khóa 3.0×, danh mục thể loại ẩn, lọc hàng quảng bá Home, proxy SOCKS5/HTTP riêng cho app, quyền riêng tư mạng và 120Hz duyệt phim / 60Hz phát phim.
- **Spotify (`69` bản vá · `9.2.6.2785` — [`Catalog`](docs/spotify/PATCH_CATALOG.md) · [`Test`](docs/spotify/TEST_RESULTS.md)):** **Shuffle+** chuẩn Fisher-Yates `SecureRandom`, Thùng rác tự bỏ qua bài/nghệ sĩ tương thích Spicetify, khóa cuộn Now Playing & khôi phục vị trí cuộn Home, lời bài hát toàn màn hình, DSP Equalizer/BassBoost/Safe Volume, hẹn giờ ngủ hình tròn, vòng lặp A-B, 7 bảng màu AMOLED + phông chữ riêng, sửa widget launcher bên thứ 3, Android Auto an toàn và khóa PBKDF2-100k. *(Không vượt DRM/quảng cáo trả phí.)*
- **Chess.com (`61` bản vá · `4.10.33` — [`Catalog`](docs/chess/PATCH_CATALOG.md) · [`Test`](docs/chess/TEST_RESULTS.md)):** **Chứng nhận Công bằng (`Fair-Play Fail-Closed` — tuyệt đối không kích hoạt trong ván đấu trực tiếp)**: Phân tích sau trận ngoại tuyến bằng **Stockfish 19**, phân loại nước Hay (`!`) / Xuất sắc (`!!`), kết nối máy tính LAN `sf-bridge`, Lichess Cloud Eval & Syzygy 7 quân, kho câu đố Lichess CC0, chế độ Tập trung Zen, đọc tọa độ TTS song ngữ, bàn cờ & 6 bảng màu AMOLED 120Hz.
- **Hệ YouTube (`5` ứng dụng):** **YouTube TV Mobile (`22` · [`Docs`](docs/youtubeunplugged/README.md))**, **YouTube Kids (`18` · [`Docs`](docs/youtubekids/README.md))**, **YouTube Android TV (`18` · [`Docs`](docs/youtubetv/README.md))**, **YouTube VR (`17` · [`Docs`](docs/youtubevr/README.md))**, **YouTube TV Android TV (`14` · [`Docs`](docs/youtubetvunplugged/README.md))**.
- **Giải trí & Đa phương tiện khác:** **TikTok (`20` · [`Docs`](docs/tiktok/README.md))**, **Pinterest (`16` · [`Docs`](docs/pinterest/README.md))**, **TikTok Lite (`14` · [`Docs`](docs/tiktoklite/README.md))**, **Candy Crush Saga (`12` · [`Docs`](docs/candycrushsaga/README.md))**, **Subway Surfers (`10` · [`Docs`](docs/subwaysurfers/README.md))**, **Twitch (`10` · [`Docs`](docs/twitch/README.md))**, **Deezer (`9` · [`Docs`](docs/deezer/README.md))**, **Netflix Android TV (`7` · [`Docs`](docs/netflixtv/README.md))**.

</details>

<details>
<summary><strong>Sáng Tạo, Chỉnh Sửa Ảnh & Video</strong> — CapCut (79) · Google Photos (60) · Lightroom (10) · VSCO (10) · Alight Motion (9) · InShot (9) · Remini (9) · KineMaster (9) · PicsArt (8)</summary>

- **CapCut (`79` bản vá · `20.5.0` — [`Catalog`](docs/capcut/PATCH_CATALOG.md) · [`Test`](docs/capcut/TEST_RESULTS.md)):** Hỗ trợ hạng nhất 100% Non-Root — tối ưu trải nghiệm timeline & xem trước, dọn dẹp splash/telemetry/thẻ rườm rà, kho ghi chú & sao lưu nháp ZIP cục bộ, trình dọn cache thông minh, 120Hz AMOLED + Night Dimmer, khóa xoay, khóa sinh trắc học/PIN và nhân bản song song (`com.lemon.lvoverseas.x0r`). *(Bảo toàn toàn vẹn kiểm tra toàn vẹn chữ ký, cảnh báo bảo mật, kiểm soát truy cập máy chủ, gói Pro/VIP, Play Billing, DRM, watermark và `libluster.so`.)*
- **Google Photos (`60` bản vá · `8.3.0` — [`Catalog`](docs/photos/PATCH_CATALOG.md) · [`Test`](docs/photos/TEST_RESULTS.md)):** Xóa EXIF/GPS JPEG không nén lại (`ITU-T T.81`), dọn thẻ quảng bá Google One/in ảnh, tối ưu truy vấn SQL timeline v8.3, MicroG-RE, khóa PBKDF2-100k, `FLAG_SECURE`, AMOLED 120Hz và nhân bản song song. *(Không giả mạo quyền lưu trữ Pixel.)*
- **Bộ Ứng Dụng Sáng Tạo Sạch Chính Sách:** **Lightroom Mobile (`10` · [`Docs`](docs/lightroom/README.md))**, **VSCO (`10` · [`Docs`](docs/vsco/README.md))**, **Alight Motion (`9` · [`Docs`](docs/alightmotion/README.md))**, **InShot (`9` · [`Docs`](docs/inshot/README.md))**, **Remini (`9` · [`Docs`](docs/remini/README.md))**, **KineMaster (`9` · [`Docs`](docs/kinemaster/README.md))**, **PicsArt (`8` · [`Docs`](docs/picsart/README.md))** — tập trung dọn quảng cáo/telemetry, 120Hz AMOLED, quyền riêng tư hiển thị & Aurora X0R v4.0 (0% bẻ khóa Pro/Watermark/PairIP).

</details>

<details>
<summary><strong>Bản Đồ, Trình Duyệt & Tiện Ích Hệ Thống</strong> — Google Maps (107) · Gboard (48) · Brave Browser (26×3 kênh) · Truecaller (14) · Duolingo (11) · CamScanner (10) · 1.1.1.1 (8)</summary>

- **Google Maps (`107` bản vá · `26.49.00` — [`Catalog`](docs/maps/PATCH_CATALOG.md) · [`Test`](docs/maps/TEST_RESULTS.md)):** Đã sửa lỗi bản `26.49` (Issue #28), 4 hồ sơ lái xe nhanh, HUD tốc độ & la bàn GPS nổi, cảnh báo giới hạn tốc độ & nhắc nghỉ mệt mỏi 100% ngoại tuyến, **Khiên chống quá nhiệt & trần độ sáng 65%**, thẻ tọa độ khẩn cấp SOS, lưu vị trí đỗ xe & radar tìm xe, đồng hồ hành trình + xuất `.gpx` SAF, dẫn đường giọng nói **ElevenLabs AI / System TTS**, camera OSM/Blitzer.de/Flock ALPR/VIETMAP LIVE, Virtual GPS không cần Mock Location, Android Auto gốc an toàn, microG-RE, BYD EV, AMOLED 120Hz và khóa sinh trắc học/PIN.
- **Gboard (`48` bản vá · `18.8.3` — [`Docs`](docs/gboard/README.md)):** Tùy biến thanh công cụ, bố cục phím, ẩn quảng bá/telemetry, tinh chỉnh phản hồi xúc giác & hiệu năng gõ mượt 120Hz.
- **Brave Browser (`26` bản vá × 3 kênh `Stable` / `Beta` / `Nightly` — [`Docs`](docs/brave/README.md)):** Dọn sạch Crypto/Wallet/Rewards/News/Leo AI clutter, tăng tốc duyệt web & quyền riêng tư hiển thị (bảo toàn ranh giới Brave Origin).
- **Tiện ích khác:** **Truecaller (`14` · [`Docs`](docs/truecaller/README.md))**, **Duolingo (`11` · [`Docs`](docs/duolingo/README.md))**, **CamScanner (`10` · [`Docs`](docs/camscanner/README.md))**, **1.1.1.1 (`8` · [`Docs`](docs/cloudflare1111/README.md))** — sạch quảng cáo/telemetry, tối ưu hiển thị và tích hợp Aurora X0R v4.0.

</details>

---

<a id="en"></a>

## English — Ecosystem Highlights (48 Apps · 2,306 Unique Patches)

**KazeXor Patches** delivers a clean, privacy-first, **120–144Hz** optimized, **100% Non-Root** Android patching suite for **Morphe** across **48 applications (`2,306` unique patches / `2,374` catalog entries on `51` package channels)**. Every optional capability exposes an independent live **ON/OFF** switch inside **Aurora X0R v4.0** (**96 global languages / 9 RTL**, `Master Pause`, secret-redacted JSON backup/restore, and an offline-capable Smart Support & Diagnostics Center).

<details>
<summary><strong>Social & Messaging</strong> — Instagram (302) · Discord (219) · Messenger (175) · Facebook (171) · Zalo (142) · Locket (141) · Threads (74) · Tinder (57) · WhatsApp (36) · Reddit (31) · Telegram (16×2) · X/Twitter (15) · Snapchat (10) · Facebook Lite (9) · LINE (9)</summary>

- **Instagram (`302` patches · `457.0.0.55.73` — [`Catalog`](docs/instagram/PATCH_CATALOG.md) · [`Tests`](docs/instagram/TEST_RESULTS.md)):** Obsidian Aurora Hub, Ghost Mode (DM/Stories/Live), leak-free `KeepInChat` unsent archive, lossless upload EXIF/GPS stripper, PBKDF2-100k + `BIOMETRIC_STRONG` App Lock, comprehensive Feed/Reels/Stories/Explore/Comment ad & Meta AI removal, HD media/carousel/voice saver, Following-only Home, Conscious Gate, x86 `TranslatedStart`, AMOLED 120Hz, and side-by-side Clone (`com.instagram.x0r`).
- **Discord (`219` patches · `356.11 - Stable` — [`Catalog`](docs/discord/PATCH_CATALOG.md) · [`Tests`](docs/discord/TEST_RESULTS.md)):** Zero-ID dynamic 7-bit ASCII ES5 **Hermes `HBC98`** JS bridge, Issue #26 post-login crash fix (`AdCreativeType.NO_FILL`), Nitro/Shop/Quests declutter, hide typing, ReDoS-safe keyword/long-message mute, local voice stats & ergonomics, link sanitizer, AMOLED 120Hz, Biometric/PIN App Lock, and side-by-side Clone. *(Zero paid-Nitro or ToS-abusive exploits.)*
- **Messenger (`175` patches · `589.0.0.118.98` — [`Catalog`](docs/messenger/PATCH_CATALOG.md) · [`Tests`](docs/messenger/TEST_RESULTS.md)):** Full Ghost Mode (standard + E2EE MSYS read receipts, local-only unread clear, delivery/typing suppression, 4-channel Appear Offline), anti-unsend + local Message Log, **Mini Chat / Chat Heads touch-bounds fix**, `589+` inbox ad & Meta AI removal, HD media/Story/voice saver, `xHE-AAC` fix, Biometric/PIN Lock, and Meta app coexistence.
- **Facebook (`171` patches · `589.0.0.103.55` — [`Catalog`](docs/facebook/PATCH_CATALOG.md) · [`Tests`](docs/facebook/TEST_RESULTS.md)):** Zero-Redex `LX/*` ad/suggested/Meta AI filtering, Following feed, external browser (`BrowserLite`), re-signed internal link fix (`TrustedApp` own-UID), bottom navigation customization, HDR clamp, Biometric/PIN Lock, 120Hz AMOLED, and Meta coexistence / Clone.
- **Zalo (`142` patches · `26.12.01` — [`Docs`](docs/zalo/)):** Anti-Doze `Fast notifications`, **Mini Chat surrounding-touch fix**, App & per-chat Biometric/PIN Lock, lossless EXIF/GPS/Motion Photo stripping, 1-tap Ghost Mode, anti-recall & self-destruct guard, 3-level Message Shield blur, inline translator, call recording + library, Google Drive backup via microG, ad/OA/zStyle removal, 120–144Hz AMOLED, 9 adaptive icon packs, and `Zalo X0R` coexistence.
- **Locket Widget (`141` patches · `1.247.3` — [`Engineering Report`](docs/LOCKET_ENGINEERING_REPORT.md)):** 22 interactive studios — Camera Studio Pro (15 GPU filters, **3D LUT `.cube`**, Media3 `0.5×–2.0×` video speed, Burst Photobooth, RGB Ring Light, Dual-Cam PiP, 35mm Half-Frame, CineStill 800T), offline Wrapped & Memories Heatmap, Play Integrity `@username` fallback, anti-delete Lockets, lossless EXIF/GPS scrub, 35 icons, SAF `.ttf`/`.otf` fonts, 120Hz history acceleration, and Biometric/PIN Lock.
- **Threads (`74` · [`Catalog`](docs/threads/PATCH_CATALOG.md))**, **Tinder (`57` · [`Catalog`](docs/tinder/PATCH_CATALOG.md))**, **WhatsApp (`36` · [`Docs`](docs/whatsapp/README.md))**, **Reddit (`31` · [`Docs`](docs/reddit/README.md))**, **Telegram (`16×2` · [`Docs`](docs/telegram/README.md))**, **X/Twitter (`15` · [`Docs`](docs/twitter/README.md))**, **Snapchat (`10` · [`Docs`](docs/snapchat/README.md))**, **Facebook Lite (`9` · [`Docs`](docs/facebooklite/README.md))**, **LINE (`9` · [`Docs`](docs/line/README.md))**: Privacy, ad/tracker hygiene, 120Hz AMOLED themes, and full Aurora X0R v4.0 integration.

</details>

<details>
<summary><strong>Audio, Video & Entertainment</strong> — SoundCloud (79) · Netflix (76) · Spotify (69) · Chess.com (61) · YouTube Family (5 apps) · TikTok (20) · Pinterest (16) · TikTok Lite (14) · Candy Crush (12) · Subway Surfers (10) · Twitch (10) · Deezer (9) · Netflix TV (7)</summary>

- **SoundCloud (`79` patches · [`Tests`](docs/soundcloud/TEST_RESULTS.md)):** 10-band software biquad EQ with automatic Bluetooth/USB-C DAC/Speaker device profiles, ITU-R BS.1770 (`-14 LUFS`) normalizer, DSP silence skipper, synced LRCLIB lyrics + lyric search, 30s Go+ preview auto-skip, AGSL Liquid Glass, Android Auto SDUI, 5 dark palettes, and Biometric/PIN Lock.
- **Netflix (`76` patches · [`Tests`](docs/netflix/TEST_RESULTS.md)):** Widevine L1 preserved, auto-skip ads/intros/recaps/still-watching, PiP & background playback, Cinema Audio DSP & volume boost, MX-Player swipe gestures, A-B loop, custom subtitle engine, 3.0× speed slider, hidden genres, per-app SOCKS5/HTTP proxy, and Smart 120Hz Browse / 60Hz Playback.
- **Spotify (`69` patches · [`Catalog`](docs/spotify/PATCH_CATALOG.md)):** True `SecureRandom` Fisher-Yates **Shuffle+**, Spicetify-compatible Trash Bin, scroll restoration & lock, fullscreen lyrics, Audio DSP, circular Sleep Timer, A-B loop, 7 OLED themes + SAF custom fonts, 3rd-party launcher widget fix, safe Android Auto, and PBKDF2-100k Lock. *(Zero DRM/paid-tier bypasses.)*
- **Chess.com (`61` patches · [`Catalog`](docs/chess/PATCH_CATALOG.md)):** **Fail-Closed Fair-Play Certified (never active during live matches)** — Offline **Stockfish 19** post-game analysis & Game Review, Great (`!`) / Brilliant (`!!`) heuristics, RFC1918 LAN `sf-bridge`, Lichess Cloud Eval + 7-piece Syzygy, CC0 Lichess Puzzles, Zen Mode, bilingual TTS, and 120Hz OLED board studio.
- **YouTube Family (`5` apps):** **YouTube TV Mobile (`22`)**, **YouTube Kids (`18`)**, **YouTube Android TV (`18`)**, **YouTube VR (`17`)**, **YouTube TV Android TV (`14`)**, plus **TikTok (`20`)**, **Pinterest (`16`)**, **TikTok Lite (`14`)**, **Candy Crush (`12`)**, **Subway Surfers (`10`)**, **Twitch (`10`)**, **Deezer (`9`)**, and **Netflix Android TV (`7`)**.

</details>

<details>
<summary><strong>Creative, Photo & Video Editing</strong> — CapCut (79) · Google Photos (60) · Lightroom (10) · VSCO (10) · Alight Motion (9) · InShot (9) · Remini (9) · KineMaster (9) · PicsArt (8)</summary>

- **CapCut (`79` patches · `20.5.0` — [`Catalog`](docs/capcut/PATCH_CATALOG.md) · [`Tests`](docs/capcut/TEST_RESULTS.md)):** First-class non-root suite with timeline/preview ergonomics, local draft notes & safe ZIP backup, smart cache cleaner, 120Hz AMOLED & Night Dimmer, splash/telemetry cleanup, Biometric/PIN Lock, and Clone. *(Strictly preserves platform integrity checks, security warnings, server-side access controls, Pro/VIP entitlements, Play Billing, DRM, watermarks, and `libluster.so`.)*
- **Google Photos (`60` patches · `8.3.0` — [`Catalog`](docs/photos/PATCH_CATALOG.md) · [`Tests`](docs/photos/TEST_RESULTS.md)):** Lossless `ITU-T T.81` JPEG EXIF/GPS scrubber, Google One/print upsell declutter, hardened v8.3 timeline SQL handling, MicroG-RE, PBKDF2-100k Lock, `FLAG_SECURE`, 120Hz AMOLED, and Clone. *(Zero Pixel storage spoofing.)*
- **Policy-Clean Creative Suites:** **Lightroom Mobile (`10`)**, **VSCO (`10`)**, **Alight Motion (`9`)**, **InShot (`9`)**, **Remini (`9`)**, **KineMaster (`9`)**, and **PicsArt (`8`)** — ad/telemetry hygiene, 120Hz display comfort, and Aurora X0R v4.0 (zero Pro/Watermark/PairIP bypasses).

</details>

<details>
<summary><strong>Maps, Browsers & System Utilities</strong> — Google Maps (107) · Gboard (48) · Brave Browser (26×3 channels) · Truecaller (14) · Duolingo (11) · CamScanner (10) · 1.1.1.1 (8)</summary>

- **Google Maps (`107` patches · `26.49.00` — [`Catalog`](docs/maps/PATCH_CATALOG.md) · [`Tests`](docs/maps/TEST_RESULTS.md)):** Binary-verified 26.49 Issue #28 fix, 4 one-tap Driving Profiles, draggable GPS Speed & Compass HUD, offline speed-limit & fatigue alerts, **Thermal Overheat Shield (65% brightness ceiling)**, offline Emergency SOS Coordinate Card, Parking Spot Saver + compass radar, Trip Computer + SAF `.gpx` export, **ElevenLabs AI / System TTS** voice router, OSM/Blitzer.de/Flock/VIETMAP alerts, zero-Mock-Location Virtual GPS, hardened Native Android Auto, microG-RE, BYD EV, 120Hz AMOLED, and App Lock.
- **Gboard (`48` · [`Docs`](docs/gboard/README.md))**, **Brave Browser (`26` × `Stable` / `Beta` / `Nightly` · [`Docs`](docs/brave/README.md))**, **Truecaller (`14` · [`Docs`](docs/truecaller/README.md))**, **Duolingo (`11` · [`Docs`](docs/duolingo/README.md))**, **CamScanner (`10` · [`Docs`](docs/camscanner/README.md))**, and **1.1.1.1 (`8` · [`Docs`](docs/cloudflare1111/README.md))**: Clean UI, ad/telemetry removal, display comfort, and Aurora X0R v4.0.

</details>

---

## Build & Verify Locally

Requires **JDK 21**, **Python 3.10+**, and **Node.js 20+**:

```bash
# 1. Compile all 48 app suites, run unit tests, verify Android API 26+ & generate patches-list.json
./gradlew test :patches:buildAndroid :patches:checkAndroidApi :patches:generatePatchesList --no-daemon

# 2. Run all 9 automated CI quality, security, bytecode & localization gates
python3 scripts/portfolio_quality_gate.py --root . --strict-warnings
python3 scripts/feature_gap_gate.py --root . --strict
python3 scripts/localization_quality_gate.py --root . --strict
python3 scripts/support_center_gate.py --root . --strict
python3 scripts/verify_return_hooks_audit.py --root . --strict
node scripts/test_discord_bootstrap.mjs
python3 scripts/test_device_coordinator.py
python3 scripts/test_crash_triage_engine.py
python3 scripts/test_diagnostic_processor.py
```

The compiled Morphe bundle is emitted to `patches/build/libs/patches-*.mpp`.

---

## Repository Governance, Security & Licensing

| Document | Purpose |
| :--- | :--- |
| [**Contributing Guidelines**](.github/CONTRIBUTING.md) | End-to-end PR workflow, 3-tier verification pipeline, bytecode & API 26 rules, Conventional Commits |
| [**Code of Conduct**](.github/CODE_OF_CONDUCT.md) | Contributor Covenant v2.1 standards, engineering honesty, and 4-level transparent enforcement ladder |
| [**Security Policy**](.github/SECURITY.md) | Supported versions, in-scope vulnerability matrix, private disclosure SLA, and `gh attestation verify` guide |
| [**Support & Troubleshooting**](.github/SUPPORT.md) | In-app Aurora Support Center workflow, Issue forms, and official contact (`nguyenngocanhtuwork@gmail.com`) |
| [**GNU GPL v3.0 License**](LICENSE) & [**NOTICE**](NOTICE) | Full copyleft license text, Morphe GPL-3.0 §7(c) branding compliance, and complete third-party commit attributions |

<div align="center">
  <sub>Licensed under the <a href="LICENSE">GNU General Public License v3.0</a> &middot; Built with zero-compromise engineering for the Morphe Android ecosystem.</sub>
</div>
