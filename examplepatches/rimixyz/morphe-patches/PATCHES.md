# Patches

> Generated from `patches-list.json` for **[v1.15.0](https://github.com/rimixyz/morphe-patches/releases/tag/v1.15.0)** (`main`)&nbsp;&nbsp;&middot;&nbsp;&nbsp;**77 patches** across **30 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;back to [README](README.md)

---

## 17TRACK (yqtrack.app)

<img src="https://publicmetadata.co.uk/yqtrack.app" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=yqtrack.app)

**Supported versions:**

| 3.1.6988 |
| :---: |

| Patch | Details |
|---|---|
| <a id="17track-disable-ads-and-tracking"></a>[**Disable ads and tracking**](patches/src/main/kotlin/app/rimixyz/patches/seventrack/DisableAdsAndTrackingPatch.kt) | Blocks all ads, hides the Deals tab and promos, and disables analytics, crash reporting, and advertising ID access. |
| <a id="17track-fix-firebase-after-re-signing"></a>[**Fix Firebase after re-signing**](patches/src/main/kotlin/app/rimixyz/patches/seventrack/FixFirebaseAfterResignPatch.kt) | Restores the original certificate SHA-1 so Firebase Auth (Google login) and push notifications keep working after the APK is re-signed. |

---

## Action Notch (com.androxus.touchthenotch)

<img src="https://publicmetadata.co.uk/com.androxus.touchthenotch" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.androxus.touchthenotch)

**Supported versions:**

| 1.7.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="action-notch-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/actionnotch/DisablePairIpLicenseCheckPatch.kt) | Skips the startup license check that can close patched installs. |
| <a id="action-notch-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/actionnotch/UnlockProPatch.kt) | Unlocks premium features and removes ads locally, without a purchase. |

---

## AmpereFlow (com.androxus.batterymeter)

<img src="https://publicmetadata.co.uk/com.androxus.batterymeter" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.androxus.batterymeter)

**Supported versions:**

| 2.3.4 |
| :---: |

| Patch | Details |
|---|---|
| <a id="ampereflow-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/ampereflow/DisablePairIpLicenseCheckPatch.kt) | Skips the startup PairIP license check so patched installs can launch. |
| <a id="ampereflow-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/ampereflow/UnlockPremiumPatch.kt) | Unlocks all premium features and removes ads. |

---

## Auto Clicker (com.truedevelopersstudio.automatictap.autoclicker)

<img src="https://publicmetadata.co.uk/com.truedevelopersstudio.automatictap.autoclicker" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.truedevelopersstudio.automatictap.autoclicker)

**Supported versions:**

| 2.3.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="auto-clicker-disable-ads-and-tracking"></a>[**Disable ads and tracking**](patches/src/main/kotlin/app/rimixyz/patches/autoclicker/DisableAdsAndTrackingPatch.kt) | Blocks ads, analytics, crash reporting, and advertising ID access. Requires Accessibility (on Android 17, enable Allow restricted settings in app info first if needed). |
| <a id="auto-clicker-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/autoclicker/UnlockProPatch.kt) | Unlocks local Pro features and removes ads. Requires Accessibility (on Android 17, enable Allow restricted settings in app info first if needed). |

---

## Auto Clicker (for Games) (autoclicker.clicker.autoclickerapp.autoclickerforgames)

<img src="https://publicmetadata.co.uk/autoclicker.clicker.autoclickerapp.autoclickerforgames" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=autoclicker.clicker.autoclickerapp.autoclickerforgames)

**Supported versions:**

| 1.4.9 |
| :---: |

| Patch | Details |
|---|---|
| <a id="auto-clicker-for-games-disable-ads"></a>[**Disable ads**](patches/src/main/kotlin/app/rimixyz/patches/autoclickerforgames/RemoveAdsPatch.kt) | Removes ads locally without a purchase. |
| <a id="auto-clicker-for-games-disable-integrity-check"></a>[**Disable integrity check**](patches/src/main/kotlin/app/rimixyz/patches/autoclickerforgames/DisableIntegrityCheckPatch.kt) | Prevents the splash-screen integrity dialog ("corrupted file") on patched builds. |

