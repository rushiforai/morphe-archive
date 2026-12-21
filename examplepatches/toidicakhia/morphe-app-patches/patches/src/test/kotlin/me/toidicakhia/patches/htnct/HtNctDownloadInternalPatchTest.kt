package me.toidicakhia.patches.htnct

import kotlin.test.*

class HtNctDownloadInternalPatchTest {
    @Test
    fun `patch metadata targets NCT and is enabled by default`() {
        assertEquals("Save downloads to internal storage", htNctDownloadInternalPatch.name)
        assertTrue(htNctDownloadInternalPatch.default)
        assertNotNull(htNctDownloadInternalPatch.description)
        val compat = htNctDownloadInternalPatch.compatibility
        assertNotNull(compat)
        assertTrue(compat.any { it.packageName == "ht.nct" })
    }

    @Test
    fun `patch depends on manifest storage permission patch`() {
        assertTrue(htNctDownloadInternalPermissionPatch in htNctDownloadInternalPatch.dependencies)
    }
}
