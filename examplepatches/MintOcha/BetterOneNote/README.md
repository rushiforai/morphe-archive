<div align="center">
  <a id="top"></a>
  <img src="assets/icon.png" alt="BetterOneNote" width="144">
  <h1>BetterOneNote</h1>
  <p><strong>iPad-class tablet workspace, native sync diagnostics, and critical bug fixes for Microsoft OneNote on Android.</strong></p>

  <p>
    <a href="https://github.com/MintOcha/BetterOneNote/stargazers"><img src="https://img.shields.io/github/stars/MintOcha/BetterOneNote?style=for-the-badge" alt="GitHub stars"></a>
    <a href="https://github.com/MintOcha/BetterOneNote/network/members"><img src="https://img.shields.io/github/forks/MintOcha/BetterOneNote?style=for-the-badge" alt="GitHub forks"></a>
    <a href="https://github.com/MintOcha/BetterOneNote/releases/latest"><img src="https://img.shields.io/github/v/release/MintOcha/BetterOneNote?style=for-the-badge&logo=github" alt="Latest release"></a>
    <a href="LICENSE"><img src="https://img.shields.io/github/license/MintOcha/BetterOneNote?style=for-the-badge" alt="License"></a>
  </p>

  <p>
    <a href="https://morphe.software/add-source?github=MintOcha/BetterOneNote&app=com.microsoft.office.onenote&appName=Microsoft%20OneNote&appIcon=https%3A%2F%2Fplay-lh.googleusercontent.com%2F9EfkTyLOKF8za5xRjWQOSkGn-YuXnPVYbXBN9mT_HZp9PcIuMl4wqxTBeE-iN0fbfYDqBiUdr8Vd2ip9sX2n0g%3Ds128-rw"><img src="https://img.shields.io/badge/Add_to_Morphe_Manager-One_Tap-7719AA?style=for-the-badge" alt="Add to Morphe Manager"></a>
    <a href="https://github.com/MintOcha/BetterOneNote/releases/latest"><img src="https://img.shields.io/badge/Download_Latest-.mpp-5B21B6?style=for-the-badge" alt="Download latest .mpp"></a>
    <a href="https://github.com/MintOcha/BetterOneNote/issues"><img src="https://img.shields.io/badge/Report_an_Issue-GitHub-18181B?style=for-the-badge" alt="Report an issue"></a>
  </p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-22C55E?style=flat-square" alt="Platform: Android">
    <img src="https://img.shields.io/badge/Root-Not_Required-16A34A?style=flat-square" alt="Root: Not Required">
    <img src="https://img.shields.io/badge/Microsoft_OneNote-16.0.19725%20%E2%80%93%2020625-7719AA?style=flat-square" alt="Target OneNote versions">
    <img src="https://img.shields.io/badge/ABI-arm64--v8a%20%C2%B7%20armeabi--v7a%20%C2%B7%20x86__64-2563EB?style=flat-square" alt="Supported ABIs">
  </p>
</div>

<br>

![BetterOneNote running on an Android tablet](assets/screenshots/full-home.jpg)

---

## Overview

