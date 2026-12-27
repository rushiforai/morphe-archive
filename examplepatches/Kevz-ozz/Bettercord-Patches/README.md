<div align="center">

<img src="patches-bundle.png" alt="Bettercord logo" width="96" height="96" />

# 🎄 Bettercord

**218 offline-first patches, 32 QuickJS-NG Phoenix plugins, QoL tools, studios, and privacy guards for Discord on Android.**

<sub>❄️ Happy Holidays from Bettercord! ❄️</sub>

<p>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.14"><img src="https://img.shields.io/badge/Latest%20Release-v0.0.14-c41e3a?style=flat-square&logo=github&logoColor=white" alt="Latest Release v0.0.14" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases"><img src="https://img.shields.io/github/downloads/Kevz-ozz/Bettercord-Patches/total?style=flat-square&color=1b5e20&label=Downloads" alt="Total Downloads" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/stargazers"><img src="https://img.shields.io/github/stars/Kevz-ozz/Bettercord-Patches?style=flat-square&color=d4af37&label=Stars&logo=github&logoColor=white" alt="GitHub Stars" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases/latest"><img src="https://img.shields.io/badge/Discord-359.24%20Stable-1b5e20?style=flat-square&logo=discord&logoColor=white" alt="Discord 359.24 Stable" /></a>
  <a href="PATCHES.md"><img src="https://img.shields.io/badge/Morphe%20Patches-218-c41e3a?style=flat-square" alt="218 Morphe Patches" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-1b5e20?style=flat-square" alt="License GPL-3.0" /></a>
</p>

<a href="https://morphe.software/add-source?github=Kevz-ozz/Bettercord-Patches&name=Bettercord">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44" />
</a>

<p>
  <a href="#quick-install"><strong>Install</strong></a> &nbsp;·&nbsp;
  <a href="#stable-vs-pre-release"><strong>Releases</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="#reference--troubleshooting"><strong>Troubleshooting</strong></a> &nbsp;·&nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/discussions"><strong>Discussions</strong></a> &nbsp;·&nbsp;
  <a href="#support-bettercord"><strong>Support</strong></a>
</p>

<p>
  <a href="https://github.com/sponsors/Kevz-ozz"><img src="https://img.shields.io/badge/Sponsor%20on%20GitHub-Kevz--ozz-c41e3a?style=for-the-badge&logo=githubsponsors&logoColor=white" alt="Sponsor on GitHub" height="32" /></a>
  &nbsp;
  <a href="https://ko-fi.com/kpatch"><img src="https://img.shields.io/badge/Buy%20a%20Ko--fi-kpatch-1b5e20?style=for-the-badge&logo=kofi&logoColor=white" alt="Buy a Ko-fi" height="32" /></a>
  &nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches"><img src="https://img.shields.io/badge/Star%20this%20Repo-%E2%AD%90-d4af37?style=for-the-badge&logo=github&logoColor=white" alt="Star this Repo" height="32" /></a>
</p>

<sub>🎁 Not able to donate right now? Dropping a <strong>⭐ Star</strong> on the repo (or sharing it with a friend) helps just as much and keeps Bettercord growing!</sub>

</div>

> [!NOTE]
> **Personal hobby project.** Bettercord is built for fun, so expect occasional bugs and breakage across Discord updates. All feature toggles start **off** by default — you only turn on what you want. For a more polished daily driver, consider a community-maintained Android Discord client mod with a full plugin ecosystem.

## Quick Install

1. **Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases)** and tap **Add to Morphe** above (or add `https://github.com/Kevz-ozz/Bettercord-Patches` under **Sources → + → Remote**).
2. **Select Discord `359.24 - Stable` (`359024`)** (`.apkm` from APKMirror). Turn on **Custom branding** if you want Bettercord installed side-by-side as `com.discord.bettercord` (**Disable Play Store updates** stays on by default for non-mount installs).
3. **Patch, install, and open Discord Settings → Bettercord → Bettercord Hub** to enable features one by one.

## Stable vs. Pre-release

| Channel | Branch | Version | Notes |
| :--- | :--- | :--- | :--- |
| **Stable** | `main` | [`v0.0.14`](https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.14) | Recommended default — selected automatically in Morphe Manager. |
| **Pre-release** | `dev` | [`v0.0.14`](https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.14) | No newer pre-release yet — matches current stable (`refs/heads/dev/patches-bundle.json`). |

**Current status:** Targeting Discord **`359.24 - Stable` (`359024`)** with **`218` patches** and **`32` opt-in QuickJS-NG Phoenix plugins** signed via **`MorpheSig1` (Ed25519)**. Classic React Native remains default; Phoenix Runtime and Stay on classic Discord are both opt-in (`default = false`).

## Features

