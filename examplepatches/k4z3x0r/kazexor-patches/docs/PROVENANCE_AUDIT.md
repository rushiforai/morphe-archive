# KazeXor Patches — Complete Provenance Audit

> **Audit Date:** 2026-12-18 · **Baseline Commit:** `6b518e94` (`dev`) · **Machine-Readable Registry:** [`docs/provenance-registry.json`](provenance-registry.json)

## 1. Executive Findings

A repository-wide forensic provenance audit across 1,541 commits (`efc20d2c`, `ef7fd346`, `0783a47a`, `cffadd13`, `7311ee3f`, `6e502c2f`, and `HEAD`) identified and remediated the following systemic provenance and attribution defects:

1. **Historical Attribution Stripping (`cffadd13` & post-`0783a47a` re-additions):**
   - Commit `ef7fd346` (2026-12-10) had properly placed `Modified by https://github.com/k4z3x0r/kazexor-patches` headers on 547 upstream-derived files.
   - Commit `cffadd13` (2026-12-10) claimed a "clean-room re-architecture" (`modified_by = 0`), stripping upstream `Copyright` and `Modified by` notices from **27 files** that remained at the exact same paths with **25%–96% identical code lines** (including `toidicakhia/morphe-app-patches`, `semicoloncolonel/mobile-morphe-patches`, `Akash-Sriram/morphe-google-photos`, `bearinmindcat/morphe-patches`, `lokesh-sparrow/loki-patches`, `Nezumi-2711/morphe-patches`, `zeldrisho/morphe-patches`, and `QWEA0/Liquid-Glass-Android` MIT `Copyright (c) 2025-2026 pandadog`).
   - When previously removed applications were re-introduced, additional upstream-derived files in **Messenger** (`SysAdminDoc/HushMessenger`, `mnhqngl/quang-patches`, `RookieEnough/De-Vanced`, `QWEA0/Liquid-Glass-Android`), **Google Maps** (`ShindouAris/morphe-patches@c1c222e`), **Spotify**, and **SoundCloud** re-entered the tree without their upstream attribution headers.
   - Additionally, **301 core foundation files** in Zalo (`192`) and Locket (`109`) descended directly from the earliest multi-app import commit `efc20d2c` (`Nezumi-2711/morphe-patches` & `RyuuseiAkira/locket-patches`).
2. **Unsupported Clean-Room Claims:**
   - Governance documents (`README.md`, `NOTICE`, `THIRD_PARTY_NOTICES.md`, `docs/UPSTREAM.md`, `docs/PROVENANCE.md`, `AGENTS.md`) claimed "100% clean-room" and `modified_by = 0`, contradicting both Git history and active code.
3. **Remediation Executed:**
   - Restored accurate upstream source/copyright notices and `Modified by https://github.com/k4z3x0r/kazexor-patches` across **340 verified upstream-derived source files**.
   - Restored full MIT License and `Copyright (c) 2025-2026 pandadog` notices on both `LiquidGlassView.java` (Zalo) and `MessengerLiquidGlassView.java` (Messenger).
   - Re-added `toidicakhia/morphe-app-patches` (previously erased from `NOTICE` and `docs/UPSTREAM.md`).
   - Replaced unsupported clean-room claims with evidence-backed classifications in [`docs/provenance-registry.json`](provenance-registry.json).

## 2. Application-Level Classification Matrix (18 Retained Applications)

