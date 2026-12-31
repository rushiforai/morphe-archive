package util

import java.io.File
import java.nio.file.Files
import java.util.jar.Attributes
import java.util.jar.JarOutputStream
import java.util.jar.Manifest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PatchListGeneratorTest {
    @Test
    fun `selectPatchArchive picks newest mpp ignoring sources and javadoc`() {
        val dir = Files.createTempDirectory("mpp-test").toFile()
        try {
            File(dir, "patches-1.0.0.mpp").apply {
                writeBytes(byteArrayOf(1))
                setLastModified(1_000L)
            }
            File(dir, "patches-1.0.1-sources.mpp").apply {
                writeBytes(byteArrayOf(2))
                setLastModified(3_000L)
            }
            File(dir, "patches-1.0.1-javadoc.mpp").apply {
                writeBytes(byteArrayOf(4))
                setLastModified(4_000L)
            }
            val newMpp = File(dir, "patches-1.0.1-resources.1.mpp").apply {
                writeBytes(byteArrayOf(3))
                setLastModified(2_000L)
            }
            assertEquals(newMpp.name, selectPatchArchive(dir).name)
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `selectPatchArchive throws IllegalStateException when no matching mpp exists`() {
        val dir = Files.createTempDirectory("mpp-empty-test").toFile()
        try {
            File(dir, "patches-1.0.0-sources.mpp").writeBytes(byteArrayOf(1))
            File(dir, "patches-1.0.0-javadoc.mpp").writeBytes(byteArrayOf(2))
            File(dir, "patches-1.0.0.jar").writeBytes(byteArrayOf(3))
            assertFailsWith<IllegalStateException> {
                selectPatchArchive(dir)
            }
        } finally {
            dir.deleteRecursively()
        }
    }

    @Test
    fun `readBundleVersion reads Version strictly from target archive manifest`() {
        val jar = Files.createTempFile("bundle-", ".mpp").toFile()
        try {
            val mf = Manifest().apply {
                mainAttributes[Attributes.Name.MANIFEST_VERSION] = "1.0"
                mainAttributes.putValue("Version", "2.3.4")
            }
            JarOutputStream(jar.outputStream(), mf).use { }
            assertEquals("2.3.4", readBundleVersion(jar))
        } finally {
            jar.delete()
        }
    }

    @Test
    fun `readBundleVersion throws IllegalStateException when Version attribute is missing`() {
        val jar = Files.createTempFile("bundle-no-ver-", ".mpp").toFile()
        try {
            val mf = Manifest().apply {
                mainAttributes[Attributes.Name.MANIFEST_VERSION] = "1.0"
            }
            JarOutputStream(jar.outputStream(), mf).use { }
            assertFailsWith<IllegalStateException> {
                readBundleVersion(jar)
            }
        } finally {
            jar.delete()
        }
    }
}
