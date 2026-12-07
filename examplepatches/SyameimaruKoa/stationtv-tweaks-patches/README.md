# StationTV Tweaks

Patches for the PIX-DT300N Android StationTV app (`jp.pixela.px02.stationtv.localtuner.full.app`, supported version `2.0028-r47276`).

Add this patch source to Morphe Manager on your Android device:

<a href="https://morphe.software/add-source?github=SyameimaruKoa/stationtv-tweaks-patches&name=StationTV+Tweaks">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Or manually add this repository URL to Morphe Manager: `https://github.com/SyameimaruKoa/stationtv-tweaks-patches`

## Patches

See [PATCHES.md](PATCHES.md) for the full generated list. In short:

Default on:

- **Allow screenshots** — Removes the FLAG_SECURE flag so playback screens can be captured.
- **Allow dGuide cooperation** — Controls dGuide intent cooperation independently of PIXELA transmissions.
- **Block PIXELA transmissions** — Stops viewing ranking and syslog transmissions to PIXELA servers.
- **Clarify setting descriptions** — Rewrites unclear stock setting descriptions and labels in plain Japanese.
- **Disable reservation background services** — Stops the reservation receiver so the app does not start resident processes at boot.
- **Disable web browser** — Disables the built-in web browser (button, settings and split view).
- **Enable debug displays** — Shows the antenna intensity debug display.
- **Ignore external display** — Reports that no external display is connected so playback keeps running.
- **Relax while-watching restrictions** — Keeps TV volume control active when other audio is playing.
- **Shorten reception refresh** — Shortens reception level refresh intervals.

Default off:

- **Enable file logging** — Forces app logging on and writes logs to files/Logger.
- **Relax shutdown limits** — Relaxes battery, memory and tuner timeout limits.
- **Retain original signature** — Keeps the original signature blocks for apps that read their own certificate.

## Build

Java 21 is required.

```bash
./gradlew buildAndroid
```

The bundle is written to `patches/build/libs/patches-*.mpp`.

## Notes

- Recording cannot be enabled by a patch: in this build the native recording engine is a stub with no implementation, so there is no recording patch.
- Config patches edit `assets/app_settings.dat`: existing values are replaced, and keys are added only when missing.
- Do not commit original APKs, keys, logs or recordings.
