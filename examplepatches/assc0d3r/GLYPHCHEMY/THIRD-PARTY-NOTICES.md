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

## leverageinventions/GboardTweaks

Swipe Selection, Favemoji, and Custom Settings runtime helpers were ported from **GboardTweaks** v1.0.47, an add-on layer on top of dev.jason.gboardpatches (GboardWu). The ported Java sources are `extension/extensions/extension/src/main/java/dev/jason/gboardpatches/extension/{swipeselection,favemoji,customsettings}/*.java`.

- Repository: https://github.com/leverageinventions/GboardTweaks
- Version: v1.0.47 (commit 97af2272)
- License: GNU General Public License v3.0
