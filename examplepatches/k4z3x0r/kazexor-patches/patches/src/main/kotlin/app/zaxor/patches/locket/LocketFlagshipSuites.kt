/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/LocketFlagshipSuites.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Curated 18-suite Locket Flagship catalog (consolidated from 133, 0 feature loss)

package app.zaxor.patches.locket

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.ads.removeAdsPatch
import app.zaxor.patches.locket.camera.alwaysOnTorchPatch
import app.zaxor.patches.locket.camera.alwaysShowZoomButtonPatch
import app.zaxor.patches.locket.camera.autoSaveSentMomentsPatch
import app.zaxor.patches.locket.camera.boomerangSlideshowPatch
import app.zaxor.patches.locket.camera.burstPhotoboothPatch
import app.zaxor.patches.locket.camera.cameraBrightnessBoostPatch
import app.zaxor.patches.locket.camera.cameraExposureAndFocusPatch
import app.zaxor.patches.locket.camera.cameraGesturesAndRemotePatch
import app.zaxor.patches.locket.camera.cameraGridOverlayPatch
import app.zaxor.patches.locket.camera.cameraOrientationRotationPatch
import app.zaxor.patches.locket.camera.cameraRollHomePreviewPatch
import app.zaxor.patches.locket.camera.capCameraPhotoResolutionPatch
import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
import app.zaxor.patches.locket.camera.customLut3DStudioPatch
import app.zaxor.patches.locket.camera.defaultBackCameraPatch
import app.zaxor.patches.locket.camera.doodleBlurEditorPatch
import app.zaxor.patches.locket.camera.dualCameraPipPatch
import app.zaxor.patches.locket.camera.exifWatermarkAndSignaturePatch
import app.zaxor.patches.locket.camera.extraCaptionPresetsPatch
import app.zaxor.patches.locket.camera.fasterCameraShutterPatch
import app.zaxor.patches.locket.camera.fasterPhotoFallbackPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.forceJpegUploadsPatch
import app.zaxor.patches.locket.camera.forceSilentShutterPatch
import app.zaxor.patches.locket.camera.galleryPhotoUploadPatch
import app.zaxor.patches.locket.camera.granularCaptionFiltersPatch
import app.zaxor.patches.locket.camera.halfFrameDiptychPatch
import app.zaxor.patches.locket.camera.highContrastCameraHudPatch
import app.zaxor.patches.locket.camera.highQualityMediaPatch
import app.zaxor.patches.locket.camera.interactiveZoomPickerPatch
import app.zaxor.patches.locket.camera.keepHolidayCaptionsPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.liveDynamicBadgesPatch
import app.zaxor.patches.locket.camera.localDraftsVaultPatch
import app.zaxor.patches.locket.camera.mechanicalShutterSoundPatch
import app.zaxor.patches.locket.camera.microphoneTogglePatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.nightBoostAndOpticalProPatch
import app.zaxor.patches.locket.camera.noCropGalleryFitPatch
import app.zaxor.patches.locket.camera.offlineCaptionMusicHistoryPatch
import app.zaxor.patches.locket.camera.opticalLensFxPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.preventDoubleShutterPatch
import app.zaxor.patches.locket.camera.proCameraStudioPatch
import app.zaxor.patches.locket.camera.proColorToneStudioPatch
import app.zaxor.patches.locket.camera.quickCaptionTemplatesPatch
import app.zaxor.patches.locket.camera.retroDateStampPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.smoothCameraRenderPatch
import app.zaxor.patches.locket.camera.stickerOverlayEditorPatch
import app.zaxor.patches.locket.camera.storyCardStudioPatch
import app.zaxor.patches.locket.camera.textStatusStudioPatch
import app.zaxor.patches.locket.camera.unlimitedCaptionsPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.unlockQrCodePatch
import app.zaxor.patches.locket.camera.unmirrorSelfiePatch
import app.zaxor.patches.locket.camera.videoBgmVoiceFxPatch
import app.zaxor.patches.locket.camera.videoFiltersAndStampPatch
import app.zaxor.patches.locket.camera.videoPassthroughPatch
import app.zaxor.patches.locket.camera.videoPlaybackControlPatch
import app.zaxor.patches.locket.camera.videoSpeedAndMutePatch
import app.zaxor.patches.locket.camera.vietnameseCaptionPresetsPatch
import app.zaxor.patches.locket.camera.virtualHorizonAndProHudPatch
import app.zaxor.patches.locket.camera.volumeZoomAndTimerPatch
import app.zaxor.patches.locket.camera.weatherLocationSpooferPatch
import app.zaxor.patches.locket.camera.zodiacSeasonSpooferPatch
import app.zaxor.patches.locket.camera.zoomTapStopsPatch
import app.zaxor.patches.locket.gold.celebrityStarBadgePatch
import app.zaxor.patches.locket.gold.customGoldColorPatch
import app.zaxor.patches.locket.history.customQuickReactionsPatch
import app.zaxor.patches.locket.history.exactTimestampsPatch
import app.zaxor.patches.locket.history.fixHistoryReactionsPatch
import app.zaxor.patches.locket.history.hideHistoryFriendCardPatch
import app.zaxor.patches.locket.history.historyCacheAndEventsPatch
import app.zaxor.patches.locket.history.iosSmoothHistoryBoostPatch
import app.zaxor.patches.locket.history.keepReactionAnimationsPatch
import app.zaxor.patches.locket.history.monthlyRewind247Patch
import app.zaxor.patches.locket.history.unlockCatchUpPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.misc.keepScreenAwakePatch
import app.zaxor.patches.locket.misc.locketWrappedStatsPatch
import app.zaxor.patches.locket.misc.memoriesCalendarAndFavoritesPatch
import app.zaxor.patches.locket.misc.nativeUxPolishPackPatch
import app.zaxor.patches.locket.misc.remoteConfigExplorerPatch
import app.zaxor.patches.locket.misc.scheduledLocketQueuePatch
import app.zaxor.patches.locket.misc.streakNudgeSilencerPatch
import app.zaxor.patches.locket.misc.uploadSizeDebugPatch
import app.zaxor.patches.locket.network.showEmailLoginPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.accountExportAndLinkPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.chatExportPatch
import app.zaxor.patches.locket.privacy.chatGhostModePatch
import app.zaxor.patches.locket.privacy.disableTrackingPatch
import app.zaxor.patches.locket.privacy.friendNotificationMutePatch
import app.zaxor.patches.locket.privacy.ghostModePatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.privacy.momentSearchAndVaultPatch
import app.zaxor.patches.locket.privacy.notificationPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.panicPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.privacyExifScrubberPatch
import app.zaxor.patches.locket.privacy.recentsPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.unlockGroupsAndRollcallPatch
import app.zaxor.patches.locket.privacy.unsendDeletePatch
import app.zaxor.patches.locket.privacy.usernameInFriendListsPatch
import app.zaxor.patches.locket.privacy.usernameLookupBypassPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.autoSaveVipMomentsPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.share.removeShareWatermarksPatch
import app.zaxor.patches.locket.share.saveMomentsPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.CATEGORY_GOLD_APPEARANCE
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SETTINGS
import app.zaxor.patches.locket.shared.Constants.CATEGORY_SYSTEM_TOOLS
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.ui.amoledBackdropThemePatch
import app.zaxor.patches.locket.ui.backgroundBlurPatch
import app.zaxor.patches.locket.ui.copyTextPatch
import app.zaxor.patches.locket.ui.customAppFontPatch
import app.zaxor.patches.locket.ui.defaultStartTabPatch
import app.zaxor.patches.locket.ui.disableHapticsPatch
import app.zaxor.patches.locket.ui.flashListGalleryPatch
import app.zaxor.patches.locket.ui.fullResAvatarSavePatch
import app.zaxor.patches.locket.ui.hideRollcallBannersPatch
import app.zaxor.patches.locket.ui.hideUpgradePromptsPatch
import app.zaxor.patches.locket.ui.highRefreshRatePatch
import app.zaxor.patches.locket.updates.bypassForcedUpdatesPatch
import app.zaxor.patches.locket.widget.cleanMinimalWidgetPatch
import app.zaxor.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import app.zaxor.patches.locket.widget.vipWidgetStudioPatch
import app.zaxor.patches.locket.widget.widgetBatteryThrottlePatch
import app.zaxor.patches.locket.widget.widgetControlPatch
import app.zaxor.patches.locket.widget.widgetProAndEncryptedBackupPatch

