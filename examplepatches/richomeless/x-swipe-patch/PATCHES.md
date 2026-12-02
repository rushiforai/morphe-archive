# Patches

> Generated from `patches-list.json` — **v1.3.1** (`main`) · **5 patches** across **2 apps** · back to [README](README.md)

---

## Google Maps (com.google.android.apps.maps)

**Supported versions:** `26.44.06.1006895251`

| Patch | Details |
|---|---|
| **Maps: no Live Update request** | Stops Google Maps from requesting a promoted (Live Update) notification, so the navigation notification is posted as a normal ongoing one. |

---

## X (com.twitter.android)

**Supported versions:** `12.46.1-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch. |
| **Bypass country withheld restrictions** | Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, falls back to a relay API for withheld TweetTombstone notices, and clears client-side withheld_in_countries metadata.<br><sub>Options: Serverless API relay URL (no VPN), In-app proxy type, Proxy host, +6 more</sub> |
| **Follow device rotation** | Fullscreen landscape follows how the phone is held: with the right side of the phone down the video enters reverse landscape, and flipping the phone 180 degrees in fullscreen flips the video with it, both ways. Works together with "Swipe to fullscreen". |
| **Swipe to fullscreen** | In the video viewer, swipe up to enter fullscreen landscape and swipe down to return to portrait. |

---
