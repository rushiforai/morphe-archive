package io.github.wunderwungiel.patches.util

import java.io.Closeable
import java.util.zip.ZipFile
import java.util.zip.ZipInputStream

/** Reads original app entries from a standalone APK or the APK modules of a split archive. */
internal class AppArchive(path: String) : Closeable {
    private val archive = ZipFile(path)

    fun read(name: String): ByteArray {
        archive.getEntry(name)?.let { entry ->
            return archive.getInputStream(entry).use { it.readBytes() }
        }
        for (module in archive.entries().asSequence().filter { it.name.endsWith(".apk", ignoreCase = true) }) {
            ZipInputStream(archive.getInputStream(module)).use { apk ->
                for (entry in generateSequence { apk.nextEntry }) {
                    if (entry.name == name) return apk.readBytes()
                }
            }
        }
        error("Missing app entry '$name' in ${archive.name}; supply the complete original including its native libraries.")
    }

    override fun close() = archive.close()
}
