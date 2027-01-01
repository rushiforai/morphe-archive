# Patches

> Generated from `patches-list.json` — **v1.16.0** (`main`) · **21 patches** across **1 app** · back to [README](README.md)

---

## Twitter (com.twitter.android)

**Supported versions:** `12.54.3-prod.01` `12.53.0-prod.01`

| Patch | Details |
|---|---|
| **Ambient mode** | Soft glow around the video in the X video viewer, using the video's own colours. Works on its own, without the swipe patch. Switch it on or off, and set how far it reaches and how soft it is, in Piko settings &gt; Swipe Patches &gt; Video viewer. |
| **Background audio fades** | When an X video plays, audio from other apps (YouTube, Spotify) fades down instead of stopping. Needs those apps set to ignore "audio focus"; without that, Android stops them completely when the video starts. |
| **Bypass country withheld restrictions** | Routes X API traffic through an optional in-app SOCKS5/HTTP proxy without a system VPN, falls back to a relay API for withheld TweetTombstone notices, and clears client-side withheld_in_countries metadata.<br><sub>Options: Serverless API relay URL (no VPN), In-app proxy type, Proxy host, +6 more</sub> |
| **Clean share links** | Copied and shared post links carry no tracking: X does not create an attributed share link that identifies you as the sharer, and no s= source code is added to the link. |
| **Exact post time** | Post times show the exact age instead of one rounded unit: 5h 23m in the timeline header, and in the video viewer the exact time is always shown under the caption (for example 6d 2h 48m ago, then Dec 23, 1:47 PM).<br><sub>Options: Enable in video, Enable in timeline</sub> |
| **Floating frosted glass navigation bar** | Turns on X's frosted glass navigation bar (floating, like the iOS 27 navigation bar) and header, with the minimized Spaces bar glassed too, for accounts where X has not enabled them yet. |
| **Hide bars in landscape fullscreen** | In landscape fullscreen, the status bar and navigation bar hide with the video controls, so the video fills the whole screen. Portrait is unchanged. |
| **Hosts on their own row** | In a Space, the host and co-hosts get a centered first row of their own. |
| **Import/Export login token** | Exports the signed-in account as JSON from Piko settings and imports it from the sign-in screen in another profile or device, for when the Play Integrity login check blocks signing in. The exported text is a full credential. |
| **Modern side menu** | Turns on X's newer side menu, where the page slides aside to reveal it. Diagonal swipes no longer open it: only a nearly horizontal swipe or the profile picture does. The same rule applies to swiping between the home timelines. |
| **Open mics first** | In a Space, speakers with an open mic are listed before muted speakers, after the host and co-hosts. |
| **Patch settings** | Mission accomplished: X 12.53 added native swipe to dismiss, so our swipe patches retired. Adds a settings section to Piko's settings (Piko NewX) with the Ambient mode switch (plus its reach and blur), the app icon row and the login token export/import rows. Needs the Piko NewX settings patch in the same build. |
| **Quiet Space, video unmuted** | While you listen to a Space, a video opens unmuted and the Space lowers to 10% volume so the video is clear. Muting or closing the video brings the Space back to full volume. |
| **Smooth Spaces movement** | Avatars in a Space slide to their new place instead of jumping. |
| **Smooth scrolling** | Stops timeline scrolls from being swallowed while the list is still settling from the previous fling, and makes For You / Following tab transitions settle faster. |
| **Smooth video seek bar** | The seek bar of the video viewer glides like on iOS instead of jumping, both while playing and when you tap or skip. Dragging still follows your finger, and the bar is easier to grab: its touch area reaches further up without moving the bar. |
| **Speaker avatar pulse** | In a Space, a speaker's picture grows and shrinks with how loud their voice is. Open mics are slightly bigger than muted ones. |
| **Swipe video to dismiss** | Enables the any-direction swipe-to-dismiss video gesture (lean flights: grab the video, throw it any way, it follows your finger) on accounts where X has not enabled it yet. It forces X's shared-element transition feature switches on; every other feature switch is left untouched. |
| **Sync Spaces mic with audio** | When listening to a Space, mic on/off changes appear when the matching audio is heard. |
| **Translate in text selection** | Adds a Translate button to the text-selection menu of posts (next to Copy and Ask Grok). It opens the selected text in Google Translate. |
| **Unlock app icons** | Use the X Premium custom app icons without a subscription. The chosen icon is no longer reset to default for non-subscribers, and no analytics event is sent when you change it. Pick the icon in Piko settings &gt; Swipe Patches &gt; Video viewer &gt; App icon (needs the Patch settings patch). |

---
