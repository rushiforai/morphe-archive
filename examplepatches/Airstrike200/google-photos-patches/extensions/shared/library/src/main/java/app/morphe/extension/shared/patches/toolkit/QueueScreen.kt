package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState
import java.util.Locale

/** One filter pill as drawn: its text with the count and whether it is the selected one. */
internal data class PillView(val pill: Pill, val label: String, val selected: Boolean)

/** A footer button the queue offers, listed in the order they are drawn. */
internal sealed interface FooterAction {
    data object RetryFailed : FooterAction

    data class Control(val control: QueueControl) : FooterAction
}

/** Everything the queue dialog shows that follows from the session, as plain values. */
internal data class QueueScreen(
    val subtitle: String,
    val summary: String,
    val progressPermille: Int,
    val pills: List<PillView>,
    val footer: List<FooterAction>,
    val hubRemaining: Int,
    val hubPaused: Boolean,
) {
    companion object {
        private const val PROGRESS_SCALE = 1000L
        private const val MIN_SPEED_MBS = 0.1

        @JvmStatic
        fun forSession(snap: ExportSessionLedger.SessionSnapshot, selected: Pill): QueueScreen {
            val remaining = snap.pendingCount + snap.activeCount
            val paused = snap.state == SessionState.PAUSED && remaining > 0
            val running = snap.state == SessionState.RUNNING && remaining > 0
            return QueueScreen(
                subtitle = "${stateLabel(snap)} • ${snap.totalCount} total items",
                summary = summary(snap),
                progressPermille =
                    minOf(
                            PROGRESS_SCALE,
                            snap.downloadedBytes * PROGRESS_SCALE /
                                maxOf(1L, snap.totalEstimatedBytes),
                        )
                        .toInt(),
                pills = pills(snap, selected),
                footer = footer(snap),
                hubRemaining = if (running || paused) remaining else 0,
                hubPaused = paused,
            )
        }

        private fun stateLabel(snap: ExportSessionLedger.SessionSnapshot): String =
            when (snap.state) {
                SessionState.RUNNING -> snap.statusNote.ifEmpty { "Downloading" }
                SessionState.PAUSED -> "Paused"
                SessionState.COMPLETED ->
                    snap.statusNote.takeIf { it.isNotEmpty() && snap.activeCount > 0 }
                        ?: "Completed"
                SessionState.IDLE,
                SessionState.CANCELLED -> if (snap.totalCount == 0) "Idle" else "Cancelled"
            }

        private fun summary(snap: ExportSessionLedger.SessionSnapshot): String {
            val speed = speedLabel(snap.speedMBs)
            val eta = etaLabel(ExportText.formatEta(snap.etaSeconds))
            return "${snap.activeCount} active • ${snap.pendingCount} pending • ${snap.doneCount} done • " +
                "${snap.failedCount} failed\n" +
                "${ExportText.formatBytes(snap.downloadedBytes)} / " +
                "${ExportText.formatBytes(snap.totalEstimatedBytes)}$speed$eta"
        }

        private fun speedLabel(speedMBs: Double): String {
            if (speedMBs < MIN_SPEED_MBS) {
                return ""
            }
            return String.format(Locale.US, " • %.1f MB/s", speedMBs)
        }

        private fun etaLabel(eta: String): String {
            if (eta.isEmpty()) {
                return ""
            }
            return " • $eta"
        }

        private fun pills(
            snap: ExportSessionLedger.SessionSnapshot,
            selected: Pill,
        ): List<PillView> =
            Pill.entries.map { pill ->
                val count =
                    when (pill) {
                        Pill.ALL -> snap.totalCount
                        Pill.ACTIVE -> snap.activeCount
                        Pill.PENDING -> snap.pendingCount
                        Pill.DONE -> snap.doneCount
                        Pill.FAILED -> snap.failedCount
                    }
                PillView(pill, "${pill.label} ($count)", pill == selected)
            }

        // Retry is not offered while the run is going; the queue controls follow QueueControls.
        private fun footer(snap: ExportSessionLedger.SessionSnapshot): List<FooterAction> {
            val retry =
                if (snap.failedCount + snap.notCarriedCount > 0 && snap.state != SessionState.RUNNING) {
                    listOf(FooterAction.RetryFailed)
                } else {
                    emptyList()
                }
            val offered = QueueControls.available(snap)
            return retry + QueueControl.entries.filter { it in offered }.map(FooterAction::Control)
        }
    }
}