| Category | Highlights |
| :--- | :--- |
| **Hub & Presets** | Collapsible **Features & Patches** browser, category filters, typo-tolerant search, and 9 built-in **Presets & Quick Setup** profiles with preview and undo. |
| **Themes & Branding** | **APK-level:** custom name, side-by-side package (`com.discord.bettercord`), 16 icon colors, custom icons & notification color. **In-app:** Pitch-black AMOLED, Custom Themes, Material You, Icon Packs & live branding. |
| **Studios & Social** | **Rich Presence Studio** (custom statuses, buttons, timers, saved profiles), **Achievements v2** (43 trophies, streaks, offline `bc1:` Friend Compare), and **Quest Studio**. |
| **Chat, Media & Voice** | Keep deleted messages, persistent drafts, word filter, unread/mentions inbox, quick replies, invite preview, quiet hours, Translate (`/tr`), voice volume boost (up to 500%), keep screen awake & Android 14–17 screenshare fixes. |
| **Privacy & Safety** | Offline-first (only ReviewDB, Translate, Fix link previews & Tenor GIFs touch external APIs when enabled). Includes Crash-Loop Safe Mode, per-hook circuit breakers, JSON backups & Troubleshooting report. |

[**Browse All 218 Patches (`PATCHES.md`)**](PATCHES.md) — complete auto-generated table of all 218 patches with descriptions and risk tiers.

## Reference & Troubleshooting

<details>
<summary><strong>Risk Levels & Transparency</strong> — Safe, Client-Only & Account Risk tiers</summary>

<br/>

Every feature starts **disabled** until you turn it on inside Discord. Patches are grouped into three tiers across Morphe descriptions and in-app settings cards:

| Tier | What It Means | Patches |
| :--- | :--- | :--- |
| **Safe** | Local UI, QoL, appearance, voice comfort, or privacy guards that do not spoof Discord state or automate API calls. | All remaining 205 patches (composer counter, persistent drafts, Theme Gallery, Custom Wallpapers, Custom Add-ons, quiet hours, chat export, local nicknames, user timezones, reminders, timestamp builder, etc.) |
| **Client-Only** | Unlocks client UI controls locally or uses a local fallback; Discord's servers may still enforce Nitro/entitlement limits. | `Unlock 1080p/60fps streaming`, `Unlock soundboard sounds`, `Unlock Spotify free features`, `Unlock Nitro themes`, `Unlock app icons`, `Send Nitro stickers and emojis as links`, `Force Krisp fullband noise cancellation` |
| **Account Risk** | Spoofs client/gateway state, automates heartbeats, creates rapid extra API calls, or permanently deletes channels without confirmation. Requires an in-app confirmation before turning on. | `Complete badges automatically`, `Complete Quests automatically`, `Platform spoof`, `Delete without a trace`, `Edit without "(edited)"`, `Fast delete channels` |

</details>

<details>
<summary><strong>Privacy Patches</strong> — 5 blockers on by default</summary>

<br/>

| Patch | What It Stops |
| :--- | :--- |
| **Disable analytics** | Discord usage and event tracking |
| **Disable crash reporting** | Sentry crash uploads and breadcrumbs |
| **Disable telemetry and touch logging** | Frame jank telemetry, TTI markers, and tap logging |
| **Disable advertising identifiers** | Reading your Android Google Advertising ID |
| **Disable install attribution** | AppsFlyer install and session tracking |

</details>

<details>
<summary><strong>Bundle Signature & Automated Verification</strong> — <code>MorpheSig1</code> (Ed25519)</summary>

<br/>

- **Public key:** [`morphe-signing.pub`](morphe-signing.pub) · **Fingerprint:** `012b d0c1 2686 9d44`
- **Keystore note:** Patched APKs are signed with your own Morphe keystore. Installing over `com.discord` requires uninstalling stock Discord first unless **Custom branding** is enabled.
- **Automated checks:** `signature_audit.py` (HBC98 contract check), `runtime_audit.cjs --built` (AST, Rules of Hooks & Node UI render), and `verify_apk.py` (patches the unmodified Discord `359.24` `.apkm` with Morphe CLI (all 218 patches), DEX linkage & `MorpheSig1` check).
- **Manual-only:** Live voice calls, real DM sends, screenshare capture prompts, and Quest/Badge heartbeats.

</details>

<details>
<summary><strong>Troubleshooting & Phoenix Logs</strong> — zero <code>adb</code> needed</summary>

<br/>

1. Open **Discord Settings → Bettercord → Troubleshooting** and copy the Troubleshooting report (no `adb` required).
2. Open a [**Bug report**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=bug_report.yml) — or use the temporary [**Phoenix diagnostic logs**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=phoenix_logs.yml) form if you saw Discord's Phoenix UI.
3. Never paste tokens, passwords, or private messages.

</details>

<details>
<summary><strong>Building From Source</strong> — Python 3.10+, Java 21, Node 24</summary>

<br/>

