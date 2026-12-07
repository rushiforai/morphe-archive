<h1 align="center">Gboard Patches</h1>

<p align="center">
  Morphe patches for Gboard, based on <a href="https://github.com/jasonwu1994/Gboard-patches">jasonwu1994/Gboard-patches</a> with extra features.
</p>

<p align="center">
  <a href="https://github.com/havaem/Gboard-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/havaem/Gboard-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/havaem/Gboard-patches"><img alt="Total downloads" src="https://img.shields.io/github/downloads/havaem/Gboard-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=havaem/Gboard-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
</p>

<p align="center">
  <a href="https://ko-fi.com/havaem"><img height="40" alt="Buy me a coffee on Ko-fi" src="https://storage.ko-fi.com/cdn/kofi5.png?v=3"></a>
</p>

## Overview

A fork of [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches). Every upstream patch is here and I keep merging upstream, plus a few things I wanted for myself. Those are listed below; the upstream list is folded at the bottom.

## What's added in this fork

### Custom Stickers

Make your own sticker packs from your own images. They show up in Gboard's Stickers tab next to the official ones.

- Add PNG, WebP, JPEG or GIF images, a bunch at a time. Sharing from Google Photos or another app works too. GIF and WebP up to 512 px and 1 MB stay animated.
- Built-in editor: remove a plain background, round the corners, add an outline. The original is kept, so you can always change your mind later. You can edit several stickers at once.
- Set default edits per pack, e.g. a white outline on everything you add.
- Drag to reorder stickers and packs, pick a cover, hide a pack from the keyboard without deleting it.
- Export a pack as a ZIP, or **Export all packs** into one ZIP as a backup.
- Import those ZIPs back, WhatsApp `.wastickers` files, or just a ZIP full of images.
- Got an image in the clipboard? Select it in edit mode and tap the image button to drop it into a pack.
- Tap a sticker and give it as many **Tags** as you like, like `cười` and `haha`; tags you used before are one tap away. **Tag stickers** in each pack lists every sticker with its tags, and tagged stickers show a **#** on the grid. Type a matching word and the sticker shows up above the keyboard; tap it to send. Case and accents don't matter.

Heads-up: Messenger only treats images with a transparent background as stickers. Anything else gets sent as a photo, so use Remove background or Outline on photos.

### Text Expander

Type a shortcut like `;addr`, hit Space, and it turns into your full address. Shortcuts live in **Patches → Keyboard tools → Text Expander**.

You can put `{date}`, `{time}` and `{clipboard}` in the text, and `{cursor}` to say where the cursor ends up. It never fires in password fields, and only the on-screen Space key triggers it.

Dates and times can be shifted and formatted: `{date+7d}` is a week from today, `{date-1m}` a month ago (units `d`, `w`, `m` for months, `y`, `h`, `min`), and `{date:dd/MM/yyyy}` or `{time:HH:mm}` picks the format. They combine, like `{date+1d:EEEE dd/MM}`.

A shortcut can be limited to some apps with **Every app / Only in** in its dialog, so `;hi` can be formal in Gmail and casual everywhere else: the one set for the app wins. The list offers apps you have opened the keyboard in, since Android doesn't let a keyboard see every installed app.

Each shortcut is added and edited in one dialog, with buttons that insert the variables. **Export shortcuts** and **Import shortcuts** move them to another phone.

Gboard's own personal dictionary (**Settings → Dictionary → Personal dictionary**) only offers a word in the suggestion strip when you type its shortcut. Turn on **Replace personal dictionary shortcuts** and Space replaces those shortcuts too. It reads both Gboard's own personal dictionary and Android's. If a Text Expander shortcut has the same name, it wins.

While you type, shortcuts that start with your word show up above the keyboard with the start of their text, so you can tap one instead of remembering it exactly.

Select text with accents and a **Remove accents** chip shows above the keyboard: `Nguyễn Văn Á` becomes `Nguyen Van A`, handy for usernames, file names and plain SMS. Turn it off with **Remove accents from selected text**.

### Vietnamese Tone Style

Pick where the tone mark goes in words ending in oa, oe and uy: old style `hòa`, `thủy` or new style `hoà`, `thuỷ`. Gboard's own output is kept until you pick one under **Patches → Keyboard Tools & Shortcuts → Vietnamese Tone Style**.

### Clipboard search

