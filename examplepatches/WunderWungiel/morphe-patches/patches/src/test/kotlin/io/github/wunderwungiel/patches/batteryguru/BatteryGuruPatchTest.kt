package io.github.wunderwungiel.patches.batteryguru

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import kotlin.test.*

class BatteryGuruPatchTest {
    @Test
    fun `patch metadata is concise and restricted to analyzed 2_5_1_6`() {
        assertEquals("Unlock premium", unlockPremiumPatch.name)
        assertEquals("Unlocks Battery Guru Premium, which also removes ads.", unlockPremiumPatch.description)
        assertTrue(unlockPremiumPatch.default)
        val compatibility = unlockPremiumPatch.compatibility!!.single()
        assertEquals("com.paget96.batteryguru", compatibility.packageName)
        assertEquals("Battery Guru", compatibility.name)
        val target = compatibility.targets.single()
        assertEquals("2.5.1.6", target.version)
        assertEquals(SupportedAbi.entries.associateWith { 751 }, target.versionCodes)
        assertEquals(32, target.minSdk)
        assertFalse(target.isExperimental)
    }

    @Test
    fun `accepts only the analyzed build`() {
        BatteryGuruBuild.validate("com.paget96.batteryguru", "2.5.1.6", "751")
        for ((packageName, version, code) in listOf(
            Triple("other", "2.5.1.6", "751"),
            Triple("com.paget96.batteryguru", "2.5.1.7", "751"),
            Triple("com.paget96.batteryguru", "2.5.1.6", "752"),
        )) {
            assertFailsWith<PatchException> { BatteryGuruBuild.validate(packageName, version, code) }
        }
    }
}
