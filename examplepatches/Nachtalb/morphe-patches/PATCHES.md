# Patches

> Generated from `patches-list.json` — **v1.0.0** (`main`) · **3 patches** across **1 app** · back to [README](README.md)

---

## TrueNAS Companion (com.ilytysm.truenas)

**Supported versions:** `1.0`

| Patch | Details |
|---|---|
| **Disable Play license check** | Removes the Google Play license check, which blocks the app with a "Get this app from Play" screen when the patched app is not installed by the Play Store. |
| **Disable backup** | Keeps the app data, including the saved API key, out of cloud backups, device-to-device transfers and adb backups. |
| **Encrypt API key** | Stores the TrueNAS API key encrypted with an Android Keystore key instead of as plain text. A key that is already saved is encrypted on the next start. |

---
