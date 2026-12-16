package util

import app.castlebusters.patches.oldskins.bundle.UnityFsBundle
import app.castlebusters.patches.oldskins.delta.BundleDelta
import java.io.BufferedOutputStream
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.util.zip.GZIPOutputStream

/**
 * Builds a [BundleDelta] that rebuilds `target` from `primary` and `secondary`,
 * then checks it by applying it to the same sources.
 *
 * Usage: BundleDeltaGenerator <primary.unity3d> <secondary.unity3d> <target.unity3d> <out.delta> [rebuilt.unity3d]
 *
 * With `rebuilt.unity3d`, the bundle rebuilt by the check is kept there: it holds the exact
 * bytes the patch produces on a device, for testing it in the app.
 *
 * Only the bytes of the target that occur in neither source are stored in the delta.
 * Every other range is a COPY from the sources, which the patch reads from the user's files.
 */
fun main(args: Array<String>) {
    require(args.size in 4..5) { "Usage: BundleDeltaGenerator <primary> <secondary> <target> <out.delta> [rebuilt]" }
    val (primaryFile, secondaryFile, targetFile, outFile) = args.map(::File)
    buildBundleDelta(primaryFile, secondaryFile, targetFile, outFile, args.getOrNull(4)?.let(::File))
}

/** Writes to [outFile] the delta that rebuilds [targetFile] from [primaryFile] and [secondaryFile]. */
fun buildBundleDelta(primaryFile: File, secondaryFile: File, targetFile: File, outFile: File, rebuiltFile: File? = null) {
    val primary = readData(primaryFile)
    val secondary = readData(secondaryFile)
    val (targetBundle, target) = UnityFsBundle(targetFile).use { it to readData(it) }
    println("primary ${primary.size} bytes, secondary ${secondary.size} bytes, target ${target.size} bytes")

    val sources = Sources(primary, secondary)
    val ops = ByteArrayOutputStream()
    val stats = DeltaMatcher(sources, target).run(DataOutputStream(ops))

    val delta = BundleDelta(
        BundleDelta.Source(BundleDelta.sha256(primaryFile), primary.size.toLong()),
        BundleDelta.Source(BundleDelta.sha256(secondaryFile), secondary.size.toLong()),
        targetBundle.header,
        targetBundle.nodes,
        target.size.toLong(),
        MessageDigest.getInstance("SHA-256").digest(target),
    )
    DataOutputStream(GZIPOutputStream(BufferedOutputStream(FileOutputStream(outFile)), 1 shl 16)).use { out ->
        BundleDelta.writeHeader(out, delta)
        ops.writeTo(out)
    }

    println("copied ${stats.copied} bytes in ${stats.copies} ranges, stored ${stats.added} bytes in ${stats.adds} ranges")
    for ((node, bytes) in stats.addedPerNode(targetBundle.nodes.map { it.path to it.offset })) {
        println("  stored in $node: $bytes bytes")
    }
    val large = stats.addedRanges.filter { it.second >= LARGE_ADD }
    println("  ${large.size} stored ranges of $LARGE_ADD bytes or more, ${large.sumOf { it.second.toLong() }} bytes in all")
    for ((start, length) in large.sortedByDescending { it.second }.take(10)) {
        println("    $length bytes at target offset $start")
    }
    println("wrote ${outFile.path} (${outFile.length()} bytes)")

    val check = rebuiltFile ?: File.createTempFile("bundle-delta-check", ".unity3d")
    try {
        BundleDelta.apply(outFile.inputStream(), primaryFile, secondaryFile, check)
        println("verified: applying the delta rebuilds the target data (${check.length()} byte bundle)")
    } finally {
        if (rebuiltFile == null) check.delete()
    }
}

private const val LARGE_ADD = 1024

private fun readData(file: File) = UnityFsBundle(file).use(::readData)

private fun readData(bundle: UnityFsBundle): ByteArray {
    require(bundle.dataSize < Int.MAX_VALUE) { "${bundle.file.name} is too large" }
    return ByteArray(bundle.dataSize.toInt()).also { bundle.read(0, it, 0, it.size) }
}

/** The two source data streams, addressed as one: primary first, then secondary. */
private class Sources(val primary: ByteArray, val secondary: ByteArray) {
    val size = primary.size.toLong() + secondary.size

    operator fun get(position: Long): Byte =
        if (position < primary.size) primary[position.toInt()] else secondary[(position - primary.size).toInt()]

    /** The array holding [position] and the index in it, or null if [length] bytes cross the boundary. */
    fun locate(position: Long, length: Int): Pair<ByteArray, Int>? = when {
        position + length <= primary.size -> primary to position.toInt()
        position >= primary.size -> secondary to (position - primary.size).toInt()
        else -> null
    }
}

private class Stats {
    var copied = 0L
    var copies = 0
    var added = 0L
    var adds = 0
    val addedRanges = mutableListOf<Pair<Long, Int>>()

    fun addedPerNode(nodes: List<Pair<String, Long>>): List<Pair<String, Long>> {
        val sorted = nodes.sortedBy { it.second }
        val totals = LinkedHashMap<String, Long>()
        for ((start, length) in addedRanges) {
            val node = sorted.lastOrNull { it.second <= start }?.first ?: "?"
            totals[node] = (totals[node] ?: 0) + length
        }
        return totals.entries.map { it.key to it.value }
    }
}

