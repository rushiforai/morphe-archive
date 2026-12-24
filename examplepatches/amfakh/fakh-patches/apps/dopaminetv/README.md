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
