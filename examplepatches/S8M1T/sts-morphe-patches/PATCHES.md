# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **7 patches** across **1 app** · back to [README](README.md)

---

## Slay the Spire (com.humble.SlayTheSpire)

**Supported versions:** `2.6.1`

| Patch | Details |
|---|---|
| **Complete offline mode** | Removes Google Play Games, Play Store licensing, and network permissions/components so the game runs 100% offline with zero startup delay.<br><sub>Options: Remove network &amp; Play Store permissions</sub> |
| **Custom save file location** | Redirects saves, preferences, and run history to a user-accessible folder (default: Documents/SlayTheSpire) instead of restricted Android/data storage.<br><sub>Options: Save folder path, Migrate existing saves automatically, Always show folder dialog on launch, +1 more</sub> |
| **Enable split-screen / multi-window** | Enables android:resizeableActivity in the manifest and stops Dialog.disableMultiWin() from turning off system multi-window.<br><sub>Options: Unlock screen orientation</sub> |
| **Extend text &amp; seed input length** | Raises the 32-character cap on Android text entry dialogs (for longer seeds or save names).<br><sub>Options: Max character limit</sub> |
| **Forward BetaLog to Logcat** | Routes BetaLogging.BetaLog(tag, message) to android.util.Log.d so Java-side diagnostics appear in adb logcat. |
| **Offline Daily Climb** | Fixes Daily Climb offline by using the device UTC clock (or an optional spoofed date) instead of querying AWS.<br><sub>Options: Always use device clock, Spoof Daily Climb date (YYYY-MM-DD)</sub> |
| **Remove PDALIFE bloat** | Deletes unused PDALIFE native library, asset payloads, and com.android.support mod-menu classes. |

---
