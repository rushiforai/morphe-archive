# MightyMich's Patches 🩹
[![build](https://img.shields.io/badge/build-passing-brightgreen)](https://github.com)
[![License](https://img.shields.io/badge/License-GPL_v3-yellow.svg)](https://opensource.org/licenses/GPL-3.0)
[![GitHub All Releases](https://img.shields.io/github/downloads/mich111discord/MightyMichs-Patches/total)](https://github.com/mich111discordMightyMichs-Patches/releases)

[![Latest Release](https://img.shields.io/github/v/release/mich111discord/Mightymichs-Patches?style=for-the-badge&color=blueviolet&logo=github)](https://github.com/mich111discord/Mightymichs-Patches/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-0095D5?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)

> [!WARNING]
> **Please exercise caution for now.** I don't take any responsibility for using my Whatsapp patches and can't guarantee that your account won't get banned. Follow the discussion in [Issue #94](https://github.com/mich111discord/MightyMichs-Patches/issues/94).


## ⚠️ Disclaimer

**AI-Generated Patches Notice:** 
Most patches in this repository are autonomously generated or assisted by AI models (such as Grok). 

* **No Warranty:** These scripts and patches are provided "as is", without warranty of any kind. They may break your app, or summon digital gremlins. Use them at your own risk.
* **Found a Bug?** If a patch fails or behaves unexpectedly, please open a detailed [Issue](https://github.com/mich111discord/MightyMichs-Patches/issues) with reproduction steps and logs so we can fix it. PRs are always welcome! 🚀
  
## 🗝️ All the new releases are signed using private key.

## ⚠️ Warning for [whatsapp patches](https://github.com/mich111discord/MightyMichs-Patches/blob/main/patches/src/main/kotlin/mightymich/morphe/patches/com.whatsapp/README_GUI.md)

## ❓ About

Patches for the best apps from Playstore🛍️

<!-- TODO: Update this about section with a brief introduction/summary about this repo and what it offers. -->

### How to use these patches 🤔
Click The image below.

<a href="https://morphe.software/add-source?github=mich111discord/MightyMichs-Patches"><img src="https://mightymich.web1337.net/src/img/MightyMichs-Patches/Add-to-Morphe-badge-1.png" alt="Add to Morphe" height="300"></a>


Or

[Download MPP](https://mightymich.web1337.net/Projekty/MightyMichs-Patches/download/latest/mpp?from=github)

## 🩹 Patches list

<!-- PATCHES_START EXPANDED -->
> **[v1.25.2](https://github.com/mich111discord/MightyMichs-Patches/releases/tag/v1.25.2)**&nbsp;&nbsp;•&nbsp;&nbsp;`main`&nbsp;&nbsp;•&nbsp;&nbsp;105 patches total
<details open>
<summary>📦 WhatsApp&nbsp;&nbsp;•&nbsp;&nbsp;21 patches</summary>
<br>

**🎯 Supported versions:**

| 2.26.48.72 | 2.26.47.82 | 2.26.46.82 | 🧪&nbsp;2.26.46.0 | 2.26.45.99 | 2.26.45.93 | 2.26.43.76 | 2.26.43.75 | 🧪&nbsp;2.26.43.74 | 🧪&nbsp;2.26.43.72 | 🧪&nbsp;2.26.44.70 | 🧪&nbsp;2.26.42.70 |
| :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [App icon](#app-icon) | Choose a blue/red/gold launcher icon, or pick a PNG from your phone. | • Style<br>• Custom icon PNG |
| [Black AMOLED theme (Experimental)](#black-amoled-theme-experimental) | Forces dark / night mode gates and depends on pure-black color resources for OLED. Experimental — may miss some screens. |  |
| [Black AMOLED theme (resources)](#black-amoled-theme-resources) | Sets common background / surface colors to pure black for OLED. Pairs with the night-mode gate patch. Experimental. |  |
| [Bypass software expired / force update](#bypass-software-expired-force-update) | Skips client-side software-expired, force-upgrade, and OTP version-block dialogs ("Something is wrong with your version…"). Soft-success. Use a current official base APK; pair with Fix registration / OTP. |  |
| [Enable local backup (gates)](#enable-local-backup-gates) | Soft-bypasses client gates that block local chat backup when Google Drive / Play Services appear missing. Prefer offline Databases folder. |  |
| [Enable local backup (manifest)](#enable-local-backup-manifest) | Sets android:allowBackup=true so the package can participate in device backup agents (Seedvault / adb). Does not implement Drive. |  |
| [Enable scheduled messages (Experimental)](#enable-scheduled-messages-experimental) | Forces local is_scheduled_messages / schedule entry gates. Server may still block create/send. Soft-success on 2.26.48.x. |  |
| [Fix registration / OTP version block](#fix-registration-otp-version-block) | Suppresses the "Something is wrong with your version of WhatsApp" dialog and related registration blocks during OTP. Soft-success; use a current base APK. Server-side rejection of modified builds may still apply. |  |
| [Freeze last seen (Experimental)](#freeze-last-seen-experimental) | Stops sending last-seen presence updates when possible. Soft-success on 2.26.48.x. | • Freeze last seen |
| [HD media (Experimental)](#hd-media-experimental) | Forces local HD / original media quality gates. Server may still recompress. Soft-success. | • Prefer original quality |
| [Keep deleted messages](#keep-deleted-messages) | Show messages that were deleted for everyone. Client-side only; already-wiped history cannot be restored. | • Highlight deleted messages |
| [MicroG compatibility](#microg-compatibility) | Treats Google Play Services checks as successful so WhatsApp works better with microG. Does not replace microG itself. |  |
| [Mods settings entry](#mods-settings-entry) | Reserves a MightyMich row in Settings. Full dialog wiring needs the settings-list fingerprint for this WhatsApp build. Off by default to avoid install issues. |  |
| [Mods settings resources](#mods-settings-resources) | Adds English strings for the MightyMich section in WhatsApp Settings. |  |
| [Raise linked devices limit (Experimental)](#raise-linked-devices-limit-experimental) | Raises client-side linked PC/Web device limit (option Max linked devices, default 10). Server may still cap companions. Soft-success on 2.26.48.x. | • Max linked devices |
| [Read receipts](#read-receipts) | Blocks outgoing read receipts (blue ticks). Local read state is kept. |  |
| [Remove Meta AI](#remove-meta-ai) | Hides Meta AI on the chats home screen (FAB / pill), related hub entry points, and common feature gates. Does not delete existing Meta AI chats. | • Aggressive hide |
| [Spoof shared location (Experimental)](#spoof-shared-location-experimental) | Optional one-shot location pin helpers (lat/lng options). USE ONLY LAWFULLY AND ETHICALLY under local law. Soft-success. Live location not supported. | • Snapshot latitude<br>• Snapshot longitude |
| [Typing indicator](#typing-indicator) | Adds an optional typing-indicator control. Stock behavior by default; enable in MightyMich settings to hide when you type. Soft-success. |  |
| [Usage data](#usage-data) | Disables Falco analytics event logging and uploads. Leaves crash reporting and core WAM/registration telemetry alone. |  |
| [View once media](#view-once-media) | Allow reopening and saving view once photos and videos. |  |

</details>

<details open>
<summary>📦 SofaScore&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 26.09.21 | 26.11.09 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Login Requirements](#bypass-login-requirements) | Skips SofaScore login requirement by forcing isLoggedIn to true. |  |
| [Unlock Premium & Remove Ads](#unlock-premium-remove-ads) | Unlocks SofaScore premium and disables ads. |  |

</details>

<details open>
<summary>📦 Screen Translate&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 7.5.00112 | v7.5.00112 | 7.3.10123 | v7.3.10123 | 7.3.00961 | v7.3.00961 |
| :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Play install gate](#bypass-play-install-gate) | Skips PairIP / Play installer checks that block sideloaded Screen Translate builds with the "Get this app from Play" dialog. |  |
| [Unlock Premium Features](#unlock-premium-features) | Unlocks Screen Translate Premium features and disables premium-only gates. |  |

</details>

<details open>
<summary>📦 Adobe Lightroom&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 12.0.11 | 12.0.02 | 🧪&nbsp;12.0.0 | 🧪&nbsp;9.1.1 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Play installer / integrity check](#bypass-play-installer-integrity-check) | Skips client checks that force a Play Store reinstall after sideload (getInstallerPackageName / integrity / redirect-to-playstore). Soft-success on 12.0.x. |  |
| [Bypass force update (Lightroom)](#bypass-force-update-lightroom) | Skips client force-update / outdated checks that block export. Soft-success. |  |
| [Unlock Lightroom Premium](#unlock-lightroom-premium) | Forces local premium / paid entitlement checks so exports and paid tools unlock offline. Cloud AI quotas may still apply. Soft-success. |  |

</details>

<details open>
<summary>📦 Knowunity&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 6.49.6 | 🧪&nbsp;6.49.5 | 🧪&nbsp;6.49.4 | 🧪&nbsp;6.48.5 | 🧪&nbsp;6.50.0 | 🧪&nbsp;6.51.0 |
| :---: | :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass Play installer check](#bypass-play-installer-check) | Skips client checks that force a Google Play reinstall after sideload (installer package, force-update, redirect-to-Play). Soft-success. |  |
| [Unlock Premium](#unlock-premium) | Unlocks Knowunity Pro (and optional Max flags) via local isPro / isMax / RevenueCat isActive gates. Soft-success on 6.49.6. | • Unlock Pro<br>• Unlock Max (experimental) |

</details>

<details open>
<summary>📦 Duolingo&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 6.106.7 | 🧪&nbsp;6.106.0 | 🧪&nbsp;6.105.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable login integrity](#disable-login-integrity) | Soft-bypasses Play Integrity / SecuritySignal checks that can block patched logins. Soft-success. |  |
| [MightyMich settings entry](#mightymich-settings-entry) | Prepares MightyMich strings. Use Unlock Premium options in Morphe Manager for Super / Max / energy. In-app row is soft. |  |
| [MightyMich settings resources](#mightymich-settings-resources) | Adds English strings for the MightyMich section in Duolingo. |  |
| [Unlock Premium](#unlock-premium) | Unlocks Super and/or Max flags and optional full energy. Configure via MightyMich options. Soft-success. | • Unlock Super<br>• Unlock Max<br>• Full energy |

</details>

<details open>
<summary>📦 MiXplorer&nbsp;&nbsp;•&nbsp;&nbsp;4 patches</summary>
<br>

**🎯 Supported versions:**

| 6.71.15 | 6.71.14 | 6.71.12 | 6.71.10 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable signature verification](#disable-signature-verification) | Allows re-signed MiXplorer builds by adding the installed signing cert fingerprint to the internal allow-list. |  |
| [Hide browser Download component](#hide-browser-download-component) | Removes DownloadActivity intent-filters so MiXplorer is not offered in browser/Firefox download choosers. |  |
| [Limit Copy to share menu](#limit-copy-to-share-menu) | Removes CopyActivity VIEW filters (open-with) while keeping SEND filters so Copy remains in the system share menu. |  |
| [Remove HTTP/HTTPS intent filters](#remove-http-https-intent-filters) | Strips http/https schemes from VIEW/BROWSABLE intent-filters so MiXplorer is not offered for web links. |  |

</details>

<details open>
<summary>📦 Finch&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 3.73.235 | 🧪&nbsp;3.73.0 | 🧪&nbsp;3.72.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Disable telemetry](#disable-telemetry) | Reduces Adjust / analytics style callbacks where possible. Flutter Sentry/Amplitude may still run partially. |  |
| [Unlock Plus](#unlock-plus) | Forces RevenueCat Plus entitlement and local isPlus/isPro checks. Soft-success. |  |

</details>

<details open>
<summary>📦 ESET Mobile Security&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 12.0.17.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Enable premium license](#enable-premium-license) | Best-effort unlock of ESET premium UI / client-side license flags. Native libems + server checks may still limit some features. |  |

</details>

<details open>
<summary>📦 Telegram&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 13.4.6 | 🧪&nbsp;13.4.5 | 🧪&nbsp;13.4.4 | 🧪&nbsp;13.3.0 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Fix login (Play Integrity / SafetyNet)](#fix-login-play-integrity-safetynet) | Unsticks phone-number login after re-sign by softening SafetyNet / Play Integrity gates used for Firebase SMS (issue #80). Soft-success on 13.4.6. |  |
| [Unlock Telegram Premium](#unlock-telegram-premium) | Unlocks Telegram Premium features by forcing isPremium() to return true. |  |

</details>

<details open>
<summary>📦 InShot&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.243.1555 | 2.214.1539 | 🧪&nbsp;2.240.1552 | 🧪&nbsp;2.238.1550 | 🧪&nbsp;2.230.1545 |
| :---: | :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Fix video engine on re-sign](#fix-video-engine-on-re-sign) | Stops libisvideoengine.so from terminating the process after the APK is re-signed. Supports arm64-v8a / armeabi-v7a; patterns cover 2.214.x and newer builds that still issue kill(pid, 9). |  |
| [Unlock Premium](#unlock-premium) | Enables InShot Pro entitlements offline: export without watermark, no interstitial ads, and access to paid effects, transitions, stickers and HD. Built-in AI features that validate the store signature in native code may still refuse a re-signed package. |  |

</details>

<details open>
<summary>📦 Hongguo&nbsp;&nbsp;•&nbsp;&nbsp;3 patches</summary>
<br>

**🎯 Supported versions:**

| 7.4.7.32 | 🧪&nbsp;7.4.7 | 🧪&nbsp;7.4.5.69 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Force Indonesian language (Experimental)](#force-indonesian-language-experimental) | Attempts to force app_language / locale preference to Indonesian if the build exposes that gate. Does not translate Chinese strings. Experimental. |  |
| [Force ad-free (Experimental)](#force-ad-free-experimental) | Forces local ad-free / no-ad VIP flags. Some interstitial ads may still load from server. Experimental. |  |
| [Unlock Premium / VIP](#unlock-premium-vip) | Forces local VIP / unlock gates so locked short-drama episodes are treated as unlocked. Server DRM may still block some streams. Soft-success. |  |

</details>

<details open>
<summary>📦 TikTok&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 47.4.3 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Force region](#force-region) | Forces TikTok store_region-related getters to a chosen ISO country code. Soft-success on new builds. | • Region (ISO country) |
| [Remove ads](#remove-ads) | Disables common TikTok ad load/show methods (best-effort). |  |

</details>

<details open>
<summary>📦 Nova Launcher&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 7.0.58 | 8.0.8 | 8.8.8 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove Internet permission (Nova)](#remove-internet-permission-nova) | Removes INTERNET permission from Nova Launcher and disables network-only entry points so Nova does not crash. |  |
| [Unlock Prime](#unlock-prime) | Unlocks Nova Launcher Prime by bypassing the static (isPrime) gate. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 HiTV&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 2.1.1 | 🧪&nbsp;4.3.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Remove Viewing/Download Restrictions](#remove-viewing-download-restrictions) | Relaxes client-side download and viewing login/pass gates. Soft-success; server limits may remain. |  |
| [Unlock VIP](#unlock-vip) | Forces local VIP / member / premium and film-unlock gates. Soft-success on packed Flutter builds. |  |

</details>

<details open>
<summary>📦 Pou&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.4.139 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlimited Coins](#unlimited-coins) | Gives unlimited coins in Pou. |  |
| [Unlock everything](#unlock-everything) | Sets shop item prices to zero and relaxes lock UI gates so items can be obtained freely (works best with Unlimited coins). |  |

</details>

<details open>
<summary>📦 SideMe&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 1.19.5 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlimited Energy](#unlimited-energy) | Optional: tries to bypass lesson energy limits. Off by default (aggressive matching previously caused startup crashes). |  |
| [Unlock Premium](#unlock-premium) | Unlocks SideMe Super / Premium by forcing UserSubscription.isActive to true. |  |

</details>

<details open>
<summary>📦 MX Player Pro&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;1.93.4 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock MX Player Pro](#unlock-mx-player-pro) | Unlocks MX Player Pro by disabling ads and forcing pro status. |  |

</details>

<details open>
<summary>📦 Photoshop Express&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 18.5.45 | 🧪&nbsp;18.5.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Photoshop Express Premium](#unlock-photoshop-express-premium) | Forces local premium / entitlement checks so paid tools and exports unlock offline. Cloud features may still require Adobe login. Soft-success. |  |

</details>

<details open>
<summary>📦 Adobe Photoshop&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.7.0.2322 | 🧪&nbsp;1.7.0 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Photoshop Premium](#unlock-photoshop-premium) | Forces local Adobe Photoshop entitlement checks to paid/ENTITLED. Cloud-only features may still require a server-side Adobe subscription. |  |

</details>

<details open>
<summary>📦 Adobe Premiere&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 26.5.0 | 🧪&nbsp;26.4.1 | 🧪&nbsp;26.3.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premiere Premium](#unlock-premiere-premium) | Forces local Adobe Premiere entitlement checks (CC services / isPremium gates). Core editing is already free; cloud AI credits remain server-side. |  |

</details>

<details open>
<summary>📦 Mouse Jiggler&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.0.94 | 🧪&nbsp;1.0.93 | 🧪&nbsp;1.0.92 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks Mouse Jiggler Premium by forcing RevenueCat entitlement isActive gates. Soft-success on 1.0.94+ Flutter builds. |  |

</details>

<details open>
<summary>📦 Call Filter&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.50.2 | 🧪&nbsp;1.50.1 | 🧪&nbsp;1.50.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Forces Call Filter subscription gates so premium and cloud blocklist features work. Soft-success. |  |

</details>

<details open>
<summary>📦 Mangra - Manga Translator&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.5 | 1.7 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks Mangra Pro by forcing RevenueCat isActive gates and app isPro flags. Soft-success on 1.5+ / 1.7. |  |

</details>

<details open>
<summary>📦 My Drama&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.81.0 | 🧪&nbsp;1.82.0 | 🧪&nbsp;1.86.0 | 🧪&nbsp;1.87.0 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Forces Adapty access levels and subscriptions to active/lifetime so My Drama treats the account as premium. |  |

</details>

<details open>
<summary>📦 DramaWave&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.0.70 | 🧪&nbsp;2.0.61 | 🧪&nbsp;2.0.51 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Forces DramaWave VIP / VIP Pro local checks (UserInfo and related flags). |  |

</details>

<details open>
<summary>📦 iDrama&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.36.5 | 🧪&nbsp;1.36.4 | 🧪&nbsp;1.36.3 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Forces local VIP checks (isVip / isVipVideo / benefits) so locked episodes and VIP UI open on the client. |  |

</details>

<details open>
<summary>📦 VivaCut&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.9.9 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks VivaCut Pro by forcing IapService.F()Z to return true. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 DramaBox&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 7.0.0 | 🧪&nbsp;6.9.3 | 🧪&nbsp;6.4.0 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Forces DramaBox VIP checks and unlocks section/chapter lock flags so premium episodes do not freeze. Server-side DRM may still apply. |  |

</details>

<details open>
<summary>📦 MagoVideo&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.7.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium](#unlock-premium) | Unlocks MagoVideo premium / VIP (no watermark, pro features). |  |

</details>

<details open>
<summary>📦 PhotoApp&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.8.1 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium ](#unlock-premium) | Unlocks PhotoApp Premium by forcing UserViewModel.isPremium to true. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 Remini&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Experimental)](#unlock-premium-experimental) | Unlocks Remini premium gates client-side when found. Soft-success; server quotas may still apply. May be unstable on some builds. |  |

</details>

<details open>
<summary>📦 Polarr&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 6.12.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Experimental)](#unlock-premium-experimental) | Unlocks Polarr Premium by forcing isPremium to true. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 Camera Opus Companion&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;1.2.21 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Experimental)](#unlock-premium-experimental) | Unlocks Camera Opus Companion premium by forcing the license check to return true. WARNING: May cause crashes. |  |
| [Wear Engine Scope Fix (Experimental)](#wear-engine-scope-fix-experimental) | Fixes Wear Engine scope authorization errors by forcing the error code check to succeed. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 Photex Companion&nbsp;&nbsp;•&nbsp;&nbsp;2 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium (Experimental)](#unlock-premium-experimental) | Unlocks Photex Companion premium by forcing the license check to return true. WARNING: May cause crashes. |  |
| [Wear Engine Scope Fix (Experimental)](#wear-engine-scope-fix-experimental) | Fixes Wear Engine scope authorization errors in Photex Companion by forcing the error code check to succeed. WARNING: May cause crashes. |  |

</details>

<details open>
<summary>📦 Audio Editor&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.01.64.0916 | 2.01.65.1014 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in Audio Editor. |  |

</details>

<details open>
<summary>📦 Calendar&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.07.34.0918 | 2.07.37.1026 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in Calendar. |  |

</details>

<details open>
<summary>📦 记账助手&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.16.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Unlocks permanent VIP in the accounting app. |  |

</details>

<details open>
<summary>📦 ReelShort&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 4.2.60 | 4.2.20 | 🧪&nbsp;4.2.00 | 🧪&nbsp;4.1.90 |
| :---: | :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces local VIP membership and unlocks episode lock / paywall flags so locked chapters do not freeze the player. Does not forge server purchases. |  |

</details>

<details open>
<summary>📦 TrebEdit&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.6.7 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Unlocks TrebEdit premium by forcing the premium check to return true.  |  |

</details>

<details open>
<summary>📦 Arc Player&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.3.4 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Unlocks Arc Player premium by forcing isPremiumUser to return true. |  |

</details>

<details open>
<summary>📦 My Diary&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.04.16.0813 | 1.04.17.0918 | 1.04.19.1027 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in My Diary. |  |

</details>

<details open>
<summary>📦 Music Player&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.02.165.0923 | 1.02.170.1026 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in Music Player. |  |

</details>

<details open>
<summary>📦 Ringtone Maker: Music Cutter&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.01.99.0909 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in Ringtone Maker. |  |

</details>

<details open>
<summary>📦 To-Do List&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.02.94.0925 | 1.03.38.0924 | 1.03.41.1022 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in To-Do List. |  |

</details>

<details open>
<summary>📦 Voice Changer&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.02.111.0915 | 1.02.112.1013 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Premium Features](#unlock-premium-features) | Forces the purchase verification method to always return true, unlocking premium features in Voice Changer.  |  |

</details>

<details open>
<summary>📦 Days Matter&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 2.0.57 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro Features](#unlock-pro-features) | Unlocks Days Matter Pro by forcing the pro flag to true. |  |

</details>

<details open>
<summary>📦 Device Info&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| v3.2.3.0 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro Features](#unlock-pro-features) | Forces the 'is_pro_user' check to always return true, unlocking Pro features in Device Info. |  |

</details>

<details open>
<summary>📦 Music Pitcher Radio&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 1.43 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro Features](#unlock-pro-features) | Forces 'proActivated' and 'subscriptionActivated' to true, unlocking Pro features in Music Pitcher Radio. |  |

</details>

<details open>
<summary>📦 Video Guru&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 🧪&nbsp;1.371.93 | 🧪&nbsp;1.621.196 |
| :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock Pro Features](#unlock-pro-features) | Unlocks Pro features in Video Guru by forcing the premium check method a()Z to return true. |  |

</details>

<details open>
<summary>📦 Huanxiu Sleep&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 3.14.8 |
| :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock SVIP Features](#unlock-svip-features) | Unlocks Huanxiu SVIP by forcing getSvipStatus to return 3 (SVIP). |  |

</details>

<details open>
<summary>📦 Wearfit Pro&nbsp;&nbsp;•&nbsp;&nbsp;1 patch</summary>
<br>

**🎯 Supported versions:**

| 5.6.22 | 🧪&nbsp;hw_5.6.22 | 🧪&nbsp;5.5.83 |
| :---: | :---: | :---: |

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Unlock VIP](#unlock-vip) | Forces local VIP / member flags (isVip, isVipUser) so Wearfit Pro treats the account as subscribed. Soft-success on 5.6.22. |  |

</details>

<details open>
<summary>🌐 Universal&nbsp;&nbsp;•&nbsp;&nbsp;10 patches</summary>
<br>

| 💊&nbsp;Patch | 📜&nbsp;Description | ⚙️&nbsp;Options |
|----------|----------------|-----------|
| [Bypass in-app purchase](#bypass-in-app-purchase) | Best-effort local Play Billing bypass for offline games (Purchase state = PURCHASED, acknowledged = true). Does not defeat server-side validation. |  |
| [Change app name](#change-app-name) | Sets a custom application / launcher display name (strings.xml + manifest labels). | • App name |
| [Change package name](#change-package-name) | Appends ".mightymich" to the package name by default. Changing the package name of the app can lead to unexpected issues. | • Package name<br>• Update permissions<br>• Update providers |
| [Change version code](#change-version-code) | Overrides android:versionCode (and optional versionName). | • Version code<br>• Version name |
| [Disable PairIP license check](#disable-pairip-license-check) | Bypasses PairIP LicenseClient installer/license checks that block sideloaded or re-signed apps with a Play Store paywall dialog. |  |
| [Disable ads (basic)](#disable-ads-basic) | Best-effort no-op of common ad SDK load/show methods. |  |
| [Disable all telemetry](#disable-all-telemetry) | Best-effort disable of Firebase/AppsFlyer/Mixpanel/Segment style track methods. |  |
| [Remove Flag Secure](#remove-flag-secure) | Best-effort clear of FLAG_SECURE so screenshots and screen recording are not blocked. |  |
| [Remove INTERNET permission](#remove-internet-permission) | Removes INTERNET / ACCESS_NETWORK_STATE permissions from the manifest. |  |
| [Spoof device & network](#spoof-device-network) | Spoofs device model/manufacturer, hides common root/emulator signals, and can force simple in-app network type checks. | • Device model<br>• Manufacturer<br>• Hide root<br>• Hide emulator<br>• Connection type |

</details>

<!-- PATCHES_END -->

### 🛠️ Building locally

- Run `./gradlew buildAndroid`
- The built patches .mpp file is found in `patches/build/libs/patches-*.mpp`
- Patch the mpp file using [Morphe-Desktop](https://github.com/MorpheApp/morphe-desktop)
  like any other patch bundle.

See the [Morphe documentation](https://github.com/MorpheApp/morphe-documentation) for more information.

## 📜 License
MightyMich (mich111discord) Patches are licensed under the [GNU General Public License v3.0](LICENSE)