/**
 * Greedy matcher. Source windows of [WINDOW] bytes are indexed every [STEP] bytes, so any match
 * of at least WINDOW + STEP bytes is found by a hash lookup. After a match ends, the bytes that
 * follow at the same distance are tried first: when only a short field changed in between
 * (a rewritten reference, a new size), the copy resumes right after it.
 */
private class DeltaMatcher(private val sources: Sources, private val target: ByteArray) {
    private val table = IntArray(TABLE_SIZE)
    private val stats = Stats()
    private val targetLongs = ByteBuffer.wrap(target).order(ByteOrder.LITTLE_ENDIAN)
    private val primaryLongs = ByteBuffer.wrap(sources.primary).order(ByteOrder.LITTLE_ENDIAN)
    private val secondaryLongs = ByteBuffer.wrap(sources.secondary).order(ByteOrder.LITTLE_ENDIAN)

    fun run(out: DataOutputStream): Stats {
        index()

        var t = 0
        var pending = 0 // start of target bytes not yet emitted
        var cursor = 0L // source position after the last copy, as the format counts it
        var resumeSource = -1L // source position matching target[resumeTarget], after the last copy
        var resumeTarget = 0

        while (t + WINDOW <= target.size) {
            var source = -1L
            val distance = t - resumeTarget
            if (resumeSource >= 0 && distance <= RESUME_DISTANCE) {
                val s = resumeSource + distance
                if (s + RESUME_MIN <= sources.size && matches(t, s, RESUME_MIN)) source = s
            }
            if (source < 0) source = lookup(t)
            if (source < 0) {
                t++
                continue
            }

            var start = t
            var sourceStart = source
            while (start > pending && sourceStart > 0 && target[start - 1] == sources[sourceStart - 1]) {
                start--
                sourceStart--
            }
            var end = t
            var sourceEnd = source
            while (end < target.size && sourceEnd < sources.size && target[end] == sources[sourceEnd]) {
                end++
                sourceEnd++
            }

            if (start > pending) emitAdd(out, pending, start - pending)
            out.writeByte(BundleDelta.OP_COPY)
            BundleDelta.writeZigzag(out, sourceStart - cursor)
            BundleDelta.writeVarLong(out, (end - start).toLong())
            stats.copied += end - start
            stats.copies++

            cursor = sourceEnd
            resumeSource = sourceEnd
            resumeTarget = end
            pending = end
            t = end
        }
        if (target.size > pending) emitAdd(out, pending, target.size - pending)
        out.writeByte(BundleDelta.OP_END)
        out.flush()
        return stats
    }

    private fun emitAdd(out: DataOutputStream, start: Int, length: Int) {
        out.writeByte(BundleDelta.OP_ADD)
        BundleDelta.writeVarLong(out, length.toLong())
        out.write(target, start, length)
        stats.added += length
        stats.adds++
        stats.addedRanges += start.toLong() to length
    }

    private fun index() {
        var position = 0L
        while (position + WINDOW <= sources.size) {
            val located = sources.locate(position, WINDOW)
            if (located == null) {
                position += STEP
                continue
            }
            val (array, i) = located
            val buffer = if (array === sources.primary) primaryLongs else secondaryLongs
            var slot = slot(hash(buffer, i))
            for (probe in 0 until MAX_PROBES) {
                val entry = table[slot]
                if (entry == 0) {
                    table[slot] = (position / STEP).toInt() + 1
                    break
                }
                // Identical windows (long runs of zeros) are indexed once.
                if (matchesSource(array, i, (entry - 1).toLong() * STEP)) break
                slot = (slot + 1) and (TABLE_SIZE - 1)
            }
            position += STEP
        }
    }

    private fun lookup(t: Int): Long {
        var slot = slot(hash(targetLongs, t))
        for (probe in 0 until MAX_PROBES) {
            val entry = table[slot]
            if (entry == 0) return -1
            val candidate = (entry - 1).toLong() * STEP
            if (matches(t, candidate, WINDOW)) return candidate
            slot = (slot + 1) and (TABLE_SIZE - 1)
        }
        return -1
    }

    private fun matches(t: Int, source: Long, length: Int): Boolean {
        if (t + length > target.size) return false
        for (k in 0 until length) if (target[t + k] != sources[source + k]) return false
        return true
    }

    private fun matchesSource(array: ByteArray, i: Int, other: Long): Boolean {
        for (k in 0 until WINDOW) if (array[i + k] != sources[other + k]) return false
        return true
    }

    private fun hash(buffer: ByteBuffer, i: Int): Long =
        (buffer.getLong(i) * -0x61c8864680b583ebL) xor (buffer.getLong(i + 8) * -0x3d4d51c2d82b14b1L) xor
            (buffer.getLong(i + 16) * 0x27d4eb2f165667c5L) xor (buffer.getLong(i + 24) * -0x7a1435883d4d519dL)

    private fun slot(hash: Long) = ((hash xor (hash ushr 29)) ushr (64 - TABLE_BITS)).toInt()

    companion object {
        const val WINDOW = 32
        const val STEP = 32
        const val RESUME_DISTANCE = 64
        const val RESUME_MIN = 8
        const val MAX_PROBES = 32
        const val TABLE_BITS = 26
        const val TABLE_SIZE = 1 shl TABLE_BITS
    }
}
