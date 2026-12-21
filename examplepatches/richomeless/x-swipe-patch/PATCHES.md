# Patches

> Generated from `patches-list.json` — **v1.8.6** (`main`) · **7 patches** across **2 apps** · back to [README](README.md)

---

## Google Maps (com.google.android.apps.maps)

**Supported versions:** `26.44.06.1006895251`

| Patch | Details |
|---|---|
| **Maps: no Live Update request** | Stops Google Maps from requesting a promoted (Live Update) notification, so the navigation notification is posted as a normal ongoing one. |

---

## Twitter (com.twitter.android)

**Supported versions:** `12.53.0-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch. Switch it on or off, and set how far it reaches and how soft it is, in Piko settings &gt; Swipe Patches &gt; Video viewer. |
| **Bypass country withheld restrictions** | Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, falls back to a relay API for withheld TweetTombstone notices, and clears client-side withheld_in_countries metadata.<br><sub>Options: Serverless API relay URL (no VPN), In-app proxy type, Proxy host, +6 more</sub> |
| **Duck other audio** | When an X video plays with sound, other apps (music, YouTube) are lowered instead of stopped, and come back up when the video pauses or closes. Keep audio playing must be OFF for this to work: enabling both breaks ducking completely. |
| **Import/Export login token** | Exports the signed-in account as JSON from Piko settings and imports it from the sign-in screen in another profile or device, for when the Play Integrity login check blocks signing in. The exported text is a full credential. |
| **Patch settings** | Mission accomplished: X 12.53 added native swipe to dismiss, so our swipe patches retired. Adds a settings section to Piko's settings (Piko NewX) with the Ambient mode switch (plus its reach and blur), the keep-audio-playing switch and the login token export/import rows. Needs the Piko NewX settings patch in the same build. |
| **Translate in text selection** | Adds a Translate button to the text-selection menu of posts (next to Copy and Ask Grok). It opens the selected text in Google Translate. |

---
