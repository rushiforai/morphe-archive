<p align="center"><img src="docs/branding/readme-boosty-banner-1600x400.png" alt="SwiftKey Reborn" width="100%"></p>

<p align="center">
  <img src="docs/screenshots/icon-reborn.png" width="96" alt="SwiftKey Reborn icon" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/icon-reborn-beta.png" width="96" alt="SwiftKey Reborn Beta icon" />
</p>

# SwiftKey Reborn — Offline Voice (GigaAM) & Mods

**SwiftKey Reborn** (formerly *SwiftKey + GigaAM + mods*) is a Morphe patch suite for Microsoft SwiftKey adding offline Russian/English/Ukrainian voice input (**GigaAM v4 ONNX**, **GigaAM-Dev GGUF**, **GigaAM Ukrainian**), **Theme Studio**, **Layout Studio**, **Liquid Glass**, **Keys Cafe effects**, **79 themes**, **31 custom layouts**, **Text editing panel**, **iOS emoji**, and custom **SwiftKey Reborn** branding.

- **Beta (`beta` branch, `v0.7.31-beta.4`)** targets **Microsoft SwiftKey Beta `9.13.22.5`** (`com.touchtype.swiftkey.beta`) — **25 public patches** (including **SwiftKey Reborn branding** with the Reborn + `BETA` launcher icon, `SwiftKey Reborn Beta` app name, **About SwiftKey Reborn** with update check / Telegram `@swiftkey_reborn` / Morphe source, and **Support the author** with Boosty & 4PDA).
- **Release (`main` branch, `v0.7.27-gigaam-mods`)** targets **Microsoft SwiftKey `9.13.21.4`** (`com.touchtype.swiftkey`).
- Repository URL stays `ElectroUndead/SwiftKey-GigaAM-Offline-Voice` so existing Morphe Manager remote source links continue working without interruption.

## Screenshots

### Live Demos

| Liquid Glass + Keys Cafe + Rainbow Swipe |
| :---: |
| <img src="docs/screenshots/demo-effects.gif" width="460" alt="Liquid Glass, Keys Cafe and Rainbow swipe live effects" /> |

| Theme Studio (live customization) | Batch Key Icons (39 keys at once) | Layout Studio (visual editor) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/demo-theme-studio.gif" width="230" alt="Theme Studio live customization demo" /> | <img src="docs/screenshots/demo-batch-icons.gif" width="230" alt="Batch key icons applied to 39 keys at once" /> | <img src="docs/screenshots/demo-layout-studio.gif" width="230" alt="Layout Studio customization demo" /> |

### Keyboards, Themes & Text Editing Panel

| Text Editing Panel (5×6) | Liquid Glass |
| :---: | :---: |
| <img src="docs/screenshots/text-editing-panel.png" width="380" alt="Text Editing Panel 5x6" /> | <img src="docs/screenshots/theme-liquid-glass.png" width="380" alt="Liquid Glass keyboard effect" /> |

| Tufi 4PDA + Kirhe layout | DeZ641 Dark |
| :---: | :---: |
| <img src="docs/screenshots/theme-tufi-4pda.png" width="380" alt="Tufi 4PDA theme and Kirhe layout" /> | <img src="docs/screenshots/theme-dez641-dark.png" width="380" alt="DeZ641 Dark AMOLED theme" /> |

| Duo Light | Blue Classic |
| :---: | :---: |
| <img src="docs/screenshots/theme-duo-light.png" width="380" alt="Duo Light theme" /> | <img src="docs/screenshots/theme-blue-classic.png" width="380" alt="Blue Classic theme" /> |

### Mod Settings & Studios

| Mod settings & Quick Start | Appearance & Effects | Theme Studio |
| :---: | :---: | :---: |
| <img src="docs/screenshots/mods-settings.png" width="240" alt="SwiftKey Reborn Mod settings" /> | <img src="docs/screenshots/effects-appearance.png" width="240" alt="Appearance and key effects" /> | <img src="docs/screenshots/theme-studio.png" width="240" alt="Theme Studio live editor" /> |

