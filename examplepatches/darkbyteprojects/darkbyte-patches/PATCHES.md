# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **7 patches** across **2 apps** · back to [README](README.md)

---

## Dainik Bhaskar (com.ak.ta.dainikbhaskar.activity)

**Supported versions:** `17.3.0`

| Patch | Details |
|---|---|
| **Disable ads and trackers** | Disables Firebase Analytics, Mixpanel, Comscore, Facebook SDK, Bhaskar analytics tracking, and non-DB API telemetry. |
| **Remove Screenshot Detection** | Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks. |
| **Unlock premium** | Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed. |

---

## Divya Bhaskar (com.ak.ta.divya.bhaskar.activity)

**Supported versions:** `17.2.0`

| Patch | Details |
|---|---|
| **Disable ads and trackers** | Disables Firebase Analytics and Crashlytics, Mixpanel, Comscore, Facebook SDK, Bhaskar tracking, app event telemetry, and banner/AdManager ad loading. |
| **Remove Screenshot Detection** | Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks. |
| **Restore notifications** | Spoofs the original signing certificate SHA-1 and package name in Firebase Installations requests and normalizes the default notification channel so push notifications work after re-signing. |
| **Unlock premium** | Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed. |

---
