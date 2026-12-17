// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave15PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Verification for all 7 Locket Wave 15 Native 2.5.0 patches (100 -> 107 total)

package app.zaxor.patches.locket

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocketWave15PatchesTest {
    private val wave15Patches = listOf(
        locketMultiWindowSupportPatch,
        locketMotionPhotoVideoExtractorPatch,
        locketCameraRollVideoUploadPatch,
        locketSettingsPrivacyMaskerPatch,
        locketCameraFilmStylesPatch,
        locketStreakCounterSpooferPatch,
        locketMomentTimeSpooferPatch,
        locketCoverScreenCompactLayoutPatch,
    )

    @Test
    fun `all 8 Wave 15 patches target Locket 2_5_1 with unique clean names and recommended defaults`() {
        assertEquals(8, wave15Patches.size)
        val names = mutableSetOf<String>()
        for (p in wave15Patches) {
            val n = assertNotNull(p.name)
            assertTrue(names.add(n), "Duplicate Wave 15 patch name: $n")
            assertTrue(!n.contains("X0R", ignoreCase = true), "Patch name must not contain X0R prefix: $n")
            assertTrue(p.default, "Wave 15 patch must default=true: $n")
            val compat = p.compatibility?.singleOrNull()
            assertEquals("com.locket.Locket", compat?.packageName)
            assertTrue(compat?.targets?.any { it.version == "2.5.1" } == true, "Missing 2.5.1 target on $n")
        }
    }
}