/**
 * Curated 15 composed Locket Widget Flagship Suites (plus 3 standalone patches:
 * App icon studio (35 icons), Custom app name, Disable Play Store auto-updates = 18 total).
 * Consolidates all 133 Locket patches with zero feature loss and zero external name collisions.
 */

@Suppress("unused")
val locketCoreHubSuitePatch = patch(
    name = "Locket X0R Core & Aurora Hub",
    description = "[11 Features] • Firebase Release Signature Compatibility • Aurora X0R v5.1 Spatial Glass Hub (222+ langs, Dual When ON/OFF cards) • 1-Tap Smart Scenarios & Undo • 1-Tap Safe Mode • Live Hook Health & Crash Flight Recorder • Opt-In X0R Update Radar • Portable .kxprof Backup • Live Remote Config Flag Inspector • Native UI Polish & Upload Size HUD • Forced-Update Skip & Always Show Email Sign-In",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SETTINGS)
    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        bypassForcedUpdatesPatch,
        showEmailLoginPatch,
        remoteConfigExplorerPatch,
        nativeUxPolishPackPatch,
        uploadSizeDebugPatch,
    )
}

@Suppress("unused")
val locketProCameraEngineSuitePatch = patch(
    name = "Pro Camera Engine & Shutter Lab",
    description = "[13 Features] • Low-Latency Instant Shutter • 92% High-Clarity JPEG & 1080p Video Capture • Preview Snapshot Fallback • Double-Shutter Debounce • High-Fluidity Camera UI • Configurable Photo Cap • Rear-Lens Default • Unmirrored Selfie • Landscape Viewfinder Rotation • Home Gallery Thumbnail • Silent Shutter • Mechanical Shutter Sounds • Auto-Save Sent Moments",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        fasterCameraShutterPatch,
        fasterPhotoFallbackPatch,
        preventDoubleShutterPatch,
        smoothCameraRenderPatch,
        capCameraPhotoResolutionPatch,
        highQualityMediaPatch,
        forceJpegUploadsPatch,
        defaultBackCameraPatch,
        unmirrorSelfiePatch,
        cameraOrientationRotationPatch,
        cameraRollHomePreviewPatch,
        forceSilentShutterPatch,
        mechanicalShutterSoundPatch,
    )
}

