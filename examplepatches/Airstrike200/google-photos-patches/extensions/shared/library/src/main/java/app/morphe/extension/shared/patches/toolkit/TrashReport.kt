package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem

/** Items of a chunk Photos could not load, and why; they are neither trashed nor counted. */
internal data class Missed(val items: Int, val reason: String)

/** What became of one chunk of a trash request. */
internal sealed interface ChunkOutcome {
    val requested: Int

    /** Photos accepted [items] for the server trash; [missed] were left out of the request. */
    data class Trashed(val items: List<MediaItem>, val missed: Missed?) : ChunkOutcome {
        override val requested: Int
            get() = items.size + (missed?.items ?: 0)
    }

    data class Failed(override val requested: Int, val reason: String) : ChunkOutcome
}

internal fun ChunkOutcome.summary(): String =
    when (this) {
        is ChunkOutcome.Trashed ->
            "trashed ${items.size} of $requested" + (missed?.let { "; missed: ${it.reason}" } ?: "")
        is ChunkOutcome.Failed -> "failed $requested: $reason"
    }

/** The outcome of a whole trash request, chunk by chunk. */
internal class TrashReport(val chunks: List<ChunkOutcome>) {
    val anyTrashed: Boolean
        get() = chunks.any { it is ChunkOutcome.Trashed }

    /** The items Photos accepted for the server trash; nothing else was sent. */
    val trashedItems: List<MediaItem>
        get() = chunks.filterIsInstance<ChunkOutcome.Trashed>().flatMap { it.items }

    val requested: Int
        get() = chunks.sumOf { it.requested }

    /** The distinct reasons items were not trashed. */
    val failures: List<String>
        get() =
            chunks
                .mapNotNull { chunk ->
                    when (chunk) {
                        is ChunkOutcome.Trashed -> chunk.missed?.reason
                        is ChunkOutcome.Failed -> chunk.reason
                    }
                }
                .distinct()

    fun summary(): String {
        val succeeded = chunks.count { it is ChunkOutcome.Trashed }
        val tail = if (failures.isEmpty()) "" else "; failures: ${failures.joinToString("; ")}"
        return "trashed ${trashedItems.size} of $requested items, " +
            "$succeeded/${chunks.size} chunks$tail"
    }
}
