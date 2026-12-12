package app.morphe.extension.shared.diagnostics

import android.util.Log

/** All extension logcat output is scrubbed before reaching Android's logger. */
@Suppress("FunctionMinLength") // android.util.Log's names, which many Java callers use
object SafeLog {
    @JvmStatic
    @JvmOverloads
    fun d(tag: String?, message: String?, error: Throwable? = null): Int =
        Log.d(tag, text(message, error))

    @JvmStatic
    @JvmOverloads
    fun i(tag: String?, message: String?, error: Throwable? = null): Int =
        Log.i(tag, text(message, error))

    @JvmStatic
    @JvmOverloads
    fun w(tag: String?, message: String?, error: Throwable? = null): Int =
        Log.w(tag, text(message, error))

    @JvmStatic
    @JvmOverloads
    fun e(tag: String?, message: String?, error: Throwable? = null): Int =
        Log.e(tag, text(message, error))

    private fun text(message: String?, error: Throwable?): String {
        val base = message.orEmpty()
        val full = if (error == null) base else base + "\n" + Log.getStackTraceString(error)
        return DiagnosticRedactor.sanitize(full).orEmpty()
    }
}