@Suppress("unused")
val locketOpticalControlsSuitePatch = patch(
    name = "Optical Pro, Zoom & Hardware Controls",
    description = "[15 Features] • Always-Visible Zoom Button • Interactive 0.5x–5x Zoom Bar • Optical Zoom Tap Stops • Pro EV Exposure & Focus Ring • Night Low-Light Boost • Camera Brightness Boost • Soft-Box Selfie Screen Flash • Continuous Hold-to-Torch LED • Gallery Still-Photo Upload & Flash-to-Gallery Button Swap • Composition Grid • Virtual Horizon & Sensor HUD • High-Contrast Outdoor HUD • Volume-Key Zoom & 1–60s Self-Timer • Bluetooth/Shake Shutter • On-Viewfinder Video Mic Mute",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        alwaysShowZoomButtonPatch,
        interactiveZoomPickerPatch,
        zoomTapStopsPatch,
        cameraExposureAndFocusPatch,
        nightBoostAndOpticalProPatch,
        cameraBrightnessBoostPatch,
        selfieScreenFlashPatch,
        alwaysOnTorchPatch,
        galleryPhotoUploadPatch,
        cameraGridOverlayPatch,
        virtualHorizonAndProHudPatch,
        highContrastCameraHudPatch,
        volumeZoomAndTimerPatch,
        cameraGesturesAndRemotePatch,
        microphoneTogglePatch,
    )
}

@Suppress("unused")
val locketFilmLutFxSuitePatch = patch(
    name = "Analog Film, 3D LUT & Optical FX Studio",
    description = "[10 Features] • 15 Real-Time GPU iOS/Film Filters • Fujifilm-Style Film Recipe Book (8 Curated Looks + .kxfilm Share Codes) • Laplacian Best-Shot Sharpness Ranker • Live Viewfinder Pro Color Tone & LUT Preview • Custom .cube 3D LUT Cinema Grading • CineStill 800T Halation, Light Leaks & RGB FX • 0.5x Fisheye, Bokeh & Auto-HDR • Pro-Mist Glow & Leica Frames • Retro Film Date Stamp • Real EXIF Camera Metadata & Signature",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        liveCameraFiltersPatch,
        proColorToneStudioPatch,
        customLut3DStudioPatch,
        cinemaFilmFxPatch,
        opticalLensFxPatch,
        proCameraStudioPatch,
        retroDateStampPatch,
        exifWatermarkAndSignaturePatch,
    )
}

@Suppress("unused")
val locketDualCamPhotoboothSuitePatch = patch(
    name = "Dual-Cam, Half-Frame & Photobooth Studio",
    description = "[7 Features] • BeReal-Style Dual-Camera PiP • Olympus Pen F 35mm Half-Frame Diptych • Live 4-Shot Burst Photobooth • Hardware H.264 Boomerang & Photo-to-Video Reels • No-Crop Gallery Blur Fit & Polaroid • 9:16 Instagram/TikTok Story Card Studio • Aesthetic Text-Only Status Studio",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        dualCameraPipPatch,
        halfFrameDiptychPatch,
        burstPhotoboothPatch,
        boomerangSlideshowPatch,
        noCropGalleryFitPatch,
        storyCardStudioPatch,
        textStatusStudioPatch,
    )
}

