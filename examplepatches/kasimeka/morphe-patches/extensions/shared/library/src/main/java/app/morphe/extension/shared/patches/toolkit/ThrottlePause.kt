package app.morphe.extension.shared.patches.toolkit

import java.util.concurrent.TimeUnit

/** How long one worker waits after Google's CDN throttles its download, before the item retries. */
internal object ThrottlePause {
    const val DEFAULT_PAUSE_MILLIS = 10_000L
    const val MAX_PAUSE_SECONDS = 300L

    /**
     * The server's delta-seconds Retry-After, capped at [MAX_PAUSE_SECONDS]; [DEFAULT_PAUSE_MILLIS]
     * when there is none or it is an HTTP date.
     */
    @JvmStatic
    fun millis(retryAfterHeader: String?): Long =
        retryAfterHeader
            ?.trim()
            ?.toLongOrNull()
            ?.takeIf { it > 0L }
            ?.let { TimeUnit.SECONDS.toMillis(minOf(it, MAX_PAUSE_SECONDS)) }
            ?: DEFAULT_PAUSE_MILLIS
}
