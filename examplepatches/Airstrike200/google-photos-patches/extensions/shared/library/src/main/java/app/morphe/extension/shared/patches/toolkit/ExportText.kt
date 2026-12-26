package app.morphe.extension.shared.patches.toolkit

import java.util.Locale

/** The title, one-line summary and expanded text of an export notification. */
internal data class NotificationText(val title: String, val summary: String, val expanded: String)

/**
 * Plain-language text for an export: sizes, time left and the notification, without any worker
 * telemetry.
 */
internal object ExportText {
    private const val KB = 1024L
    private const val MB = KB * 1024L
    private const val GB = MB * 1024L
    private const val SECONDS_PER_MINUTE = 60L
    private const val SECONDS_PER_HOUR = 3600L
    private const val MIN_SPEED_MBS = 0.1
    private const val LARGE_ACTIVE_BYTES = 10L * MB
    private const val MAX_ACTIVE_LINES = 3
    private const val PERCENT = 100L
    private const val MAX_NAME_CHARS = 28
    private const val NAME_HEAD_CHARS = 13
    private const val NAME_TAIL_CHARS = 12

    @JvmStatic
    fun formatBytes(bytes: Long): String =
        when {
            bytes >= GB -> String.format(Locale.US, "%.1f GB", bytes / GB.toDouble())
            bytes >= MB -> String.format(Locale.US, "%.1f MB", bytes / MB.toDouble())
            bytes >= KB -> String.format(Locale.US, "%d KB", bytes / KB)
            else -> "$bytes B"
        }

    /** The toast when a run ends with nothing failed. */
    @JvmStatic
    fun finished(safeOffload: Boolean, doneCount: Int, trashedCount: Int): String =
        if (safeOffload) {
            "Safe Offload complete: exported $doneCount item(s); moved $trashedCount original(s) " +
                "to the Photos trash."
        } else {
            "Exported $doneCount item(s) to Pictures/GooglePhotos_Export"
        }

    /** The notification when a run ends: what was done, and how many failed. */
    @JvmStatic
    fun finishedNotification(snap: ExportSessionLedger.SessionSnapshot): NotificationText {
        val kind = if (snap.deleteFromCloudAfter) "Safe Offload" else "Export"
        // Uploads that take longer than the run waits are finished in the background.
        val left = snap.pendingCount + snap.activeCount
        val title =
            when {
                left > 0 && snap.statusNote.isNotEmpty() -> "${snap.statusNote} • $left left"
                left > 0 -> "$kind • $left left to finish in the background"
                snap.failedCount == 0 -> "$kind complete"
                else -> "$kind finished with errors"
            }
        val parts = buildList {
            add("${snap.doneCount} exported")
            if (snap.deleteFromCloudAfter) {
                add("${snap.trashedCount} original(s) moved to the Photos trash")
            }
            if (snap.failedCount > 0) {
                add("${snap.failedCount} failed")
            }
        }
        val summary = parts.joinToString(", ")
        return NotificationText(title, summary, summary)
    }

    /** One line for the item downloading now: its name, bytes so far, and percent when known. */
    @JvmStatic
    fun activeDetail(filename: String, downloadedBytes: Long, totalBytes: Long): String {
        val progress =
            if (totalBytes > 0L) {
                val percent = minOf(PERCENT, downloadedBytes * PERCENT / totalBytes)
                " / ${formatBytes(totalBytes)} ($percent%)"
            } else {
                ""
            }
        return "$filename • ${formatBytes(downloadedBytes)}$progress"
    }

    @JvmStatic
    fun formatEta(etaSeconds: Long): String =
        when {
            etaSeconds <= 0L -> ""
            etaSeconds >= SECONDS_PER_HOUR ->
                "~${etaSeconds / SECONDS_PER_HOUR}h " +
                    "${etaSeconds % SECONDS_PER_HOUR / SECONDS_PER_MINUTE}m left"
            etaSeconds >= SECONDS_PER_MINUTE -> "~${etaSeconds / SECONDS_PER_MINUTE}m left"
            else -> "~${etaSeconds}s left"
        }

    @JvmStatic
    fun notification(snap: ExportSessionLedger.SessionSnapshot): NotificationText {
        val speed = speedLabel(snap.speedMBs)
        val eta = formatEta(snap.etaSeconds)
        val progress =
            "${snap.doneCount} / ${snap.totalCount} " +
                "(${formatBytes(snap.downloadedBytes)} / ${formatBytes(snap.totalEstimatedBytes)})"
        return NotificationText(
            title = title(snap, speed),
            summary = progress + if (eta.isEmpty()) "" else " • $eta",
            expanded = expanded(snap, progress, speed, eta),
        )
    }

    private fun speedLabel(speedMBs: Double): String =
        if (speedMBs >= MIN_SPEED_MBS) String.format(Locale.US, "%.1f MB/s", speedMBs) else ""

    private fun title(snap: ExportSessionLedger.SessionSnapshot, speed: String): String {
        val remaining = snap.pendingCount + snap.activeCount
        return when {
            snap.state == ExportSessionLedger.SessionState.PAUSED ->
                "Export paused • $remaining left"
            snap.statusNote.isNotEmpty() -> "${snap.statusNote} • $remaining left"
            else -> runningTitle(snap, remaining, speed)
        }
    }

    private fun runningTitle(
        snap: ExportSessionLedger.SessionSnapshot,
        remaining: Int,
        speed: String,
    ): String {
        val prefix = if (snap.deleteFromCloudAfter) "Safe Offload" else "Downloading"
        val failed = if (snap.failedCount > 0) " • ${snap.failedCount} failed" else ""
        return "$prefix • $remaining left${if (speed.isEmpty()) "" else " • $speed"}$failed"
    }

    private fun expanded(
        snap: ExportSessionLedger.SessionSnapshot,
        progress: String,
        speed: String,
        eta: String,
    ): String {
        val lines = mutableListOf("Progress: $progress")
        if (speed.isNotEmpty() || eta.isNotEmpty()) {
            lines +=
                "Speed: ${speed.ifEmpty { "Measuring..." }}${if (eta.isEmpty()) "" else " • $eta"}"
        }
        if (snap.deleteFromCloudAfter && snap.trashedCount > 0) {
            lines += "Cloud freed: ${snap.trashedCount} items"
        }
        if (snap.statusNote.isNotEmpty()) {
            lines += "Status: ${snap.statusNote}"
        }
        lines +=
            snap.activeEntries
                .filter {
                    it.isLarge ||
                        it.totalBytes >= LARGE_ACTIVE_BYTES ||
                        snap.activeEntries.size == 1
                }
                .take(MAX_ACTIVE_LINES)
                .map(::activeLine)
        return lines.joinToString("\n")
    }

    private fun activeLine(entry: ExportSessionLedger.EntrySnapshot): String {
        val name = shortName(entry.filename)
        val done = formatBytes(entry.bytesDownloaded)
        if (entry.totalBytes <= 0L) {
            return "• $name • $done"
        }
        val percent = minOf(100L, entry.bytesDownloaded * 100L / entry.totalBytes)
        return "• $name • $done / ${formatBytes(entry.totalBytes)} ($percent%)"
    }

    private fun shortName(name: String): String =
        if (name.length > MAX_NAME_CHARS) {
            name.take(NAME_HEAD_CHARS) + "…" + name.takeLast(NAME_TAIL_CHARS)
        } else {
            name
        }
}
