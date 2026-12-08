# Tinder X0R — Cross-Repository Feature Parity & Superset Matrix (`FEATURE_PARITY_MATRIX.md`)

> **Superset Summary:** Tinder X0R (`36` patches for `com.tinder` `17.45.0`) integrates **100% of WaggBR (`13`)**, **100% of Kirby1997 (`15`)**, and **100% of AWTMODS** client-side capabilities—migrated to zero-R8-hardcoding anchors with live runtime toggles—plus **`19` original KazeXor non-root innovations**.

| Capability / Feature | WaggBR (`17.45.0`, 13) | Kirby1997 (`17.41.0`, 15) | AWTMODS | **Tinder X0R (`17.45.0`, 36)** | Default | Live Toggle |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **In-App Bilingual Settings Hub (`Tinder X0R` VI/EN, 8 Studios, Search, Master Pause, Quick Profiles + Undo, SAF/Clipboard JSON)** | — | — | — | **YES (Original)** | ON | Hub |
| **Unlimited Rewind (Free accounts, no paywall/ad gate)** | Yes | Yes | — | **YES (Upgraded, 0-R8)** | ON | Yes |
| **Distance First on Swipe Cards (`Main` & `Curated` decks)** | Yes | — | — | **YES (Upgraded, cached reflection)** | ON | Yes |
| **Block User Button on Swipe Deck (repurposed First Impression)** | Yes | — | — | **YES (Upgraded, allowlisted traversal)** | ON | Yes |
| **Swipe Session Stats & Counter (Offline Likes/Passes/Super/Rewind/Blocked)** | — | — | — | **YES (Original)** | ON | Yes |
| **Confirm before Super Like (Anti-misclick dialog)** | — | — | — | **YES (Original)** | OFF | Yes |
| **Version Badge Watermark (`· Tinder X0R`)** | Yes | — | — | **YES (Dynamic `public.xml` ID)** | ON | Yes |
| **Remove Swipe-Stack Ads (Google Ads + `AdRec` Main/Curated + Nimbus)** | Yes | Yes | Yes | **YES (3-layer superset)** | ON | Yes |
| **Remove Sponsored Chat Messages (`/7214/mat.tinder`)** | Yes | Yes | — | **YES (Upgraded, dead-reg hook)** | ON | Yes |
| **Remove Offer Notification Pill** | Yes | Yes | — | **YES (Upgraded)** | ON | Yes |
| **Remove Plan Banners & Upgrade Cards (Profile/Settings/Discovery/Likes CTA)** | Yes | Yes | Yes | **YES (Multi-surface superset)** | ON | Yes |
| **Remove Upsell Dialogs (MyLikes/Boost/Primetime/Headless/Secret Admirer)** | Yes | Yes | Yes | **YES (Zero-scratch Activity/Dialog)** | ON | Yes |
| **Disable Likes You Gold Upsell Modal** | — | Yes | — | **YES (Migrated to 17.45.0)** | ON | Yes |
| **Disable Watch-an-Ad Rewarded Video Sheets (Bouncer & Rewind)** | — | Yes | — | **YES (Migrated to 17.45.0)** | ON | Yes |
| **Disable Paywall Flow (`LaunchPaywallFlow`, Opt-In)** | — | Yes | Yes | **YES (Migrated, live toggle)** | OFF | Yes |
| **Disable Dynamic Paywall Sheet (`PaywallDialogFragment`, Opt-In)** | — | Yes | — | **YES (Migrated, safe Main Looper)** | OFF | Yes |
| **Disable Consent / CMP Prompt (Manual Settings preserved, Opt-In)** | — | Yes | — | **YES (Migrated, manual-safe)** | OFF | Yes |
| **Block Screenshot (API 34+) & Screen-Recording (API 35+) Detection** | — | — | — | **YES (Original)** | ON | Yes |
| **Ghost Typing Indicator (Scarlet WebSocket `V`/`Z`)** | — | — | — | **YES (Original)** | ON | Yes |
| **Block Ad & Attribution Trackers (`AD_ID`/AdServices/AppsFlyer/FAN)** | — | Partial | — | **YES (Full permission + SDK block)** | ON | Yes |
| **Sanitize Sharing & Copied Links (`tinder.com`/`gotinder.com`/`onelink.me`)** | — | — | — | **YES (Original, OneLink-safe)** | ON | Yes |
| **Biometric / Salted PBKDF2-HMAC-SHA256 (`100k`) PIN App Lock** | — | — | — | **YES (Original, Master-Pause immune)** | OFF | Auth |
| **Hide App in Recents (`FLAG_SECURE`, per-window owned)** | — | — | — | **YES (Original, auth-gated disable)** | OFF | Auth |
| **Double-Back to Exit (Fragment-safe root back-stack guard)** | — | — | — | **YES (Original)** | ON | Yes |
| **Fix Google Ads WebView Preconnect Startup Crash** | Yes | — | — | **YES (Zero-R8 coroutine anchor)** | ON | Yes |
| **Spoof Signature (Fix FCM Push on Non-Root Builds, Strict UID Isolation)** | Yes | — | — | **YES (Zero-insert `PackageInfo`/`SigningInfo`)** | ON | Yes |
| **Floating `X0R` Quick-Access Pill (In-window, zero overlay perm)** | — | — | — | **YES (Original)** | ON | Yes |
| **AMOLED Pure Black Theme (`#000000`, reversible)** | — | — | — | **YES (Original)** | ON | Yes |
| **Screen Comfort & OLED Night Dimmer (`0%–65%` warm/neutral)** | — | — | — | **YES (Original)** | ON | Yes |
| **120Hz High Refresh Rate (reversible)** | — | — | — | **YES (Original)** | ON | Yes |
| **Disable Haptic Feedback (`View` & `Vibrator` virtual calls)** | — | — | — | **YES (Original)** | OFF | Yes |
| **Keep Screen On (per-window tracked)** | — | — | — | **YES (Original)** | OFF | Yes |
| **Global Crash Handler, Redacted Logs & 3-Crash Safe Mode** | — | — | — | **YES (Original)** | ON | Yes |
| **Custom Launcher App Name (`Tinder X0R`)** | — | — | — | **YES (Original, build-time)** | OFF | Build |
| **Change Package Name (`com.tinder.x0r` Side-by-Side Clone)** | — | — | — | **YES (Original, full manifest isolation)** | OFF | Build |
| **Disable Play Store Auto-Updates (`Int.MAX_VALUE` + real `PackageInfo`)** | — | — | — | **YES (Original, build-time)** | OFF | Build |
