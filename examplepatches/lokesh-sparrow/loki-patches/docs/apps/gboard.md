<!-- HEADER_START -->
# <img src="../../assets/icons/com.google.android.inputmethod.latin.png" width="36" height="36" align="top" alt=""> Gboard

![version](https://img.shields.io/badge/version-18.8.4.1022711984--release--arm64--v8a-2563eb?style=for-the-badge&labelColor=0d1117) ![patches](https://img.shields.io/badge/patches-7-14b8a6?style=for-the-badge&labelColor=0d1117) ![file](https://img.shields.io/badge/file-APKM-0ea5e9?style=for-the-badge&labelColor=0d1117) ![menu](https://img.shields.io/badge/menu-Loki%20Patches%20in%20the%20app%20list-6e7681?style=for-the-badge&labelColor=0d1117)

[← All apps](../../README.md#apps)&nbsp;&nbsp;•&nbsp;&nbsp;`com.google.android.inputmethod.latin`&nbsp;&nbsp;•&nbsp;&nbsp;[v3.12.0](https://github.com/lokesh-sparrow/loki-patches/releases/tag/v3.12.0)

**🎯 Supported versions:** `18.8.3.1022711984-release-arm64-v8a` · `18.8.4.1022711984-release-arm64-v8a`
<!-- HEADER_END -->

## Features

| Feature | What you get |
|---|---|
| ✨ **Pixel features (Gboard)** | Undo, grammar check, Scan Text, Writing Tools and Rambler voice typing switched on, as on a Pixel; Gboard alone reports a Pixel 9 Pro to Google |
| 🎨 **Pixel look (Gboard)** | Rounded pill keys, the Google Sans type face and bigger emoji |
| 📋 **Clipboard history (Gboard)** | Unpinned clips kept 1 hour up to 24 hours, 7 days, 30 days or forever (slider in Gboard's clipboard settings); up to 500 recent clips shown instead of 5, with a search button; one copy stays one clip; copied passwords still deleted after 1 hour |
| 🕶️ **Incognito (Gboard)** | Incognito in the apps you pick, or in every app (both off by default; Gboard turns voice typing and Rambler off in incognito) |
| 🎙️ **Rambler auto-stop (Gboard)** | Rambler stops after 3, 5, 10 or 20 silent seconds (off by default) |
| 🔏 **Signature check (Gboard)** | Gboard treats the patched copy as Google's own build |
| 📦 **Install next to the original (Gboard)** | Installs as a second keyboard (package + `.loki`); the Gboard on your phone stays |

## How-to

### Use the patched keyboard

- After installing, open Settings → Keyboards (or tap **Select input method** in the patched Gboard's setup) and pick **Gboard (Loki)**.

### Open the Loki Patches menu

- Open **Loki Patches** from the app list → **Keyboard**.

### Notes

- Nothing is uninstalled. The original Gboard keeps working and you can switch back at any time.
- Writing Tools and Rambler use Google's normal servers, the same ones a Pixel uses. Whether Google answers a patched copy is up to Google.
- Scan Text needs a camera.
- Built for arm64.

## Patches

<!-- PATCHES_START -->
| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|---|---|---|
| **Clipboard history (Gboard)** | Keeps clips up to 30 days or forever, shows and searches up to 500, and removes trackers from copied links. Copied passwords still go after 1 hour. |  |
| **Incognito (Gboard)** | Keeps incognito on in the apps you pick, or in all apps: nothing typed there is learned or saved. Off to start. Voice typing is off in incognito. |  |
| **Install next to the original (Gboard)** | Installs as a separate keyboard next to the Gboard that came with the phone, under a name of your choosing. | • App name<br>• Show in the app drawer |
| **Pixel features (Gboard)** | Grammar check, Scan Text, Writing Tools and Rambler voice typing, as on a Pixel. Gboard reports a Pixel 9 Pro to Google (a switch turns this off). |  |
| **Pixel look (Gboard)** | Rounded keys, the Google Sans type face and bigger emoji in the candidate strip, as on a Pixel. Only how the keyboard draws itself changes. |  |
| **Rambler auto-stop (Gboard)** | Rambler stops by itself after 3, 5, 10 or 20 seconds of silence. Off until you pick a time. |  |
| **Signature check (Gboard)** | Tells Gboard it is Google's own build, so the Pixel-only features reach a patched copy. Only Gboard's check about itself is answered. |  |
<!-- PATCHES_END -->

Open **Loki Patches** from the app list or from the **Loki Patches** row in Gboard's own Settings (under Theme). The Keyboard page has the switches and **Back up / Restore learned words**: a zip with the words Gboard learned from your typing and your personal dictionary.