---

## CleanX (com.xstudios.cleanx)

<img src="https://publicmetadata.co.uk/com.xstudios.cleanx" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.xstudios.cleanx)

**Supported versions:**

| 1.0.10 |
| :---: |

| Patch | Details |
|---|---|
| <a id="cleanx-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/cleanx/DisablePairIpLicenseCheckPatch.kt) | Bypasses the PairIP license check so the patched APK can launch normally. |
| <a id="cleanx-hide-trial-banner"></a>[**Hide trial banner**](patches/src/main/kotlin/app/rimixyz/patches/cleanx/HideTrialBannerPatch.kt) | Hides the free-trial banner on the home screen and the Pro card in Settings. |
| <a id="cleanx-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/cleanx/UnlockPremiumPatch.kt) | Unlocks premium features locally, including swipe clean, video compression, and photo, video, app, contact, and email cleanup. |

---

## Daylio (net.daylio)

<img src="https://publicmetadata.co.uk/net.daylio" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=net.daylio)

**Supported versions:**

| 1.72.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="daylio-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/daylio/UnlockPremiumPatch.kt) | Unlocks all premium features locally. |

---

## Easy Voice Recorder (com.coffeebeanventures.easyvoicerecorder)

<img src="https://publicmetadata.co.uk/com.coffeebeanventures.easyvoicerecorder" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.coffeebeanventures.easyvoicerecorder)

**Supported versions:**

| 3.1.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="easy-voice-recorder-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/easyvoicerecorder/UnlockProPatch.kt) | Unlocks all Pro features locally. Note: downloading the transcription model does not work. |

---

## HabitNow (com.habitnow)

<img src="https://publicmetadata.co.uk/com.habitnow" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.habitnow)

**Supported versions:**

| 2.5.5 |
| :---: |

| Patch | Details |
|---|---|
| <a id="habitnow-bypass-pairip-protection"></a>[**Bypass PairIP protection**](patches/src/main/kotlin/app/rimixyz/patches/habitnow/BypassPairIpPatch.kt) | Bypasses PairIP protection so the patched APK can launch normally. |
| <a id="habitnow-disable-analytics-and-tracking"></a>[**Disable analytics and tracking**](patches/src/main/kotlin/app/rimixyz/patches/habitnow/DisableAnalyticsAndTrackingPatch.kt) | Disables Firebase Analytics and Crashlytics collection and removes advertising ID permissions. |
| <a id="habitnow-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/habitnow/UnlockPremiumPatch.kt) | Unlocks all premium features locally. |

---

## Libra Weight Manager (net.cachapa.libra)

<img src="https://publicmetadata.co.uk/net.cachapa.libra" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=net.cachapa.libra)

**Supported versions:**

| 4.9.17 |
| :---: |

| Patch | Details |
|---|---|
| <a id="libra-weight-manager-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/libra/UnlockProPatch.kt) | Unlocks Pro features and removes ads locally. |

---

## Lollipop Screen Recorder (com.blogspot.byterevapps.lollipopscreenrecorder)

<img src="https://publicmetadata.co.uk/com.blogspot.byterevapps.lollipopscreenrecorder" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.blogspot.byterevapps.lollipopscreenrecorder)

**Supported versions:**

| 4.22.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="lollipop-screen-recorder-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/lollipopscreenrecorder/UnlockProPatch.kt) | Unlocks Pro features locally. |

---

## MyTherapy (eu.smartpatient.mytherapy)

<img src="https://publicmetadata.co.uk/eu.smartpatient.mytherapy" width="48" height="48" align="top" alt="">

**Status:** ⭐ Actively Maintained&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=eu.smartpatient.mytherapy)

**Supported versions:**

