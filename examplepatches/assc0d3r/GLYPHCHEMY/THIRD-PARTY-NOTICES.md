# Third-Party Notices

This project is licensed under the GNU General Public License v3.0 (see `LICENSE`). It vendors and
ports work from the projects below.

## abotmaker/gboard-rambler-enhancements

`src/main/extensions/rambler-enhancements.rve` is the prebuilt runtime extension from
**gboard-rambler-enhancements** v1.3.0, and `src/main/kotlin/dev/abotmaker/ramblerenhancements/`
carries its Rambler Waveform Animation and Rambler Productivity Tools patches, adapted to this
bundle.

- Repository: https://github.com/abotmaker/gboard-rambler-enhancements
- License: GNU General Public License v3.0

## Hex by Anomaly

The Hex Dot Scope, Hex Android Wave and Processing waveform animations inside that extension were
ported to Android Canvas from **Hex by Anomaly**:

- Repository: https://github.com/anomalyco/hex
- License: MIT

```text
MIT License

Copyright (c) 2026 Christopher Langton

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## nl-morphe-patches

The Gboard Rambler enhancements this bundle builds on (custom instructions, personal dictionary via
`UserFeatureCache` `MUSE_STATS`, contact names, cursor-aware editing, app context) were inspired by
and adapted from **nl-morphe-patches**:

- Repository: https://gitlab.com/johninnld/nl-morphe-patches
- License: GNU General Public License v3.0

## vortexnode/GboardSamsung

The Keys Cafe-inspired key effects, custom key sounds, suggestion animation previews, and
What's New presentation were adapted from **GboardSamsung**:

- Repository: https://github.com/vortexnode/GboardSamsung
- License: GNU General Public License v3.0

## wasi-master/wmkeyboard

Roadmap ideas W01–W18 (spacebar autocorrect preview, number memory, typing-rhythm guard, tremor debounce, volume cursor, Back-hides-first, selection tools, clipboard entity extraction, Indic script converter, read-back TTS, QR tool, broadcast macro keys, clip hygiene, encrypted backups and biometric lock) are inspired by **wmkeyboard**:

- Repository: https://github.com/wasi-master/wmkeyboard
- License: MIT

## Shizuku

The Auto unblock microphone patch uses **Shizuku** (`dev.rikka.shizuku:api` and
`dev.rikka.shizuku:provider`), packaged into the extension so Shizuku can hand the shell binder to
Gboard after the user grants access.

- Repository: https://github.com/RikkaApps/Shizuku-API
- License: Apache License 2.0

## Morphe

Built with the **Morphe Patcher** toolchain and designed for **Morphe Manager**:

- Website: https://morphe.software
- Repository: https://github.com/MorpheApp/morphe-patcher
- License: GNU General Public License v3.0

## kotlalipopus/Expressive-Keyboard

The Expressive Keyboard engine in this bundle is based on **Expressive-Keyboard**. The adaptive
thermal/battery quality guard (`ExpressiveThermalGuard`) and the Keystore-backed credential
storage (`SecretBox`) are ports of its `GlQuality.kt` / `NewFeatures.kt` and `SecretBox.kt`.

- Repository: https://github.com/kotlalipopus/Expressive-Keyboard
- License: MIT

```text
MIT License

Copyright (c) 2026 kotlalipopus
Copyright (c) 2026 PythonEather (changes in this fork)

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## richomeless/Gboard-learn-patch

The learned-words runtime (`LearnWordsRuntime`, `LearnSession`, `WordText`, `WordIndex`,
`WordStore`, `WordBackup`), the Learned words backup and list screens, and their manifest entries
are vendored from **Gboard-learn-patch** v1.5.0 and adapted to this bundle:

- Repository: https://github.com/richomeless/Gboard-learn-patch
- Commit: 48b34e0f
- License: GNU General Public License v3.0

## jasonwu1994/Gboard-patches

The Emoji Kitchen Browse policy (public MDD descriptor and companion Browse UI flags), its feature
marker and flag-value patches, and the 18.8.3 `SoftKeyDef` shape constants in
`GboardHideLongPressAccentsBinding` are adapted from **Gboard-patches**:

- Repository: https://github.com/jasonwu1994/Gboard-patches
- Commit: bcf770e4 (v5.0.0-dev.2)
- License: GNU General Public License v3.0

## havaem/Gboard-patches

The Suggestion Strip Slots and Swipe Space to Switch Language patches; the Web Clipboard, LAN
FTP, QuickJS and Backup & Restore hardening; the Autocorrect editing button; and the frosted-glass,
second-toolbar, snippet-icon and script undo/redo updates are ported from a fork of
**Gboard-patches**:

- Repository: https://github.com/havaem/Gboard-patches
- Commit: 735946a7 (v5.0.3-dev.1)
- License: GNU General Public License v3.0

## bin0culars/bin0culars-patches

The grouped 18.8.3 flag overrides in `GboardExtraFlagsRuntime` and the three `(18.8.3) flag`
patches are ported from **bin0culars-patches**, with the Phenotype flag names and values taken
from that suite and checked against the Gboard 18.8.3 APK before wiring:

- Repository: https://github.com/bin0culars/bin0culars-patches
- Commit: 71b5b4bbc8
- License: GNU General Public License v3.0
