package tw.pamogug.engine

import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RevisionTest {
    private fun revision(vararg files: Pair<String, String>, time: Long = 1_000_000_000_000): String {
        val bundle = File.createTempFile("patches", ".mpp")
        try {
            ZipOutputStream(bundle.outputStream()).use { zip ->
                for ((name, text) in files) { zip.putNextEntry(ZipEntry(name).apply { this.time = time }); zip.write(text.toByteArray()); zip.closeEntry() }
            }
            return revisionOf(bundle)
        } finally {
            bundle.delete()
        }
    }

    @Test fun `only what the patches are counts`() {
        val one = revision("META-INF/MANIFEST.MF" to "Version: 2.1.0", "classes.dex" to "a", "roads.json" to "{}")
        assertTrue(one.matches(Regex("r[0-9a-f]{16}")), one)
        assertEquals(one, revision("roads.json" to "{}", "classes.dex" to "a", "META-INF/MANIFEST.MF" to "Version: 2.1.1", time = 1_700_000_000_000))
        assertNotEquals(one, revision("classes.dex" to "b", "roads.json" to "{}"))
        assertNotEquals(one, revision("classes.dex" to "a", "roads.json" to "[]"))
        assertNotEquals(one, revision("classes.dex" to "a"))
    }
}
