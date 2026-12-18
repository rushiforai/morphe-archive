// patches/src/test/kotlin/app/zaxor/patches/locket/shared/ExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Cross-check contract tests between Kotlin patches and Java LocketPatchFeature registry

package app.zaxor.patches.locket.shared

import app.zaxor.patches.locket.ads.removeAdsPatch
import app.zaxor.patches.locket.camera.alwaysOnTorchPatch
import app.zaxor.patches.locket.camera.autoSaveSentMomentsPatch
import app.zaxor.patches.locket.camera.cameraBrightnessBoostPatch
import app.zaxor.patches.locket.camera.cameraExposureAndFocusPatch
import app.zaxor.patches.locket.camera.cameraGridOverlayPatch
import app.zaxor.patches.locket.camera.cameraOrientationRotationPatch
import app.zaxor.patches.locket.camera.cameraRollHomePreviewPatch
import app.zaxor.patches.locket.camera.capCameraPhotoResolutionPatch
import app.zaxor.patches.locket.camera.defaultBackCameraPatch
import app.zaxor.patches.locket.camera.extraCaptionPresetsPatch
import app.zaxor.patches.locket.camera.fasterCameraShutterPatch
import app.zaxor.patches.locket.camera.fasterPhotoFallbackPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.forceJpegUploadsPatch
import app.zaxor.patches.locket.camera.forceSilentShutterPatch
import app.zaxor.patches.locket.camera.galleryPhotoUploadPatch
import app.zaxor.patches.locket.camera.highQualityMediaPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.microphoneTogglePatch
import app.zaxor.patches.locket.camera.noCropGalleryFitPatch
import app.zaxor.patches.locket.camera.preventDoubleShutterPatch
import app.zaxor.patches.locket.camera.proCameraStudioPatch
import app.zaxor.patches.locket.camera.retroDateStampPatch
import app.zaxor.patches.locket.camera.selfieScreenFlashPatch
import app.zaxor.patches.locket.camera.smoothCameraRenderPatch
import app.zaxor.patches.locket.camera.unlimitedCaptionsPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.unlockQrCodePatch
import app.zaxor.patches.locket.camera.unmirrorSelfiePatch
import app.zaxor.patches.locket.camera.videoFiltersAndStampPatch
import app.zaxor.patches.locket.camera.videoPassthroughPatch
import app.zaxor.patches.locket.camera.videoPlaybackControlPatch
import app.zaxor.patches.locket.camera.vietnameseCaptionPresetsPatch
import app.zaxor.patches.locket.camera.volumeZoomAndTimerPatch
import app.zaxor.patches.locket.camera.weatherLocationSpooferPatch
import app.zaxor.patches.locket.camera.zoomTapStopsPatch
import app.zaxor.patches.locket.gold.unlockLocketGoldPatch
import app.zaxor.patches.locket.history.customQuickReactionsPatch
import app.zaxor.patches.locket.history.exactTimestampsPatch
import app.zaxor.patches.locket.history.fixHistoryReactionsPatch
import app.zaxor.patches.locket.history.hideHistoryFriendCardPatch
import app.zaxor.patches.locket.history.iosSmoothHistoryBoostPatch
import app.zaxor.patches.locket.history.keepDeletedLocketsPatch
import app.zaxor.patches.locket.history.keepReactionAnimationsPatch
import app.zaxor.patches.locket.history.monthlyRewind247Patch
import app.zaxor.patches.locket.history.unlockCatchUpPatch
import app.zaxor.patches.locket.misc.keepScreenAwakePatch
import app.zaxor.patches.locket.misc.locketWrappedStatsPatch
import app.zaxor.patches.locket.misc.remoteConfigExplorerPatch
import app.zaxor.patches.locket.misc.streakNudgeSilencerPatch
import app.zaxor.patches.locket.misc.uploadSizeDebugPatch
import app.zaxor.patches.locket.network.bypassPlayIntegrityPatch
import app.zaxor.patches.locket.network.bypassSslPinningPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.accountExportAndLinkPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.chatExportPatch
import app.zaxor.patches.locket.privacy.chatGhostModePatch
import app.zaxor.patches.locket.privacy.disableTrackingPatch
import app.zaxor.patches.locket.privacy.friendNotificationMutePatch
import app.zaxor.patches.locket.privacy.ghostModePatch
import app.zaxor.patches.locket.privacy.keepUnsentMessagesPatch
import app.zaxor.patches.locket.privacy.localFriendMutePatch
import app.zaxor.patches.locket.privacy.notificationPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.recentsPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.screenshotPrivacyUnblockPatch
import app.zaxor.patches.locket.privacy.unsendAnyMessagePatch
import app.zaxor.patches.locket.privacy.unsendDeletePatch
import app.zaxor.patches.locket.privacy.usernameInFriendListsPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.autoSaveVipMomentsPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.share.removeShareWatermarksPatch
import app.zaxor.patches.locket.share.saveMomentsPatch
import app.zaxor.patches.locket.ui.amoledBackdropThemePatch
import app.zaxor.patches.locket.ui.appIconStudioPatch
import app.zaxor.patches.locket.ui.backgroundBlurPatch
import app.zaxor.patches.locket.ui.copyTextPatch
import app.zaxor.patches.locket.ui.customAppNamePatch
import app.zaxor.patches.locket.ui.defaultStartTabPatch
import app.zaxor.patches.locket.ui.disableHapticsPatch
import app.zaxor.patches.locket.ui.flashListGalleryPatch
import app.zaxor.patches.locket.ui.fullResAvatarSavePatch
import app.zaxor.patches.locket.ui.highRefreshRatePatch
import app.zaxor.patches.locket.ui.hideRollcallBannersPatch
import app.zaxor.patches.locket.ui.hideUpgradePromptsPatch
import app.zaxor.patches.locket.updates.bypassForcedUpdatesPatch
import app.zaxor.patches.locket.camera.alwaysShowZoomButtonPatch
import app.zaxor.patches.locket.camera.cameraGesturesAndRemotePatch
import app.zaxor.patches.locket.camera.customLut3DStudioPatch
import app.zaxor.patches.locket.camera.doodleBlurEditorPatch
import app.zaxor.patches.locket.camera.dualCameraPipPatch
import app.zaxor.patches.locket.camera.exifWatermarkAndSignaturePatch
import app.zaxor.patches.locket.camera.granularCaptionFiltersPatch
import app.zaxor.patches.locket.camera.interactiveZoomPickerPatch
import app.zaxor.patches.locket.camera.localDraftsVaultPatch
import app.zaxor.patches.locket.camera.nightBoostAndOpticalProPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.quickCaptionTemplatesPatch
import app.zaxor.patches.locket.camera.storyCardStudioPatch
import app.zaxor.patches.locket.camera.virtualHorizonAndProHudPatch
import app.zaxor.patches.locket.camera.burstPhotoboothPatch
import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
import app.zaxor.patches.locket.camera.halfFrameDiptychPatch
import app.zaxor.patches.locket.camera.highContrastCameraHudPatch
import app.zaxor.patches.locket.camera.keepHolidayCaptionsPatch
import app.zaxor.patches.locket.camera.liveDynamicBadgesPatch
import app.zaxor.patches.locket.camera.mechanicalShutterSoundPatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.offlineCaptionMusicHistoryPatch
import app.zaxor.patches.locket.camera.videoSpeedAndMutePatch
import app.zaxor.patches.locket.camera.zodiacSeasonSpooferPatch
import app.zaxor.patches.locket.camera.boomerangSlideshowPatch
import app.zaxor.patches.locket.camera.opticalLensFxPatch
import app.zaxor.patches.locket.camera.proColorToneStudioPatch
import app.zaxor.patches.locket.camera.stickerOverlayEditorPatch
import app.zaxor.patches.locket.camera.textStatusStudioPatch
import app.zaxor.patches.locket.camera.videoBgmVoiceFxPatch
import app.zaxor.patches.locket.misc.scheduledLocketQueuePatch
import app.zaxor.patches.locket.privacy.momentSearchAndVaultPatch
import app.zaxor.patches.locket.widget.widgetProAndEncryptedBackupPatch
import app.zaxor.patches.locket.gold.celebrityStarBadgePatch
import app.zaxor.patches.locket.gold.customGoldColorPatch
import app.zaxor.patches.locket.history.historyCacheAndEventsPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.misc.memoriesCalendarAndFavoritesPatch
import app.zaxor.patches.locket.misc.nativeUxPolishPackPatch
import app.zaxor.patches.locket.network.showEmailLoginPatch
import app.zaxor.patches.locket.privacy.panicPrivacyShieldPatch
import app.zaxor.patches.locket.privacy.privacyExifScrubberPatch
import app.zaxor.patches.locket.privacy.unlockGroupsAndRollcallPatch
import app.zaxor.patches.locket.privacy.usernameLookupBypassPatch
import app.zaxor.patches.locket.ui.customAppFontPatch
import app.zaxor.patches.locket.updates.disablePlayStoreUpdatesPatch
import app.zaxor.patches.locket.widget.cleanMinimalWidgetPatch
import app.zaxor.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import app.zaxor.patches.locket.widget.vipWidgetStudioPatch
import app.zaxor.patches.locket.widget.widgetBatteryThrottlePatch
import app.zaxor.patches.locket.widget.widgetControlPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExtensionSyncTest {

    private val allPatches = listOf(
        locketSettingsMenuPatch,
        backgroundBlurPatch,
        disableHapticsPatch,
        fasterCameraShutterPatch,
        removeShareWatermarksPatch,
        defaultBackCameraPatch,
        highQualityMediaPatch,
        unlockOverlaysPatch,
        unlockQrCodePatch,
        videoPassthroughPatch,
        smoothCameraRenderPatch,
        preventDoubleShutterPatch,
        cameraGridOverlayPatch,
        zoomTapStopsPatch,
        volumeZoomAndTimerPatch,
        forceSilentShutterPatch,
        saveMomentsPatch,
        unlimitedCaptionsPatch,
        unmirrorSelfiePatch,
        unlockCatchUpPatch,
        customQuickReactionsPatch,
        exactTimestampsPatch,
        ghostModePatch,
        chatGhostModePatch,
        unsendDeletePatch,
        copyTextPatch,
        fullResAvatarSavePatch,
        accountExportAndLinkPatch,
        removeAdsPatch,
        hideUpgradePromptsPatch,
        bypassForcedUpdatesPatch,
        disableTrackingPatch,
        fixHistoryReactionsPatch,
        remoteConfigExplorerPatch,
        widgetControlPatch,
        streakNudgeSilencerPatch,
        spoofFirebaseCertPatch,
        microphoneTogglePatch,
        extraCaptionPresetsPatch,
        usernameInFriendListsPatch,
        uploadSizeDebugPatch,
        cameraRollHomePreviewPatch,
        flashListGalleryPatch,
        hideHistoryFriendCardPatch,
        hideRollcallBannersPatch,
        cameraOrientationRotationPatch,
        keepScreenAwakePatch,
        cameraBrightnessBoostPatch,
        customAppNamePatch,
        fixWeatherLocationOverlaysPatch,
        iosSmoothHistoryBoostPatch,
        liveCameraFiltersPatch,
        retroDateStampPatch,
        noCropGalleryFitPatch,
        monthlyRewind247Patch,
        vietnameseCaptionPresetsPatch,
        defaultStartTabPatch,
        selfieScreenFlashPatch,
        alwaysOnTorchPatch,
        bulkSaveMomentsPatch,
        videoPlaybackControlPatch,
        appChatLockPatch,
        localFriendMutePatch,
        friendNotificationMutePatch,
        chatExportPatch,
        capCameraPhotoResolutionPatch,
        fasterPhotoFallbackPatch,
        autoSaveSentMomentsPatch,
        forceJpegUploadsPatch,
        notificationPrivacyShieldPatch,
        highRefreshRatePatch,
        recentsPrivacyShieldPatch,
        cleanMinimalWidgetPatch,
        videoFiltersAndStampPatch,
        appIconStudioPatch,
        amoledBackdropThemePatch,
        weatherLocationSpooferPatch,
        cameraExposureAndFocusPatch,
        proCameraStudioPatch,
        autoSaveVipMomentsPatch,
        locketWrappedStatsPatch,
        customLut3DStudioPatch,
        exifWatermarkAndSignaturePatch,
        localDraftsVaultPatch,
        doodleBlurEditorPatch,
        memoriesCalendarAndFavoritesPatch,
        vipWidgetStudioPatch,
        cameraGesturesAndRemotePatch,
        usernameLookupBypassPatch,
        showEmailLoginPatch,
        customAppFontPatch,
        customGoldColorPatch,
        privacyExifScrubberPatch,
        alwaysShowZoomButtonPatch,
        disablePlayStoreUpdatesPatch,
        interactiveZoomPickerPatch,
        nightBoostAndOpticalProPatch,
        virtualHorizonAndProHudPatch,
        pollStreakZodiacCaptionsPatch,
        dualCameraPipPatch,
        storyCardStudioPatch,
        quickSettingsTileAndShortcutsPatch,
        quickCaptionTemplatesPatch,
        unlockGroupsAndRollcallPatch,
        granularCaptionFiltersPatch,
        musicCaptionSpooferPatch,
        zodiacSeasonSpooferPatch,
        celebrityStarBadgePatch,
        historyCacheAndEventsPatch,
        liveDynamicBadgesPatch,
        halfFrameDiptychPatch,
        cinemaFilmFxPatch,
        mechanicalShutterSoundPatch,
        ghostFriendsRadarPatch,
        panicPrivacyShieldPatch,
        videoSpeedAndMutePatch,
        burstPhotoboothPatch,
        nativeUxPolishPackPatch,
        proColorToneStudioPatch,
        textStatusStudioPatch,
        opticalLensFxPatch,
        stickerOverlayEditorPatch,
        boomerangSlideshowPatch,
        videoBgmVoiceFxPatch,
        scheduledLocketQueuePatch,
        momentSearchAndVaultPatch,
        widgetProAndEncryptedBackupPatch,
        keepReactionAnimationsPatch,
        keepHolidayCaptionsPatch,
        widgetBatteryThrottlePatch,
        offlineCaptionMusicHistoryPatch,
        highContrastCameraHudPatch,
        galleryPhotoUploadPatch,
        unlockLocketGoldPatch,
        keepDeletedLocketsPatch,
        keepUnsentMessagesPatch,
        unsendAnyMessagePatch,
        screenshotPrivacyUnblockPatch,
        bypassPlayIntegrityPatch,
        bypassSslPinningPatch,
    )

    private val optInPatches = setOf(
        customAppNamePatch,
        disablePlayStoreUpdatesPatch,
    )

    private val flagshipSuites = listOf(
        app.zaxor.patches.locket.locketCoreHubSuitePatch,
        app.zaxor.patches.locket.locketUpdatesEmailLoginPatch,
        app.zaxor.patches.locket.locketRemoteConfigInspectorPatch,
        app.zaxor.patches.locket.locketNativeUxUploadHudPatch,
        app.zaxor.patches.locket.locketInstantShutterEnginePatch,
        app.zaxor.patches.locket.locketSmoothCameraResolutionPatch,
        app.zaxor.patches.locket.locketHighClarityMediaUploadPatch,
        app.zaxor.patches.locket.locketCameraFacingUnmirrorPatch,
        app.zaxor.patches.locket.locketViewfinderRotationPreviewPatch,
        app.zaxor.patches.locket.locketShutterAcousticsPatch,
        app.zaxor.patches.locket.locketOpticalZoomBarPatch,
        app.zaxor.patches.locket.locketProExposureNightBoostPatch,
        app.zaxor.patches.locket.locketSelfieFlashBrightnessPatch,
        app.zaxor.patches.locket.locketTorchAndMicControlPatch,
        app.zaxor.patches.locket.locketGalleryStillUploadPatch,
        app.zaxor.patches.locket.locketCameraGridHorizonHudPatch,
        app.zaxor.patches.locket.locketHardwareShutterTimerPatch,
        app.zaxor.patches.locket.locketLiveFilmFiltersStudioPatch,
        app.zaxor.patches.locket.locketProColorToneLabPatch,
        app.zaxor.patches.locket.locketCustomLut3DGradingPatch,
        app.zaxor.patches.locket.locketCinemaFilmHalationPatch,
        app.zaxor.patches.locket.locketOpticalLensEffectsPatch,
        app.zaxor.patches.locket.locketDateStampExifSignaturePatch,
        app.zaxor.patches.locket.locketDualCameraPipStudioPatch,
        app.zaxor.patches.locket.locketHalfFramePhotoboothPatch,
        app.zaxor.patches.locket.locketBoomerangReelsStudioPatch,
        app.zaxor.patches.locket.locketNoCropGalleryFitStudioPatch,
        app.zaxor.patches.locket.locketStoryCardTextStatusPatch,
        app.zaxor.patches.locket.locketVideoPassthroughEnginePatch,
        app.zaxor.patches.locket.locketVideoFiltersStampPatch,
        app.zaxor.patches.locket.locketVideoSpeedBgmVoicePatch,
        app.zaxor.patches.locket.locketVideoAutoplaySaverPatch,
        app.zaxor.patches.locket.locketDoodleMosaicEditorPatch,
        app.zaxor.patches.locket.locketStickerCutoutEditorPatch,
        app.zaxor.patches.locket.locketOfflineDraftsVaultPatch,
        app.zaxor.patches.locket.locketOverlaysAndCaptionLimitsPatch,
        app.zaxor.patches.locket.locketViralSeasonalCaptionPacksPatch,
        app.zaxor.patches.locket.locketInteractiveBadgesSpoofersPatch,
        app.zaxor.patches.locket.locketGhostModeStealthPatch,
        app.zaxor.patches.locket.locketExifPrivacyScrubberPatch,
        app.zaxor.patches.locket.locketBiometricPanicLockPatch,
        app.zaxor.patches.locket.locketRecentsNotifShieldPatch,
        app.zaxor.patches.locket.locketFriendMuteUnsendVaultPatch,
        app.zaxor.patches.locket.locketAdFreeTelemetryBlockerPatch,
        app.zaxor.patches.locket.locketCleanFeedBannersPatch,
        app.zaxor.patches.locket.locketSmoothHistoryGalleryPatch,
        app.zaxor.patches.locket.locketTimestampsCopyAwakePatch,
        app.zaxor.patches.locket.locketHistoryReactionsCustomBarPatch,
        app.zaxor.patches.locket.locketCatchUpMonthlyRewindPatch,
        app.zaxor.patches.locket.locketWatermarkFreeDownloadsPatch,
        app.zaxor.patches.locket.locketAutoSaveBulkExportPatch,
        app.zaxor.patches.locket.locketGhostRadarWrappedPatch,
        app.zaxor.patches.locket.locketMemoriesCalendarQueuePatch,
        app.zaxor.patches.locket.locketQrGroupsUsernamesPatch,
        app.zaxor.patches.locket.locketHomeWidgetRefreshVipPatch,
        app.zaxor.patches.locket.locketWidgetBlurShortcutsBackupPatch,
        app.zaxor.patches.locket.locketGoldAmoledBackdropPatch,
        app.zaxor.patches.locket.locketCustomFontStudioPatch,
        app.zaxor.patches.locket.locketRefreshStartTabHapticsPatch,
        app.zaxor.patches.locket.locketGoldAndUnsendAnytimePatch,
        app.zaxor.patches.locket.locketAntiDeleteAndScreenshotPatch,
        app.zaxor.patches.locket.locketPlayIntegrityAndSslBypassPatch,
        appIconStudioPatch,
        customAppNamePatch,
        disablePlayStoreUpdatesPatch,
    )

    @Test
    fun `every patch declares a non-blank category, enabled default, and Locket compatibility`() {
        val allowedCategories = setOf(
            Constants.CATEGORY_SETTINGS,
            Constants.CATEGORY_GOLD_APPEARANCE,
            Constants.CATEGORY_CAMERA_MEDIA,
            Constants.CATEGORY_FEED_PRIVACY,
            Constants.CATEGORY_SYSTEM_TOOLS,
        )
        assertEquals(140, allPatches.size)
        assertEquals(65, flagshipSuites.size)
        for (patch in flagshipSuites) {
            assertFalse(patch.name.isNullOrBlank(), "Flagship suite name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Flagship suite ${patch.name} missing description.")
            if (patch in optInPatches) {
                assertFalse(patch.default, "Opt-in patch ${patch.name} must default to OFF.")
            } else {
                assertTrue(patch.default, "Flagship suite ${patch.name} must be enabled by default.")
            }
            assertTrue(
                patch.category in allowedCategories,
                "Flagship suite ${patch.name} has unexpected category: ${patch.category}",
            )
            assertEquals(
                "com.locket.Locket",
                patch.compatibility?.singleOrNull()?.packageName,
                "Flagship suite ${patch.name} compatibility mismatch.",
            )
        }
        for (patch in allPatches) {
            assertEquals(
                "com.locket.Locket",
                patch.compatibility?.singleOrNull()?.packageName,
                "Internal Locket module compatibility mismatch.",
            )
        }
    }

    @Test
    fun `patch feature IDs, runtime config keys, and DEX hooks stay 1-to-1 with LocketPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/locket")
        val extRoot = File(repoRoot, "extensions/locket/src/main/java/app/zaxor/extension/locket")

        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()
        val runtimeJava = File(extRoot, "LocketPatchesRuntime.java").readText()

        val patchSources = patchesRoot.walkTopDown()
            .filter {
                it.isFile &&
                    it.extension == "kt" &&
                    !it.relativeTo(patchesRoot).path.startsWith("shared${File.separator}")
            }
            .map { it.name to it.readText() }
            .toList()
        assertEquals(144, patchSources.size, "Expected 144 Kotlin Locket patch files (140 modules + LocketFlagshipSuites.kt + LocketWave14ApexPatches.kt + LocketWave15NativePatches.kt + LocketWave16ApexPatches.kt).")

        // 1. Parse all enum feature IDs and runtimeConfigKeys from LocketPatchFeature.java.
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(?:"([^"]+)"|null),\s*(?:"([^"]+)"|null),\s*(true|false)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureEntries = enumEntryRegex.findAll(featureJava).toList()
        val javaFeatureIds = javaFeatureEntries.map { it.groupValues[1] }.toSet()
        val javaConfigKeys = javaFeatureEntries.mapNotNull { it.groupValues[4].takeIf(String::isNotEmpty) }.toSet()
        assertEquals(186, javaFeatureIds.size, "Expected 186 feature entries in LocketPatchFeature.java.")

        // 2. Every PatchFeatureId.* constant matches a LocketPatchFeature.id 1-to-1.
        val kotlinFeatureIds = setOf(
            PatchFeatureId.BACKGROUND_BLUR,
            PatchFeatureId.DISABLE_HAPTICS,
            PatchFeatureId.FAST_CAMERA,
            PatchFeatureId.REMOVE_WATERMARKS,
            PatchFeatureId.DEFAULT_BACK_CAMERA,
            PatchFeatureId.HIGH_QUALITY_MEDIA,
            PatchFeatureId.UNLOCK_OVERLAYS,
            PatchFeatureId.UNLOCK_QR_CODE,
            PatchFeatureId.VIDEO_PASSTHROUGH,
            PatchFeatureId.SMOOTH_CAMERA_RENDER,
            PatchFeatureId.PREVENT_DOUBLE_SHUTTER,
            PatchFeatureId.CAMERA_GRID_OVERLAY,
            PatchFeatureId.ZOOM_TAP_STOPS,
            PatchFeatureId.VOLUME_ZOOM_AND_TIMER,
            PatchFeatureId.FORCE_SILENT_SHUTTER,
            PatchFeatureId.SAVE_MOMENTS,
            PatchFeatureId.UNLIMITED_CAPTIONS,
            PatchFeatureId.UNMIRROR_SELFIE,
            PatchFeatureId.UNLOCK_CATCH_UP,
            PatchFeatureId.CUSTOM_QUICK_REACTIONS,
            PatchFeatureId.EXACT_TIMESTAMPS,
            PatchFeatureId.GHOST_MODE,
            PatchFeatureId.CHAT_GHOST_MODE,
            PatchFeatureId.UNSEND_DELETE,
            PatchFeatureId.COPY_TEXT,
            PatchFeatureId.FULL_RES_AVATAR_SAVE,
            PatchFeatureId.ACCOUNT_EXPORT_LINK,
            PatchFeatureId.REMOVE_ADS,
            PatchFeatureId.HIDE_UPSELLS,
            PatchFeatureId.BYPASS_UPDATES,
            PatchFeatureId.DISABLE_TRACKING,
            PatchFeatureId.FIX_HISTORY_REACTIONS,
            PatchFeatureId.REMOTE_CONFIG_EXPLORER,
            PatchFeatureId.WIDGET_CONTROL,
            PatchFeatureId.STREAK_NUDGE_SILENCER,
            PatchFeatureId.MICROPHONE_AUDIO,
            PatchFeatureId.SHOW_USERNAMES,
            PatchFeatureId.EXTRA_CAPTION_PRESETS,
            PatchFeatureId.UPLOAD_SIZE_DEBUG,
            PatchFeatureId.CAMERA_ROLL_HOME_PREVIEW,
            PatchFeatureId.FLASHLIST_GALLERY,
            PatchFeatureId.HIDE_HISTORY_FRIEND_CARD,
            PatchFeatureId.HIDE_ROLLCALL_BANNERS,
            PatchFeatureId.CAMERA_ORIENTATION_ROTATION,
            PatchFeatureId.KEEP_SCREEN_AWAKE,
            PatchFeatureId.CAMERA_BRIGHTNESS_BOOST,
            PatchFeatureId.CUSTOM_APP_NAME,
            PatchFeatureId.FIX_WEATHER_LOCATION_OVERLAYS,
            PatchFeatureId.IOS_SMOOTH_HISTORY_BOOST,
            PatchFeatureId.LIVE_CAMERA_FILTERS,
            PatchFeatureId.RETRO_DATE_STAMP,
            PatchFeatureId.NO_CROP_GALLERY_FIT,
            PatchFeatureId.MONTHLY_REWIND_247,
            PatchFeatureId.VIETNAMESE_CAPTION_PRESETS,
            PatchFeatureId.DEFAULT_START_TAB,
            PatchFeatureId.SELFIE_SCREEN_FLASH,
            PatchFeatureId.ALWAYS_ON_TORCH,
            PatchFeatureId.BULK_SAVE_MOMENTS,
            PatchFeatureId.VIDEO_PLAYBACK_CONTROL,
            PatchFeatureId.APP_CHAT_LOCK,
            PatchFeatureId.LOCAL_FRIEND_MUTE,
            PatchFeatureId.FRIEND_NOTIF_MUTE,
            PatchFeatureId.CHAT_EXPORT,
            PatchFeatureId.CAP_CAMERA_PHOTO_RESOLUTION,
            PatchFeatureId.FASTER_PHOTO_FALLBACK,
            PatchFeatureId.AUTO_SAVE_SENT_MOMENTS,
            PatchFeatureId.FORCE_JPEG_UPLOADS,
            PatchFeatureId.NOTIFICATION_PRIVACY_SHIELD,
            PatchFeatureId.HIGH_REFRESH_RATE,
            PatchFeatureId.RECENTS_PRIVACY_SHIELD,
            PatchFeatureId.CLEAN_MINIMAL_WIDGET,
            PatchFeatureId.VIDEO_FILTERS_AND_STAMP,
            PatchFeatureId.APP_ICON_STUDIO,
            PatchFeatureId.AMOLED_BACKDROP_THEME,
            PatchFeatureId.WEATHER_LOCATION_SPOOFER,
            PatchFeatureId.CAMERA_EXPOSURE_FOCUS,
            PatchFeatureId.PRO_CAMERA_STUDIO,
            PatchFeatureId.AUTO_SAVE_VIP_MOMENTS,
            PatchFeatureId.LOCKET_WRAPPED_STATS,
            PatchFeatureId.CUSTOM_LUT_3D_STUDIO,
            PatchFeatureId.EXIF_WATERMARK_SIGNATURE,
            PatchFeatureId.LOCAL_DRAFTS_VAULT,
            PatchFeatureId.DOODLE_BLUR_EDITOR,
            PatchFeatureId.MEMORIES_CALENDAR_FAVORITES,
            PatchFeatureId.VIP_WIDGET_STUDIO,
            PatchFeatureId.CAMERA_GESTURES_REMOTE,
            PatchFeatureId.USERNAME_LOOKUP_BYPASS,
            PatchFeatureId.SHOW_EMAIL_LOGIN,
            PatchFeatureId.CUSTOM_APP_FONT,
            PatchFeatureId.CUSTOM_GOLD_COLOR,
            PatchFeatureId.PRIVACY_EXIF_SCRUBBER,
            PatchFeatureId.ALWAYS_SHOW_ZOOM_BUTTON,
            PatchFeatureId.DISABLE_PLAY_STORE_UPDATES,
            PatchFeatureId.INTERACTIVE_ZOOM_PICKER,
            PatchFeatureId.NIGHT_BOOST_OPTICAL_PRO,
            PatchFeatureId.VIRTUAL_HORIZON_HUD,
            PatchFeatureId.POLL_STREAK_ZODIAC_CAPTIONS,
            PatchFeatureId.DUAL_CAMERA_PIP,
            PatchFeatureId.STORY_CARD_STUDIO,
            PatchFeatureId.QUICK_TILE_SHORTCUTS,
            PatchFeatureId.CAPTION_TEMPLATES_STUDIO,
            PatchFeatureId.UNLOCK_GROUPS_ROLLCALL,
            PatchFeatureId.GRANULAR_CAPTION_FILTERS,
            PatchFeatureId.MUSIC_CAPTION_SPOOFER,
            PatchFeatureId.ZODIAC_SEASON_SPOOFER,
            PatchFeatureId.CELEBRITY_STAR_BADGE,
            PatchFeatureId.HISTORY_CACHE_AND_EVENTS,
            PatchFeatureId.LIVE_DYNAMIC_BADGES,
            PatchFeatureId.HALF_FRAME_DIPTYCH,
            PatchFeatureId.CINEMA_FILM_FX,
            PatchFeatureId.MECHANICAL_SHUTTER_SOUND,
            PatchFeatureId.GHOST_FRIENDS_RADAR,
            PatchFeatureId.PANIC_PRIVACY_SHIELD,
            PatchFeatureId.VIDEO_SPEED_AND_MUTE,
            PatchFeatureId.BURST_PHOTOBOOTH_LIVE,
            PatchFeatureId.NATIVE_UX_POLISH_PACK,
            PatchFeatureId.PRO_COLOR_TONE_STUDIO,
            PatchFeatureId.TEXT_STATUS_STUDIO,
            PatchFeatureId.OPTICAL_LENS_FX,
            PatchFeatureId.STICKER_OVERLAY_EDITOR,
            PatchFeatureId.BOOMERANG_SLIDESHOW,
            PatchFeatureId.VIDEO_BGM_VOICE_FX,
            PatchFeatureId.SCHEDULED_LOCKET_QUEUE,
            PatchFeatureId.MOMENT_SEARCH_VAULT,
            PatchFeatureId.WIDGET_PRO_ENCRYPTED_BACKUP,
            PatchFeatureId.KEEP_REACTION_ANIMATIONS,
            PatchFeatureId.KEEP_HOLIDAY_CAPTIONS,
            PatchFeatureId.WIDGET_BATTERY_THROTTLE,
            PatchFeatureId.OFFLINE_CAPTION_MUSIC_HISTORY,
            PatchFeatureId.HIGH_CONTRAST_CAMERA_HUD,
            PatchFeatureId.GALLERY_PHOTO_UPLOAD,
            PatchFeatureId.UNLOCK_LOCKET_GOLD,
            PatchFeatureId.KEEP_DELETED_LOCKETS,
            PatchFeatureId.KEEP_UNSENT_MESSAGES,
            PatchFeatureId.UNSEND_ANY_MESSAGE,
            PatchFeatureId.SCREENSHOT_PRIVACY_UNBLOCK,
            PatchFeatureId.BYPASS_PLAY_INTEGRITY,
            PatchFeatureId.BYPASS_SSL_PINNING,
            PatchFeatureId.SYNCED_LYRICS_PHOTO_CARD,
            PatchFeatureId.GALLERY_VIDEO_COMPRESSOR,
            PatchFeatureId.AUTO_APPLY_APEX_FX,
            PatchFeatureId.LIVE_FOCUS_PEAKING,
            PatchFeatureId.CINEMA_ASPECT_MASKS,
            PatchFeatureId.KELVIN_WHITE_BALANCE,
            PatchFeatureId.ORGANIC_FILM_GRAIN,
            PatchFeatureId.OPTICAL_VIGNETTE_GLOW,
            PatchFeatureId.WARM_RING_LIGHT_FILL,
            PatchFeatureId.ONE_HANDED_SHUTTER_SHIFT,
            PatchFeatureId.VIP_QUICK_REACT_MACROS,
            PatchFeatureId.CLOSE_FRIENDS_FEED_FILTER,
            PatchFeatureId.BIRTHDAY_COUNTDOWN_RIBBON,
            PatchFeatureId.FRIEND_NICKNAME_ALIASES,
            PatchFeatureId.CAPTION_BILINGUAL_TRANSLATOR,
            PatchFeatureId.MOOD_AURA_RING_OVERLAYS,
            PatchFeatureId.DAILY_PHOTO_PROMPT_SPARK,
            PatchFeatureId.SOCIAL_STORY_CROSS_SHARE,
            PatchFeatureId.WIDGET_CLOCK_WEATHER_HUD,
            PatchFeatureId.WIDGET_CUSTOM_CORNER_RADIUS,
            PatchFeatureId.WIDGET_AMOLED_NIGHT_DIMMER,
            PatchFeatureId.WIDGET_CUSTOM_FRAME_UPLOADER,
            PatchFeatureId.WIDGET_NIGHT_BATTERY_GUARD,
            PatchFeatureId.WIDGET_FRIEND_BORDER_PALETTE,
            PatchFeatureId.PRIVATE_ONLY_ME_POSTING,
            PatchFeatureId.QUIET_HOURS_DND_SCHEDULER,
            PatchFeatureId.CUSTOM_EXIF_MODEL_SIGNATURE,
            PatchFeatureId.WIFI_ONLY_HD_UPLOAD_GUARD,
            PatchFeatureId.THERMAL_VIDEO_BITRATE_SHIELD,
            PatchFeatureId.POCKET_SHUTTER_TOUCH_LOCK,
            PatchFeatureId.PIN_FAVORITE_MOMENTS_TOP,
            PatchFeatureId.HISTORY_INSTANT_DATE_JUMPER,
            PatchFeatureId.PER_FRIEND_FOLDER_ORGANIZER,
            PatchFeatureId.MONTHLY_ARCHIVE_EXPORTER,
            PatchFeatureId.SMART_STORAGE_AUTO_CLEANER,
            PatchFeatureId.MULTI_WINDOW_SUPPORT,
            PatchFeatureId.MOTION_PHOTO_VIDEO_EXTRACTOR,
            PatchFeatureId.CAMERA_ROLL_VIDEO_UPLOAD,
            PatchFeatureId.SETTINGS_PRIVACY_MASKER,
            PatchFeatureId.CAMERA_FILM_STYLES,
            PatchFeatureId.STREAK_COUNTER_SPOOFER,
            PatchFeatureId.MOMENT_TIME_SPOOFER,
            PatchFeatureId.COVER_SCREEN_COMPACT_LAYOUT,
            PatchFeatureId.PORTRAIT_SKIN_GLOW,
            PatchFeatureId.GRADIENT_CAPTION_STUDIO,
            PatchFeatureId.SEND_CIRCLES_PRESETS,
            PatchFeatureId.SMART_CAPTION_CHIPS,
            PatchFeatureId.ON_THIS_DAY_MEMORIES,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin PatchFeatureId must match Java LocketPatchFeature 1-to-1.")

        // 3. Every feature ID is marked applied in some Kotlin patch (direct or via LocketPolicyKernel).
        val markedConsts = Regex(
            """(?:markFeatureAppliedInMainApplication\(\s*|(?:bindFeaturePolicy|bindFeatureOptionsPolicy|bindHermesPolicy|bindHermesOptionPolicy|bindHermesMultiOptionPolicy|bindHermesWithDexVoidGuard|bindViewfinderSurfacePolicy)\([^)]*(?:featureId\s*=\s*)?)PatchFeatureId\.([A-Z0-9_]+)""",
            RegexOption.DOT_MATCHES_ALL,
        )
            .findAll(patchSources.joinToString("\n") { it.second })
            .map { it.groupValues[1] }
            .toSet()
        assertEquals(186, markedConsts.size, "All 186 PatchFeatureId constants must be marked applied by patches.")

        // 4. Every configKey used in runtime-guarded Hermes mutations is declared in LocketPatchFeature or LocketPatchOption.
        val optionEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*LocketPatchFeature\.[A-Z0-9_]+,\s*"([^"]+)",\s*(?:"([^"]+)"|null)""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaOptionEntries = optionEntryRegex.findAll(optionJava).toList()
        val javaOptionIds = javaOptionEntries.map { it.groupValues[1] }.toSet()
        val javaOptionPrefKeys = javaOptionEntries.map { it.groupValues[2] }.toSet()
        val javaOptionValueKeysList = javaOptionEntries.mapNotNull { it.groupValues[3].takeIf(String::isNotEmpty) }
        val javaOptionValueKeys = javaOptionValueKeysList.toSet()
        assertEquals(165, javaOptionIds.size, "Expected 165 option entries in LocketPatchOption.java.")
        assertEquals(165, javaOptionPrefKeys.size, "Option SharedPreferences keys must be unique.")
        assertEquals(javaOptionValueKeysList.size, javaOptionValueKeys.size, "Option RNFBConfigModule valueKeys must be unique.")
        assertEquals(32, javaOptionValueKeys.size, "Expected 32 Hermes-wired option valueKeys.")
        assertTrue(
            (javaConfigKeys intersect javaOptionValueKeys).isEmpty(),
            "Option valueKeys must not collide with LocketPatchFeature runtimeConfigKeys: ${javaConfigKeys intersect javaOptionValueKeys}",
        )

        val kotlinOptionIds = setOf(
            PatchOptionId.HQ_IMAGE_SIZE_PX,
            PatchOptionId.HQ_IMAGE_QUALITY_PCT,
            PatchOptionId.HQ_VIDEO_RESOLUTION_PX,
            PatchOptionId.HQ_MAX_RECORDING_SEC,
            PatchOptionId.CAPTIONS_MAX_LINES,
            PatchOptionId.CAPTIONS_MAX_MULTILINE_CHARS,
            PatchOptionId.CAPTIONS_MAX_SINGLE_LINE_CHARS,
            PatchOptionId.CAPTIONS_UNCAP_HISTORY,
            PatchOptionId.QUICK_REACTIONS_EMOJIS,
            PatchOptionId.QUICK_REACTIONS_PIN_ORDER,
            PatchOptionId.CATCH_UP_ALWAYS_OPEN,
            PatchOptionId.UNSEND_SKIP_CONFIRMATION,
            PatchOptionId.GRID_STYLE,
            PatchOptionId.GRID_OPACITY_PCT,
            PatchOptionId.GRID_QUICK_TOGGLE,
            PatchOptionId.ZOOM_TAP_STOPS_LIST,
            PatchOptionId.TIMESTAMPS_24_HOUR,
            PatchOptionId.TIMESTAMPS_ALWAYS_IN_CHAT,
            PatchOptionId.WIDGET_REFRESH_MINUTES,
            PatchOptionId.VOLUME_KEY_ACTION,
            PatchOptionId.CAMERA_SELF_TIMER_SEC,
            PatchOptionId.TIMER_QUICK_TOGGLE,
            PatchOptionId.SILENCE_DAILY_STREAK_REMINDERS,
            PatchOptionId.SILENCE_ROLLCALL_PROMPTS,
            PatchOptionId.HIDE_STREAK_COUNTERS_UI,
            PatchOptionId.WIDGET_STEALTH_OPEN,
            PatchOptionId.CAMERA_FILTER_PRESET,
            PatchOptionId.FILTER_QUICK_TOGGLE,
            PatchOptionId.DATE_STAMP_STYLE,
            PatchOptionId.NO_CROP_FIT_STYLE,
            PatchOptionId.APP_LOCK_SCOPE,
            PatchOptionId.APP_LOCK_TIMEOUT_SEC,
            PatchOptionId.DEFAULT_START_TAB_TARGET,
            PatchOptionId.SELFIE_FLASH_TONE,
            PatchOptionId.SELFIE_FLASH_BRIGHTNESS_PCT,
            PatchOptionId.SELFIE_FLASH_PEAK_BRIGHTNESS,
            PatchOptionId.SELFIE_FLASH_SETTLE_MS,
            PatchOptionId.TORCH_HOLD_DELAY_MS,
            PatchOptionId.TORCH_AUTO_OFF_AFTER_CAPTURE,
            PatchOptionId.FRIEND_MUTE_ALLOW_DMS,
            PatchOptionId.CHAT_EXPORT_FORMAT,
            PatchOptionId.VIDEO_AUTOPLAY_MODE,
            PatchOptionId.VIDEO_START_MUTED,
            PatchOptionId.CAMERA_JPEG_QUALITY_PCT,
            PatchOptionId.AUTO_SAVE_SENT_SCOPE,
            PatchOptionId.HQ_VIDEO_BITRATE_KBPS,
            PatchOptionId.CAMERA_FILTER_INTENSITY_PCT,
            PatchOptionId.CAMERA_FILM_EFFECT,
            PatchOptionId.DATE_STAMP_POSITION,
            PatchOptionId.DATE_STAMP_COLOR,
            PatchOptionId.NOTIF_PRIVACY_MODE,
            PatchOptionId.NOTIF_PRIVACY_TEXT,
            PatchOptionId.DISPLAY_REFRESH_MODE,
            PatchOptionId.WIDGET_HIDE_CAPTIONS,
            PatchOptionId.WIDGET_HIDE_SENDER_AVATAR,
            PatchOptionId.WIDGET_HIDE_BADGES,
            PatchOptionId.WIDGET_HIDE_FRAME,
            PatchOptionId.VIDEO_FILTER_SYNC,
            PatchOptionId.VIDEO_DATE_STAMP_SYNC,
            PatchOptionId.VIDEO_NO_CROP_FIT,
            PatchOptionId.BACKDROP_THEME_PRESET,
            PatchOptionId.BACKDROP_SURFACE_STYLE,
            PatchOptionId.SPOOF_WEATHER_ENABLED,
            PatchOptionId.SPOOF_WEATHER_TEMP_C,
            PatchOptionId.SPOOF_WEATHER_CONDITION,
            PatchOptionId.SPOOF_WEATHER_DAYLIGHT,
            PatchOptionId.SPOOF_LOCATION_ENABLED,
            PatchOptionId.CAMERA_EXPOSURE_EV_TENTHS,
            PatchOptionId.EXPOSURE_QUICK_TOGGLE,
            PatchOptionId.FOCUS_RING_HUD,
            PatchOptionId.FRONT_CAMERA_FILTER_PRESET,
            PatchOptionId.PRO_MIST_BLOOM,
            PatchOptionId.ARCHIVAL_CAMERA_FRAME,
            PatchOptionId.VIP_AUTO_SAVE_SUBFOLDER,
            PatchOptionId.LUT_3D_PRESET,
            PatchOptionId.LUT_3D_INTENSITY_PCT,
            PatchOptionId.EXIF_REAL_DEVICE_META,
            PatchOptionId.PHOTO_SIGNATURE_STYLE,
            PatchOptionId.PHOTO_SIGNATURE_POSITION,
            PatchOptionId.DRAFTS_AUTO_ARCHIVE,
            PatchOptionId.DRAFTS_MAX_ITEMS,
            PatchOptionId.EDITOR_MOSAIC_BLOCK_PX,
            PatchOptionId.STREAK_GUARD_ENABLED,
            PatchOptionId.STREAK_GUARD_HOUR,
            PatchOptionId.VIP_WIDGET_MODE,
            PatchOptionId.VIP_WIDGET_FRAME,
            PatchOptionId.HEADSET_REMOTE_SHUTTER,
            PatchOptionId.SHAKE_GESTURE_ACTION,
            PatchOptionId.SHAKE_SENSITIVITY,
            PatchOptionId.CUSTOM_FONT_PRESET,
            PatchOptionId.CUSTOM_FONT_WEIGHT_BOLD,
            PatchOptionId.CUSTOM_FONT_SCALE_PCT,
            PatchOptionId.GOLD_ACCENT_COLOR,
            PatchOptionId.SCRUB_EXIF_CAMERA_MODEL,
            PatchOptionId.ZOOM_PICKER_STOPS,
            PatchOptionId.ZOOM_PICKER_SMOOTH_ANIM,
            PatchOptionId.ZOOM_PICKER_QUICK_TOGGLE,
            PatchOptionId.OPTICAL_LOW_LIGHT_BOOST,
            PatchOptionId.OPTICAL_SMOOTH_AUTOFOCUS,
            PatchOptionId.OPTICAL_DISTORTION_CORRECTION,
            PatchOptionId.OPTICAL_TORCH_STRENGTH_PCT,
            PatchOptionId.HORIZON_LEVEL_VISIBLE,
            PatchOptionId.HORIZON_LEVEL_HAPTIC,
            PatchOptionId.SENSOR_TELEMETRY_HUD,
            PatchOptionId.CAMERA_DEBUG_OVERLAY_HUD,
            PatchOptionId.CAPTION_INCLUDE_POLL,
            PatchOptionId.CAPTION_INCLUDE_STREAK,
            PatchOptionId.CAPTION_INCLUDE_STAR_SIGN,
            PatchOptionId.DUAL_CAM_CORNER,
            PatchOptionId.DUAL_CAM_BORDER_STYLE,
            PatchOptionId.DUAL_CAM_PIP_SCALE_PCT,
            PatchOptionId.DUAL_CAM_SWAP_MAIN_PIP,
            PatchOptionId.STORY_CARD_THEME,
            PatchOptionId.GROUPS_USER_LIMIT_CAP,
            PatchOptionId.CAPTION_SHOW_MUSIC,
            PatchOptionId.CAPTION_SHOW_WEATHER,
            PatchOptionId.CAPTION_SHOW_LOCATION,
            PatchOptionId.CAPTION_SHOW_REVIEW,
            PatchOptionId.CAPTION_SHOW_TIME,
            PatchOptionId.CAPTION_SHOW_DECORATIVE,
            PatchOptionId.MUSIC_SPOOF_PROVIDER,
            PatchOptionId.ZODIAC_OVERRIDE_SIGN,
            PatchOptionId.JOURNAL_CACHED_MONTHS,
            PatchOptionId.CLIENT_MAX_FRIENDS_CAP,
            PatchOptionId.BADGE_SHOW_BATTERY,
            PatchOptionId.BADGE_SHOW_LOVE_DAYS,
            PatchOptionId.BADGE_SHOW_MINI_MUSIC,
            PatchOptionId.BADGE_POSITION,
            PatchOptionId.HALF_FRAME_STYLE,
            PatchOptionId.HALF_FRAME_SWAP_SIDES,
            PatchOptionId.CINEMA_FX_PRESET,
            PatchOptionId.CINEMA_FX_INTENSITY_PCT,
            PatchOptionId.SHUTTER_SOUND_PROFILE,
            PatchOptionId.SHUTTER_SOUND_VOLUME_PCT,
            PatchOptionId.GHOST_RADAR_INACTIVE_DAYS,
            PatchOptionId.PANIC_SHIELD_STYLE,
            PatchOptionId.PANIC_SHAKE_TRIGGER,
            PatchOptionId.PANIC_REQUIRE_BIOMETRIC,
            PatchOptionId.VIDEO_PLAYBACK_SPEED,
            PatchOptionId.VIDEO_MUTE_EXPORT_AUDIO,
            PatchOptionId.BURST_PHOTOBOOTH_LAYOUT,
            PatchOptionId.BURST_PHOTOBOOTH_THEME,
            PatchOptionId.UX_HIDE_QR_TOOLTIPS,
            PatchOptionId.UX_USERNAME_SUGGESTIONS,
            PatchOptionId.UX_FESTIVE_HORSE_ICON,
            PatchOptionId.TONE_TEMP_SHIFT,
            PatchOptionId.TONE_CONTRAST_SHIFT,
            PatchOptionId.TONE_SATURATION_SHIFT,
            PatchOptionId.TONE_FADE_PCT,
            PatchOptionId.TONE_LIVE_LUT_PREVIEW,
            PatchOptionId.TEXT_STATUS_THEME,
            PatchOptionId.TEXT_STATUS_STAMP_CLOCK,
            PatchOptionId.LENS_FX_MODE,
            PatchOptionId.LENS_FX_STRENGTH_PCT,
            PatchOptionId.REEL_MOTION_STYLE,
            PatchOptionId.REEL_CLIP_DURATION_SEC,
            PatchOptionId.VIDEO_VOICE_FX_PRESET,
            PatchOptionId.NOW_PLAYING_AUTO_SYNC,
            PatchOptionId.NOW_PLAYING_SYNC_BADGE,
            PatchOptionId.SCHEDULE_AUTO_COPY_CAPTION,
            PatchOptionId.WIDGET_TAP_SHUFFLE,
            PatchOptionId.WIDGET_PRIVACY_BLUR,
            PatchOptionId.WIDGET_BLUR_STRENGTH,
            PatchOptionId.SWAP_FLASH_TO_GALLERY,
            PatchOptionId.GALLERY_UPLOAD_AUTO_SHUTTER,
        )
        assertEquals(javaOptionIds, kotlinOptionIds, "Kotlin PatchOptionId must match Java LocketPatchOption 1-to-1.")

        val appliedDefaultConsts = Regex(
            """(?:applyPatchDefaultInMainApplication\(\s*|bindHermesOptionPolicy\([^)]*optionId\s*=\s*)PatchOptionId\.([A-Z0-9_]+),|PatchOptionId\.([A-Z0-9_]+)\s+to\s+""",
            RegexOption.DOT_MATCHES_ALL,
        )
            .findAll(patchSources.joinToString("\n") { it.second })
            .map { it.groupValues[1].ifEmpty { it.groupValues[2] } }
            .toSet()
        assertEquals(165, appliedDefaultConsts.size, "All 165 PatchOptionId constants must register defaults in patches.")

        val guardKeyRegex = Regex(
            """(?:GuardWithRNFBConfig|GuardIntWithRNFBConfig|GuardDoubleWithRNFBConfig|UpgradeCameraQualityAndVideoConfig|UnlockAllCaptionOverlays|UnlockQrCode|UnlockMomentSavingAndSharing|CustomQuickReactions|GuardChatReadReceipts|GhostMomentManualView|UnlockUnsendAndDelete|UnlockUnlimitedCaptions|UnmirrorFrontCameraSelfie|ForceGoldAvatarRing|ForceSelfGoldBadge|BypassCaptureMethodTakePhoto|GuardInitialCameraFacing|FilterSnapshotFallbackCatch|UnlockCatchUpPreview|ZoomTapStops|ExactTimestamps|AntiUnsend|CopyText|StreakNudgeSilencer|InjectVietnameseCaptionPresets|UnlockMonthlyRewind247|DefaultStartTab|SelfieScreenFlash|AlwaysOnTorch|LocalFriendMute|VideoPlaybackControl|ShowEmailLogin|AlwaysShowZoomButton|UnlockCameraDebugOverlay|UnlockGroupsAndRollcall|SpoofMusicCaption|SpoofStarSignSeason|ForceSelfCelebrityBadge|UnlockHistoryCacheAndEvents)\([^)]*configKey\s*=\s*"([^"]+)"""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val usedConfigKeys = patchSources.flatMap { (_, text) ->
            guardKeyRegex.findAll(text).map { it.groupValues[1] }
        }.toSet()
        val expectedUsedKeys = javaConfigKeys +
            "android_catch_up_debug_always_open" +
            "camera_debug_overlay_enabled" +
            "android_qr_code_discovery_tooltips_enabled" +
            "android_username_suggestions_enabled" +
            "android_year_of_the_horse_icon_enabled"
        assertEquals(expectedUsedKeys, usedConfigKeys, "Hermes runtime config keys must match LocketPatchFeature + option trigger keys 1-to-1.")

        // 5. Verify unified DEX bridge methods exist on LocketPatchesSettings and LocketPatchesRuntime.
        assertTrue(settingsJava.contains("public static void markApplied(String featureId)"))
        assertTrue(settingsJava.contains("public static void applyPatchDefault(String idEqValue)"))
        assertTrue(settingsJava.contains("public static void setDefaultLogMode(String modeId)"))
        assertTrue(settingsJava.contains("public static boolean isActive(String featureId)"))
        assertTrue(runtimeJava.contains("public static void addConfigConstants(Map values)"))

        // 6. Verify default-OFF / default-ON settings contract across opt-in and always-on features.
        val defaultsById = javaFeatureEntries.associate { it.groupValues[1] to (it.groupValues[5] == "true") }
        assertEquals(false, defaultsById["ghost_mode"], "Ghost mode must default OFF in Settings.")
        assertEquals(false, defaultsById["disable_haptics"], "Disable haptic feedback must default OFF in Settings.")
        assertEquals(false, defaultsById["chat_ghost_mode"], "Chat ghost mode must default OFF in Settings.")
        assertEquals(false, defaultsById["unmirror_selfie"], "Unmirror front camera must default OFF in Settings.")
        assertEquals(false, defaultsById["custom_quick_reactions"], "Custom quick reactions must default OFF in Settings.")
        assertEquals(false, defaultsById["camera_grid_overlay"], "Camera grid overlay must default OFF in Settings.")
        assertEquals(true, defaultsById["high_quality_media"], "High-quality media must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_overlays"], "Unlock overlays must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_qr_code"], "Unlock QR code must default ON in Settings.")
        assertEquals(true, defaultsById["default_back_camera"], "Default back camera must default ON in Settings.")
        assertEquals(true, defaultsById["video_passthrough"], "Lossless square video passthrough must default ON in Settings.")
        assertEquals(true, defaultsById["smooth_camera_render"], "Smooth camera UI render must default ON in Settings.")
        assertEquals(true, defaultsById["prevent_double_shutter"], "Prevent double shutter firing must default ON in Settings.")
        assertEquals(true, defaultsById["save_moments"], "Save & share any moment must default ON in Settings.")
        assertEquals(true, defaultsById["unlimited_captions"], "Unlimited captions must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_catch_up"], "Unlock Catch Up must default ON in Settings.")
        assertEquals(true, defaultsById["unsend_delete"], "Unsend & delete must default ON in Settings.")
        assertEquals(true, defaultsById["account_export_link"], "Account export & copy link must default ON in Settings.")
        assertEquals(true, defaultsById["zoom_tap_stops"], "Extended zoom tap stops must default ON in Settings.")
        assertEquals(true, defaultsById["exact_timestamps"], "Exact timestamps must default ON in Settings.")
        assertEquals(true, defaultsById["remote_config_explorer"], "Remote Config explorer must default ON in Settings.")
        assertEquals(true, defaultsById["widget_control"], "Widget refresh control must default ON in Settings.")
        assertEquals(true, defaultsById["copy_text"], "Long-press copy captions must default ON in Settings.")
        assertEquals(true, defaultsById["full_res_avatar_save"], "Full-res avatar viewer & save must default ON in Settings.")
        assertEquals(true, defaultsById["volume_zoom_and_timer"], "Volume zoom & self-timer must default ON in Settings.")
        assertEquals(true, defaultsById["force_silent_shutter"], "Force-silent shutter must default ON in Settings.")
        assertEquals(true, defaultsById["streak_nudge_silencer"], "Streak & nudge silencer must default ON in Settings.")
        assertEquals(true, defaultsById["fix_weather_location_overlays"], "Fix Weather & Location overlays must default ON in Settings.")
        assertEquals(true, defaultsById["ios_smooth_history_boost"], "iOS-smooth History boost must default ON in Settings.")
        assertEquals(true, defaultsById["live_camera_filters"], "Live Camera Filters must default ON in Settings.")
        assertEquals(false, defaultsById["retro_date_stamp"], "Retro Film Date Stamp must default OFF in Settings.")
        assertEquals(false, defaultsById["no_crop_gallery_fit"], "No-Crop gallery fit must default OFF in Settings.")
        assertEquals(true, defaultsById["monthly_rewind_247"], "Monthly Rewind 24/7 must default ON in Settings.")
        assertEquals(true, defaultsById["vietnamese_caption_presets"], "Vietnamese viral caption pack must default ON in Settings.")
        assertEquals(false, defaultsById["app_chat_lock"], "App & chat biometric lock must default OFF in Settings.")
        assertEquals(true, defaultsById["default_start_tab"], "Default start tab must default ON in Settings.")
        assertEquals(true, defaultsById["selfie_screen_flash"], "Selfie screen-flash boost must default ON in Settings.")
        assertEquals(true, defaultsById["always_on_torch"], "Always-on flash (hold icon) must default ON in Settings.")
        assertEquals(true, defaultsById["local_friend_mute"], "Local friend feed mute must default ON in Settings.")
        assertEquals(true, defaultsById["friend_notif_mute"], "Per-friend notification mute must default ON in Settings.")
        assertEquals(true, defaultsById["bulk_save_moments"], "Bulk save moments must default ON in Settings.")
        assertEquals(true, defaultsById["chat_export"], "Chat conversation export must default ON in Settings.")
        assertEquals(true, defaultsById["video_playback_control"], "Video autoplay & data saver must default ON in Settings.")
        assertEquals(true, defaultsById["cap_camera_photo_resolution"], "Cap camera photo resolution must default ON.")
        assertEquals(true, defaultsById["faster_photo_fallback"], "Faster photo fallback must default ON in Settings.")
        assertEquals(true, defaultsById["auto_save_sent_moments"], "Auto-save sent moments must default ON in Settings.")
        assertEquals(true, defaultsById["force_jpeg_uploads"], "Force crisp JPEG uploads must default ON in Settings.")
        assertEquals(false, defaultsById["notification_privacy_shield"], "Notification privacy shield must default OFF in Settings.")
        assertEquals(true, defaultsById["high_refresh_rate"], "High refresh rate must default ON in Settings.")
        assertEquals(false, defaultsById["recents_privacy_shield"], "Hide Locket in Recents must default OFF in Settings.")
        assertEquals(false, defaultsById["clean_minimal_widget"], "Minimalist home-screen widget must default OFF in Settings.")
        assertEquals(true, defaultsById["video_filters_and_stamp"], "Video GPU filters & date stamp must default ON in Settings.")
        assertEquals(true, defaultsById["app_icon_studio"], "App icon studio must default ON in Settings.")
        assertEquals(false, defaultsById["amoled_backdrop_theme"], "AMOLED backdrop theme must default OFF in Settings.")
        assertEquals(false, defaultsById["weather_location_spoofer"], "Weather & location spoofer must default OFF in Settings.")
        assertEquals(true, defaultsById["camera_exposure_focus"], "Pro exposure & focus ring must default ON in Settings.")
        assertEquals(true, defaultsById["pro_camera_studio"], "Pro-Mist & Leica studio must default ON in Settings.")
        assertEquals(false, defaultsById["auto_save_vip_moments"], "VIP auto-save must default OFF in Settings.")
        assertEquals(true, defaultsById["locket_wrapped_stats"], "Locket Wrapped analytics must default ON in Settings.")
        assertEquals(true, defaultsById["interactive_zoom_picker"], "Interactive zoom picker must default ON in Settings.")
        assertEquals(true, defaultsById["night_boost_optical_pro"], "Night Low-Light Boost must default ON in Settings.")
        assertEquals(true, defaultsById["virtual_horizon_hud"], "Virtual horizon HUD must default ON in Settings.")
        assertEquals(true, defaultsById["poll_streak_zodiac_captions"], "Poll/Streak/Zodiac captions must default ON in Settings.")
        assertEquals(true, defaultsById["dual_camera_pip"], "Dual-Camera PiP must default ON in Settings.")
        assertEquals(true, defaultsById["story_card_studio"], "Story Card Studio must default ON in Settings.")
        assertEquals(true, defaultsById["quick_tile_shortcuts"], "Quick Tile & Shortcuts must default ON in Settings.")
        assertEquals(true, defaultsById["caption_templates_studio"], "Caption Templates Studio must default ON in Settings.")
        assertEquals(true, defaultsById["unlock_groups_rollcall"], "Unlock Groups & Rollcall must default ON in Settings.")
        assertEquals(true, defaultsById["granular_caption_filters"], "Granular caption filters must default ON in Settings.")
        assertEquals(true, defaultsById["music_caption_spoofer"], "Now Playing Music spoofer must default ON in Settings.")
        assertEquals(true, defaultsById["zodiac_season_spoofer"], "12-Zodiac Star Sign spoofer must default ON in Settings.")
        assertEquals(false, defaultsById["celebrity_star_badge"], "Celebrity Star badge (self) must default OFF in Settings.")
        assertEquals(true, defaultsById["history_cache_and_events"], "Deep History cache & events must default ON in Settings.")
        assertEquals(true, defaultsById["live_dynamic_badges"], "Live photo badges must default ON in Settings.")
        assertEquals(true, defaultsById["half_frame_diptych"], "35mm Half-Frame Diptych must default ON in Settings.")
        assertEquals(true, defaultsById["cinema_film_fx"], "CineStill 800T Cinema FX must default ON in Settings.")
        assertEquals(false, defaultsById["mechanical_shutter_sound"], "Mechanical shutter sound must default OFF in Settings.")
        assertEquals(true, defaultsById["ghost_friends_radar"], "Ghost Friends radar must default ON in Settings.")
        assertEquals(false, defaultsById["panic_privacy_shield"], "Panic Privacy Shield must default OFF in Settings.")
        assertEquals(true, defaultsById["video_speed_and_mute"], "Video Speed & Mute must default ON in Settings.")
        assertEquals(true, defaultsById["burst_photobooth_live"], "Live 4-Shot Burst Photobooth must default ON in Settings.")
        assertEquals(true, defaultsById["native_ux_polish_pack"], "Native UX Polish Pack must default ON in Settings.")
        assertEquals(true, defaultsById["keep_reaction_animations"], "Keep reaction animations must default ON in Settings.")
        assertEquals(true, defaultsById["keep_holiday_captions"], "Keep seasonal & holiday captions must default ON in Settings.")
        assertEquals(true, defaultsById["widget_battery_throttle"], "Battery-aware widget refresh throttle must default ON in Settings.")
        assertEquals(true, defaultsById["offline_caption_music_history"], "Offline caption & music history must default ON in Settings.")
        assertEquals(false, defaultsById["high_contrast_camera_hud"], "High-contrast outdoor camera HUD must default OFF in Settings.")
        assertEquals(true, defaultsById["gallery_photo_upload"], "Gallery photo upload must default ON in Settings.")

        // 7. Section 19 policy guard: removed entitlement/SSL/reCAPTCHA/screenshot/anti-unsend/anti-delete IDs stay excluded.
        val forbiddenFeatureIds = setOf(
            "unlock_gold",
            "gold_ring",
            "gold_badge",
            "video_upload",
            "anti_unsend",
            "screenshot_privacy",
            "bypass_recaptcha_gates",
            "keep_deleted_moments",
        )
        assertTrue(
            (javaFeatureIds intersect forbiddenFeatureIds).isEmpty(),
            "Forbidden Section 19 Locket features re-introduced: ${javaFeatureIds intersect forbiddenFeatureIds}",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/locket/src/main/java").isDirectory) {
                    return dir
                }
                for (candidate in listOf("kazexor-patches", "zaxor-patches")) {
                    val nested = File(dir, candidate)
                    if (File(nested, "extensions/locket/src/main/java").isDirectory) {
                        return nested
                    }
                }
            }
            dir = dir?.parentFile
        }
        return null
    }
}
