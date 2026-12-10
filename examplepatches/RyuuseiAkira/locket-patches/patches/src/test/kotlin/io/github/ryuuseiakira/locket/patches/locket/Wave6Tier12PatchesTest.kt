// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/Wave6Tier12PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle HBC v96 verification for Tier 1 & Tier 2 patches

package io.github.ryuuseiakira.locket.patches.locket

import io.github.ryuuseiakira.locket.patches.locket.camera.cameraExposureAndFocusPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.captionOverlaysAndCopyPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.musicCaptionSpooferPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.videoToolkitPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.zoomTapStopsPatch
import io.github.ryuuseiakira.locket.patches.locket.history.historySpeedBoostPatch
import io.github.ryuuseiakira.locket.patches.locket.misc.showEmailLoginPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.privacyExifScrubberPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.usernameLookupBypassPatch
import io.github.ryuuseiakira.locket.patches.locket.updates.disablePlayStoreUpdatesPatch
import io.github.ryuuseiakira.locket.patches.locket.widget.quickSettingsTileAndShortcutsPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Wave6Tier12PatchesTest {

    @Test
    fun `Wave 6 Tier 1 and Tier 2 patches declare expected metadata, categories, defaults, and options`() {
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, usernameLookupBypassPatch.category)
        assertTrue(usernameLookupBypassPatch.default)

        assertEquals(Constants.CATEGORY_WIDGETS_SYSTEM, showEmailLoginPatch.category)
        assertTrue(showEmailLoginPatch.default)

        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, zoomTapStopsPatch.category)
        assertTrue(zoomTapStopsPatch.default)
        assertEquals(true, zoomTapStopsPatch.options["alwaysShowZoomButton"]?.default)

        assertEquals(Constants.CATEGORY_FEED_PRIVACY, privacyExifScrubberPatch.category)
        assertTrue(privacyExifScrubberPatch.default)
        assertEquals(setOf("stripCameraModel"), privacyExifScrubberPatch.options.keys)

        assertEquals(Constants.CATEGORY_WIDGETS_SYSTEM, disablePlayStoreUpdatesPatch.category)
        assertFalse(disablePlayStoreUpdatesPatch.default, "Disable Play Store auto-updates must be opt-in.")

        assertEquals(Constants.CATEGORY_CAPTIONS, musicCaptionSpooferPatch.category)
        assertTrue(musicCaptionSpooferPatch.default)
        assertEquals(setOf("autoSyncLiveMusic", "musicSpoofProvider"), musicCaptionSpooferPatch.options.keys)

        assertEquals(Constants.CATEGORY_CAPTIONS, captionOverlaysAndCopyPatch.category)
        assertTrue(captionOverlaysAndCopyPatch.default)
        assertTrue(
            setOf("includePollCaption", "includeStreakCaption", "includeStarSignCaption", "zodiacOverrideSign")
                .all { it in captionOverlaysAndCopyPatch.options.keys },
            "CaptionOverlaysAndCopyPatch must expose all 4 Poll/Streak/Zodiac options.",
        )

        assertEquals(Constants.CATEGORY_FEED_PRIVACY, historySpeedBoostPatch.category)
        assertTrue(historySpeedBoostPatch.default)
        assertEquals(setOf("journalCachedMonths"), historySpeedBoostPatch.options.keys)

        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, videoToolkitPatch.category)
        assertTrue(videoToolkitPatch.default)
        assertEquals(
            setOf("maxVideoSizeMiB", "defaultVideoSpeed", "muteExportAudio"),
            videoToolkitPatch.options.keys,
        )

        assertEquals(Constants.CATEGORY_WIDGETS_SYSTEM, quickSettingsTileAndShortcutsPatch.category)
        assertTrue(quickSettingsTileAndShortcutsPatch.default)

        // Upgraded Pro Camera optical options
        assertTrue("enableLowLightBoost" in cameraExposureAndFocusPatch.options.keys)
        assertTrue("enableSmoothAutoFocus" in cameraExposureAndFocusPatch.options.keys)
        assertTrue("enableDistortionCorrection" in cameraExposureAndFocusPatch.options.keys)
        assertTrue("torchStrengthPct" in cameraExposureAndFocusPatch.options.keys)
    }

    @Test
    fun `Wave 6 Hermes mutations validate cleanly on real Locket bundle and coexist with Home mutations`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        val wave6Mutations = listOf(
            HermesMutation.ShowEmailLogin(),
            HermesMutation.AlwaysShowZoomButton(),
            HermesMutation.SpoofMusicCaption(),
            HermesMutation.SpoofZodiacSeason(),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4PageSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 72,
                requiredStrings = listOf("android_history_manager_v4_page_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerMaxWindowSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 5000,
                requiredStrings = listOf("android_history_manager_max_window_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV3SnapshotSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 150,
                requiredStrings = listOf("android_history_manager_v3_snapshot_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidHistoryManagerV4MinResults",
                configKey = "android_history_manager_v4_page_size",
                intValue = 120,
                requiredStrings = listOf("android_history_manager_v4_min_results"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryInitialNum",
                configKey = "android_history_manager_v4_page_size",
                intValue = 30,
                requiredStrings = listOf("android_gallery_initial_num"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidGalleryWindowSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 15,
                requiredStrings = listOf("android_gallery_window_size"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidFetchUsersBatchSize",
                configKey = "android_history_manager_v4_page_size",
                intValue = 100,
                requiredStrings = listOf("android_fetch_users_batch_size"),
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidHistoryCacheMaxWindowAgeMs",
                configKey = "android_history_manager_v4_page_size",
                doubleValue = 7_776_000_000.0,
                requiredStrings = listOf("android_history_cache_max_window_age_ms"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidHistoryCacheIgnoreReachedEnd",
                configKey = "android_history_manager_v4_page_size",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_history_cache_ignore_reached_end"),
            ),
            HermesMutation.GuardDoubleWithRNFBConfig(
                functionName = "androidFriendsCacheThresholdMs",
                configKey = "android_history_manager_v4_page_size",
                doubleValue = 604_800_000.0,
                requiredStrings = listOf("android_friends_cache_threshold_ms"),
            ),
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = "androidJournalingCachedMonths",
                configKey = "android_history_manager_v4_page_size",
                intValue = 36,
                requiredStrings = listOf("android_journaling_cached_months"),
                valueKey = "android_journaling_cached_months",
            ),
            // Coexistence check with existing Home mutations:
            HermesMutation.GuardInitialCameraFacing("cameraPosition"),
            HermesMutation.DefaultStartTab("initialRoute", "coldStart", "initialPage"),
            HermesMutation.AlwaysOnTorch("torchMode", "delayLongPress", "enableTorch", "useBrightness"),
        )

        for (batch in listOf(wave6Mutations, wave6Mutations.reversed())) {
            val result = HermesPatcher.patch(rawBundle, batch)
            assertValidSha1Footer(result.bytes)
            val doc = HbcDocument.parse(result.bytes)

            val homeSite = result.appliedSites.first { it.label.endsWith(":Home") }
            val homeMeta = doc.readFunctionMeta(homeSite.functionIndex)
            assertTrue(
                homeMeta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                "Home frameSize (${homeMeta.frameSize}) must stay <= 127 across all Home mutations.",
            )

            for (site in result.appliedSites.distinctBy { it.functionIndex }) {
                val meta = doc.readFunctionMeta(site.functionIndex)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
            assertTrue(
                result.appliedSites.any { it.label.endsWith(":NowPlayingOnPress") } &&
                    result.appliedSites.any { it.label.endsWith(":MusicInfoOnPress") } &&
                    result.appliedSites.any { it.label.endsWith(":isValidMusicUrl") },
                "SpoofMusicCaption must patch NowPlayingOnPress, MusicInfoOnPress, and isValidMusicUrl.",
            )
        }
    }

    @Test
    fun `HistorySpeedBoost V2 6 new archive, gallery, and friend batch knobs guard cleanly on synthetic bundle`() {
        val knobs = listOf(
            Triple("androidHistoryManagerMaxWindowSize", "android_history_manager_max_window_size", 5000),
            Triple("androidHistoryManagerV3SnapshotSize", "android_history_manager_v3_snapshot_size", 150),
            Triple("androidHistoryManagerV4MinResults", "android_history_manager_v4_min_results", 120),
            Triple("androidGalleryInitialNum", "android_gallery_initial_num", 30),
            Triple("androidGalleryWindowSize", "android_gallery_window_size", 15),
            Triple("androidFetchUsersBatchSize", "android_fetch_users_batch_size", 100),
        )
        val strings = buildList {
            add("android_history_manager_v4_page_size")
            add("__turboModuleProxy")
            add("nativeModuleProxy")
            add("RNFBConfigModule")
            add("getConstants")
            for ((fn, key, _) in knobs) {
                add(fn)
                add(key)
            }
        }
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        val fns = knobs.map { (fn, key, _) ->
            val keyId = sid(key)
            val code = byteArrayOf(
                HbcOpcodes.OP_LOAD_CONST_STRING, 0, (keyId and 0xff).toByte(), ((keyId ushr 8) and 0xff).toByte(),
                HbcOpcodes.OP_LOAD_CONST_UINT8, 0, 20,
                HbcOpcodes.OP_RET, 0,
            )
            SyntheticFunction(nameId = sid(fn), code = code, paramCount = 1, frameSize = 12)
        }
        val bundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("RNFBConfigModule"),
            functions = fns,
        )
        val mutations = knobs.map { (fn, key, value) ->
            HermesMutation.GuardIntWithRNFBConfig(
                functionName = fn,
                configKey = "android_history_manager_v4_page_size",
                intValue = value,
                requiredStrings = listOf(key),
            )
        }
        val res = HermesPatcher.patch(bundle, mutations)
        assertValidSha1Footer(res.bytes)
        assertEquals(6, res.appliedSites.size, "Expected all 6 History Speed Boost V2 integer knobs relocated.")
        val doc = HbcDocument.parse(res.bytes)
        for (site in res.appliedSites) {
            val meta = doc.readFunctionMeta(site.functionIndex)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }
    }
}
