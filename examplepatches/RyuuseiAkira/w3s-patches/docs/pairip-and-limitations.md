# Pairip Bypass & Client/Server Boundaries

## Internal Pairip License Check Bypass

- **Dependency name:** `pairipLicenseBypassPatch` (internal, unnamed — hidden from user selection UI)
- **Attached to:** All user-facing patches
- **Sources:**
  - [`PairipLicenseBypassPatch.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/pairip/PairipLicenseBypassPatch.kt)
  - [`Fingerprints.kt`](../patches/src/main/kotlin/app/w3s/patches/w3schools/misc/pairip/Fingerprints.kt)

### How It Works

W3Schools bundles a Java-level Pairip wrapper (`Lcom/pairip/licensecheck/LicenseClient;`) that verifies Play Store installation/licensing on launch. Re-signed builds that are not installed directly from Google Play fail this check unless neutralized.

`pairipLicenseBypassPatch` locates and stubs:

- `Lcom/pairip/licensecheck/LicenseClient;->checkLicense(Landroid/content/Context;)V` (`PairipCheckLicenseFingerprint`)
- `Lcom/pairip/licensecheck/LicenseClient;->initializeLicenseCheck()V` (`PairipInitializeLicenseCheckFingerprint`)
- `Lcom/pairip/licensecheck/LicenseClient;->connectToLicensingService()V` (`PairipConnectToLicensingServiceFingerprint`, optional)

with `return-void` at instruction index `0`, and enforces `requireMinMatches("Pairip license check", matched, minRequired = 1)` so patching fails fast if a future APK renames or obfuscates all Pairip hooks.

---

## Client-Side vs. Server-Enforced Features

These patches modify only code and assets executed on-device. Features validated on W3Schools' backend remain unchanged:

| Feature | Enforced Where | Patched Behavior |
|---|---|---|
| Lesson energy (`user-energy` / `decrement`) & energy UI | Client-side JS chunks | **Unlocked** + infinity UI (`Unlimited energy`) |
| Sequential curriculum map progression, chapter exercises & overview upsell | Client-side JS chunks | **Unlocked** (`Unlock curriculum map`) |
| Last-visited curriculum map node memory (`LAST_VISITED_LESSON_PREFIX`) | Client-side JS chunk | **Unlocked** for free users (`Remember lesson position`) |
| Lesson completion celebration & haptic count-up | Client-side JS chunk | **Auto-collected** (`Skip completion screens`, optional) |
| One-tap copy button on lesson/quiz code blocks | Client-side JS chunks | **Added** (`Copy code button`) |
| Quiz pre-submit **Fill answer** / **Learn why** & all-type **Show answer** | Client-side JS chunk | **Unlocked** (`Quiz study helper`, optional) |
| `minimumClientBuild` update lockout & Play review prompts | Client-side JS chunk | **Bypassed** (`Bypass forced updates`) |
| Streak, Code Duel, Daily Quests & Settings Billing upsells | Client-side JS chunks | **Hidden** (`Hide upgrade prompts`) |
| True `#000000` AMOLED dark palette & status bar color | CSS chunks + Turbopack bootstrap + JS | **Unlocked** (`AMOLED dark theme`, optional) |
| Two-finger WebView pinch-to-zoom | `capacitor.config.json` + viewport meta | **Unlocked** (`Enable pinch-to-zoom`, optional) |
| Native WebView text scaling (`TextZoomPlugin`) | Client-side JS chunk + Capacitor plugin | **Unlocked** (`Custom text size`, optional) |
| CSS transitions & `prefers-reduced-motion` | CSS chunk + `matchMedia` proxy | **Reduced** (`Reduce motion`, optional) |
| Portrait screen orientation lock | `AndroidManifest.xml` | **Unlocked** (`Allow screen rotation`, optional) |
| Screen timeout during lessons | Android DEX (`BridgeActivity.onResume`) | **Prevented** (`Keep screen awake`, optional) |
| Instant Lynx & lesson speech bubble rendering | Client-side JS chunk | **Unlocked** (`Instant dialogue`, optional) |
| Focus navigation bar (`AppTabBar` & `SideNav`) | Client-side JS chunks | **Customizable** (`Customize navigation bar`, optional) |
| Default-muted Code Duel background music | Client-side JS chunk | **Muted by default** (`Mute Code Duel music`, optional) |
| Home/Advent spotlight tours, chest popups & Duel intro modal | Client-side JS chunks | **Skipped** (`Skip onboarding tours`, optional) |
| Lynx Advent Calendar tab & all 24 doors (`1.0.11+`) | Client-side JS chunks | **Unlocked & unfrozen** (`Unlock Lynx Advent calendar`, optional) |
| Meta AppEvents, AAID, AdServices, RC diagnostics & WebView GTM | Android DEX / XML / Manifest / JS | **Disabled** (`Disable tracking and analytics`, configurable options) |
| Startup `mobile-app-config` cold-start network block | Client-side JS chunk | **Stale-while-revalidate** (`Fast startup`, optional) |
| Startup push prompt, FCM token upload & local reminder nags | Client-side JS chunks | **Disabled** (`Disable push notification prompts`, optional) |
| Google Sign-In on re-signed APK | Android DEX / Manifest | **Supported** via `MicroG-RE support` (optional, configurable vendor) |
| Play license check on startup | Java Pairip client | **Bypassed** automatically (`pairipLicenseBypassPatch`) |
| Avatar customization (`PUT /user/profile`) | Server asset ownership | Rejects unclaimed items (`"Asset is not claimed"`) |
| Code Duel daily quota | Server API | Remains server-enforced |
| Full Access / Hero subscription & trial | Server account entitlements | Remains server-enforced |
| Certification exams | Server account entitlements | Remains server-enforced |
| League XP boost / Streak Freeze | Server state | Remains server-enforced |
| Daily Quests unlocked view | Static placeholder in APK | Mock UI only in `1.0.8`–`1.0.11` (upgrade CTA hidden by `Hide upgrade prompts`) |
