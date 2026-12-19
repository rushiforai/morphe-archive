/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.shared.misc.ijiami

import app.morphe.patcher.patch.PatchException
import java.nio.ByteBuffer
import java.nio.ByteOrder

private const val BLOCKS_RESOURCE = "directory-blocks.bin"
private const val BLOCKS_MAGIC = "IJDB"
private const val BLOCKS_VERSION = 1
private const val BLOCKS_KEY_SIZE = 32

private const val DIRECTORY_ENTRY_SIZE = 8
private const val DIRECTORY_COUNT_SIZE = 4
private const val MAX_DIRECTORY_ENTRIES = 64

private const val CONTAINER_KEY_OFFSET = 24
private const val CONTAINER_KEY_SIZE = 32

/**
 * Ijiami "directory" payloads store every dex back to back followed by a trailer of
 * `(size, start)` pairs and a count. The first and last [OPAQUE_BLOCK_SIZE] bytes of each
 * dex are encrypted with per-dex keys that the packer derives natively; the plaintext
 * blocks bundled with this patch are captured from the runtime image of one specific
 * container and are only valid for the exact payload they were captured from (matched
 * by the container key).
 */
internal class DirectoryPayload private constructor(
    private val cipherText: ByteArray,
    private val entries: List<Entry>,
    private val trailerStart: Int,
) {
    internal class Entry(val start: Int, val size: Int, val head: ByteArray, val tail: ByteArray)

    val opaqueRanges: List<IntRange> = buildList {
        entries.forEach { entry ->
            add(entry.start until entry.start + OPAQUE_BLOCK_SIZE)
            add(entry.start + entry.size - OPAQUE_BLOCK_SIZE until entry.start + entry.size)
        }
        add(trailerStart until cipherText.size)
    }

    fun decrypt(): ByteArray {
        val plain = cipherText.copyOf()
        entries.forEach { entry ->
            entry.head.copyInto(plain, entry.start)
            entry.tail.copyInto(plain, entry.start + entry.size - OPAQUE_BLOCK_SIZE)
        }
        return plain
    }

    fun rebuild(payload: ByteArray): ByteArray {
        if (payload.size != cipherText.size) {
            throw PatchException(
                "Payload size changed: expected ${cipherText.size} bytes, got ${payload.size}. " +
                    "Only edits in place are supported.",
            )
        }

        val rebuilt = payload.copyOf()
        opaqueRanges.forEach { range ->
            cipherText.copyInto(rebuilt, range.first, range.first, range.last + 1)
        }
        return rebuilt
    }

    companion object {
        fun forContainer(cipherText: ByteArray, header: ByteArray): DirectoryPayload? {
            val layout = Layout.parseOrNull(cipherText) ?: return null
            val key = header.copyOfRange(CONTAINER_KEY_OFFSET, CONTAINER_KEY_OFFSET + CONTAINER_KEY_SIZE)
            val blocks = DirectoryBlocks.forKey(key)
                ?: throw PatchException(
                    "Unsupported Ijiami directory payload ${key.toString(Charsets.US_ASCII)}: " +
                        "no captured plaintext blocks are bundled for it. Patch a supported app version.",
                )
            if (blocks.size != layout.sizes.size) {
                throw PatchException(
                    "Ijiami directory payload has ${layout.sizes.size} dex files, " +
                        "the captured blocks have ${blocks.size}.",
                )
            }

            val entries = layout.sizes.indices.map { index ->
                val captured = blocks[index]
                val size = layout.sizes[index]
                if (captured.size != size) {
                    throw PatchException(
                        "Ijiami directory dex $index is $size bytes, " +
                            "the captured blocks expect ${captured.size}.",
                    )
                }
                Entry(layout.starts[index], size, captured.head, captured.tail)
            }
            return DirectoryPayload(cipherText, entries, layout.trailerStart)
        }
    }

    private class Layout(val starts: IntArray, val sizes: IntArray, val trailerStart: Int) {
        companion object {
            fun parseOrNull(payload: ByteArray): Layout? {
                if (payload.size < DIRECTORY_ENTRY_SIZE + DIRECTORY_COUNT_SIZE) return null

                val count = payload.readInt(payload.size - DIRECTORY_COUNT_SIZE)
                if (count !in 1..MAX_DIRECTORY_ENTRIES) return null

                val trailerSize = count.toLong() * DIRECTORY_ENTRY_SIZE + DIRECTORY_COUNT_SIZE
                val trailerStart = payload.size - trailerSize
                if (trailerStart < 0) return null

                val starts = IntArray(count)
                val sizes = IntArray(count)
                var cursor = 0L
                for (index in 0 until count) {
                    val base = trailerStart.toInt() + index * DIRECTORY_ENTRY_SIZE
                    val size = payload.readInt(base)
                    val start = payload.readInt(base + 4)
                    if (size < 2 * OPAQUE_BLOCK_SIZE || size.toLong() > trailerStart) return null
                    if (start.toLong() != cursor) return null
                    if (cursor + size > trailerStart) return null

                    starts[index] = start
                    sizes[index] = size
                    cursor += size
                }
                if (cursor != trailerStart.toLong()) return null

                return Layout(starts, sizes, trailerStart.toInt())
            }
        }
    }
}

private class CapturedBlocks(val key: ByteArray, val dexes: List<CapturedDex>) {
    val size get() = dexes.size
    operator fun get(index: Int) = dexes[index]
}

private class CapturedDex(val size: Int, val head: ByteArray, val tail: ByteArray)

private object DirectoryBlocks {
    private val profiles: List<CapturedBlocks> by lazy { load() }

    fun forKey(key: ByteArray): CapturedBlocks? =
        profiles.firstOrNull { it.key.contentEquals(key) }

    private fun load(): List<CapturedBlocks> {
        val bytes = bundledIjiamiResource(BLOCKS_RESOURCE)
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = ByteArray(BLOCKS_MAGIC.length).apply { buffer.get(this) }
        if (!magic.contentEquals(BLOCKS_MAGIC.toByteArray(Charsets.US_ASCII))) {
            throw PatchException("Bundled $BLOCKS_RESOURCE has an unknown format")
        }
        val version = buffer.get().toInt() and 0xFF
        if (version != BLOCKS_VERSION) {
            throw PatchException("Bundled $BLOCKS_RESOURCE has unknown version $version")
        }

        val profileCount = buffer.get().toInt() and 0xFF
        return List(profileCount) {
            val key = ByteArray(BLOCKS_KEY_SIZE).apply { buffer.get(this) }
            val dexCount = buffer.get().toInt() and 0xFF
            val dexes = List(dexCount) {
                val size = buffer.int
                val head = ByteArray(OPAQUE_BLOCK_SIZE).apply { buffer.get(this) }
                val tail = ByteArray(OPAQUE_BLOCK_SIZE).apply { buffer.get(this) }
                if (size < 2 * OPAQUE_BLOCK_SIZE) {
                    throw PatchException("Bundled $BLOCKS_RESOURCE has an invalid dex size $size")
                }
                CapturedDex(size, head, tail)
            }
            CapturedBlocks(key, dexes)
        }
    }
}

private fun ByteArray.readInt(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)
