package dev.rea.morphe.patches.common

internal interface PlannedPatch {
    fun materialize(): ByteArray
}

internal data class PatchRange(val start: Int, val endExclusive: Int) {
    fun intersects(other: PatchRange): Boolean =
        maxOf(start, other.start) < minOf(endExclusive, other.endExclusive)
}

internal class PatchWrite(
    val offset: Int,
    val original: ByteArray,
    val replacement: ByteArray,
    val label: String,
    val mismatchMessage: () -> String,
)

internal class PatchPlan(
    input: ByteArray,
    private val artifact: String,
    planned: Sequence<PatchWrite>,
    reserved: List<PatchRange> = emptyList(),
) {
    private val snapshot = input.copyOf()
    private val writes: List<Write>

    init {
        val reservations = reserved.toList()
        require(reservations.all {
            it.start >= 0 && it.start <= it.endExclusive && it.endExclusive <= snapshot.size
        }) { "$artifact: reserved range out of bounds" }
        writes = planned.map { site ->
            require(site.original.isNotEmpty() && site.original.size == site.replacement.size) {
                "$artifact: ${site.label} patch width mismatch"
            }
            require(site.offset >= 0 && site.offset <= snapshot.size - site.original.size) {
                "$artifact: ${site.label} patch range out of bounds"
            }
            val range = PatchRange(site.offset, site.offset + site.original.size)
            val write = Write(range, site.original.copyOf(), site.replacement.copyOf(), site.label)
            require(write.matches(snapshot), site.mismatchMessage)
            require(reservations.none(range::intersects)) {
                "$artifact: ${site.label} patch intersects reserved bytes"
            }
            write
        }.sortedBy { it.range.start }.toList()
        for (index in 1 until writes.size) {
            val previous = writes[index - 1]
            val current = writes[index]
            require(!previous.range.intersects(current.range)) {
                "$artifact: overlapping patches ${previous.label} and ${current.label}"
            }
        }
    }

    fun intersectsWrite(range: PatchRange): Boolean = writes.any { range.intersects(it.range) }

    fun apply(): ByteArray {
        for (write in writes) {
            require(write.matches(snapshot)) {
                "$artifact: ${write.label} precondition mismatch at ${write.range.start}"
            }
        }
        val output = snapshot.copyOf()
        for (write in writes) {
            write.replacement.copyInto(output, write.range.start)
        }
        return output
    }

    private data class Write(
        val range: PatchRange,
        val original: ByteArray,
        val replacement: ByteArray,
        val label: String,
    ) {
        fun matches(data: ByteArray): Boolean =
            original.indices.all { data[range.start + it] == original[it] }
    }
}
