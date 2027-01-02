# Third-Party Notices & Credits

This repository is licensed under the **GNU General Public License v3.0** (`LICENSE`).
It builds on and credits the following open-source projects:

---

## 1. Hex by Anomaly (`anomalyco/hex`)

The **Hex Dot Scope** (`DotScopeSimulation` + `DotScopeShader` Strip trace & iOS halo looks),
**Hex Android Wave** (`VoiceVisualizer` 7-row scrolling sine dot wave), **Processing**
(`Flow`, `Pulse`, `Sweep`) waveform animations, and the **Auto "Learn From My Fixes"**
post-dictation edit learning engine (`DictationTracker`, `DictationEdits`, `DictationFixes`)
in this repository were ported and adapted from **Hex by Anomaly**.

The **Dictation Sounds** feature concept, live picker audition, and style themes
(*Soft*, *Click*, *Wood*, *Thock*, *Classic*) were also inspired by Hex's `DictationSounds`
(implemented with original procedural PCM audio synthesis; no Hex audio assets are bundled).

- Repository: https://github.com/anomalyco/hex
- License: **MIT License**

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

---

## 2. `nl-morphe-patches` (`johninnld/nl-morphe-patches`)

The Gboard Rambler feature enhancements (Custom Instructions, Personal Dictionary via
`UserFeatureCache` `MUSE_STATS`, Contact Names syncing, Cursor-Aware Editing, and App Context)
were inspired by and adapted from **`nl-morphe-patches`**:

- Repository: https://gitlab.com/johninnld/nl-morphe-patches
- License: **GNU General Public License v3.0**

---

## 3. GboardWu (`jasonwu1994/Gboard-patches`)

Designed to patch cleanly alongside upstream **GboardWu** (`Advanced Voice Typing`, `Package Rename`,
etc.) without modifying GboardWu's flag-getter composition (`oki.g()`) or Rambler selector wrapper.
The `settings-text/` XML + Gradle codegen localization layer was also modeled after GboardWu's
`settings-text/` approach.

What this pack needs to work without GboardWu was learned from its `Package Rename`, signature,
`Advanced Voice Typing` and `AI Writing Tools` patches: which manifest entries to rename, how the
signature check is answered, and which Gboard flags and values turn on Rambler and AI Rewrite. See
`RamblerStandalonePatches.kt` and `RamblerBaseFeatures.java`:

- Repository: https://github.com/jasonwu1994/Gboard-patches
- License: **GNU General Public License v3.0**

---

## 4. Morphe (`MorpheApp`)

Built with the **Morphe Patcher** toolchain and designed for **Morphe Manager**:

- Website: https://morphe.software
- Repository: https://github.com/MorpheApp/morphe-patcher
- License: **GNU General Public License v3.0**

---

## 5. TinyASR by Telegram (`dkaraush/tinyasr`)

**Rambler Offline Dictation** uses the TinyASR speech recognition library. It is included as
`libtinyasr_jni.so`, built from that library together with this repository's own bridge
code (`native/tinyasr-jni/`). The speech models are not included. The app downloads them from
Telegram's Hugging Face page when you choose a language, together with their small paragraph model
(`tinypar`), and their language detection model (`tinylid`) if you turn on "Suggest the right
language".

- Repository: https://github.com/dkaraush/tinyasr
- Models: https://huggingface.co/TelegramMessenger/TinyASR
- License (code and models): **Apache License 2.0**, see [`LICENSES/Apache-2.0.txt`](LICENSES/Apache-2.0.txt)

---

## 6. Silero VAD (`snakers4/silero-vad`)

TinyASR uses the **Silero VAD** model to tell speech from silence. The app downloads it together
with the first language:

- Repository: https://github.com/snakers4/silero-vad
- License: **MIT License**

```text
MIT License

Copyright (c) 2020-present Silero Team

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