**Clipboard Enhancements** puts a Search button on the right of the clipboard header. Type a word, tap Search, and only matching clips stay. Case and accents don't matter, so `tieng viet` finds `Tiếng Việt`.

Want only one kind of clip? Add `#link`, `#image` or `#text`, e.g. `#link github`. Tap the button again or close the clipboard to clear it.

### Other differences

- The app is named **GboardHavaem** by default.
- **Incognito mode** can turn itself on in apps you choose (**Always incognito in these apps**).
- **More settings → Bug report** saves versions, patched features, settings and recent logs in one text file to attach to an issue. Text settings are saved as their length only.
- **Snippets & Scripts** has two more examples that rewrite text with Gemini or Claude using your own API key.

<details>
<summary><b>Patches from the original project</b></summary>

## Included Patches

### Project-Built Features

Features designed and built by this project rather than simply unlocking an existing Gboard flag.

<details>
  <summary><code>Dictionaries &amp; Predictions</code></summary>

Choose resource versions for dictionaries, predictions, and input correction.

</details>

<details>
  <summary><code>Clipboard Enhancements</code></summary>

Lets you enhance clipboard retention time, item count limits, preview lines, countdown and creation-time labels, order index, grid columns, and optionally render only the first 1,000 characters on each clipboard card. It can also remove tracking parameters (`utm_*`, `fbclid`, `gclid`, YouTube/Spotify `si`, …) from links before they are saved to the clipboard history.

</details>

<details>
  <summary><code>Web Clipboard</code></summary>

Hosts a phone-powered Web Clipboard portal that lets desktop browsers sync with Gboard over the same LAN, with a pairing code gate and an optional Quick Settings Tile.

Preview:

  <img alt="Web Clipboard pairing gate" src="assets/features/web-clipboard/01-pairing-gate.png" width="720">

  <img alt="Web Clipboard conversation view" src="assets/features/web-clipboard/02-conversation-view.png" width="720">

</details>

<details>
  <summary><code>Floating Web Search</code></summary>

Open a floating web page directly from Gboard to quickly search for the information you need.

</details>

<details>
  <summary><code>Custom Theme</code></summary>

Import custom ZIP themes and beautiful themes from the official Rboard repository.

</details>

<details>
  <summary><code>Frosted Glass</code></summary>

Adds live background blur and custom-theme transparency to the keyboard. Available on Android 12+ devices that support cross-window blur, with custom themes such as Animal Black.

</details>

<details>
  <summary><code>FTP Server</code></summary>

Hosts an FTP server on your phone so desktop FTP clients can browse, upload, download, and resume file transfers over the same LAN. It supports anonymous or password-protected access, a configurable control and passive port range, read-only mode, <code>/sdcard</code> or a user-selected folder as the root, live transfer progress, retained partial uploads, and an optional Quick Settings Tile.

</details>

<details>
  <summary><code>Long-Press Editing Shortcuts</code></summary>

Add Select all, Undo, Copy, Cut, Paste, and Redo long-press shortcuts to English QWERTY and Zhuyin, with an optional globe-key drag gesture that follows the same physical key positions across supported alphabet layouts.

</details>

<details>
  <summary><code>Hide Long-Press Accents</code></summary>

Hide accented Latin letter variants in letter long-press popups while keeping long-press symbols, editing shortcuts, and non-Latin keyboards intact. Supports an optional custom keep list and common language presets.

</details>

<details>
  <summary><code>Toolbar Editing Buttons</code></summary>

Add editing and cursor buttons such as Select All, Copy, Cut, Paste, Forward Delete,
Home/End, Tab, and arrows to the menu. Drag them to the top toolbar and use them with
different keyboard languages in supported editors. Button labels follow the Patches
settings language.

</details>

<details>
  <summary><code>Snippets & Scripts</code></summary>

Insert saved text snippets or run JavaScript scripts from a floating panel opened by a
toolbar button. Actions can be organized into groups and reordered. Examples include
rewriting text with Gemini or Claude using your own API key.

</details>

<details>
  <summary><code>Second Toolbar Row</code></summary>

Keep a persistent second row of Gboard toolbar buttons visible even while typing. Choose
which toolbar buttons appear, reorder them, place the row above or below the primary
toolbar, and show or hide it instantly with a toggle button on the primary toolbar.

</details>

<details>
  <summary><code>Incognito Mode Toggle</code></summary>

Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active. Pick apps where Incognito turns on by itself.

