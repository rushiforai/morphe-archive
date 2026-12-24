package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ItemStateMachine.Kind

/** Colour role of a queue row's status line; the view maps each role to a theme colour. */
internal enum class RowTone {
    PRIMARY,
    SECONDARY,
    SUCCESS,
    DANGER,
}

internal data class RowStatus(val text: String, val tone: RowTone)

/** What a queue row says about one item. */
internal object QueueRowStatus {
    @JvmStatic
    fun describe(item: ExportSessionLedger.EntrySnapshot): RowStatus =
        when (item.kind) {
            Kind.ACTIVE -> RowStatus(downloading(item), RowTone.PRIMARY)
            Kind.VERIFYING -> RowStatus(uploadLine(item.uploadState), RowTone.PRIMARY)
            Kind.CONFIRMED,
            Kind.CLEARED -> RowStatus("Uploaded • original to be trashed", RowTone.PRIMARY)
            Kind.CARRYING ->
                RowStatus(
                    "Uploaded • restoring ${LibraryStates.describe(item.missing)}",
                    RowTone.PRIMARY,
                )
            Kind.TRASHING -> RowStatus("Uploaded • trashing original", RowTone.PRIMARY)
            Kind.PUBLISHED -> RowStatus("Saved to device", RowTone.SUCCESS)
            Kind.TRASHED -> RowStatus("Uploaded • original trashed", RowTone.SUCCESS)
            Kind.ORIGINAL_GONE -> RowStatus("Uploaded • original already gone", RowTone.SUCCESS)
            Kind.COPY_DELETED -> RowStatus("Copy deleted • original kept", RowTone.DANGER)
            Kind.BOTH_GONE -> RowStatus("Deleted outside Morphe", RowTone.SECONDARY)
            Kind.NOT_CARRIED ->
                RowStatus(
                    "Copy saved • original kept (couldn't restore ${LibraryStates.describe(item.missing)})",
                    RowTone.DANGER,
                )
            Kind.FAILED -> RowStatus("Failed" + withMessage(": ", item.message), RowTone.DANGER)
            Kind.PENDING -> pending(item)
        }

    private fun pending(item: ExportSessionLedger.EntrySnapshot): RowStatus =
        if (item.bytesDownloaded > 0L) {
            RowStatus(
                "Paused (${ExportText.formatBytes(item.bytesDownloaded)} saved)" +
                    withMessage(" • ", item.message),
                RowTone.SECONDARY,
            )
        } else {
            RowStatus(item.message ?: "Queued", RowTone.SECONDARY)
        }

    private fun downloading(item: ExportSessionLedger.EntrySnapshot): String {
        val total = item.totalBytes
        val suffix =
            if (total > 0L) " (${minOf(100L, item.bytesDownloaded * 100L / total)}%)" else ""
        return "Downloading • ${ExportText.formatBytes(item.bytesDownloaded)}$suffix"
    }

    private fun uploadLine(state: UploadState): String =
        when (state) {
            UploadState.UNCHECKED -> "Checking upload…"
            UploadState.NOT_QUEUED -> "Not queued for upload"
            UploadState.REQUESTED -> "Uploading"
            UploadState.QUEUED -> "Queued for upload"
            UploadState.FAILED -> "Upload failed • original kept"
            UploadState.UPLOADED -> "Uploaded • verifying"
        }

    private fun withMessage(separator: String, message: String?): String =
        message?.let { separator + it }.orEmpty()
}
