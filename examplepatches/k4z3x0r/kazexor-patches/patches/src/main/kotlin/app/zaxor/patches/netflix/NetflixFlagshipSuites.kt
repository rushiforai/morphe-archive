/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/netflix/NetflixFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Curated 14-suite Netflix Flagship catalog (consolidated from 71, 0 feature loss)

package app.zaxor.patches.netflix

import app.morphe.patcher.patch.patch
import app.zaxor.patches.netflix.ads.blockUmaPopupsPatch
import app.zaxor.patches.netflix.ads.declutterHomeFeedPatch
import app.zaxor.patches.netflix.ads.disableSmartDownloadsPatch
import app.zaxor.patches.netflix.ads.hideGamesRowsPatch
import app.zaxor.patches.netflix.ads.hidePauseAdsPatch
import app.zaxor.patches.netflix.ads.hidePlayerButtonsPatch
import app.zaxor.patches.netflix.ads.hideRatingPromptPatch
import app.zaxor.patches.netflix.ads.muteFeedTrailersPatch
import app.zaxor.patches.netflix.ads.removeNavTabsPatch
import app.zaxor.patches.netflix.ads.skipAdsPatch
import app.zaxor.patches.netflix.appearance.amoledDarkThemePatch
import app.zaxor.patches.netflix.appearance.appRefreshRatePatch
import app.zaxor.patches.netflix.appearance.autoSelectProfilePatch
import app.zaxor.patches.netflix.appearance.customBrowseFontScalePatch
import app.zaxor.patches.netflix.appearance.disableHapticFeedbackPatch
import app.zaxor.patches.netflix.appearance.doubleBackExitPatch
import app.zaxor.patches.netflix.appearance.enableSplitScreenPatch
import app.zaxor.patches.netflix.appearance.grayscaleBrowseModePatch
import app.zaxor.patches.netflix.appearance.hiddenCategoriesPatch
import app.zaxor.patches.netflix.appearance.skipStartupSplashPatch
import app.zaxor.patches.netflix.appearance.storageArtworkCleanerPatch
import app.zaxor.patches.netflix.appearance.thermalPlaybackGovernorPatch
import app.zaxor.patches.netflix.appearance.unlockCatalogLanguagesPatch
import app.zaxor.patches.netflix.appearance.watchTimeGuardPatch
import app.zaxor.patches.netflix.appearance.watchlistNotesPatch
import app.zaxor.patches.netflix.playback.audioChannelBalancePatch
import app.zaxor.patches.netflix.playback.audioVolumeBoostPatch
import app.zaxor.patches.netflix.playback.autoPauseNoisyPatch
import app.zaxor.patches.netflix.playback.autoSkipPatch
import app.zaxor.patches.netflix.playback.backgroundPlaybackPatch
import app.zaxor.patches.netflix.playback.cinemaNightFilterPatch
import app.zaxor.patches.netflix.playback.customControlsTimeoutPatch
import app.zaxor.patches.netflix.playback.customHoldSpeedPatch
import app.zaxor.patches.netflix.playback.customSeekStepPatch
import app.zaxor.patches.netflix.playback.customSubtitleStylePatch
import app.zaxor.patches.netflix.playback.defaultVideoZoomPatch
import app.zaxor.patches.netflix.playback.disableAutoplayPatch
import app.zaxor.patches.netflix.playback.disablePauseTimeoutPatch
import app.zaxor.patches.netflix.playback.disablePostPlayShrinkPatch
import app.zaxor.patches.netflix.playback.earHealthGuardPatch
import app.zaxor.patches.netflix.playback.enablePictureInPicturePatch
import app.zaxor.patches.netflix.playback.expandedPlaybackSpeedPatch
import app.zaxor.patches.netflix.playback.hideContentAdvisoryPatch
import app.zaxor.patches.netflix.playback.highContrastSubtitleBoxPatch
import app.zaxor.patches.netflix.playback.horizontalSwipeSeekPatch
import app.zaxor.patches.netflix.playback.keepBrightnessPatch
import app.zaxor.patches.netflix.playback.keepScreenAwakePatch
import app.zaxor.patches.netflix.playback.offlineDownloadTweaksPatch
import app.zaxor.patches.netflix.playback.perDeviceAudioProfilesPatch
import app.zaxor.patches.netflix.playback.playerABLoopPatch
import app.zaxor.patches.netflix.playback.playerOrientationPatch
import app.zaxor.patches.netflix.playback.playerSwipeGesturesPatch
import app.zaxor.patches.netflix.playback.playerTouchLockPatch
import app.zaxor.patches.netflix.playback.preferredLanguagePatch
import app.zaxor.patches.netflix.playback.removeBitrateCapPatch
import app.zaxor.patches.netflix.playback.respectRotationLockPatch
import app.zaxor.patches.netflix.playback.sceneBookmarksPatch
import app.zaxor.patches.netflix.playback.skipStillWatchingPatch
import app.zaxor.patches.netflix.playback.unlockCodecsAndHdrPatch
import app.zaxor.patches.netflix.playback.volumeKeySeekPatch
import app.zaxor.patches.netflix.privacy.blockPromoNotificationsPatch
import app.zaxor.patches.netflix.privacy.blockTelemetryPatch
import app.zaxor.patches.netflix.privacy.bypassForcedUpdatePatch
import app.zaxor.patches.netflix.privacy.hideDeviceIdentifiersPatch
import app.zaxor.patches.netflix.privacy.netflixAppLockPatch
import app.zaxor.patches.netflix.privacy.sanitizeShareLinksPatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_ADS
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_PRIVACY
import app.zaxor.patches.netflix.shared.NetflixConstants.CATEGORY_SETTINGS
import app.zaxor.patches.netflix.shared.NetflixConstants.COMPATIBILITY_NETFLIX
import app.zaxor.patches.netflix.shared.NetflixConstants.EXTENSION_FILE

