# Patches

> Generated from `patches-list.json` — **v1.2.1** (`main`) · **7 patches** across **1 app** · back to [README](README.md)

---

## Nusuk (com.moh.nusukapp)

**Supported versions:** `17.8.2`

| Patch | Details |
|---|---|
| **Disable analytics** | Stops analytics and telemetry collection from Firebase Analytics, Crashlytics, ContentSquare/Heap, Facebook AppEvents and Adjust while keeping the app and Facebook Login working. |
| **Disable calendar permission sheet** | Hides the in-app calendar permission bottom sheet prompt. |
| **Disable exact alarm prompt** | Prevents Nusuk from redirecting to Android exact alarm or app info settings on every launch. |
| **Disable notification permission prompt** | Prevents Nusuk from repeatedly prompting to enable notifications on launch. |
| **Disable permission required sheet** | Hides the "Permission Required" bottom sheet prompting to open Settings. |
| **Disable root detection** | Forces Nusuk's root/device check to report an unrooted device and neutralizes the AppProtectionGuard block actions. |
| **Google login via MicroG** | Routes Nusuk's Google sign-in through Morphe MicroG RE 8.0+ (app.morphe.android.gms) instead of Google Play Services. |

---
