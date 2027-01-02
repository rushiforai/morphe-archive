# Patches

> Generated from `patches-list.json` — **v1.4.2** (`main`) · **14 patches** across **5 apps** · back to [README](README.md)

---

## AdGuard (com.adguard.android)

**Supported versions:** `4.16.3`

| Patch | Details |
|---|---|
| **Indefinite pause duration** | Adds an indefinite duration to AdGuard's pause menu. |

---

## AttaPoll (com.requapp.requ)

**Supported versions:** `6.6.3`

| Patch | Details |
|---|---|
| **AttaPoll local VPN detection** | Changes local VPN status checks in AttaPoll and AppsFlyer for AttaPoll 6.6.3. Server-side checks may still apply. Use Morphe patches. Doesn't work alone. Google sign-in won't work, tried microgre - didnt work; use email sign-in instead |

---

## BeFriend (com.guppir.swipr)

**Supported versions:** `11.7.3`

| Patch | Details |
|---|---|
| **Bypass PairIP license check** | Skips the PairIP check that requires the app to be installed by the Play Store. |
| **Hide online status and read receipts** | Stops the app from sending read receipts and forces the "show online status" profile setting off, so other users never see you as online or see that you read their messages. |
| **MicroG support** | Replaces Google Play services with MicroG, allowing Google sign-in without the Play Store version of the app. |
| **Unlock BeFriend+ and BeFriendX** | Unlocks all subscription features, including BeFriend+ and BeFriendX. |
| **Upload photo for pose verification** | Replaces the live camera capture in the pose verification step with a photo picker, so an existing image can be uploaded instead of taking a new picture. |

---

## purp (com.hubolabs.hubo)

**Supported versions:** `8.0.2`

| Patch | Details |
|---|---|
| **Bypass face verification** | Skips the video face scan required while creating an account. |
| **MicroG support** | Replaces Google Play services with MicroG, allowing Google sign-in without the Play Store version of the app. |

---

## Redact (dev.redact.app)

**Supported versions:** `0.27.1`

| Patch | Details |
|---|---|
| **Bundled local runtime and modules** | Installs the local Hermes runtime, platform HBC modules, and local-redact assets so the app does not download them. |
| **Discord Leave servers** | Adds Leave servers to Discord New cleanup Scope using the native cleanup-v3 workflow. |
| **Local helper classes** | Merges LocalMode and Discord helper classes, initializes them, and serves Redact assets locally. |
| **Local premium and Play license** | Uses local ULTIMATE mapping, skips Play license checks, and keeps subscription gates local. |
| **Local profile and startup** | Creates a device-local profile, skips Redact login, and marks the bundled runtime COMPLETED. |

---
