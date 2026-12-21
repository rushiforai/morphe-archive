package me.toidicakhia.patches.htnct

import kotlin.test.*

class HtNctFacebookLoginPatchTest {
    @Test
    fun `patch metadata targets NCT and is enabled by default`() {
        assertEquals("Fix Facebook login", htNctFacebookLoginPatch.name)
        assertTrue(htNctFacebookLoginPatch.default)
        assertNotNull(htNctFacebookLoginPatch.description)
        val compat = htNctFacebookLoginPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "ht.nct" })
    }

    @Test
    fun `patch has no extra dependencies`() {
        assertTrue(htNctFacebookLoginPatch.dependencies.isEmpty())
    }
}
