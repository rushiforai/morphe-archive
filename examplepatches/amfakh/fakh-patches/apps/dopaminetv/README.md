# DopamineTV

Patches for **DopamineTV** (`com.dopaminetv`), version `1.0.9` (versionCode `13`), as an APK from the developer.

## Patches

Every patch is on by default. Morphe Manager lists them under **Feature**, **Premium** and **Privacy**.

| Category | Patch | What it does |
|---|---|---|
| Feature | Hide community and donation bar | Removes the Komunitas and Traktir buttons at the bottom of the player screen. |
| Feature | Hide watermark | Removes the DTV watermark shown in the bottom-left corner during playback. |
| Feature | Hide welcome popup | Removes the welcome and donation popup shown on startup. |
| Premium | Remove trial limit | Removes the trial countdown, so the app never asks for a donation to stay activated. |
| Privacy | Disable integrity check | Skips the Java and native anti-tamper checks and blanks the ADB/developer exposure header, so a patched build connects normally. |
| Privacy | Spoof device ID | Replaces the device ID the trial is bound to with a random per-install ID and sends a generic phone model in server requests, so a reinstall starts a fresh trial. |

## How it works

The app asks its own server (`/api/v1/license/status`) whether the device is subject to the trial. When the answer
says the trial is over, the app covers every screen with an activation screen and stops playing. The Remove trial
limit patch drops the `enforced` flag of that answer, so the server's trial countdown never reaches the app and the
activation screen never shows.

The trial itself is bound to a device ID the app derives from `Settings.Secure.ANDROID_ID`, with a fallback to a
hash of `Build.FINGERPRINT`, `BOARD`, `HARDWARE` and `MODEL`. The Spoof device ID patch replaces the derivation with
a random ID saved in the app's preferences (`fakh_device`), so a reinstall reads as a new device and the trial
starts over. Both patches together mean the app plays whether the server still remembers the device or not.
