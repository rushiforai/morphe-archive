<h1 align="center">Gboard Patches</h1>

<p align="center">
  Everything in <a href="https://github.com/jasonwu1994/Gboard-patches">jasonwu1994/Gboard-patches</a>, plus custom stickers, a text expander, and per-app keyboard settings.
</p>

<p align="center">
  <a href="https://github.com/havaem/Gboard-patches/releases/latest"><img alt="Latest release" src="https://img.shields.io/github/v/release/havaem/Gboard-patches?display_name=tag&label=Release&style=for-the-badge"></a>
  <a href="https://github.com/havaem/Gboard-patches"><img alt="Total downloads" src="https://img.shields.io/github/downloads/havaem/Gboard-patches/total?label=Downloads&style=for-the-badge"></a>
  <a href="https://morphe.software/add-source?github=havaem/Gboard-patches"><img alt="Add to Morphe" src="https://img.shields.io/badge/Morphe-Add%20Source-00A8FF?style=for-the-badge"></a>
</p>

<p align="center">
  <a href="https://ko-fi.com/havaem"><img height="40" alt="Buy me a coffee on Ko-fi" src="https://storage.ko-fi.com/cdn/kofi5.png?v=3"></a>
</p>

<p align="center">
  <a href="#install">Install</a> ·
  <a href="#whats-added-in-this-fork">Features</a> ·
  <a href="https://github.com/havaem/Gboard-patches/issues">Report a bug or request a feature</a>
</p>

## What's added in this fork

<details open>
  <summary><code>Custom Stickers</code></summary>

  Make sticker packs from your own PNG, WebP, JPEG, or GIF images and use them in Gboard's Stickers tab next to the official ones. Add images in bulk or share them from Google Photos and other apps; GIF and WebP up to 512 px and 1 MB stay animated.

  <p>
    <img width="400" alt="A sticker pack with tagged stickers" src="assets/readme/sticker_pack.png">
  </p>

  A built-in editor removes plain backgrounds, rounds corners, and adds outlines, on one sticker or several at once, while keeping the original so edits can be undone later. Packs can have default edits, a chosen cover, drag-and-drop ordering or sorting by newest, oldest or most used, and can be hidden from the keyboard without being deleted. Images in the clipboard can be dropped straight into a pack. A <b>+</b> tile in front of your packs and your recent stickers opens these settings from the keyboard.

  <p>
    <img width="400" alt="Sticker editor with background, corner and outline sliders" src="assets/readme/sticker_editor.png">
  </p>

  Packs export as a ZIP, or all at once into one backup ZIP, and import from those ZIPs, WhatsApp <code>.wastickers</code> files, or a plain ZIP of images, as new packs or into an existing one. <b>Import from web page</b> opens a link you paste, shows the images on that page, and adds the ones you pick to a new or existing pack. Images a pack already has are skipped. Selected stickers can be moved to another or a new pack. Only import images you have the right to use.

  Stickers can carry any number of tags, such as <code>cười</code> or <code>haha</code>. Typing a matching word, ignoring case and accents, shows the sticker above the keyboard to send with one tap. Tagged stickers show a <b>#</b> on the grid, and <b>Tag stickers</b> lists every sticker in a pack with its tags.

  <p>
    <img width="400" alt="Typing haha suggests matching stickers above the keyboard" src="patches/src/main/resources/settings-previews/customstickers/typing_suggestion.png">
  </p>

  Note: Messenger only treats images with a transparent background as stickers and sends anything else as a photo, so use Remove background or Outline on photos.
</details>

