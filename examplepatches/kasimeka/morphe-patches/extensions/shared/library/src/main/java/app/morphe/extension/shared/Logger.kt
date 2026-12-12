package app.morphe.extension.shared

import app.morphe.extension.shared.diagnostics.DiagnosticRedactor
import app.morphe.extension.shared.diagnostics.SafeLog
import app.morphe.extension.shared.diagnostics.SessionLogManager
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Morphe logger: writes to logcat and the diagnostics session log, tagged with the outer class name
 * of the calling code. Safe to call from any thread and before [Utils.setContext].
 */
object Logger {
    private const val TAG_PREFIX = "morphe: "

    /** Builds the message only when the message is actually logged. */
    fun interface LogMessage {
        fun buildMessageString(): String
    }

    private enum class LogLevel {
        INFO,
        ERROR,
    }

    // Each level has a one-argument overload, not a default argument, so Kotlin callers can pass
    // the message as a trailing lambda.

    @Suppress("UNUSED_PARAMETER", "UnusedParameter") // Kept for the many existing callers.
    @JvmStatic
    fun printDebug(message: LogMessage) {
        // Debug logging is off and has no setting, so the message is never built.
    }

    @Suppress("UNUSED_PARAMETER", "UnusedParameter") // Kept for the many existing callers.
    @JvmStatic
    fun printDebug(message: LogMessage, ex: Exception?) {
        // Debug logging is off and has no setting, so the message is never built.
    }

    @JvmStatic fun printInfo(message: LogMessage) = printInfo(message, null)

    @JvmStatic
    fun printInfo(message: LogMessage, ex: Exception?) {
        log(LogLevel.INFO, message, ex)
    }

    @JvmStatic fun printException(message: LogMessage) = printException(message, null)

    @JvmStatic
    fun printException(message: LogMessage, ex: Throwable?) {
        log(LogLevel.ERROR, message, ex)
    }

    private fun log(level: LogLevel, message: LogMessage, ex: Throwable?) {
        val className = outerClassSimpleName(message.javaClass.name)
        val raw = logText(message.buildMessageString(), ex)
        // Sanitized before every output.
        val text = DiagnosticRedactor.sanitize(raw) ?: raw
        runCatching { SessionLogManager.appendLog(className, level.name, text, null) }
        val tag = TAG_PREFIX + className
        when (level) {
            LogLevel.INFO -> SafeLog.i(tag, text)
            LogLevel.ERROR -> SafeLog.e(tag, text)
        }
    }

    private fun logText(message: String, ex: Throwable?): String {
        if (ex == null) {
            return message
        }
        val exceptionLine = ex.message?.let { "\nException: $it" }.orEmpty()
        val trace = StringWriter().also { ex.printStackTrace(PrintWriter(it)) }
        return "$message$exceptionLine\n$trace"
    }

    private fun outerClassSimpleName(className: String): String =
        // com.a.View, com.a.View$Inner and com.a.View$$ExternalSyntheticLambda0 all log as View.
        className.substringAfterLast('.').substringBefore('$')
}
