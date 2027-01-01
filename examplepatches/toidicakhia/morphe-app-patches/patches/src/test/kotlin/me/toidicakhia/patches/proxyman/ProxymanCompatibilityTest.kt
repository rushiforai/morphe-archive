package me.toidicakhia.patches.proxyman

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.PROXYMAN_COMPATIBILITY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ProxymanCompatibilityTest {
    @Test
    fun `compatibility pins verified Proxyman 1_36_0 XAPK build`() {
        val compat = PROXYMAN_COMPATIBILITY
        assertEquals("Proxyman", compat.name)
        assertEquals("com.proxyman.proxymanandroid", compat.packageName)
        assertEquals(ApkFileType.XAPK, compat.apkFileType)
        assertEquals(1, compat.targets.size)
        val target = compat.targets.single()
        assertEquals("1.36.0", target.version)
        assertEquals(32, target.minSdk)
        val versionCodes = assertNotNull(target.versionCodes)
        assertTrue(versionCodes.values.all { it == 77 })
    }
}
