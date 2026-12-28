/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

import app.morphe.patcher.patch.PatchException
import app.smtgpm.patches.balatro.layout.ModSource
import org.junit.Test
import java.nio.file.Files
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Exercise verification and extraction with local archives. No upstream files are needed. */
class ModCacheTest {
    @Test
    fun reusesVerifiedArchivesAndRejectsTraversal() {
        val cache = Files.createTempDirectory("mod-cache").toFile()
        try {
            val zip = cache.resolve("revision.zip")
            val mods = cache.resolve("Mods")
            fun archive(path: String): ModSource {
                ZipOutputStream(zip.outputStream()).use {
                    it.putNextEntry(ZipEntry("fixture-revision/$path"))
                    it.write("test".toByteArray())
                }
                val digest = MessageDigest.getInstance("SHA-256").digest(zip.readBytes())
                return ModSource("Example", "test/fixture", "revision", digest.joinToString("") { "%02x".format(it) }, 1024)
            }

            val valid = archive("src/example.lua")
            repeat(2) { valid.install(cache, mods) }
            check(mods.resolve("Example/src/example.lua").readText() == "test")
            val result = runCatching { archive("../outside").install(cache, mods) }
            check(result.exceptionOrNull() is PatchException && !mods.resolve("outside").exists())
        } finally {
            cache.deleteRecursively()
        }
    }
}
