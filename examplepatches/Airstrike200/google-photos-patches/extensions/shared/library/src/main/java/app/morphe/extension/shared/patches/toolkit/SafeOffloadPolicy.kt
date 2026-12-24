package app.morphe.extension.shared.patches.toolkit

/**
 * Pure decisions for Safe Offload: which uploads to request or withdraw, and which originals may be
 * trashed.
 */
internal object SafeOffloadPolicy {
    data class UploadPlan(val start: List<String>, val withdraw: List<String>)

    sealed interface RecheckSchedule {
        data object Stop : RecheckSchedule

        data class After(val delayMs: Long, val deadlineMs: Long) : RecheckSchedule
    }

    @JvmStatic
    fun recheckSchedule(
        phase: SessionPhase,
        pendingCount: Int,
        elapsedMs: Long,
        maxMs: Long,
        intervalMs: Long,
    ): RecheckSchedule =
        if (!SessionPhase.offloadMayRun(phase) || pendingCount <= 0 || elapsedMs >= maxMs) {
            RecheckSchedule.Stop
        } else {
            RecheckSchedule.After(intervalMs, intervalMs * 2)
        }

    /**
     * Photos recomputes backup progress over every requested item on each upload step, so thousands
     * of requests starve its uploader of database connections. Keep at most [window] requested. A
     * [stale] request is withdrawn so that the next pass asks for it again; it no longer counts as
     * requested.
     */
    @JvmStatic
    @JvmOverloads
    fun uploadPlan(
        states: Map<String, UploadState>,
        window: Int,
        stale: Collection<String> = emptyList(),
    ): UploadPlan {
        val stalled = stale.filter { states[it] == UploadState.REQUESTED }
        val requested =
            states.filterValues { it == UploadState.REQUESTED }.keys.filterNot(stalled::contains)
        val waiting =
            states
                .filterValues {
                    it == UploadState.NOT_QUEUED ||
                        it == UploadState.QUEUED ||
                        it == UploadState.FAILED
                }
                .keys
                .toList()
        return if (requested.size > window) {
            UploadPlan(emptyList(), stalled + requested.drop(window))
        } else {
            UploadPlan(waiting.take(window - requested.size), stalled)
        }
    }

    @JvmStatic
    fun mayTrashOriginal(
        reuploadVerified: Boolean,
        originalDedupKey: String,
        reuploadDedupKey: String?,
    ): Boolean =
        reuploadVerified && reuploadDedupKey != null && reuploadDedupKey != originalDedupKey
}
