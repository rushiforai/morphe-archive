**English** | [Русский](README.ru.md)

# Nyandex

[![Total downloads](https://img.shields.io/github/downloads/Ser1-1y/nyandex/total?label=downloads)](https://github.com/Ser1-1y/nyandex/releases)
[![Latest release downloads](https://img.shields.io/github/downloads/Ser1-1y/nyandex/latest/total?label=latest%20release)](https://github.com/Ser1-1y/nyandex/releases/latest)

> [!WARNING]
> **Nyandex is fully vibe-coded.** All of the actual coding work has 
> been done by AI.

Yandex Music and Yandex Keyboard patches for [Morphe](https://morphe.software).

Yandex Music:
- Uncensored tracks restored with F_ckCensor
- A tab with every removed and changed song (switched on in the settings)
- Lyrics from LRCLIB
- Material You theme
- Hideable bottom bar tabs
- Haptic feedback
- Discord RPC
- The cover pulses to the beat
- An in-app settings page
- Telemetry removal

Yandex Keyboard:
- Telemetry removal
- Online features you can switch off one by one
- Hidden promo
- Deleting downloaded themes

Nyandex is not affiliated with Yandex or Morphe.

## How to use

Add to Morphe Manager as a patch source:

<a href="https://morphe.software/add-source?github=Ser1-1y/nyandex">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

- Keep **Spoof app signature** enabled.
  Without it Yandex ID login fails with "application signature mismatch".
- After patching, Nyandex options are in Music: **Settings → Nyandex → Nyandex Settings**.

### Supported versions

| App | Versions |
|---|---|
| Yandex Music (`ru.yandex.music`) | `2026.11.1 #171gpr`, `2026.11.2 #172.1gpr`, `2026.12.1 #176gpr` |
| Yandex Keyboard (`ru.yandex.androidkeyboard`) | `132.6`, `132.9` |

Only those versions are tested on.

## Patches

<!-- PATCHES_START EXPANDED -->
> **[v1.18.0](https://github.com/Ser1-1y/nyandex/releases/tag/v1.18.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**34 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Yandex Keyboard**](PATCHES.md#yandex-keyboard-ruyandexandroidkeyboard) | 15 | `132.6`, `132.9` | [`ru.yandex.androidkeyboard`](https://play.google.com/store/apps/details?id=ru.yandex.androidkeyboard) |
| 2 | [**Yandex Music**](PATCHES.md#yandex-music-ruyandexmusic) | 19 | `2026.11.1 #171gpr`, `2026.11.2 #172.1gpr`, `2026.12.1 #176gpr` | [`ru.yandex.music`](https://play.google.com/store/apps/details?id=ru.yandex.music) |
<!-- PATCHES_END -->

## Notes

- **Custom Lyrics** come from [LRCLIB](https://lrclib.net), a free community database.
- **F_ckCensor** replaces the audio and titles of censored tracks and restores removed ones from the [F_ckCensor](https://github.com/S4YN3X/F_ckCensor) list; replaced tracks are marked with an octagon, or with the Nyandex logo if the branding patch is applied.
- **Censorship tab**: a bottom bar button with every song from that list. Switch it on in Settings -> Nyandex settings -> Bottom bar; it also needs the hide tabs patch.
- **Clean share links** removes `utm_*` and `ref_id` from shared and copied links.
- **Monet** theme for Android 12+.
- **Hide tabs** from the Bottom bar (Settings -> Nyandex settings).
- **Hide promo** blocks, Plus offers and banners (Settings -> Nyandex settings).
- **Haptic feedback** adds a short vibration to taps on buttons and tabs, long presses and
  pull-to-refresh. You can configure what triggers the vibrations in Nyandex settings.

### Yandex Keyboard

- **Online features**: with all patches on, the keyboard doesn't access the network at all, because the app loses its internet permission.
- **Delete themes**: removes themes downloaded by accident.

## Building

Requirements: JDK 17 or newer and the Android SDK (`ANDROID_HOME`).

```bash
./gradlew :patches:buildAndroid
```

### Tests

```bash
YM_APK=/path/to/stock/base.apk ./gradlew :patches:test --rerun
YK_APK=/path/to/keyboard/base.apk ./gradlew :patches:test --tests '*YandexKeyboardPatchApplyTest*' --rerun
```

## License

GPLv3, see [LICENSE](LICENSE). Built from the
[Morphe patches template](https://github.com/MorpheApp/morphe-patches-template); see
[NOTICE](NOTICE) for the Morphe project's name restriction. «Подменить подпись приложения» uses
the signature spoof of the Morphe patches library.
