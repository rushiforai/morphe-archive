<div align="center">
  <a id="top"></a>
  <img src="assets/icon.png" alt="BetterOneNote icon" width="160">
</div>

<h2 align="center"><strong>the right way to use OneNote</strong></h2>

<div align="center">

**BetterOneNote** — one Morphe bundle that fixes OneNote for Android's worst bugs and rebuilds its tablet UI the way the iPad version should have felt all along.

![GitHub stars](https://img.shields.io/github/stars/MintOcha/BetterOneNote?style=for-the-badge)
![GitHub forks](https://img.shields.io/github/forks/MintOcha/BetterOneNote?style=for-the-badge)
![Latest release](https://img.shields.io/github/v/release/MintOcha/BetterOneNote?style=for-the-badge&logo=github)
![License](https://img.shields.io/github/license/MintOcha/BetterOneNote?style=for-the-badge)

[![Add to Morphe Manager](https://img.shields.io/badge/➕_Add_to_Morphe_Manager-one_tap-purple?style=for-the-badge)](https://morphe.software/add-source?github=MintOcha/BetterOneNote&app=com.microsoft.office.onenote&appName=Microsoft%20OneNote&appIcon=https%3A%2F%2Fplay-lh.googleusercontent.com%2F9EfkTyLOKF8za5xRjWQOSkGn-YuXnPVYbXBN9mT_HZp9PcIuMl4wqxTBeE-iN0fbfYDqBiUdr8Vd2ip9sX2n0g%3Ds128-rw)
[![Download latest .mpp](https://img.shields.io/badge/⬇_Download_latest-.mpp-%237719AA?style=for-the-badge)](https://github.com/MintOcha/BetterOneNote/releases/latest)
[![Report a bug](https://img.shields.io/badge/🐛_Report_a_bug-GitHub_Issues-black?style=for-the-badge)](https://github.com/MintOcha/BetterOneNote/issues)

![Platform](https://img.shields.io/badge/Platform-Android-green?style=flat-square)
![Root](https://img.shields.io/badge/Root-required%3F-no-important?style=flat-square)
![Target](https://img.shields.io/badge/Microsoft_OneNote-16.0.19725%20～%2020625-7719AA?style=flat-square)
![Arch](https://img.shields.io/badge/Arch-arm64--v8a%20·%20armeabi--v7a%20·%20x86__64-blue?style=flat-square)

</div>

![BetterOneNote on device — Test page, Bold and Italic active](assets/screenshots/full-home.jpg)

> ok so stock OneNote on Android is basically the phone app stretched onto a tablet, plus a typing bug that eats your first letter after you hit Enter. this fixes that, puts the ribbon on top like iPad OneNote, makes tables actually usable, and still signs in like normal. no root, no stacking other people's bundles, just one install.
>
> the goal was never a redesign. it's just: get as close to iPad parity as Android allows, and make the thing bearable to use every day. no big changes for the sake of it.
---

## the stuff it fixes / adds

### image pasting that actually works

stock Android OneNote sets `privateImeOptions = "inputType=DisableClipboard"`, leaves `EditorInfo.contentMimeTypes` empty, and never implements `InputConnection.commitContent` — so tapping a screenshot or copied image in Gboard / Samsung Keyboard / SwiftKey just throws *"This app doesn't support image insertion here"*.

now the canvas advertises `image/*`, strips `DisableClipboard`, handles `commitContent` / `InputConnectionCompat` / Android 12+ drag-and-drop, and routes external clipboard images on `Ctrl+V` and context-menu Paste straight into `ONMPageViewModel.insertImage` (transcoding WebP/GIF/HEIC/AVIF to PNG automatically on a background thread).

### that newline bug where `fun` becomes `unf`

you know the one. you hit Enter, start a new line, type `fun`, and it comes out `unf` because the cursor jumps back to the start.

turns out `OMInputConnection.sendKeyEvent` was calling `WorkArea.resetInput()` on Enter, which resets the whole input connection mid-keystroke. there's also an old Gboard v6+ thing that resets the cursor to offset 0 on line splits. both are neutralized now, so the first letter you type on a new line actually stays first.

### it runs re-signed, no root

patched apps usually die twice: once at OneNote's native anti-tamper check, and again at Microsoft sign-in because the signature changed. both handled:

- `libplat.so` anti-tamper patched (arm64-v8a, armeabi-v7a, x86_64)
- `android:sharedUserId` stripped, so it doesn't clash with your other Microsoft apps
- MSAL gets the stock Microsoft SHA-1/SHA-512 hashes spoofed back, so sign-in just works — no more `AADSTS50011`
- versionCode is normalized so later builds update in place instead of nuking your data

### the ribbon, on top, like it's supposed to be

the first version of this had a floating bar at the bottom and it was awful. gone.

now it reuses OneNote's own top toolbar: Home / Insert / Draw / View (and a Table tab when you're in a table) in a little glass capsule, with the actual tools in a pill right underneath. it doesn't resize every time you switch tabs, it doesn't duplicate the back/forward buttons, and there's no fullscreen mode nobody asked for.

the frosted look carries over to the sidebars, popups and dialogs too, the hamburger drawer is a floating glass thing instead of that dull native menu with the feedback nags, and "Opening notebook…" is a little non-blocking pill now instead of a modal dialog that freezes everything.

![Insert ribbon](assets/screenshots/ribbon-insert.jpg)

### tables you can actually edit

on Android OneNote you mostly… couldn't. this is the part i wanted most.

- insert picker is a 6×8 grid you drag over, with 2×2 / 3×3 / 4×4 presets and a header row toggle
- the Table tab shows up when your cursor is in a table and disappears when you leave — no weird bubble hanging around
- insert row above/below, column left/right, and the icons finally point the way they act (above = above, right = right. wild.)
- delete row/column, 20 shading colors + no fill, borders on/off, delete table asks you first like it should

### formatting, with buttons that do things

![Bold active state](assets/screenshots/ribbon-bold.jpg)

bold actually looks selected now (purple glow), same for italic/underline/strikethrough. font color and highlight are multi-tone, there's one-tap date/time, zoom −/100%/+, new page, share as plain text, and sharper PDF printouts up to 2.5× (capped so it doesn't eat all your memory).

all the buttons in the bar are wired up — more formatting, bullets, alignment, styles, none of that dead-button stuff. the font picker (with live search) and styles menu drive `ONMPageViewModel` directly, so they open immediately even completely offline. the ribbon shows your current font size live, and tapping it opens a compact horizontal glass bar with a 15-stop Word/OneNote slider (`8`–`72`), `−`/`+` 1pt nudges, and tap-to-type custom sizes (like `10.5` or `13`). the font color icon also follows what you're actually typing in, instead of sticking on whatever you picked last.

and the keyboard shortcuts iPadOS has but Android OneNote just… disables:

| Shortcut | Action |
|---|---|
| `Ctrl+B` / `Ctrl+I` / `Ctrl+U` | Bold / Italic / Underline |
| `Ctrl+.` / `Ctrl+/` / `Ctrl+1` | Bulleted / Numbered / To-do list |
| `Ctrl+L` / `Ctrl+E` / `Ctrl+R` | Align left / center / right |
| `Ctrl+Shift+X` | Strikethrough |
| `Ctrl+=` / `Ctrl+Shift+=` | Subscript / Superscript |
| `Ctrl+Shift+N` | Clear formatting |

there's no "BetterOneNote Studio" popup menu either. the toggles got injected into OneNote's own Settings screen, including stylus-only drawing, which is where that setting lives on iPad anyway.

### drawing

![Draw pill](assets/screenshots/ribbon-draw.jpg)

the pens used to render as black boxes with semi-transparent icons. they're proper opaque vector icons now.

you can make as many of your own pens/highlighters as you want (16 colors, 5 thicknesses — the actual OneNote ones), tap to use, tap again to edit/reorder/delete. eraser, lasso and shapes are there, there's a Type button that actually exits ink mode (auto-exits when you switch tabs too), and drawing doesn't crash the app anymore — that was a null native handle, fixed.

### sync button

top bar, next to search, hooked into OneNote's sync callbacks. tap it to sync now. the arrows spin while it's working, `!` if it fails.

![View ribbon](assets/screenshots/ribbon-view.jpg)

### stuff i left out on purpose

ruler, equation editor, ink-to-math. i don't use them, most people don't, and half-finished versions of them would just be clutter. rather ship the stuff people actually open OneNote for.

---

## 📸 Screenshot gallery


| Table editing (contextual `Table` tab) | Insert Table picker (6×8 + Header row) |
|---|---|
| ![Full Table tab](assets/screenshots/full-table.jpg) | ![Insert Table grid picker](assets/screenshots/full-picker.jpg) |
| Draw (custom opaque pens + multi-color ink) | Insert |
| ![Full Draw pill](assets/screenshots/full-draw.jpg) | ![Full Insert](assets/screenshots/full-insert.jpg) |
| Home (live Bold/Italic state) | View |
| ![Full Home on Test page](assets/screenshots/full-home.jpg) | ![Full View](assets/screenshots/full-view.jpg) |

---

## ⚖️ Feature comparison — Stock Android vs iPad vs BetterOneNote

| Feature | Stock OneNote (Android) | OneNote for iPad | BetterOneNote |
|---|---|---|---|
| **Typing after Enter** | ❌ `fun` → `unf` cursor jump | ✅ | ✅ **Fixed** (`OMInputConnection`) |
| **Image pasting** | ❌ *"doesn't support image insertion here"* | ✅ | ✅ **Fixed** (Gboard/Samsung/SwiftKey, `Ctrl+V`, Paste, drag & drop) |
| **Tablet ribbon & chrome** | ❌ Scaled-up phone UI | ✅ iPadOS top bar | ✅ **Liquid Glass** top capsule + floating pill |
| **Table creation** | ⚠️ Fixed 2×2 only | ✅ Grid picker | ✅ **6×8 drag grid**, `2×2`/`3×3`/`4×4` presets, Header row |
| **Table editing on tablet** | ❌ No Table tab | ✅ | ✅ **Full contextual `Table` tab** (rows, cols, 20-color shading, borders, delete) |
| **Hardware keyboard shortcuts** | ❌ Disabled | ✅ | ✅ **`Ctrl+B/I/U`**, lists (`Ctrl+.`/`/`/`1`), align (`Ctrl+L/E/R`), strike, clear |
| **Live formatting state** | ⚠️ Barely visible | ✅ | ✅ **Purple active glow** + live cursor font size & color |
| **Font, Styles & size pickers** | ⚠️ Cramped / broken offline | ✅ | ✅ **Offline searchable fonts**, Styles & horizontal 15-stop size slider |
| **Custom pens & highlighters** | ❌ Fixed 4 pens + 2 highlighters | ✅ | ✅ **Unlimited** custom presets (16 colors × 5 widths, reorderable) |
| **Stylus-only drawing** | ⚠️ Missing on many tablets | ✅ | ✅ Native Settings toggle (finger pans, stylus inks) |
| **Sync status indicator** | ❌ Buried in menus | ✅ | ✅ **Live toolbar cloud** + tap-to-sync |
| **Progress dialogs** | ❌ Modal blocking popup | ✅ | ✅ **Non-blocking** floating Liquid Glass pill |
| **PDF printout sharpness** | ⚠️ Blurry low-res | ⚠️ Stock | ✅ **Up to 2.5×** high-res (memory-capped) |
| **Non-root re-signed install** | n/a | n/a | ✅ `libplat.so` + MSAL spoof + `sharedUserId` strip |
| **In-place upgrades** | n/a | n/a | ✅ `versionCode` normalized (no data loss) |

---

## 🚀 Install

### Morphe Manager (recommended)

[![Add BetterOneNote to Morphe Manager](https://img.shields.io/badge/➕_Add_source-Morphe_Manager-purple?style=for-the-badge)](https://morphe.software/add-source?github=MintOcha/BetterOneNote&app=com.microsoft.office.onenote&appName=Microsoft%20OneNote&appIcon=https%3A%2F%2Fplay-lh.googleusercontent.com%2F9EfkTyLOKF8za5xRjWQOSkGn-YuXnPVYbXBN9mT_HZp9PcIuMl4wqxTBeE-iN0fbfYDqBiUdr8Vd2ip9sX2n0g%3Ds128-rw)

Manual source URL: `https://github.com/MintOcha/BetterOneNote`

### Morphe Desktop (CLI)

```bash
java -jar morphe-desktop-2.6.3-all.jar patch \
  --patches patches-*.mpp \
  -o onenote-better.apk \
  base.apk
```

### Supported versions

| OneNote version | Status |
|---|---|
| `16.0.19725.20156` | ✅ tested |
| `16.0.20625.20070` | ✅ tested |
| `16.0.20625.20126` | ✅ tested |
| anything newer | 🧪 experimental target included |

Architectures: **arm64-v8a · armeabi-v7a · x86_64**. All four patches are on by default:

1. **BetterOneNote Tablet Studio** — the ribbon, tables, draw pill, shortcuts, chrome.
2. **Enable image pasting** — Gboard / Samsung / SwiftKey clipboard & GIF paste, `Ctrl+V` / Paste, drag & drop.
3. **Fix typing cursor jump** — the newline glitch.
4. **OneNote Non-Root Native** — `libplat.so`, `sharedUserId`, MSAL spoof, versionCode normalization.

> [!WARNING]
> A re-signed build has a different signature than stock OneNote. **Back up / sync your notebooks first**, then uninstall stock OneNote before installing the patched build — Android won't install over a different signature, and uninstalling stock loses local unsynced data.

---


## 🔨 Build from source

Requires JDK 21, Android SDK (`ANDROID_HOME`), and a GitHub token with `read:packages` scope (`gh auth refresh -s read:packages`):

```bash
JAVA_HOME="$TOOLS_DIR/jdk21" \
ANDROID_HOME="$HOME/Android/sdk" \
GITHUB_ACTOR="$(gh api user -q .login)" \
GITHUB_TOKEN="$(gh auth token)" \
./gradlew buildAndroid generatePatchesList
```

Architecture: 1–5 line smali hooks matched by bytecode fingerprints in `patches/`, delegating to normal Java extension classes in `extensions/` (`BetterImagePaste`, `BetterRibbon`, `BetterPageBridge`, `FontStylePopups`, `FontSizePopup`, `TablePopups`, `PenPresets`, `GlassIcons`, `LiquidGlassDrawable`, `BetterChrome`, `BetterCanvas`, `NonRootSpoof`).

## 📋 Patches index

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/MintOcha/BetterOneNote/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Microsoft OneNote**](PATCHES.md#microsoft-onenote-commicrosoftofficeonenote) | 4 | `16.0.20625.20126`, `16.0.20625.20070`, `16.0.19725.20156` | [`com.microsoft.office.onenote`](https://play.google.com/store/apps/details?id=com.microsoft.office.onenote) |
<!-- PATCHES_END -->

Full per-patch details: [`PATCHES.md`](PATCHES.md).

## 🙏 Credits

- Upstream tablet-workspace heritage: [youssefnoser/onenote-tablet-morphe](https://github.com/youssefnoser/onenote-tablet-morphe) — BetterOneNote unifies and extends it (ribbon, tables, ink, typing fix, shortcuts) into one standalone bundle.
- [Morphe](https://morphe.software) patching framework & Manager.

## 📄 License & disclaimer

GPL-3.0 — see [`LICENSE`](LICENSE). BetterOneNote is a community patch project, **not affiliated with or endorsed by Microsoft**. OneNote and Microsoft are trademarks of the Microsoft group of companies. Use at your own risk.

<div align="center">

**the right way to use OneNote** ⭐

[⬆ back to top](#top)

</div>
