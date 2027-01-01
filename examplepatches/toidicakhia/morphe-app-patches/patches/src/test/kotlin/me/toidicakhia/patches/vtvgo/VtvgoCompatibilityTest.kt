package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.patch.*
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class VtvgoCompatibilityTest {
    @Test
    fun `compatibility pins verified VTVGo 13_01_01 XAPK build`() {
        val compat = VTVGO_COMPATIBILITY
        assertEquals("VTVGo", compat.name)
        assertEquals("vn.vtv.vtvgo", compat.packageName)
        assertEquals(ApkFileType.XAPK, compat.apkFileType)
        assertEquals(
            setOf("651a068b47d26e1a79ba6fcdae64eab8b512bde27d1ca60e20686cf06c94f227"),
            compat.signatures,
        )
        assertEquals(1, compat.targets.size)
        val target = compat.targets.single()
        assertEquals("13.01.01", target.version)
        assertEquals(32, target.minSdk)
        val versionCodes = assertNotNull(target.versionCodes)
        assertTrue(versionCodes.values.all { it == 270101 })
    }
}
