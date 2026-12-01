package app.eviepatches.shared

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream
import java.util.zip.InflaterInputStream

internal object ResourceOptimization {
    private val signature = byteArrayOf(137.toByte(), 80, 78, 71, 13, 10, 26, 10)
    private val versionQualifier = Regex("v[0-9]+")

    fun supersededVariants(paths: List<String>): List<String> {
        data class Variant(val path: String, val key: String, val version: Int)
        return paths.mapNotNull { path ->
            val parts = path.split('/')
            if (parts.size != 3 || parts[0] != "res") return@mapNotNull null
            val qualifiers = parts[1].split('-')
            val version = qualifiers.singleOrNull { versionQualifier.matches(it) }?.drop(1)?.toInt() ?: 0
            if (version > 26) return@mapNotNull null
            Variant(path, qualifiers.filterNot { versionQualifier.matches(it) }.joinToString("-") + "/" + parts[2], version)
        }.groupBy { it.key }.values.flatMap { variants ->
            val retained = variants.maxOf { it.version }
            variants.filter { it.version < retained }.map { it.path }
        }
    }

    fun png(original: ByteArray): ByteArray {
        require(original.size >= signature.size && original.copyOfRange(0, 8).contentEquals(signature)) {
            "Invalid PNG signature."
        }
        data class Chunk(val type: ByteArray, val data: ByteArray)
        val chunks = mutableListOf<Chunk>()
        DataInputStream(ByteArrayInputStream(original, 8, original.size - 8)).use { input ->
            while (input.available() > 0) {
                require(input.available() >= 12) { "Truncated PNG chunk." }
                val length = input.readInt()
                require(length >= 0 && length <= input.available() - 8) { "Invalid PNG chunk length." }
                val type = ByteArray(4).also(input::readFully)
                val data = ByteArray(length).also(input::readFully)
                val crc = CRC32().apply { update(type); update(data) }.value.toInt()
                require(input.readInt() == crc) { "Invalid PNG chunk checksum." }
                chunks += Chunk(type, data)
            }
        }
        fun Chunk.isType(type: String) = this.type.contentEquals(type.toByteArray(Charsets.US_ASCII))
        require(chunks.firstOrNull()?.isType("IHDR") == true && chunks.lastOrNull()?.isType("IEND") == true) {
            "Invalid PNG chunk structure."
        }
        val imageChunks = chunks.indices.filter { chunks[it].isType("IDAT") }
        require(imageChunks.isNotEmpty() && imageChunks == (imageChunks.first()..imageChunks.last()).toList()) {
            "Invalid PNG image data sequence."
        }
        val compressed = ByteArrayOutputStream().apply {
            imageChunks.forEach { write(chunks[it].data) }
        }.toByteArray()
        val pixels = ByteArrayOutputStream()
        InflaterInputStream(ByteArrayInputStream(compressed)).use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(pixels.size().toLong() + count <= 64L * 1024 * 1024) { "PNG exceeds the decoded size limit." }
                pixels.write(buffer, 0, count)
            }
        }
        val replacement = deflate(pixels.toByteArray(), Deflater.BEST_COMPRESSION, false)
        if (replacement.size >= compressed.size) return original
        val output = ByteArrayOutputStream()
        DataOutputStream(output).use { writer ->
            writer.write(signature)
            for ((index, chunk) in chunks.withIndex()) {
                if (chunk.isType("IDAT") && index != imageChunks.first()) continue
                val data = if (chunk.isType("IDAT")) replacement else chunk.data
                writer.writeInt(data.size)
                writer.write(chunk.type)
                writer.write(data)
                writer.writeInt(CRC32().apply { update(chunk.type); update(data) }.value.toInt())
            }
        }
        val optimized = output.toByteArray()
        // Morphe controls the outer ZIP compression level; don't trade smaller PNGs for a larger APK.
        return if (optimized.size < original.size && listOf(Deflater.BEST_SPEED, Deflater.DEFAULT_COMPRESSION,
                Deflater.BEST_COMPRESSION).all { level ->
                deflate(optimized, level, true).size < deflate(original, level, true).size
            }) optimized else original
    }

    private fun deflate(bytes: ByteArray, level: Int, raw: Boolean): ByteArray {
        val deflater = Deflater(level, raw)
        try {
            return ByteArrayOutputStream().apply {
                DeflaterOutputStream(this, deflater).use { it.write(bytes) }
            }.toByteArray()
        } finally {
            deflater.end()
        }
    }
}
