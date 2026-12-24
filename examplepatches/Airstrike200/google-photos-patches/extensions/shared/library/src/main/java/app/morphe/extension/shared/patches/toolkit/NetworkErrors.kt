package app.morphe.extension.shared.patches.toolkit

import java.io.EOFException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Tells a dropped connection, worth waiting out and retrying, from a failure that is not. */
internal object NetworkErrors {
    private val transientTypes =
        listOf(
            UnknownHostException::class.java,
            ConnectException::class.java,
            NoRouteToHostException::class.java,
            SocketTimeoutException::class.java,
            SocketException::class.java,
            EOFException::class.java,
            SSLException::class.java,
        )

    private val transientMessages =
        listOf(
            "No address associated with hostname",
            "Connection refused",
            "Network unreachable",
            "Connection reset",
            "Broken pipe",
            "Software caused connection abort",
            "Failed to connect to",
            "timed out",
        )

    /** True when the error, or anything in its cause chain, looks like a dropped connection. */
    @JvmStatic
    fun isTransient(error: Throwable?): Boolean =
        generateSequence(error) { it.cause }
            .any { cause ->
                transientTypes.any { it.isInstance(cause) } ||
                    cause.message?.let { message -> transientMessages.any(message::contains) } ==
                        true
            }
}