| App | Package | Target Version | Patches | Classification | License | Primary Upstream Lineage |
| :--- | :--- | :--- | ---: | :--- | :--- | :--- |
| **Booking** | `com.booking` | `71.8.1` | 20 | `VERIFIED_ORIGINAL` | `GPL-3.0-or-later` | None (original/independent) |
| **1.1.1.1 WARP** | `com.cloudflare.onedotonedotonedotone` | `6.38.12` | 5 | `VERIFIED_ORIGINAL` | `GPL-3.0-or-later` | None (original/independent) |
| **Duolingo** | `com.duolingo` | `6.109.5` | 14 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Facebook** | `com.facebook.katana` | `591.1.0.61.56` | 10 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Facebook Lite** | `com.facebook.lite` | `543.0.0.6.108` | 50 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Messenger** | `com.facebook.orca` | `590.0.0.61.199` | 200 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | SysAdminDoc/HushMessenger, SysAdminDoc/HushFacebook, andrewliang25/morphe-patches (+3 more) |
| **Google Maps** | `com.google.android.apps.maps` | `26.50.01.1037654286` | 50 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | ShindouAris/morphe-patches, MorpheApp/MicroG-RE |
| **Google Photos** | `com.google.android.apps.photos` | `8.4.0.1038368332` | 35 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | Akash-Sriram/morphe-google-photos, bearinmindcat/morphe-patches, lokesh-sparrow/loki-patches (+4 more) |
| **Instagram** | `com.instagram.android` | `459.1.0.56.68` | 116 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Threads** | `com.instagram.barcelona` | `459.0.0.50.69` | 19 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Locket Widget** | `com.locket.Locket` | `2.6.0` | 50 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (rebuilt independently from scratch for Native 2.6.0; all legacy Hermes/upstream files removed) |
| **Netflix** | `com.netflix.mediaclient` | `9.96.1 build 16 74920` | 50 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches, ajstrick81/morphe-androidtv-patches |
| **Reddit** | `com.reddit.frontpage` | `2026.50.0` | 18 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **SoundCloud** | `com.soundcloud.android` | `2026.12.04-release` | 11 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | Allvoid/arsound, longthree1/morphe-patches |
| **Spotify** | `com.spotify.music` | `9.2.8.2987` | 49 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | spicetify/morphe-patches, pablobaro/pablobaro-morphe-patches, sircoderin/morphe-patches |
| **Tinder** | `com.tinder` | `17.47.0` | 14 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Waze** | `com.waze` | `5.30.0.0` | 18 | `VERIFIED_INDEPENDENT` | `GPL-3.0-or-later` | None (original/independent) |
| **Zalo** | `com.zing.zalo` | `26.12.02` | 65 | `VERIFIED_UPSTREAM_DERIVED` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches, zeldrisho/morphe-patches, QWEA0/Liquid-Glass-Android (+6 more) |

## 3. Removed Unverified & Redundant Components

| Component | Classification | Patches Removed | Remediation Decision & Evidence |
| :--- | :--- | ---: | :--- |
| **Amazon Music** (`com.amazon.mp3`) | `UNVERIFIED` | 6 | Removed: no verified target APK version (`targets=[null]`), absent from `app-baseline.json`, zero REA/device verification. |
| **File Manager Plus** (`com.alphainventor.filemanager`) | `UNVERIFIED` | 4 | Removed: no verified target APK version (`targets=[null]`), absent from `app-baseline.json`, zero REA/device verification. |
| **Instagram Deferred Stubs** (`com.instagram.android`) | `REDUNDANT` | 134 | Removed: `DEFERRED_REGISTRATION` no-op patches with zero runtime behavior. |
| **Locket Wave 14 Deferred Stubs** (`com.locket.Locket`) | `REDUNDANT` | 10 | Removed: `DEFERRED_REGISTRATION` no-op patches with zero runtime behavior. |

## 4. Restored Upstream-Derived Source Files (340 Total)

All upstream-derived source files are tracked in [`docs/provenance-registry.json`](provenance-registry.json) and enforced permanently by `scripts/provenance_attribution_gate.py --strict`.

### Key Tier-A Explicitly Traced Restorations (39 Files)

