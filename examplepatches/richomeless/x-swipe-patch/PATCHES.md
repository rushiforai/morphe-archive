# Patches

> Generated from `patches-list.json` — **v1.7.20** (`main`) · **10 patches** across **2 apps** · back to [README](README.md)

---

## Google Maps (com.google.android.apps.maps)

**Supported versions:** `26.44.06.1006895251`

| Patch | Details |
|---|---|
| **Maps: no Live Update request** | Stops Google Maps from requesting a promoted (Live Update) notification, so the navigation notification is posted as a normal ongoing one. |

---

## Twitter (com.twitter.android)

**Supported versions:** `12.50.0-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch. |
| **Bypass country withheld restrictions** | Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, falls back to a relay API for withheld TweetTombstone notices, and clears client-side withheld_in_countries metadata.<br><sub>Options: Serverless API relay URL (no VPN), In-app proxy type, Proxy host, +6 more</sub> |
| **Follow device rotation** | Fullscreen landscape follows how the phone is held: with the right side of the phone down the video enters reverse landscape, and flipping the phone 180 degrees in fullscreen flips the video with it, both ways. Works together with "Swipe to fullscreen". |
| **Import/Export login token** | Exports the signed-in account as JSON from Piko settings and imports it from the sign-in screen in another profile or device, for when the Play Integrity login check blocks signing in. The exported text is a full credential. |
| **Keep audio playing** | X videos no longer take audio focus from other apps and no longer stop when another app plays audio, so X can play together with music, other players or MixedAudio. |
| **PiP for short videos** | Short videos also go picture-in-picture when you leave X while they play, the same way long videos already do. It still has to be playing and unmuted. |
| **Swipe Patches settings** | Adds a "Swipe Patches" section to Piko's settings (Piko NewX) with a switch for each Swipe Patches feature: swipe to fullscreen, haptic feedback, ambient mode, follow device rotation and keep audio playing. Needs the Piko NewX settings patch in the same build. |
| **Swipe to fullscreen** | In the video viewer, swipe up to enter fullscreen landscape, swipe down to return to portrait, and swipe down in portrait to dismiss the viewer. |
| **Translate in text selection** | Adds a Translate button to the text-selection menu of posts (next to Copy and Ask Grok). It opens the selected text in Google Translate. |

---