| 4.18.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="mytherapy-disable-all-ads"></a>[**Disable all ads**](patches/src/main/kotlin/app/rimixyz/patches/mytherapy/DisableAllAdsPatch.kt) | Blocks all ad formats (banner, native, interstitial, and rewarded), prevents ad SDK initialization, and skips ad consent prompts. |
| <a id="mytherapy-disable-analytics-and-tracking"></a>[**Disable analytics and tracking**](patches/src/main/kotlin/app/rimixyz/patches/mytherapy/DisableAnalyticsAndTrackingPatch.kt) | Disables analytics, attribution, crash diagnostics, and advertising ID permissions. |
| <a id="mytherapy-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/mytherapy/DisablePairIpLicenseCheckPatch.kt) | Bypasses the PairIP license check so the patched APK can launch normally. |
| <a id="mytherapy-local-backup-and-restore"></a>[**Local backup and restore**](patches/src/main/kotlin/app/rimixyz/patches/mytherapy/LocalBackupPatch.kt) | Adds a Local Backup & Restore item to Settings to export/restore local .zip backups (with automatic rollback) and import official MyTherapy Archive CSV history. |
| <a id="mytherapy-unlock-plus-benefits"></a>[**Unlock Plus benefits**](patches/src/main/kotlin/app/rimixyz/patches/mytherapy/UnlockPlusBenefitsPatch.kt) | Unlocks local Plus benefits, including ad-free access, extended calendar history, and PDF export. |

---

## New Star Soccer (com.newstargames.newstarsoccer)

<img src="https://publicmetadata.co.uk/com.newstargames.newstarsoccer" width="48" height="48" align="top" alt="">

**Status:** ⭐ Actively Maintained&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.newstargames.newstarsoccer)

**Supported versions:**

| 4.35 |
| :---: |

| Patch | Details |
|---|---|
| <a id="new-star-soccer-convert-iap-items-to-star-bux"></a>[**Convert IAP items to Star Bux**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/InGameEconomyPatch.kt) | Converts real-money boots, Super NRG drinks, and Pro/Expert agents and trainers into Star Bux purchases in both modern and classic UI, and replaces the dead Buy Bux redirect with an in-game insufficient-funds banner. |
| <a id="new-star-soccer-disable-ads"></a>[**Disable ads**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/DisableAdsPatch.kt) | Blocks interstitial and promo ads and hides the "Games we like" button while keeping opt-in rewarded videos. |
| <a id="new-star-soccer-disable-analytics-and-tracking"></a>[**Disable analytics and tracking**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/DisableAnalyticsAndTrackingPatch.kt) | Disables analytics, startup telemetry, and advertising ID permissions. |
| <a id="new-star-soccer-disable-google-play-games"></a>[**Disable Google Play Games**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/DisableGooglePlayGamesPatch.kt) | Disables broken Google Play Games auto-sign-in on re-signed APKs and hides the dead Play Games button on the Career screen (modern and classic UI). |
| <a id="new-star-soccer-disable-remote-config-and-cloud-overrides"></a>[**Disable remote config and cloud overrides**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/DisableCloudOverridesPatch.kt) | Blocks remote config and cached DLC overrides so local patches are never overwritten, and speeds up startup. |
| <a id="new-star-soccer-disable-retention-notifications"></a>[**Disable retention notifications**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/DisableRetentionNotificationsPatch.kt) | Prevents the game from scheduling local "come back and play" reminder notifications whenever it goes to the background. |
| <a id="new-star-soccer-enhanced-replays-and-mp4gif-export"></a>[**Enhanced replays and MP4/GIF export**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/EnhancedReplaysPatch.kt) | Adds a Replay Studio button during goal replays to customize playback speed, loop, slow-mo overlays, all-chance replays, and export clean HUD-free MP4 videos or animated GIFs. |
| <a id="new-star-soccer-fix-text-input-backspace"></a>[**Fix text input backspace**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/FixTextInputBackspacePatch.kt) | Fixes backspace when typing names in the game by using the in-game keyboard, which has a working delete button. |
| <a id="new-star-soccer-retro-season-selector"></a>[**Retro season selector**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/RetroSeasonSelectorPatch.kt) | Prompts to choose a historical club database (2011–2026) bundled in the APK whenever you start a new career. Existing careers are unaffected. |
| <a id="new-star-soccer-save-backup-and-restore"></a>[**Save backup and restore**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/SaveBackupPatch.kt) | Adds a Backup button to the Career screen (modern and classic UI) to export and restore your full save via the system file picker, with automatic rollback protection. |
| <a id="new-star-soccer-unlock-pro-features"></a>[**Unlock Pro features**](patches/src/main/kotlin/app/rimixyz/patches/newstarsoccer/UnlockProPatch.kt) | Unlocks the Pro license, ad removal, pitches/weather, and special balls locally. |