| File | License | Restored Upstream Source |
| :--- | :--- | :--- |
| `patches/src/main/kotlin/app/zaxor/patches/locket/camera/AlwaysShowZoomButtonPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/camera/KeepHolidayCaptionsPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/gold/CustomGoldColorPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepReactionAnimationsPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/network/ShowEmailLoginPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/privacy/UsernameLookupBypassPatch.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave9HermesRewriter.kt` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `patches/src/main/kotlin/app/zaxor/patches/messenger/ads/RemoveMetaAiPatch.kt` | `GPL-3.0-or-later` | RookieEnough/De-Vanced, SysAdminDoc/HushMessenger |
| `patches/src/main/kotlin/app/zaxor/patches/messenger/media/FixPhotosPickerPatch.kt` | `GPL-3.0-or-later` | mnhqngl/quang-patches |
| `patches/src/main/kotlin/app/zaxor/patches/messenger/setup/RestoreTrustPatch.kt` | `GPL-3.0-or-later` | SysAdminDoc/HushFacebook, SysAdminDoc/HushMessenger, andrewliang25/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/appearance/HiddenCategoriesPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/AutoSkipPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/BackgroundPlaybackPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisableAutoplayPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/DisablePauseTimeoutPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/EnablePictureInPicturePatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/playback/KeepBrightnessPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/netflix/setup/BypassTamperProtectionPatch.kt` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosCleanAndAiPatches.kt` | `GPL-3.0-or-later` | bearinmindcat/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/photos/media/PhotosMediaAndDcimPatches.kt` | `GPL-3.0-or-later` | RookieEnough/De-Vanced, hmy0901/GPhotos-MediaScanner, lokesh-sparrow/loki-patches, rushiforai/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/soundcloud/shared/SoundCloudHookEngine.kt` | `GPL-3.0-or-later` | Allvoid/arsound, longthree1/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/spotify/shared/SpotifyHookEngine.kt` | `GPL-3.0-or-later` | pablobaro/pablobaro-morphe-patches, sircoderin/morphe-patches, spicetify/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/AmoledThemePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/BrowserQueriesPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/BugLogPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches, https://zaxor-feedback.k4z3x0r.workers.dev/v1/report" |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/BugLogRegistry.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/BypassDriveContactsPermissionPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CallRecordingPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ChangePhotosPickerPackagePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ChatAvatarCometPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ChatHeadsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ChatInfoRowsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ClonePackagePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ConfigurableBackupIntervalPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ConfirmBeforeCallPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches, https://help.zalo.me/" |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ConversationGlassMenuPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CustomAccentColorPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CustomAppIconPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CustomFontPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CustomizeNavigationTabsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/CustomSoundsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/DisableSponsoredAdsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/DisableTelemetryPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/DriveBackupMicroGPatch.kt` | `GPL-3.0-or-later` | zeldrisho/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/EnableStrangerNotificationsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ExtensionClasses.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/FilterPromoNotificationsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/FixVideoCallVolumePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ForceHighestVideoQualityPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/GoogleMapsMicroGPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideBusinessBoxPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideCallEndedToastPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideDeliveryReceiptsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideFeedAdsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideMediaBoxPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideMessageAdsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideOfficialAccountsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideReadReceiptsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideStoryViewsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideTextTypingPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideUpdatePromptsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideZaloVideoAdsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/HideZStyleBusinessPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/InboxFilterChipsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/KeepExpiredMediaPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/LiquidGlassNavigationBarPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/MessageInputLinesPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/MuteAllNotificationsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/NativeSignaturePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/NotificationMarkAsReadPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/OpenLinksExternallyPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/PasscodeRelockGracePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ReadOnlyChatsPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/RemoveBackupMediaLimitPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/RichTextFormattingPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/SaveMediaPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/SearchRecentContactsGridPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/SendPhotoAsFilePatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/UnlimitedQuickMessagesPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ViewOnlineStatusPrivatelyPatch.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `patches/src/main/kotlin/app/zaxor/patches/zalo/ZaxorSettingsCore.kt` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketAccentColorEngine.java` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCelebFinder.java` | `GPL-3.0-or-later` | RyuuseiAkira/locket-patches, https://locket\\.(?:page\\.link|locketcamera\\.com|camera |
| `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketCustomFontManager.java` | `GPL-3.0-or-later` | MorpheApp/morphe-patches, toidicakhia/morphe-app-patches |
| `extensions/locket/src/main/java/app/zaxor/extension/locket/LocketUsernameLookup.java` | `GPL-3.0-or-later` | toidicakhia/morphe-app-patches |
| `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidget.java` | `GPL-3.0-or-later` | ShindouAris/morphe-patches |
| `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidgetReader.java` | `GPL-3.0-or-later` | ShindouAris/morphe-patches |
| `extensions/messenger/src/main/java/app/zaxor/extension/messenger/liquidglass/MessengerLiquidGlassView.java` | `MIT` | QWEA0/Liquid-Glass-Android |
| `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerMediaHelpers.java` | `GPL-3.0-or-later` | SysAdminDoc/HushMessenger |
| `extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerSignature.java` | `GPL-3.0-or-later` | SysAdminDoc/HushFacebook, SysAdminDoc/HushMessenger, andrewliang25/morphe-patches |
| `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixAutoSkipper.java` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixRotationLock.java` | `GPL-3.0-or-later` | semicoloncolonel/mobile-morphe-patches |
| `extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosTimelineSqlRewriter.java` | `GPL-3.0-or-later` | Akash-Sriram/morphe-google-photos |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AccentArsc.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AccentColor.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AccentColorPage.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AccentPalette.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AmoledTheme.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/AppIconPage.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/CustomFont.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/CustomIcon.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/appearance/NativeFontObserver.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/backup/DriveTokenRecovery.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/backup/MapsLocationSource.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/backup/MapsMicroG.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/backup/ZaloMicroGSupport.java` | `GPL-3.0-or-later` | zeldrisho/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/Attribution.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/BugLogExport.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/CrashCapture.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/ExitReasons.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/ExportSummary.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/FeedbackDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/FeedbackReporter.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/Hits.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/LogLine.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/LogRedactor.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/LogStore.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/Patch.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/RingBuffer.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/ZaxorLog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallConfirmation.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallRecorder.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallRecordingUi.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallScreen.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CallVideoCapture.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/CodecSupport.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/GroupAudioMixer.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/GroupCallRecorder.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/GroupVideoScene.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/PauseTimeline.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordIconDrawable.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingCodecs.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingFolder.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingProgress.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingProgressUi.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingSaver.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/RecordingSender.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/call/VideoCallAudioFix.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatHeadAction.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatInfoBridge.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatInfoRows.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ChatOptions.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ExternalLinks.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/MarkAsRead.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/MessageInputLines.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/MuteMentionAll.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/NotificationMarkAsRead.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/OnlineStatus.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/ReadOnlyChats.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/MentionRemap.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextClipboard.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextConfig.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextEditor.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextIcons.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextLog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextParser.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextRanges.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextRecompose.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextRun.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextRuns.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextSend.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextSerializer.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextSpans.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextStyle.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/RichTextToolbar.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/richtext/SvgPath.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/chat/UrlCleaner.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/extras/ZaxorExtras.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/feed/FeedAds.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/HlsDownloader.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/MediaStoreWriter.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/PostPhotoSave.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/PostVideoSave.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/SaveMedia.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/media/ZaloVideoSave.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/InboxFilter.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/MessagesTab.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/messages/OfficialAccounts.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/ConversationGlass.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/GlassTabIndicator.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/liquidglass/LiquidGlassView.java` | `MIT` | QWEA0/Liquid-Glass-Android |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/LiquidGlassNav.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/NavigationTabs.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/NavigationTabsPage.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/navigation/SearchRecentContactsGrid.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/passcode/PasscodeBridge.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/passcode/PasscodeTimeout.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/quickmessage/LocalQuickMessages.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/AudioFormatDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/CodecChoice.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/RestartPrompt.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/SettingsBackup.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/SettingsLabel.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/SettingsLabelDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/VideoQualityDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorAvatar.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorBuildInfo.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorPrefs.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettings.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/Browser.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/SimpleJson.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/shared/ZaloEnv.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/sound/CustomSounds.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/sound/SoundProvider.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ChatAvatarComet.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/LineIcon.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ZaloForm.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ZaloToggle.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/ui/ZaloUi.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/update/Changelog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/update/UpdateChecker.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/update/UpdateDialog.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/update/Version.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/crypto/Argon2id.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/crypto/Blake2b.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/crypto/StreamingAead.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/S3Client.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultChatRow.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultConfig.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultKeys.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultNotifier.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultRestore.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultServices.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultStore.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/VaultWorker.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/ZVault.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/ZVaultBridge.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/ZVaultJobService.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/vault/ZVaultSettings.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |
| `extensions/zalo/src/main/java/app/zaxor/extension/zalo/video/VideoAds.java` | `GPL-3.0-or-later` | Nezumi-2711/morphe-patches |

Additionally, **192 surviving `efc20d2c` Zalo core files** (`Nezumi-2711/morphe-patches` & Zalo community, GPL-3.0) and **109 surviving `efc20d2c` Locket core files** (`RyuuseiAkira/locket-patches`, GPL-3.0) carry restored upstream attribution and `Modified by https://github.com/k4z3x0r/kazexor-patches` headers.
