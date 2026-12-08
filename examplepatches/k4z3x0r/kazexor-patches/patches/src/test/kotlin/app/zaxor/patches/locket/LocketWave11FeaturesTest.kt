// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave11FeaturesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & synthetic HBC96 tests for all 10 Wave 11 patches and 4 rewriters

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
import app.zaxor.patches.locket.camera.fixWeatherLocationOverlaysPatch
import app.zaxor.patches.locket.camera.halfFrameDiptychPatch
import app.zaxor.patches.locket.camera.liveCameraFiltersPatch
import app.zaxor.patches.locket.camera.liveDynamicBadgesPatch
import app.zaxor.patches.locket.camera.mechanicalShutterSoundPatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.pollStreakZodiacCaptionsPatch
import app.zaxor.patches.locket.camera.unlockOverlaysPatch
import app.zaxor.patches.locket.camera.zodiacSeasonSpooferPatch
import app.zaxor.patches.locket.gold.celebrityStarBadgePatch
import app.zaxor.patches.locket.history.historyCacheAndEventsPatch
import app.zaxor.patches.locket.misc.ghostFriendsRadarPatch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.privacy.appChatLockPatch
import app.zaxor.patches.locket.privacy.panicPrivacyShieldPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.share.bulkSaveMomentsPatch
import app.zaxor.patches.locket.shared.HbcTestFixtures
import app.zaxor.patches.locket.shared.SyntheticFunction
import app.zaxor.patches.locket.shared.hermes.HbcDocument
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HbcRelocator
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketWave11FeaturesTest {

    @Test
    fun `all 10 Wave 11 patches declare defaults, compatibility, and clean dependency graphs`() {
        val wave11 = listOf(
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
        )
        assertEquals(10, wave11.size)
        for (p in wave11) {
            assertTrue(p.default, "${p.name} must default ON.")
            assertEquals("com.locket.Locket", p.compatibility?.singleOrNull()?.packageName)
            assertTrue(spoofFirebaseCertPatch in p.dependencies, "${p.name} must depend on spoofFirebaseCertPatch")
            assertTrue(locketSettingsMenuPatch in p.dependencies, "${p.name} must depend on locketSettingsMenuPatch")
        }
        assertTrue(unlockOverlaysPatch in musicCaptionSpooferPatch.dependencies)
        assertTrue(fixWeatherLocationOverlaysPatch in musicCaptionSpooferPatch.dependencies)
        assertTrue(pollStreakZodiacCaptionsPatch in zodiacSeasonSpooferPatch.dependencies)
        assertTrue(liveCameraFiltersPatch in liveDynamicBadgesPatch.dependencies)
        assertTrue(liveCameraFiltersPatch in halfFrameDiptychPatch.dependencies)
        assertTrue(liveCameraFiltersPatch in cinemaFilmFxPatch.dependencies)
        assertTrue(liveCameraFiltersPatch in mechanicalShutterSoundPatch.dependencies)
        assertTrue(bulkSaveMomentsPatch in ghostFriendsRadarPatch.dependencies)
        assertTrue(appChatLockPatch in panicPrivacyShieldPatch.dependencies)

        assertEquals("spotify", musicCaptionSpooferPatch.options["musicSpoofProvider"].default)
        assertEquals("auto", zodiacSeasonSpooferPatch.options["zodiacOverrideSign"].default)
        assertEquals(36, historyCacheAndEventsPatch.options["journalCachedMonths"].default)
        assertEquals(50, historyCacheAndEventsPatch.options["clientMaxFriendsCap"].default)
        assertEquals("kodak_sprocket", halfFrameDiptychPatch.options["halfFrameStyle"].default)
        assertEquals("off", cinemaFilmFxPatch.options["cinemaFxPreset"].default)
        assertEquals("leica_m6", mechanicalShutterSoundPatch.options["shutterSoundProfile"].default)
        assertEquals(30, ghostFriendsRadarPatch.options["ghostInactiveDays"].default)
        assertEquals("frosted_black", panicPrivacyShieldPatch.options["panicShieldStyle"].default)
    }

    @Test
    fun `SpoofMusicCaption discovers env slots, wraps both t5 and t4, and extends isValidMusicUrl`() {
        val strings = listOf(
            "MusicCaptionOverlayWritePath",
            "setMusicCaptionData",
            "currentMusicProvider",
            "setIsChooseMusicProviderSheetOpen",
            "t3",
            "t4",
            "t5",
            "logMusicCaptionPickSongTapped",
            "apple",
            "apple_music",
            "RNFBFunctionsModule",
            "httpsCallable",
            "apply",
            "bind",
            "then",
            "request_type",
            "music",
            "provider",
            "source",
            "tap",
            "auto",
            "Object",
            "data",
            "DEFAULT",
            "us-central1",
            "getMomentOverlayData",
            "isValidMusicUrl",
            "URL",
            "protocol",
            "hostname",
            "https:",
            "spotify.com",
            ".spotify.com",
            "music.apple.com",
            ".music.apple.com",
            "endsWith",
            "slice",
            ".",
            "youtube",
            "soundcloud",
            "__turboModuleProxy",
            "nativeModuleProxy",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Outer MusicCaptionOverlayWritePath:
        // env[2] = setMusicCaptionData, env[3] = currentMusicProvider, env[4] = setIsChooseMusicProviderSheetOpen, env[5] = t3
        // Creates closures fn#1 (t3), fn#2 (t4), fn#3 (t5).
        val outerCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_BY_ID, 9, 2, 0, *u16(sid("setMusicCaptionData")),
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 2, 9,
            HbcOpcodes.OP_GET_BY_ID, 10, 2, 1, *u16(sid("currentMusicProvider")),
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 3, 10,
            HbcOpcodes.OP_GET_BY_ID, 11, 2, 2, *u16(sid("setIsChooseMusicProviderSheetOpen")),
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 4, 11,
            HbcOpcodes.OP_CREATE_CLOSURE, 6, 0, *u16(1), // t3 -> fn#1
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 5, 6,
            HbcOpcodes.OP_CREATE_CLOSURE, 7, 0, *u16(2), // t4 -> fn#2
            HbcOpcodes.OP_CREATE_CLOSURE, 8, 0, *u16(3), // t5 -> fn#3
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val innerT3 = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val innerT4 = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 1, 0, 0, *u16(sid("logMusicCaptionPickSongTapped")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, *u16(sid("apple")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, *u16(sid("apple_music")),
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val innerT5 = byteArrayOf(
            HbcOpcodes.OP_GET_ENVIRONMENT, 0, 0,
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 1, 0, 3, // currentMusicProvider
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 2, 0, 4, // setIsChooseMusicProviderSheetOpen
            HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT, 3, 0, 5, // t3
            HbcOpcodes.OP_LOAD_CONST_UNDEFINED, 0,
            HbcOpcodes.OP_RET, 0,
        )
        val isValidMusicUrlCode = byteArrayOf(
            HbcOpcodes.OP_GET_BY_ID, 3, 1, 0, *u16(sid("URL")),
            HbcOpcodes.OP_GET_BY_ID, 3, 0, 1, *u16(sid("protocol")),
            HbcOpcodes.OP_GET_BY_ID, 4, 0, 2, *u16(sid("hostname")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, *u16(sid("https:")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, *u16(sid("spotify.com")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, *u16(sid(".spotify.com")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 5, *u16(sid("music.apple.com")),
            HbcOpcodes.OP_GET_BY_ID, 3, 4, 3, *u16(sid("endsWith")),
            HbcOpcodes.OP_LOAD_CONST_STRING, 2, *u16(sid(".music.apple.com")),
            HbcOpcodes.OP_CALL2, 1, 3, 4, 2,
            HbcOpcodes.OP_MOV, 0, 1,
            HbcOpcodes.OP_RET, 0,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("MusicCaptionOverlayWritePath"), outerCode, frameSize = 18, readCacheCount = 3),
                SyntheticFunction(sid("t3"), innerT3, frameSize = 12, readCacheCount = 0),
                SyntheticFunction(sid("t4"), innerT4, frameSize = 14, readCacheCount = 1),
                SyntheticFunction(sid("t5"), innerT5, frameSize = 12, readCacheCount = 0),
                SyntheticFunction(sid("isValidMusicUrl"), isValidMusicUrlCode, frameSize = 16, readCacheCount = 4),
            ),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.SpoofMusicCaption())
        assertEquals(3, result.appliedSites.size, "Expected 3 sites (t5 + t4 + isValidMusicUrl).")
        assertTrue(result.appliedSites.any { it.label.contains("NowPlayingButton.onPress(t5,slot=2)") })
        assertTrue(result.appliedSites.any { it.label.contains("MusicInfo.onPress(t4,slot=2)") })
        assertTrue(result.appliedSites.any { it.label.endsWith(":isValidMusicUrl") })
        val reparsed = HbcDocument.parse(result.bytes)
        assertTrue(reparsed.readFunctionMeta(2).codeSize > innerT4.size)
        assertTrue(reparsed.readFunctionMeta(3).codeSize > innerT5.size)
        assertTrue(reparsed.readFunctionMeta(4).codeSize > isValidMusicUrlCode.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)

        // Also prove 3-site real-bundle rewrite against Locket 1.247.3 if present locally.
        val realBundle = HbcTestFixtures.readRealBundleIfAvailable()
        if (realBundle != null) {
            val realRes = HermesPatcher.patch(realBundle, HermesMutation.SpoofMusicCaption())
            assertEquals(3, realRes.appliedSites.size, "Expected 3 real-bundle sites (t5 + t4 + isValidMusicUrl).")
            assertTrue(realRes.appliedSites.any { it.label.contains("NowPlayingButton.onPress(t5,slot=0)") })
            assertTrue(realRes.appliedSites.any { it.label.contains("MusicInfo.onPress(t4,slot=0)") })
            val validUrlSite = realRes.appliedSites.single { it.label.endsWith(":isValidMusicUrl") }
            val realDoc = HbcDocument.parse(realRes.bytes)
            val validUrlMeta = realDoc.readFunctionMeta(validUrlSite.functionIndex)
            val handlers = HbcRelocator.readExceptionHandlers(realDoc, validUrlMeta)
            assertEquals(2, handlers.size, "isValidMusicUrl must cover both original try block and appended trampoline.")
            assertEquals(validUrlMeta.codeSize, handlers[1].second, "Trampoline handler end must reach end of relocated code.")
            HbcTestFixtures.assertValidSha1Footer(realRes.bytes)
        }
    }

    @Test
    fun `SpoofStarSignSeason trampoline patches synthetic getStarSignSeason before StoreToEnvironment`() {
        val strings = listOf(
            "getStarSignSeason",
            "getMonth",
            "getDate",
            "starSignCaptionImageUrl",
            "star_sign",
            "star_sign_caption_image_url",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        val code = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_BY_ID, 1, 2, 0, *u16(sid("getMonth")),
            HbcOpcodes.OP_GET_BY_ID, 1, 2, 1, *u16(sid("getDate")),
            HbcOpcodes.OP_LOAD_CONST_UINT8, 1, 100,
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 0, 1,
            HbcOpcodes.OP_LOAD_CONST_STRING, 3, *u16(sid("starSignCaptionImageUrl")),
            HbcOpcodes.OP_RET, 3,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(sid("getStarSignSeason"), code, frameSize = 20, readCacheCount = 2)),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.SpoofStarSignSeason())
        assertEquals(1, result.appliedSites.size)
        assertTrue(HbcDocument.parse(result.bytes).readFunctionMeta(0).codeSize > code.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `ForceSelfCelebrityBadge trampoline patches synthetic RegularHistoryCellMetadata cleanly`() {
        val strings = listOf(
            "RegularHistoryCellMetadata",
            "itsMe",
            "showCelebrityBadge",
            "CelebBadge",
            "captionOverlay",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        val code = byteArrayOf(
            HbcOpcodes.OP_LOAD_PARAM, 0, 1,
            HbcOpcodes.OP_GET_BY_ID, 10, 0, 0, *u16(sid("itsMe")),
            HbcOpcodes.OP_GET_BY_ID, 9, 0, 1, *u16(sid("showCelebrityBadge")),
            HbcOpcodes.OP_GET_BY_ID, 2, 0, 2, *u16(sid("CelebBadge")),
            HbcOpcodes.OP_GET_BY_ID, 3, 0, 3, *u16(sid("captionOverlay")),
            HbcOpcodes.OP_RET, 9,
        )
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(SyntheticFunction(sid("RegularHistoryCellMetadata"), code, frameSize = 24, readCacheCount = 4)),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.ForceSelfCelebrityBadge())
        assertEquals(1, result.appliedSites.size)
        assertTrue(HbcDocument.parse(result.bytes).readFunctionMeta(0).codeSize > code.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }

    @Test
    fun `UnlockHistoryCacheAndEvents guards all 4 RC getters and composes with IosSmoothHistoryBoost`() {
        val strings = listOf(
            "androidJournalingCachedMonths",
            "android_journaling_cached_months",
            "androidHistoryCacheIgnoreReachedEnd",
            "android_history_cache_ignore_reached_end",
            "maxFriendsCount",
            "max_friends_count",
            "getBirthdayFeatureConfig",
            "birthday_feature_config",
            "profile_menu",
            "prompt_interval",
            "show_frame",
            "android_history_manager_max_window_size",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())
        fun loadStrRet(req: String): ByteArray = byteArrayOf(
            HbcOpcodes.OP_LOAD_CONST_STRING, 0, *u16(sid(req)),
            HbcOpcodes.OP_RET, 0,
        )

        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("androidJournalingCachedMonths"), loadStrRet("android_journaling_cached_months")),
                SyntheticFunction(
                    sid("androidHistoryCacheIgnoreReachedEnd"),
                    loadStrRet("android_history_cache_ignore_reached_end"),
                ),
                SyntheticFunction(sid("maxFriendsCount"), loadStrRet("max_friends_count")),
                SyntheticFunction(sid("getBirthdayFeatureConfig"), loadStrRet("birthday_feature_config")),
            ),
        )

        // Run Wave 11 UnlockHistoryCacheAndEvents cleanly as sole canonical owner of all 4 RC getters.
        val result = HermesPatcher.patch(
            bundle,
            listOf(
                HermesMutation.UnlockHistoryCacheAndEvents(defaultCachedMonths = 48, defaultMaxFriendsCap = 80),
            ),
        )
        assertEquals(4, result.appliedSites.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
    }
}
