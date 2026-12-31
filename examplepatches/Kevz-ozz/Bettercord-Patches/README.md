<a id="top"></a>

<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/banner-holiday-2027.jpg" />
  <source media="(prefers-color-scheme: light)" srcset=".github/assets/banner-holiday-2027.jpg" />
  <img src=".github/assets/banner-holiday-2027.jpg" alt="Bettercord — Happy Holidays &amp; Hello 2027" width="100%" />
</picture>

<br/><br/>

<p>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.14"><img src="https://img.shields.io/badge/Stable-v0.0.14-c41e3a?style=flat-square&logo=github&logoColor=white" alt="Stable v0.0.14" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.15-beta.1"><img src="https://img.shields.io/badge/Beta-v0.0.15--beta.1-1b5e20?style=flat-square&logo=github&logoColor=white" alt="Beta v0.0.15-beta.1" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases"><img src="https://img.shields.io/github/downloads/Kevz-ozz/Bettercord-Patches/total?style=flat-square&color=1b5e20&label=Downloads" alt="Total Downloads" /></a>
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/stargazers"><img src="https://img.shields.io/github/stars/Kevz-ozz/Bettercord-Patches?style=flat-square&color=d4af37&label=Stars&logo=github&logoColor=white" alt="GitHub Stars" /></a>
  <a href="PATCHES.md"><img src="https://img.shields.io/badge/Morphe%20Patches-218-1e293b?style=flat-square" alt="218 Morphe Patches" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPL--3.0-0f172a?style=flat-square&labelColor=1e293b" alt="License GPL-3.0" /></a>
</p>

**218 offline-first patches, 32 QuickJS-NG Phoenix plugins, QoL tools, studios, and privacy guards for Discord on Android.**

<p>
  <a href="https://morphe.software/add-source?github=Kevz-ozz/Bettercord-Patches&name=Bettercord">
    <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44" />
  </a>
</p>

<p>
  <a href="#choose-your-track"><strong>Stable <code>v0.0.14</code></strong></a> &nbsp;·&nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.15-beta.1"><strong>Beta <code>v0.0.15-beta.1</code></strong></a> &nbsp;·&nbsp;
  <a href="#install-in-60-seconds"><strong>Install</strong></a> &nbsp;·&nbsp;
  <a href="#features"><strong>Features</strong></a> &nbsp;·&nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches/discussions/104"><strong>Discussions #104</strong></a> &nbsp;·&nbsp;
  <a href="#support-bettercord"><strong>Support</strong></a>
</p>

<p>
  <a href="https://github.com/sponsors/Kevz-ozz"><img src="https://img.shields.io/badge/Sponsor%20on%20GitHub-Kevz--ozz-c41e3a?style=for-the-badge&logo=githubsponsors&logoColor=white" alt="Sponsor on GitHub" height="32" /></a>
  &nbsp;
  <a href="https://ko-fi.com/kpatch"><img src="https://img.shields.io/badge/Buy%20a%20Ko--fi-kpatch-1b5e20?style=for-the-badge&logo=kofi&logoColor=white" alt="Buy a Ko-fi" height="32" /></a>
  &nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches"><img src="https://img.shields.io/badge/Star%20this%20Repo-%E2%AD%90-d4af37?style=for-the-badge&logo=github&logoColor=white" alt="Star this Repo" height="32" /></a>
</p>

<sub>🎄 Merry Christmas &nbsp;<img src=".github/assets/divider-dot.svg" width="8" height="8" alt="" />&nbsp; Happy New Year 2027 🎆 &nbsp;—&nbsp; thank you for every star, bug report, and test log!</sub>

</div>

<br/>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-split-dark.svg" />
  <img src=".github/assets/divider-split.svg" alt="" width="100%" />
</picture>

## What is Bettercord?

Bettercord is an **offline-first Morphe patch bundle** for Discord **`359.24 - Stable` (`359024`)** on Android. It adds customizable UI themes, chat and voice quality-of-life tools, built-in studios, and privacy blockers — with zero mandatory accounts or external trackers.

