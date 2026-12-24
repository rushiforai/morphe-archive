package app.morphe.extension.shared.patches.toolkit

/** Which items fit a batch, and when a download is complete. */
internal object ToolkitBatchPlanner {
    /** The picked item indices, their total size, and what was left out and why. */
    data class BatchSelection(
        @JvmField val selectedIndices: List<Int>,
        @JvmField val totalBytes: Long,
        @JvmField val skippedAlreadyDone: Int,
        @JvmField val skippedTooLarge: Int,
    )

    /**
     * Packs items in the given order without passing [budgetBytes], skipping ones already exported
     * and ones bigger than the whole budget.
     */
    @JvmStatic
    fun selectBatchIndices(
        itemSizes: LongArray?,
        skipAlreadyDone: BooleanArray?,
        budgetBytes: Long,
    ): BatchSelection {
        if (itemSizes == null || itemSizes.isEmpty() || budgetBytes <= 0L) {
            return BatchSelection(emptyList(), 0L, 0, 0)
        }
        val picked = ArrayList<Int>()
        var sum = 0L
        var alreadyDone = 0
        var tooLarge = 0
        for (i in itemSizes.indices) {
            val size = maxOf(0L, itemSizes[i])
            when {
                skipAlreadyDone?.getOrNull(i) == true -> {
                    alreadyDone++
                }
                size > budgetBytes -> {
                    tooLarge++
                }
                sum + size <= budgetBytes -> {
                    picked.add(i)
                    sum += size
                }
            }
        }
        return BatchSelection(picked, sum, alreadyDone, tooLarge)
    }

    /** The total length in a `Content-Range` header such as `bytes 0-999/1000`, if stated. */
    @JvmStatic
    fun parseContentRangeTotal(contentRangeHeader: String?): Long? {
        val tail = contentRangeHeader?.substringAfterLast('/', "")?.trim().orEmpty()
        return tail.toLongOrNull()?.takeIf { it > 0L }
    }

    /**
     * Done when the server's stated length is reached, or, with no stated length, at the end of the
     * stream; never with nothing written.
     */
    @JvmStatic
    fun isTransferComplete(totalWritten: Long, serverTotal: Long?): Boolean =
        totalWritten > 0L && (serverTotal == null || totalWritten >= serverTotal)
}
