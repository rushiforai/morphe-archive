## Source preview: 0.7.28

- Edit layouts in Layout Studio, import JBak2 XML or ZIP files and preview keys. Theme Studio edits keyboard styles.
- Use Mod settings to back up settings, test the keyboard and adjust Liquid Glass. If the glass effect does not appear immediately, close and reopen the keyboard.
- Select **Keys Cafe effects** for touch and swipe animations. **iOS key sounds** changes sounds only.
- Select **GigaAM Ukrainian** alongside offline voice input to enable the Ukrainian model, download controls and layout switching. Punctuation depends on the model.
- Extra keyboard themes keeps 9 stock themes and adds 66. Each ID appears once, including `Darkness_Transparent`.

## Archived post (previous catalog)

# SwiftKey + GigaAM: offline dictation and mods

A patch for Microsoft SwiftKey 9.13.21.4 with three local GigaAM models:

- GigaAM v4 ONNX (about 247 MB) for regular Russian and English speech;
- GigaAM-Dev GGUF (about 255 MB) for technical terms and mixed RU + EN speech;
- GigaAM Ukrainian ONNX CTC int8 (about 225 MB) for Ukrainian speech with RU/EN ↔ UK auto-switching by the keyboard layout.

The patch includes long dictation, hold-to-talk, model selection and settings inside SwiftKey Settings (**SwiftKey Settings → GigaAM Voice Input (ONNX / GGUF)**). The stock 153 MB Microsoft Whisper model is stripped automatically. Model weights are downloaded separately to the phone.

In total the bundle has **19 public patches** (5 enabled by default):

- **67 extra keyboard themes** (including the tight black glossy `Black Glossy Tight` and `Tanh`'s pack);
- **29 custom layouts** as separate entries (they do not replace the stock ones: `Kirhe` as single `RU`/`EN` and paired `RU+EN`/`EN+RU`, regular and with arrows by the space bar, `Jazzuri`, `Kureichyk`, `Llerik`, `4-row`, and the rest of the variants with `<` `>` arrows by the space bar) + **runtime `.json`/`.zip` layout import** in Mod settings without rebuilding the APK;
- **iOS key sounds** ("Blip" profile);
- clipboard: history kept forever, pinned items on top, optional Mac sync;
- toolbar editor and the Mods settings screen with log export;
- disabling telemetry and the cloud sign-in prompt, Microsoft sign-in without the browser check (does not work on the clone: Microsoft's server does not register the clone package's `redirect_uri`);
- extra long-press symbols on Russian and English layouts (RU: С → «», П → — and so on; EN similarly);
- visuals and input: rainbow swipe trail, press ripple, numeric hint watermarks, Capital I, two-finger input (EN only), legacy Arabic 123 layout, install alongside the original (clone).

Device-language mod UI (Russian for RU/UK/BE, Spanish for ES, English for all other locales). The current `main` branch builds bundle **0.7.25** for SwiftKey 9.13.21.4, and `beta` builds **0.7.25-beta.1** for SwiftKey Beta 9.13.22.5; bundle 0.6.0 for 9.13.19.3 is kept in branch `legacy/swiftkey-9.13.19.3`.

Morphe Manager source (Remote source → URL):

```text
https://raw.githubusercontent.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/main/patches-bundle.json
```

Ready MPP: https://github.com/ElectroUndead/SwiftKey-GigaAM-Offline-Voice/releases/latest

Ready APKs (regular package and clone, ~171 MB) and the current `.mpp` on Yandex Disk: https://yadi.sk/d/JdJRbO2WQrChTQ
