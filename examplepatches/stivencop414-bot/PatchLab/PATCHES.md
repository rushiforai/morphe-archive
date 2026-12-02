# Patches

> Generated from `patches-list.json` — **v0.9.5** (`main`) · **52 patches** across **5 apps** · back to [README](README.md)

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
| **Alternative Hide Ads (clean-room)** | Keeps four ad player UI components hidden (`AdHighlightLayout`, `AdCountdownView`, `AdProgressView`, `AdDisclosureBannerView`). The ad video itself still plays, and the Skip button is left visible so ads can still be skipped. |
| **Block ad WebViews** | Keeps `AdsWebView` and `PlayableAdWebView` hidden so display and playable ad pages never become visible, and stops `AdsWebView` from resizing itself to fill its container when it is attached. |
| **Block ad brand/CTA overlays** | Hides the advertiser brand interaction card (`BrandInteractionView`) and the ad info chip (`InfoChip`) so they never cover the player. |
| **Block ad countdown/progress text overlays** | Hides the ad countdown timer (`AdCountdownTextView`) and the ad progress label (`AdProgressTextView`). |
| **Bypass forced app update** | Stops YouTube from routing to the forced-upgrade screen when the server asks for a newer version, and makes `NewVersionAvailableActivity` close itself and continue to the original screen if it is opened anyway. |
| **Change package name** | Installs the patched YouTube under a different package name, next to the original app (the original cannot be replaced by an app with another signature). Renames the app's own permissions, content providers and launcher shortcuts so both apps can be installed together. Signing in with a Google account needs the "GmsCore support" patch and microG RE.<br><sub>Options: Package name</sub> |
| **Diagnostic logging (temporary)** | Logs startup milestones and two samples of the MainActivity window to logcat with the tag `PatchLab`. The samples include focus, view bounds, visibility and alpha. For troubleshooting. |
| **Disable Firebase Analytics collection** | Stops YouTube from enabling Firebase Analytics collection and strips the Advertising ID permissions (`AD_ID`, `AD_ID_NOTIFICATION`, `ACCESS_ADSERVICES_AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`) from `AndroidManifest.xml`. |
| **Disable HATS surveys** | Hides Google HATS (Human Ads Testing System) survey prompts (`HatsSurvey`, `HatsContainer`, `HatsHorizontalSurvey`). |
| **Disable app promotional popups** | Turns off the app install promotion (`appPromoEnabled`) of the in-player ad overlay. |
| **Disable haptic feedback** | Disables all haptic feedback (vibration) in the app. |
| **Disable logging sampler** | Makes YouTube treat its server-configured native log sampler as unconfigured, so the server cannot tune which events are sampled. |
| **Disable quick-seek tap bloom animation** | Hides the animated ripple (`TapBloomView`, `CircularClipTapBloomView`) shown while scrubbing. |
| **Disable startup splash animation** | Skips YouTube's in-app Rive/Lottie launch splash animation so cold start opens directly into the UI without risking a blank screen. |
| **Disable subtitle rendering** | Hides both YouTube's native `SubtitleWindowView` and the ExoPlayer/Media3 `SubtitleView`. |
| **Disable video heatmap/chapter markers** | Hides the chapter/heatmap markers overlay (`HeatMarkerView`) on the seek bar. |
| **Fix ContentProvider null map crash** | Strips null keys and values from ContentProvider flag maps before `ConcurrentMap.putAll` to avoid startup `NullPointerException` crashes on some ROMs. |
| **GmsCore support** | Lets YouTube use MicroG-RE (GmsCore, package `app.revanced.android.gms`) instead of Google Play services, so you can sign in with a Google account. Required for non-root installs; MicroG-RE must be installed (https://github.com/MorpheApp/MicroG-RE/releases/latest). If it cannot be reached on launch, the app says so and opens that page. Works with or without "Change package name"; without it, the app keeps the original package name. |
| **Hide Cast buttons** | Hides the Cast device picker button (`MdxMediaRouteButton`) and the player overlay Cast entry point (`MdxEntryPointButton`). |
| **Hide Subscribe button on Shorts** | Hides the Subscribe button overlay on Shorts. |
| **Hide cinematic ambient backdrop** | Hides the blurred `CinematicImageView` backdrop behind watch pages (saves battery/rendering). |
| **Hide filter chip cloud** | Hides the horizontal filter chips (`ChipCloudView`) above feeds and results. |
| **Hide fullscreen engagement panel** | Hides the engagement panel that slides up in fullscreen (related videos, comments). |
| **Hide in-app status bar** | Collapses the `SlimStatusBar` header so the in-app status bar takes no vertical space. |
| **Hide live chat components** | Hides the live chat message list (`LiveChatRecyclerView`), banners, and swipeable container. Choosing this removes the in-chat UI for live streams. |
| **Hide navigation bar divider** | Hides the divider line above the bottom navigation bar (`NavigationBarDividerLayout`). |
| **Hide offline download arrows** | Hides the download availability arrow (`OfflineArrowView`) on video thumbnails. |
| **Hide player overlay containers** | Hides the inline player overlay (`InlinePlayerOverlayLayout`) and the main player overlay container (`YouTubePlayerOverlaysLayout`). Choosing this removes most on-video UI. |
| **Hide promo/announcement snackbars** | Hides YouTube's bottom promo bar (`Mealbar`) used for feature announcements and offers. |
| **Hide scrub preview thumbnails** | Hides the storyboard preview shown while dragging the seek bar (main player and Shorts). |
| **Hide supplemental player surfaces** | Hides the core `PlayerView` container (and the Shorts and trim players that extend it). Intended only for testing: hiding `PlayerView` removes video rendering entirely. |
| **Hide tutorial clings** | Hides first-run coach marks and tutorial popups (`ClingTutorialView`, `ClingView`). |

---
