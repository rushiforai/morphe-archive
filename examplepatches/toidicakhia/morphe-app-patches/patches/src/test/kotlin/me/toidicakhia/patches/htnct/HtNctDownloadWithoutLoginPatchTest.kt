package me.toidicakhia.patches.htnct

import kotlin.test.*

class HtNctDownloadWithoutLoginPatchTest {
    @Test
    fun `patch metadata targets NCT and is enabled by default`() {
        assertEquals("Download without login", htNctDownloadWithoutLoginPatch.name)
        assertTrue(htNctDownloadWithoutLoginPatch.default)
        assertNotNull(htNctDownloadWithoutLoginPatch.description)
        val compat = htNctDownloadWithoutLoginPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "ht.nct" })
    }

    @Test
    fun `patch has no extra dependencies`() {
        assertTrue(htNctDownloadWithoutLoginPatch.dependencies.isEmpty())
    }
}
