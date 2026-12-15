# Patches

> Generated from `patches-list.json` — **v1.1.1** (`main`) · **5 patches** across **2 apps** · back to [README](README.md)

---

## 360° online 2.0 (de.degener.clicklearn.forms)

**Supported versions:** `25.2.9`

| Patch | Details |
|---|---|
| **Allow portrait orientation** | Removes the landscape lock of the app, so it rotates with the device and can be used in portrait. |
| **Portrait question filter layout** | Shows the tiles of the question filter page below each other in portrait, instead of in one row. Landscape stays as it is. |
| **Portrait question layout** | Shows the picture or video of a question above the answers in portrait, in full width, instead of beside them. Landscape stays as it is.<br><sub>Options: Picture height in portrait</sub> |
| **Portrait start page layout** | Shows the tiles of the start page below each other in portrait, instead of in one row. Landscape stays as it is. |

---

## 3CX (com.tcx.sipphone14)

**Supported versions:** `20.8.0`

| Patch | Details |
|---|---|
| **Custom Firebase configuration** | Replaces the Firebase project of the app, which 3CX uses for push notifications and crash reports, with the one of a google-services.json. Push notifications from a 3CX phone system then no longer arrive, unless something sends them with this Firebase project. Without push, turn on "Keep active" in 3CX so it stays connected. Not tested on a device.<br><sub>Options: google-services.json</sub> |

---
