package app.morphe.extension.shared.patches.toolkit

/**
 * Watches upload requests Photos has not turned into an upload. A request that still has no backup
 * item after [staleAfterMs] is stale: it may be withdrawn and made again, at most [maxRetries]
 * times per key. A request left over from an earlier run, or one Photos cannot match to an indexed
 * file, is cleared this way instead of waiting for ever.
 */
internal class StaleRequests(
    private val staleAfterMs: Long = STALE_AFTER_MS,
    private val maxRetries: Int = MAX_RETRIES,
) {
    private val firstSeen = HashMap<String, Long>()
    private val retries = HashMap<String, Int>()

    /** The requested keys that have waited [staleAfterMs] and still have retries left. */
    @Synchronized
    fun due(states: Map<String, UploadState>, nowMs: Long): List<String> {
        firstSeen.keys.retainAll { states[it] == UploadState.REQUESTED }
        return states
            .filterValues { it == UploadState.REQUESTED }
            .keys
            .filter { key ->
                val since = firstSeen.getOrPut(key) { nowMs }
                nowMs - since >= staleAfterMs && retriesOf(key) < maxRetries
            }
    }

    /** Records that [keys] were withdrawn, so they count from their new request. */
    @Synchronized
    fun withdrawn(keys: Collection<String>) {
        keys.forEach { key ->
            firstSeen.remove(key)
            retries[key] = retriesOf(key) + 1
        }
    }

    /** The requested keys that waited [staleAfterMs] again after their last retry. */
    @Synchronized
    fun stuck(states: Map<String, UploadState>, nowMs: Long): List<String> =
        states
            .filterValues { it == UploadState.REQUESTED }
            .keys
            .filter { key ->
                val since = firstSeen[key]
                since != null && nowMs - since >= staleAfterMs && retriesOf(key) >= maxRetries
            }

    @Synchronized
    fun clear() {
        firstSeen.clear()
        retries.clear()
    }

    private fun retriesOf(key: String): Int = retries[key] ?: 0

    companion object {
        const val STALE_AFTER_MS = 5L * 60L * 1000L
        const val MAX_RETRIES = 3
    }
}
