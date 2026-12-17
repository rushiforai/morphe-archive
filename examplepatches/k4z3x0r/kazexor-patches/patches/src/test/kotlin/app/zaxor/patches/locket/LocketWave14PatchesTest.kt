// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave14PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Verification for all 35 Locket Wave 14 Apex patches (65 -> 100 total)

package app.zaxor.patches.locket

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocketWave14PatchesTest {
    private val wave14Patches = listOf(
        locketSyncedLyricsPhotoCardPatch,
        locketGalleryVideoCompressorPatch,
        locketAutoApplyApexFxPatch,
        locketLiveFocusPeakingPatch,
        locketCinemaAspectMasksPatch,
        locketKelvinWhiteBalancePatch,
        locketOrganicFilmGrainPatch,
        locketOpticalVignetteGlowPatch,
        locketWarmRingLightFillPatch,
        locketOneHandedShutterShiftPatch,
        locketVipQuickReactMacrosPatch,
        locketCloseFriendsFeedFilterPatch,
        locketBirthdayCountdownRibbonPatch,
        locketFriendNicknameAliasesPatch,
        locketCaptionBilingualTranslatorPatch,
        locketMoodAuraRingOverlaysPatch,
        locketDailyPhotoPromptSparkPatch,
        locketSocialStoryCrossSharePatch,
        locketWidgetClockWeatherHudPatch,
        locketWidgetCustomCornerRadiusPatch,
        locketWidgetAmoledNightDimmerPatch,
        locketWidgetCustomFrameUploaderPatch,
        locketWidgetNightBatteryGuardPatch,
        locketWidgetFriendBorderPalettePatch,
        locketPrivateOnlyMePostingPatch,
        locketQuietHoursDndSchedulerPatch,
        locketCustomExifModelSignaturePatch,
        locketWifiOnlyHdUploadGuardPatch,
        locketThermalVideoBitrateShieldPatch,
        locketPocketShutterTouchLockPatch,
        locketPinFavoriteMomentsTopPatch,
        locketHistoryInstantDateJumperPatch,
        locketPerFriendFolderOrganizerPatch,
        locketMonthlyArchiveExporterPatch,
        locketSmartStorageAutoCleanerPatch,
    )

    @Test
    fun `all 35 Wave 14 patches target Locket 2_5_1 with unique clean names and recommended defaults`() {
        assertEquals(35, wave14Patches.size)
        val pending = setOf(
            locketCaptionBilingualTranslatorPatch,
            locketCloseFriendsFeedFilterPatch,
            locketFriendNicknameAliasesPatch,
            locketBirthdayCountdownRibbonPatch,
            locketHistoryInstantDateJumperPatch,
            locketMonthlyArchiveExporterPatch,
            locketSocialStoryCrossSharePatch,
            locketPerFriendFolderOrganizerPatch,
            locketPinFavoriteMomentsTopPatch,
            locketVipQuickReactMacrosPatch,
        )
        assertEquals(10, pending.size)
        assertTrue(wave14Patches.containsAll(pending))
        val names = mutableSetOf<String>()
        for (p in wave14Patches) {
            val n = assertNotNull(p.name)
            assertTrue(names.add(n), "Duplicate Wave 14 patch name: $n")
            assertTrue(!n.contains("X0R", ignoreCase = true), "Patch name must not contain X0R prefix: $n")
            assertEquals(p !in pending, p.default, "Unexpected recommendation for $n")
            assertEquals(p in pending, p.description?.startsWith("Experimental registration only.") == true)
            val compat = p.compatibility?.singleOrNull()
            assertEquals("com.locket.Locket", compat?.packageName)
            assertTrue(compat?.targets?.any { it.version == "2.5.1" } == true, "Missing 2.5.1 target on $n")
        }
    }
}