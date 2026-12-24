# Patches

> Generated from `patches-list.json` — **v1.0.2** (`main`) · **3 patches** across **1 app** · back to [README](README.md)

---

## Hindu Calendar - Drik Panchang (com.drikp.core)

**Supported versions:** `2.6.7`

| Patch | Details |
|---|---|
| **Disable PairIP checks** | Disables PairIP signature verification, the Play license check entry points and the PairIP startup program. Required for the re-signed patched app to start; enable it together with the other patches. |
| **Remove ads** | Disables the ads SDK initialization and banner, native and interstitial ads; removes ad permissions. |
| **Remove telemetry** | Disables Firebase Crashlytics reporting, Analytics screen reporting and the measurement, sessions and data-transport upload components; removes the install-referrer permission. Firebase initialization is kept so FCM push reminders keep working. |

---
