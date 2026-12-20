# Patches

> Generated from `patches-list.json` — **v1.3.0** (`main`) · **8 patches** across **2 apps** · back to [README](README.md)

---

## Phone by Google (com.google.android.dialer)

**Supported versions:** `Any version (experimental)`

| Patch | Details |
|---|---|
| **Enable call recording** | Bypasses Phone by Google's country and location gates so the built-in call recorder is offered and usable in any location. This does not upload recordings anywhere; they stay on the device. Recording calls is regulated in many places, so check what is allowed where you live before using it. |
| **Fix cloned DroidGuard crash** | Stops Google Phone clones from crashing with a DroidGuard package-verification SecurityException after starting a call. Use this when patching a renamed/cloned Phone package on a non-rooted device. |
| **Remove call recording announcements** | Replaces the spoken start and stop call-recording announcements with silence. Recording availability and the Record button are unchanged. Recording calls is regulated in many places, so check what is allowed where you live before using it. |

---

## Reolink (com.mcu.reolink)

**Supported versions:** `4.65.4.20261130`

| Patch | Details |
|---|---|
| **Fix PiP after lock** | Keeps the PiP stream alive when the screen is locked and makes the expand button reopen the live player after unlocking, instead of dismissing the window. |
| **Hide Cloud Events** | Removes the Cloud Events button and its notification dot from the live view bottom bar. Cloud recording itself is untouched; this only removes the shortcut. |
| **Hide Tap to Talk** | Removes the large Tap to Talk microphone and label from the live view. Two-way audio is not otherwise changed. |
| **Hide alarm bell** | Removes the manual-alarm bell button from the PlayerV2 live view top bar. |
| **Keep awake in PiP** | Prevents the screen from timing out while the picture-in-picture window exists. |

---
