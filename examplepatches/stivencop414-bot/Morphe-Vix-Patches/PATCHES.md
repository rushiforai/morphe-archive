# Patches

> Generated from `patches-list.json` — **v0.13.3** (`main`) · **37 patches** across **5 apps** · back to [README](README.md)

---

## Ditu (com.caracol.streaming)

**Supported versions:** `2.8.1`

| Patch | Details |
|---|---|
| **Block app Firebase custom events** | Stops the app's Firebase custom-event logging call. Other Firebase collection and other analytics SDKs may remain active. |
| **Block client-side VOD ads** | Keeps the original VOD media item instead of attaching the client-side ad configuration. Does not remove stitched server-side ads. |
| **Block client-side live prerolls** | Uses the live player's existing content-only route in place of its local IMA preroll. Ads already in the live stream can still play. |
| **Block remote startup video** | Loads the bundled Ditu logo animation in place of the remote full-screen startup video. |
| **Bypass forced update** | Disables the client forced-update decision while retaining optional update checks. Server-side version requirements can still apply. |
| **Hide player campaign banners** | Disables the player's optional Megaphone banner overlay on phone and TV. This can hide announcements as well as promotions. |
| **Remove advertising ID permissions** | Removes the Google advertising ID and Android Ad Services advertising ID permissions. Other identifiers and telemetry may remain. |

---

## Meitu (com.mt.mtxx.mtxx)

**Supported versions:** `12.23.3`

| Patch | Details |
|---|---|
| **Unlock VIP** | Reports an active VIP subscriber: isVip() returns true, isValidUser() returns 1, getVipType() returns 1 and VIP trial materials count as unlocked. Static fields E (isValidUser) and F (vipType) are initialized to 1. Server-side per-material rights and AIGC quotas are not affected. |

---

## TV Colombia Play (colombia.tv.plus)

**Supported versions:** `1016`

| Patch | Details |
|---|---|
| **Block startup ads, banners and interstitials** | Blocks automatic app-open ads, display ads in app screens, interstitials, and client-side VAST prerolls. |
| **Glass channel grid** | Gives channel cards one translucent surface, more legible labels, and a simpler loading indicator. |
| **Open television on launch** | Opens the television section directly when the startup menu contains the TV, RadioHub, and GeoSky cards. |

---

## ViX (com.univision.prendetv)

**Supported versions:** `4.52.1_mobile`

| Patch | Details |
|---|---|
| **Allow screenshots and screen recording** | Removes Window FLAG_SECURE and prevents LuraPlayer SurfaceView from forcing secure mode. Note: hardware-backed Widevine L1 DRM video surfaces may still be blanked by Android. |
| **Auto-skip server-side ads** | Automatically calls LuraPlayer.skipAd() when an ad starts on non-live VOD streams. |
| **Block player ads** | Disables Lura client-side prerolls, pause ads, GAM pod-serve DAI configurations, clip ad tags, and Google IMA ad tag resolution in ViX players. |
| **Bypass OneTrust consent delay** | Skips OneTrust CMP SDK initialization at startup and invokes the startup continuation immediately. |
| **Bypass forced app update** | Prevents SplashScreenFragment from displaying the blocking AppUpdateDialog. |
| **Disable telemetry and tracking** | Disables NewRelic, Permutive, AppsFlyer attribution, Conviva/PAL player telemetry, advertising ID collection, and strips the AD_ID manifest permission. |
| **Hide promotional popups** | Suppresses Braze in-app promotional dialogs and upgrade banners. |
| **Unlock Developer Tools** | Bypasses the passcode gate for ViX's hidden Developer Tools menu. Tap the app version 6 times in Settings to open it. |

---

## YouTube (com.google.android.youtube)

**Supported versions:** `21.46.523` `21.46.524`

| Patch | Details |
|---|---|
| **Allow screenshots and screen recording** | Disables the secure flag on the player's `SurfaceView` so screenshots and screen recording work. DRM-protected streams may still be blanked by Android codecs. |
| **Background playback and PiP** | Enables background audio playback when the screen is turned off or switching apps, enables floating Picture-in-Picture (PiP) mini-window playback over other apps by default, and unlocks YouTube's built-in Background play settings. |
| **Change package name** | Installs the patched YouTube under a different package name, next to the original app (the original cannot be replaced by an app with another signature). Renames the app's own permissions, content providers and launcher shortcuts so both apps can be installed together. Signing in with a Google account needs the "GmsCore support" patch and microG RE.<br><sub>Options: Package name</sub> |
| **Customize navigation bar** | Adds PatchLab settings toggles to hide the Shorts tab or the Create (+) button in the bottom navigation bar. |
| **Disable analytics and telemetry** | Stops YouTube from enabling Firebase Analytics collection, disables server-configured native log sampling, strips Advertising ID permissions from `AndroidManifest.xml`, removes tracking parameters (`si`, `pp`, `feature`, `utm_*`) from shared links, and bypasses `youtube.com/redirect` warnings. |
| **GmsCore support** | Lets YouTube use MicroG-RE (GmsCore, package `app.revanced.android.gms`) instead of Google Play services, so you can sign in with a Google account. Required for non-root installs; MicroG-RE must be installed (https://github.com/MorpheApp/MicroG-RE/releases/latest). If it cannot be reached on launch, the app says so and opens that page. Works with or without "Change package name"; without it, the app keeps the original package name. |
| **Hide Cast buttons** | Hides the Cast device picker button (`MdxMediaRouteButton`) and the player overlay Cast entry point (`MdxEntryPointButton`). |
| **Hide Shorts components** | Hides the Subscribe button overlay inside Shorts and removes Shorts shelves and cards from feeds. |
| **Hide cinematic ambient backdrop** | Hides the blurred `CinematicImageView` backdrop behind watch pages to reduce GPU/battery usage. |
| **Hide live chat components** | Hides the live chat message list (`LiveChatRecyclerView`), banners, and swipeable container. Choosing this removes the in-chat UI for live streams. |
| **Hide promos and popups** | Hides bottom promo banners (`Mealbar`), first-run tutorial coach marks (`ClingTutorialView`, `ClingView`), and HATS survey prompts. |
| **PatchLab settings** | Adds an in-app PatchLab settings menu inside YouTube Settings to toggle SponsorBlock, Shorts hiding, ad blocking, and player/privacy enhancements. |
| **Player enhancements** | Adds PatchLab settings toggles to hide creator endscreen cards, hide channel watermarks, and disable autoplay countdowns. |
| **Premium header logo** | Replaces the top YouTube header wordmark with the YouTube Premium logo (toggleable in PatchLab settings). |
| **Remove ads** | Blocks video ads, Shorts/feed sponsored cards, shopping panels, fullscreen ad dialogs, ad WebViews, brand/CTA overlays, and in-player app install promos while keeping all normal player and miniplayer controls intact. |
| **SponsorBlock** | Automatically skips sponsored segments, self-promotions, and optional intro/outro sections using SponsorBlock, configurable in PatchLab settings. |
| **Spoof video streams** | Spoofs player streaming requests via ANDROID_VR / IOS / VISIONOS clients and disables SABR/Onesie enforcement so non-root playback works reliably without Play Integrity tokens. |
| **Stability and startup fixes** | Fixes ContentProvider null-map startup crashes, prevents Litho layout-loop crashes (2026 Recap and animated Shorts), skips the launch splash animation, bypasses forced app updates, and fixes empty Elements video quality sheets. |

---