</details>

<details>
  <summary><code>Custom Symbols</code></summary>

Adds a dedicated symbols tab and a quick access entry from the comma long-press popup.

</details>

<details>
  <summary><code>Custom Stickers</code></summary>

Create your own sticker packs from PNG, WebP, JPEG, or GIF images and use them in Gboard's Stickers tab alongside the official packs. Tag stickers to have them suggested above the keyboard when you type a matching word.

</details>

<details>
  <summary><code>Simple Calculator</code></summary>

Adds an optional inline calculator for arithmetic expressions typed in any text field. The result appears in Gboard's suggestion row; tap it to replace the expression, or long-press it to copy the result.

</details>

<details>
  <summary><code>Swipe Down to Dismiss Keyboard</code></summary>

Swipe down from the suggestions or toolbar to close the keyboard.

</details>

<details>
  <summary><code>Shift + Backspace Forward Delete</code></summary>

Hold Shift and press Backspace to delete the character after the cursor, like the Delete key on a computer keyboard.

</details>

<details>
  <summary><code>Text Expander</code></summary>

Type a shortcut and press Space to replace it with longer text you set up. Expansions can use `{date}`, `{time}`, shifted and formatted dates like `{date+7d}` and `{date:dd/MM}`, `{clipboard}` and `{cursor}`, and a shortcut can be limited to some apps. Selected text can have its accents removed with one tap. Matching shortcuts are suggested above the keyboard while you type, and shortcuts can be exported and imported. Optionally replaces shortcuts from Gboard's personal dictionary on Space too, instead of only suggesting their word.

</details>

<details>
  <summary><code>Vietnamese Tone Style</code></summary>

Choose where Vietnamese tone marks go in words ending in oa, oe and uy: old style (hòa, thủy) or new style (hoà, thuỷ).

</details>

<details>
  <summary><code>G Logo on Spacebar</code></summary>

Show a built-in icon or your own PNG, WebP, or JPEG on the spacebar. Keep its original colors or choose a single color, adjust its size, and include imported images in settings backups.

</details>

<details>
  <summary><code>Rounded Keyboard Panel</code></summary>

Customize which corners of the keyboard panel are rounded, and set the top and bottom radii separately.

</details>

<details>
  <summary><code>Latin Globe Key Ignore Interval</code></summary>

Add an independent English globe key ignore interval override for post-typing language-switch delay.

</details>

<details>
  <summary><code>Emojis, stickers & GIFs Tab Order</code></summary>

Customize the bottom tab order in Gboard's Emojis, stickers & GIFs panel with drag-and-drop reordering.

</details>

<details>
  <summary><code>Backup &amp; Restore</code></summary>

Exports all Gboard Patches settings to a portable JSON backup and restores only the modules you select. Before restoring, an overview lists every module that changes, and each module page shows its added, changed, and removed keys with a key filter; the result page reports each module and key.

Also backs up Gboard's own personal data to a ZIP file through Gboard's built-in backup providers: learned words (including Chinese and Japanese), personal dictionary, blocked suggestions, emoji, sticker and GIF history, saved expression images, custom themes, pinned clipboard items, and Gboard settings. Import shows what the file contains, asks for confirmation, and reports each item. The clipboard includes pinned items only, and restored settings may make Gboard ask for contacts access again.

It also exports, compares, and restores Gboard's raw PB/XML flag-store files.

</details>

### Gboard Feature Unlocks

Features already present in Gboard that are exposed by enabling hidden settings, rollout gates, or built-in behavior.

<details>
  <summary><code>Keypress Vibration Intensity Control</code></summary>

Control keypress vibration intensity instead of duration.

</details>

<details>
  <summary><code>AI Writing Tools</code></summary>

Enables the <code>Text correction &gt; Writing tools</code> setting with support for all languages.

</details>

<details>
  <summary><code>Advanced Voice Typing</code></summary>

Enable Advanced Voice Typing with automatic punctuation, and separately enable automatic punctuation for Traditional Chinese voice typing, which does not support Advanced Voice Typing.

</details>

<details>
  <summary><code>Enable OCR / Scan Text</code></summary>

Enable the OCR / Scan Text feature with Latin, Chinese, Japanese, Korean, and Devanagari recognition backends.

</details>

<details>
  <summary><code>English QWERTY Up-Flick Uppercase</code></summary>

