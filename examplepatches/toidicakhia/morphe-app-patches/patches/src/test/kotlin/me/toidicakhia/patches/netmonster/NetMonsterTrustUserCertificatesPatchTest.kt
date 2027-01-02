package me.toidicakhia.patches.netmonster

import app.morphe.patcher.patch.*
import kotlin.test.*
import me.toidicakhia.patches.shared.Constants.NETMONSTER_COMPATIBILITY

class NetMonsterTrustUserCertificatesPatchTest {
    @Test
    fun `NetMonster trust user certificates patch is opt-in, targets NetMonster, and depends on PairIP bypass`() {
        assertEquals("Trust user certificates", netMonsterTrustUserCertificatesPatch.name)
        assertFalse(netMonsterTrustUserCertificatesPatch.default)
        assertNotNull(netMonsterTrustUserCertificatesPatch.description)
        val compat = assertNotNull(netMonsterTrustUserCertificatesPatch.compatibility)
        assertTrue(NETMONSTER_COMPATIBILITY in compat)
        assertTrue(compat.all { it.packageName == "cz.mroczis.netmonster" })
        assertTrue(netMonsterBypassPairIpPatch in netMonsterTrustUserCertificatesPatch.dependencies)
    }
}
