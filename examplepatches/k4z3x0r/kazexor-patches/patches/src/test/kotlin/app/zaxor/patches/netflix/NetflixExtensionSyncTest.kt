// patches/src/test/kotlin/app/zaxor/patches/netflix/NetflixExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync tests for Netflix patch suite

package app.zaxor.patches.netflix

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
import app.zaxor.patches.netflix.appearance.customAppNamePatch
import app.zaxor.patches.netflix.appearance.customBrowseFontScalePatch
import app.zaxor.patches.netflix.appearance.disableHapticFeedbackPatch
import app.zaxor.patches.netflix.appearance.doubleBackExitPatch
import app.zaxor.patches.netflix.appearance.enableSplitScreenPatch
import app.zaxor.patches.netflix.appearance.grayscaleBrowseModePatch
import app.zaxor.patches.netflix.appearance.hiddenCategoriesPatch
import app.zaxor.patches.netflix.appearance.skipStartupSplashPatch
import app.zaxor.patches.netflix.appearance.storageArtworkCleanerPatch
import app.zaxor.patches.netflix.appearance.unlockCatalogLanguagesPatch
import app.zaxor.patches.netflix.appearance.watchTimeGuardPatch
import app.zaxor.patches.netflix.appearance.watchlistNotesPatch
import app.zaxor.patches.netflix.appearance.thermalPlaybackGovernorPatch
import app.zaxor.patches.netflix.playback.highContrastSubtitleBoxPatch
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
import app.zaxor.patches.netflix.privacy.networkProxyPatch
import app.zaxor.patches.netflix.privacy.sanitizeShareLinksPatch
import app.zaxor.patches.netflix.settings.netflixSettingsMenuPatch
import app.zaxor.patches.netflix.setup.bypassTamperProtectionPatch
import app.zaxor.patches.netflix.setup.disablePlayStoreUpdatesPatch
import app.zaxor.patches.netflix.shared.NetflixConstants
import app.zaxor.patches.netflix.shared.NetflixFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NetflixExtensionSyncTest {

    private val allPatches = listOf(
        bypassTamperProtectionPatch,
        netflixSettingsMenuPatch,
        autoSkipPatch,
        skipStillWatchingPatch,
        disablePauseTimeoutPatch,
        backgroundPlaybackPatch,
        enablePictureInPicturePatch,
        disableAutoplayPatch,
        respectRotationLockPatch,
        keepBrightnessPatch,
        customHoldSpeedPatch,
        customSeekStepPatch,
        keepScreenAwakePatch,
        unlockCodecsAndHdrPatch,
        offlineDownloadTweaksPatch,
        playerSwipeGesturesPatch,
        skipAdsPatch,
        hidePauseAdsPatch,
        removeNavTabsPatch,
        hideGamesRowsPatch,
        declutterHomeFeedPatch,
        hiddenCategoriesPatch,
        unlockCatalogLanguagesPatch,
        amoledDarkThemePatch,
        enableSplitScreenPatch,
        customAppNamePatch,
        blockTelemetryPatch,
        hideDeviceIdentifiersPatch,
        bypassForcedUpdatePatch,
        autoSelectProfilePatch,
        customSubtitleStylePatch,
        expandedPlaybackSpeedPatch,
        hideContentAdvisoryPatch,
        disablePostPlayShrinkPatch,
        blockUmaPopupsPatch,
        sanitizeShareLinksPatch,
        audioVolumeBoostPatch,
        hidePlayerButtonsPatch,
        defaultVideoZoomPatch,
        removeBitrateCapPatch,
        preferredLanguagePatch,
        disableHapticFeedbackPatch,
        disablePlayStoreUpdatesPatch,
        skipStartupSplashPatch,
        customControlsTimeoutPatch,
        playerOrientationPatch,
        cinemaNightFilterPatch,
        playerABLoopPatch,
        appRefreshRatePatch,
        muteFeedTrailersPatch,
        disableSmartDownloadsPatch,
        blockPromoNotificationsPatch,
        hideRatingPromptPatch,
        networkProxyPatch,
        horizontalSwipeSeekPatch,
        playerTouchLockPatch,
        watchTimeGuardPatch,
        netflixAppLockPatch,
        doubleBackExitPatch,
        earHealthGuardPatch,
        perDeviceAudioProfilesPatch,
        autoPauseNoisyPatch,
        volumeKeySeekPatch,
        sceneBookmarksPatch,
        audioChannelBalancePatch,
        watchlistNotesPatch,
        grayscaleBrowseModePatch,
        customBrowseFontScalePatch,
        storageArtworkCleanerPatch,
        // Wave V Original Non-Root Innovations (2 distinct; Night DRC, Binge Timer & Timecode Vault unified into canonical owners)
        highContrastSubtitleBoxPatch,
        thermalPlaybackGovernorPatch,
    )

    private fun resolveRepoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(5) {
            if (File(dir, "extensions/netflix").exists()) return dir
            dir = dir.parentFile ?: return dir
        }
        return File(System.getProperty("user.dir")).canonicalFile
    }

    private val optInPatches = setOf(
        customAppNamePatch,
        disablePlayStoreUpdatesPatch,
    )

    @Test
    fun `all 71 Netflix Studio & Feature patches have valid defaults and target com_netflix_mediaclient`() {
        assertEquals(71, allPatches.size)
        val names = allPatches.mapNotNull { it.name }
        assertEquals(allPatches.size, names.size)
        assertEquals(allPatches.size, names.toSet().size)
        allPatches.forEach { p ->
            assertTrue(!p.description.isNullOrBlank(), "Missing description for ${p.name}")
            if (p in optInPatches) {
                assertTrue(!p.default, "Opt-in packaging patch ${p.name} must default to OFF.")
            } else {
                assertTrue(p.default, "Live-toggleable/core Netflix patch ${p.name} must default to ON in Recommended.")
            }
            val compat = p.compatibility?.singleOrNull()
            assertEquals(NetflixConstants.PACKAGE_NAME, compat?.packageName, "${p.name} missing compatibility for Netflix")
        }
    }

    @Test
    fun `NetflixFeatureId constants match Java NetflixPatchFeature enum 1-to-1`() {
        val kotlinIds = setOf(
            NetflixFeatureId.BYPASS_TAMPER,
            NetflixFeatureId.AUTO_SKIP,
            NetflixFeatureId.SKIP_STILL_WATCHING,
            NetflixFeatureId.DISABLE_PAUSE_TIMEOUT,
            NetflixFeatureId.BACKGROUND_PLAYBACK,
            NetflixFeatureId.ENABLE_PIP,
            NetflixFeatureId.DISABLE_AUTOPLAY,
            NetflixFeatureId.RESPECT_ROTATION_LOCK,
            NetflixFeatureId.KEEP_BRIGHTNESS,
            NetflixFeatureId.CUSTOM_HOLD_SPEED,
            NetflixFeatureId.CUSTOM_SEEK_STEP,
            NetflixFeatureId.KEEP_SCREEN_AWAKE,
            NetflixFeatureId.SKIP_ADS,
            NetflixFeatureId.HIDE_PAUSE_ADS,
            NetflixFeatureId.REMOVE_NAV_TABS,
            NetflixFeatureId.HIDE_GAMES_ROWS,
            NetflixFeatureId.HIDDEN_CATEGORIES,
            NetflixFeatureId.AMOLED_DARK_THEME,
            NetflixFeatureId.ENABLE_SPLIT_SCREEN,
            NetflixFeatureId.CUSTOM_APP_NAME,
            NetflixFeatureId.BLOCK_TELEMETRY,
            NetflixFeatureId.HIDE_DEVICE_IDS,
            NetflixFeatureId.BYPASS_FORCED_UPDATE,
            NetflixFeatureId.UNLOCK_CODECS_HDR,
            NetflixFeatureId.DECLUTTER_HOME_FEED,
            NetflixFeatureId.OFFLINE_DOWNLOAD_TWEAKS,
            NetflixFeatureId.PLAYER_SWIPE_GESTURES,
            NetflixFeatureId.UNLOCK_CATALOG_LANGUAGES,
            NetflixFeatureId.AUTO_SELECT_PROFILE,
            NetflixFeatureId.CUSTOM_SUBTITLE_STYLE,
            NetflixFeatureId.PERSISTENT_PLAYBACK_SPEED,
            NetflixFeatureId.HIDE_CONTENT_ADVISORY,
            NetflixFeatureId.DISABLE_POST_PLAY_SHRINK,
            NetflixFeatureId.BLOCK_UMA_POPUPS,
            NetflixFeatureId.SANITIZE_SHARE_LINKS,
            NetflixFeatureId.AUDIO_VOLUME_BOOST,
            NetflixFeatureId.HIDE_PLAYER_BUTTONS,
            NetflixFeatureId.DEFAULT_VIDEO_ZOOM,
            NetflixFeatureId.REMOVE_BITRATE_CAP,
            NetflixFeatureId.PREFERRED_LANGUAGE,
            NetflixFeatureId.DISABLE_HAPTIC_FEEDBACK,
            NetflixFeatureId.DISABLE_PLAY_STORE_UPDATES,
            NetflixFeatureId.SKIP_STARTUP_SPLASH,
            NetflixFeatureId.CUSTOM_CONTROLS_TIMEOUT,
            NetflixFeatureId.PLAYER_ORIENTATION,
            NetflixFeatureId.CINEMA_NIGHT_FILTER,
            NetflixFeatureId.PLAYER_AB_LOOP,
            NetflixFeatureId.APP_REFRESH_RATE,
            NetflixFeatureId.MUTE_FEED_TRAILERS,
            NetflixFeatureId.DISABLE_SMART_DOWNLOADS,
            NetflixFeatureId.BLOCK_PROMO_NOTIFICATIONS,
            NetflixFeatureId.HIDE_RATING_PROMPT,
            NetflixFeatureId.NETWORK_PROXY,
            NetflixFeatureId.HORIZONTAL_SWIPE_SEEK,
            NetflixFeatureId.PLAYER_TOUCH_LOCK,
            NetflixFeatureId.WATCH_TIME_GUARD,
            NetflixFeatureId.APP_LOCK,
            NetflixFeatureId.DOUBLE_BACK_EXIT,
            NetflixFeatureId.EAR_HEALTH_GUARD,
            NetflixFeatureId.PER_DEVICE_AUDIO_PROFILES,
            NetflixFeatureId.AUTO_PAUSE_NOISY,
            NetflixFeatureId.VOLUME_KEY_SEEK,
            NetflixFeatureId.SCENE_BOOKMARKS,
            NetflixFeatureId.AUDIO_CHANNEL_BALANCE,
            NetflixFeatureId.WATCHLIST_NOTES,
            NetflixFeatureId.GRAYSCALE_BROWSE_MODE,
            NetflixFeatureId.CUSTOM_BROWSE_FONT_SCALE,
            NetflixFeatureId.STORAGE_ARTWORK_CLEANER,
            NetflixFeatureId.NF_HIGH_CONTRAST_SUBTITLE_BOX,
            NetflixFeatureId.NF_THERMAL_PLAYBACK_GOVERNOR,
            NetflixFeatureId.EXPERIMENTS_FLAG_LAB,
        )
        assertEquals(71, kotlinIds.size)

        val root = resolveRepoRoot()
        val featureFile = File(root, "extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixPatchFeature.java")
        assertTrue(featureFile.isFile, "Missing ${featureFile.absolutePath}")
        val src = featureFile.readText()
        val javaIds = Regex("""\b[A-Z0-9_]+\(\s*"([a-z0-9_]+)",""").findAll(src).map { it.groupValues[1] }.toSet()
        assertEquals(kotlinIds, javaIds, "Mismatch between NetflixFeatureId and NetflixPatchFeature.java")
    }

    @Test
    fun `required Netflix extension classes and bundled resources exist`() {
        val root = resolveRepoRoot()
        val javaDir = File(root, "extensions/netflix/src/main/java/app/zaxor/extension/netflix")
        val requiredJava = listOf(
            "NetflixI18n.java",
            "NetflixLogger.java",
            "NetflixPatchFeature.java",
            "NetflixSettings.java",
            "NetflixAutoSkipper.java",
            "NetflixRotationLock.java",
            "NetflixPlayerGestures.java",
            "NetflixAudioDsp.java",
            "NetflixDeviceAudioProfile.java",
            "NetflixSceneBookmarks.java",
            "NetflixWatchlistNotes.java",
            "NetflixWaveRStudio.java",
            "NetflixWaveVController.java",
            "NetflixProxyRouter.java",
            "NetflixAppLock.java",
            "NetflixDoubleBackExit.java",
            "NetflixEarHealthGuard.java",
            "NetflixDeviceAudioProfile.java",
            "NetflixNoisyGuard.java",
            "NetflixVolumeKeySeek.java",
            "NetflixPlayerToolbox.java",
            "NetflixLifecycleController.java",
            "NetflixRuntime.java",
            "NetflixSettingsDialog.java",
            "NetflixSettingsActivity.java",
            "NetflixGenreCatalog.java",
            "HiddenCategoriesActivity.java",
            "SurpriseMeActivity.java",
            // Wave X / Y / Z Clean-Room Studios & 2026 Feedback Killers
            "NetflixExternalSubtitles.java",
            "NetflixSubtitlePickerActivity.java",
            "NetflixCinemaHud.java",
            "NetflixMediaLookup.java",
            "NetflixAudioEqStudio.java",
            "NetflixCinemaClock.java",
            "NetflixKeyMapper.java",
            "NetflixHomeFeedGuard.java",
            "NetflixSubtitleCleaner.java",
            "NetflixSpoilerGuard.java",
            "NetflixScreenOffGuard.java",
        )
        requiredJava.forEach { file ->
            assertTrue(File(javaDir, file).isFile, "Missing $file")
        }

        val runtimeText = File(javaDir, "NetflixRuntime.java").readText()
        listOf(
            "onAttachBaseContext",
            "onApplicationCreate",
            "markApplied",
            "applyPatchDefault",
            "filterAdBreaks",
            "shouldHidePauseAds",
            "isNavTabVisible",
            "filterHomeRows",
            "shouldHideHomeRow",
            "shouldShowBillboard",
            "shouldHidePinotSection",
            "setViewBackgroundColor",
            "applyActivityAmoled",
            "shouldBlockTelemetry",
            "shouldReportRooted",
            "filterPipAdSupported",
            "shouldBypassForcedUpdate",
            "filterAndroidId",
            "filterSecureSetting",
            "shouldSpoofWifi",
            "shouldHideVpn",
            "shouldEnableAv1",
            "shouldEnableHdr10",
            "shouldEnableDolbyVision",
            "shouldEnableAv1Hdr10Plus",
            "shouldEnableMultiChannelOffline",
            "shouldDisableOfflineFeature",
            "onPlayerTouchEvent",
            "attachSettingsBanner",
            "attachSettingsActivityOverlay",
            "attachMyNetflixPill",
            "overrideCatalogLocaleMap",
            "overrideManifestLanguages",
            "captureActiveProfileFromHeaders",
            "openProfileLanguages",
            "onProfileTileClicked",
            "onProfileTileBound",
            "overrideSubtitlePref",
            "overrideSubtitleTextStyle",
            "getSpeedSliderMax",
            "onUserSelectedPlaybackSpeed",
            "applyPersistentSpeedIfNeeded",
            "shouldDisableContentAdvisory",
            "onWatchCreditsCta",
            "shouldAllowUmaAlert",
            "shouldBlockUmaDialog",
            "getSpeedSliderSteps",
            "filterAdvertisingId",
            "shouldLimitAdTracking",
            "filterLocalIp",
            "filterLocalInetAddress",
            "filterWifiNetworkId",
            "getWifiSsid",
            "filterCarrierString",
            "filterSimCarrierId",
            "filterCarrierJson",
            "isActiveNetworkMetered",
            "shouldReportMobileNetwork",
            "shouldReportWifiOrWired",
            "sanitizeShareUrl",
            "onAudioTrackBuilt",
            "refreshAudioVolumeBoost",
            "configurePlayerListFactory",
            "filterPlayerBottomBar",
            "filterPlayerTopBar",
            "onVideoViewAdded",
            "filterCellularBitrateCap",
            "shouldThrottleCellularBandwidth",
            "configureLanguageManagerPacked",
            "selectPreferredAudio",
            "selectPreferredSubtitle",
            "selectPreferredAudioFromMgr",
            "selectPreferredSubtitleFromMgr",
            "performHapticFeedback",
            "vibrateMs",
            "vibrateEffect",
            "vibrateEffectCompat",
            "overrideSubtitleBottomPadding",
            "overrideSubtitleTypeface",
            "shouldSkipStartupSplash",
            "overridePlayerControlsTimeoutMs",
            "configurePlayerSeekMethod",
            "registerActivePlayerFragment",
            "onPlaybackPositionMs",
            "shouldMuteFeedTrailers",
            "shouldDisableSmartDownloads",
            "shouldBlockPromoNotification",
            "notifyCompat",
            "notifyTaggedCompat",
            "shouldSuppressNotificationPermissionNag",
            "shouldBlockRatingPrompt",
            "shouldAllowRatingPrompt",
            "getNetworkOperatorName",
            "getSimOperatorName",
            "getRestrictBackgroundStatus",
            "hasNetworkCapability",
            "getFilteredNetworkInterfaces",
            "getWifiScanResults",
            "getAllCellInfo",
            "shouldBlockBackExit",
            "onPlayerDispatchKeyEvent",
            "shouldConsumeBackExit",
            "registerBrowseActivityClass",
            "pausePlaybackForNoisyOutput",
            "applyLivePlaybackSpeed",
            "startSleepAtEndOfEpisode",
            "startSleepAfterEpisodes",
            "consumeEndOfEpisodeSleepTimer",
            "extendSleepTimer",
            "getBluetoothBondedDevices",
            "startBluetoothDiscovery",
            "startBleScanner",
            "configureCueTextField",
            "configureEpisodeFields",
            "filterNativeSubtitleCues",
            "overrideSubtitleForegroundColor",
            "onEpisodeRowBound",
        ).forEach { methodName ->
            assertTrue(runtimeText.contains(methodName), "NetflixRuntime missing $methodName")
        }

        assertNotNullResource("/netflix/kazexor_genre_catalog.json")
        assertNotNullResource("/netflix/native/arm64-v8a/libkxguard.so")
        assertTrue(
            NetflixExtensionSyncTest::class.java.getResourceAsStream("/netflix/native/arm64-v8a/libnfkill.so") == null,
            "Legacy third-party libnfkill.so must not remain bundled",
        )

        val soBytes = NetflixExtensionSyncTest::class.java
            .getResourceAsStream("/netflix/native/arm64-v8a/libkxguard.so")!!
            .use { it.readBytes() }
        assertTrue(soBytes.size > 4096, "libkxguard.so unexpectedly small")
        assertEquals(0x7f.toByte(), soBytes[0], "ELF magic[0]")
        assertEquals('E'.code.toByte(), soBytes[1], "ELF magic[1]")
        assertEquals('L'.code.toByte(), soBytes[2], "ELF magic[2]")
        assertEquals('F'.code.toByte(), soBytes[3], "ELF magic[3]")
        assertEquals(2.toByte(), soBytes[4], "ELF64 class")
        val eMachine = (soBytes[18].toInt() and 0xff) or ((soBytes[19].toInt() and 0xff) shl 8)
        assertEquals(183, eMachine, "EM_AARCH64 required")
        val soAscii = String(soBytes, Charsets.ISO_8859_1)
        assertTrue("JNI_OnLoad" in soAscii && "kxguard_get_stats" in soAscii, "Missing KazeXorGuard exports")
        assertTrue("And64InlineHook" !in soAscii && "A64HookFunction" !in soAscii && "NFKill" !in soAscii, "Legacy hook strings must not appear in libkxguard.so")

        val catalogJson = NetflixExtensionSyncTest::class.java
            .getResourceAsStream("/netflix/kazexor_genre_catalog.json")!!
            .bufferedReader().use { it.readText() }
        assertTrue(catalogJson.contains("\"kazexor-netflix-genres-v1\""), "Catalog schema missing")
        assertTrue(Regex("\"id\":\\s*\"\\d+\"").findAll(catalogJson).count() >= 380, "Catalog should contain >=380 genres")

        val forbiddenPolicyTokens = listOf(
            "bypassSslPinningPatch",
            "allowScreenshotsPatch",
            "BYPASS_SSL_PINNING",
            "ALLOW_SCREENSHOTS",
            "filterWindowAddFlags",
            "filterWindowSetFlags",
        )
        val scanDirs = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/netflix"),
            File(root, "extensions/netflix/src/main/java"),
        )
        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbiddenPolicyTokens) {
                    assertTrue(tok !in text, "Forbidden policy token '$tok' found in ${f.name}")
                }
            }
        }
    }

    private fun assertNotNullResource(path: String) {
        val stream = NetflixExtensionSyncTest::class.java.getResourceAsStream(path)
        assertTrue(stream != null, "Missing classpath resource $path")
        stream.close()
    }
}