---

## Notisave (com.tenqube.notisave)

<img src="https://publicmetadata.co.uk/com.tenqube.notisave" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.tenqube.notisave)

**Supported versions:**

| 274.1.3.2 |
| :---: |

| Patch | Details |
|---|---|
| <a id="notisave-disable-ads-and-tracking"></a>[**Disable ads and tracking**](patches/src/main/kotlin/app/rimixyz/patches/notisave/DisableAdsAndTrackingPatch.kt) | Blocks ads, disables analytics and tracking SDKs, and prevents advertising ID lookups. |
| <a id="notisave-translate-to-brazilian-portuguese"></a>[**Translate to Brazilian Portuguese**](patches/src/main/kotlin/app/rimixyz/patches/notisave/TranslatePortuguesePatch.kt) | Adds Brazilian Portuguese translations when the device language is set to Portuguese (Brazil). |
| <a id="notisave-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/notisave/UnlockPremiumPatch.kt) | Unlocks premium features, locked settings, and the ad-free UI locally. |

---

## Period Calendar (com.popularapp.periodcalendar)

<img src="https://publicmetadata.co.uk/com.popularapp.periodcalendar" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.popularapp.periodcalendar)

**Supported versions:**

| 1.80.371 |
| :---: |

| Patch | Details |
|---|---|
| <a id="period-calendar-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/rimixyz/patches/periodcalendar/RemoveAdsPatch.kt) | Removes ads locally (unlocks the separate one-time ad-removal upgrade). |
| <a id="period-calendar-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/periodcalendar/UnlockPremiumPatch.kt) | Unlocks all premium subscription features locally. |

---

## POCO Launcher (com.mi.android.globallauncher)

<img src="https://publicmetadata.co.uk/com.mi.android.globallauncher" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.mi.android.globallauncher)

**Supported versions:**

| RELEASE-7.50.06.2599-10091027 |
| :---: |

| Patch | Details |
|---|---|
| <a id="poco-launcher-enable-non-xiaomi-device-compatibility"></a>[**Enable non-Xiaomi device compatibility**](patches/src/main/kotlin/app/rimixyz/patches/pocolauncher/NonXiaomiCompatibilityPatch.kt) | Enables rootless POCO Launcher on non-Xiaomi Android 14+ devices with native widgets, badges, hidden apps, gestures, icon/label customization, double-tap to lock, and battery optimization. |

---

## Readest (com.bilingify.readest)

<img src="https://publicmetadata.co.uk/com.bilingify.readest" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.bilingify.readest)

**Supported versions:**

| 0.12.26 |
| :---: |

| Patch | Details |
|---|---|
| <a id="readest-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/readest/DisablePairIpLicenseCheckPatch.kt) | Bypasses the PairIP license check so the patched APK can launch normally. |
| <a id="readest-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/readest/UnlockPremiumPatch.kt) | Unlocks premium features gated by the account plan, including cloud sync providers, Anki, and custom translators and voices. |

---

## Recover Deleted Messages (recover.deleted.messages.business.messagerecovery)

