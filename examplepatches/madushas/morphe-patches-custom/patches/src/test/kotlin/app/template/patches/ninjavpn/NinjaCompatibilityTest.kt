package app.template.patches.ninjavpn

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.SupportedAbi
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Compatibility declaration for Ninja VPN 1.4.8 (`app.ninjavpn.android`). */
class NinjaCompatibilityTest {

    @Test
    fun `declares the analyzed 1_4_8 target`() {
        val target = NINJAVPN_COMPATIBILITY.targets.firstOrNull { it.version == "1.4.8" }
        assertNotNull(
            "1.4.8 missing from Ninja VPN targets " +
                "(${NINJAVPN_COMPATIBILITY.targets.map { it.version }})",
            target,
        )
        // The XAPK ships only config.arm64_v8a.
        assertEquals(45, target!!.versionCodes?.get(SupportedAbi.ARM64_V8A))
        assertEquals(32, target.minSdk)
    }

    @Test
    fun `is a split APK bundle for the right package`() {
        assertEquals("app.ninjavpn.android", NINJAVPN_COMPATIBILITY.packageName)
        assertEquals(ApkFileType.APKS, NINJAVPN_COMPATIBILITY.apkFileType)
    }

    @Test
    fun `pins the play app signing certificate`() {
        assertTrue(
            "Ninja VPN signature pin missing",
            NINJAVPN_COMPATIBILITY.signatures.orEmpty().contains(
                "55be01db516cc19f5dc37163f9908216e1a3b2186e5e2df1c2f6bc72ee571bc2",
            ),
        )
    }
}
