<div align="center">

<img src="patches-bundle.png" alt="Bettercord" width="96" height="96" />

# Bettercord

**188 offline-first patches, QoL tools, Quest Studio, Rich Presence Studio, Custom Branding, and privacy guards for Discord on Android.**  
Built for **[Morphe](https://morphe.software)** (Morphe Manager & Morphe CLI) and cryptographically signed with **`MorpheSig1` (Ed25519)**.

> [!CAUTION]
> **Personal For-Fun Project — Expect Bugs & Use Caution**  
> Bettercord is built purely for fun as a personal hobby project. **There will be bugs, rough edges, and breakage across Discord updates — use at your own caution.**  
> For a more polished daily driver, consider using an active, **community-maintained Android Discord client modification / companion plugin & theme loader** built around a full open-source plugin ecosystem instead of a solo patch pack.

[![Release](https://img.shields.io/github/v/release/Kevz-ozz/Bettercord-Patches?style=flat-square&color=6366f1&label=Release)](https://github.com/Kevz-ozz/Bettercord-Patches/releases/latest)
[![Discord Target](https://img.shields.io/badge/Discord-357.17%20Stable-5865F2?style=flat-square&logo=discord&logoColor=white)](https://github.com/Kevz-ozz/Bettercord-Patches/releases/latest)
[![Patches](https://img.shields.io/badge/Morphe%20Patches-188-10b981?style=flat-square)](PATCHES.md)
[![Signed](https://img.shields.io/badge/MorpheSig1-Ed25519%20Signed-0ea5e9?style=flat-square)](morphe-signing.pub)
[![Ko-fi](https://img.shields.io/badge/Support-Ko--fi-ff5e5b?style=flat-square&logo=ko-fi&logoColor=white)](https://ko-fi.com/kpatch)
[![Build](https://img.shields.io/github/actions/workflow/status/Kevz-ozz/Bettercord-Patches/build.yml?branch=main&style=flat-square&label=CI)](https://github.com/Kevz-ozz/Bettercord-Patches/actions)
[![License](https://img.shields.io/github/license/Kevz-ozz/Bettercord-Patches?style=flat-square&color=475569)](LICENSE)

<br/>

<a href="https://morphe.software/add-source?github=Kevz-ozz/Bettercord-Patches&name=Bettercord">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="44" />
</a>

<br/>

[**Browse All 188 Patches (`PATCHES.md`)**](PATCHES.md) &nbsp;·&nbsp; [**Download Latest `.mpp`**](https://github.com/Kevz-ozz/Bettercord-Patches/releases/latest) &nbsp;·&nbsp; [**Changelog**](CHANGELOG.md) &nbsp;·&nbsp; [**Support on Ko-fi**](https://ko-fi.com/kpatch)

</div>

---

## Quick Install

1. Install **[Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases)** on your Android phone.
2. Add Bettercord as a patch source (pick any option):
   - **1-Tap Button (Morphe Manager 2.9+):** Tap the **Add to Morphe** button above on your phone.
   - **Manual Remote Source:** Open **Sources → + → Remote** and paste:
     ```text
     https://github.com/Kevz-ozz/Bettercord-Patches
     ```
   - **Local `.mpp` File:** Grab `patches-0.0.13.mpp` from [Releases](https://github.com/Kevz-ozz/Bettercord-Patches/releases/latest) and pick it under **Sources → + → Local**.
3. Pick the unmodified **Discord `357.17 - Stable`** (`357017`) `.apkm` from APKMirror in Morphe Manager.
4. *(Optional)* Enable **Custom branding** to install Bettercord side-by-side next to stock Discord as `com.discord.bettercord` with your own name, icon, fit mode, and notification color (**Disable Play Store updates** stays on by default for non-mount installs to stop Google Play from nagging stock-package `com.discord` installs).
5. Patch, install, and open **Discord Settings → Bettercord → Bettercord Hub** to turn on what you want. Every feature starts **off** by default.

> **Bundle Signature (`MorpheSig1`):** Official releases are signed with Ed25519 (public key in [`morphe-signing.pub`](morphe-signing.pub), fingerprint `012b d0c1 2686 9d44`).  
> **Keystore Note:** Patched APKs are signed with your own Morphe keystore. Installing directly over `com.discord` requires uninstalling stock Discord first unless you enable **Custom branding**.

---

## Risk Levels & Transparency

Every feature starts **disabled** until you turn it on inside Discord. Patches are grouped into three explicit tiers across Morphe patch descriptions and in-app settings cards:

| Tier | What It Means | Patches |
| :--- | :--- | :--- |
| **Safe** | Local UI, QoL, appearance, voice comfort, or privacy guards that do not spoof Discord state or automate API calls. | All remaining 175 patches (composer counter, persistent drafts, Theme Gallery, Custom Wallpapers, Custom Add-ons, quiet hours, chat export, local nicknames, user timezones, reminders, timestamp builder, etc.) |
| **Client-Only** | Unlocks client UI controls locally or uses a local fallback; Discord's servers may still enforce Nitro/entitlement limits. | `Unlock 1080p/60fps streaming`, `Unlock soundboard sounds`, `Unlock Spotify free features`, `Unlock Nitro themes`, `Unlock app icons`, `Send Nitro stickers and emojis as links`, `Force Krisp fullband noise cancellation` |
| **Account Risk** | Spoofs client/gateway state, automates heartbeats, creates rapid extra API calls, or permanently deletes channels without confirmation. Requires an in-app confirmation before turning on. | `Complete badges automatically`, `Complete Quests automatically`, `Platform spoof`, `Delete without a trace`, `Edit without "(edited)"`, `Fast delete channels` |

> **Translations:** Bettercord ships 29 non-English language packs alongside English. Non-English strings are machine-translated; fixes via PR or issues are welcome.

---

## Highlights

| Area | What's Included |
| :--- | :--- |
| **Bettercord Hub & Presets** | Collapsible **Features & Patches** browser with 1-tap category filters & typo-tolerant search, and **Presets & Quick Setup** (9 built-in profiles, preview, undo & custom presets). |
| **Achievements & Social** | **Discord Achievements v2** (43 Bronze–Platinum trophies across 6 categories, secret milestones, daily streaks, per-account progress, share cards & offline `bc1:` **Friend Compare**). |
| **Rich Presence Studio** | Custom Playing / Streaming / Listening / Watching / Competing statuses with external image URLs, 2 clickable buttons, party size, timers, saved profiles & Activity Sharing checks. |
| **Custom Branding & AMOLED** | **APK-level:** Custom app name, side-by-side package (`com.discord.bettercord`), 16 icon colors, custom PNG/JPG/WebP icons & notification color.<br/>**In-app:** Built-in **Pitch-black AMOLED**, Custom Themes, Material You, Icon Packs & live branding. |
| **Daily QoL & Voice** | **Word filter**, **Unread & mentions inbox**, **Quick replies**, **Invite preview**, **Animation speed & smoothness**, Keep deleted messages, Persistent drafts, Quiet hours, Share as quote, Voice volume boost (up to 500%), Keep screen awake, Auto-mute new servers, Recent channels, Translate (`/tr`) & Android 14–17 screenshare fixes. |
| **Safety & Diagnostics** | **Offline-first** (only ReviewDB, Translate, Fix link previews & Tenor GIFs use external APIs when enabled). Includes Crash-Loop Safe Mode (native + JS), per-hook & Flux circuit breakers, JSON backups & crash viewer. |

---

## What's Tested vs Manual-Only

| Verification Layer | What Is Checked Automatically |
| :--- | :--- |
| **Bytecode & Contract Audit** | `scripts/hbc/signature_audit.py` verifies all runtime contract targets (module/export pairs and critical deep symbols) directly against the stock Discord `357.17` HBC98 bundle. |
| **Static & UI Render Audit** | `scripts/hbc/runtime_audit.cjs --built` checks AST scope, Rules of Hooks, Hermes HBC98 compilation, and renders every Bettercord settings screen cleanly in Node. |
| **APK Patch & Linkage Audit** | `scripts/verify_apk.py` patches the unmodified Discord `357.17` `.apkm` with Morphe CLI (all 188 patches), verifies DEX linkage (`check_mpp_dex_linkage`), `VerifyApkKt`, and `MorpheSig1` Ed25519 signature. |
| **Live Device Smoke Test** | `scripts/device_probe.py` installs and cold-boots the patched `com.discord.bettercord` APK on Android over ADB and checks for clean launch with 0 JS/native crashes in `logcat`. Interactive user-only actions (live voice calls, real DM sends, screenshare capture prompts, Quest/Badge heartbeats) are marked manual-only and are not faked. |

---

## Privacy Patches *(On by Default)*

| Patch | What It Stops |
| :--- | :--- |
| **Disable analytics** | Discord usage and event tracking |
| **Disable crash reporting** | Sentry crash uploads and breadcrumbs |
| **Disable telemetry and touch logging** | Frame jank telemetry, TTI markers, and tap logging |
| **Disable advertising identifiers** | Reading your Android Google Advertising ID |
| **Disable install attribution** | AppsFlyer install and session tracking |

See **[PATCHES.md](PATCHES.md)** for the complete auto-generated table of all 188 patches with risk tiers and descriptions.

---

## Building From Source

Requires **Python 3.10+**, **Java 21**, and **Node.js 20+**.

```bash
python3 scripts/sign_bundle.py --self-test    # verifies MorpheSig1 against Morphe's official Ed25519 vector
python3 scripts/build.py                      # builds & signs patches/build/libs/patches-0.0.13.mpp + PATCHES.md
python3 scripts/build.py --check-metadata     # validates patches-bundle.json, public_key & Morphe DEX linkage
python3 scripts/release_notes.py --check      # validates CHANGELOG.md format for Morphe Manager
python3 scripts/hbc/signature_audit.py        # audits all runtime module/export contracts against Discord 357.17 HBC98
node scripts/hbc/runtime_audit.cjs --built    # AST scope, dead-code, Rules-of-Hooks & full UI render audit
python3 scripts/verify_apk.py <discord.apkm>  # patches & verifies signed APK via Morphe CLI + VerifyApkKt
```

---

## Credits

### Upstream Inspirations & Assets
* **Discord Achievements** (`achievements`) is inspired by **`ilickft`**'s Revenge Achievements plugin.
* Community plugin ideas, Quests references (`@Wolfkid200444`, `@dxckie-cell`, `aamiaa`, `nicola02nb`), icon packs (`nexpid`), and third-party attributions are listed in **[NOTICE](NOTICE)**.

### Bug Reporters & Feature Contributors
Huge thanks to everyone who reported bugs, shared logs, tested builds, or suggested features on GitHub (`#1`–`#48`):
* `@2kshoka`, `@6ixOnTop`, `@BIRDY141`, `@CheerioTheCat89`, `@CreeperboytriGM`, `@DeHaos`, `@Del235`, `@Everettwuzhere`, `@FexFIZZ`, `@HUE-Stern`, `@JokkoMoritz`, `@MalignantApoptosis`, `@NMBlanco`, `@NaenWhite`, `@Nebroc351`, `@RABIDYOTE`, `@Spirito90`, `@ViictorNunes`, `@XXXTofig`, `@Zolnyx`, `@dkhanh79`, `@dxckie-cell`, `@edentenza`, `@farizmohd70`, `@gaiseric56`, `@ha5680162-source`, `@ilickft`, `@ipratikbhoir`, `@kamadotanjirodemonlayerhashira-web`, `@keydolt`, `@kha0sk1ng`, `@masterwukong`, `@pohir88-lang`, `@r7c7d7`, `@undashdawn`, `@Wolfkid200444`.
* Third-party attributions are listed in **[NOTICE](NOTICE)**.

## License

Released under **[GPL-3.0](LICENSE)**. Third-party attributions are in **[NOTICE](NOTICE)**.
