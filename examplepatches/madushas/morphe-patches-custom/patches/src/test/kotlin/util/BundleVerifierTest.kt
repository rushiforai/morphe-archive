package util

import com.google.gson.JsonParser
import java.util.jar.JarFile
import java.util.jar.JarOutputStream
import java.util.zip.ZipEntry
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class BundleVerifierTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun `dex validation rejects a missing payload`() {
        val jar = temp.newFile("missing.mpp")
        JarOutputStream(jar.outputStream()).use { }

        JarFile(jar).use {
            assertThrows(IllegalArgumentException::class.java) {
                BundleVerifier.requireDexEntries(it, listOf("classes.dex"))
            }
        }
    }

    @Test
    fun `bundle payload requires root classes dex even when extension dex exists`() {
        val jar = temp.newFile("no-classes.mpp")
        val dex = ByteArray(100)
        byteArrayOf(100, 101, 120, 10).copyInto(dex)
        dex[96] = 1
        JarOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("extensions/extension.mpe"))
            out.write(dex)
            out.closeEntry()
        }

        JarFile(jar).use {
            assertThrows(IllegalArgumentException::class.java) {
                BundleVerifier.requireClassDexPayloads(it)
            }
        }
    }

    @Test
    fun `bundle payload accepts root classes dex and multidex entries`() {
        val jar = temp.newFile("classes-root.mpp")
        val dex = ByteArray(100)
        byteArrayOf(100, 101, 120, 10).copyInto(dex)
        dex[96] = 1
        JarOutputStream(jar.outputStream()).use { out ->
            for (name in listOf("classes.dex", "classes2.dex")) {
                out.putNextEntry(ZipEntry(name))
                out.write(dex)
                out.closeEntry()
            }
        }

        JarFile(jar).use {
            org.junit.Assert.assertEquals(
                listOf("classes.dex", "classes2.dex"),
                BundleVerifier.requireClassDexPayloads(it),
            )
        }
    }

    @Test
    fun `dex validation rejects a non dex payload`() {
        val jar = temp.newFile("invalid.mpp")
        JarOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("classes.dex"))
            out.write(ByteArray(100))
            out.closeEntry()
        }

        JarFile(jar).use {
            assertThrows(IllegalArgumentException::class.java) {
                BundleVerifier.requireDexEntries(it, listOf("classes.dex"))
            }
        }
    }

    @Test
    fun `dex validation accepts a non empty dex payload`() {
        val jar = temp.newFile("valid.mpp")
        val dex = ByteArray(100)
        byteArrayOf(100, 101, 120, 10).copyInto(dex)
        dex[96] = 1
        JarOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("classes.dex"))
            out.write(dex)
            out.closeEntry()
        }

        JarFile(jar).use { BundleVerifier.requireDexEntries(it, listOf("classes.dex")) }
    }

    @Test
    fun `catalogue validation accepts identical cross app patch names when counts match`() {
        val metadata = JsonParser.parseString(
            """{"version":"1.0","patches":[{"name":"One"},{"name":"One"}]}""",
        ).asJsonObject

        BundleVerifier.requireCatalogue(metadata, listOf("One", "One"), "1.0")
    }

    @Test
    fun `catalogue validation rejects a different duplicate count`() {
        val metadata = JsonParser.parseString(
            """{"version":"1.0","patches":[{"name":"One"},{"name":"One"}]}""",
        ).asJsonObject

        assertThrows(IllegalArgumentException::class.java) {
            BundleVerifier.requireCatalogue(metadata, listOf("One"), "1.0")
        }
    }

    @Test
    fun `catalogue validation rejects bundle and metadata disagreement`() {
        val metadata = JsonParser.parseString(
            """{"version":"1.0","patches":[{"name":"One"}]}""",
        ).asJsonObject

        assertThrows(IllegalArgumentException::class.java) {
            BundleVerifier.requireCatalogue(metadata, listOf("Two"), "1.0")
        }
    }

    @Test
    fun `patch class payload requires versioned manifest and class files`() {
        val jar = temp.newFile("classes.mpp")
        JarOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("META-INF/morphe/patch-classes"))
            out.write("version=1\nmax-class-file-version=55\napp.example.PatchKt\n".toByteArray())
            out.closeEntry()
            out.putNextEntry(ZipEntry("app/example/PatchKt.class"))
            out.write(ByteArray(16))
            out.closeEntry()
        }

        JarFile(jar).use { BundleVerifier.requirePatchClasses(it) }
    }

    @Test
    fun `patch class payload without class files is rejected`() {
        val jar = temp.newFile("empty-classes.mpp")
        JarOutputStream(jar.outputStream()).use { out ->
            out.putNextEntry(ZipEntry("META-INF/morphe/patch-classes"))
            out.write("version=1\nmax-class-file-version=55\n".toByteArray())
            out.closeEntry()
        }

        assertThrows(IllegalArgumentException::class.java) {
            JarFile(jar).use { BundleVerifier.requirePatchClasses(it) }
        }
    }
}