<img src="https://publicmetadata.co.uk/recover.deleted.messages.business.messagerecovery" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=recover.deleted.messages.business.messagerecovery)

**Supported versions:**

| 1.0.30 |
| :---: |

| Patch | Details |
|---|---|
| <a id="recover-deleted-messages-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/recoverdeletedmessages/DisablePairIpLicenseCheckPatch.kt) | Bypasses the PairIP license check so the patched APK can launch normally. |
| <a id="recover-deleted-messages-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/recoverdeletedmessages/UnlockPremiumPatch.kt) | Unlocks VIP features and removes ads locally. |

---

## Retro Bowl (com.newstargames.retrobowl)

<img src="https://publicmetadata.co.uk/com.newstargames.retrobowl" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.newstargames.retrobowl)

**Supported versions:**

| 1.6.54 |
| :---: |

| Patch | Details |
|---|---|
| <a id="retro-bowl-free-coaching-credits"></a>[**Free Coaching Credits**](patches/src/main/kotlin/app/rimixyz/patches/retrobowl/FreeCoachingCreditsPatch.kt) | Grants the paid Coaching Credit packs automatically each time the game launches. |
| <a id="retro-bowl-unlock-full-version"></a>[**Unlock Full Version**](patches/src/main/kotlin/app/rimixyz/patches/retrobowl/UnlockFullVersionPatch.kt) | Unlocks the Full Version (Unlimited) for free: team and player editor, weather effects, kickoff returns and 25 Coaching Credits. |

---

## Sleep Cycle (com.northcube.sleepcycle)

<img src="https://publicmetadata.co.uk/com.northcube.sleepcycle" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.northcube.sleepcycle)

**Supported versions:**

| 4.26.48 |
| :---: |

| Patch | Details |
|---|---|
| <a id="sleep-cycle-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/sleepcycle/UnlockPremiumPatch.kt) | Unlocks all premium features locally. |

---

## TDM (com.tdm.manager)

<img src="https://publicmetadata.co.uk/com.tdm.manager" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.tdm.manager)

**Supported versions:**

| 2.2.4 |
| :---: |

| Patch | Details |
|---|---|
| <a id="tdm-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/tdm/UnlockPremiumPatch.kt) | Unlocks the local premium state (permanent ad-free, no subscription required). |

---

## The Catapult (com.byv.TheCatapult)

<img src="https://publicmetadata.co.uk/com.byv.TheCatapult" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.byv.TheCatapult)

**Supported versions:**

| 1.4.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="the-catapult-free-coins"></a>[**Free coins**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult/FreeCoinsPatch.kt) | Makes the real-money coin packs (1,000 / 5,000 / 15,000 / 100,000) free: tapping a pack credits the coins locally without opening the Play billing flow. Pinned to the analyzed v1.4.1 build. |
| <a id="the-catapult-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult/RemoveAdsPatch.kt) | Removes interstitial and banner ads by blocking their load/show calls in the MAX plugin bridge, granting the local effect of the paid remove-ads purchase. Rewarded ads are untouched. |

---

## The Catapult 2 (com.byv.TheCatapult2)

<img src="https://publicmetadata.co.uk/com.byv.TheCatapult2" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.byv.TheCatapult2)

**Supported versions:**

| 8.3.7 |
| :---: |

| Patch | Details |
|---|---|
| <a id="the-catapult-2-free-gems"></a>[**Free gems**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult2/FreeGemsPatch.kt) | Makes paid gem packs free: tapping a pack credits the gems locally without opening Play billing. Rewarded ad bonus untouched. |
| <a id="the-catapult-2-free-specials"></a>[**Free specials**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult2/FreeSpecialsPatch.kt) | Makes the paid special items free: tapping a special grants it locally without opening the Play billing flow or spending gems. |
| <a id="the-catapult-2-instant-ad-rewards"></a>[**Instant ad rewards**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult2/InstantAdRewardsPatch.kt) | Claims rewarded ad bonuses instantly without watching the ad. Loading of rewarded ads is unchanged. |
| <a id="the-catapult-2-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult2/RemoveAdsPatch.kt) | Removes interstitial and banner ads, granting the local effect of the paid remove-ads purchase. Rewarded ads are untouched. |
| <a id="the-catapult-2-unlock-vip"></a>[**Unlock VIP**](patches/src/main/kotlin/app/rimixyz/patches/thecatapult2/UnlockVipPatch.kt) | Grants paid VIP benefits for free, including double coins, the daily VIP chest, the Premium wheel segment, and ad-free play. |

