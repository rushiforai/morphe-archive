package app.plexseek.patches.plex.buffering

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The size table of the native demuxer cache (`CacheSource`) in `libPlexVideoNext.so`.
 *
 * The cache is a ring of container bytes between the network and the FFmpeg demuxer. A worker
 * thread ("Plex.Cache") reads from the network as fast as it can until the ring is full, so
 * read-ahead is only limited by these sizes. The library holds one row per tier
 * (0 = large, 1 = medium, 2 = small), each of four `size_t`:
 *
 * | Field          | Stock (MiB)  | Meaning                                                          |
 * |----------------|--------------|------------------------------------------------------------------|
 * | capacity       | 50 / 32 / 20 | Size of the ring.                                                |
 * | reserve        | 15 / 10 / 6  | Bytes kept behind the read position, for seeking back.           |
 * | prefill        | 15 / 8 / 4   | After a seek the first read waits until this much is buffered,   |
 * |                |              | for at most 2 seconds.                                           |
 * | readAheadSeek  | 10 / 8 / 4   | A forward seek this close to the buffered end waits for          |
 * |                |              | read-ahead instead of reopening the connection.                  |
 *
 * Read-ahead reaches `capacity - reserve` bytes in front of the read position.
 */
internal data class DemuxCacheTier(
    val capacity: Long,
    val reserve: Long,
    val prefill: Long,
    val readAheadSeek: Long,
) {
    val values get() = listOf(capacity, reserve, prefill, readAheadSeek)
}

internal const val MIB = 1024L * 1024L

internal val STOCK_DEMUX_CACHE_TIERS = listOf(
    DemuxCacheTier(50 * MIB, 15 * MIB, 15 * MIB, 10 * MIB),
    DemuxCacheTier(32 * MIB, 10 * MIB, 8 * MIB, 8 * MIB),
    DemuxCacheTier(20 * MIB, 6 * MIB, 4 * MIB, 4 * MIB),
)

/**
 * The table as it is stored in the library: `size_t` is 4 bytes on 32-bit ABIs and 8 on 64-bit.
 */
private fun List<DemuxCacheTier>.encode(wordBytes: Int): ByteArray {
    val buffer = ByteBuffer.allocate(size * 4 * wordBytes).order(ByteOrder.LITTLE_ENDIAN)
    flatMap { it.values }.forEach {
        if (wordBytes == 4) buffer.putInt(it.toInt()) else buffer.putLong(it)
    }
    return buffer.array()
}

private fun ByteArray.indicesOf(needle: ByteArray): List<Int> {
    val found = mutableListOf<Int>()
    var index = 0
    outer@ while (index <= size - needle.size) {
        for (offset in needle.indices) {
            if (this[index + offset] != needle[offset]) {
                index++
                continue@outer
            }
        }
        found += index
        index += needle.size
    }
    return found
}

/**
 * Replaces the stock table in a copy of the library.
 *
 * The table is found by its content, so no offset is tied to one build or ABI.
 *
 * @return The patched library, or null if the stock table is not in it exactly once.
 */
internal fun ByteArray.withDemuxCacheTiers(tiers: List<DemuxCacheTier>): ByteArray? {
    require(tiers.size == STOCK_DEMUX_CACHE_TIERS.size)

    for (wordBytes in listOf(4, 8)) {
        val stock = STOCK_DEMUX_CACHE_TIERS.encode(wordBytes)
        val indices = indicesOf(stock)
        if (indices.size != 1) continue

        // A 32-bit library cannot hold sizes above 4 GiB, and one allocation that large would fail anyway.
        if (wordBytes == 4 && tiers.any { tier -> tier.values.any { it > Int.MAX_VALUE } }) return null

        return copyOf().also { tiers.encode(wordBytes).copyInto(it, indices.single()) }
    }
    return null
}
