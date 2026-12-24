<div align="center">

<img src="patches-bundle.png" alt="ChapChap logo" width="96" height="96" />

# ChapChap

**Offline-first privacy, QoL tools, themes, studios and guard rails for Snapchat on Android — delivered as Morphe patches.**

<p>
  <a href="https://github.com/AP-Dro1d/ChapChap/releases/latest"><img src="https://img.shields.io/github/v/release/AP-Dro1d/ChapChap?include_prereleases&style=flat&label=release&color=6366f1" alt="Latest release" /></a>
  <a href="https://github.com/AP-Dro1d/ChapChap/tree/dev"><img src="https://img.shields.io/badge/channel-dev%20pre--release-f59e0b?style=flat" alt="Development pre-release" /></a>
  <a href="PATCHES.md"><img src="https://img.shields.io/badge/Snapchat-14.37.0.56%20%7C%2014.33.1.0-FFFC00?style=flat&logo=snapchat&logoColor=black" alt="Snapchat 14.37.0.56 and 14.33.1.0" /></a>
  <a href="PATCHES.md"><img src="https://img.shields.io/badge/Morphe%20Patches-206%20patches%20%C2%B7%2076%20options-10b981?style=flat" alt="206 Morphe patches and 76 options" /></a>
  <a href="#features"><img src="https://img.shields.io/badge/UI%20languages-English%20%7C%20T%C3%BCrk%C3%A7e-0ea5e9?style=flat" alt="Panel UI in English and Turkish" /></a>
  <a href="morphe-signing.pub"><img src="https://img.shields.io/badge/release%20signing-MorpheSig1%20Ed25519-475569?style=flat" alt="MorpheSig1 Ed25519 signed releases" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-475569?style=flat" alt="License GPL-3.0" /></a>
</p>

<a href="https://morphe.software/add-source?github=AP-Dro1d/ChapChap&name=ChapChap">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44" />
</a>

<p>
  <a href="#quick-install"><strong>Install</strong></a> &nbsp;·&nbsp;
  <a href="#channels"><strong>Channels</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#reference--troubleshooting"><strong>Troubleshooting</strong></a> &nbsp;·&nbsp;
  <a href="#credits"><strong>Credits</strong></a>
</p>

</div>

> [!NOTE]
> **Community hobby project — active pre-release.** ChapChap is not affiliated with or endorsed by Snap Inc. or Morphe. Snapchat updates can break hooks; supported targets are **14.37.0.56** and **14.33.1.0** only. Every registry feature is a separate selectable Morphe patch; runtime switches live inside **Chat tab ⋯ → Patch menu** (or **Settings → SnapTweaks**). Use only accounts you are comfortable testing modifications with. Never paste credentials, tokens or private chats into an issue.

## Quick Install

