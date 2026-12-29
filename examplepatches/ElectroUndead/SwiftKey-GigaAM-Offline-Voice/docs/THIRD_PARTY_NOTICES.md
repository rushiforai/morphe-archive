# Attribution

## SwiftKey GigaAM fork

This fork is maintained by ElectroUndead and is based on
[M1zir/swiftkey-clipboard-patches](https://github.com/M1zir/swiftkey-clipboard-patches).
The inherited authorship and GPL notices below remain in effect.

GigaAM voice input uses [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx),
[ONNX Runtime](https://github.com/microsoft/onnxruntime) and
[transcribe.cpp](https://github.com/anomalyco/transcribe.cpp).
Model weights download separately from their authors' repositories;
see [model sources](docs/MODELS.md). Upstream licenses apply separately to these components.

## Inherited patches and tools

The SwiftKey privacy and cloud sign-in patches are adapted from
[arandomhooman/hoomans-morphe-patches](https://github.com/arandomhooman/hoomans-morphe-patches),
commit `018277825a611ad61f3a16a70e562291c06f4081` (GPL-3.0).
Their author is arandomhooman. The original target is SwiftKey 9.13.13.5;
this project adapts them to 9.13.19.3 and adds a toolbar editor.

Morphe Desktop/Patcher is the patch engine, developed by the Morphe project,
based in part on prior ReVanced work. This project is independent and is not
an official Morphe or Microsoft product.

The Gradle wrapper is copied from the upstream patches project. Gradle is
distributed under the Apache License 2.0. Google R8/D8 is also Apache-2.0.
Neither Desktop nor R8 is committed here: the bootstrap script downloads
public releases and checks their SHA-256 hashes.

The `catalog` generator is adapted from Morphe's official
[patches template](https://github.com/MorpheApp/morphe-patches-template),
copyright 2025 Morphe, GPL-3.0 with Section 7 conditions. Its original
[NOTICE](catalog/NOTICE) is preserved. The adaptation uses explicit bundle inputs
and validates source metadata; it is a build tool and is not included in the MPP.

SwiftKey is Microsoft's application. Its APKs, split APKs, decompiled source,
native libraries, signing keys and patched application are not distributed
in this repository or its releases.

## Custom clipboard fork (2026-11-10)

Based on murilosimao/swiftkey-patch v0.1.1, commit 2d6d054b387d5b39a8d35d35d335a478a542306b, under GPL-3.0.
Added persistent local clipboard retention, overflow-safe ordering, verification scripts, and fork documentation.
All upstream attribution and the GPL-3.0 license are preserved. This is not an upstream release.

## Arabic layout restoration (2026-11-11)

Added an optional patch exposing SwiftKey’s existing Arabic 123 legacy layout,
with emitted-DEX verification and documentation. Microsoft’s original layout
assets remain in the input APK and are not copied into the patch bundle.

## SwiftKey Mods

The Capital I toggle, shared toolbar icon/factory code, shared ModSettings,
the rainbow swipe trail, the key press ripple (with its key draw hook), the watermark
key hints, the two-finger swipe (with the bundled Nintype decoder port and its English
dictionary data), the hide-space-bar-branding patch (adapted structurally for
SwiftKey 9.13.19.3), the disable-tracking patch (the SDK-level layer on top of
this repository's own Disable telemetry), the enable-backups patch (extended
to also exclude this repository's GigaAM model directories), and the
install-alongside-original (clone package) patch, and the in-keyboard Mods
settings screen are adapted from
[gusruben/swiftkey-mods](https://github.com/gusruben/swiftkey-mods),
commit `a450ef8bbd2b0038edb1014fc9c01bb101c6619e`, under GPL-3.0.
The original authors retain authorship. Morphe integration and compatibility
changes in this repository are by ElectroUndead.

## Extra themes (2026-12-16)

The optional extra-themes patch unpacks 66 theme packs from `themes.zip` into
the patched APK's assets. The theme packs are Microsoft SwiftKey's own theme
data as found in stock builds; this repository redistributes them only inside
the patch bundle (`.mpp`) as data files. Patch integration (resource patch,
unpacking filter and fingerprint) is by ElectroUndead.

## Microsoft sign-in browser bypass (2026-12-16)

The Microsoft sign-in bypass patch is this repository's own patch, building on
the hoomans lineage above (the same privacy/cloud-sign-in line adapted from
arandomhooman). It neutralizes SwiftKey 9.13.19.3's local MSAL browser
preflight check; the method was found by the log string and structure of that
preflight in 9.13.19.3. It is package-independent at the bytecode level, but
Microsoft's server only accepts the sign-in flow for the original package —
see the clone limitation in README. Patch authored by ElectroUndead.

## UI strings and log export (2026-12-16)

All extension UI strings and patch names (originally Russian, translated back to
English in 0.7.17), the Mods settings screen "Debug" section with the log-export
button, and the GigaAM settings screen title are this repository's own work by
ElectroUndead.

## Extra symbols on layouts (2026-12-16)

The optional extra-symbols patch embeds layout files (RU and EN-US long-press
symbols) taken from the trial mod build by M@D--->M@X published on 4PDA
(built on the M1zir v0.5.0 clipboard-patches APK). The layout files are
Microsoft SwiftKey's own layout assets as modified in that build; this
repository redistributes them only inside the patch bundle as data files.
Patch integration is by ElectroUndead.

## Russian/English offline ASR models (GigaAM v4 ONNX & GigaAM-Dev GGUF)

- **GigaAM v4 (ONNX):** quantized `sherpa-onnx` transducer model with punctuation by
  [Dmitriy-yiu](https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28),
  based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM).
- **GigaAM-Dev (GGUF):** quantized GGUF model (`GigaAM-Dev-Q8_0.gguf`) for mixed
  Russian/English technical speech by
  [alesha-pro](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF),
  based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM).

Model weights are not bundled in this repository or its APK/MPP releases; they are
downloaded on demand from Hugging Face in the GigaAM settings screen. Upstream
authors retain full authorship and license terms.

## Ukrainian offline ASR model (2026-12-17)

The optional Ukrainian voice-input engine (`GigaAM Ukrainian`) runs a quantized
ONNX int8 conversion of
[asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr)
(MIT License, originally fine-tuned on top of
[salute-developers/GigaAM](https://github.com/salute-developers/GigaAM) Conformer CTC).
The ONNX int8 model and `tokens.txt` are hosted separately at
[ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8)
and downloaded on demand from the GigaAM settings screen; model weights are not
bundled in this repository or its APK/MPP releases. Upstream authors retain full
authorship and license terms. SwiftKey integration, streaming deduplication, and
keyboard-layout auto-switching (RU/EN ↔ UK) are by ElectroUndead.

## Custom 4PDA layouts & iOS key sounds (2026-12-17)

- **Custom keyboard layouts (`CustomLayoutsPatch`):** 29 custom layouts (`Jazzuri`,
  `Kureichyk`, `Llerik`, `4-row`, `Kirhe RU/EN/RU+EN/EN+RU`, `Symbols Row`, `Full PC`,
  plus 15 variants with dedicated `<` / `>` cursor arrow keys flanking the spacebar,
  including stock `Russian` and `QWERTY` arrow variants) are taken from the 4PDA
  community mod by `Tanh` (native SwiftKey 9.x binary layout files, with `KeyType`
  `0x1C` → `0x09` adaptation for `9.13.21.4`) and `SwiftKey v7.1.6.30` (originally
  authored by 4PDA community members `Tanh`, `jazzuri`, `kureichyk`/`chyk`, `llerik`,
  `kirhe`, and contributors of 4PDA topic `179055`) and registered dynamically as
  separate layout choices. Morphe integration and `9.13.21.4` adaptation by ElectroUndead.
- **iOS key click sounds (`IosKeySoundPatch`):** `fx_blip_*.mp3` replacement
  assets taken from the 4PDA community mod by `mihz` (`SwiftKey Beta 9.10.21.15`,
  topic `179055`, post `125143680`). Morphe patch integration by ElectroUndead.
- **Typography & BB-codes 123/symbols panel (`ChykSymbolsPatch`):** centered
  numpad, narrow/regular non-breaking space key, combining acute accent on `.`,
  full dashes/quotes set, and 4PDA BB-code templates adapted from `Swift_chyk_6.7.6.20`
  by `kureichyk` (4PDA topic `179055`, post `69922272`) into SwiftKey 9.13.21.4's
  binary layout format with a live toggle in Mods settings (off by default).
  Conversion and Morphe integration by ElectroUndead.