/**
 * Curated 11 composed Netflix Flagship Suites (plus 3 standalone patches:
 * Per-app SOCKS5 / HTTP proxy, Custom app name, Disable Play Store auto-updates = 14 total).
 * Consolidates all 71 Netflix patches with zero feature loss and zero external name collisions.
 */

@Suppress("unused")
val netflixCoreHubSuitePatch = patch(
    name = "Netflix X0R Core & Aurora Hub",
    description = "[10 Features] • Widevine-L1 Safe Clean-Room Native Launch Guard (libkxguard.so 16 KB BTI/PAC) • Aurora X0R v5.1 Spatial Glass Fullscreen Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios & Undo • 1-Tap Safe Mode • Live Hook Health & Crash Flight Recorder • Opt-In X0R Update Radar • Portable .kxprof Backup • Bypass Forced Update • Symlink-Safe Storage & Artwork Cache Cleaner",
    default = true,
) {
    category(CATEGORY_SETTINGS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        bypassTamperProtectionPatch,
        netflixSettingsMenuPatch,
        bypassForcedUpdatePatch,
        storageArtworkCleanerPatch,
    )
}

@Suppress("unused")
val netflixAdFreeHomeSuitePatch = patch(
    name = "Ad-Free & Clean Home Feed Shield",
    description = "[10 Features] • Skip Pre/Mid/Post-Roll Video Ads • Hide Pause Ads • Block UMA Promo & Upsell Popups • Declutter Home Feed Rows • Hide Games Rows • Hide Play Store Rating Prompts • Mute Browse & Feed Trailers • Remove Bottom Navigation Tabs • Disable Smart Downloads • Block Promo Notifications & Permission Nags",
    default = true,
) {
    category(CATEGORY_ADS)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        skipAdsPatch,
        hidePauseAdsPatch,
        blockUmaPopupsPatch,
        declutterHomeFeedPatch,
        hideGamesRowsPatch,
        hideRatingPromptPatch,
        muteFeedTrailersPatch,
        removeNavTabsPatch,
        disableSmartDownloadsPatch,
        blockPromoNotificationsPatch,
    )
}

@Suppress("unused")
val netflixCodecsHdrSuitePatch = patch(
    name = "Cinema Codecs, HDR & Bitrate Suite",
    description = "[8 Features] • Unlock AV1, HDR10, Dolby Vision & AV1 HDR10+ • Remove Cellular 600 kbps Bitrate Cap • Offline Download & Surround Tweaks • Background Playback • Always-Available Picture-in-Picture • Split-Screen Multi-Window • Auto-Select Profile • Skip Startup Splash & Tudum Sound",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        unlockCodecsAndHdrPatch,
        removeBitrateCapPatch,
        offlineDownloadTweaksPatch,
        backgroundPlaybackPatch,
        enablePictureInPicturePatch,
        enableSplitScreenPatch,
        autoSelectProfilePatch,
        skipStartupSplashPatch,
    )
}

@Suppress("unused")
val netflixSmartSkipBingeSuitePatch = patch(
    name = "Smart Skip, Autoplay & Binge Controls",
    description = "[8 Features] • Auto-Skip Intros, Recaps & Credits • Control Trailer & Next-Episode Autoplay • Disable Pause Timeout • Disable Post-Play Credit Shrink • Skip 'Are you still watching?' Prompt • Hide Content Advisory & Rating Badge • Local Watch-Time Binge Guard • 7-Day Watch Sparkline & Bedtime Pacer",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        autoSkipPatch,
        disableAutoplayPatch,
        disablePauseTimeoutPatch,
        disablePostPlayShrinkPatch,
        skipStillWatchingPatch,
        hideContentAdvisoryPatch,
        watchTimeGuardPatch,
    )
}

