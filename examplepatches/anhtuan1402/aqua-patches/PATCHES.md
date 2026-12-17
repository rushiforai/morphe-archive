# Patches

> Generated from `patches-list.json` — **v1.18.0** (`main`) · **51 patches** across **4 apps** · back to [README](README.md)

---

## Facebook (com.facebook.katana)

<img src="https://publicmetadata.co.uk/com.facebook.katana" width="48" height="48" alt="">

**Supported versions:** `590.1.0.55.111` `590.0.0.3.111`

| Patch | Details |
|---|---|
| **Allow screenshots &amp; bypass Profile Picture Guard** | Removes FLAG_SECURE restrictions and bypasses Profile Picture Guard so you can take screenshots, record screens, and view guarded profile pictures freely. Supports live toggling in Aqua Settings. |
| **Anonymous Story view** | View friends' and pages' Facebook Stories without sending seen receipts. Configurable in Aqua Settings. |
| **Check for patch updates** | Notifies you inside Facebook when a newer Aqua Patches release is published on GitHub. |
| **Confirm before Like &amp; Add Friend** | Shows a confirmation dialog before triggering Like, Add Friend, Follow, Poke, or Call actions to prevent accidental taps while browsing profiles. Supports live toggling in Aqua Settings. |
| **Copy post &amp; comment text freely** | Allows long-pressing any post caption, comment, or profile bio to select and copy specific text freely. Supports live toggling in Aqua Settings. |
| **Disable feed auto-refresh** | Prevents Facebook from automatically refreshing and jumping your News Feed back to the top when returning to the app, while keeping manual pull-to-refresh working. |
| **Disable update prompts** | Prevents Facebook from showing in-app update prompts or launching Play Store / AppManager upgrade flows. |
| **Friends-only Focus mode** | Adds a Focus Mode toggle in Aqua Settings that hides Reels, discovery units, and suggested page posts so your feed stays focused on friends and groups. |
| **Hide Facebook ads &amp; suggestions** | Filters Sponsored posts, Multi-Ads, People You May Know, Suggested Pages, and Quick Promotions from News Feed. Configurable in Aqua Settings. |
| **Hide Meta AI** | Hides Meta AI comment suggestion pills, NUX banners, search prompts, and floating AI buttons. Configurable in Aqua Settings. |
| **Hide navigation tabs** | Lets you hide unused tabs (Reels, Video, Marketplace, Friends, Dating) from Facebook's navigation bar live in Aqua Settings. |
| **Liquid Glass navigation bar** | Moves Facebook's navigation tab bar to the bottom as a compact iOS-style floating pill styled in crisp Facebook Light/Dark colors with native scroll-away auto-hide and live Aqua Settings toggles. |
| **One-tap Media Downloader** | Adds a floating one-tap Aqua download button to save HD Videos, Reels, Stories, and full-resolution Photos directly to Movies/Aqua and Pictures/Aqua. |
| **Open links in external browser &amp; clean tracking** | Opens links in your default external browser instead of Facebook's in-app browser and strips tracking parameters (fbclid, mibextid, utm_*) on open and clipboard copy. |

---

## Locket Widget (com.locket.Locket)

<img src="https://publicmetadata.co.uk/com.locket.Locket" width="48" height="48" alt="">

**Supported versions:** `2.4.1`

| Patch | Details |
|---|---|
| **Ad-Free &amp; Privacy Suite** | Removes History ads and upsell clutter, blocks telemetry/Sentry screenshots, enables Ghost mode (Lockets &amp; Chat), EXIF scrubbing, watermark removal, screenshot privacy, and keeping deleted Lockets (configurable in Aqua Settings). |
| **Camera Pro, Film Filters &amp; Photobooth** | Unlocks 60s video recording, high-quality captures, silent shutter, no-crop photo fit, GLES2 live Film &amp; Lens filters, and iOS-style viewfinder Photobooth. |
| **Unlock Locket Gold &amp; Pro Features** | Unlocks Locket Gold, Gold badge, 60s video config, all overlays, catch-up, all share destinations, and Year of the Horse icon (configurable in Aqua Settings). |

---

## Messenger (com.facebook.orca)

<img src="https://publicmetadata.co.uk/com.facebook.orca" width="48" height="48" alt="">

**Supported versions:** `590.0.0.61.199` `589.0.0.118.98`

