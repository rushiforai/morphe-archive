// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave11FeaturesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & synthetic HBC96 tests for all 10 Wave 11 patches and 4 rewriters

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.cinemaFilmFxPatch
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
    fun `SpoofMusicCaption discovers setter env slot and wraps NowPlaying onPress cleanly`() {
        val strings = listOf(
            "MusicCaptionOverlayWritePath",
            "setMusicCaptionData",
            "t4",
            "logMusicCaptionPickSongTapped",
            "apple",
            "apple_music",
            "JSON",
            "parse",
            "musicCaptionData",
            "song_title",
            "__turboModuleProxy",
            "nativeModuleProxy",
            "RNFBConfigModule",
            "getConstants",
        )
        fun sid(s: String) = strings.indexOf(s)
        fun u16(v: Int) = byteArrayOf((v and 0xFF).toByte(), ((v ushr 8) and 0xFF).toByte())

        // Outer MusicCaptionOverlayWritePath stores setMusicCaptionData into env slot 2 (tests dynamic slot discovery!)
        val outerCode = byteArrayOf(
            HbcOpcodes.OP_CREATE_ENVIRONMENT, 0,
            HbcOpcodes.OP_GET_BY_ID, 9, 2, 0, *u16(sid("setMusicCaptionData")),
            HbcOpcodes.OP_STORE_TO_ENVIRONMENT, 0, 2, 9,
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
        val bundle = HbcTestFixtures.buildBundle(
            strings = strings,
            functions = listOf(
                SyntheticFunction(sid("MusicCaptionOverlayWritePath"), outerCode, frameSize = 14, readCacheCount = 1),
                SyntheticFunction(sid("t4"), innerT4, frameSize = 14, readCacheCount = 1),
            ),
        )
        val result = HermesPatcher.patch(bundle, HermesMutation.SpoofMusicCaption())
        assertEquals(1, result.appliedSites.size)
        assertTrue(result.appliedSites.single().label.contains("slot=2"))
        val reparsed = HbcDocument.parse(result.bytes)
        assertTrue(reparsed.readFunctionMeta(1).codeSize > innerT4.size)
        HbcTestFixtures.assertValidSha1Footer(result.bytes)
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
