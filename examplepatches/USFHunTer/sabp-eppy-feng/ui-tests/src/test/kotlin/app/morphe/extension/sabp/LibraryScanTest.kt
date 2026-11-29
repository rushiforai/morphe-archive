package app.morphe.extension.sabp

import org.junit.Assert.assertEquals
import org.junit.Test

/** LibraryScan.toAdd: which new book folders eppy hands to SABP's scan on its own. */
class LibraryScanTest {
    private fun result(added: List<String> = emptyList(), missing: List<String> = emptyList()) =
        LibraryScan.Result().also { it.added.addAll(added); it.missing.addAll(missing) }

    @Test
    fun aNewFolderIsHandedOverOnce() {
        val r = result(added = listOf("Volume 12 - Prelude to Apocalypse"))
        assertEquals(listOf("Volume 12 - Prelude to Apocalypse"), LibraryScan.toAdd(r, emptySet()))
        assertEquals(emptyList<String>(), LibraryScan.toAdd(r, setOf("Volume 12 - Prelude to Apocalypse")))
    }

    @Test
    fun aReorganisedLibraryIsLeftToRebuild() {
        val r = result(added = listOf("Volume 12"), missing = listOf("Volume 11"))
        assertEquals(emptyList<String>(), LibraryScan.toAdd(r, emptySet()))
    }

    @Test
    fun aFailedOrStoppedScanHandsOverNothing() {
        val failed = result(added = listOf("Volume 12")).also { it.error = "no access" }
        val stopped = result(added = listOf("Volume 12")).also { it.cancelled = true }
        assertEquals(emptyList<String>(), LibraryScan.toAdd(failed, emptySet()))
        assertEquals(emptyList<String>(), LibraryScan.toAdd(stopped, emptySet()))
    }
}
