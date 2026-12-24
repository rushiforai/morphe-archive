package app.morphe.extension.shared.patches.toolkit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalOriginTest {
    private val dir = "/storage/emulated/0/Pictures/Test 2"

    private fun folder(raw: String = dir) = LocalOrigin.fromRaw(raw) as LocalOrigin.LocalFolder

    @Test
    fun aFolderOutsideTheExportFolderIsAnOrigin() {
        assertEquals(dir, folder().dirPath)
        assertNull(folder().originalLocation)
    }

    @Test
    fun theExportFolderAndNothingAreCloudOnly() {
        assertSame(LocalOrigin.CloudOnly, LocalOrigin.fromRaw(null))
        assertSame(LocalOrigin.CloudOnly, LocalOrigin.fromRaw("  "))
        assertSame(
            LocalOrigin.CloudOnly,
            LocalOrigin.fromRaw("/storage/emulated/0/Pictures/GooglePhotos_Export"),
        )
    }

    @Test
    fun rememberingTheFileTheCopyWasMadeFrom() {
        val file = "$dir/IMG20261222054108.heic"
        val origin = LocalOrigin.fromRaw(dir).withOriginal(file, 1_500_000L)
        val kept = origin as LocalOrigin.LocalFolder
        assertEquals(dir, kept.dirPath)
        assertEquals(file, kept.originalLocation)
        assertEquals(1_500_000L, kept.originalBytes)
    }

    @Test
    fun aContentUriIsRememberedAsIs() {
        val uri = "content://media/external/images/media/4242"
        val kept = LocalOrigin.fromRaw(dir).withOriginal(" $uri ", 10L) as LocalOrigin.LocalFolder
        assertEquals(uri, kept.originalLocation)
    }

    @Test
    fun nothingIsRememberedWithoutAFileOrASize() {
        val plain = LocalOrigin.fromRaw(dir)
        assertSame(plain, plain.withOriginal(null, 10L))
        assertSame(plain, plain.withOriginal("", 10L))
        assertSame(plain, plain.withOriginal("   ", 10L))
        assertSame(plain, plain.withOriginal("$dir/a.jpg", 0L))
        assertSame(plain, plain.withOriginal("$dir/a.jpg", -5L))
    }

    @Test
    fun aCloudOnlyItemHasNoLocalFileToRemember() {
        assertSame(LocalOrigin.CloudOnly, LocalOrigin.CloudOnly.withOriginal("$dir/a.jpg", 10L))
    }

    @Test
    fun theSavedFieldsBuildTheSameOriginBack() {
        // What LedgerStorage writes and reads: the folder, then the file and its size.
        val saved = folder().withOriginal("$dir/a.heic", 99L)
        val restored =
            LocalOrigin.fromRaw(saved.dirPath).withOriginal(saved.originalLocation, saved.originalBytes)
        assertEquals(saved, restored)
        assertTrue(restored is LocalOrigin.LocalFolder)
    }

    @Test
    fun anOldLedgerWithoutTheFileStillLoads() {
        val restored = LocalOrigin.fromRaw(dir).withOriginal(null, 0L) as LocalOrigin.LocalFolder
        assertNull(restored.originalLocation)
        assertEquals(0L, restored.originalBytes)
    }
}