@Suppress("unused")
val locketVideoBgmStudioSuitePatch = patch(
    name = "Pro Video Speed, BGM & Playback Studio",
    description = "[5 Features] • Zero-Recrop Square Video Passthrough • GPU Video Filters, Date Stamp & No-Crop • Video Speed (Slow-Mo / 2x) & Mute Export • Video Voice FX & Custom MP3/M4A BGM Mixer • Adaptive Wi-Fi / Tap-to-Play Autoplay & Bandwidth Saver",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        videoPassthroughPatch,
        videoFiltersAndStampPatch,
        videoSpeedAndMutePatch,
        videoBgmVoiceFxPatch,
        videoPlaybackControlPatch,
    )
}

@Suppress("unused")
val locketDoodleEditorSuitePatch = patch(
    name = "Doodle, Mosaic & Sticker Cutout Editor",
    description = "[3 Features] • Freehand Doodle & Privacy Mosaic Blur Photo Editor • Interactive Sticker & Transparent PNG Cutout Editor (drag/pinch/rotate) • Local Offline Drafts Vault",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        doodleBlurEditorPatch,
        stickerOverlayEditorPatch,
        localDraftsVaultPatch,
    )
}

@Suppress("unused")
val locketCaptionsSpoofersSuitePatch = patch(
    name = "Interactive Captions, Spoofers & Packs",
    description = "[14 Features] • Unlock All Camera Overlays 24/7 • Granular Overlay Filters • Unlimited Multi-Line Captions • Curated & Holiday/Seasonal Packs • Vietnamese Viral Caption Pack • Quick Caption Templates • Interactive Poll, Streak & Zodiac Cards • Live Battery/Love/Music Photo Badges • Now Playing Music Spoofer • Custom Weather & Location Spoofer • Reliable Weather/Location Fix • 12-Zodiac Spoofer • Offline Caption & Music History",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)
    dependsOn(
        unlockOverlaysPatch,
        granularCaptionFiltersPatch,
        unlimitedCaptionsPatch,
        extraCaptionPresetsPatch,
        keepHolidayCaptionsPatch,
        vietnameseCaptionPresetsPatch,
        quickCaptionTemplatesPatch,
        pollStreakZodiacCaptionsPatch,
        liveDynamicBadgesPatch,
        musicCaptionSpooferPatch,
        weatherLocationSpooferPatch,
        fixWeatherLocationOverlaysPatch,
        zodiacSeasonSpooferPatch,
        offlineCaptionMusicHistoryPatch,
    )
}

@Suppress("unused")
val locketStealthPrivacySuitePatch = patch(
    name = "Stealth Ghost Mode & Privacy Shield",
    description = "[11 Features] • Stealth Moment Ghost Mode • Chat Ghost Mode (Manual Mark-Read) • EXIF & GPS Privacy Scrubber • Biometric App & Chat Vault Lock • Shake-to-Lock Panic Privacy Blur • Recents Thumbnail Shield • Lockscreen Push Notification Redactor • Hide Selected Friends from Feed • Per-Friend Alert Mute • Retract & Delete Sent Items • Offline Moment Search & Biometric Secret Vault",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        ghostModePatch,
        chatGhostModePatch,
        privacyExifScrubberPatch,
        appChatLockPatch,
        panicPrivacyShieldPatch,
        recentsPrivacyShieldPatch,
        notificationPrivacyShieldPatch,
        localFriendMutePatch,
        friendNotificationMutePatch,
        unsendDeletePatch,
        momentSearchAndVaultPatch,
    )
}

@Suppress("unused")
val locketAdFreeCleanFeedSuitePatch = patch(
    name = "Ad-Free, Zero-Telemetry & Clean Feed",
    description = "[6 Features] • Ad-Free History & Feed (Nimbus Blocker) • Block AppsFlyer, Amplitude, Sentry & Firebase Telemetry • Hide Gold Upsell & Referral Banners • Hide Rollcall Prompt Banners • Hide Friend Recommendation Cards • Mute Daily Streak & Nudge Prompts",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        removeAdsPatch,
        disableTrackingPatch,
        hideUpgradePromptsPatch,
        hideRollcallBannersPatch,
        hideHistoryFriendCardPatch,
        streakNudgeSilencerPatch,
    )
}