> [!NOTE]
> **Personal hobby project.** Bettercord is built for fun, so expect occasional bugs across Discord updates. Every feature toggle starts **off** by default — you only turn on what you want. For a more polished daily driver, consider a community-maintained Android Discord client mod with a full plugin ecosystem.

## Choose Your Track

| Channel | Branch | Version | Runtime &amp; Notes |
| :--- | :--- | :--- | :--- |
| **Stable** | `main` | [`v0.0.14`](https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.14) | Recommended default — selected automatically in Morphe Manager. |
| **Pre-release** | `dev` | [`v0.0.15-beta.1`](https://github.com/Kevz-ozz/Bettercord-Patches/releases/tag/v0.0.15-beta.1) | Opt-in beta (`refs/heads/dev/patches-bundle.json`) with newest UI, AI, and SFX updates. |

| Runtime Mode | Default | Best For |
| :--- | :--- | :--- |
| **Classic (React Native)** | **Yes (default)** | Everyday stability with all **218 patches** and studios. |
| **Phoenix Runtime** | Opt-in (`default = false`) | Trying the **32 QuickJS-NG Phoenix plugins** and experimental runtime. **Stay on classic Discord** is also opt-in (`default = false`). |

## Install in 60 Seconds

1. **Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases)** and tap **Add to Morphe** above (or add `https://github.com/Kevz-ozz/Bettercord-Patches` under **Sources → + → Remote**).
2. **Select Discord `359.24 - Stable` (`359024`)** (`.apkm` from APKMirror). Turn on **Custom branding** to install side-by-side as `com.discord.bettercord` (**Disable Play Store updates** stays on by default for non-mount installs).
3. **Patch, install, and open Discord Settings → Bettercord → Bettercord Hub** to turn on features one by one.

<details>
<summary><strong>Updating cleanly &amp; keystore notes</strong></summary>

<br/>

- Patched APKs are signed with your own Morphe keystore. Updating in-place works as long as you keep the same keystore and package name.
- Installing over stock `com.discord` requires uninstalling stock Discord first unless **Custom branding** is enabled.
- Bundle signature verification uses **`MorpheSig1` (Ed25519)** — public key [`morphe-signing.pub`](morphe-signing.pub) · fingerprint **`012b d0c1 2686 9d44`**.

</details>

<br/>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-split-dark.svg" />
  <img src=".github/assets/divider-split.svg" alt="" width="100%" />
</picture>

## Features

| Category | Highlights |
| :--- | :--- |
| **Hub &amp; Presets** | Collapsible **Features &amp; Patches** browser, category filters, typo-tolerant search, **BC1** setup codes, and 9 built-in **Presets &amp; Quick Setup** profiles with preview and undo. |
| **Themes &amp; Branding** | **APK-level:** custom name, side-by-side package (`com.discord.bettercord`), 16 icon colors, custom icons &amp; notification color. **In-app:** Pitch-black AMOLED, Custom Themes, Material You, Icon Packs &amp; live branding. |
| **Studios &amp; Social** | **Rich Presence Studio** (custom statuses, buttons, timers, saved profiles), **Achievements v2** (43 trophies, streaks, offline `bc1:` Friend Compare), and **Quest Studio**. |
| **Chat, Media &amp; Voice** | Keep deleted messages, persistent drafts, word filter, unread/mentions inbox, quick replies, invite preview, quiet hours, Translate (`/tr`), voice volume boost (up to 500%), keep screen awake &amp; Android 14–17 screenshare fixes. |
| **Privacy &amp; Safety** | Offline-first (only ReviewDB, Translate, Fix link previews &amp; Tenor GIFs touch external APIs when enabled). Includes Crash-Loop Safe Mode, per-hook circuit breakers, JSON backups &amp; Troubleshooting report. |

<details>
<summary><strong>What's new in <code>v0.0.15-beta.1</code></strong> — OpenRouter, Better Profile, Theme Surface Override &amp; Custom VC SFX</summary>

<br/>

