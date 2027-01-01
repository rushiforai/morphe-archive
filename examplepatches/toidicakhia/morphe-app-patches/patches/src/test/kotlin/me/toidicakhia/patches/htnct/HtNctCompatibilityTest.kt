package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import kotlin.test.*

class HtNctCompatibilityTest {
    @Test
    fun `compatibility targets NCT 8_5_06 XAPK bundles`() {
        val compat = HTNCT_COMPATIBILITY

        assertEquals("NCT", compat.name)
        assertEquals("ht.nct", compat.packageName)
        assertEquals(ApkFileType.XAPK, compat.apkFileType)
        assertEquals(
            setOf("da5549263c5328a4475da88a0ec4093de484343c4ecde97ee9726dcef75ca60f"),
            compat.signatures,
        )
        assertEquals(listOf("8.5.06"), compat.targets.map { it.version })
        val target = compat.targets.single()
        val versionCodes = assertNotNull(target.versionCodes)
        assertTrue(versionCodes.values.all { it == 299 })
        assertEquals(29, target.minSdk)
    }
}
