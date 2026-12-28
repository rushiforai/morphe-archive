# r/CraBrowser post draft — for Darlis approval, do not post yet

**Title:** Arcgon — Arc Search's cozy UI with a Gecko (Firefox) heart 🐉

**Body:**

Hi everyone! 👋

I loved Arc Search's interface, but its engine always felt like the
weak part — and now that Arc Search is discontinued, I wanted to keep
the cozy UI alive with a stronger heart. So I built **Arcgon**: a
Morphe patch set that swaps Arc Search's tab engine for
**Gecko/GeckoView** (the Firefox engine), while keeping Arc's look
and feel.

**What you get:**

- 🦊 Real Firefox extensions (uBlock Origin, Dark Reader, …) with
  install confirmation, popups and options pages
- 🗂️ A desktop-style tab strip (top or bottom, rounded or flat)
- 🪟 Floating popup windows for `window.open` and long-press links
- 🌍 Per-site settings, including global + per-site **timezone**
  (system / searchable manual with pins / automatic from IP)
- 🎬 True immersive video fullscreen, in tabs and popups
- 🤖 Summarize & Browse for Me through your own AI provider key
  (OpenAI / Gemini / custom)
- 🔑 Bitwarden autofill + passkeys, incognito tabs, external
  download manager support
- 🎨 Arcgon branding with a layered adaptive icon (the dragon tail
  survives themed icons and icon packs)

**How it works:** you bring your own copy of Arc Search 1.12.11
(arm64), add the patch source in Morphe Manager (or use Morphe
Desktop), and patch locally on your device. The result installs
side-by-side as `company.thebrowser.arc.gecko.morphe`, so your
original Arc Search and its data stay untouched. No prebuilt APK is
distributed — only patches.

**Repo & download:** https://github.com/Daaarlis/Arcgon-Morphe
(release v0.3.4 has the `.mpp` bundle)

Honest notes: it's a hobby project for a discontinued app, the
bundle can't yet be rebuilt from the public source alone, and
Service Workers still see your real timezone. Feedback and bug
reports are very welcome! 🌙