| Area | Highlights |
| :--- | :--- |
| **UI &amp; Better Profile** | Global `bcUiTokens` design system, **Hub Builder v2**, reactive **Better Profile** redesign (Classic, Bento, Showcase, Minimal, Compact layouts + `BCP1:` share codes). |
| **Themes &amp; Styling** | 15 curated OLED/Dark/Light presets, offline hex generator, `BCT1:` share codes, live **Chat Row Preview**, **Theme Surface Override** (`OLED Slate` / `Pure AMOLED`) &amp; Smart OLED on Battery Saver. |
| **AI Reply &amp; OpenRouter** | First-class **OpenRouter** support (`#116`, reasoning mode), ~65% smaller context prompts, Smart Search cache, real request cancellation, live token readout &amp; Quick Personas. |
| **Voice, SFX &amp; Chat Rows** | Custom VC join/leave SFX (`#88` — drop `.ogg`/`.mp3`/`.wav` in `files/sfx/`), EQ preset manager, plus **8 new chat row patches** (`ownMessageHighlight`, `roleColorGutter`, `replyContextHighlight`, `zebraChatRows`, `botMessageDim`, `cleanEmbeds`, `hideChatReactions`, `attachmentInfo`). |
| **Fixes &amp; Diagnostics** | MediaTek Android 17 screenshare fix (`#118`), lower GC churn (`#103`), `preserveDisplayNameStyles` (`#50`/`#114`), HTTP `401`/`403`/`429` circuit breaker, and **Session Health** in Troubleshooting. |

</details>

[**Browse All 218 Patches (`PATCHES.md`)**](PATCHES.md) — complete auto-generated table of all 218 patches with descriptions and risk tiers.

## Reference &amp; Troubleshooting

<details>
<summary><strong>Risk Levels &amp; Transparency</strong> — Safe, Client-Only &amp; Account Risk tiers</summary>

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
<summary><strong>Bundle Signature &amp; Automated Verification</strong> — <code>MorpheSig1</code> (Ed25519)</summary>

<br/>

- **Public key:** [`morphe-signing.pub`](morphe-signing.pub) · **Fingerprint:** `012b d0c1 2686 9d44`
- **Automated checks:** `signature_audit.py` (HBC98 contract check), `runtime_audit.cjs --built` (AST, Rules of Hooks &amp; Node UI render), and `verify_apk.py` (patches the unmodified Discord `359.24` `.apkm` with Morphe CLI (all 218 patches), DEX linkage &amp; `MorpheSig1` check).
- **Manual-only:** Live voice calls, real DM sends, screenshare capture prompts, and Quest/Badge heartbeats.

</details>

<details>
<summary><strong>Troubleshooting &amp; Phoenix Logs</strong> — zero <code>adb</code> needed</summary>

<br/>

1. Open **Discord Settings → Bettercord → Troubleshooting** and copy the Troubleshooting report (no `adb` required).
2. Open a [**Bug report**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=bug_report.yml), [**Beta feedback**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=beta_feedback.yml), or use the temporary [**Phoenix diagnostic logs**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=phoenix_logs.yml) form if you saw Discord's Phoenix UI.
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
<summary><strong>Credits &amp; Translations</strong> — contributors &amp; attributions</summary>

<br/>

