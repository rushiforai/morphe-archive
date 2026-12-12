package app.morphe.extension.shared.patches.toolkit

/** A cloud row's standing, from its state and trash timestamp. */
internal enum class RowStanding {
    ACTIVE,
    TRASHED,
    OTHER;

    companion object {
        private const val STATE_ACTIVE = 0
        private const val STATE_TRASHED = 2

        /** [trashTimestamp] is 0 when the row has none. */
        @JvmStatic
        fun fromRow(state: Int, trashTimestamp: Long): RowStanding =
            when {
                state == STATE_TRASHED || trashTimestamp > 0L -> TRASHED
                state == STATE_ACTIVE -> ACTIVE
                else -> OTHER
            }
    }
}

/** Whether a cloud row is the library's or an album's. */
internal enum class RowPlace {
    LIBRARY,
    ALBUM,
}

/** One cloud row read for an original: its server [keys], dedup key, standing and place. */
internal data class RemoteRow(
    val keys: Set<String>,
    val dedupKey: String,
    val status: RowStanding,
    val place: RowPlace,
)

/** Where an original's cloud rows put it. */
internal enum class CloudOriginal {
    ACTIVE,
    TRASHED,
    ABSENT,
}

internal object OriginalRows {
    /**
     * An active library row with the original's dedup key keeps it in the library, whatever other
     * rows say; an album row does not, as it outlives the original's trash. Otherwise the original
     * is trashed only when its own [row] is: a trashed duplicate, album or stale row sharing the
     * dedup key is not the original.
     */
    @JvmStatic
    fun classify(dedupKey: String, row: OriginalRow, rows: List<RemoteRow>): CloudOriginal =
        when {
            rows.any {
                it.place == RowPlace.LIBRARY &&
                    it.dedupKey == dedupKey &&
                    it.status == RowStanding.ACTIVE
            } -> CloudOriginal.ACTIVE
            rows.any { isOriginal(dedupKey, row, it) && it.status == RowStanding.TRASHED } ->
                CloudOriginal.TRASHED
            else -> CloudOriginal.ABSENT
        }

    private fun isOriginal(dedupKey: String, row: OriginalRow, candidate: RemoteRow): Boolean =
        when (row) {
            is OriginalRow.Server -> row.key in candidate.keys
            OriginalRow.ByDedupKey ->
                candidate.place == RowPlace.LIBRARY && candidate.dedupKey == dedupKey
        }
}
