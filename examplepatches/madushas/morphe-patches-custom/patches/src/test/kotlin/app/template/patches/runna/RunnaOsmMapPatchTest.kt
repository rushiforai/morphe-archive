package app.template.patches.runna

import app.template.patches.runna.shared.runnaOsmMapPatch
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RunnaOsmMapPatchTest {
    @Test
    fun `osm base map patch is opt in and needs no API key option`() {
        assertFalse(runnaOsmMapPatch.default)
        assertTrue(runnaOsmMapPatch.options.isEmpty())
        val description = runnaOsmMapPatch.description.orEmpty()
        assertTrue(description.contains("OpenStreetMap"))
        assertTrue(description.contains("No API key"))
    }
}
