# Third-Party Notices & License Compliance — Threads X0R (`kazexor-patches`)

`kazexor-patches` is distributed under the **GNU General Public License v3.0 (GPL-3.0)**.
In compliance with Morphe Section 7(c) Project Name Restriction, this suite is branded strictly as **Threads X0R / KazeXor Patches** (never using the Morphe name in product branding).

## Upstream GPL-3.0 Attributions & Provenance

1. **SysAdminDoc/HushThreads** (GPL-3.0)
   - Repository: https://github.com/SysAdminDoc/HushThreads
   - Derivative heritage also includes `SysAdminDoc/Hushfacebook` and `SysAdminDoc/HushGram` (GPL-3.0) and ReVanced/Morphe shared extension primitives.
   - Ported & adapted core foundation (34 patches targeting Threads `457.0.0.57.74`): Settings framework, WCAG 2.2 AA dark UI, Master Pause & CrashGuard safe mode, JSON settings backup/restore, diagnostics export, Feed page ad/suggested/interest/ghost filters, comment filter, analytics blocker (`PIGEON`/`DEFAULT`/`MQTT`), screenshot detection blocker, SIM region spoof, background-return refresh blocker, video autoplay control, post button hider, exact post timestamps, hold-to-copy text, external browser link opener, photo/video/carousel downloader, full-size profile photos, max image quality, pure black dark mode, floating tab bar, Activity badge / Instagram button / Create group button hiders, swipe-to-Search blocker, custom font loader, header logo, custom launcher icon, package/app/version-code renaming, share target removal, and user certificate trust.
   - Major **Threads X0R** additions (+24 new patches + full UX expansion): DM Ghost Mode (3-layer Read Receipts + Typing Indicator), Feed Post Filter (keywords/#/@/regex + reposts/quotes/links/AI/ghost/verified), Feed Trends & Promo filter, Meta AI prompts suppression, Auto-reveal spoilers, Disable video looping, Custom share domain (`vxthreads.net`/`fixthreads.net`), UI-only Verified Badge hiding, 6 Dark Theme Palettes, 9 Accent Colors (+ Material You integrated dynamically into Settings UI & Floating Tab Bar), Biometric + salted SHA-256 PIN App Lock, Recents & Screenshot Privacy Shield, Allow Screenshots Everywhere (with mutual-exclusion safety), Per-App HTTP Proxy (credentials redacted), 120Hz/90Hz Refresh Rate lock, Disable HDR Brightness Boost, OLED Night Dimmer & Warm Filter, Independent UI Font Scale, Keep Screen Awake, Disable Haptic Feedback, Landscape & Split-Screen unlock, Double-Back to Exit, Remove Invasive Permissions (8 manifest permissions), `zaxor-threads://settings` deep link, in-app 12-language switcher with 100% Vietnamese translation (`537` strings), Local Session Filter Stats, and Safe Media Cache Cleaner.

2. **zeldrisho/morphe-patches** (GPL-3.0)
   - Repository: https://github.com/zeldrisho/morphe-patches
   - Cross-verified feature parity (6 Threads patches on `453.0.0.56.79`: Hide ads, Remove AD_ID permission, Change package name, Change app name, Hide suggested users, Sanitize sharing links), upgraded cleanly to `457.0.0.57.74`.

3. **durgesh0505/chiggi_morphe_patches** (GPL-3.0)
   - Repository: https://github.com/durgesh0505/chiggi_morphe_patches
   - Cross-verified feature parity (4 Threads patches on `434.0.0.41.74`: Hide ads, Remove AD_ID permission, Change package name, Change app name), upgraded cleanly to `457.0.0.57.74`.

4. **MrxSiN/ThreadsHideAds** & **kareemlukitomo/morphe-patches** (GPL-3.0)
   - Independent public reference for Threads ad-filtering concepts.

5. **MorpheApp/morphe-patches** & **ReVanced** (GPL-3.0)
   - Shared patcher contracts, extension setting primitives, and universal Android UX patterns.

6. **Material Design Icons (Pictogrammers)** (Apache-2.0)
   - Vector icon paths used in the Threads X0R settings interface.