@Suppress("unused")
val locketHistoryReactionsSuitePatch = patch(
    name = "History Archive, Catch Up & Reactions",
    description = "[11 Features] • iOS-Smooth History & Archive Boost • 120Hz FlashList Fast Gallery • 60-Month History Cache, Birthday & Client Friend Cap • Precise Clock & Date Timestamps • Restore History Emoji Reactions • Smooth Reaction Particle Motion • Custom Quick-React Emoji Bar • Catch Up Recap Deck • 24/7 Monthly Rewind • Hold Caption to Copy • Keep Screen Awake",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        iosSmoothHistoryBoostPatch,
        flashListGalleryPatch,
        historyCacheAndEventsPatch,
        exactTimestampsPatch,
        fixHistoryReactionsPatch,
        keepReactionAnimationsPatch,
        customQuickReactionsPatch,
        unlockCatchUpPatch,
        monthlyRewind247Patch,
        copyTextPatch,
        keepScreenAwakePatch,
    )
}

@Suppress("unused")
val locketVipDownloadExportSuitePatch = patch(
    name = "VIP Downloads, Bulk Export & Transcripts",
    description = "[8 Features] • Direct Watermark-Free Moment & MP4 Downloads • Clean Share-Card Exports • Automatic Backup of Sent Moments • VIP Friends Incoming Auto-Save • Batch Moment Gallery Exporter (Original Timestamps) • HD Profile Avatar Inspector & Saver • Offline Chat Transcript Exporter • Account Data Export & Profile Link Copy",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)
    dependsOn(
        saveMomentsPatch,
        removeShareWatermarksPatch,
        autoSaveSentMomentsPatch,
        autoSaveVipMomentsPatch,
        bulkSaveMomentsPatch,
        fullResAvatarSavePatch,
        chatExportPatch,
        accountExportAndLinkPatch,
    )
}

@Suppress("unused")
val locketRadarWrappedMemoriesSuitePatch = patch(
    name = "Friend Radar, Wrapped & Memories Studio",
    description = "[9 Features] • Offline Ghost Friends Activity Radar • Locket Wrapped Stats & Charts • Monthly & Bestie Collage Poster Maker (Polaroid 3x3 / 9:16 Story / 35mm Film Strip) • Memories Calendar, Favorites & Streak Guard • Scheduled Locket Queue & Reminders • 3D QR Friend Code & Scanner • Unlock Groups Chat & Rollcall • Display @Handles in Friend Lists • Cached @Username Lookup Fallback",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        ghostFriendsRadarPatch,
        locketWrappedStatsPatch,
        memoriesCalendarAndFavoritesPatch,
        scheduledLocketQueuePatch,
        unlockQrCodePatch,
        unlockGroupsAndRollcallPatch,
        usernameInFriendListsPatch,
        usernameLookupBypassPatch,
    )
}

@Suppress("unused")
val locketWidgetProSuitePatch = patch(
    name = "Home Widget Pro, Slideshow & Backup",
    description = "[6 Features] • Configurable Widget Sync Scheduler (Manual / 1–720m) • Clean Frameless Minimal Widget Layout • VIP Home Widget, Slideshow & Frames • Battery-Aware Widget Refresh Throttle • Widget Shuffle, Privacy Blur Tile & .zaxor Encrypted Backup • Quick Settings Tile & Launcher Shortcuts",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_SYSTEM_TOOLS)
    dependsOn(
        widgetControlPatch,
        cleanMinimalWidgetPatch,
        vipWidgetStudioPatch,
        widgetBatteryThrottlePatch,
        widgetProAndEncryptedBackupPatch,
        quickSettingsTileAndShortcutsPatch,
    )
}

@Suppress("unused")
val locketVisualThemesSuitePatch = patch(
    name = "Visual Themes, Gold Accent & 120Hz Studio",
    description = "[8 Features] • Custom Gold Theme & 8-Color WCAG Accent Palette • True-Black AMOLED & Curated Backdrops • Translucent Frosted Backdrop Blur • Global Custom .ttf/.otf Font Studio • 120Hz High Refresh Rate Lock • Custom Initial Startup Screen • Silence Haptic Feedback • Local Self Celebrity Star Badge",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_GOLD_APPEARANCE)
    dependsOn(
        customGoldColorPatch,
        amoledBackdropThemePatch,
        backgroundBlurPatch,
        customAppFontPatch,
        highRefreshRatePatch,
        defaultStartTabPatch,
        disableHapticsPatch,
        celebrityStarBadgePatch,
    )
}
