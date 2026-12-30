package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.Entry
import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind

/** Where each item of a saved queue goes when a run starts. */
internal data class RunPlan(
    /** Items that were mid-download when the last run stopped; they start again from pending. */
    val interrupted: List<Entry>,
    /**
     * Pending items for the single-slot large lane, the biggest first so stragglers don't finish
     * late.
     */
    val large: List<Entry>,
    val small: List<Entry>,
    /** Items whose re-upload check or trash had not finished, to be checked again. */
    val verifying: List<Entry>,
    /**
     * Copies saved but never handed over for their upload, because the last run ended in between.
     * Left out, their originals would go on using storage without a word.
     */
    val unsent: List<Entry>,
) {
    companion object {
        private val RESUMED_BY_VERIFIER = setOf(Kind.VERIFYING, Kind.CARRYING, Kind.TRASHING)

        @JvmStatic
        fun forEntries(entries: List<Entry>, deleteFromCloudAfter: Boolean): RunPlan {
            val toDownload = entries.filter {
                it.kind() == Kind.PENDING || it.kind() == Kind.ACTIVE
            }
            val verifying =
                if (deleteFromCloudAfter) {
                    entries.filter { it.kind() in RESUMED_BY_VERIFIER }
                } else {
                    emptyList()
                }
            return RunPlan(
                interrupted = entries.filter { it.kind() == Kind.ACTIVE },
                large = toDownload.filter { it.isLarge }.sortedByDescending { it.estimatedBytes() },
                small = toDownload.filterNot { it.isLarge },
                verifying = verifying,
                unsent = if (deleteFromCloudAfter) entries.filter(::isUnsent) else emptyList(),
            )
        }

        private fun isUnsent(entry: Entry): Boolean =
            entry.kind() == Kind.PUBLISHED && mayReupload(entry, entry.bytesDownloaded)

        /** Whether the saved copy of [savedBytes] stands for its original once it is uploaded. */
        @JvmStatic
        fun mayReupload(entry: Entry, savedBytes: Long): Boolean =
            entry.awaitsReupload() &&
                ItemPipelinePolicy.copyIsComplete(savedBytes, entry.item.sizeBytes)
    }
}
