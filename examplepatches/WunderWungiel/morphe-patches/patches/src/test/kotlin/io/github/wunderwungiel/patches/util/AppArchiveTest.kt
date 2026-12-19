package io.github.wunderwungiel.patches.util

import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.test.*
import org.junit.jupiter.api.io.TempDir

class AppArchiveTest {
    @TempDir
    lateinit var directory: Path

    @Test
    fun `read standalone APK and split containers without relying on module names`() {
        val dex = byteArrayOf(1, 2, 3)
        val native = byteArrayOf(4, 5, 6)
        val library = "lib/arm64-v8a/libapp.so"
        val standalone = zip("classes2.dex" to dex, library to native)
        val split = zip(
            "manifest.json" to "{}".toByteArray(),
            "modules/application.apk" to zip("classes2.dex" to dex),
            "modules/any-arm64-name.apk" to zip(library to native),
        )
        for ((extension, bytes) in listOf("apk" to standalone, "xapk" to split, "apkm" to split)) {
            val file = directory.resolve("original.$extension")
            Files.write(file, bytes)
            AppArchive(file.toString()).use { app ->
                assertContentEquals(dex, app.read("classes2.dex"))
                assertContentEquals(native, app.read(library))
                assertFailsWith<IllegalStateException> { app.read("missing.dex") }
            }
        }
    }

    @Test
    fun `base APK without native libraries is insufficient`() {
        val file = directory.resolve("base.apk")
        Files.write(file, zip("classes2.dex" to byteArrayOf(1)))
        AppArchive(file.toString()).use { app ->
            val failure = assertFailsWith<IllegalStateException> { app.read("lib/arm64-v8a/libapp.so") }
            assertContains(failure.message!!, "complete original")
        }
    }

    private fun zip(vararg entries: Pair<String, ByteArray>): ByteArray = ByteArrayOutputStream().also { output ->
        ZipOutputStream(output).use { zip ->
            entries.forEach { (name, bytes) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
    }.toByteArray()
}