1. **Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases)** and tap **Add to Morphe** above (or add `https://github.com/AP-Dro1d/ChapChap` under **Sources → + → Remote**).
2. Enable **Pre-release patches** for **ChapChap** so the **`dev`** channel is selected (see [Channels](#channels)).
3. Provide an unpatched **Snapchat `14.37.0.56` or `14.33.1.0` `.apkm`** bundle, choose your patches, and patch. Keep **Spoof Snapchat signature** enabled — login fails on a re-signed APK without it.
4. Install the patched APK, open Snapchat → **Chat tab ⋯ → Patch menu** (the gear icon next to the header search also works), or **Settings → SnapTweaks**.

> Prefer manual? Download `patches-<version>.mpp` from the [latest release](https://github.com/AP-Dro1d/ChapChap/releases) and load it as a local patch bundle in Morphe Manager or Morphe Desktop.

## Channels

| Channel | Branch | Status | Notes |
| :--- | :--- | :--- | :--- |
| **Pre-release** | `dev` | **Active** — signed pre-releases | Semantic-release publishes a new prerelease for every `feat:` / `fix:` push and regenerates the patch list, README table and bundle JSON. Enable **Pre-release patches** in Morphe Manager. |
| **Stable** | `main` | Pending promotion | `main` has not been promoted yet. Stable promotion requires a manually confirmed Morphe flow merge from the tested `dev` revision. |

Each release is built by the `Release` GitHub Action, signed with **MorpheSig1 (Ed25519)** and verified against the committed `morphe-signing.pub`. See [Bundle Signature & Verification](#bundle-signature--verification).

## Features

| Category | Highlights |
| :--- | :--- |
| **Hub & Presets** | Bettercord-style SnapTweaks hub: collapsible categories, typo-tolerant search, **Jump** quick switcher, pinned favourites, recent history, 12 built-in **Presets** (Essentials, Clean Chat, Performance, Ghost Privacy, AMOLED Aurora, etc.) with preview and undo, welcome onboarding card, panel wallpaper gradients, in-app branding, performance mode, and **English / Türkçe app language** (the **App language (English / Türkçe)** patch option, plus the Language row on the hub, Quick Jump and System & diagnostics). |
| **App language (English / Türkçe) — patch option** | Selectable Morphe patch option with `English` / `Türkçe` values; the default is baked into `AndroidManifest` meta `fr.josselinonduty.snapchat.opt.app_language` (`0` / `1`, label strings also accepted). When selected it translates the **entire app**, not only the patch menu: Android 13+ per-app locale (`LocaleManager`) switches Snapchat itself to its bundled official Turkish resources (chat list, camera home, menus, settings, action sheets, prompts), while ChapChap's own UI, injected rows, dialogs, toasts and native menu entries switch through the 4,267-entry English→Turkish dictionary. If the patch is not selected and no in-app choice was saved, Snapchat's own locale stays under system control. Saved in-app choice overrides the patch default; switching works both `en` and `tr`, survives restarts, and legacy Android falls back to app locale configuration. |
| **Themes & Branding** | Light / Dark / AMOLED, 8 accents, Material You 3, custom JSON theme, **6 panel wallpapers**, in-app hub title/subtitle branding, icon-pack preview, liquid-glass tab switcher, optional black Spotlight bars, Snapchat app-theme presets, and Snapchat-native UI tokens. |
| **Messaging & Privacy** | Deleted Chats & Snaps presentation (inline/edit history/highlight style), persistent drafts, live character counter, expanded writer, quick replies, macros, text transforms, translation, ghost receipts/saves/typing/presence, screen shield, keyword highlights, spoiler word filter, quiet hours, message bookmarks, reminders, pinned conversations, local friend notes, and a confirmed **Link shortener** (is.gd / TinyURL). |
| **Media & Vault** | SnapVault auto-save (photo/video/audio), favourites, duplicate review, audio mini-player, photo Snap composer with built-in image editor, attachment compression, private upload names, full-quality option, profile picture and chat wallpaper downloaders, **local TXT + offline HTML chat transcript export**, and a **Reverse image search** launcher (Google Lens, TinEye, SauceNAO, Yandex). |
| **Travel & Automation** | Fake Traveler mock GPS with Valdi Snap Map right-rail button, teleport, saved places, OSRM routes, schedules, instant reset; **Auto Spotlight** (hidden-window upload; background loop avoids screen wake/black screen on Android 16+; scheduled loop returns Idle there, manual Run now works when interactive) (2–3 min alarm → `AutoSpotlightService` foreground service with specialUse type, ongoing silent notification and partial wake lock; behind-the-lock-screen stealth window where Android permits it; arms the next slot before and after each run; overlay/exact-alarm/battery-optimization prompts), Auto Snap, Auto Streak, scheduled native sender, auto-reply/read/open, and auto-delete controls. |
| **Safety & Diagnostics** | AppLock PIN, friend/group/call guards, **crash-loop safe mode**, Pause all, settings JSON backup/import, **Troubleshooting report** (dynamic Snapchat version, hook flags, manifest patch defaults, memory), **Raw data inspector** (copyable redacted local JSON), startup & memory report, cache cleaner, clear manual account backup/restore, and registry coverage audit. |
| **Lustx Universal Ports** | 10 opt-in standalone patches ported from [Lustx Patches](https://codeberg.org/10kx/lustx-patches): **Allow screenshots** (38 Window flag calls cleared), **Allow screen recording**, **Allow text selection** (21 calls), **Bypass screenshot detection** (7 observers blocked), **Force refresh rate** (60/90/120 Hz, also sets window `preferredRefreshRate`), **Toast on launch** (custom message/long), **Rename app label**, **Hide app icon**, **Strip sensitive permissions** (10 categories), **Spoof install source** (8 stores). See [`LUSTX_PORT.md`](LUSTX_PORT.md). |
| **Boot & Loading** | Official Snapchat boot screen + launcher alias icons replaced with the ChapChap monkey logo via the app theme's `windowBackground` drawable and every activity-alias `android:icon` (no extra Activity/overlay, no Snapchat ghost). |

[**Browse all 206 patches and 76 options (`PATCHES.md`)**](PATCHES.md) — Bettercord-style auto-generated table with risk tier, default and description for every patch. Every registry feature is its own selectable Morphe patch; the 244 UI-label hide rules are grouped into eight label-family options on one **Hide UI labels** patch; meaningful configuration lives in 76 options total (grouped hide-label switches, Auto Spotlight filters, sender cadence, fake score/streak values, language choices, hidden names, COF IDs, device overrides, emoji/theme JSON, start coordinates, Quiet hours and the 10 opt-in Lustx ports). The 408-entry baseline inventory is tracked in [`REGISTRY_COVERAGE.md`](REGISTRY_COVERAGE.md) and [`CHAPCHAP_LEDGER.md`](CHAPCHAP_LEDGER.md).

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.1.1](https://github.com/AP-Dro1d/ChapChap/releases/tag/v1.1.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**206 patches** · **76 options** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Options | Version | Package |
|---|---|---|---|---|---|
| 1 | [**Snapchat**](PATCHES.md#snapchat-comsnapchatandroid) | 206 | 76 | `14.37.0.56`, `14.33.1.0` | [`com.snapchat.android`](https://play.google.com/store/apps/details?id=com.snapchat.android) |
<!-- PATCHES_END -->

## Reference & Troubleshooting

<details>
<summary><strong>How patches, options and saved settings interact</strong></summary>

<br>

- **Patch inclusion** decides which features are enabled by default. Every registry toggle is its own patch: default-on features are ticked, default-off features are opt-in, and each selected toggle writes `true` to its manifest default. Core/module patches (`Spoof Snapchat signature`, `SnapTweaks Menu`, `Disable ads`, `Privacy controls`, etc.) supply the hooks and are pulled in automatically as dependencies.
- **Patch options** are written into `AndroidManifest.xml` as `fr.josselinonduty.snapchat.opt.<key>` defaults when the APK is patched. Choice patches expose their values; configurable patches expose only useful options (for example Auto Spotlight's interval, topics/keywords and bait filter, the sender cadence and content, the eight grouped Hide UI labels family switches, or Quiet hours). The 76 options stay well under the 180-option cap and avoid one-option-per-feature mirrors.
- **Saved values** in SnapTweaks SharedPreferences always win over patch defaults. An unselected managed toggle defaults to **off** on a fresh install; toggling it inside SnapTweaks saves your explicit choice from then on.
- **Pause all** keeps saved preferences but suspends optional effects. **Crash-loop safe mode** automatically enables Pause all after three Snapchat starts within 45 seconds without a healthy 15-second run.

</details>

<details>
<summary><strong>Risk labels & scope honesty</strong></summary>

<br>

ChapChap's `PATCHES.md` and Morphe rows use Bettercord-style risk prefixes: **Safe**, **Client-Only** and **Account Risk**. Inside the feature browser, tags are finer-grained:

- **Safe / Local** — UI, appearance, local archives, reminders and on-device helpers that make no Snapchat server requests.
- **Experimental** — hooks that depend on obfuscated Snapchat internals that may change between supported versions.
- **Advanced** — developer tooling such as config JSON export/import and the offline view inspector.
- **Account risk** — features that modify outgoing requests, automate native sends/posts, or spoof client state. Review each description before enabling.

Some baseline inventory entries (formerly `AUDIT` or `PREVIEW` in the 408 appendix, plus a few 14.33-only hooks such as COF Override and Old Bitmoji Selfie) are present for inventory completeness and may be inactive or preview-only on 14.37.0.56. Check [`REGISTRY_COVERAGE.md`](REGISTRY_COVERAGE.md) for per-key evidence and the latest test results below.

</details>

<details>
<summary><strong>Offline-first & network touches</strong></summary>

<br>

ChapTweaks is offline-first: settings, vault, notes, reminders, bookmarks, exports, transcripts and diagnostics stay on your device. The only features that contact external services when you enable them are:

- **Fake Traveler / Snap Map** — map tiles, place search and optional OSRM road routes.
- **Auto Spotlight** — downloads public trending Spotlight media/description before posting.
- **Instant translation / draft translator** — sends text to Google Translate endpoints (handles/URLs are masked; consent pref required).
- **Clean clipboard links** — pure local URL cleanup.

No login tokens or passwords are stored by the extension. Account backup/restore copies app files locally with manual confirmation.

</details>

<details>
<summary><strong>🛠️ Building from source & checks</strong></summary>

<br>

```bash
python tools/check_registry.py                 # 408-entry baseline audit + extension diff
python tools/generate_patch_options.py --check # confirms 206 patches / 76 options / 403 managed keys are current
./gradlew :patches:buildAndroid                 # builds patches/build/libs/patches-*.mpp
python .github/scripts/generate_patches_readme.py AP-Dro1d/ChapChap dev patches-list.json README.md PATCHES.md
```

Requirements: JDK 21, Android SDK for the extension module, Python 3.10+ for the registry/doc tools. Commits use Conventional Commits (`feat:`, `fix:`, `chore:`); semantic-release handles versioning, README/PATCHES generation, release notes and bundle JSON.

</details>

<details>
<summary><strong>Bundle Signature &amp; Verification</strong></summary>

<br>

- **Public key:** [`morphe-signing.pub`](morphe-signing.pub) — `BijiKrJ9LgDXwuQ+5WtnG8BFgmU2h2uYVhV3si5mrJg=`
- **Mechanism:** every release `.mpp` carries an embedded `MorpheSig1` Ed25519 signature in its ZIP comment; the same public key is published in `patches-bundle.json`.
- **Key rotation:** earlier `v1.0.0-dev.1` pointed at the upstream template public key without a matching private key here. Fresh ChapChap keys were generated with `./gradlew generateSigningKey`; Morphe Manager asks users to trust the new key once, then future signed releases verify automatically.
- **Patched APKs** are signed with your own Morphe keystore. Installing over stock `com.snapchat.android` requires uninstalling stock Snapchat first (or using a cloned package if you choose that workflow).

</details>

<details>
<summary><strong>Device test status & known gaps</strong></summary>

<br>

- Tested on a Galaxy S24-class device (`R5GL454L0GM`, Android 17/API 37) with Snapchat 14.37.0.56 (SM-S948B).
- Automated in-app self-tests cover message vault, composer/drafts, translators, quick replies, reminders, link tools, quiet hours, call tools, unread inbox, image editor, vault tools, diagnostics and more. The latest run results are recorded in [`TEST_REPORT.md`](TEST_REPORT.md) once published.
- Known 14.37 gaps: Auto Snap Streak long-press row injection, COF Override and Old Bitmoji Selfie hooks remain 14.33-only; native row decoration for deleted messages is partial; several guard dialogs are preview/self-test only; app-wide font override affects the ChapChap panel rather than all Snapchat text. These are tracked honestly in [`FEATURE_AUDIT.md`](FEATURE_AUDIT.md).

</details>

<details>
<summary><strong>Credits &amp; attributions</strong></summary>

<br>

- **Base patches / Morphe bundle:** josselinonduty/morphe-patches and MorpheApp patcher tooling (GPLv3).
- **UI and feature inspiration:** [Kevz-ozz/Bettercord-Patches](https://github.com/Kevz-ozz/Bettercord-Patches) (GPLv3) — hub layout, presets, risk/status presentation, built-in image editor, transcript export, wallpaper/branding/performance/crash-safe ideas and feature catalogue.
- **Universal patch ports:** [Lustx Patches by sqzass](https://codeberg.org/10kx/lustx-patches) (GPLv3) — Allow screenshots, Allow screen recording, Allow text selection, Bypass screenshot detection, Force refresh rate, Toast on launch, Rename app label, Hide app icon, Strip sensitive permissions, Spoof install source. Mapping and attribution: [`LUSTX_PORT.md`](LUSTX_PORT.md), notices: [`LUSTX_NOTICE.md`](LUSTX_NOTICE.md).
- **Ports & research:** hollowify / PurrfectSnap, SnapTweaks and the original ChapChap 408-entry registry appendix.
- Full third-party notices are in [`NOTICE`](NOTICE), [`LUSTX_NOTICE.md`](LUSTX_NOTICE.md) and [`LICENSE`](LICENSE).

</details>

## Docs & Contributing

[**All patches (`PATCHES.md`)**](PATCHES.md) &nbsp;·&nbsp; [**Lustx ports**](LUSTX_PORT.md) &nbsp;·&nbsp; [**Registry coverage**](REGISTRY_COVERAGE.md) &nbsp;·&nbsp; [**Feature audit**](FEATURE_AUDIT.md) &nbsp;·&nbsp; [**Changelog**](CHANGELOG.md) &nbsp;·&nbsp; [**Contributing**](CONTRIBUTING.md) &nbsp;·&nbsp; [**Bug reports**](https://github.com/AP-Dro1d/ChapChap/issues/new/choose) &nbsp;·&nbsp; [**All issues**](https://github.com/AP-Dro1d/ChapChap/issues)

<br>

<div align="center">

Released under <a href="LICENSE"><strong>GPL-3.0</strong></a> with Morphe additional terms · third-party attributions in <a href="NOTICE"><strong>NOTICE</strong></a>

<sub>Unofficial community project, not affiliated with or endorsed by Morphe, Snap Inc. or Bettercord. Trademarks belong to their owners.</sub>

</div>