<details>
  <summary><code>Text Expander</code></summary>

  Type a shortcut such as <code>;addr</code>, press Space, and it expands into the saved text. Shortcuts are managed under <b>Patches → Keyboard Tools &amp; Shortcuts → Text Expander</b>, never fire in password fields, and are triggered only by the on-screen Space key.

  Text can include <code>{date}</code>, <code>{time}</code>, <code>{clipboard}</code>, and <code>{cursor}</code> for the final cursor position. Dates and times can be shifted and formatted, for example <code>{date+7d}</code>, <code>{date-1m}</code>, <code>{time:HH:mm}</code>, or <code>{date+1d:EEEE dd/MM}</code> (units <code>d</code>, <code>w</code>, <code>m</code>, <code>y</code>, <code>h</code>, <code>min</code>).

  A shortcut can be limited to selected apps, so <code>;hi</code> can be formal in Gmail and casual elsewhere; the app-specific one wins. Matching shortcuts are suggested above the keyboard while typing, and shortcuts can be exported and imported between phones.

  <p>
    <img width="400" alt="Typing ;addr suggests the saved address" src="patches/src/main/resources/settings-previews/textexpander/shortcut_typed.png">
    <img width="400" alt="Pressing Space expands ;addr into the saved address" src="patches/src/main/resources/settings-previews/textexpander/shortcut_expanded.png">
  </p>

  Optionally, Space also replaces shortcuts from Gboard's and Android's personal dictionary, which Gboard normally only offers as a suggestion. A Text Expander shortcut with the same name takes priority.

  Selecting accented text shows a <b>Remove accents</b> chip that turns <code>Nguyễn Văn Á</code> into <code>Nguyen Van A</code>, handy for usernames, file names, and plain SMS.

  <p>
    <img width="400" alt="Remove accents chip shown for selected text" src="patches/src/main/resources/settings-previews/textexpander/remove_accents.png">
  </p>

  Optionally (off by default), with text selected, typing an opening mark such as <code>(</code>, <code>[</code>, <code>"</code>, <code>*</code> or <code>“</code> wraps the selection instead of replacing it: <code>word</code> becomes <code>(word)</code>. The text stays selected, so typing <code>*</code> twice makes <code>**word**</code>.

  <p>
    <img width="400" alt="Typing ( with word selected gives (word)" src="patches/src/main/resources/settings-previews/textexpander/wrap_selection.png">
  </p>
</details>

<details>
  <summary><code>Vietnamese Tone Style</code></summary>

  Choose where the tone mark goes in words ending in oa, oe, and uy: old style (<code>hòa</code>, <code>thủy</code>) or new style (<code>hoà</code>, <code>thuỷ</code>). Gboard's own output is kept until you pick one.

  <p>
    <img width="400" alt="Tone mark position choices" src="assets/readme/vietnamese_tone_style.png">
  </p>
</details>

<details>
  <summary><code>Per-App Language</code></summary>

  Remembers the keyboard language you last used in each app and switches to it when the keyboard opens there, so Zalo can stay in Vietnamese while a terminal stays in English. Remembered apps are listed in settings and can be forgotten with a tap; languages removed from Gboard are skipped.

  <p>
    <img width="400" alt="Remembered language for each app" src="assets/readme/per_app_language.png">
  </p>
</details>

<details>
  <summary><code>Per-App Suggestions Off</code></summary>

  Turns off the suggestion strip and autocorrect only in the apps you choose, such as terminals or flashcard apps. Gboard otherwise ignores an app's request to hide suggestions unless the app is one of Google's.

  <p>
    <img width="400" alt="Apps without suggestions" src="assets/readme/per_app_suggestions_off.png">
  </p>
</details>

<details>
  <summary><code>Per-App Correction Off</code></summary>

  Turns off autocorrect only in the apps you choose. Suggestions stay on the strip.
</details>

<details>
  <summary><code>Suggestion Strip Slots</code></summary>

  Lets the suggestion strip above the keys show 5 words instead of Gboard's 3. Off by default: turn on <b>Show 5 words</b> under <b>Patches → Keyboard Tools &amp; Shortcuts → Suggestion Strip Slots</b>. It applies after the keyboard reloads.

  <p>
    <img width="400" alt="Default strip with 3 words" src="patches/src/main/resources/settings-previews/suggestionslots/three_words.png">
    <img width="400" alt="Strip with 5 words" src="patches/src/main/resources/settings-previews/suggestionslots/five_words.png">
  </p>
</details>

<details>
  <summary><code>Swipe Space to Switch Language</code></summary>

  Swipe right on the space bar for the next keyboard language and left for the previous one, instead of moving the cursor. With only one language enabled, the swipe still moves the cursor. Off by default in the patch list; needs Android 9 or later.

  <p>
    <img width="400" alt="Space bar with arrows for switching language" src="patches/src/main/resources/settings-previews/spaceswipe/swipe_space.png">
  </p>
</details>

<details>
  <summary><code>Autocorrect Toolbar Button</code></summary>

  <b>Toolbar Editing Buttons</b> gains an <b>Autocorrect on/off</b> button that flips Gboard's own Auto-correction setting with one tap and shows whether it is now on or off.

  <p>
    <img width="400" alt="Toolbar button that turns autocorrect on or off" src="assets/readme/autocorrect_button.png">
  </p>
</details>

<details>
  <summary><code>Clipboard Search</code></summary>

  Adds a Search button to the clipboard header in <b>Clipboard Enhancements</b>. Matching ignores case and accents, so <code>tieng viet</code> finds <code>Tiếng Việt</code>, and <code>#link</code>, <code>#image</code>, or <code>#text</code> limits results to one kind of clip.

  <p>
    <img width="400" alt="Searching the clipboard for tieng viet finds Tiếng Việt" src="patches/src/main/resources/settings-previews/clipboard/search.png">
  </p>
</details>

<details>
  <summary><code>Always Incognito in Selected Apps</code></summary>

  Lets <b>Incognito Mode Toggle</b> turn Incognito mode on automatically in the apps you choose.

  <p>
    <img width="400" alt="Apps that always open in Incognito mode" src="assets/readme/always_incognito.png">
  </p>
</details>

<details>
  <summary><code>Bug Report</code></summary>

  <b>More settings → Bug report</b> saves app versions, patched features, settings, and recent logs to one text file to attach to an issue. Text settings are recorded as their length only.

  <p>
    <img width="400" alt="Bug report screen" src="assets/readme/bug_report.png">
  </p>
</details>

<details>
  <summary><code>Other Changes</code></summary>

  The app is named <b>GboardHavaem</b> by default, and <b>Snippets &amp; Scripts</b> includes extra examples that rewrite text with Gemini or Claude using your own API key.
</details>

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

Hosts a phone-powered Web Clipboard portal that lets desktop browsers sync with Gboard over the same LAN, with a pairing code gate (your own code of 4 to 20 letters or digits; 5 wrong codes block that address for 1 minute), a per-phone HTTPS key and an optional Quick Settings Tile.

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

Adds live background blur and custom-theme transparency to the keyboard. Available on Android 12+ devices that support cross-window blur, with custom themes such as Animal Black. Key transparency also covers suggestion chips, toolbar menu items and clipboard cards. The emoji, GIF and sticker pages get the effect too.

</details>

<details>
  <summary><code>FTP Server</code></summary>

Hosts an FTP server on your phone so desktop FTP clients can browse, upload, download, and resume file transfers over the same LAN. It supports password-protected access or optional read-only anonymous access, a configurable control and passive port range, read-only mode, <code>/sdcard</code> or a user-selected folder as the root, live transfer progress, retained partial uploads, and an optional Quick Settings Tile.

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
Home/End, Tab, arrows, and an Autocorrect on/off switch to the menu. Drag them to the top toolbar and use them with
different keyboard languages in supported editors. Button labels follow the Patches
settings language.

</details>

<details>
  <summary><code>Snippets & Scripts</code></summary>

Insert saved text snippets or run JavaScript scripts from a floating panel opened by a
toolbar button. Actions can be organized into groups and reordered. Examples include
rewriting text with Gemini or Claude using your own API key, kept in script storage so exported
scripts do not contain it. Actions can be pinned to the
toolbar or the second toolbar row, and text a script replaced can be undone.

</details>

<details>
  <summary><code>Second Toolbar Row</code></summary>

Keep a persistent second row of Gboard toolbar buttons visible even while typing. Choose
which toolbar buttons appear, reorder them, place the row above or below the primary
toolbar, set how many icons fit in one row, and show or hide it instantly with a toggle
button on the primary toolbar. With Auto-close after tap, or the pin button on the row,
the row hides after you tap one of its buttons.

</details>

<details>
  <summary><code>Incognito Mode Toggle</code></summary>

Add an Incognito toggle to the Access Point toolbar and configure clipboard and voice typing availability while Incognito mode is active. Pick apps where Incognito turns on by itself.

</details>

<details>
  <summary><code>Custom Symbols</code></summary>

Opens a toolbar panel with custom symbol groups, favorites, and recent symbols. Drag to reorder custom groups and favorites. Use the star to edit favorites and the pin to keep the panel open.

</details>

<details>
  <summary><code>Custom Stickers</code></summary>

Create your own sticker packs from PNG, WebP, JPEG, or GIF images and use them in Gboard's Stickers tab alongside the official packs. Tag stickers to have them suggested above the keyboard when you type a matching word, in fields that accept images.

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

Type a shortcut and press Space to replace it with longer text you set up. Expansions can use `{date}`, `{time}`, shifted and formatted dates like `{date+7d}` and `{date:dd/MM}`, `{clipboard}` and `{cursor}`, and a shortcut can be limited to some apps. Selected text can have its accents removed with one tap, and optionally typing ( [ " * or another opening mark wraps the selection instead of replacing it. Matching shortcuts are suggested above the keyboard while you type, and shortcuts can be exported and imported. Optionally replaces shortcuts from Gboard's personal dictionary on Space too, instead of only suggesting their word.

</details>

<details>
  <summary><code>Vietnamese Tone Style</code></summary>

Choose where Vietnamese tone marks go in words ending in oa, oe and uy: old style (hòa, thủy) or new style (hoà, thuỷ).

</details>

<details>
  <summary><code>Per-App Language</code></summary>

Remembers the keyboard language you last used in each app and switches back to it when you return to that app.

</details>

<details>
  <summary><code>Per-App Suggestions Off</code></summary>

Turns off suggestions and autocorrect in the apps you pick, and leaves every other app alone.

</details>

<details>
  <summary><code>Per-App Correction Off</code></summary>

Turns off autocorrect in the apps you pick and keeps suggestions.

</details>

<details>
  <summary><code>Suggestion Strip Slots</code></summary>

Lets the suggestion strip above the keys show 5 words instead of 3 (3 by default).

</details>

<details>
  <summary><code>Swipe Space to Switch Language</code></summary>

Swipe left or right on the space bar to switch keyboard language instead of moving the cursor.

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

Enables the <code>Text correction &gt; Smart Compose</code> setting, together with the rollout flags and the next word threshold Gboard normally receives with its remote configuration, so the gray inline completion can appear. Values already sent remotely, and values Gboard itself sets per app or language, are kept.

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
  <summary><code>Show All Emoji</code></summary>

  Keep emoji that the system font can't draw in the emoji panel, usually as empty boxes. Off by default; turn it on in <code>Patches</code> settings, which also shows how many emoji your device is missing, what they look like, and which emoji sit next to them in the panel.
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

You need [Morphe](https://morphe.software) and the Gboard **18.8.3** APK for **arm64-v8a**. Other versions are not supported.

1. [Add this source to Morphe](https://morphe.software/add-source?github=havaem/Gboard-patches), or add `https://github.com/havaem/Gboard-patches` manually.
2. Select Gboard 18.8.3 and patch it.
3. Install the patched app, then enable it as a keyboard in Android settings.

It installs next to the official Gboard under the name **GboardHavaem**.

**Coming from the original project?** Both use the same default package name, so they can't be installed side by side unless you change it in **Package Rename**. Save your settings with **Backup & Restore** before switching.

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
