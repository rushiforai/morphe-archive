# Patches

> Generated from `patches-list.json` — **v1.8.1** (`main`) · **85 patches** across **6 apps** · back to [README](README.md)

---

## Battery Guru (com.paget96.batteryguru)

**Supported versions:** `2.5.1.3`

| Patch | Details |
|---|---|
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Clean Manifest** | Removes selected advertising, telemetry, billing and CrashGuard declarations. May affect purchases and integrations. |
| **Disable Ad Consent** | Disables the UMP advertising consent processing entry points. |
| **Disable Ads** | Disables selected RTB ad loading entry points and the Google Play services availability check. |
| **Disable Analytics** | Disables Firebase Analytics collection and selected analytics initialization and reporting methods. |
| **Disable Crash Reporting** | Disables Firebase Crashlytics automatic collection and explicit exception reporting. |
| **Disable CrashGuard** | Disables CrashGuard native library loading, native calls and startup, and removes its native library. |
| **Disable Update Check** | Disables the in-app update check and download prompt. |
| **Hide Premium Icon** | Hides the Premium icon without changing subscription status or click actions. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |
| **Unlock Premium** | Changes local subscription plan flags and subscription state. |

---

## Neat Reader (com.gzhi.neatreader.r2.main)

**Supported versions:** `8.3.5`

| Patch | Details |
|---|---|
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Clean Manifest** | Removes selected telemetry, advertising and unused integration declarations. May affect purchases, WeChat and background tasks. |
| **Custom Membership Text** | Changes the Simplified Chinese membership label to the text specified in patch options.<br><sub>Options: Membership text</sub> |
| **Disable Analytics** | Disables application analytics and crash reporting while retaining the Firebase libraries. |
| **Hide Book Upload Indicator** | Hides upload indicators without disabling uploads or download indicators. |
| **Hide Bottom Navigation Items** | Hides the selected cloud and membership tabs from the bottom navigation bar.<br><sub>Options: Hide cloud tab, Hide premium tab</sub> |
| **Hide Membership Promotions** | Hides membership upgrade controls on the account page. |
| **Remove Split Resources** | Removes splits0.xml and split and distribution stamp metadata. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |
| **Remove pairip protection** | Removes Pairip classes and unused constant holder, and restores the original Application. |

---

## Pixel Studio (com.PixelStudio)

**Supported versions:** `5.57`

| Patch | Details |
|---|---|
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Clean Manifest** | Removes selected advertising, analytics, billing and unused integration declarations. May affect related features. |
| **Disable AppCenter** | Skips AppCenter initialization and event reporting while preserving startup callbacks. |
| **Disable IronSource** | Disables selected IronSource calls to prevent errors when opening the About page. |
| **Disable Unity Ads** | Uses the unsupported platform implementation instead of initializing the Android ads SDK. |
| **Disable Yandex Metrica** | Uses the dummy Metrica implementation instead of the Android SDK. |
| **Enable Pro** | Unlocks Pro features. |
| **Remove Split Resources** | Removes splits0.xml and split and distribution stamp metadata. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |
| **Remove Unused SDKs** | Removes advertising, Firebase and selected analytics SDKs after repairing shared DEX dependencies. May affect related integrations. |

---

## vomic漫 (vomic.v1)

**Supported versions:** `1.3.0`

| Patch | Details |
|---|---|
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Clean Manifest** | Removes selected advertising, analytics, advertising ID and Weibo declarations. May affect related integrations. |
| **Disable Ads** | Disables the Pangle Flutter advertising plugin. |
| **Disable Advertising ID** | Disables Huawei and Honor advertising ID access while preserving the original error callbacks. |
| **Disable Analytics** | Disables the Umeng Flutter plugin. |
| **Disable Reading Ad Dialog** | Disables the automatic reading ad promotion dialog without changing membership status. |
| **Disable Weibo Integration** | Disables the Weibo Flutter plugin. Weibo login and sharing may be unavailable. |
| **Hide Profile Ad Entry** | Hides the advertising entry in the profile toolbar. |
| **Hide Reading Ads** | Hides chapter advertising areas and the reward-ad promotion entry without changing membership status. |
| **Hide Screenshot Feedback** | Hides the feedback overlay shown after taking a screenshot. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |
| **Remove Unused SDKs** | Removes the disabled advertising, analytics, advertising ID and Weibo SDK classes and selected files. May affect related integrations. |