| Layout Studio | About SwiftKey Reborn |
| :---: | :---: |
| <img src="docs/screenshots/layout-studio.png" width="240" alt="Layout Studio visual editor" /> | <img src="docs/screenshots/about-reborn.png" width="240" alt="About SwiftKey Reborn" /> |

> **Author:** ElectroUndead — [github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice). Mods are taken from [M1zir/swiftkey-clipboard-patches](https://github.com/M1zir/swiftkey-clipboard-patches) and [gusruben/swiftkey-mods](https://github.com/gusruben/swiftkey-mods); layouts and themes are by Tanh and 4PDA. The full credits list is in the "Attribution" section below.

> The patch targets **arm64-v8a** devices. The `.mpp` itself is not a ready keyboard: apply it to the original SwiftKey APK through Morphe.

## What you get in SwiftKey

- **GigaAM v4 (ONNX)** dictation for regular Russian and English speech (model [Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en](https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28) based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM));
- **GigaAM-Dev (GGUF)** for speech with terms like `commit`, `Docker`, `API` and `GitHub` (model [alesha-pro/GigaAM-Dev-GGUF](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF) based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM));
- **GigaAM Ukrainian (ONNX CTC int8)** — offline Ukrainian dictation (repacked to ONNX int8 from [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr), MIT license, based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM));
- With the Ukrainian patch and model installed, layout switching can select Ukrainian automatically;
- "Streaming" mode (no duplicated text) and "On stop" mode;
- long dictation until the mic is tapped again;
- hold-to-talk dictation;
- the microphone button on the right side of the default toolbar;
- GigaAM settings inside **SwiftKey Settings**, no separate shortcut;
- a **Mods** screen in SwiftKey settings with visual/input toggles, **runtime custom layout import (`.json` / `.zip`)** without rebuilding the APK, and RU/EN/ES device-language localization;
- Flow rainbow swipe trail, key press ripple and numeric hint watermarks on keys;
- **29 custom layouts as separate entries in the layout list** (they do not replace the stock ones; they are native 9.x files from **`Tanh`**'s mod and 4PDA): 17 Russian (`Jazzuri`, `Kureichyk (9 keys)`, `Llerik (8 keys, 4 rows)`, `4-row (RU)`, `Kirhe (RU)`, `Kirhe (RU+EN)`, `Symbols row (RU)`, `PC layout (RU)` + 9 variants with `<` and `>` cursor arrows flanking the space bar, including `Russian (arrows)`, `Russian compact (arrows)`, `Kirhe RU (arrows)` and `Kirhe RU+EN (arrows)` with a separate `En` button) and 12 English (`Kureichyk (EN)`, `Llerik (EN)`, `Kirhe (EN)`, `Kirhe (EN+RU)`, `Symbols Row (EN)`, `Full PC (EN)` + 6 variants with `<` `>` arrows by the space bar, including `QWERTY (arrows)`, `Kirhe EN (arrows)` and `Kirhe EN+RU (arrows)`). `Kirhe` comes both as single-language variants (`Kirhe (RU)`, `Kirhe (EN)`) and paired ones (`RU+EN`/`EN+RU`): paired layouts have working `En`/`Ru` buttons, single ones have a fixed language;
- **iOS key sounds** (optional patch, replaces the "Blip" profile in *Settings → Sound & vibration → Sound profile*, from `mihz`'s mod on 4PDA);
- extra long-press symbols on Russian and English layouts: «» quotes, em dash and en dash, slash, ellipsis, apostrophe, copyright, arrows, plus-minus, degree, approximately/not-equal, bullet and check mark — without switching to the symbol panel (patch disabled by default; layout files with symbols come from M@D--->M@X's build on 4PDA);
- two-finger input à la Nintype (toolbar button, English only);
- the **Capital I** button and other toolbar items;
- **66 extra keyboard themes** bundled with the patch, including `Black Glossy Tight` (enabled by default);
- clipboard: history is kept forever (enabled by default), pinned items stay on top, optional Mac sync;
- toolbar editor: which buttons to show in SwiftKey and in what order;
- telemetry and tracking controls;

- legacy Arabic 123 layout (enabled by default);
- log export from the Mods screen ("Debug" section) for troubleshooting;
- SDK-level tracking disable, Android settings backup and install alongside the original (clone).

## Quick install

1. Install [Morphe Manager](https://morphe.software/) on Android.
2. In Morphe open **Sources → Add → Remote source**.
3. Add the source URL you need (you can connect **both at once** — the release and beta have different package names):

| SwiftKey version | Branch | URL for Morphe Manager |
|---|---|---|
| **Release `9.13.21.4`** (`com.touchtype.swiftkey`) | `main` | `https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json` |
| **Beta `9.13.22.5`** (`com.touchtype.swiftkey.beta`) | `beta` | `https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/beta/patches-bundle.json` |

4. Enable the **Offline GigaAM v4 voice input** patch and apply it to the original APK (**SwiftKey 9.13.21.4** for `main` or **SwiftKey Beta 9.13.22.5** for `beta`; `.apkm` bundles from APKMirror have to be merged into a single APK first with AntiSplit-M / APKEditor). Other patches in the bundle are optional and can be enabled one by one.
5. Install the resulting APK.
6. Open **SwiftKey Settings → GigaAM Voice Input (SwiftKey)**.
7. Download the model you need and select it in the settings.

Ready-made `.mpp` files are available in GitHub releases ([v0.7.27-gigaam-mods](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases/tag/v0.7.27-gigaam-mods) for release `9.13.21.4` and [v0.7.31-beta.4](https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases/tag/v0.7.31-beta.4) for beta `9.13.22.5`), or you can connect them directly as remote sources in Morphe Manager.

Ready-made APKs (release, clone and beta `9.13.22.5`, slim `arm64-v8a`, no stock Whisper and no extra language packs) and both `.mpp` files are on Yandex Disk ([folder with current builds](https://yadi.sk/d/JdJRbO2WQrChTQ)). The regular `com.touchtype.swiftkey` package is signed with its own key, so the official store version has to be removed before installing; the clone and the beta install alongside the original. x86 and x86_64 builds for emulators do not contain the GigaAM libraries (they are arm64 only), so offline dictation does not work in them.

Default selection in the 0.7.28 source catalog: Disable telemetry and tracking, Extra keyboard themes, Keep clipboard history forever, Layout Studio (visual layout editor), Legacy Arabic 123 layout, Offline GigaAM v4 voice input, Text editing panel, Theme Studio (live style.json editor), Toolbar settings.

The detailed guide is in [docs/INSTALL.md](docs/INSTALL.md).

## Which model to choose

| Model | Best for | Download size | Languages |
|---|---|---:|---|
| **GigaAM v4 (ONNX)** | Everyday speech, chats, notes (with punctuation) | about 247 MB | Russian, English |
| **GigaAM-Dev (GGUF)** | Development, commands, library names and mixed RU + EN speech (with punctuation) | about 255 MB | Russian, English |
| **GigaAM Ukrainian (ONNX CTC int8)** | Offline Ukrainian dictation (lowercase, no punctuation) | about 225 MB | Ukrainian |

Model weights are **not bundled in the APK**. The patch embeds the engines and libraries; the weights themselves are downloaded from Hugging Face right on the GigaAM settings screen. You can download any number of models and switch between them (or use RU/EN ↔ UK auto-switching by layout).

More about the models and their quirks: [docs/MODELS.md](docs/MODELS.md).

## APK size and contents

Ready-made builds are larger on disk than before, but take **no unpacked space in `/data`**:

- **Stock Microsoft Whisper is stripped (`assets/ggml-small-q4_1.bin`, −153 MB):** GigaAM does not use that built-in model at all.
- **Only `arm64-v8a` is kept:** native libraries for 32-bit and x86 CPUs (`armeabi-v7a`, `x86`, `x86_64`) are removed.
- **Native libraries `.so` are stored uncompressed (`STORED`) and 16 KB aligned; `resources.arsc` and key sounds `res/raw/fx_*` are stored too:** the manifest keeps the stock `extractNativeLibs="false"`, so Android maps the libraries straight from the APK instead of unpacking ~110 MB into internal storage. That is what caused "Not enough space" on phones with little free memory when the libraries were compressed. The APK itself is therefore ~171 MB (release `9.13.21.4`), and installing it needs roughly as much free space as the APK file.
- **Beta `9.13.22.5` strips extra bundled language packs (−101 MB):** only the `ru`, `en` and `uk` dictionaries are kept from the APKMirror universal bundle (other languages are downloaded by SwiftKey on demand).
- **GigaAM model weights are not in the APK** — they are downloaded separately in the GigaAM settings.

| Component inside the APK (`arm64-v8a`) | Size in the APK | What it is |
|---|---:|---|
| **SwiftKey core + resources and DEX** | ~45–50 MB | The keyboard itself, `resources.arsc`, bundled dictionaries (`ru`/`en`/`uk`), `assets` |
| **`sherpa-onnx` engine** (`libonnxruntime.so`, `libsherpa-onnx-*.so`, `libc++_shared.so`) | ~42 MB stored | Offline engine for `GigaAM v4 (ONNX)` and `GigaAM Ukrainian` |
| **`transcribe.cpp` engine** (`libtranscribe*.so`, `libggml*.so`) | ~58 MB stored | Offline engine for the technical `GigaAM-Dev (GGUF)` model (shares `libc++_shared.so` with sherpa-onnx) |
| **Theme, layout and sound assets** | ~30 MB | 66 extra themes, 29 custom layouts, iOS sounds |

All native libraries together take ~110 MB stored (and about 35 MB compressed); in a compressed build the system would unpack those ~110 MB into `/data` at install time.

## Dictation settings

- **Streaming** — text appears while you speak.
- **On stop** — speak with pauses, then tap the mic again and the finished text is inserted into the field.
- **When to stop the microphone (streaming)** — after 3 or 5 seconds of silence the mic turns off by itself. "Tap only" allows pauses until you stop manually. One recording is capped at 10 minutes.
- **Hold-to-talk dictation** — hold the mic, speak, release.
- **Ukrainian layout switching** requires the optional Ukrainian patch and downloaded model.

If the selected model is not downloaded, SwiftKey falls back to its built-in voice input.

For English dictation, first add English to SwiftKey's languages, then select it on the dictation panel. More on switching languages: [guide](docs/INSTALL.md#english-dictation).

## Other patches in the bundle

The base project is [M1zir/swiftkey-clipboard-patches](https://github.com/M1zir/swiftkey-clipboard-patches). From it come the toolbar, clipboard, Mac sync, cloud sign-in prompt, telemetry and Arabic layout patches:

- clipboard: history kept forever (enabled by default), pinned clips on top, Mac sync (SyncClipboard server on macOS: password import/export, HTTPS only with a pinned certificate);
- toolbar: editor for buttons and their order;
- privacy: disable telemetry and tracking;
- legacy Arabic 123 layout as a separate choice in Languages (enabled by default).

The v0.7.x release line (currently **v0.7.27-gigaam-mods**) also ports features from [gusruben/swiftkey-mods](https://github.com/gusruben/swiftkey-mods) (GPL-3.0, adapted to Morphe and SwiftKey 9.13.21.4):

- visuals: rainbow swipe trail, key press ripple, watermark key hints, hide space bar logo;
- input: two-finger swipe (Nintype, English only), the Capital I button;
- privacy: SDK-level tracking disable on top of disabling telemetry;
- misc: settings backup allowed (GigaAM models are excluded from backup), install alongside the original (clone), Mods settings screen.

Own additions on top of these bases:

- offline dictation **GigaAM v4 (ONNX)** ([Dmitriy-yiu](https://huggingface.co/Dmitriy-yiu/sherpa-onnx-nemo-transducer-punct-giga-am-v4-ru-en-2026-11-28)), **GigaAM-Dev (GGUF)** ([alesha-pro/GigaAM-Dev-GGUF](https://huggingface.co/alesha-pro/GigaAM-Dev-GGUF)) and **GigaAM Ukrainian (ONNX CTC int8)** — the main feature of the bundle; the Ukrainian model is repacked in [ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8](https://huggingface.co/ElectroUndead/sherpa-onnx-gigaam-ukrainian-ctc-int8) from [asfberlin/fast-ukrainian-asr](https://huggingface.co/asfberlin/fast-ukrainian-asr) (MIT) based on [salute-developers/GigaAM](https://github.com/salute-developers/GigaAM);
- RU/EN ↔ UK auto-switching by the current keyboard layout and protection against duplicate text in streaming mode;
- Microsoft sign-in without the browser check: bypasses the local browser preflight in SwiftKey on the regular package (does not work on the clone because of Microsoft's server, see "Limitations");
- 66 extra keyboard themes (including the tight black glossy `Black Glossy Tight` and themes from `Tanh`'s pack);
- extra symbols on layouts (RU and EN-US on long-press; layout files are M@D--->M@X's build on 4PDA, ported byte for byte);
- log export from the Mods settings screen;
- English UI and English patch names/descriptions.

In Morphe you can enable only the items you want. Original patch authorship is preserved in [licenses and credits](THIRD_PARTY_NOTICES.md).

## Limitations

- The patch targets **SwiftKey 9.13.21.4**. SwiftKey updates may need a new patch.
- After patching, the APK is signed with a different key and usually does not update an official installation in place.
- Models run locally, so they take phone storage and use the device CPU.
- Two-finger input works only on the English layout (the Nintype dictionary is English).
- On some firmwares the "back" button on the Mods settings screen may show the system "app isn't responding" dialog; Home works in that case, a fix is in progress.
- The Ukrainian model (`GigaAM Ukrainian`) recognises Ukrainian speech only and outputs lowercase text without punctuation (a limitation of the source `asfberlin/fast-ukrainian-asr` checkpoint). For Russian and English with punctuation use `GigaAM v4 (ONNX)` or `GigaAM-Dev (GGUF)`.
- Bundle `0.7.x` in `main` supports **SwiftKey 9.13.21.4**, branch `beta` (`0.7.11-beta.1`) supports **SwiftKey Beta 9.13.22.5**, and version `9.13.19.3` stays in branch `legacy/swiftkey-9.13.19.3` (bundle `0.6.0`).
- Extra symbols on the English layout are included in the patch files, but only the Russian one has been verified live: the test phone had a single language enabled.
- Clone (the "Install alongside the original" patch): Microsoft account sign-in does not work. Microsoft's server rejects the request before the password is entered (`redirect_uri` is not registered for the clone package `com.touchtype.swiftkey.modded`). Only the app owner can register such a URI, so this limitation is fundamental. On the regular `com.touchtype.swiftkey` package sign-in works with the browser check bypass patch.
- x86/x86_64 emulator builds: they have no GigaAM libraries (arm64 only), so GigaAM offline dictation does not work in them; use stock voice input or an arm64 image on the emulator.

## For developers

- [Building the patch](docs/BUILDING.md)
- [Validation and its limits](docs/VALIDATION.md)
- [Changelog](CHANGELOG.md)
- [Licenses and attribution](THIRD_PARTY_NOTICES.md)

## Support / Поддержка

If you find this project useful, you can support its development on Boosty:
[boosty.to/electroundead](https://boosty.to/electroundead)

Если проект оказался полезен, поддержать разработку можно на Boosty:
[boosty.to/electroundead](https://boosty.to/electroundead)

This project is not an official Microsoft, SwiftKey or Morphe product.