---

## The Couple (Days in Love) (com.ibillstudio.thedaycouple)

<img src="https://publicmetadata.co.uk/com.ibillstudio.thedaycouple" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.ibillstudio.thedaycouple)

**Supported versions:**

| v4.0.11 |
| :---: |

| Patch | Details |
|---|---|
| <a id="the-couple-days-in-love-hide-trial-dialog"></a>[**Hide trial dialog**](patches/src/main/kotlin/app/rimixyz/patches/thedaycouple/UnlockPremiumPatch.kt) | Hides the subscription free-trial dialog shown when entering the app. |
| <a id="the-couple-days-in-love-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/thedaycouple/UnlockPremiumPatch.kt) | Unlocks Premium and Premium Plus features locally, including legacy features and the digital album quota. |

---

## The Day Before (com.aboutjsp.thedaybefore)

<img src="https://publicmetadata.co.uk/com.aboutjsp.thedaybefore" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.aboutjsp.thedaybefore)

**Supported versions:**

| v5.3.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="the-day-before-remove-ads"></a>[**Remove ads**](patches/src/main/kotlin/app/rimixyz/patches/thedaybefore/RemoveAdsPatch.kt) | Removes ads locally (unlocks the separate one-time ad-removal upgrade). |
| <a id="the-day-before-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/thedaybefore/UnlockPremiumPatch.kt) | Unlocks premium subscription features locally. |

---

## TheNotch (com.dattatech.thenotch)

<img src="https://publicmetadata.co.uk/com.dattatech.thenotch" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.dattatech.thenotch)

**Supported versions:**

| 0.1.52 |
| :---: |

| Patch | Details |
|---|---|
| <a id="thenotch-disable-pairip-license-check"></a>[**Disable PairIP license check**](patches/src/main/kotlin/app/rimixyz/patches/thenotch/DisablePairIpLicenseCheckPatch.kt) | Skips the startup license check that can close patched installs. |
| <a id="thenotch-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/thenotch/UnlockProPatch.kt) | Unlocks Pro features locally, including the locked history view and notification ball, without a purchase. |

---

## Video Downloader (video.downloader.videodownloader.tube)

<img src="https://publicmetadata.co.uk/video.downloader.videodownloader.tube" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=video.downloader.videodownloader.tube)

**Supported versions:**

| 1.49.0 |
| :---: |

| Patch | Details |
|---|---|
| <a id="video-downloader-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/videodownloader/UnlockPremiumPatch.kt) | Unlocks premium features, hides the VIP banner, and removes banner ads. |

---

## Wrestling Revolution (air.WRCareer)

<img src="https://publicmetadata.co.uk/air.WRCareer" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=air.WRCareer)

**Supported versions:**

| 2.150.64 |
| :---: |

| Patch | Details |
|---|---|
| <a id="wrestling-revolution-disable-ads-and-tracking"></a>[**Disable ads and tracking**](patches/src/main/kotlin/app/rimixyz/patches/wrestlingrevolution/RemoveYodo1AdsAndAnalyticsPatch.kt) | Blocks all ads (while still granting in-game rewards) and disables bundled analytics tracking. |
| <a id="wrestling-revolution-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/wrestlingrevolution/UnlockProPatch.kt) | Unlocks the Pro license locally, including the editor and full career content. |

---

## XRecorder (videoeditor.videorecorder.screenrecorder)

