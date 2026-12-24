# Yandex Weather Morphe Patches

[Morphe](https://morphe.software) patches for **Yandex Weather** (`ru.yandex.weatherplugin`).

[![Add to Morphe Manager](.github/assets/add-to-morphe.svg)](https://morphe.software/add-source?github=relationblip/yandex-weather-patches)

## Patches

| Patch | Description | Default |
| :--- | :--- | :---: |
| **Remove ads** | Removes banner ads on the main screen and precipitation map, trims extra spacing above the "About Meteum" button, and resolves permission conflicts with other Yandex apps. | ✅ |
| **Fix login** | Uses an isolated Yandex Passport account type so login works alongside official Yandex apps. | ✅ |

Full auto-generated patch list: [PATCHES.md](PATCHES.md)

## Usage

1. Tap **Add to Morphe Manager** above (or add `relationblip/yandex-weather-patches` manually in Morphe Manager).
2. Select the **Yandex Weather** APK and apply the patches.
3. Uninstall the original app if prompted (signature mismatch) and install the patched APK.

> **Note:** Because the patched app uses an isolated account type, you will need to sign in with your credentials or one-time code rather than one-tap SSO from other Yandex apps.

## Disclaimer

This project was vibe-coded with AI (**Gemini Neon**) for personal use. It is not affiliated with Yandex. Use at your own risk.