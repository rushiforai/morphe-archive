package me.toidicakhia.patches.wedj

import app.morphe.patcher.patch.*
import kotlin.test.*
import me.toidicakhia.patches.shared.Constants.WEDJ_COMPATIBILITY

class WedjPatchesTest {
    private val allPatches: List<Patch> = listOf(
        wedjDisableAnalyticsPatch,
        wedjUnlockUnlimitedPlaybackPatch,
        wedjTrustUserCertificatesPatch,
    )

    @Test
    fun `WeDJ patches target WeDJ 1_1_4_5 with unique names`() {
        assertEquals(3, allPatches.size)
        val names = allPatches.map { assertNotNull(it.name, "Missing patch name") }
        assertEquals(3, names.toSet().size, "Patch names must be unique: $names")
        for (patch in allPatches) {
            val compat = assertNotNull(patch.compatibility, "Missing compatibility on ${patch.name}")
            assertTrue(WEDJ_COMPATIBILITY in compat, "Expected WEDJ_COMPATIBILITY on ${patch.name}")
            assertTrue(compat.all { it.packageName == "com.pioneerdj.WeDJ" })
        }
    }

    @Test
    fun `WeDJ trust user certificates patch is opt-in`() {
        assertEquals("Trust user certificates", wedjTrustUserCertificatesPatch.name)
        assertFalse(wedjTrustUserCertificatesPatch.default)
        assertNotNull(wedjTrustUserCertificatesPatch.description)
    }
}
