package me.toidicakhia.patches.tv360

import kotlin.test.*

class Tv360FacebookLoginPatchTest {
    @Test
    fun `patch metadata targets TV360 and is enabled by default`() {
        assertEquals("Fix Facebook login", tv360FacebookLoginPatch.name)
        assertTrue(tv360FacebookLoginPatch.default)
        assertNotNull(tv360FacebookLoginPatch.description)
        val compat = assertNotNull(tv360FacebookLoginPatch.compatibility)
        assertTrue(compat.any { it.packageName == "com.viettel.tv360" })
        assertTrue(tv360PairIpBypassPatch in tv360FacebookLoginPatch.dependencies)
    }
}
