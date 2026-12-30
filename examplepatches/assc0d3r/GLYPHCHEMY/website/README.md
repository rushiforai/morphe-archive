# GLYPHCHEMY (React Web App)

React + TypeScript + Vite rewrite of the **GLYPHCHEMY** web catalogue and interactive keyboard preview imported from `assc0d3r/GLYPHCHEMY`.

## Features

- **Live Manifest Explorer**: Fetches the live `patches-list.json` manifest from GitHub (`assc0d3r/GLYPHCHEMY`) on load, tab focus, and every 3 minutes, with a bundled 118-patch offline fallback snapshot (`v1.0.64`) extracted from the repository README.
- **Search, Filter & Sort**: Full-text search (`/` shortcut, `Escape` to blur), category filter dropdown and quick filter pills, default state filter (`enabled` / `disabled`), sorting (`Name A–Z`, `Enabled first`, `Disabled first`, `Most options`), and expandable patch detail panels (dependencies, configurable options, compatible package builds).
- **Interactive Typing Sandbox**: Local on-screen QWERTY / Symbols keyboard with Shift, Backspace, Space, Enter, physical keyboard pulse sync, local word suggestions, character/word counts, sample insert, copy, and clear.
- **Visual Playground (Studio)**: Illustrative keyboard preview with 4 atmosphere presets (`Aurora glass`, `Obsidian AMOLED`, `Arctic glow`, `Ember dusk`) and adjustable key roundness.
- **Stock Gboard vs. GLYPHCHEMY Comparison Matrix**: Live manifest-matched capability matrix grouped across 9 functional rows plus installation/delivery caveats.
- **Build Signature Compatibility**: Coverage meters calculated from each patch's `compatiblePackages` field.
- **Browser-Local Manifest Diff**: Compares the current manifest against the previous `localStorage` snapshot to track added, removed, and modified patches.
- **Interactive Patch Roadmap & Idea Board**: Kanban and Grid board of 52 Gboard patch ideas mapped to existing manifest hooks, with local upvoting, stage moves, filtering, custom idea submission, cross-links into the Patch Library, and Markdown/JSON export.
- **Appearance Toggle**: Supports `System`, `Dark`, and `Light` themes persisted in `localStorage`.

## Brainstormed Patch Roadmap (58 Ideas)

