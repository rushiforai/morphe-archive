# 👋 Tokudai's Patches

Clean, ad-free experience, UI decluttering, and reliable enhancements for Android applications, designed for seamless integration with **[Morphe Manager](https://morphe.software)**.

<a href="https://morphe.software/add-source?github=tokudai-vs/tokudai-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

---

## 📱 Supported Applications

| App | Package Name | Compatible Versions | APK Download / Notes |
|---|---|---|---|
| **Airtel** | `com.myairtelapp` | `4.156.2` *(unrestricted in bundle)* | Play Store / APKPure (merge split APKs with [AntiSplit-M](https://github.com/AbdurazaaqMohammed/AntiSplit-M) first) |
| **MyGate** | `com.mygate.user` | `7.42.0`, `7.41.1`, `7.41.0`, `7.40.1`, `7.39.0`, `7.38.2` | [Direct APK (APKCube)](https://apkcube.com/mygate/com.mygate.user) |

---

## 🛡️ MyGate (`com.mygate.user`)

> **Direct APK download:** [APKCube MyGate Archive](https://apkcube.com/mygate/com.mygate.user)  
> Supported and verified on MyGate version **7.42.0** (arm64-v8a).

Available as **5 modular, independent patches** so you can pick and choose exactly what you want:

### 1. 🚫 Remove ads
Comprehensive native and Flutter ad blocking without unwanted UI side effects:
- **MyGate Ad SDK Suppression**: Short-circuits all `MygateAdLoader` methods (`loadAd`, `loadGlobalMastheadAd`, `loadImageAd`, `getMyGateAdData`, `getMyGateMultiAdData`), `FloatingBannerAdHandler`, and disables native ad flags on flats and user profiles.
- **Flutter Binary Ad Sinkhole**: Sinks ad endpoints in `libapp.so` (`cmp.mygate.com`, `classifieds-be.mygate.com`, `metrics.kappa.mgmaglev.xyz`, etc.) to localhost (`127.0.0.1:9099`).
- **Flutter Feed Ad Neutralization**: Injects `USER_PREMIUM_PLAN` / `SOCIETY_PREMIUM_PLAN` into the Flutter MethodChannel payload to eliminate sponsored community notices and feed ads.
- **VIP Crown & Badge Neutralization**: Neutralizes promotional badges and VIP crown icons (`layout_plan_badge.xml`, `view_flat_selection.xml`, `ic_premium_user.svg`, `KotlinUtils.Companion.M`) so they never display.
- **Feature Limits Bypass**: Unlocks frequent delivery, visitor, and cab limits (`freqDelivery`, `surpriseDelivery`, `freqCab`, `freqVisitingHelp`, `freqGuest`).

### 2. 🔔 GmsCore support
Enables 100% working push notifications, gate approval alerts, and e-Intercom on non-root, re-signed APKs using **MicroG-RE**:
- **MicroG-RE Default**: Targets `app.revanced.android.gms` ([MorpheApp/MicroG-RE](https://github.com/MorpheApp/MicroG-RE)) by default, ensuring instant push notifications out of the box while also supporting custom MicroG builds (`app.morphe.android.gms`) via patch options.
- **Package Spoofing & Visibility**: Injects spoofed metadata (`SPOOFED_PACKAGE_NAME` = `com.mygate.user`, `SPOOFED_PACKAGE_SIGNATURE`) and Android 11+ package visibility queries for MicroG-RE.
- **C2DM Redirection**: Rewrites all GCM/C2DM permissions, broadcast receivers, and intent actions to the configured MicroG vendor.
- **Firebase HTTPS Certificate Spoofing**: Patches `X-Android-Cert` HTTP headers during Firebase Installations Service (FIS) token registration to match the original MyGate developer signing certificate (`AAB7E367980DA927FB146E862057CC87CD766987`), avoiding `FIS_AUTH_ERROR`.
- **Approval Notification Routing**: Directly routes visitor approval intents to `NotificationCampaignActivity` rather than `SplashActivity` so instant gate approvals work directly from heads-up alerts.
- **Notification Troubleshooting Diagnostics**: Patches `TestNotificationTroubleshootingViewModel` and `tokenNotFound` checks so the built-in MyGate Notification Troubleshooting screen reports all checks passing.

### 3. 🧭 Hide bottom navigation bar
Streamlines screen real estate:
- **Collapses Bottom Bar**: Hides `@id/bottomNavigationView` and the community button (`@id/btnCommunity`).
- **Full-Screen Layout**: Expands the main view container (`@id/container`) to full height without awkward spacing.

### 4. ⚙️ Clean up Settings page
Eliminates all remaining promotional widgets and blank gaps in Settings:
- **Collapses Bloat Widgets**: Hides plan info cards, referral ("Tell a friend") sections, and subscription management links (`@id/clPlanInfo`, `@id/my_plans`, `@id/cl_tell_a_friend`, `@id/clManageCancelSubscription`).
- **Zero-Gap Layout**: Zeroes out empty margins, padding, and unused horizontal divider lines for a tight, polished UI.

### 5. 🏠 Remove home screen bloat
Keeps the home screen focused purely on gate approvals and household entries:
- **Hides Community Posts**: Removes the "Community Posts" section (`@id/community_list_layout`, `@id/tvCommunity`) from the home screen bottom sheet.
- **Filters Quick Actions**: Strips Community, Feed, Smart Devices, Marketplace, and Settings shortcuts from the Quick Actions grid.

---

## 📱 Airtel (`com.myairtelapp`)

> **Important (Split-APK Requirement):** Airtel ships as an Android App Bundle (split APKs). Before patching in Morphe Manager, export and merge the installed splits into a single monolithic `.apk` using [AntiSplit-M](https://github.com/AbdurazaaqMohammed/AntiSplit-M) (or equivalent).  
> Built and verified on Airtel version **4.156.2** (`arm64-v8a`). Compatibility is left unrestricted in the bundle so you can test across builds, though R8-obfuscated RASP hooks target `4.156.2`.

Available as **10 modular, independent patches** split between re-signed APK compatibility and UI/privacy debloating:

### Security & Compatibility Bypasses (Recommended for Re-Signed APKs)

#### 1. 🔑 Spoof app signature
- **Signing Digest Spoof**: Returns the original Airtel SHA-256 signing certificate digest (`71:70:F9:C3:...`) from `Z.B()`.
- **Installer Check Bypass**: Forces the Play Store installer check (`M5/n.S`) to return `true`.

#### 2. 📜 Disable license check
- **PairIP Neutralization**: Short-circuits `com.pairip.licensecheck.LicenseClient.checkLicense` and its termination runnable (`LicenseClient$1.run`).

#### 3. 🛡️ Disable environment checks
- **Root / Hook / Emulator Checks**: Forces `Z.M()` and `Juspay SessionInfo.isRooted()` to return `false`, and stubs native root, Frida, Magisk, debugger, and emulator checks (`RootCheckerNative`, `NativeSecurity`, `NativeDeviceInfoCheck`) at call sites in `qm/b`.

#### 4. ⏱️ Prevent early termination
- **Threat & Exit Suppression**: Short-circuits Talsec threat broadcast receivers (`u1/q.onReceive`), delayed exit runnables (`y1`, `U0.x`, `U1.run`, `com.myairtelapp.r.h`), and process termination calls (`exit` / `killProcess`) in `C9/l.run`.

#### 5. 🌐 Use standard API endpoints
- **Standard v1 API Routing**: Forces `Nc/f.d()` to return `false` so OTP verification and profile calls use standard v1 endpoints instead of `v2` cryptogram endpoints.

### Privacy & UI Debloat (Independently Toggleable)

#### 6. 🔒 Strip app permissions
- **Manifest Cleanup**: Removes intrusive permissions (`uses-permission` / `uses-permission-sdk-23`), keeping only an allowlist of 12 essential network, notification, wake/foreground-service, vibrate, and biometric permissions.
- **No Permission Nagging**: Short-circuits `Lj/k.e` / `Lj/k.o` so the contextual `"Permissions Needed"` modal never appears.

#### 7. 🧭 Clean bottom navigation
- **Manage & Help Only**: Removes Finance (`payTab`, `money`, `money_tab`) and Shop (`shopTab`, `shop`) tabs across bundled/live layout JSONs and `HomeActivityViewModel` (`getBottomNavOrder()` and `getBottomNavigationOrderedIcons()`).

#### 8. 📷 Hide QR scanner
- **Cleaner Headers & Home**: Strips QR scanner buttons (`scan_qr`, `ScanQR`, `scan_pay`, `Scan any QR`) from headers and hides the floating `"Scan any QR"` pill.

#### 9. 🧹 Debloat home screen
Removes promotional banners, financial cross-sells, Wynk/VMAX ad slots, and blank containers while preserving core telecom features:
- **Layout & Live `getPages` Sanitization**: Filters promotional widgets (`AirGrowthInventory*`, `AirNBA*`, `AirLoan*`, `AirOffer*`, `AirImageBanner*`, `AutoScrollWidget`, `ManageNBASell`, `ManageRewards`, etc.), Wynk/VMAX widget slots, and empty sections from bundled layouts, cached layouts (`z2.c`), and live `getPages` responses.
- **OkHttp Ad Endpoint Filtering**: Clears dedicated ad/offer API payloads (`adtech.wynk.in`, `multiAds`, `growthInventory`, `servicelanding/v1/offers`, `recommendedAddons`, `upsellClp`, `getCuratedSection`, `getOffers`), Settings `Payments & Bank` / `Airtel Privacy Center` cards, Adobe Express tooltips/pills, notification promos, and promotional search hints.
- **Full-Width Services & Native Ad Collapse**: Expands `Services Nugget` cards to full width (`AirGenericSection`), collapses native React Native ad views (`RNBannerAdView`, `RNAdViewContainer`, `AdViewContainer`) to `0x0` `View.GONE`, and emits immediate empty/error callbacks on `RnBridge` ad rails so no grey ad-skeleton boxes linger.
- **Core Features Protected**: Strictly preserves SIM cards, active services, prepaid/postpaid plan details, usage, IR packs, and subscriptions (`serviceslanding/v1/list`, `prepaid/v1/detail`, `irpackcarddetail`, `prepaidAddonWidget`, `widgets/subscriptions`).

#### 10. 📂 Debloat side menu
- **Drawer Cleanup**: Removes `New Connections`, `Airtel Financial Services`, `Bank and UPI`, `Rewards & OTTs`, `Set Hellotunes`, `Refer and Earn`, `Safety Report`, `Airtel Safe`, `Airtel Insider`, and `Transaction History` clutter from `menu_v2.json`, `queryParams.channels`, and live accordion menu APIs.

---

## 📲 How to Use in Morphe Manager

### Step 1: Add Patch Source
- **One-tap:** Tap the **Add to Morphe** button above on your Android device.
- **Manual:**
  1. Open **Morphe Manager** on your Android device.
  2. Tap **Settings** (bottom-right gear) → **Sources**.
  3. Tap the **`+`** (Add Source) button.
  4. Enter the repository URL:
     ```
     https://github.com/tokudai-vs/tokudai-patches
     ```
  5. *(Optional)* If you wish to receive bleeding-edge pre-releases from the `dev` branch, enable the **Pre-release** toggle for this source.

### Step 2: Patch Your App
1. Go to the **Patcher** tab.
2. Tap **Select an application**:
   - **Airtel (`com.myairtelapp`):** Merge the installed split APKs into a standalone `.apk` with [AntiSplit-M](https://github.com/AbdurazaaqMohammed/AntiSplit-M) (tested on `4.156.2`), then select the merged `.apk` via storage in Morphe Manager. Enable all 5 **Security & Compatibility** patches plus whichever **Privacy & UI Debloat** patches you prefer (all 10 recommended for a clean telecom-only experience).
   - **MyGate (`com.mygate.user`):** Choose the installed app or select the compatible APK (`7.42.0`) from [APKCube](https://apkcube.com/mygate/com.mygate.user), and select all 5 MyGate patches.
3. Tap **Patch**.
4. Once patching finishes, tap **Install**.

---

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.5.0](https://github.com/tokudai-vs/tokudai-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**15 patches** across **2 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Airtel**](PATCHES.md#airtel-commyairtelapp) | 10 | — | [`com.myairtelapp`](https://play.google.com/store/apps/details?id=com.myairtelapp) |
| 2 | [**MyGate**](PATCHES.md#mygate-commygateuser) | 5 | `7.38.2`, `7.39.0`, `7.40.1`, `7.41.0`, `7.41.1`, `7.42.0` | [`com.mygate.user`](https://play.google.com/store/apps/details?id=com.mygate.user) |
<!-- PATCHES_END -->

---

## 🛠️ Building Locally

To build the `.mpp` patch bundle locally:
```bash
git clone https://github.com/tokudai-vs/tokudai-patches.git
cd tokudai-patches
./gradlew buildAndroid
```
The compiled patch bundle will be generated at:
```
patches/build/libs/patches-<version>.mpp
```

---

## 📜 License

Licensed under the [GNU General Public License v3.0](LICENSE).
