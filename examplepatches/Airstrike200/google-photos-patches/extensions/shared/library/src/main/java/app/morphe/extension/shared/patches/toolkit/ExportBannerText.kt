package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState

/** What the banner says about an unfinished export, and whether it offers Resume. */
internal data class BannerLine(val text: String, val canResume: Boolean)

internal object ExportBannerText {
    /**
     * Null when the queue has nothing in progress: the same rule as its Pause, Resume and Cancel
     * controls, so a finished download with Safe Offload work left still counts.
     */
    @JvmStatic
    fun lineFor(
        state: SessionState,
        remaining: Int,
        downloadedBytes: Long,
        totalBytes: Long,
        note: String = "",
    ): BannerLine? {
        if (QueueControls.available(state, remaining).isEmpty()) {
            return null
        }
        val progress =
            "${ExportText.formatBytes(downloadedBytes)} / ${ExportText.formatBytes(totalBytes)}"
        return when (state) {
            SessionState.RUNNING -> {
                val doing = note.ifEmpty { "Downloading" }
                BannerLine("$doing • $progress ($remaining left)", false)
            }
            SessionState.PAUSED -> BannerLine("Paused • $remaining left", true)
            SessionState.COMPLETED -> {
                val doing = note.ifEmpty { "Freeing up storage" }
                BannerLine("$doing • $remaining uploading, checking or trashing", false)
            }
            SessionState.IDLE,
            SessionState.CANCELLED -> null
        }
    }
}
