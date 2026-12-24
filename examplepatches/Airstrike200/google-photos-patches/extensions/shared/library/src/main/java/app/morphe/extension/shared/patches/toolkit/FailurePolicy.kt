package app.morphe.extension.shared.patches.toolkit

/** What to do with an item whose download just failed. */
internal enum class FailureAction {
    WAIT_FOR_CONNECTION,
    RETRY,
    FAIL,
}

internal object FailurePolicy {
    /**
     * A dropped connection waits and requeues without using a retry. Any other error retries until
     * the item's retries run out and then fails it. A stop request fails what it interrupts, since
     * the caller handles a clean stop before it gets here.
     */
    @JvmStatic
    fun decide(
        transient: Boolean,
        retryCount: Int,
        maxRetries: Int,
        stopRequested: Boolean,
    ): FailureAction =
        when {
            stopRequested -> FailureAction.FAIL
            transient -> FailureAction.WAIT_FOR_CONNECTION
            retryCount < maxRetries -> FailureAction.RETRY
            else -> FailureAction.FAIL
        }
}
