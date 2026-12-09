// patches/src/test/kotlin/app/zaxor/patches/soundcloud/SoundCloudExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, non-root & compliance tests for SoundCloud patch suite

package app.zaxor.patches.soundcloud

import app.zaxor.patches.soundcloud.playback.abLoopPatch
import app.zaxor.patches.soundcloud.playback.androidAutoHomeQueuePatch
import app.zaxor.patches.soundcloud.playback.artistTrackBlocklistPatch
import app.zaxor.patches.soundcloud.playback.artworkDoubleTapSeekPatch
import app.zaxor.patches.soundcloud.playback.autoPauseNoisyPatch
import app.zaxor.patches.soundcloud.playback.autoSkipPreviewsPatch
import app.zaxor.patches.soundcloud.playback.fixForegroundServicePatch
import app.zaxor.patches.soundcloud.playback.fixNotificationArtworkPatch
import app.zaxor.patches.soundcloud.playback.fixPlayNextOrderPatch
import app.zaxor.patches.soundcloud.playback.focusPomodoroTimerPatch
import app.zaxor.patches.soundcloud.playback.hidePopupCommentsPatch
import app.zaxor.patches.soundcloud.playback.mixResumePositionPatch
import app.zaxor.patches.soundcloud.playback.outputDeviceAudioProfilePatch
import app.zaxor.patches.soundcloud.playback.playAlongWithOtherAppsPatch
import app.zaxor.patches.soundcloud.playback.playModeNotificationPatch
import app.zaxor.patches.soundcloud.playback.playbackSpeedPitchPatch
import app.zaxor.patches.soundcloud.playback.queueSwipeActionsPatch
import app.zaxor.patches.soundcloud.playback.searchLikesByLyricsPatch
import app.zaxor.patches.soundcloud.playback.silenceSkipperPatch
import app.zaxor.patches.soundcloud.playback.sleepTimerPatch
import app.zaxor.patches.soundcloud.playback.smoothCrossfadePatch
import app.zaxor.patches.soundcloud.playback.softwareEqualizerPatch
import app.zaxor.patches.soundcloud.playback.streamCacheControlPatch
import app.zaxor.patches.soundcloud.playback.syncedLyricsPatch
import app.zaxor.patches.soundcloud.playback.trackBookmarksPatch
import app.zaxor.patches.soundcloud.playback.trashBinPatch
import app.zaxor.patches.soundcloud.playback.volumeKeyTrackSkipPatch
import app.zaxor.patches.soundcloud.playback.sleepTimerFadeoutPatch
import app.zaxor.patches.soundcloud.playback.localQueueSnapshotPatch
import app.zaxor.patches.soundcloud.playback.btAutoResumeGuardPatch
import app.zaxor.patches.soundcloud.system.meteredArtworkGuardPatch
import app.zaxor.patches.soundcloud.ui.highContrastWaveformPatch
import app.zaxor.patches.soundcloud.settings.soundCloudSettingsMenuPatch
import app.zaxor.patches.soundcloud.shared.SoundCloudConstants
import app.zaxor.patches.soundcloud.shared.SoundCloudFeatureId
import app.zaxor.patches.soundcloud.system.batteryOptimizationPatch
import app.zaxor.patches.soundcloud.system.changePackageNamePatch
import app.zaxor.patches.soundcloud.system.cleanTrackingUrlsPatch
import app.zaxor.patches.soundcloud.system.crashLogDiagnosticsPatch
import app.zaxor.patches.soundcloud.system.customSoundCloudAppNamePatch
import app.zaxor.patches.soundcloud.system.disableConsentPopupPatch
import app.zaxor.patches.soundcloud.system.disableScreenshotSharePatch
import app.zaxor.patches.soundcloud.system.disableTelemetryPatch
import app.zaxor.patches.soundcloud.system.doubleBackExitPatch
import app.zaxor.patches.soundcloud.system.earHealthGuardPatch
import app.zaxor.patches.soundcloud.system.fixLikesWidgetPatch
import app.zaxor.patches.soundcloud.system.listeningStatsPatch
import app.zaxor.patches.soundcloud.system.lowerMinSdkPatch
import app.zaxor.patches.soundcloud.system.multiAccountSwitcherPatch
import app.zaxor.patches.soundcloud.system.removePhonePermissionPatch
import app.zaxor.patches.soundcloud.system.removePlayServicesDialogPatch
import app.zaxor.patches.soundcloud.system.screenComfortPatch
import app.zaxor.patches.soundcloud.system.shakeControlsPatch
import app.zaxor.patches.soundcloud.system.soundCloudAppLockPatch
import app.zaxor.patches.soundcloud.system.soundCloudGoPatch
import app.zaxor.patches.soundcloud.system.squarePlayerWidgetPatch
import app.zaxor.patches.soundcloud.system.widgetHeartTintPatch
import app.zaxor.patches.soundcloud.ui.amoledDarkThemePatch
import app.zaxor.patches.soundcloud.ui.blockInAppPromoPopupsPatch
import app.zaxor.patches.soundcloud.ui.curatedThemePalettePatch
import app.zaxor.patches.soundcloud.ui.customWaveformColorPatch
import app.zaxor.patches.soundcloud.ui.customizeBottomBarPatch
import app.zaxor.patches.soundcloud.ui.displayStudioPatch
import app.zaxor.patches.soundcloud.ui.filterHomeSectionsPatch
import app.zaxor.patches.soundcloud.ui.hdCoverArtSaverPatch
import app.zaxor.patches.soundcloud.ui.hideCastIconPatch
import app.zaxor.patches.soundcloud.ui.hideDuplicateRecommendationsPatch
import app.zaxor.patches.soundcloud.ui.hideFeedPromotedPatch
import app.zaxor.patches.soundcloud.ui.hideFeedRepostsPatch
import app.zaxor.patches.soundcloud.ui.hideImportBannerPatch
import app.zaxor.patches.soundcloud.ui.hideMessageIconPatch
import app.zaxor.patches.soundcloud.ui.hideUploadAndBellIconsPatch
import app.zaxor.patches.soundcloud.ui.legacyEdgeToEdgeFixPatch
import app.zaxor.patches.soundcloud.ui.liquidGlassTabBarPatch
import app.zaxor.patches.soundcloud.ui.materialYouThemePatch
import app.zaxor.patches.soundcloud.ui.performanceSmoothUiPatch
import app.zaxor.patches.soundcloud.ui.playerQuickDockPatch
import app.zaxor.patches.soundcloud.ui.stopIdleDiscoverAnimationsPatch
import app.zaxor.patches.soundcloud.ui.streamingQualityInfoPatch
import app.zaxor.patches.soundcloud.ui.vietnameseLanguagePatch
import app.zaxor.patches.soundcloud.ui.wholeCoverPlayerPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SoundCloudExtensionSyncTest {

    private val allPatches = listOf(
        soundCloudSettingsMenuPatch,
        softwareEqualizerPatch,
        playbackSpeedPitchPatch,
        sleepTimerPatch,
        smoothCrossfadePatch,
        playAlongWithOtherAppsPatch,
        autoPauseNoisyPatch,
        androidAutoHomeQueuePatch,
        streamCacheControlPatch,
        fixPlayNextOrderPatch,
        hidePopupCommentsPatch,
        fixNotificationArtworkPatch,
        fixForegroundServicePatch,
        vietnameseLanguagePatch,
        liquidGlassTabBarPatch,
        amoledDarkThemePatch,
        materialYouThemePatch,
        customWaveformColorPatch,
        wholeCoverPlayerPatch,
        customizeBottomBarPatch,
        hideFeedRepostsPatch,
        hideCastIconPatch,
        hideMessageIconPatch,
        performanceSmoothUiPatch,
        hideImportBannerPatch,
        widgetHeartTintPatch,
        listeningStatsPatch,
        cleanTrackingUrlsPatch,
        disableScreenshotSharePatch,
        batteryOptimizationPatch,
        screenComfortPatch,
        customSoundCloudAppNamePatch,
        lowerMinSdkPatch,
        soundCloudGoPatch,
        removePlayServicesDialogPatch,
        autoSkipPreviewsPatch,
        abLoopPatch,
        silenceSkipperPatch,
        hideFeedPromotedPatch,
        shakeControlsPatch,
        disableTelemetryPatch,
        disableConsentPopupPatch,
        removePhonePermissionPatch,
        blockInAppPromoPopupsPatch,
        hideDuplicateRecommendationsPatch,
        syncedLyricsPatch,
        playModeNotificationPatch,
        queueSwipeActionsPatch,
        fixLikesWidgetPatch,
        legacyEdgeToEdgeFixPatch,
        changePackageNamePatch,
        stopIdleDiscoverAnimationsPatch,
        searchLikesByLyricsPatch,
        squarePlayerWidgetPatch,
        multiAccountSwitcherPatch,
        curatedThemePalettePatch,
        streamingQualityInfoPatch,
        mixResumePositionPatch,
        outputDeviceAudioProfilePatch,
        playerQuickDockPatch,
        artworkDoubleTapSeekPatch,
        soundCloudAppLockPatch,
        earHealthGuardPatch,
        hdCoverArtSaverPatch,
        doubleBackExitPatch,
        volumeKeyTrackSkipPatch,
        artistTrackBlocklistPatch,
        trackBookmarksPatch,
        trashBinPatch,
        displayStudioPatch,
        crashLogDiagnosticsPatch,
        focusPomodoroTimerPatch,
        filterHomeSectionsPatch,
        hideUploadAndBellIconsPatch,
        // Wave V Original Non-Root Innovations (5)
        sleepTimerFadeoutPatch,
        meteredArtworkGuardPatch,
        localQueueSnapshotPatch,
        highContrastWaveformPatch,
        btAutoResumeGuardPatch,
    )

    private val optInPatches = setOf(
        liquidGlassTabBarPatch,
        materialYouThemePatch,
        hideCastIconPatch,
        hideMessageIconPatch,
        filterHomeSectionsPatch,
        hideUploadAndBellIconsPatch,
        customSoundCloudAppNamePatch,
        lowerMinSdkPatch,
        autoSkipPreviewsPatch,
        silenceSkipperPatch,
        shakeControlsPatch,
        changePackageNamePatch,
        curatedThemePalettePatch,
        soundCloudAppLockPatch,
        earHealthGuardPatch,
        volumeKeyTrackSkipPatch,
        meteredArtworkGuardPatch,
        highContrastWaveformPatch,
        btAutoResumeGuardPatch,
    )

    @Test
    fun `every SoundCloud patch has valid metadata, category, defaults, and compatibility`() {
        val allowedCategories = setOf(
            SoundCloudConstants.CATEGORY_SETTINGS,
            SoundCloudConstants.CATEGORY_PLAYBACK,
            SoundCloudConstants.CATEGORY_INTERFACE,
            SoundCloudConstants.CATEGORY_SYSTEM,
        )
        assertEquals(79, allPatches.size, "Expected 79 SoundCloud patches (1 base + 78 features).")
        val names = allPatches.mapNotNull { it.name }
        assertEquals(79, names.toSet().size, "All SoundCloud patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            if (patch in optInPatches) {
                assertFalse(patch.default, "Opt-in patch ${patch.name} must default to OFF.")
            } else {
                assertTrue(patch.default, "Core patch ${patch.name} must default to ON.")
            }
            val compat = patch.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch ${patch.name} must declare SoundCloud compatibility.")
            assertEquals(SoundCloudConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(SoundCloudConstants.SOUNDCLOUD_SIGNATURE_SHA256) == true,
                "Patch ${patch.name} must include verified SoundCloud SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin SoundCloudFeatureId and patches stay 1-to-1 with Java SoundCloudPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/soundcloud")
        val extRoot = File(repoRoot, "extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud")

        val featureJava = File(extRoot, "SoundCloudPatchFeature.java").readText()
        val patchSources = patchesRoot.walkTopDown()
            .filter {
                it.isFile &&
                    it.extension == "kt" &&
                    !it.relativeTo(patchesRoot).path.startsWith("shared${File.separator}")
            }
            .map { it.name to it.readText() }
            .toList()
        assertEquals(79, patchSources.size, "Expected 79 Kotlin SoundCloud patch files.")

        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*(?:"([^"]+)"|null),\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(78, javaFeatureIds.size, "Expected 78 enum entries in SoundCloudPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            SoundCloudFeatureId.SOFTWARE_EQUALIZER,
            SoundCloudFeatureId.PLAYBACK_SPEED_PITCH,
            SoundCloudFeatureId.SLEEP_TIMER,
            SoundCloudFeatureId.SMOOTH_CROSSFADE,
            SoundCloudFeatureId.PLAY_ALONG_WITH_OTHER_APPS,
            SoundCloudFeatureId.AUTO_PAUSE_NOISY,
            SoundCloudFeatureId.ANDROID_AUTO_HOME_QUEUE,
            SoundCloudFeatureId.STREAM_CACHE_CONTROL,
            SoundCloudFeatureId.FIX_PLAY_NEXT_ORDER,
            SoundCloudFeatureId.HIDE_POPUP_COMMENTS,
            SoundCloudFeatureId.FIX_NOTIFICATION_ARTWORK,
            SoundCloudFeatureId.FIX_FOREGROUND_SERVICE,
            SoundCloudFeatureId.VIETNAMESE_LANGUAGE,
            SoundCloudFeatureId.LIQUID_GLASS_TAB_BAR,
            SoundCloudFeatureId.AMOLED_DARK_THEME,
            SoundCloudFeatureId.MATERIAL_YOU_THEME,
            SoundCloudFeatureId.CUSTOM_WAVEFORM_COLOR,
            SoundCloudFeatureId.WHOLE_COVER_PLAYER,
            SoundCloudFeatureId.CUSTOMIZE_BOTTOM_BAR,
            SoundCloudFeatureId.HIDE_FEED_REPOSTS,
            SoundCloudFeatureId.HIDE_CAST_ICON,
            SoundCloudFeatureId.HIDE_MESSAGE_ICON,
            SoundCloudFeatureId.PERFORMANCE_SMOOTH_UI,
            SoundCloudFeatureId.HIDE_IMPORT_BANNER,
            SoundCloudFeatureId.WIDGET_HEART_TINT,
            SoundCloudFeatureId.LISTENING_STATS,
            SoundCloudFeatureId.CLEAN_TRACKING_URLS,
            SoundCloudFeatureId.DISABLE_SCREENSHOT_SHARE,
            SoundCloudFeatureId.BATTERY_OPTIMIZATION,
            SoundCloudFeatureId.SCREEN_COMFORT,
            SoundCloudFeatureId.CUSTOM_APP_NAME,
            SoundCloudFeatureId.LOWER_MIN_SDK,
            SoundCloudFeatureId.SOUNDCLOUD_GO,
            SoundCloudFeatureId.REMOVE_PLAY_SERVICES_DIALOG,
            SoundCloudFeatureId.AUTO_SKIP_PREVIEWS,
            SoundCloudFeatureId.AB_LOOP,
            SoundCloudFeatureId.SILENCE_SKIPPER,
            SoundCloudFeatureId.HIDE_FEED_PROMOTED,
            SoundCloudFeatureId.SHAKE_CONTROLS,
            SoundCloudFeatureId.DISABLE_TELEMETRY,
            SoundCloudFeatureId.DISABLE_CONSENT_POPUP,
            SoundCloudFeatureId.REMOVE_PHONE_PERMISSION,
            SoundCloudFeatureId.BLOCK_IN_APP_PROMOS,
            SoundCloudFeatureId.HIDE_DUPLICATE_RECOMMENDATIONS,
            SoundCloudFeatureId.SYNCED_LYRICS,
            SoundCloudFeatureId.PLAY_MODE_NOTIFICATION,
            SoundCloudFeatureId.QUEUE_SWIPE_ACTIONS,
            SoundCloudFeatureId.FIX_LIKES_WIDGET,
            SoundCloudFeatureId.LEGACY_EDGE_TO_EDGE_FIX,
            SoundCloudFeatureId.CHANGE_PACKAGE_NAME,
            SoundCloudFeatureId.STOP_IDLE_DISCOVER_ANIMATIONS,
            SoundCloudFeatureId.SEARCH_LIKES_BY_LYRICS,
            SoundCloudFeatureId.SQUARE_PLAYER_WIDGET,
            SoundCloudFeatureId.MULTI_ACCOUNT_SWITCHER,
            SoundCloudFeatureId.CURATED_THEME_PALETTE,
            SoundCloudFeatureId.STREAMING_QUALITY_INFO,
            SoundCloudFeatureId.MIX_RESUME_POSITION,
            SoundCloudFeatureId.OUTPUT_DEVICE_AUDIO_PROFILE,
            SoundCloudFeatureId.PLAYER_QUICK_DOCK,
            SoundCloudFeatureId.ARTWORK_DOUBLE_TAP_SEEK,
            SoundCloudFeatureId.APP_LOCK,
            SoundCloudFeatureId.EAR_HEALTH_GUARD,
            SoundCloudFeatureId.HD_COVER_ART_SAVER,
            SoundCloudFeatureId.DOUBLE_BACK_EXIT,
            SoundCloudFeatureId.VOLUME_KEY_TRACK_SKIP,
            SoundCloudFeatureId.ARTIST_TRACK_BLOCKLIST,
            SoundCloudFeatureId.TRACK_BOOKMARKS,
            SoundCloudFeatureId.TRASH_BIN,
            SoundCloudFeatureId.DISPLAY_STUDIO,
            SoundCloudFeatureId.CRASH_LOG_DIAGNOSTICS,
            SoundCloudFeatureId.FOCUS_POMODORO_TIMER,
            SoundCloudFeatureId.FILTER_HOME_SECTIONS,
            SoundCloudFeatureId.HIDE_UPLOAD_AND_BELL_ICONS,
            SoundCloudFeatureId.SC_SLEEP_TIMER_FADEOUT,
            SoundCloudFeatureId.SC_METERED_ARTWORK_GUARD,
            SoundCloudFeatureId.SC_LOCAL_QUEUE_SNAPSHOT,
            SoundCloudFeatureId.SC_HIGH_CONTRAST_WAVEFORM,
            SoundCloudFeatureId.SC_BT_AUTO_RESUME_GUARD,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin SoundCloudFeatureId must match Java enum 1:1.")

        val combinedKotlin = patchSources.joinToString("\n") { it.second }
        val markRegex = Regex("""markSoundCloudFeatureApplied\(SoundCloudFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(78, markedConsts.size, "All 78 feature patches must call markSoundCloudFeatureApplied(...).")
    }

    @Test
    fun `SoundCloud extension is strictly non-root and contains zero DRM, payment, or security bypasses`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/soundcloud/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/soundcloud")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "CertificatePinner",
            "HostnameVerifier",
            "co.datadome.sdk",
            "ShortLivedLicenseRepository",
            "DeviceManagement",
            "ExternalDownloadMenuItem",
            "bypass_ssl_pinning",
        )

        val allSourceFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList() +
            patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(allSourceFiles.size >= 85, "Expected >= 85 SoundCloud Java + Kotlin source files.")

        for (file in allSourceFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/bypass/DRM token '$token' detected in ${file.name}",
                )
            }
        }
    }

    @Test
    fun `every DEX bridge method called by Kotlin patches exists in SoundCloud Java extension`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud")

        val expectedBridges = mapOf(
            "SoundCloudRuntime.java" to listOf(
                "onApplicationCreate(Application",
                "onActivityCreate(Activity",
                "addSettingsEntry(Composer",
                "openSleepTimer()",
                "shouldShowSleepTimerItem()",
                "isFeatureActive(String",
                "filterImportBannerState(Object",
                "showPopupComments(boolean",
                "shouldShareScreenshot()",
                "allowScreenshotCallback(Object",
                "applyAmoledBottomBar(View",
                "inboxPollSeconds(long",
                "keepWifiAwake(boolean",
                "imageProviderPackage(String",
                "interceptClipboard(ClipboardManager",
                "cleanShareIntent(Intent",
                "shouldSuppressPlayServicesDialog()",
                "shouldUseRealConsent(boolean",
                "shouldBlockFirstBackPress(Activity",
                "shouldConsumeBackExit(Activity",
                "onDispatchKeyEvent(Activity",
                "filterUploadAndBellMenuVisible(boolean",
                "setUploadOrBellMenuVisible(android.view.MenuItem",
                "filterHomeSections(java.util.List",
            ),
            "SoundCloudSettings.java" to listOf("markApplied(String", "applyPatchDefault(String"),
            "SoundCloudTelemetry.java" to listOf("shouldTrackEvent(Object", "shouldTrackTelemetry()"),
            "SoundCloudAccountSwitch.java" to listOf(
                "addAccountExplicitly(AccountManager",
                "wasAdded(Object",
                "subscribePurge(Object",
                "showAccountSwitcherDialog(Activity",
            ),
            "SoundCloudGo.java" to listOf(
                "transformFeatures(List",
                "transformUserConsumerPlan(Object",
                "resolveConsumerPlan(Object",
                "resolveTier(Object",
                "resolvePlanTierString(String",
                "resolvePlanCode(String",
                "resolvePlanTitle(String",
                "filterFeatureEnabled(String",
                "isHqAudioEnabled(boolean",
                "isOfflineSyncEnabled(boolean",
                "filterFeatureOverride(String",
                "shouldShowUpsell(boolean",
                "shouldHideUpsells()",
                "shouldRequestAds(boolean",
                "shouldBlockInAppPromos()",
                "filterInlineUpsellBanner(boolean",
                "filterDisplayPlacementEnabled(boolean",
                "isAdsBlocked()",
                "trackWithoutAds(Object",
                "filterAdPlacementConfig(Object",
                "filterDisplayAdVariant(Object",
                "filterUpsellType(Object",
                "shouldBlockAppRestart()",
            ),
            "audio/SoundCloudAudioStudio.java" to listOf("withProcessor(AudioProcessor[]"),
            "audio/SoundCloudPlaybackSpeed.java" to listOf("onPlay(Object", "onProgress(long", "skipToPrevious()"),
            "audio/SoundCloudMixAudio.java" to listOf("skipAudioFocus(Object"),
            "audio/SoundCloudStreamCache.java" to listOf(
                "hasCustomSize()",
                "customSize()",
                "safeExternalFilesDir(Context",
                "safeExternalFilesDirs(Context",
                "beforeOpen(File",
            ),
            "audio/SoundCloudPlayNext.java" to listOf("insert(Object"),
            "audio/SoundCloudForegroundGuard.java" to listOf("isActuallyInForeground(Object"),
            "audio/SoundCloudListeningStats.java" to listOf("onPlayerState(boolean", "updateActiveTrackMetadata(String"),
            "audio/SoundCloudLyrics.java" to listOf(
                "onMediaMetadata(Object",
                "onProgress(long",
                "showLyricsDialog(Activity",
                "onBindPlayerPage(Object",
                "widenLikesSql(String",
                "setCurrentTrackUrn(String",
            ),
            "audio/SoundCloudPlayMode.java" to listOf(
                "setQueueManager(Object",
                "shouldDeferNotification(Object",
                "onNotificationStart()",
                "onNotificationStop()",
                "rememberMediaService(Object",
                "setPlaybackState(Object",
                "onCustomAction(String",
                "cyclePlayMode()",
                "playNextTrackUrn(Object",
            ),
            "audio/SoundCloudQueueSwipe.java" to listOf("onBind(Object"),
            "glass/LiquidGlassTabBar.java" to listOf("attach(View"),
            "ui/VietnameseLabels.java" to listOf("translate(String", "translateChoice(String", "translateSystemPlaylist(String"),
            "ui/SoundCloudNavTabs.java" to listOf("arrangeTabs(List", "rememberSelection(View", "hideButtonsAndApplyStartTab(View"),
            "ui/SoundCloudWholeCover.java" to listOf("skipSlide(View", "onArtworkSized(View"),
            "ui/SoundCloudSmoothUi.java" to listOf("atTopOnly(", "onSheetState(", "skipSlide(", "roundArtwork(", "squareArtwork(", "artworkCreated("),
            "ui/SoundCloudStreamReposts.java" to listOf("hideReposts(Object", "hideFollowingReposts(List"),
            "ui/SoundCloudDuplicateFilter.java" to listOf("filterSections(List", "filterHomeViews(ArrayList", "filterSectionEntities(List"),
            "ui/SoundCloudLikesWidgetFix.java" to listOf("safeDecodeFile(String", "shouldSkipLegacyEdgeToEdge(Window"),
            "ui/SoundCloudSquareWidget.java" to listOf("onPlayerWidget(Object", "onMetadataUpdate(String", "onPlayingStateChanged(boolean"),
            "ui/SoundCloudStreamingQualityInfo.java" to listOf("attach(Object", "buildInfoText()"),
            "ui/SoundCloudPlayerExtras.java" to listOf("onBindPlayerPage(Object", "showQuickStudioSheet()"),
            "ui/SoundCloudWaveformColor.java" to listOf("recolour(View"),
            "ui/SoundCloudWidgetHeart.java" to listOf("begin(Object", "tint(RemoteViews"),
            "audio/SoundCloudMixResume.java" to listOf("onNewTrack(String", "onProgress(String", "listSavedMixes()"),
            "audio/SoundCloudBookmarks.java" to listOf("add(String", "listForTrack(String", "remove(long"),
            "audio/SoundCloudTrashBin.java" to listOf("onPlay(String", "blockTrack(String", "blockArtist(String"),
            "audio/SoundCloudDeviceAudioProfile.java" to listOf("register(Context", "classifyRoute(boolean", "isPersonalHeadphoneRoute(Context"),
            "audio/SoundCloudEarHealthGuard.java" to listOf("onPlaybackStateChanged(boolean", "onProgressTick()", "recordExposureTick(boolean"),
            "audio/SoundCloudVolumeKeySkip.java" to listOf("onDispatchKeyEvent(Activity", "cancelPending()"),
            "audio/SoundCloudTrackBlocklist.java" to listOf("onTrackStarted(String", "onTrackMetadata(String", "evaluateAutoSkipAt(String"),
            "ui/SoundCloudCoverArtStudio.java" to listOf("onMetadataUpdate(String", "isAllowedCoverArtUrl(String", "upgradeToHdUrl(String"),
            "ui/SoundCloudDoubleBackExit.java" to listOf("consumeBackPress(Activity", "shouldBlockAt(long"),
            "SoundCloudAppLock.java" to listOf("onActivityResumed(Activity", "onAppBackgrounded()"),
            "SoundCloudWaveVController.java" to listOf(
                "computeCosineFadeGain(long",
                "rewriteArtworkUrlForNetwork(String",
                "exportQueueSnapshotJson(List",
                "resolvePlayedWaveformColor(int",
                "shouldSuppressAutoResumePlay(long",
            ),
            "auto/HomeSections.java" to listOf("setServiceProvider(Object", "load(Object"),
            "auto/QueueExport.java" to listOf("attach(Object", "detach(Object", "stateChanged(Object", "select(Object"),
        )

        for ((relPath, sigs) in expectedBridges) {
            val file = File(extRoot, relPath)
            assertTrue(file.isFile, "Missing extension file: $relPath")
            val text = file.readText()
            for (sig in sigs) {
                assertTrue(text.contains(sig), "Missing DEX bridge signature '$sig' in $relPath")
            }
        }
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/soundcloud").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }

    @Test
    fun `all feature ID string literals checked in SoundCloud extension match canonical feature IDs`() {
        val repoRoot = locateRepoRoot() ?: return
        val extSrc = File(repoRoot, "extensions/soundcloud/src/main/java")
        assertTrue(extSrc.isDirectory)
        val validIds = SoundCloudFeatureId::class.java.declaredFields
            .filter { java.lang.reflect.Modifier.isStatic(it.modifiers) && it.type == String::class.java }
            .mapNotNull { it.get(null) as? String }
            .toSet()
        val callRe = Regex("""is(?:Any)?(?:Applied|Active)\s*\(([^)]*)\)""")
        val strRe = Regex(""""([a-z0-9_]+)"""")
        val bad = mutableListOf<String>()
        extSrc.walkTopDown().filter { it.isFile && it.extension == "java" }.forEach { f ->
            val txt = f.readText()
            callRe.findAll(txt).forEach { m ->
                strRe.findAll(m.groupValues[1]).forEach { s ->
                    val id = s.groupValues[1]
                    if (id !in validIds) {
                        bad.add("${f.name}: unknown feature id '$id'")
                    }
                }
            }
        }
        assertTrue(bad.isEmpty(), "Found invalid SoundCloud feature IDs:\n${bad.joinToString("\n")}")
    }
}
