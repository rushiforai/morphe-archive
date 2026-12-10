<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/logo-dark.png">
  <source media="(prefers-color-scheme: light)" srcset="docs/assets/logo.png">
  <img src="docs/assets/logo.png" alt="GboardSamsung logo" width="92"/>
</picture>

# GboardSamsung

**The best of Google. The ergonomics of Samsung One UI.**

*A curated, no-root Morphe patch suite for Gboard — pairing Google's typing engine and predictions with Samsung Keys Cafe-style visual effects & custom sounds, Samsung-grade gestures, true AMOLED black, whole-block clipboard, Text Shortcuts, and quality-of-life upgrades you won't find in stock Gboard.*

**English** · [Русский](README.ru.md)

<p>
  <a href="https://morphe.software/add-source?github=vortexnode/GboardSamsung"><img src="https://img.shields.io/badge/Add%20to%20Morphe-1--Tap%20Install-1a73e8?style=for-the-badge&logo=android&logoColor=white" alt="Add to Morphe: 1-Tap Install" /></a>
  <a href="#-support-the-project"><img src="https://img.shields.io/badge/Buy%20Me%20a%20Coffee-Boosty%20%E2%80%A2%20USDT%20%E2%80%A2%20BTC-F15F2C?style=for-the-badge&logo=buymeacoffee&logoColor=white" alt="Support the Author: Boosty, USDT, BTC" /></a>
  <a href="https://t.me/vortex_node"><img src="https://img.shields.io/badge/Telegram-%40vortex__node-26A5E4?style=for-the-badge&logo=telegram&logoColor=white" alt="Telegram: @vortex_node" /></a>
</p>

<details>
<summary>☕ <b>Support the Author</b> · Boosty · USDT (TRC20 / TON) · Bitcoin (BTC)</summary>
<br />