@Suppress("unused")
val netflixPlayerToolboxSuitePatch = patch(
    name = "Player X0R Toolbox, Speed & Bookmarks",
    description = "[10 Features] • Draggable Spatial Glass In-Player X0R Quick Toolbox • Precision A-B Dialogue Loop • Language Learning Quote Study Lab (1-Tap -3s @ 0.75x Slow Replay + Anki .csv Export) • Per-Title Player Profile Memory (LRU 200) • 32 Timestamped Scene Bookmarks • Expanded & Persistent Playback Speed • Custom Hold-to-Speedup Rate • Custom Double-Tap Seek Step • Custom Player Controls Auto-Hide Timeout • Keep Screen Awake, Sleep Timer & Hide Player Overlay Buttons",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerABLoopPatch,
        sceneBookmarksPatch,
        expandedPlaybackSpeedPatch,
        customHoldSpeedPatch,
        customSeekStepPatch,
        customControlsTimeoutPatch,
        keepScreenAwakePatch,
        hidePlayerButtonsPatch,
    )
}

@Suppress("unused")
val netflixProGesturesZoomSuitePatch = patch(
    name = "Pro Gestures, Zoom & Touch Lock",
    description = "[8 Features] • MX-Style Vertical Brightness & Volume Swipe Gestures • Horizontal Swipe-to-Seek Gesture • Volume-Key Long-Press Seek (works under Touch Lock) • 1-Tap Player Child Touch Lock • Default Fill-Screen Video Zoom • Custom Player Orientation Lock • Enforce System Landscape Rotation Lock • Preserve System Screen Brightness",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        playerSwipeGesturesPatch,
        horizontalSwipeSeekPatch,
        volumeKeySeekPatch,
        playerTouchLockPatch,
        defaultVideoZoomPatch,
        playerOrientationPatch,
        respectRotationLockPatch,
        keepBrightnessPatch,
    )
}

@Suppress("unused")
val netflixProAudioSuitePatch = patch(
    name = "Pro Audio Boost, Balance & Ear Guard",
    description = "[5 Features] • Hardware Loudness Enhancer Volume Boost • Left/Right Stereo Channel Balance (-100% to +100%) • Safe Listening Ear Health Guard • Per-Device Audio Profiles (Headphones/Speaker/BT) • Auto-Pause on Headphone Disconnect (Widevine-L1 safe)",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        audioVolumeBoostPatch,
        audioChannelBalancePatch,
        earHealthGuardPatch,
        perDeviceAudioProfilesPatch,
        autoPauseNoisyPatch,
    )
}

@Suppress("unused")
val netflixSubtitlesLanguageSuitePatch = patch(
    name = "Subtitles, Catalog & Language Lab",
    description = "[4 Features] • Persistent Default Audio & Subtitle Language • Unlock Catalog Languages Across Regions Without VPN • Custom Subtitle Styling • High-Contrast WCAG AA Subtitle Backdrop Enhancer",
    default = true,
) {
    category(CATEGORY_PLAYBACK)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        preferredLanguagePatch,
        unlockCatalogLanguagesPatch,
        customSubtitleStylePatch,
        highContrastSubtitleBoxPatch,
    )
}

@Suppress("unused")
val netflixOledCinemaSuitePatch = patch(
    name = "OLED Cinema, Night Filter & 120Hz",
    description = "[8 Features] • True-Black #000000 OLED Cinema Theme • Cinema Night Filter, Extra-Dim & OLED Blackout • Grayscale Late-Night Browse Mode • 60/90/120Hz App Refresh Rate Lock • Thermal-Aware Playback Refresh Governor • Custom Browse Card Font Scale • Silence Player Haptics • Double-Back to Exit",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        amoledDarkThemePatch,
        cinemaNightFilterPatch,
        grayscaleBrowseModePatch,
        appRefreshRatePatch,
        thermalPlaybackGovernorPatch,
        customBrowseFontScalePatch,
        disableHapticFeedbackPatch,
        doubleBackExitPatch,
    )
}

@Suppress("unused")
val netflixHiddenCategoriesSuitePatch = patch(
    name = "Hidden Categories & Watchlist Studio",
    description = "[2 Features] • 263 Secret Netflix Genre Codes Browser + Surprise Me Randomizer • Local Offline Watchlist & Episode Notes Vault (TXT/JSON export)",
    default = true,
) {
    category(CATEGORY_APPEARANCE)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        hiddenCategoriesPatch,
        watchlistNotesPatch,
    )
}

@Suppress("unused")
val netflixPrivacySecuritySuitePatch = patch(
    name = "Biometric Lock & Anti-Tracking Shield",
    description = "[4 Features] • Fail-Closed Biometric & PIN App Lock • Block Telemetry & Analytics • Hide Device Identifiers & VPN Status • Sanitize Sharing Links (strip trkid/shareUuid/vlang)",
    default = true,
) {
    category(CATEGORY_PRIVACY)
    compatibleWith(COMPATIBILITY_NETFLIX)
    extendWith(EXTENSION_FILE)
    dependsOn(
        netflixAppLockPatch,
        blockTelemetryPatch,
        hideDeviceIdentifiersPatch,
        sanitizeShareLinksPatch,
    )
}
