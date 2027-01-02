package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*
import kotlin.test.*
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY

class HtNctTrustUserCertificatesPatchTest {
    @Test
    fun `NCT trust user certificates patch is opt-in and targets NCT 8_5_06`() {
        assertEquals("Trust user certificates", htNctTrustUserCertificatesPatch.name)
        assertFalse(htNctTrustUserCertificatesPatch.default)
        assertNotNull(htNctTrustUserCertificatesPatch.description)
        val compat = assertNotNull(htNctTrustUserCertificatesPatch.compatibility)
        assertTrue(HTNCT_COMPATIBILITY in compat)
        assertTrue(compat.all { it.packageName == "ht.nct" })
    }
}
