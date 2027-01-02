# Patches

> Generated from `patches-list.json` — **v1.4.3** (`main`) · **9 patches** across **1 app** · back to [README](README.md)

---

## Yoosee (com.yoosee)

**Supported versions:** `6.48.1`

| Patch | Details |
|---|---|
| **Block Yoosee Ad &amp; Sensors Tracking** | Disables ad impression uploads, SensorsData tracking, Firebase Analytics events, and Bugly crash reporting. Controlled from in-app Mod Settings. |
| **Block Yoosee Ads** | Blocks Splash, Banner, Floating Banner, and optionally Rewarded ads, H5/Mall tab, and FreeAdButton. Controlled from in-app Mod Settings. |
| **Block Yoosee Promo Banners &amp; Popups** | Hides first-party promotion banners (home, my page, event, monitor), corner floating promo icons, and fullscreen promo popups (AI, community, gifts) served by NoticeMgrApiImpl. |
| **Clean Yoosee UI** | Hides expired/inactive Cloud &amp; 4G badges on camera cards, cleans up promotional cards on the My tab (Equity Services, My Orders, SVIP, Coins), and optionally hides the support headset icon. Controlled from in-app Mod Settings. |
| **Disable Yoosee App Updates** | Disables in-app update checks and update prompt dialogs so the patched app is not overwritten. Controlled from in-app Mod Settings. |
| **GmsCore support** | Redirects Google Play Services &amp; Google Sign-In (AndroidX Credential Manager -&gt; IdentitySignInService) to Morphe MicroG-RE (app.morphe.android.gms) with signature spoofing.<br><sub>Options: Package name</sub> |
| **Yoosee Camera &amp; Player Enhancements** | Removes the Yoosee logo watermark from camera snapshots/recordings, controls hardware video decoding (Live &amp; SD playback), keeps the screen awake while viewing cameras, and removes FLAG_SECURE screenshot restrictions. Controlled from in-app Mod Settings. |
| **Yoosee Fast Start** | Removes ad/tracking startup providers from AndroidManifest.xml, skips ad SDK initialization on launch when all ads including rewarded ones are blocked, and removes the forced 500ms splash screen delay for faster startup and lower RAM usage. |
| **Yoosee Mod Settings** | Adds a customizable 'Cài đặt Yoosee Mod' menu inside Yoosee Settings (and long-press shortcut on the gear icon). |

---
