package io.github.wunderwungiel.patches.mobioffice

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import kotlin.test.*

class MobiOfficePatchTest {
    @Test
    fun `patch metadata is concise and restricted to analyzed 17_0_61953`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks MobiOffice Premium and removes paywall restrictions.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("com.mobisystems.office", compatibility.packageName)
        assertEquals("MobiOffice", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("17.0.61953", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 61953 }, target.versionCodes)
        assertEquals(32, target.minSdk)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `validate accepts only the analyzed build`() {
        MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61953", "61953")
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office.beta", "17.0.61953", "61953") }
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61954", "61953") }
        assertFailsWith<PatchException> { MobiOfficeBuild.validate("com.mobisystems.office", "17.0.61953", "61954") }
    }
}