Proposed, non-overlapping Gboard patch concepts grounded in existing GLYPHCHEMY hooks (also interactive inside the app's **Roadmap** section).

### 1. Typing, Gestures & Cursor Precision
- **Smart Pair Auto-Close & Wrap Selection** (`Planned` · Quick win) — Typing `(`, `[`, `{`, `"`, or `` ` `` wraps selected text or inserts the pair and steps the cursor left; backspacing between an empty pair deletes both. *Builds on: Toolbar Text Action Service Capture.*
- **Shift + Spacebar Drag to Select Text** (`Prototyping` · Medium) — Hold `Shift` while sliding on the spacebar to highlight characters or words like desktop `Shift+Arrow`. *Builds on: Samsung Spacebar Gestures, Toolbar Text Action Service Capture.*
- **Word-Jump & Line-Edge Spacebar Acceleration** (`Exploring` · Medium) — Fast spacebar scrubbing snaps word-by-word or to line edges with distinct subtle haptic ticks for char, word, and line boundaries. *Builds on: Samsung Spacebar Gestures, Keypress Vibration Intensity Control.*
- **Accidental Enter / Send Guard** (`Idea Backlog` · Quick win) — Require a double-tap or brief hold on `Send` in chat/form apps when a draft exceeds *N* characters or ends mid-sentence. *Builds on: Per-app profiles, Enter Key Tasker Event.*
- **Smart Backspace Un-Autocorrect Lock** (`Exploring` · Deep hook) — Backspacing right after an auto-correction reverts it and temporarily suppresses that replacement for the rest of the session. *Builds on: Swipe Right to Undo, Learn typed words.*
- **Number-Row Flick for Math & Units** (`Idea Backlog` · Quick win) — Quick-swipe down on the number row for superscripts, fractions, and math symbols (`²`, `³`, `½`, `°`, `±`, `×`, `÷`). *Builds on: Custom Hold Popups, Custom Symbols.*
- **Adaptive Edge-Mistap Guard** (`Planned` · Quick win) — Reduces accidental `.` taps in URL/search bars (`how.are.you`) and adds an optional cooldown on `Enter` right after fast `Backspace` repeats. *Builds on: Field adaptation, Backspace Repeat Haptic Feedback.*

### 2. Suggestion Strip & Inline Intelligence
- **Inline Unit, Currency & Timezone Converter** (`Planned` · Quick win) — Typing `72f`, `15kg`, `140usd`, or `3pm est` surfaces a one-tap converted chip in the suggestion strip. *Builds on: Simple Calculator.*
- **Inline Date & Relative-Time Resolver** (`Planned` · Quick win) — Typing `next fri`, `+3d`, `now`, or `iso` suggests formatted dates inline without opening a popup panel. *Builds on: Simple Calculator, Snippets & Scripts.*
- **Universal Slash-Commands & Trigger Expansion** (`Exploring` · Medium) — Typing `;addr`, `/shrug`, or `::sig` shows a native suggestion chip backed by `Snippets & Scripts` and dynamic QuickJS transforms. *Builds on: Snippets & Scripts, At-Mention & Email Strip Suggestions.*
- **Code & Identifier Strip Suggestions** (`Idea Backlog` · Medium) — Tokenize `camelCase`, `snake_case`, CLI flags (`--verbose`), and `#hex` colors in terminal/IDE fields instead of fighting them with prose spellcheck. *Builds on: Field adaptation, Learn typed words.*
- **Live Duplicate-Word & Unclosed-Bracket Chip** (`Idea Backlog` · Quick win) — Quiet one-tap fix chip when repeated words (`the the`) or unmatched parentheses/quotes appear in the current sentence. *Builds on: Spell Checker Chips, Grammar Checker.*
- **Multi-Locale Auto-Learn Expansion** (`Exploring` · Medium) — Expand local word learning beyond Arabic and English to any installed Gboard language, with one-tap sync to personal and Rambler voice dictionaries. *Builds on: Learn typed words, Rambler personal dictionary.*

### 3. Clipboard & Productivity
- **Clipboard Auto-Categorization & Filter Tabs** (`Planned` · Quick win) — Local regex filter row above the clipboard grid (`All`, `Links`, `OTP / Codes`, `Images`, `Pinned`, `Long`). Also extracts entity sub-chips (W11): OTP, phone, URL and email as separate one-tap paste chips. *Builds on: Clipboard history, Clear Unpinned Clipboard Button, Smart OTP Auto-Expire.*
- **Smart OTP Auto-Expire** (`Planned` · Quick win) — Detects 4–8 digit verification codes, pins them to the first suggestion slot for 2 minutes, then auto-purges after paste or expiry. *Builds on: Clipboard history, Hidden Flags Override.*
- **Paste-With-Transform Long-Press Menu** (`Exploring` · Medium) — Long-pressing a clipboard card offers plain single-line text, case changes, Markdown link, quote (`> `), or a custom QuickJS script before pasting. *Builds on: Clipboard Drag-to-Reorder, Snippets & Scripts.*
- **Custom Link Cleaner Rules & Preview Diff** (`Exploring` · Quick win) — User-editable regex/domain rules (e.g., `x.com` → `fxtwitter.com`, trim Amazon URLs to `/dp/ID`, strip `amp`) with a subtle diff note and "paste raw" fallback. *Builds on: Clean clipboard links.*
- **Sensitive Clipboard Masking (Blur-Until-Tap)** (`Planned` · Quick win) — Blurs clipboard grid previews matching API keys, card numbers, or passwords until tapped. Also checks at paste time (W16): sensitive clips need a second tap within 4 seconds before pasting into a non-password field. *Builds on: Clipboard history, Field adaptation.*
- **Multi-Item Batch Paste** (`Idea Backlog` · Quick win) — Adds a "Paste combined" action in clipboard multi-select mode with selectable separators (newline, comma, space, bullet list). *Builds on: Clipboard history, Toolbar Editing Buttons.*
- **Inline Clipboard Search Bar** (`Idea Backlog` · Medium) — Compact filter input inside the clipboard header to locate older clips in long or permanent histories. *Builds on: Clipboard history, Web Clipboard.*

### 4. Voice Typing (Rambler) & OCR
- **Voice Instruction Presets (Quick Tone Chips)** (`Planned` · Medium) — One-tap chips on the Rambler listening bar (`Concise`, `Formal`, `Bullets`, `Code comment`, `Translate → EN`) that apply for a single utterance. *Builds on: Rambler custom instructions, Rambler Toolbar & Revert Extras.*
- **Ambient Noise Auto-Calibration** (`Exploring` · Medium) — Samples ambient noise during the first 300ms of recording so `Stop after silence` adapts to loud environments and quiet whispers. *Builds on: Rambler stop after silence, Rambler Custom Endpoint.*
- **Instant Dictation Rollback & Diff Strip** (`Idea Backlog` · Medium) — Shows a 5-second inline `Keep | Undo | Diff` strip after a cursor-aware voice edit replaces text. *Builds on: Rambler cursor-aware editing, Rambler Toolbar & Revert Extras.*
- **Offline Fallback Router for Custom Endpoint** (`Prototyping` · Quick win) — Falls back seamlessly to on-device Parakeet dictation when a custom Rambler endpoint fails a fast health check or times out. *Builds on: Rambler Custom Endpoint, Rambler voice typing.*
- **OCR Quick Post-Actions** (`Idea Backlog` · Quick win) — Instant filter chips on Scan Text results: numbers only, single line, extract URLs/emails, or send straight to Translate or Calculator. *Builds on: Enable OCR / Scan Text, Simple Calculator.*

### 5. Visuals, Ergonomics, Audio & Haptics
- **Per-Key-Class Haptic Profiles** (`Planned` · Quick win) — Distinct vibration amplitudes/waveforms for letters, `Space`, `Backspace`, `Enter`, and `Shift`. *Builds on: Keypress Vibration Intensity Control, Backspace Repeat Haptic Feedback.*
- **Dynamic Pitch & Velocity Key Sounds** (`Exploring` · Quick win) — Subtle ±4–8% random pitch/gain micro-variation per tap (and firmer tone during fast WPM bursts) for natural custom sound packs. *Builds on: Custom Key Sounds.*
- **Auto-Contrast Keycap Legibility for Glass** (`Exploring` · Deep hook) — Adapts frosted-glass keycap fill and label opacity to host app appearance and luminance. *Builds on: Frosted Glass, Glass Panel, Theme Follows Dark Mode.*
- **Auto Split / One-Handed Switch by Posture** (`Idea Backlog` · Medium) — Switches between split, one-handed, and standard layouts based on orientation or fold state with per-posture height memory. *Builds on: Enable split keyboard, Per-app profiles.*
- **Caps-Lock & Incognito Subtle Rim Glow** (`Idea Backlog` · Quick win) — Thin accent perimeter or spacebar underline when Caps Lock, Manual Incognito, or a temporary profile override is active. *Builds on: Rounded Keyboard Panel, Per-app profiles.*
- **On-Device Typing Heatmap & Mistap Lab** (`Idea Backlog` · Deep hook) — Opt-in local visualizer of tap offsets relative to key centers (disabled in password/incognito fields) to spot thumb drift. *Builds on: SwiftKey Mode, Key Press Visual Effects.*

### 6. Privacy, Architecture & Quality-of-Life
- **Patch Conflict & Synergy Advisor** (`Planned` · Quick win) — In-settings diagnostics listing missing companion patches, overlapping gestures, and recommended pairings. *Builds on: Developer options, SwiftKey Mode, At-Mention & Email Strip Suggestions.*
- **Safe-Mode Boot Trigger** (`Prototyping` · Quick win) — If Gboard crashes twice within 10 seconds, relaunch with experimental visual/shader overlays temporarily paused so PIN entry stays accessible. *Builds on: Expressive Keyboard, Key Press Visual Effects, Crash reporter (debug).*
- **Scheduled & Focus-Mode Profiles** (`Idea Backlog` · Medium) — Tie per-app keyboard profiles to time-of-day or Do Not Disturb schedules. *Builds on: Per-app profiles, AMOLED dark keyboard, Custom Key Sounds.*
- **Sanitized Shareable Recipe Export** (`Exploring` · Quick win) — Export non-sensitive preset bundles (theme, key shape, toolbar layout, sound pack ref, public snippets) without leaking learned words or clipboard data. *Builds on: Backup & Restore, Suggested Settings.*
- **Force-Incognito by Field Hint & Host** (`Exploring` · Medium) — Automatically engage incognito mode on banking/medical browser hosts or fields whose hint mentions sensitive terms (`otp`, `cvv`, `seed`, `recovery`). *Builds on: Per-app profiles, Field adaptation.*

### 7. Round Three — wmkeyboard Port Suite (W01–W18)

Ideas from [wasi-master/wmkeyboard](https://github.com/wasi-master/wmkeyboard) (MIT), target Gboard `18.8.3.1022711984-release-arm64-v8a`. W11 and W16 are deduped into section 3, so 16 entries appear here.
- **W01 Autocorrect Preview on Spacebar** (`Planned` · Medium) — Shows the exact word Space is about to commit on the spacebar label; clears on declined fixes, selections, modifiers or sensitive fields. *Builds on: Toolbar Text Action Service Capture, Learn typed words.*
- **W02 Remember Standalone Numbers** (`Planned` · Quick win) — Learns standalone 3–20 digit runs and completes them from the first two digits; skips passwords, incognito, dates, decimals and Luhn card numbers, LRU cap 100. *Builds on: Learn typed words, Suggestion Strip Slots.*
- **W03 Numbers From Letter Keys** (`Idea Backlog` · Quick win) — Typing purely on digit-hinted top-row keys (`qwertyuiop` → `1234567890`) offers the spelled number in the last strip slot; never auto-committed. *Builds on: Hide Top Row Number Hints, Suggestion Strip Slots.*
- **W04 Typing-Rhythm Autocorrect Guard** (`Exploring` · Medium) — Slow deliberate typing keeps the typed word; fast bursts keep autocorrect. Pauses over 2 seconds are ignored. *Builds on: Smart Backspace Un-Autocorrect Lock, Learn typed words.*
- **W05 Tremor Debounce (Accessibility)** (`Idea Backlog` · Quick win) — Drops accidental repeat taps of the same key within 0–300 ms, scoped per key. *Builds on: Keypress Vibration Intensity Control.*
- **W06 Volume Keys as Cursor Arrows** (`Planned` · Quick win) — While Gboard is visible, Volume Down/Up move the caret left/right; off by default, optional media skip. *Builds on: Enable cursor trackpad mode.*
- **W07 Back Closes Keyboard First (Android 13+)** (`Planned` · Quick win) — Priority overlay Back callback closes an open panel or the keyboard before the app behind. *Builds on: Swipe Down to Dismiss Keyboard.*
- **W08 Sticky Selection-Mode Toggle** (`Idea Backlog` · Quick win) — Toolbar toggle arms selection mode so caret moves and arrow keys extend selection until tapped again. *Builds on: Samsung Spacebar Gestures, Toolbar Editing Buttons.*
- **W09 Left-Growing Selection Direction Fix** (`Exploring` · Quick win) — Keeps anchor/focus direction when Chromium or Jetpack Compose normalise a left-growing selection. *Builds on: Shift + Spacebar Drag to Select Text, Selection Caps Cycling.*
- **W10 Context-Aware Selection Macros** (`Idea Backlog` · Medium) — Action bar for selected phone, link, email or prose: Call / WhatsApp, Open / Clean / QR, Mail, case, format, Read Back. *Builds on: Toolbar Text Action Buttons, Toolbar Text Action Service Capture.*
- **W12 Indic Script Converter (Devanagari ↔ Gujarati ↔ Roman)** (`Planned` · Quick win) — Offline conversion between Devanagari, Gujarati, IAST and ITRANS for selected text. *Builds on: Rambler custom instructions, Toolbar Text Action Buttons.*
- **W13 Read Back (Offline TTS Proofread)** (`Idea Backlog` · Quick win) — Reads selected text or the whole field aloud through Android TextToSpeech; tap again to stop. *Builds on: Toolbar Text Action Buttons.*
- **W14 In-Keyboard QR Generator / Scanner** (`Idea Backlog` · Medium) — QR popup for a selected or copied link, or scan a QR/barcode into the text field. *Builds on: Enable OCR / Scan Text, Clean clipboard links.*
- **W15 Broadcast / Tasker Macro Keys** (`Exploring` · Quick win) — User-authored toolbar keys that send a custom broadcast Intent for Tasker, MacroDroid or Home Assistant. *Builds on: Enter Key Tasker Event, Toolbar Editing Buttons.*
- **W17 Passphrase-Encrypted & Scheduled Backups** (`Exploring` · Medium) — Optional AES-256-GCM passphrase-encrypted `.glyphbak` files and scheduled unattended exports. *Builds on: Backup & Restore, Scheduled & Focus-Mode Profiles.*
- **W18 Biometric Settings App Lock** (`Exploring` · Quick win) — Optional biometric or device-PIN gate in front of settings and destructive reset/backup actions. *Builds on: Backup & Restore.*

### 8. Round Four — GboardSamsung v4.22.0 Port Suite (GS01–GS06)

Net-new ideas from [vortexnode/GboardSamsung](https://github.com/vortexnode/GboardSamsung) v4.22.0 (GPL-3.0) that are not already shipped or listed above.
- **GS01 Samsung-Style Case-Sensitive Text Shortcuts** (`Planned` · Quick win) — Case-sensitive shortcuts expand on Space, show a one-tap pill above the suggestion strip, and have a toolbar tile; Backspace after expansion undoes it. *Builds on: Snippets & Scripts, At-Mention & Email Strip Suggestions, Toolbar Round Chips.*
- **GS02 Play Store Update Lock** (`Exploring` · Quick win) — Optional patch option sets `versionCode` to 2147483647 so the Play Store stops offering updates when using the official Gboard package name. *Builds on: Change package name, Install a Copy.*
- **GS03 Silence Rambler Voice Start/Stop Beep** (`Planned` · Quick win) — Mutes the Rambler voice microphone start and stop beep at any volume or ringer mode. *Builds on: Advanced Voice Typing, Voice & Rambler Flags (18.8.3).*
- **GS04 Whole-Block Clipboard & Floating Backspace** (`Exploring` · Medium) — Keeps copied text as one card instead of splitting URL, date, phone and address cards, plus a floating hold-to-repeat Backspace button in the clipboard panel. *Builds on: Clipboard Enhancements, Clear Unpinned Clipboard Button, Clipboard Drag-to-Reorder.*
- **GS05 Samsung Spacebar 2D Cursor & Swipe Modes** (`Exploring` · Medium) — Three language-swipe modes (fixed One UI cycle, recent order, free direction with rollback), 2D cursor control on long-press and optional `< Language >` chevrons. *Builds on: Samsung Spacebar Gestures, Swipe Space to Switch Language.*
- **GS06 Full-Bottom Cursor Veil & Translate Cursor Routing** (`Planned` · Medium) — Dims down to the navigation bar during cursor control with an One UI-style veil, and routes spacebar slides in Gboard Translate to the translation box without dimming. *Builds on: Samsung Spacebar Gestures, Frosted Glass, Remove Translate Limit.*

## Note on Android Runtime Extensions

The original repository's Android/Morphe Gradle extension modules (Java bytecode hooks for Gboard, QuickJS native `.so` binary, LAN FTP server, and APK patching scripts) cannot execute natively inside a browser runtime and were removed after porting the web experience. Patch selection and APK patching still happen in [Morphe](https://morphe.software/add-source?github=assc0d3r/GLYPHCHEMY).

## Development

```bash
npm install
npm run dev      # Starts Vite on http://0.0.0.0:3000
npm run lint     # Runs TypeScript type-checking (tsc --noEmit)
npm run build    # Builds production bundle into dist/
```

## Deployment

The **Website** GitHub Actions workflow type-checks and builds the app with `npm ci`, then deploys `dist/` to GitHub Pages. It runs after pushes to `main` that change `website/**`, `patches-list.json`, or the workflow itself, and can also be started manually with **Run workflow**. The Vite base path is `/GLYPHCHEMY/` so JavaScript, CSS, and images resolve below the project Pages URL.

## License

See [LICENSE](./LICENSE) and [THIRD-PARTY-NOTICES.md](./THIRD-PARTY-NOTICES.md).