Flick up on the English QWERTY keyboard to toggle uppercase and lowercase.

</details>

<details>
  <summary><code>Enable Inline Autofill Suggestions</code></summary>

Enables inline autofill suggestions in supported contexts.

</details>

<details>
  <summary><code>Grammar Checker</code></summary>

Enables the <code>Text correction &gt; Grammar check</code> setting and its related rollout gate.

</details>

<details>
  <summary><code>Inline Suggestions</code></summary>

Enables the <code>Text correction &gt; Smart Compose</code> setting and its related rollout gate.

</details>

<details>
  <summary><code>Key Shape Selection</code></summary>

Enables the <code>Key shape</code> option inside theme details without forcing rounded keys by default.

</details>

<details>
  <summary><code>Emoji Kitchen Browse</code></summary>

Restores the Emoji Kitchen expand browse button and share confirmation preview popup on patched builds by supplying the public Emoji Kitchen MDD data descriptor and enabling the companion browse transition, mix animation, and search language flags.

</details>

<details>
  <summary><code>Use Bluetooth Microphone</code></summary>

Enables the <code>Voice typing &gt; Use Bluetooth microphone</code> setting and its related rollout gate.

</details>

<details>
  <summary><code>Enable cursor trackpad mode</code></summary>

Enables the long-press-spacebar trackpad, cursor lock mode, and the required scrub-move preference.

</details>

<details>
  <summary><code>Enable split keyboard</code></summary>

Enables Gboard's split keyboard layout.

</details>

<details>
  <summary><code>Enable accessibility layout</code></summary>

Enables accessibility layout.

</details>

<details>
  <summary><code>Close Proactive Suggestions</code></summary>

Shows a dismiss button in the proactive suggestions bar.

</details>

<details>
  <summary><code>Clipboard Custom Character Limit</code></summary>

Lets you set the maximum number of characters stored for each text clipboard item, with Gboard's stock 20,000-character limit as the default.

</details>

<details>
  <summary><code>Top Toolbar Item Count</code></summary>

Lets you customize the top toolbar item count.

</details>

<details>
  <summary><code>Settings Homepage Override</code></summary>

Lets you switch between the new and legacy Gboard settings homepage styles.

</details>

<details>
  <summary><code>Developer options</code></summary>

Enable Developer options and the Flag Editor, allowing you to modify flag values.

</details>

<details>
  <summary><code>Package Rename</code></summary>

Rename the package to a configurable name (default <code>dev.jason.com.google.android.inputmethod.latin</code>) and allow a custom app name so it can be installed alongside the official Gboard.

</details>

### Taiwan-focused Features

Features tailored to Traditional Chinese and Zhuyin input workflows.

<details>
  <summary><code>Zhuyin Slide Input</code></summary>

On the Zhuyin keyboard, swipe up or down to enter English letters without switching to another keyboard layout.

</details>

<details>
  <summary><code>Zhuyin Quick Traditional/Simplified Toggle</code></summary>

Swipe up on the Zhuyin <code>ㄥ</code> key to quickly toggle between Traditional and Simplified Chinese.

</details>

<details>
  <summary><code>Zhuyin Bottom Row Key Sizes</code></summary>

Adjusts the seven bottom-row slot sizes on the Zhuyin keyboard, including <code>?123</code>, <code>，</code>, the globe key, space, <code>ㄦ</code>, backspace, and the IME action key.

</details>

</details>

## Install

Add this repository as a Morphe source:

- [Open in Morphe](https://morphe.software/add-source?github=havaem/Gboard-patches)
- Or manually add `https://github.com/havaem/Gboard-patches`

## Build

Before running Gradle locally, authenticate to Morphe's GitHub Packages registry with either:

- `gpr.user` and `gpr.key` in `~/.gradle/gradle.properties`
- `GITHUB_ACTOR` and `GITHUB_TOKEN` as environment variables

Build the Android patch bundle:

```powershell
.\gradlew.bat :patches:buildAndroid
```

Regenerate patch metadata:

```powershell
.\gradlew.bat generatePatchesList
```

Generated outputs:

- `patches/build/libs/*.mpp`
- `patches-list.json`
- `patches-bundle.json`

## Credits

Based on [jasonwu1994/Gboard-patches](https://github.com/jasonwu1994/Gboard-patches). Third-party notices are in [NOTICE](NOTICE).

## License

Released under the [GNU General Public License v3.0](LICENSE).
