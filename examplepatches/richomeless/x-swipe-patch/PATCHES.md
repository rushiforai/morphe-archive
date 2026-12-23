# Patches

> Generated from `patches-list.json` — **v1.9.3** (`main`) · **11 patches** across **1 app** · back to [README](README.md)

---

## Twitter (com.twitter.android)

**Supported versions:** `12.53.0-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours (like Glass Player). Works on its own, without the swipe patch. Switch it on or off, and set how far it reaches and how soft it is, in Piko settings &gt; Swipe Patches &gt; Video viewer. |
| **Bypass country withheld restrictions** | Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, falls back to a relay API for withheld TweetTombstone notices, and clears client-side withheld_in_countries metadata.<br><sub>Options: Serverless API relay URL (no VPN), In-app proxy type, Proxy host, +6 more</sub> |
| **Drawer swipe guard** | The side menu opens by swipe only when the swipe starts in the left 40% of the screen and is nearly horizontal, so diagonal scrolling no longer opens it. The profile picture still opens it. |
| **Duck other audio** | When an X video plays with sound, other apps (music, YouTube) are lowered instead of stopped, and come back up when the video pauses or closes. Keep audio playing must be OFF for this to work: enabling both breaks ducking completely. |
| **Import/Export login token** | Exports the signed-in account as JSON from Piko settings and imports it from the sign-in screen in another profile or device, for when the Play Integrity login check blocks signing in. The exported text is a full credential. |
| **Open mics first** | Experimental: in a Space, speakers with an open mic are listed before muted speakers, after the host and co-hosts. |
| **Patch settings** | Mission accomplished: X 12.53 added native swipe to dismiss, so our swipe patches retired. Adds a settings section to Piko's settings (Piko NewX) with the Ambient mode switch (plus its reach and blur), the keep-audio-playing switch and the login token export/import rows. Needs the Piko NewX settings patch in the same build. |
| **Smooth Spaces movement** | Experimental: avatars in a Space slide to their new place instead of jumping. |
| **Sync Spaces mic with audio** | Experimental: when listening to a Space, mic on/off changes appear when the matching audio is heard. |
| **Translate in text selection** | Adds a Translate button to the text-selection menu of posts (next to Copy and Ask Grok). It opens the selected text in Google Translate. |
| **Unlock app icons** | Use the X Premium custom app icons without a subscription. The chosen icon is no longer reset to default for non-subscribers, and no analytics event is sent when you change it. Pick the icon in Piko settings &gt; Swipe Patches &gt; Video viewer &gt; App icon (needs the Patch settings patch). |

---