| Method | Address / Link |
| :--- | :--- |
| **Boosty (Visa / Mastercard / PayPal / SBP)** | [boosty.to/vortexnode/donate](https://boosty.to/vortexnode/donate) |
| **USDT (TRC20)** | `TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW` |
| **USDT (TON)** | `UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N` |
| **Bitcoin (BTC)** | `17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1` |

</details>

<br />

<p>
  <a href="https://github.com/vortexnode/GboardSamsung/releases/latest"><img src="https://img.shields.io/github/v/release/vortexnode/GboardSamsung?style=flat-square&label=release&color=00ACC1" alt="Latest Release" /></a>
  <a href="https://github.com/vortexnode/GboardSamsung/releases"><img src="https://img.shields.io/github/downloads/vortexnode/GboardSamsung/total?style=flat-square&label=downloads&color=brightgreen" alt="Total Downloads" /></a>
  <a href="https://github.com/vortexnode/GboardSamsung/actions/workflows/ci.yml"><img src="https://github.com/vortexnode/GboardSamsung/actions/workflows/ci.yml/badge.svg" alt="CI" /></a>
  <img src="https://img.shields.io/badge/patches-44-blue?style=flat-square" alt="44 Patches" />
  <img src="https://img.shields.io/badge/Gboard-18.8.3%20APKM-1428A0?style=flat-square" alt="Target Gboard 18.8.3 APKM" />
  <img src="https://img.shields.io/badge/languages-20-6f42c1?style=flat-square" alt="20 Languages" />
  <a href="LICENSE"><img src="https://img.shields.io/github/license/vortexnode/GboardSamsung?style=flat-square&color=green" alt="GPL-3.0 License" /></a>
</p>

<br/>

[✨ Exclusives](#-exclusive-to-gboardsamsung) · [📸 Preview](#-preview) · [⚖️ Comparison](#%EF%B8%8F-gboardsamsung-vs-stock-gboard) · [⚡ Quick Install](#-quick-install-morphe-manager) · [🧩 Patch Catalog](#-active-patch-catalog-42-patches)

</div>

---

## ✨ Exclusive to GboardSamsung

Built as a focused downstream fork of [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches), **GboardSamsung** strips out 13 unused/Taiwan-only patches and adds **16 exclusive upgrades** engineered for daily comfort on One UI and modern Android:

<table>
  <tr>
    <td valign="top" width="50%">
      <h4>✨ Keys Cafe-Style Key Press Visual Effects <code>NEW</code></h4>
      Faithfully recreated 2-layer visual effects engine for Gboard: <b>8 keyboard underlay effects</b> rendered beneath the key grid &amp; suggestion strip + <b>6 keycap color effects</b> behind crisp letters, with independent 4-color palettes, a visual HSV color picker, and live-animated studio previews.
    </td>
    <td valign="top" width="50%">
      <h4>🔊 Custom Key Press Sounds &amp; Backup <code>NEW</code></h4>
      Inspired by Samsung Keys Cafe: import <code>.zip</code> sound packs (separate key, backspace, and function sounds), dedicated volume slider, automatic muting of stock Gboard keypress sound, and full Backup &amp; Restore support for imported audio packs.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🎞️ 6 Suggestion Strip Animation Styles <code>NEW</code></h4>
      Choose from <b>6 Keys Cafe-inspired animations</b> (Soft wave, Bounce, Shrink pop, Zoom pop, Wobble, Slide wave) with a live visual studio preview inside <b>Smooth suggestion animations</b>.
    </td>
    <td valign="top" width="50%">
      <h4>🎯 Samsung-Style 2D Cursor Control Veil <code>NEW</code></h4>
      Built directly into Spacebar language swipe: dims the keyboard and navigation bar area to the very bottom with a minimalist One UI icon and a live <b>«Cursor control»</b> label matching your active keyboard layout (20 locales), plus clean cursor movement inside Gboard Translate.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⚡ Case-Sensitive Text Shortcuts</h4>
      Samsung Keyboard-style Text Shortcuts with a clickable top-bar suggestion pill, optional Space auto-expand with one-tap Backspace undo, quick-access toolbar tile, and full Backup &amp; Restore.
    </td>
    <td valign="top" width="50%">
      <h4>💬 WhatsApp Enter Key</h4>
      Shows the newline <b>Enter</b> key instead of the Send button in WhatsApp chats without affecting Search or other messaging apps.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🌍 Top 20 World Languages</h4>
      Patches settings automatically match your device language across <b>20 major world languages</b> (falling back to English if unlisted), backed by a lazy-loaded single-locale catalog and manual language picker.
    </td>
    <td valign="top" width="50%">
      <h4>⌫ Samsung-Style Clipboard Backspace</h4>
      Adaptive dark/light floating Backspace button in the bottom-right corner of the Clipboard panel with hold-to-repeat (toggleable in <b>Clipboard → General</b>).
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🖤 AMOLED Black Theme</h4>
      Pure <code>#000000</code> keyboard, header, and bottom navigation bar with subtle charcoal keycaps (<code>#141414</code>) in Dark Mode — preserving vibrant <b>Material You</b> accents on action keys. Works seamlessly when Frosted Glass is off.
    </td>
    <td valign="top" width="50%">
      <h4>🔇 Disable Rambler Microphone Beep</h4>
      Completely silences the start/stop beep of the <b>Rambler</b> voice typing microphone regardless of system volume or ringer mode.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>🗑️ One-Tap Clear Unpinned Clipboard</h4>
      Native-styled trash button in the Clipboard header (synced with your top toolbar chip color &amp; toggle) that deletes all <b>unpinned</b> items in one tap while keeping every pinned item safe.
    </td>
    <td valign="top" width="50%">
      <h4>🚫 Disable Long-Press Enter → One-Handed</h4>
      Stops accidental one-handed mode triggers when holding the Enter key, while leaving normal Enter and the toolbar One-Handed button untouched.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>⌨️ Samsung Spacebar Gestures &amp; 2D Cursor</h4>
      Swipe spacebar to switch languages in <b>3 selectable modes</b> (Samsung One UI fixed cycle <code>1→2→3→4</code>, Gboard MRU, or Free direction with 5s rollback), long-press for hybrid <b>2D cursor control</b> (left/right/up/down), plus optional <code>&lt; Language &gt;</code> chevrons.
    </td>
    <td valign="top" width="50%">
      <h4>⚪ Toolbar Round Chips</h4>
      Adaptive circular backgrounds behind 3–8 top toolbar icons while keeping Google's original icons: matches Material You in Dynamic Color and crisp white/dark in standard themes. Includes an independent toggle for a fixed <code>38dp</code> circle behind <code>⊞</code>.
    </td>
  </tr>
  <tr>
    <td valign="top" width="50%">
      <h4>📋 Samsung Clipboard (Whole-Block Mode)</h4>
      Saves copied text as one clean block like Samsung Keyboard — stopping Gboard from fragmenting a single copy into separate cards for URLs, phone numbers, dates, and addresses.
    </td>
    <td valign="top" width="50%">
      <h4>🔵 New Settings Highlight &amp; What's New Sheet</h4>
      Morphe-style teal indicator dot (<code>•</code>) on Gboard's top-level <b>Patches</b> row while any child option remains unread, paired with a rich color-coded <b>What's New</b> dialog with live animated previews and collapsible version history.
    </td>
  </tr>
</table>

---

## 📸 Preview

### ✨ v4.22.0 - Autofill Toolbar Key, Full-Bottom Cursor Veil & Translate Cursor Fix

<table>
  <tr>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-autofill-toolbar.jpg" alt="Autofill Toolbar Button" width="260"/><br/>
      <sub><b>Autofill Key on Toolbar</b>: One-tap access to saved passwords and passkeys (Bitwarden, Google, Samsung Pass) even when system autofill does not pop up automatically (off by default in Patch settings)</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-spacebar-cursor-veil.jpg" alt="Full-Bottom Cursor Control Veil" width="260"/><br/>
      <sub><b>Full-Bottom Cursor Veil</b>: The spacebar cursor dimming veil now extends smoothly all the way down under the system navigation buttons</sub>
    </td>
    <td align="center" valign="top" width="33%">
      <img src="docs/assets/preview-spacebar-translate-cursor.jpg" alt="Translate Input Cursor Control" width="260"/><br/>
      <sub><b>Translate Input Cursor</b>: Sliding on the spacebar inside Gboard's Translate bar moves the cursor accurately inside the translation box without dimming the screen</sub>
    </td>
  </tr>
</table>

### ✨ v4.20.0 — Keys Cafe-Style Visual Effects, Custom Sounds & Suggestion Studio

<p align="center">
  <img src="docs/assets/preview-key-effects-en.gif" alt="Keys Cafe-style Key Press Visual Effects" width="380"/>
</p>

<table>
  <tr>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keyboard.jpg" alt="Effects Studio — Keyboard Underlay" width="210"/><br/>
      <sub><b>Effects Studio · Keyboard</b> — 8 live-animated underlay effects + independent palette</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-key-effects-studio-keycolor.jpg" alt="Effects Studio — Key Color" width="210"/><br/>
      <sub><b>Effects Studio · Key Color</b> — 6 keycap effects behind crisp letters + own palette</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-custom-sounds.jpg" alt="Custom Key Sounds" width="210"/><br/>
      <sub><b>Custom Key Sounds</b> — .zip pack import, volume slider &amp; stock sound auto-mute</sub>
    </td>
    <td align="center" valign="top" width="25%">
      <img src="docs/assets/preview-smooth-suggestions-studio.jpg" alt="Smooth Suggestion Animations Studio" width="210"/><br/>
      <sub><b>Suggestion Animations</b> — 6 selectable Keys Cafe-style animations with live preview</sub>
    </td>
  </tr>
</table>

### ⚡ Text Shortcuts, Clipboard Backspace & Full Backup (Light / Dark)

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-dark.jpg" alt="Text Shortcuts Dark" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-light.jpg" alt="Text Shortcuts Light" width="205"/><br/>
      <sub><b>Text Shortcuts</b> — Samsung-style case-sensitive shortcut list (Dark &amp; Light)</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-text-shortcuts-add-dark.jpg" alt="Add Text Shortcut Dark" width="205"/>
      <img src="docs/assets/preview-text-shortcuts-add-light.jpg" alt="Add Text Shortcut Light" width="205"/><br/>
      <sub><b>Add Text Shortcut</b> — instant shortcut creation dialog (Dark &amp; Light)</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-backspace-dark.jpg" alt="Clipboard Backspace Dark" width="205"/>
      <img src="docs/assets/preview-clipboard-backspace-light.jpg" alt="Clipboard Backspace Light" width="205"/><br/>
      <sub><b>Clipboard Backspace</b> — adaptive floating Backspace button with hold-to-repeat</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-backup-result-dark.jpg" alt="Full Backup Result Dark" width="205"/>
      <img src="docs/assets/preview-backup-result-light.jpg" alt="Full Backup Result Light" width="205"/><br/>
      <sub><b>Full Backup &amp; Restore</b> — Patches settings, sound packs, shortcuts, dictionary &amp; pinned clipboard</sub>
    </td>
  </tr>
</table>

### 🖤 AMOLED Black, Clear Clipboard & Adaptive Toolbar Round Chips

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-amoled-black.jpg" alt="AMOLED Black Theme" width="420"/><br/>
      <sub><b>AMOLED Black Theme</b> — pure <code>#000000</code> background extending seamlessly to the bottom navigation bar + charcoal keys &amp; Material You accents</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-clear-all.jpg" alt="One-Tap Clear Clipboard Button" width="420"/><br/>
      <sub><b>Clear Unpinned Clipboard Button</b> — native trash icon in the Clipboard header deletes all unpinned items in one tap while keeping pinned items</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-dark.jpg" alt="Material You Dark" width="420"/><br/>
      <sub><b>Material You Dark</b> — dynamic toolbar chips + fixed ⊞ &amp; mic</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-material-you-light.jpg" alt="Material You Light" width="420"/><br/>
      <sub><b>Material You Light</b> — dynamic pastel chips + white ⊞ &amp; mic</sub>
    </td>
  </tr>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-system-dark.jpg" alt="System Dark" width="420"/><br/>
      <sub><b>System Dark</b> — neutral dark chips matching the mic button</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-system-light.jpg" alt="System Light" width="420"/><br/>
      <sub><b>System Light</b> — crisp white chips matching the mic button</sub>
    </td>
  </tr>
</table>

### 📋 Samsung Clipboard vs. Stock Gboard

<table>
  <tr>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-samsung.jpg" alt="Samsung Clipboard" width="420"/><br/>
      <sub><b>Samsung Clipboard</b> — keeps the same copied text as one clean whole block</sub>
    </td>
    <td align="center" valign="top" width="50%">
      <img src="docs/assets/preview-clipboard-google.jpg" alt="Stock Gboard Clipboard" width="420"/><br/>
      <sub><b>Stock Gboard</b> — splits one copied text into 4 separate cards (full text, date, number, location)</sub>
    </td>
  </tr>
</table>

---

## ⚖️ GboardSamsung vs. Stock Gboard

| Capability | **GboardSamsung** | Stock Gboard |
| :--- | :---: | :---: |
| **Keys Cafe-Style Visual Effects (8 Underlay + 6 Key Color + HSV Picker)** | ✅ | ❌ |
| **Custom Key Press Sounds (.zip Packs, Volume, Auto-Mute, Backup)** | ✅ | ❌ |
| **6 Suggestion Strip Animation Styles with Live Visual Studio** | ✅ | ❌ |
| **Samsung Spacebar Swipe (3 modes) + 2D Cursor + Cursor Control Veil** | ✅ | ❌ |
| **Case-Sensitive Text Shortcuts (Suggestion Pill + Space Auto-Expand)** | ✅ | ❌ |
| **WhatsApp Enter Key (Newline instead of Send)** | ✅ | ❌ |
| **AMOLED Pure `#000000` Theme (incl. Nav Bar & Material You accents)** | ✅ | ❌ |
| **Samsung Clipboard (Whole-Block + Clear Unpinned + Floating Backspace)** | ✅ | ❌ |
| **Disable Rambler Microphone Start/Stop Beep** | ✅ | ❌ |
| **Disable Long-Press Enter → One-Handed Mode** | ✅ | ❌ |
| **Adaptive Toolbar Round Chips + `⊞` Circle** | ✅ | ❌ |
| **Top 20 World Languages + Live Animated What's New Sheet** | ✅ | ❌ |
| **Disable Play Store Updates Patch & APKM-First Auto-Selection** | ✅ | ❌ |
| **Curated Power Features (AI, Frosted Glass, Calculator, Custom Themes, etc.)** | ✅ *(33 curated)* | ❌ |

---

## ⚡ Quick Install (Morphe Manager)

1. **[Tap here to add GboardSamsung to Morphe in 1 tap](https://morphe.software/add-source?github=vortexnode/GboardSamsung)** — or open [Morphe Manager](https://github.com/MorpheApp/morphe-manager) → **Sources** → **Add source** and paste:
   ```text
   https://github.com/vortexnode/GboardSamsung
   ```
2. Select the recommended stock **Gboard `18.8.3` APKM Bundle** (`18.8.3.1022711984-release-arm64-v8a`). **Important:** Morphe Helper's APKPure fallback downloads a stripped single `.apk` without `libdictation_jni.so`, so for **Advanced Voice Typing** download the `.apkm` bundle manually from APKMirror (standalone `.apk` still patches fine without Advanced Voice Typing).
3. Pick your desired patches (keep **Package Rename** enabled to install alongside stock Gboard) and tap **Patch**.
4. Install the patched APK and enable **GboardSamsung** in Android **Settings → System → Keyboard**.

> [!TIP]
> **Updating to a new release?** Install the newly patched APK **as an update over your existing app** instead of uninstalling first — your learned dictionary, slang, sound packs, and personal preferences stay completely intact.

> [!NOTE]
> **Compatibility:** Tested on **Gboard `18.8.3` APKM Bundle (`18.8.3.1022711984-release-arm64-v8a`)** on Samsung Galaxy S22 / Android 16 / One UI 8. **No root required.** New releases automatically publish `.mpp` bundles and update `patches-bundle.json` for Morphe Manager.

---

## 🧩 Active Patch Catalog (42 patches)

**9 GboardSamsung-exclusive patches** + **33 curated upstream patches** (enhanced with our exclusive options). Expand any category below:

<details>
<summary><b>✨ Samsung One UI &amp; Keys Cafe Experience (9 exclusive patches)</b></summary>

- **Key Press Visual Effects** *(NEW in v4.20.0)* — Inspired by Samsung Keys Cafe: 8 underlay effects rendered beneath the key grid & suggestion strip + 6 keycap color effects behind crisp letters, with independent 4-color palettes, visual HSV color picker, and live-animated studio previews.
- **Custom Key Press Sounds** *(NEW in v4.20.0)* — Inspired by Samsung Keys Cafe: `.zip` sound pack import (key, backspace, function roles), dedicated volume slider, automatic muting of stock Gboard keypress sound, and full Backup & Restore support.
- **Smooth Suggestion Animations** *(Upgraded in v4.20.0)* — 6 selectable Keys Cafe-style animations (Soft wave, Bounce, Shrink pop, Zoom pop, Wobble, Slide wave) with a live visual studio for predicted words in the top bar.
- **Samsung Spacebar Gestures** *(Upgraded in v4.20.0)* — Swipe spacebar to switch languages in 3 selectable modes, long-press for **2D cursor control** with the new **Samsung-style «Cursor control» dimmed veil** (auto-matching active keyboard layout across 20 locales), and optional `< Language >` chevrons.
- **Text Shortcuts** — Samsung Keyboard-style case-sensitive Text Shortcuts with top-bar suggestion pill, optional Space auto-replace, and quick-access toolbar tile.
- **WhatsApp Enter Key** — Shows the newline Enter key instead of the Send button in WhatsApp chats without affecting Search in other apps.
- **Toolbar Round Chips** — Adaptive circular backgrounds for 3–8 toolbar icons (Dynamic Material You & standard themes) + separate toggle for the `⊞` menu button (synced with Clipboard trash button).
- **Custom App Icon** — Adaptive Light/Dark GboardSamsung launcher icon fitted inside One UI's squircle safe zone.
- **Disable Play Store updates** — Optional patch (`default: off`) setting max `versionCode` (`2147483647`) to block Play Store updates.

</details>

<details>
<summary><b>🎨 Themes, Appearance &amp; Layout (12 patches)</b></summary>

- **Access Points menu style** — Switch between new and legacy Access Points menu styles.
- **Change emoji size** — Adjust emoji size on the keyboard.
- **Custom Theme** — Import custom ZIP themes and themes from the Rboard repository.
- **Emojis, stickers &amp; GIFs Tab Order** — Reorder bottom tabs with drag-and-drop.
- **Enable split keyboard** — Enable split keyboard layout.
- **Frosted Glass** — Live background blur, custom-theme opacity, seamless nav bar, and **AMOLED black theme** (`#000000` background extending to the bottom navigation bar + `#141414` keys preserving Material You accents in Dark Mode).
- **Key Shape Selection** — Enable Key shape options (including rounded/rectangular keys) in Theme details.
- **Keypress Vibration Intensity Control** — Control vibration intensity instead of duration.
- **Rounded Keyboard Panel** — Customize rounded corners and radii of the keyboard panel.
- **Settings Homepage Override** — Switch between new and legacy Gboard settings pages.
- **Top Toolbar Item Count** — Customize the number of top toolbar Access Points (3–8).
- **Swipe Down to Dismiss Keyboard** — Swipe down from suggestions or toolbar to close the keyboard.

</details>

<details>
<summary><b>⌨️ Typing, Editing &amp; Keyboard Tools (9 patches)</b></summary>

- **Clipboard Custom Character Limit** — Customize max character count per clipboard item.
- **Clipboard Enhancements** — Includes **Samsung Clipboard** (whole-block copy mode without entity splitting), **Clear unpinned clipboard button** (synced with toolbar chip style), **floating Samsung Clipboard Backspace**, plus extended retention time, item limit, preview lines, and timestamps.
- **Close Proactive Suggestions** — Show a dismiss button in proactive suggestions.
- **Custom Symbols** — Dedicated custom symbols tab via long-press comma.
- **Floating Web Search** — Open a floating web page directly from Gboard.
- **Long-Press Editing Shortcuts** — Long-press Select All, Undo, Copy, Cut, Paste, Redo shortcuts, plus **Disable long-press Enter one-handed mode**.
- **Quick Insert** — Enable the Quick Insert panel and toolbar access point.
- **Simple Calculator** — Evaluate typed math expressions directly in the suggestion strip.
- **Toolbar Editing Buttons** — Add Select All, Copy, Cut, and Paste actions to the toolbar menu.

</details>

<details>
<summary><b>🎙️ Language, AI, Suggestions &amp; Voice (7 patches)</b></summary>

- **AI Writing Tools** — Enable AI writing tools across all languages.
- **Advanced Voice Typing** — Enable Advanced Voice Typing with auto-punctuation and **Disable Rambler microphone beep** (silences the Rambler voice start/stop beep regardless of volume).
- **Dictionaries &amp; Predictions** — Choose resource versions (including Pixel Delight catalogs) and inspect loaded models.
- **Enable Inline Autofill Suggestions** — Enable inline autofill suggestions.
- **Grammar Checker** — Enable Text correction → Grammar check.
- **Inline Suggestions** — Enable Text correction → Smart Compose.
- **`Use Bluetooth Microphone`** — Enable Voice typing → Use Bluetooth microphone.

</details>

<details>
<summary><b>🛡️ Packaging, Security &amp; Utilities (5 patches)</b></summary>

- **Add Gboard Signature Bypass** — Bypass Gboard signature whitelist checks.
- **Backup &amp; Restore** — Export/restore Patches settings, imported custom sound packs, Text Shortcuts, personal dictionary, pinned clipboard, and stock Gboard settings.
- **Developer options** — Unlock localized Developer options and Flag Editor.
- **Incognito Mode Toggle** — Toolbar Incognito toggle with clipboard privacy controls.
- **Package Rename** — Custom Android package name (default: `gboardsamsung.com.google.android.inputmethod.latin`).

</details>

<details>
<summary><b>🧹 Excluded Upstream Patches (13 removed from upstream)</b></summary>

To keep the project focused, clean, and free of unused dependencies or conflicting gestures, the following 13 upstream patches from `jasonwu1994/Gboard-patches` are intentionally **not included**:

1. `Enable OCR / Scan Text`
2. `Enable accessibility layout`
3. `Enable cursor trackpad mode` *(replaced by Samsung Spacebar Gestures)*
4. `English QWERTY Up-Flick Uppercase`
5. `FTP Server`
6. `G Logo on Spacebar`
7. `Latin Globe Key Ignore Interval`
8. `Shift + Backspace Forward Delete`
9. `Swipeable Custom Top Row`
10. `Web Clipboard`
11. `Zhuyin Bottom Row Key Sizes` *(Taiwan-specific)*
12. `Zhuyin Quick Traditional/Simplified Toggle` *(Taiwan-specific)*
13. `Zhuyin Slide Input` *(Taiwan-specific)*

</details>

---

## ☕ Support the Project

If **GboardSamsung** makes typing better for you, you can support ongoing development (also accessible anytime at the bottom of **Patches → Buy me a coffee**):

- **Boosty (Card / SBP):** [boosty.to/vortexnode/donate](https://boosty.to/vortexnode/donate)
- **USDT (TRC20):** `TL1dvN9DLJMgo1zoKQ682BoUNr2wVYB6rW`
- **USDT (TON):** `UQBy-hdr5yjVBPV8W4cz-stesuYvvHRghALfqltCEyagM-8N`
- **Bitcoin (BTC):** `17tzAY6JXuy6KzfZcDmb22DiHsxDKiNpx1`

## 🛠️ Build & Verification

```bash
./gradlew :patches:test :extensions:extension:testDebugUnitTest :extensions:calculator:testDebugUnitTest
```

## 📜 Provenance & License

- **Upstream:** Based on [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches) by Jason Wu (`jasonwu1994`).
- **Downstream maintainer:** [vortexnode](https://github.com/vortexnode).
- **License:** [GNU General Public License v3.0](LICENSE) (see also [NOTICE](NOTICE)).
