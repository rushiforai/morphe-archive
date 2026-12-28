<div align="center">

**English** · [فارسی](README.fa.md) · [中文](README.zh.md)

![Arcgon banner](assets/banner.png)

# 🐉 Arcgon

### Arc's cozy UI, Gecko's heart ✨

*Real Firefox extensions, a tab strip, floating popups and per-site
superpowers — tucked inside the Arc Search interface we all fell for.*

![showcase](assets/showcase.gif)

[![Morphe](https://img.shields.io/badge/Morphe-patches-7D7585?style=for-the-badge)](https://morphe.software)
[![Arc Search](https://img.shields.io/badge/Arc%20Search-1.12.11-C99379?style=for-the-badge)](#-compatibility)
[![Gecko](https://img.shields.io/badge/Gecko-162-38506A?style=for-the-badge)](#-whats-inside)
[![License](https://img.shields.io/badge/license-GPL--3.0-7991A8?style=for-the-badge)](LICENSE)

</div>

---

## 🌙 What is Arcgon?

Arc Search had a *gorgeous* interface… and a rather sleepy engine.
Arcgon keeps the cozy Arc look and feel, but swaps the tab engine for
**Gecko/GeckoView** (the Firefox engine) — so the browser underneath
finally matches the beauty on top. 🦊💜

This repo is the **public, source-only** home of the Morphe patch set.
You bring your own copy of Arc Search, and
[Morphe](https://morphe.software) Manager (on-device) or Morphe Desktop
applies the patches locally, on your device. No Arc code, no prebuilt
APK, and no signing keys are distributed here — just patches, love,
and a little dragon tail. 🐉✨

## 🧸 Arcgon vs. stock Arc Search

| | 🌐 Stock Arc Search | 🐉 Arcgon |
|---|---|---|
| **Engine** | Chromium WebView | **Gecko / GeckoView 162** 🦊 |
| **Extensions** | ❌ none | ✅ real Firefox extensions (uBlock Origin, Dark Reader, …) with install confirmation |
| **Ad blocking** | built-in, basic | your choice of extension blockers 🛡️ |
| **Tab strip** | ❌ | ✅ desktop-style strip, top or bottom, rounded or flat, auto-hide |
| **Popups** | blocked / new tab | ✅ floating popup window with close + fullscreen |
| **Per-site settings** | minimal | ✅ JavaScript, cookies, autoplay, permissions, download manager, **timezone** 🌍 |
| **Timezone** | system only | ✅ global + per-site: system / manual search with pins 📌 / automatic from IP |
| **Video** | basic fullscreen | ✅ true immersive fullscreen, tab & popup |
| **Web prompts** | basic dialogs | ✅ all PromptDelegate sheets: select, date/time, color, auth, share… |
| **Downloads** | internal only | ✅ optional external download manager (ADM, 1DM+, …) |
| **Autofill / passkeys** | WebView-limited | ✅ Bitwarden autofill + passkeys 🔑 |
| **AI Summarize / Browse for Me** | Arc backend (gone 💤) | ✅ your own provider: OpenAI / Gemini / custom, your key, your model |
| **Error page** | plain | 🐉 *"A dragon ate this page."* |
| **Branding** | Arc | Arcgon logo (variant 7) + 3/6/8 icon options, rebranded onboarding |
| **Updates popup** | "Important updates…" 😴 | removed, forever |
| **Package** | `company.thebrowser.arc` | `company.thebrowser.arc.gecko.morphe`, side-by-side |

## ✨ What's inside

- 🦊 **Gecko engine** in every tab — real web compatibility, real extensions
- 🧩 **Extension manager** — AMO installs, popups, options pages, full-panel UI
- 🗂️ **Tab strip** — dynamic capsules, stable order, press/close animations
- 🪟 **Floating popups** — `window.open` and long-press *Open in Pop-up*
- 🌍 **Timezone control** — global & per-site, searchable, pinnable, IP-auto
- 🎬 **Video fullscreen** — immersive, orientation-aware, back-gesture friendly
- 🤖 **AI Provider** — Summarize & Browse for Me through your own API key
- 🔒 **Incognito tabs**, per-site permissions, tracking protection controls
- 📥 **External download manager** support + silent internal download notifications
- 🎨 **Arcgon branding** — layered adaptive icon (dragon tail in the
  monochrome layer, so themed icons & icon packs keep it 🐉)

## 📸 Screenshots

<div align="center">

<img src="assets/screenshots/splash.png" width="240" alt="Arcgon splash">
<img src="assets/screenshots/gecko-engine.png" width="240" alt="Gecko engine, Firefox on Linux">
<img src="assets/screenshots/settings.png" width="240" alt="Arcgon app settings">

</div>

## 📦 Compatibility

- 📱 Arc Search `company.thebrowser.arc`, version **1.12.11** only
  (the app is discontinued, so this target is stable — cozy forever)
- 🦾 arm64-v8a, Android 10+ (minSdk 29)
- 🏷️ Patched package: `company.thebrowser.arc.gecko.morphe`
  ("Arcgon Morphe") — installs **side-by-side** with Arc Search,
  your original app and data stay untouched 🤍

## 🚀 How to patch Arc Search with Morphe (complete guide)

Arcgon is **not** a ready-made APK. You patch your own copy of
Arc Search locally with Morphe, start to finish, like this 🐉

### 0. What you need

- 📱 An **arm64-v8a** Android phone, Android 10 or newer
- 🌐 **Arc Search 1.12.11** (`company.thebrowser.arc`) — this exact
  version only. Arc Search is discontinued and gone from Google Play,
  so if you don't already have it installed, you can get that version
  from [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download). Check the
  version says **1.12.11** before downloading; other versions won't
  patch. (We don't host the Arc APK ourselves — it's The Browser
  Company's app.)
- 🛠️ [Morphe Manager](https://morphe.software) on your phone, **or**
  Morphe Desktop on a computer (safer if your phone is low on RAM —
  patching a ~117 MB app on-device can run out of memory)
- 💾 A few hundred MB of free space for the patching process

### 1. Install Morphe Manager

Download and install [Morphe Manager](https://morphe.software) 📲
If Android asks, allow it to install unknown apps — it needs that
permission at the end to install your patched Arcgon.

### 2. Add Arcgon as a patch source

One tap: [**➕ Add Arcgon to Morphe**](https://morphe.software/add-source?github=Daaarlis/Arcgon-Morphe&name=Arcgon)

Or manually in Morphe Manager: **Sources → +** and add this repo
(`Daaarlis/Arcgon-Morphe`). A third option: download the `.mpp`
bundle from this repo's **Releases** and add it as a local source.

> ⚠️ If Arc Search doesn't show up in the app list later, delete the
> Arcgon source and add it again with the one-tap link — an old or
> half-imported source can silently contain zero patches.

### 3. Get Arc Search 1.12.11 ready

- **Already installed?** Perfect — Morphe can patch the installed
  app, splits and all. Just make sure it's version **1.12.11**
  (Settings → Apps → Arc Search).
- **Not installed?** Download the 1.12.11 APK from
  [APKCUBE](https://apkcube.com/arc-search-find-it-faster/company.thebrowser.arc/download) and keep the file
  handy; you'll pick it in Morphe in the next step. You don't need
  to install stock Arc first.

### 4. Patch it ✨

1. Open Morphe Manager and pick **Arc Search** from the app list
   (or choose the APK file you downloaded).
2. Make sure the version shown is **1.12.11**.
3. Select **all three** Arcgon patches — they work as a set:
   - **Arcgon Gecko engine**
   - **Arcgon resources**
   - **Arcgon native libraries**
4. Tap **Patch** and wait. This takes a while and the bundle is big
   (~99 MB, because it carries the whole Gecko engine) — keep the
   app open and the screen on.

**On a computer instead:** open Morphe Desktop, add the same Arcgon
source (or the `.mpp` from Releases), pick your Arc Search 1.12.11
APK, select the same three patches, patch, then copy the result to
your phone and install it.

### 5. Install Arcgon

When patching finishes, tap **Install**. Arcgon installs as
**Arcgon Morphe** (`company.thebrowser.arc.gecko.morphe`),
**side-by-side** with stock Arc Search — your original app and its
data are untouched, and you can uninstall either one independently.
No signature conflict, no need to remove anything first 🤍

### 6. First run 🐉

Open Arcgon Morphe and enjoy: install uBlock Origin or Dark Reader
from the Extensions section (every install asks for confirmation),
try the tab strip in Settings, long-press a link for
*Open in Pop-up*, and set your AI provider key if you want
Summarize / Browse for Me back.

### 🩹 Troubleshooting

- **Arc Search missing from Morphe's list** → delete the Arcgon
  source and re-add it with the one-tap link in step 2.
- **Patch fails / app not compatible** → your Arc Search isn't
  1.12.11 arm64. Check the version and architecture; that's the
  only supported target.
- **Patching crashes or runs out of memory** → use Morphe Desktop
  on a computer instead; same bundle, same result.
- **Install blocked** → allow Morphe Manager to install unknown
  apps in Android settings, then install again.
- **Something looks off after updating the bundle** → re-patch from
  a clean stock Arc Search 1.12.11; don't patch an already-patched
  Arcgon.

## 🛠️ How the patches are built

Bundle **0.3.4** is the clean public shape, verified by applying it
with Morphe Desktop to stock Arc 1.12.11:

- 🪡 Host hooks ship as **instruction-level diffs**
  (`patches/src/main/resources/arcgon/hooks.txt`) — only Arcgon's
  inserted/replaced instructions, anchored against stock classes.
  No Arc class bodies are carried.
- 📝 The manifest patch is **additions-only**
  (`manifest-additions.xml`); stock Arc's manifest is edited in place.
- 🦊 Gecko native libraries and `omni.ja` are fetched from Mozilla
  Maven (`org.mozilla.geckoview:geckoview-arm64-v8a:162.0.20261218144139`,
  sha256-pinned) at bundle-build time, never committed.
- ✅ Verification: zero resource-ID changes vs stock, identical class
  set, all 36 hook classes instruction-identical to the reference
  build. Details in [`docs/MORPHE_NOTES.md`](docs/MORPHE_NOTES.md).

The `.mpp` bundle is distributed as a **release asset**, not committed
to this repo. Honest limit: the payload/GeckoView extension dexes and
added resources are still produced by the private reference pipeline,
so the bundle cannot yet be rebuilt from this source alone. 🌱

## 🚫 Deliberately NOT in this repo

- Original Arc APK, decompiled Arc code, or modified Arc classes
- Built `.mpp` bundles or patched APKs (releases only)
- Signing keystores, passwords, API keys, or any secret 🔐
- GeckoView binaries (Mozilla, MPL-2.0; fetched from Maven at build time)

## 💌 Licenses & thanks

Patch source in this repository: **GPL-3.0** (see [`LICENSE`](LICENSE)).

Arc Search is © The Browser Company; this project is unaffiliated and
made out of love for a discontinued little browser. 🤍
Gecko/GeckoView is © Mozilla under MPL-2.0.
Morphe is its own wonderful thing — go say hi. ✨

<div align="center">

*🌙 made with love, stars & a little dragon tail 🐉*

</div>