```bash
python3 scripts/sign_bundle.py --self-test    # verifies MorpheSig1 against Morphe's Ed25519 vector
python3 scripts/build.py                      # builds & signs patches/build/libs/patches-0.0.14.mpp + PATCHES.md
python3 scripts/build.py --check-metadata     # validates patches-bundle.json, public_key & Morphe DEX linkage
python3 scripts/release_notes.py --check      # validates CHANGELOG.md format for Morphe Manager
python3 scripts/hbc/signature_audit.py        # audits runtime module/export contracts against Discord 359.24 HBC98
node scripts/hbc/runtime_audit.cjs --built    # AST scope, dead-code, Rules-of-Hooks & full UI render audit
python3 scripts/verify_apk.py <discord.apkm>  # patches & verifies signed APK via Morphe CLI + VerifyApkKt
```

</details>

<details>
<summary><strong>Credits & Translations</strong> — contributors & attributions</summary>

<br/>

- **Contributors & Thanks (`v0.0.14`):** `@Deoxizn` (PR `#90`, Stay on classic Discord), `@KuroZantetsuken` (PR `#83`, Gemini Nano preview fallback), **QuickJS-NG** (MIT), and **`sunbird-tools`** (`sunbird` EUPL-1.2 / `morphe-patches` GPL-3.0).
- **Discord Achievements** (`achievements`) is inspired by **`ilickft`**'s Revenge Achievements plugin.
- **Translations:** Bettercord ships 29 non-English language packs alongside English. Non-English strings are machine-translated; fixes via PR or issues are welcome.
- **Bug reports, testing, translations & ideas (`#1`–`#60`):** `@2kshoka`, `@6ixOnTop`, `@BIRDY141`, `@CheerioTheCat89`, `@CreeperboytriGM`, `@DeHaos`, `@Del235`, `@Everettwuzhere`, `@FexFIZZ`, `@HUE-Stern`, `@JokkoMoritz`, `@MalignantApoptosis`, `@NMBlanco`, `@NaenWhite`, `@Nebroc351`, `@Obegg`, `@PittePat`, `@RABIDYOTE`, `@Spirito90`, `@ViictorNunes`, `@XXXTofig`, `@Zolnyx`, `@dkhanh79`, `@dxckie-cell`, `@edentenza`, `@farizmohd70`, `@gaiseric56`, `@ha5680162-source`, `@ilickft`, `@ipratikbhoir`, `@kamadotanjirodemonlayerhashira-web`, `@keydolt`, `@kha0sk1ng`, `@masterwukong`, `@pohir88-lang`, `@r7c7d7`, `@semi-column`, `@undashdawn`, `@witherstormplaz`, `@Wolfkid200444`.
- Third-party attributions are listed in **[NOTICE](NOTICE)**.

</details>

## Docs & Contributing

[**Morphe Patching Guide**](docs/morphe-patching-guide.md) &nbsp;·&nbsp; [**Changelog**](CHANGELOG.md) &nbsp;·&nbsp; [**Contributing**](CONTRIBUTING.md) &nbsp;·&nbsp; [**Support**](SUPPORT.md) &nbsp;·&nbsp; [**Security**](SECURITY.md) &nbsp;·&nbsp; [**Discussions**](https://github.com/Kevz-ozz/Bettercord-Patches/discussions) &nbsp;·&nbsp; [**Feature Requests**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=feature_request.yml) &nbsp;·&nbsp; [**Bug Reports**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=bug_report.yml) &nbsp;·&nbsp; [**Phoenix Logs**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=phoenix_logs.yml) &nbsp;·&nbsp; [**All Issues**](https://github.com/Kevz-ozz/Bettercord-Patches/issues)

<br/>

<div align="center">

<h2 id="support-bettercord">🎁 Support Bettercord</h2>

<p>Bettercord will always be free and open source. ❤️<br/>If it makes Discord a little cozier this holiday season, optional support helps cover dev and testing hours.</p>

<p>
  <a href="https://github.com/sponsors/Kevz-ozz"><img src="https://img.shields.io/badge/Sponsor%20on%20GitHub-Kevz--ozz-c41e3a?style=for-the-badge&logo=githubsponsors&logoColor=white" alt="Sponsor Kevz-ozz on GitHub" height="36" /></a>
  &nbsp;&nbsp;
  <a href="https://ko-fi.com/kpatch"><img src="https://img.shields.io/badge/Buy%20a%20Ko--fi-kpatch-1b5e20?style=for-the-badge&logo=kofi&logoColor=white" alt="Support kpatch on Ko-fi" height="36" /></a>
  &nbsp;&nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches"><img src="https://img.shields.io/badge/Star%20this%20Repo-%E2%AD%90-d4af37?style=for-the-badge&logo=github&logoColor=white" alt="Star this Repo" height="36" /></a>
</p>

<p><sub>Not able to donate right now? <strong>Dropping a ⭐ Star on the repo</strong> or sharing Bettercord with a friend helps just as much — thank you for being here! 🎄</sub></p>

<p><sub>Released under <a href="LICENSE"><strong>GPL-3.0</strong></a> · Third-party attributions in <a href="NOTICE"><strong>NOTICE</strong></a></sub></p>

</div>
