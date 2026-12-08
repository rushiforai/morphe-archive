// patches/src/test/kotlin/app/zaxor/patches/spotify/SpotifyExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, version-resilience, non-root & compliance tests for Spotify X0R suite

package app.zaxor.patches.spotify

import app.zaxor.patches.spotify.playback.abLoopPatch
import app.zaxor.patches.spotify.playback.audioStudioDspPatch
import app.zaxor.patches.spotify.playback.autoPauseNoisyPatch
import app.zaxor.patches.spotify.playback.autoSkipExplicitPatch
import app.zaxor.patches.spotify.playback.autoSkipVideoPatch
import app.zaxor.patches.spotify.playback.disableSmartShuffleDefaultPatch
import app.zaxor.patches.spotify.playback.enableVocalRemovalPatch
import app.zaxor.patches.spotify.playback.focusPomodoroTimerPatch
import app.zaxor.patches.spotify.playback.keepRepeatOnePatch
import app.zaxor.patches.spotify.playback.longTrackResumeSeekPatch
import app.zaxor.patches.spotify.playback.perDeviceEqProfilesPatch
import app.zaxor.patches.spotify.playback.playAlongWithOtherAppsPatch
import app.zaxor.patches.spotify.playback.playNextQueuePatch
import app.zaxor.patches.spotify.playback.playbackSpeedZephyrPatch
import app.zaxor.patches.spotify.playback.queuePlaylistPowerToolsPatch
import app.zaxor.patches.spotify.playback.queueTimeCalculatorPatch
import app.zaxor.patches.spotify.playback.randomSongPickerPatch
import app.zaxor.patches.spotify.playback.shakeControlsPatch
import app.zaxor.patches.spotify.playback.shuffleFromCarControlsPatch
import app.zaxor.patches.spotify.playback.shufflePlusPatch
import app.zaxor.patches.spotify.playback.skipSongPartsPatch
import app.zaxor.patches.spotify.playback.sleepTimerStudioPatch
import app.zaxor.patches.spotify.playback.trashBinPatch
import app.zaxor.patches.spotify.privacy.biometricAppLockPatch
import app.zaxor.patches.spotify.privacy.confirmBeforeExitPatch
import app.zaxor.patches.spotify.privacy.disableHapticsPatch
import app.zaxor.patches.spotify.privacy.earHealthGuardPatch
import app.zaxor.patches.spotify.privacy.localListeningStatsPatch
import app.zaxor.patches.spotify.privacy.sanitizeSharingLinksPatch
import app.zaxor.patches.spotify.privacy.volumeKeyTrackSkipPatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.system.androidAutoSupportPatch
import app.zaxor.patches.spotify.system.customSpotifyAppNamePatch
import app.zaxor.patches.spotify.system.diagnoseSpotifyClientPatch
import app.zaxor.patches.spotify.system.disablePlayAutoUpdatesPatch
import app.zaxor.patches.spotify.system.fixThirdPartyWidgetsPatch
import app.zaxor.patches.spotify.system.orientationCarModePatch
import app.zaxor.patches.spotify.system.spotifyChangePackageNamePatch
import app.zaxor.patches.spotify.ui.audioOnlyModePatch
import app.zaxor.patches.spotify.ui.blockCoverImagesPatch
import app.zaxor.patches.spotify.ui.customFontStudioPatch
import app.zaxor.patches.spotify.ui.customThemePalettePatch
import app.zaxor.patches.spotify.ui.darkAmoledPlayerPatch
import app.zaxor.patches.spotify.ui.enableLyricsTranslationPatch
import app.zaxor.patches.spotify.ui.floatingSettingsPillPatch
import app.zaxor.patches.spotify.ui.hdCoverArtSaverPatch
import app.zaxor.patches.spotify.ui.hideCampfireNudgesPatch
import app.zaxor.patches.spotify.ui.hideClipsMerchMiniChatPatch
import app.zaxor.patches.spotify.ui.hideConcertsPromosPatch
import app.zaxor.patches.spotify.ui.hideCreateButtonPatch
import app.zaxor.patches.spotify.ui.hideNpvCommentsPollsPatch
import app.zaxor.patches.spotify.ui.hidePodcastsFilterPatch
import app.zaxor.patches.spotify.ui.hideVideoShelvesPatch
import app.zaxor.patches.spotify.ui.highRefreshRatePatch
import app.zaxor.patches.spotify.ui.homePullToRefreshPatch
import app.zaxor.patches.spotify.ui.lyricsStudioComfortPatch
import app.zaxor.patches.spotify.ui.nowPlayingScrollLockPatch
import app.zaxor.patches.spotify.ui.restoreHomeScrollPatch
import app.zaxor.patches.spotify.ui.screenComfortDimmerPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class SpotifyExtensionSyncTest {

    private val allPatches = listOf(
        // Base settings hub (1)
        spotifySettingsMenuPatch,
        // Playback & Audio Studio (19)
        shufflePlusPatch,
        shuffleFromCarControlsPatch,
        disableSmartShuffleDefaultPatch,
        autoSkipExplicitPatch,
        autoSkipVideoPatch,
        trashBinPatch,
        keepRepeatOnePatch,
        randomSongPickerPatch,
        sleepTimerStudioPatch,
        abLoopPatch,
        audioStudioDspPatch,
        playbackSpeedZephyrPatch,
        playAlongWithOtherAppsPatch,
        autoPauseNoisyPatch,
        shakeControlsPatch,
        enableVocalRemovalPatch,
        queuePlaylistPowerToolsPatch,
        perDeviceEqProfilesPatch,
        longTrackResumeSeekPatch,
        skipSongPartsPatch,
        queueTimeCalculatorPatch,
        playNextQueuePatch,
        focusPomodoroTimerPatch,
        // Interface & Themes (21)
        restoreHomeScrollPatch,
        homePullToRefreshPatch,
        nowPlayingScrollLockPatch,
        customThemePalettePatch,
        darkAmoledPlayerPatch,
        customFontStudioPatch,
        highRefreshRatePatch,
        hidePodcastsFilterPatch,
        hideVideoShelvesPatch,
        audioOnlyModePatch,
        blockCoverImagesPatch,
        screenComfortDimmerPatch,
        floatingSettingsPillPatch,
        hideCreateButtonPatch,
        lyricsStudioComfortPatch,
        hideConcertsPromosPatch,
        enableLyricsTranslationPatch,
        hideCampfireNudgesPatch,
        hideNpvCommentsPollsPatch,
        hideClipsMerchMiniChatPatch,
        hdCoverArtSaverPatch,
        // Privacy & Input (7)
        sanitizeSharingLinksPatch,
        localListeningStatsPatch,
        biometricAppLockPatch,
        confirmBeforeExitPatch,
        disableHapticsPatch,
        volumeKeyTrackSkipPatch,
        earHealthGuardPatch,
        // Car, Widgets & System (6)
        fixThirdPartyWidgetsPatch,
        androidAutoSupportPatch,
        orientationCarModePatch,
        customSpotifyAppNamePatch,
        spotifyChangePackageNamePatch,
        disablePlayAutoUpdatesPatch,
        diagnoseSpotifyClientPatch,
    )

    private val optInPatches = setOf(
        shuffleFromCarControlsPatch,
        autoSkipExplicitPatch,
        autoSkipVideoPatch,
        playAlongWithOtherAppsPatch,
        shakeControlsPatch,
        enableVocalRemovalPatch,
        customThemePalettePatch,
        customFontStudioPatch,
        hidePodcastsFilterPatch,
        hideVideoShelvesPatch,
        audioOnlyModePatch,
        blockCoverImagesPatch,
        hideCreateButtonPatch,
        hideConcertsPromosPatch,
        hideCampfireNudgesPatch,
        hideNpvCommentsPollsPatch,
        hideClipsMerchMiniChatPatch,
        biometricAppLockPatch,
        disableHapticsPatch,
        volumeKeyTrackSkipPatch,
        earHealthGuardPatch,
        androidAutoSupportPatch,
        orientationCarModePatch,
        customSpotifyAppNamePatch,
        spotifyChangePackageNamePatch,
        disablePlayAutoUpdatesPatch,
        diagnoseSpotifyClientPatch,
    )

    @Test
    fun `every Spotify patch has valid metadata, category, defaults, and verified signature`() {
        val allowedCategories = setOf(
            SpotifyConstants.CATEGORY_SETTINGS,
            SpotifyConstants.CATEGORY_PLAYBACK,
            SpotifyConstants.CATEGORY_INTERFACE,
            SpotifyConstants.CATEGORY_PRIVACY,
            SpotifyConstants.CATEGORY_SYSTEM,
        )
        assertEquals(59, allPatches.size, "Expected 59 Spotify patches (1 base + 58 features).")
        val names = allPatches.mapNotNull { it.name }
        assertEquals(59, names.toSet().size, "All Spotify patch names must be unique.")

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
            assertNotNull(compat, "Patch ${patch.name} must declare Spotify compatibility.")
            assertEquals(SpotifyConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(SpotifyConstants.SPOTIFY_SIGNATURE_SHA256) == true,
                "Patch ${patch.name} must include verified official Spotify AB SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin SpotifyFeatureId and patches stay 1-to-1 with Java SpotifyPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/spotify")
        val extRoot = File(repoRoot, "extensions/spotify/src/main/java/app/zaxor/extension/spotify")

        val featureJava = File(extRoot, "SpotifyPatchFeature.java").readText()
        val patchSources = patchesRoot.walkTopDown()
            .filter {
                it.isFile &&
                    it.extension == "kt" &&
                    !it.relativeTo(patchesRoot).path.startsWith("shared${File.separator}")
            }
            .map { it.name to it.readText() }
            .toList()
        assertEquals(59, patchSources.size, "Expected 59 Kotlin Spotify patch files.")

        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(58, javaFeatureIds.size, "Expected 58 enum entries in SpotifyPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            SpotifyFeatureId.SHUFFLE_PLUS,
            SpotifyFeatureId.SHUFFLE_FROM_CAR_CONTROLS,
            SpotifyFeatureId.DISABLE_SMART_SHUFFLE_DEFAULT,
            SpotifyFeatureId.AUTO_SKIP_EXPLICIT,
            SpotifyFeatureId.AUTO_SKIP_VIDEO,
            SpotifyFeatureId.TRASH_BIN,
            SpotifyFeatureId.KEEP_REPEAT_ONE,
            SpotifyFeatureId.RANDOM_SONG_PICKER,
            SpotifyFeatureId.SLEEP_TIMER_STUDIO,
            SpotifyFeatureId.AB_LOOP,
            SpotifyFeatureId.AUDIO_STUDIO_DSP,
            SpotifyFeatureId.PLAYBACK_SPEED_ZEPHYR,
            SpotifyFeatureId.PLAY_ALONG_WITH_OTHER_APPS,
            SpotifyFeatureId.AUTO_PAUSE_NOISY,
            SpotifyFeatureId.SHAKE_CONTROLS,
            SpotifyFeatureId.ENABLE_VOCAL_REMOVAL,
            SpotifyFeatureId.QUEUE_PLAYLIST_POWER_TOOLS,
            SpotifyFeatureId.PER_DEVICE_EQ_PROFILES,
            SpotifyFeatureId.LONG_TRACK_RESUME_SEEK,
            SpotifyFeatureId.SKIP_SONG_PARTS,
            SpotifyFeatureId.QUEUE_TIME_CALCULATOR,
            SpotifyFeatureId.PLAY_NEXT_QUEUE,
            SpotifyFeatureId.FOCUS_POMODORO_TIMER,
            SpotifyFeatureId.RESTORE_HOME_SCROLL,
            SpotifyFeatureId.HOME_PULL_TO_REFRESH,
            SpotifyFeatureId.NOW_PLAYING_SCROLL_LOCK,
            SpotifyFeatureId.CUSTOM_THEME_PALETTE,
            SpotifyFeatureId.DARK_AMOLED_PLAYER,
            SpotifyFeatureId.CUSTOM_FONT_STUDIO,
            SpotifyFeatureId.HIGH_REFRESH_RATE,
            SpotifyFeatureId.HIDE_PODCASTS_FILTER,
            SpotifyFeatureId.HIDE_VIDEO_SHELVES,
            SpotifyFeatureId.AUDIO_ONLY_MODE,
            SpotifyFeatureId.BLOCK_COVER_IMAGES,
            SpotifyFeatureId.SCREEN_COMFORT_DIMMER,
            SpotifyFeatureId.FLOATING_SETTINGS_PILL,
            SpotifyFeatureId.HIDE_CREATE_BUTTON,
            SpotifyFeatureId.LYRICS_STUDIO_COMFORT,
            SpotifyFeatureId.HIDE_CONCERTS_PROMOS,
            SpotifyFeatureId.ENABLE_LYRICS_TRANSLATION,
            SpotifyFeatureId.HIDE_CAMPFIRE_NUDGES,
            SpotifyFeatureId.HIDE_NPV_COMMENTS_POLLS,
            SpotifyFeatureId.HIDE_CLIPS_MERCH_MINICHAT,
            SpotifyFeatureId.HD_COVER_ART_SAVER,
            SpotifyFeatureId.SANITIZE_SHARING_LINKS,
            SpotifyFeatureId.LOCAL_LISTENING_STATS,
            SpotifyFeatureId.BIOMETRIC_APP_LOCK,
            SpotifyFeatureId.CONFIRM_BEFORE_EXIT,
            SpotifyFeatureId.DISABLE_HAPTICS,
            SpotifyFeatureId.VOLUME_KEY_TRACK_SKIP,
            SpotifyFeatureId.EAR_HEALTH_GUARD,
            SpotifyFeatureId.FIX_THIRD_PARTY_WIDGETS,
            SpotifyFeatureId.ANDROID_AUTO_SUPPORT,
            SpotifyFeatureId.ORIENTATION_CAR_MODE,
            SpotifyFeatureId.CUSTOM_APP_NAME,
            SpotifyFeatureId.CHANGE_PACKAGE_NAME,
            SpotifyFeatureId.DISABLE_PLAY_AUTO_UPDATES,
            SpotifyFeatureId.DIAGNOSE_CLIENT,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin SpotifyFeatureId must match Java enum 1:1.")

        val combinedKotlin = patchSources.joinToString("\n") { it.second }
        val markRegex = Regex("""markSpotifyFeatureApplied\(SpotifyFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(58, markedConsts.size, "All 58 feature patches must call markSpotifyFeatureApplied(...).")
    }

    @Test
    fun `Spotify suite is strictly non-root, zero obfuscated Lp anchors, and contains zero DRM, piracy, ad-bypass, or security bypasses`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/spotify/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/spotify")

        val forbiddenTokens = listOf(
            // Root & shell execution
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            // Premium entitlement spoofing / paywall bypass
            "ProductStateProto",
            "AccountAttributes",
            "disallowTogglingShuffleReasons",
            "disallowPeekingNextReasons",
            "RemoveShuffleRestriction",
            "AndroidAutoUpNext",
            // Ad-tier bypasses
            "MuteAudioAds",
            "DisableAdBreaks",
            "HidePlayerAds",
            "HideAdViews",
            "HideAdSections",
            "BlockPopupAds",
            "HidePremiumTab",
            "PlayerAdCards",
            // Audio capture / DRM circumvention
            "allowAudioPlaybackCapture",
            "ALLOW_CAPTURE_BY_NONE",
            // Security / integrity / SSL / opaque native shims
            "CertificatePinner",
            "HostnameVerifier",
            "libpmshim",
            "RootBypass",
            "SignatureSpoof",
            "EmulatorBypass",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 22, "Expected >= 22 Spotify Java extension files.")
        assertEquals(61, ktFiles.size, "Expected 61 Spotify Kotlin files (2 shared + 59 patches).")

        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/DRM/piracy/ad-bypass/security-bypass token '$token' detected in ${file.name}",
                )
            }
        }

        for (file in ktFiles) {
            val content = file.readText()
            assertFalse(
                content.contains("\"android:exported\" to \"true\""),
                "Spotify patches must not inject exported=\"true\" components (${file.name}).",
            )
        }

        val obfuscatedDescRegex = Regex("""L[a-z]{1,2}/[a-zA-Z0-9_$]+;""")
        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            assertFalse(
                obfuscatedDescRegex.containsMatchIn(content),
                "Hardcoded obfuscated descriptor found in ${file.name}; use structural bytecode anchors instead.",
            )
        }
    }

    @Test
    fun `every DEX bridge method called by Kotlin patches exists in Spotify Java extension`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/spotify/src/main/java/app/zaxor/extension/spotify")

        val expectedBridges = mapOf(
            "SpotifySettings.java" to listOf(
                "markApplied(String",
                "applyPatchDefault(String",
            ),
            "SpotifyRuntime.java" to listOf(
                "onApplicationCreate(Application",
                "onActivityCreate(Activity",
                "shouldAllowHaptics()",
                "performHapticFeedback(View",
                "shouldBlockFirstBackPress(Activity",
                "onDispatchKeyEvent(Activity",
                "shouldAllowSmartShuffleDefault(boolean",
                "shouldEnableHomePullToRefresh(boolean",
                "shouldEnableZephyrSpeed(boolean",
                "setRequestedOrientation(Activity",
                "shouldAllowCanvasVideo(boolean",
                "shouldShowCreateButton(boolean",
                "wrapCreateButtonFlow(Object",
                "shouldEnableLyricsTrackSwipe(boolean",
                "shouldShowConcertsPromos(boolean",
                "shouldEnableLyricsTranslation(boolean",
                "shouldEnableVocalRemoval(boolean",
                "shouldEnableQueuePowerTools(boolean",
                "shouldShowCampfireOrNudge(boolean",
                "shouldShowNpvCommentsOrPolls(boolean",
                "shouldShowClipsMerchOrMiniChat(boolean",
                "shouldAllowThirdPartyWidgets(boolean",
                "overrideBindWidgetPermissionResult(int",
                "getSpoofedVersionCode(PackageInfo",
                "getSpoofedLongVersionCode(PackageInfo",
                "isAndroidAutoSupportActive()",
                "isAllowedCarCaller(String",
            ),
            "playback/SpotifyPlayerBridge.java" to listOf(
                "onCosmos(Object",
                "onShutdown(Object",
            ),
            "playback/SpotifyShufflePlus.java" to listOf(
                "onShuffleButton(View",
                "onShuffleCommand(boolean",
            ),
            "playback/SpotifyPlaybackExtras.java" to listOf(
                "shouldKeepPlayingOnFocusLoss(int",
            ),
            "playback/SpotifyAudioStudio.java" to listOf(
                "onAudioSessionId(int",
            ),
            "ui/SpotifyUrlCleaner.java" to listOf(
                "onShareUrl(String",
                "newPlainText(CharSequence",
                "putExtra(android.content.Intent",
            ),
            "ui/SpotifyFontManager.java" to listOf(
                "onFontResourceId(Resources",
                "onFontName(String",
                "onFontFile(File",
                "buildCustomFallback(Object",
                "buildTypeface(Typeface.Builder",
                "createFromFile(File",
                "createFromFile(String",
                "createFromAsset(AssetManager",
                "getFont(Resources",
            ),
            "ui/SpotifyHomeListBridge.java" to listOf(
                "childPosition(View",
                "scrollToPositionWithOffset(View",
            ),
            "ui/SpotifyHomeScrollRestore.java" to listOf(
                "carouselStates()",
                "shouldForceCacheRestore()",
                "onRestore(final View list, int",
                "onRestoreHelper(Object helper",
                "onRowIds(Object helper",
                "onSaveHelper(Object helper",
                "onEmission(",
                "onSave(",
                "onListTouch(",
            ),
            "ui/SpotifyNowPlayingScrollLock.java" to listOf(
                "targetClassName()",
                "onScrollViewAttached(View",
                "shouldBlock(View",
                "refresh()",
            ),
            "ui/SpotifyMediaFilter.java" to listOf(
                "decodeStream(InputStream",
                "decodeByteArray(byte[]",
                "decodeFile(String",
                "decodeFileDescriptor(FileDescriptor",
                "decodeBitmap(ImageDecoder.Source",
                "decodeDrawable(ImageDecoder.Source",
                "createFromStream(InputStream",
                "createFromPath(String",
                "getCodecInfos(MediaCodecList",
                "findDecoderForFormat(MediaCodecList",
                "createDecoderByType(String",
                "createByCodecName(String",
            ),
            "ui/SpotifyPlayerTheme.java" to listOf(
                "transformPlayerColor(int",
                "transformMiniPlayerColor(int",
                "filterHomeSections(java.util.List",
            ),
        )

        for ((relPath, sigs) in expectedBridges) {
            val file = File(extRoot, relPath)
            assertTrue(file.isFile, "Missing Spotify extension file: $relPath")
            val text = file.readText()
            for (sig in sigs) {
                assertTrue(text.contains(sig), "Missing DEX bridge signature '$sig' in $relPath")
            }
        }

        // Also auto-verify every literal ->methodName( bridge call across all Kotlin patch sources.
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/spotify")
        val allJavaText = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }
            .joinToString("\n") { it.readText() }
        val bridgeCallRegex = Regex("""\$[A-Z0-9_]+_CLASS->([a-zA-Z0-9_]+)\(""")
        for (kt in patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            for (m in bridgeCallRegex.findAll(kt.readText())) {
                val methodName = m.groupValues[1]
                assertTrue(
                    allJavaText.contains("$methodName("),
                    "Kotlin bridge call '${m.value}' in ${kt.name} has no matching Java method '$methodName('",
                )
            }
        }
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/spotify").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
