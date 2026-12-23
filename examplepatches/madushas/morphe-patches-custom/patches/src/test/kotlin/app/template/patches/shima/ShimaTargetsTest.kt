package app.template.patches.shima

import app.morphe.patcher.patch.ApkFileType
import app.template.patches.shared.Constants.SHIMA_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Compatibility pins for Shima+ (`com.piyush.island`).
 *
 * 0.7.0 (versionCode 18) is the current target; 0.5.1 (versionCode 9) stays
 * supported because the Pro patch keeps a legacy branch for it. Both XAPKs are
 * base + config.mdpi only (no native libraries), and both carry the same v3.0
 * app certificate.
 */
class ShimaTargetsTest {

    @Test
    fun `compatibility targets 0_7_0 and keeps 0_5_1`() {
        assertEquals("com.piyush.island", SHIMA_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, SHIMA_COMPATIBILITY.apkFileType)
        val targets = SHIMA_COMPATIBILITY.targets.associateBy { it.version }
        assertEquals(setOf("0.7.0", "0.5.1"), targets.keys)
        // The XAPK has no ABI splits, so the convenience constructor maps the single
        // versionCode onto every ABI entry.
        assertEquals(setOf(18), targets.getValue("0.7.0").versionCodes.orEmpty().values.toSet())
        assertEquals(32, targets.getValue("0.7.0").minSdk)
        assertEquals(setOf(9), targets.getValue("0.5.1").versionCodes.orEmpty().values.toSet())
        assertEquals(32, targets.getValue("0.5.1").minSdk)
    }

    @Test
    fun `compatibility pins the single app signer`() {
        assertEquals(
            setOf("eebb863d29141f9157d3c50b47d05d1eb8a734d0c46781b9e3d015b71b751d1d"),
            SHIMA_COMPATIBILITY.signatures,
        )
    }

    @Test
    fun `both targets are declared newest first`() {
        assertEquals("0.7.0", SHIMA_COMPATIBILITY.targets.first().version)
        assertNotNull(SHIMA_COMPATIBILITY.targets.firstOrNull { it.version == "0.5.1" })
        assertTrue(SHIMA_COMPATIBILITY.targets.all { it.minSdk == 32 })
    }
}
