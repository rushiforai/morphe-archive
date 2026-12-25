# Patches

> Generated from `patches-list.json` — **v1.3.1** (`main`) · **5 patches** across **3 apps** · back to [README](README.md)

---

## Projectivy Launcher (Android TV) (com.spocky.projengmenu)

**Supported versions:** `4.74`

| Patch | Details |
|---|---|
| **Fix icon pack for renamed apps** | Optional: uses the icon pack's art when its appfilter still names an old package or activity (CloudStream, GeForce NOW). Off by default because it switches those two cards from their colourful banners to the pack's tinted artwork. |
| **Fix theme preset import** | Fixes importing appearance presets (Settings &gt; Appearance &gt; Themes &gt; Import), which fails with an error because the appearance decryptor uses a wrong key-material offset. |
| **Unlock Premium** | Unlocks premium features by bypassing the native check and keeping the app's premium feature gates unlocked. |

---

## Rossmann (de.rossmann.app.android)

**Supported versions:** `5.11.1`

| Patch | Details |
|---|---|
| **Auto claim coupons** | Activates eligible coupons as they load, including in the Coupons tab, and notifies you when Rossmann confirms activation. |

---

## Speexx (com.speexx.speexxapp)

**Supported versions:** `45.12.0`

| Patch | Details |
|---|---|
| **Auth cookie** | Signs the embedded Speexx portal in automatically by setting the AUTHENTICATION_TOKEN cookie before the WebView loads.<br><sub>Options: Authentication token, Cookie expiry</sub> |

---