- **Contributors &amp; Thanks:** `@Deoxizn` (PR `#90`, Stay on classic Discord), `@KuroZantetsuken` (PR `#83`, Gemini Nano preview fallback), **QuickJS-NG** (MIT), and **`sunbird-tools`** (`sunbird` EUPL-1.2 / `morphe-patches` GPL-3.0).
- **Discord Achievements** (`achievements`) is inspired by **`ilickft`**'s Revenge Achievements plugin.
- **Translations:** Bettercord ships 29 non-English language packs alongside English. Non-English strings are machine-translated; fixes via PR or issues are welcome.
- **Bug reports, testing, translations &amp; ideas (`#1`–`#60`):** `@2kshoka`, `@6ixOnTop`, `@BIRDY141`, `@CheerioTheCat89`, `@CreeperboytriGM`, `@DeHaos`, `@Del235`, `@Everettwuzhere`, `@FexFIZZ`, `@HUE-Stern`, `@JokkoMoritz`, `@MalignantApoptosis`, `@NMBlanco`, `@NaenWhite`, `@Nebroc351`, `@Obegg`, `@PittePat`, `@RABIDYOTE`, `@Spirito90`, `@ViictorNunes`, `@XXXTofig`, `@Zolnyx`, `@dkhanh79`, `@dxckie-cell`, `@edentenza`, `@farizmohd70`, `@gaiseric56`, `@ha5680162-source`, `@ilickft`, `@ipratikbhoir`, `@kamadotanjirodemonlayerhashira-web`, `@keydolt`, `@kha0sk1ng`, `@masterwukong`, `@pohir88-lang`, `@r7c7d7`, `@semi-column`, `@undashdawn`, `@witherstormplaz`, `@Wolfkid200444`.
- Third-party attributions are listed in **[NOTICE](NOTICE)**.

</details>

<br/>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/divider-split-dark.svg" />
  <img src=".github/assets/divider-split.svg" alt="" width="100%" />
</picture>

## Community, Docs &amp; Contributing

[**Welcome to Discussions (`#104`)**](https://github.com/Kevz-ozz/Bettercord-Patches/discussions/104) &nbsp;·&nbsp; [**Beta Feedback**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=beta_feedback.yml) &nbsp;·&nbsp; [**Bug Reports**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=bug_report.yml) &nbsp;·&nbsp; [**Feature Requests**](https://github.com/Kevz-ozz/Bettercord-Patches/issues/new?template=feature_request.yml) &nbsp;·&nbsp; [**Contributing**](CONTRIBUTING.md) &nbsp;·&nbsp; [**Support**](SUPPORT.md) &nbsp;·&nbsp; [**Morphe Guide**](docs/morphe-patching-guide.md) &nbsp;·&nbsp; [**Changelog**](CHANGELOG.md) &nbsp;·&nbsp; [**Security**](SECURITY.md) &nbsp;·&nbsp; [**All Issues**](https://github.com/Kevz-ozz/Bettercord-Patches/issues)

<br/>

<div align="center">

<h2 id="support-bettercord">🎄 Support Bettercord into 2027 🎆</h2>

<p>Bettercord will always be free and open source. ❤️<br/>If it made your Discord a little cozier this holiday season, optional support helps cover dev and testing hours heading into 2027.</p>

<p>
  <a href="https://github.com/sponsors/Kevz-ozz"><img src="https://img.shields.io/badge/Sponsor%20on%20GitHub-Kevz--ozz-c41e3a?style=for-the-badge&logo=githubsponsors&logoColor=white" alt="Sponsor Kevz-ozz on GitHub" height="36" /></a>
  &nbsp;&nbsp;
  <a href="https://ko-fi.com/kpatch"><img src="https://img.shields.io/badge/Buy%20a%20Ko--fi-kpatch-1b5e20?style=for-the-badge&logo=kofi&logoColor=white" alt="Support kpatch on Ko-fi" height="36" /></a>
  &nbsp;&nbsp;
  <a href="https://github.com/Kevz-ozz/Bettercord-Patches"><img src="https://img.shields.io/badge/Star%20this%20Repo-%E2%AD%90-d4af37?style=for-the-badge&logo=github&logoColor=white" alt="Star this Repo" height="36" /></a>
</p>

<p><sub>Not able to donate right now? <strong>Dropping a ⭐ Star on the repo</strong> or sharing Bettercord with a friend helps just as much — here's to an awesome 2027! ✨</sub></p>

<p><sub><a href="#top"><strong>↑ Back to top</strong></a> &nbsp;·&nbsp; Released under <a href="LICENSE"><strong>GPL-3.0</strong></a> &nbsp;·&nbsp; Third-party attributions in <a href="NOTICE"><strong>NOTICE</strong></a></sub></p>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/footer-wave-dark.svg" />
  <img src=".github/assets/footer-wave-light.svg" alt="" width="100%" />
</picture>

</div>