| Patch | Details |
|---|---|
| **Allow screenshots &amp; screen recording** | Removes FLAG_SECURE restrictions on ephemeral, disappearing, View Once, Quicksnap, and video-call viewers so screenshots and screen recordings work freely. Supports live toggling in Settings. |
| **Anonymous story viewing** | View Messenger Stories without sending seen receipts to the author (toggleable live in Aqua Settings). |
| **Bigger chat preview** | Gives the long-press chat preview 65% of the preview height without shrinking for long menus, and lets you scroll messages directly inside the preview. Supports live toggling in Settings. |
| **Check for patch updates** | Notifies you inside Messenger when a newer Aqua patch version is published on GitHub. |
| **Confirm before calling** | Shows a confirmation dialog before placing a voice or video call in Messenger to prevent accidental taps. |
| **Disable screenshot detection** | Prevent Messenger from detecting screenshots or screen recordings and notifying the other person in Vanish Mode or E2EE chats (toggleable live in Aqua Settings). |
| **Disable update prompts** | Blocks Messenger's in-app Play Core update prompts. |
| **External browser &amp; clean links** | Opens links in your external browser, unwraps l.facebook.com redirect shims, and strips tracking parameters (fbclid, utm_*, mibextid). |
| **Hide Meta AI** | Hide the floating Meta AI Inbox button and Meta AI bottom navigation tabs (toggleable in Aqua Settings). |
| **Hide Stories tray and extra tabs** | Optionally hide the top Stories / Notes / Active Now tray and extra bottom navigation tabs (Stories, Calls, People, Games) from Aqua Settings. |
| **Hide inbox ads and promos** | Hide Messenger Inbox ads, sponsored units, quick promotion banners, PYMK cards, and suggested community clutter (toggleable in Aqua Settings). |
| **Hide read receipts** | Prevent Messenger from sending "Seen" read receipts when viewing conversations (toggleable live in Aqua Settings). |
| **Hide typing indicator** | Prevent Messenger from broadcasting your "Typing..." status to others while composing (toggleable live in Aqua Settings). |
| **Liquid Glass navigation bar** | Enables Messenger's native floating pill bottom tab bar with real-time GPU frosted blur over chats (Android 12+) and automatic hide-on-scroll. Configurable in Aqua Settings. |
| **Preview chat on long press** | Unlocks Messenger's native long-press chat preview in Inbox, E2EE, and Message Requests with smooth drag-to-scroll inside the preview without marking conversations as read. |

---

## Zalo (com.zing.zalo)

<img src="https://publicmetadata.co.uk/com.zing.zalo" width="48" height="48" alt="">

**Supported versions:** `26.12.01` `26.11.01`

| Patch | Details |
|---|---|
| **Bypass conversation protection** | Unblock screenshots, screen recording, forwarding, copying and saving media in protected conversations when enabled in Aqua Settings. |
| **Chat reaction picker** | Allow the enabled chat reaction UI without a matching subscription package. |
| **Confirm before calling** | Show a confirmation dialog before placing a voice, video, or group call from a chat header to prevent accidental calls, controlled via Aqua Settings. |
| **Custom Google Maps API key** | Replaces Zalo's Google Maps API key with your own so Maps and live location sharing keep working after the app is re-signed. Create a Maps SDK for Android key in Google Cloud Console and restrict it to package com.zing.zalo with the SHA-1 of the key that signs your patched app (Morphe Manager shows it), or leave the key unrestricted. Does nothing while the key is empty.<br><sub>Options: Google Maps API key</sub> |
| **Disable update popups** | Block Zalo's Google Play in-app update prompts, remote update nags, and new-version notifications so patched installs are not nagged to overwrite themselves. |
| **Drive backup via microG** | Enable Google Drive photo backup and use microG for Drive accounts and authentication. |
| **Hide Zalo Video ads** | Stop Zalo Video from loading sponsored videos, overlay, comment and outstream ads when enabled in Aqua Settings. |
| **Hide ads in Messages** | Hide Z Instant Ads rows in Zalo's Messages page when enabled in Aqua Settings. |
| **Hide extra tabs** | Hide unwanted tabs such as Discovery, Zalo Video, or Timeline from Zalo's navigation, individually configurable in Aqua Settings. |
| **Hide feed ads** | Remove sponsored and advertising items from Zalo's user feed when enabled in Aqua Settings. |
| **Hide read receipts** | Keep outgoing read receipts private while retaining delivery ACKs when enabled in Aqua Settings. Adds a Mark as read button to the chat toolbar for sending a read receipt on demand; the button can be hidden in Aqua Settings. |
| **Hide typing indicator** | Prevent Zalo from sending "Typing..." status to others while you compose messages, controlled via Aqua Settings. |
| **Keep recalled messages** | Keep and restore received messages (including live and offline/deferred recalls) with a clear recalled badge beside the sent time when enabled in Aqua Settings. |
| **Liquid Glass navigation bar** | Transform Zalo's bottom navigation bar into a floating translucent Liquid Glass capsule with live blurred backdrop refraction and a fluid active-tab indicator when enabled in Aqua Settings. |
| **Native signature fix** | Allow Zalo ARM64 to start after patching and re-signing. ARMv7 is not supported. |
| **Notify on patch updates** | Check GitHub for newer Aqua patch releases and notify you in-app when an update is available, with a manual check option in Aqua Settings. |
| **Preview chat on long press** | Show an iPhone-style Peek &amp; Pop read-only chat preview when long-pressing a conversation in Zalo without triggering read receipts, controlled via Aqua Settings. |
| **Unlock original quality photos** | Unlocks sending original-quality photos without requiring a zCloud subscription when enabled in Aqua Settings. |
| **View online status privately** | Hide your activity and show confirmed current-online status in the individual chat header when available. |

---
