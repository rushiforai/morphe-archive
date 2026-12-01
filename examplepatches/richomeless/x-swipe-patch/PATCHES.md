# Patches

> Generated from `patches-list.json` — **v1.0.6** (`main`) · **4 patches** across **1 app** · back to [README](README.md)

---

## X (com.twitter.android)

**Supported versions:** `12.46.1-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch. |
| **Follow device rotation** | Swipe-up fullscreen enters the landscape that matches how the phone is held: with the right side of the phone down, the video goes into reverse landscape. Works together with "Swipe to fullscreen". |
| **Swipe to fullscreen** | In the video viewer, swipe up to enter fullscreen landscape and swipe down to return to portrait. |

---

## Universal

| Patch | Details |
|---|---|
| **Maps: no Live Update request** | Stops Google Maps from requesting a promoted (Live Update) notification, so the navigation notification is posted as a normal ongoing one. |
