# RailOne Patches

Morphe patch bundle for **RailOne** / Aikyam (`org.cris.aikyam`), the Indian Railways passenger
app by CRIS.

## Usage

Tap the button to add RailOne Patches as a patch source in Morphe Manager:

<a href="https://morphe.software/add-source?github=VipinVIP/railone-patches">
  <img src="docs/images/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Then patch RailOne:
1. Tap the RailOne app icon in Morphe
2. Download the original APKM file from APKMirror. Do _not_ unsplit or modify the file, Morphe patches APKM directly
3. Wait for patching to complete, install

## Supported version

**RailOne 2.1.86**, the current Play Store release. Older versions are not supported: the app
prompts to update and will not run until you do.

## Patches

| Patch | Description |
|---|---|
| **Disable native security SDK** | Stops the app closing itself on a patched build. |
| **Disable device-integrity checks** | Lets phone-number login work. |
| **Bypass USB-debugging detection** | Lets the app run with USB debugging or developer options on. |
| **Bypass signature verification** | Accepts a patched build. |
| **Bypass rjsniffer ADB check** | Keeps the app's background process running with USB debugging on. |
| **Allow screenshots** | Lets you take screenshots and screen recordings. |
| **Hide screenshot detection** | Stops the app noticing screenshots and screen recordings. |
| **Monochrome icon support** | Lets Material You launchers tint the icon. |

All eight are enabled by default.

## License

GPL-3.0 - see [LICENSE](LICENSE) and [NOTICE](NOTICE). Independent project: not affiliated with,
endorsed by, or authored by the Morphe project.