---

## 小米音乐 (com.miui.player)

**Supported versions:** `4.41.1.23-R`

| Patch | Details |
|---|---|
| **Block Membership Web Pages** | Closes hybrid web pages whose home URL contains vip, including non-promotional membership pages. |
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Fix Xiaomi Account Login** | Requests system account access when needed. Login remains automatic after authorization. |
| **Hide Headphone Promotion Dialog** | Suppresses the Bluetooth headphone promotion dialog. |
| **Hide Home Ads** | Hides the home page promotional banner card. |
| **Hide Home Membership Entry** | Hides the green membership entry icon on the home page. |
| **Hide Home Membership Promotions** | Hides the home page membership promotion card, including its status display. |
| **Hide Membership Center Bottom Entry** | Hides the bottom membership center entry on the My page. |
| **Hide Membership Information Text** | Hides the membership information text on the My page. |
| **Hide Mini Player Promotion Bubbles** | Suppresses promotional and playback-related bubbles handled by the mini player bubble manager. |
| **Hide My Page Ads** | Hides the promotional banner on the My page. |
| **Hide Player Membership Promotions** | Suppresses the membership marketing popup in the player. |
| **Hide Player Progress Bar Ads** | Hides the promotional ad entry on the player progress bar. |
| **Hide Recent Songs Promotion** | Hides the membership promotion based on recently played VIP songs. |
| **Hide Subscription Promotions** | Hides membership subscription and renewal prompts on the My page. |
| **Hide Vocal Accompaniment Badge** | Hides the vocal accompaniment badge in the player. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |

---

## 微博国际版 (com.weico.international)

**Supported versions:** `7.0.0`

| Patch | Details |
|---|---|
| **Clean APK Files** | Removes selected auxiliary files from the APK root. May affect some features. |
| **Clone App** | Changes the installation package, matching DEX strings, and required manifest identifiers. |
| **Default Home Tab** | Opens the Recommendations tab by default when available. |
| **Disable Feed Ads** | Prevents feed ad insertion and filters existing ad posts. |
| **Disable Splash Ads** | Disables splash ads on cold and warm starts. |
| **Fix Image Viewer Back** | Finishes the transparent image viewer activity when its dialog is canceled by the system. |
| **Fix Signature Compatibility** | Uses the original APK certificate for local signature queries after re-signing. |
| **Hide Comment Recommendations** | Prevents recommendation cards from being inserted between comments. |
| **Hide Detail AI Icon** | Hides the AI icon on the post detail page. |
| **Hide Discovery Banner** | Replaces the discovery banner with a zero-height view. |
| **Hide Discovery VIP Lite Icon** | Hides the VIP Lite icon on the discovery page. |
| **Hide Feed VIP Icon** | Hides VIP icons in feeds without changing membership state. |
| **Hide First Discovery Entry** | Hides the first entry in the discovery shortcuts. |
| **Hide Message Help Menu** | Hides the help menu on the messages page. |
| **Hide Profile Badge** | Hides the profile tab badge. |
| **Hide Profile Item Indicators** | Hides right-side text and notification badges in profile items. |
| **Hide Profile Menu Items** | Hides Customer service and Set home background from the profile page. |
| **Hide Profile VIP Card** | Hides the VIP promotion card on the profile page. |
| **Hide Profile VIP Icon** | Hides the VIP icon in the profile header. |
| **Hide Search Audio** | Hides the hot audio promotion on discovery and search pages. |
| **Hide Search Hot Icons** | Hides icons next to hot search entries. |
| **Hide Settings Promotions** | Hides Recommend to friends and Rate us from the settings page. |
| **Hide VIP Settings** | Filters the VIP-exclusive settings entry from the profile list. |
| **Remove Unused Languages** | Removes translations except the selected languages, keeping default resources.<br><sub>Options: Languages to keep</sub> |
| **Rename App** | Replaces Weibo Lite branding in string resources with Weibo. |

---
