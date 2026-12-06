package util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.io.FileOutputStream
import java.nio.file.Path
import java.util.jar.Attributes
import java.util.jar.JarOutputStream
import java.util.jar.Manifest

class PatchListGeneratorTest {

    @Test
    fun `resolvePatchBundle selects exact version amidst stale bundles and auxiliary jars`(@TempDir tempDir: Path) {
        val libsDir = tempDir.toFile()
        File(libsDir, "patches-1.8.0.mpp").writeText("old")
        File(libsDir, "patches-1.9.0-javadoc.mpp").writeText("javadoc")
        File(libsDir, "patches-1.9.0-sources.mpp").writeText("sources")
        val target = File(libsDir, "patches-1.9.0.mpp").apply { writeText("target") }
        File(libsDir, "patches-1.9.1.mpp").writeText("newer")

        val resolved = resolvePatchBundle(libsDir, expectedVersion = "1.9.0")
        assertEquals(target.name, resolved.name)
    }

    @Test
    fun `resolvePatchBundle picks newest non-auxiliary mpp when version is omitted`(@TempDir tempDir: Path) {
        val libsDir = tempDir.toFile()
        val older = File(libsDir, "patches-1.8.0.mpp").apply {
            writeText("old")
            setLastModified(1_700_000_000_000L)
        }
        val newer = File(libsDir, "patches-1.9.0.mpp").apply {
            writeText("new")
            setLastModified(1_800_000_000_000L)
        }
        File(libsDir, "patches-1.9.0-sources.mpp").apply {
            writeText("sources")
            setLastModified(1_900_000_000_000L)
        }
        File(libsDir, "patches-1.9.0-javadoc.mpp").apply {
            writeText("javadoc")
            setLastModified(1_900_000_000_000L)
        }

        val resolved = resolvePatchBundle(libsDir, expectedVersion = null)
        assertEquals(newer.name, resolved.name)
        assertTrue(resolved.name != older.name)
    }

    @Test
    fun `resolvePatchBundle throws descriptive error when expected bundle is missing`(@TempDir tempDir: Path) {
        val libsDir = tempDir.toFile()
        File(libsDir, "patches-1.8.0.mpp").writeText("old")

        val error = assertThrows(IllegalStateException::class.java) {
            resolvePatchBundle(libsDir, expectedVersion = "1.9.0")
        }
        assertTrue(error.message!!.contains("patches-1.9.0.mpp"))
        assertTrue(error.message!!.contains("patches-1.8.0.mpp"))
    }

    @Test
    fun `resolvePatchBundle throws when directory has no mpp bundles`(@TempDir tempDir: Path) {
        val libsDir = tempDir.toFile()
        File(libsDir, "patches-1.9.0-sources.mpp").writeText("sources")

        assertThrows(IllegalStateException::class.java) {
            resolvePatchBundle(libsDir)
        }
    }

    @Test
    fun `readBundleVersion reads Version attribute from jar manifest and fails when missing`(@TempDir tempDir: Path) {
        val validBundle = tempDir.resolve("patches-1.9.0.mpp").toFile()
        writeJarWithManifest(validBundle, version = "1.9.0")
        assertEquals("1.9.0", readBundleVersion(validBundle))

        val missingVersionBundle = tempDir.resolve("patches-broken.mpp").toFile()
        writeJarWithManifest(missingVersionBundle, version = null)
        assertThrows(IllegalStateException::class.java) {
            readBundleVersion(missingVersionBundle)
        }
    }

    private fun writeJarWithManifest(file: File, version: String?) {
        val manifest = Manifest().apply {
            mainAttributes[Attributes.Name.MANIFEST_VERSION] = "1.0"
            if (version != null) {
                mainAttributes.putValue("Version", version)
            }
        }
        JarOutputStream(FileOutputStream(file), manifest).close()
    }
}
