# Hayul Patches

[Korean](README.md) · **English**

Hayul Patches is a set of Morphe patches that lets KakaoTalk (`com.kakao.talk`) and Termux (`com.termux`) share an Android user ID (UID).
It supports only these two apps and uses `patcher.dex` from [ye-seola/Hayul](https://github.com/ye-seola/Hayul).

[Add this source to Morphe](https://morphe.software/add-source?github=huni-ee/hayul-patches)

To add the source manually, enter `https://github.com/huni-ee/hayul-patches` in Morphe Manager.

## Required patches

Apply all three patches to both apps. The names below match the labels in Morphe Manager.

| Patch | What it does |
|---|---|
| Provide Original app certificate | Saves the app's original signing certificate in the patched APK. |
| Spoof app signature | Returns the original signing certificate when the app checks its own signature. |
| Add shared user ID | Gives both apps the same UID so they can access each other's data. |

## Supported apps and versions

<!-- PATCHES_START EXPANDED -->

> **[v1.0.0](https://github.com/huni-ee/hayul-patches/releases/tag/v1.0.0)** · `main` · [PATCHES.md](PATCHES.md)

| # | App | Patches | Supported version | Package |
|---|---|---|---|---|
| 1 | [**KakaoTalk**](PATCHES.md#kakaotalk-comkakaotalk) | 3 | `11.0.0`, `11.0.1`, `11.0.2`, `11.0.3`, `11.1.0`, `11.1.1`, `11.1.2`, `11.2.0`, `11.2.1`, `11.2.2`, `11.3.0`, `11.3.1`, `11.3.2`, `11.4.0`, `11.4.1`, `11.4.2`, `25.2.0`, `25.2.1`, `25.3.0`, `25.3.5`, `25.4.0`, `25.4.1`, `25.4.2`, `25.4.3`, `25.5.1`, `25.6.0`, `25.6.1`, `25.6.2`, `25.6.5`, `25.6.6`, `25.7.0`, `25.7.1`, `25.7.2`, `25.7.3`, `25.8.1`, `25.8.2`, `25.8.3`, `25.9.0`, `25.9.1`, `25.9.2`, `25.10.0`, `25.10.1`, `25.11.0`, `25.11.1`, `25.11.2`, `26.1.0`, `26.1.1`, `26.1.2`, `26.1.3`, `26.2.0`, `26.2.1`, `26.2.2`, `26.3.0`, `26.3.1`, `26.3.2`, `26.4.0`, `26.4.1`, `26.4.2`, `26.5.1`, `26.5.2`, `26.5.3`, `26.6.0`, `26.6.1`, `26.6.2`, `26.6.3`, `26.7.0`, `26.7.1`, `26.7.2`, `26.8.0`, `26.8.1`, `26.8.2`, `26.8.3`, `26.9.0`, `26.9.1`, `26.9.2`, `26.10.0`, `26.10.1`, `26.10.2` | [`com.kakao.talk`](https://play.google.com/store/apps/details?id=com.kakao.talk) |
| 2 | [**Termux**](PATCHES.md#termux-comtermux) | 3 | `googleplay.2025.01.18`, `googleplay.2025.10.05`, `googleplay.2026.01.07`, `googleplay.2026.02.11`, `googleplay.2026.06.21`, `googleplay.2026.10.09` | [`com.termux`](https://play.google.com/store/apps/details?id=com.termux) |

<!-- PATCHES_END -->

## Before installing

**Sign both patched APKs with the same key so the apps can share a UID.**

Patching changes each app's UID and signature, so you may be unable to install a patched APK over an existing installation. **Uninstalling an app also deletes its data.** Back up any data you need first.

Existing Termux plugins such as Termux:API are unsupported because they have different UID group and signing requirements.

## Differences from the original Hayul

These patches leave the device manufacturer, model, and `PRODUCT` values unchanged and do not hook the WebView service.
The PackageManager hook returns the original signing certificate only when an app queries its own package. Signatures for other packages, including the WebView provider, stay unchanged.

## Building

See the [Morphe development environment guide](https://github.com/MorpheApp/morphe-patcher/blob/main/docs/2_1_setup.md#-prepare-the-environment) for build prerequisites.

## Sources and related tools

- [HayulBasicStub](https://github.com/ye-seola/HayulBasicStub)
- [SigKill](https://github.com/xxxyanchenxxx/SigKill)
- [Morphe Patcher](https://github.com/MorpheApp/morphe-patcher)