**BetterOneNote** is a standalone [Morphe](https://morphe.software) patch bundle for Microsoft OneNote on Android. It resolves long-standing input and clipboard bugs, replaces the stretched phone interface with an iPad-inspired Liquid Glass tablet workspace, and runs fully re-signed without root access or third-party bundle stacking.

- **Zero-root installation** — Patches native anti-tamper checks, strips `sharedUserId` conflicts, and preserves Microsoft sign-in (MSAL).
- **Tablet-first productivity** — Top-bar Liquid Glass ribbon, full contextual table editing, unlimited custom ink presets, and hardware keyboard shortcuts.
- **Custom theming & top-bar banners** — Centralized theme engine with custom accent/tint colors (12 presets + `#RRGGBB` hex), Liquid Glass on/off, solid-color or custom image top-bar banners with pan/pinch crop against the real top-bar aspect, framing/scrim sliders, and one-tap accent matching.
- **Native sync visibility** — Official Microsoft Fluent UI sync icons, real-time `ONMSyncState` tracking, and tap-to-inspect sync diagnostics.
- **Input reliability** — Fixes the infamous newline cursor-jump bug and enables direct image pasting from Android keyboards, clipboards, and drag-and-drop.

---

## Key Features

### Live Sync Diagnostics & Fluent UI Icons

BetterOneNote reads OneNote's native sync state (`ONMSyncState`, `hasUnsyncChanges()`, `showSyncErrorIcon()`, `hasMergeConflict()`, `isLocal()`, `isReadOnly()`, and `isPasswordProtected()`) and surfaces it through **official Microsoft Fluent UI System Icons** in the top toolbar.

- **Eight distinct states** — Synced (green checkmark), Uncommitted changes (orange upload), Syncing (blue rotating arrows), Offline (slashed cloud), Local notebook (tablet), Read-only / Locked (padlock), Merge conflict (warning), and Sync error (red exclamation).
- **Tap-to-inspect diagnostics** — Hover for a native tooltip summary, or tap the sync icon to trigger an immediate sync, inspect last-synced timestamps, or open OneNote's native Sync Details screen.

![View ribbon and sync indicator](assets/screenshots/ribbon-view.jpg)

### Image Pasting & Clipboard Support

Stock OneNote for Android sets `privateImeOptions = "inputType=DisableClipboard"`, omits `EditorInfo.contentMimeTypes`, and leaves `InputConnection.commitContent` unimplemented — causing Gboard, Samsung Keyboard, and SwiftKey to reject pasted images.

BetterOneNote advertises `image/*`, strips `DisableClipboard`, handles `commitContent` / `InputConnectionCompat` / Android 12+ drag-and-drop, and routes external clipboard images via `Ctrl+V` and context-menu Paste directly into `ONMPageViewModel.insertImage` (automatically transcoding WebP, GIF, HEIC, and AVIF to PNG on a background thread).

### Newline Cursor-Jump Fix

Fixes the input bug where pressing `Enter` and typing immediately (e.g., `fun` → `unf`) jumps the cursor back to offset `0`. Both the `WorkArea.resetInput()` call inside `OMInputConnection.sendKeyEvent` and the Gboard line-split cursor reset are neutralized cleanly.

### Liquid Glass Tablet Ribbon & Chrome

Replaces the stretched mobile toolbar with a compact top-bar navigation capsule (`Home`, `Insert`, `Draw`, `View`, and contextual `Table`) paired with a floating Liquid Glass tool pill directly below. Sidebars, popovers, dialogs, and the navigation drawer share the same cohesive frosted design, and modal *"Opening notebook…"* dialogs are converted into non-blocking bottom progress pills.

![Insert ribbon](assets/screenshots/ribbon-insert.jpg)

### Custom Top Bar Banners

![Custom top-bar banner demo](assets/screenshots/banner-demo.jpg)

Pick any image in OneNote's **Settings → Appearance, accent & top bar**, then drag and pinch-crop it against the real top-bar aspect ratio. BetterOneNote keeps the original source for non-destructive re-cropping and adds vertical framing, scrim strength, and one-tap accent matching.

### Full Contextual Table Editing

- **Interactive table picker** — 6×8 drag-to-size grid with `2×2`, `3×3`, and `4×4` presets plus a header-row toggle.
- **Contextual `Table` tab** — Automatically appears when the cursor enters a table and hides on exit.
- **Complete layout & styling controls** — Insert/delete rows and columns with directional icons, 20-color cell shading + no fill, border visibility toggle, and confirmation-guarded table deletion.

### Rich Formatting, Offline Pickers & Keyboard Shortcuts

![Bold active formatting state](assets/screenshots/ribbon-bold.jpg)

- **Live formatting indicators** — Active purple highlights for Bold, Italic, Underline, and Strikethrough, plus live cursor font size and color reflection.
- **Offline-ready pickers** — Searchable Font picker, Paragraph Styles menu, and a compact horizontal 15-stop font size slider (`8`–`72 pt`) with `−`/`+` 1 pt nudges and custom point input (`10.5`, `13`, etc.), all driving `ONMPageViewModel` directly without network dependency.
- **High-resolution PDF printouts** — Renders PDF printouts up to 2.5× sharper with memory-safe bounds.
- **Native Settings integration** — BetterOneNote toggles (including Stylus-Only Drawing) are injected cleanly into OneNote's native Settings screen.

| Shortcut | Action |
|---|---|
| `Ctrl+B` / `Ctrl+I` / `Ctrl+U` | Bold / Italic / Underline |
| `Ctrl+.` / `Ctrl+/` / `Ctrl+1` | Bulleted / Numbered / To-do list |
| `Ctrl+L` / `Ctrl+E` / `Ctrl+R` | Align left / center / right |
| `Ctrl+Shift+X` | Strikethrough |
| `Ctrl+=` / `Ctrl+Shift+=` | Subscript / Superscript |
| `Ctrl+Shift+N` | Clear formatting |

### Customizable Ink & Drawing Toolbar

![Draw ribbon](assets/screenshots/ribbon-draw.jpg)

Create unlimited custom pen and highlighter presets across 16 colors and 5 official OneNote stroke widths, with tap-to-edit, reorder, and delete support. Includes Eraser, Lasso, Shapes, a dedicated **Type** button to exit ink mode cleanly, and a fix for the null native handle crash when switching ink tools.

### Non-Root Re-Signing & In-Place Upgrades

- Patches `libplat.so` native signature verification (`arm64-v8a`, `armeabi-v7a`, `x86_64`).
- Removes `android:sharedUserId` to prevent conflicts with other Microsoft 365 apps.
- Spoofs stock Microsoft SHA-1 / SHA-512 certificate hashes for MSAL so OAuth sign-in works without `AADSTS50011`.
- Normalizes `versionCode` so future patched releases upgrade cleanly in place.

---

## Screenshots

| Table Editing (Contextual `Table` Tab) | Insert Table Picker (6×8 + Header Row) |
|---|---|
| ![Full Table tab](assets/screenshots/full-table.jpg) | ![Insert Table grid picker](assets/screenshots/full-picker.jpg) |
| **Draw (Custom Pens & Highlighters)** | **Insert** |
| ![Full Draw pill](assets/screenshots/full-draw.jpg) | ![Full Insert](assets/screenshots/full-insert.jpg) |
| **Home (Live Formatting State)** | **View** |
| ![Full Home](assets/screenshots/full-home.jpg) | ![Full View](assets/screenshots/full-view.jpg) |

---

## Feature Comparison

| Feature | Stock Android | iPadOS | BetterOneNote |
|---|---|---|---|
| **Typing after Enter** | ❌ Cursor jumps (`fun` → `unf`) | ✅ | ✅ Fixed (`OMInputConnection`) |
| **Image pasting** | ❌ Unsupported | ✅ | ✅ Gboard / Samsung / SwiftKey, `Ctrl+V`, drag & drop |
| **Tablet ribbon & chrome** | ❌ Scaled phone UI | ✅ Top bar | ✅ Liquid Glass top capsule + floating pill |
| **Table creation** | ⚠️ Fixed 2×2 | ✅ Grid picker | ✅ 6×8 drag grid, presets, header row |
| **Table editing** | ❌ No Table tab | ✅ | ✅ Full contextual `Table` tab + 20-color shading |
| **Hardware keyboard shortcuts** | ❌ Disabled | ✅ | ✅ `Ctrl+B/I/U`, lists, alignment, sub/superscript, clear |
| **Live formatting state** | ⚠️ Minimal | ✅ | ✅ Active glow + live font size & color |
| **Font, Styles & size pickers** | ⚠️ Broken offline | ✅ | ✅ Offline searchable fonts, styles & 15-stop size bar |
| **Custom pens & highlighters** | ❌ Fixed 4 + 2 | ✅ | ✅ Unlimited presets (16 colors × 5 widths) |
| **Stylus-only drawing** | ⚠️ Missing on many tablets | ✅ | ✅ Native Settings toggle |
| **Sync status & diagnostics** | ❌ Buried in menus | ✅ | ✅ Fluent UI icons, click popover, native Details |
| **Progress dialogs** | ❌ Blocking modal | ✅ | ✅ Non-blocking Liquid Glass pill |
| **PDF printout sharpness** | ⚠️ Low resolution | ⚠️ Stock | ✅ Up to 2.5× high-res (memory-capped) |
| **Non-root re-signed install** | — | — | ✅ `libplat.so` + MSAL spoof + `sharedUserId` strip |

---

## Installation

### Option 1: Morphe Manager (Recommended)

[![Add BetterOneNote to Morphe Manager](https://img.shields.io/badge/Add_Source-Morphe_Manager-7719AA?style=for-the-badge)](https://morphe.software/add-source?github=MintOcha/BetterOneNote&app=com.microsoft.office.onenote&appName=Microsoft%20OneNote&appIcon=https%3A%2F%2Fplay-lh.googleusercontent.com%2F9EfkTyLOKF8za5xRjWQOSkGn-YuXnPVYbXBN9mT_HZp9PcIuMl4wqxTBeE-iN0fbfYDqBiUdr8Vd2ip9sX2n0g%3Ds128-rw)

Or add the source URL manually in Morphe Manager:

```text
https://github.com/MintOcha/BetterOneNote
```

### Option 2: Morphe CLI

```bash
java -jar morphe-desktop-2.6.3-all.jar patch \
  --patches patches-*.mpp \
  -o onenote-better.apk \
  base.apk
```

### Supported Versions

| Microsoft OneNote Version | Status |
|---|---|
| `16.0.19725.20156` | ✅ Verified |
| `16.0.20625.20070` | ✅ Verified |
| `16.0.20625.20126` | ✅ Verified |
| Newer versions | 🧪 Experimental target included |

Supported ABIs: **arm64-v8a**, **armeabi-v7a**, **x86_64**. All four patches are enabled by default:

1. **BetterOneNote Tablet Studio** — Liquid Glass ribbon, table editing, custom pens, keyboard shortcuts, Fluent sync UI, and chrome harmonization.
2. **Enable Image Pasting** — Keyboard clipboard/GIF insertion, `Ctrl+V` / Paste routing, and drag-and-drop image support.
3. **Fix Typing Cursor Jump** — Eliminates the newline cursor-reset bug.
4. **OneNote Non-Root Native** — `libplat.so` anti-tamper bypass, `sharedUserId` removal, MSAL signature spoofing, and `versionCode` normalization.

> [!WARNING]
> Because the patched APK is re-signed with a different certificate than Play Store builds, Android cannot install it over stock OneNote. **Sync and back up all notebooks first**, uninstall stock OneNote, and then install the patched APK.

---

## Building from Source

### Prerequisites

- **JDK 21**
- **Android SDK** (`ANDROID_HOME`)
- **GitHub CLI token** with `read:packages` scope (`gh auth refresh -s read:packages`)

### Build

```bash
JAVA_HOME="$TOOLS_DIR/jdk21" \
ANDROID_HOME="$HOME/Android/sdk" \
GITHUB_ACTOR="$(gh api user -q .login)" \
GITHUB_TOKEN="$(gh auth token)" \
./gradlew buildAndroid generatePatchesList
```

### Architecture

BetterOneNote follows a two-layer Morphe design:

- **`patches/`** — Minimal 1–5 line smali hooks matched by resilient bytecode fingerprints.
- **`extensions/`** — Clean, self-contained Java runtime modules merged into the APK (`BetterImagePaste`, `BetterRibbon`, `BetterPageBridge`, `BetterTheme`, `FluentIcons`, `SyncStatusPopup`, `FontStylePopups`, `FontSizePopup`, `TablePopups`, `PenPresets`, `GlassIcons`, `LiquidGlassDrawable`, `BetterChrome`, `BetterCanvas`, `NonRootSpoof`).

---

## Patches Index

<!-- PATCHES_START -->
> **[v1.6.1](https://github.com/MintOcha/BetterOneNote/releases/tag/v1.6.1)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**4 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Microsoft OneNote**](PATCHES.md#microsoft-onenote-commicrosoftofficeonenote) | 4 | `16.0.20625.20126`, `16.0.20625.20070`, `16.0.19725.20156` | [`com.microsoft.office.onenote`](https://play.google.com/store/apps/details?id=com.microsoft.office.onenote) |
<!-- PATCHES_END -->

See [`PATCHES.md`](PATCHES.md) for the full patch specification.

---

## Credits

- [Morphe](https://morphe.software) — Patching framework and Manager.
- [Microsoft Fluent UI System Icons](https://github.com/microsoft/fluentui-system-icons) — Official MIT-licensed 24 px sync iconography.
- [youssefnoser/onenote-tablet-morphe](https://github.com/youssefnoser/onenote-tablet-morphe) — Upstream tablet-workspace heritage that BetterOneNote unifies and extends.

---

## License & Disclaimer

Released under the [GNU General Public License v3.0](LICENSE).

BetterOneNote is an independent community project and is **not affiliated with, endorsed by, or sponsored by Microsoft Corporation**. Microsoft, OneNote, and OneDrive are trademarks of the Microsoft group of companies.

<div align="center">
  <a href="#top">Back to top</a>
</div>
