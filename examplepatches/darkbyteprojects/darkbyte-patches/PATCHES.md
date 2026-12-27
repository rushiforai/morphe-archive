# Patches

> Generated from `patches-list.json` — **v1.8.0** (`main`) · **16 patches** across **6 apps** · back to [README](README.md)

---

## CREX (in.cricketexchange.app.cricketexchange)

**Supported versions:** `26.12.05`

| Patch | Details |
|---|---|
| **MicroG support** | Redirects Google Play Services and Credential Manager to Morphe MicroG (or a custom GmsCore vendor group ID) so Google Sign-In works on re-signed builds.<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Unlock Premium** | Unlocks fancode 5-minute stream limit and removes ads. |

---

## Dainik Bhaskar (com.ak.ta.dainikbhaskar.activity)

**Supported versions:** `17.4.0`

| Patch | Details |
|---|---|
| **Disable ads and trackers** | Disables Firebase Analytics, Mixpanel, Comscore, Facebook SDK, Bhaskar analytics tracking, and non-DB API telemetry. |
| **Remove Screenshot Detection** | Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks. |
| **Unlock Premium** | Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed. |

---

## Divya Bhaskar (com.ak.ta.divya.bhaskar.activity)

**Supported versions:** `17.4.0`

| Patch | Details |
|---|---|
| **Disable ads and trackers** | Disables Firebase Analytics and Crashlytics, Mixpanel, Comscore, Facebook SDK, Bhaskar tracking, app event telemetry, and banner/AdManager ad loading. |
| **Remove Screenshot Detection** | Removes FLAG_SECURE (blank screen in screen mirroring) and disables screenshot detection callbacks. |
| **Restore notifications** | Spoofs the original signing certificate SHA-1 and package name in Firebase Installations requests and normalizes the default notification channel so push notifications work after re-signing. |
| **Unlock Premium** | Unlocks e-paper access on login, unlock full news and video without login and adds manual premium switching in news feed. |

---

## HabitKit (com.roehl.habitkit)

**Supported versions:** `1.19.5`

| Patch | Details |
|---|---|
| **MicroG support** | Redirects Google Play Services and Credential Manager to Morphe MicroG (or a custom GmsCore vendor group ID) so Google Sign-In works on re-signed builds — needed for HabitKit's Google Drive backup/restore.<br><sub>Options: GmsCore vendor group ID, Original signing certificate SHA-1</sub> |
| **Unlock Premium** | Unlocks lifetime subscription. |

---

## Hindu Calendar (com.alokmandavgane.hinducalendar)

**Supported versions:** `9.4.0`

| Patch | Details |
|---|---|
| **Disable ads and trackers** | Removes ads and restores reminder receivers for Hindu Calendar. |

---

## Samsung Capture (com.samsung.android.app.smartcapture)

**Supported versions:** `6.2.12` `6.2.44.29`

| Patch | Details |
|---|---|
| **Change package name** | Installs next to Samsung's own Samsung Capture on Galaxy phones (One UI Core).<br><sub>Options: Package name</sub> |
| **Disable share one app toggle** | Adds a toggle to disable Android default picker's 'Share one app' option to set 'Share entire screen' option as a default. |
| **Enable non-One UI ROM support** | Makes Samsung Capture's screen recorder and editor usable on non-One UI ROMs. |
| **Unlock selfie camera** | Unlocks the selfie camera button on the screen recording floating toolbar. |

---