<img src="https://publicmetadata.co.uk/videoeditor.videorecorder.screenrecorder" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=videoeditor.videorecorder.screenrecorder)

**Supported versions:**

| 2.5.6.1 |
| :---: |

| Patch | Details |
|---|---|
| <a id="xrecorder-disable-ads"></a>[**Disable ads**](patches/src/main/kotlin/app/rimixyz/patches/xrecorder/DisableAdsPatch.kt) | Blocks app-open ads. |
| <a id="xrecorder-disable-analytics-and-tracking"></a>[**Disable analytics and tracking**](patches/src/main/kotlin/app/rimixyz/patches/xrecorder/DisableAnalyticsAndTrackingPatch.kt) | Disables Firebase Analytics, Crashlytics, and advertising ID permissions. |
| <a id="xrecorder-disable-receipt-upload"></a>[**Disable receipt upload**](patches/src/main/kotlin/app/rimixyz/patches/xrecorder/DisableReceiptUploadPatch.kt) | Experimental: blocks subscription token uploads. Server-side entitlements remain unchanged. |
| <a id="xrecorder-disable-remote-config"></a>[**Disable remote config**](patches/src/main/kotlin/app/rimixyz/patches/xrecorder/DisableRemoteConfigPatch.kt) | Blocks Firebase Remote Config overrides for ads and the server address. |
| <a id="xrecorder-unlock-pro"></a>[**Unlock Pro**](patches/src/main/kotlin/app/rimixyz/patches/xrecorder/UnlockProPatch.kt) | Unlocks local Pro tools and ad-free mode. AI features and credits still require server validation. Known issue: the Edit tab may crash on some devices. |

---

## YourLife Simulator (com.holandastudios.yourlife)

<img src="https://publicmetadata.co.uk/com.holandastudios.yourlife" width="48" height="48" align="top" alt="">

**Status:** 📦 One-off / As-is&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Play Store](https://play.google.com/store/apps/details?id=com.holandastudios.yourlife)

**Supported versions:**

| 1.1.3 |
| :---: |

| Patch | Details |
|---|---|
| <a id="yourlife-simulator-free-store"></a>[**Free store**](patches/src/main/kotlin/app/rimixyz/patches/yourlife/FreeStorePatch.kt) | Makes all store items free locally (both real-money and diamond items). Do not combine with Remove paid content. |
| <a id="yourlife-simulator-remove-login"></a>[**Remove login**](patches/src/main/kotlin/app/rimixyz/patches/yourlife/BypassLoginPatch.kt) | Skips the sign-in screen so the game opens without an account (disables account cloud saves). |
| <a id="yourlife-simulator-remove-paid-content"></a>[**Remove paid content**](patches/src/main/kotlin/app/rimixyz/patches/yourlife/RemovePaidPatch.kt) | Empties the store, disables purchases, and stops rewarded ads so paid content stays locked. Do not combine with Unlock premium, Free store, or Unlock all trips. |
| <a id="yourlife-simulator-unlock-all-trips"></a>[**Unlock all trips**](patches/src/main/kotlin/app/rimixyz/patches/yourlife/UnlockPremiumPatch.kt) | Counts every trip as owned, raising the passport stamps and the shop prestige travel score. Do not combine with Remove paid content. |
| <a id="yourlife-simulator-unlock-premium"></a>[**Unlock premium**](patches/src/main/kotlin/app/rimixyz/patches/yourlife/UnlockPremiumPatch.kt) | Unlocks ad-free mode (including instant rewards), permanent 2x speed, and paid finance/admin packs. Do not combine with Remove paid content. |

---

## Universal

| Patch | Details | Options |
|---|---|---|
| <a id="universal-spoof-install-source"></a>[**Spoof install source**](patches/src/main/kotlin/app/rimixyz/patches/shared/installer/SpoofInstallSourcePatch.kt) | Makes the app think it was installed from Google Play. Useful when an app blocks features because it detects a sideloaded install. | • Store to impersonate |
