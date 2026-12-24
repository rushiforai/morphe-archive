package app.morphe.extension.shared.patches.toolkit

import app.morphe.extension.shared.patches.toolkit.ExportSessionLedger.SessionState

/** What the user can do with the queue: its downloads and its Safe Offload checks and trash. */
internal enum class QueueControl {
    PAUSE,
    RESUME,
    CANCEL,
}

internal object QueueControls {
    /**
     * The controls the queue offers in [state] with [remaining] items still downloading, waiting or
     * being checked and trashed. A completed export can still have Safe Offload work left.
     */
    @JvmStatic
    fun available(state: SessionState, remaining: Int): Set<QueueControl> =
        if (remaining <= 0) {
            emptySet()
        } else {
            when (state) {
                SessionState.RUNNING,
                SessionState.COMPLETED -> setOf(QueueControl.PAUSE, QueueControl.CANCEL)
                SessionState.PAUSED -> setOf(QueueControl.RESUME, QueueControl.CANCEL)
                SessionState.IDLE,
                SessionState.CANCELLED -> emptySet()
            }
        }

    @JvmStatic
    fun available(snap: ExportSessionLedger.SessionSnapshot): Set<QueueControl> =
        available(snap.state, snap.pendingCount + snap.activeCount)

    /** The service intent action for [control]; notifications posted by older builds use them. */
    @JvmStatic
    fun action(control: QueueControl): String =
        when (control) {
            QueueControl.PAUSE -> "app.morphe.toolkit.ACTION_PAUSE_EXPORT"
            QueueControl.RESUME -> "app.morphe.toolkit.ACTION_RESUME_EXPORT"
            QueueControl.CANCEL -> "app.morphe.toolkit.ACTION_CANCEL_EXPORT"
        }

    /** The control a service intent asks for; null for any other action, such as a start. */
    @JvmStatic
    fun fromAction(action: String?): QueueControl? =
        QueueControl.entries.firstOrNull { action(it) == action }
}
