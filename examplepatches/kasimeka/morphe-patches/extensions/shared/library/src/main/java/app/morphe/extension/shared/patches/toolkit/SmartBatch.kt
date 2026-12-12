package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem

/** The items a batch picked, and why others were left out. */
internal data class SmartBatchResult(
    @JvmField val items: List<MediaItem>,
    @JvmField val totalBytes: Long,
    @JvmField val skippedAlreadyDone: Int,
    @JvmField val skippedTooLarge: Int,
)

/** Picks, in order, the items that fit a byte budget, skipping what was already exported. */
internal object SmartBatch {
    /**
     * [alreadyExported] holds ledger item keys, as [ExportSessionLedger.buildItemKey] makes them.
     */
    @JvmStatic
    fun select(
        items: List<MediaItem>,
        budgetBytes: Long,
        alreadyExported: Set<String>,
    ): SmartBatchResult {
        if (items.isEmpty() || budgetBytes <= 0L) {
            return SmartBatchResult(emptyList(), 0L, 0, 0)
        }
        val sizes = LongArray(items.size) { sizeOf(items[it]) }
        val skipped =
            BooleanArray(items.size) {
                ExportSessionLedger.buildItemKey(items[it]) in alreadyExported
            }
        val picked = ToolkitBatchPlanner.selectBatchIndices(sizes, skipped, budgetBytes)
        return SmartBatchResult(
            picked.selectedIndices.map { items[it] },
            picked.totalBytes,
            picked.skippedAlreadyDone,
            picked.skippedTooLarge,
        )
    }

    private fun sizeOf(item: MediaItem): Long =
        if (item.sizeBytes > 0L) item.sizeBytes else maxOf(0L, item.quotaBytes)
}
