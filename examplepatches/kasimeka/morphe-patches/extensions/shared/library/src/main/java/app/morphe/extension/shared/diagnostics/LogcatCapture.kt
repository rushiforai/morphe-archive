package app.morphe.extension.shared.diagnostics

import android.os.Process

/** Streams this process's relevant logcat lines to a callback on a daemon thread. */
internal object LogcatCapture {
    private const val TAG = "MorpheDiagnostics"

    fun start(onLine: (String) -> Unit) {
        Thread({ capture(onLine) }, "Morphe-LogcatReader")
            .apply {
                isDaemon = true
                priority = Thread.MIN_PRIORITY
            }
            .start()
    }

    private fun capture(onLine: (String) -> Unit) {
        val command = listOf("logcat", "-v", "time", "--pid=${Process.myPid()}")
        runCatching {
                val process = ProcessBuilder(command).redirectErrorStream(true).start()
                try {
                    process.inputStream.bufferedReader().useLines { lines ->
                        lines.filter(::isRelevantLogcatLine).forEach(onLine)
                    }
                } finally {
                    process.destroy()
                }
            }
            .onFailure { SafeLog.d(TAG, "Logcat capture completed or unavailable: ${it.message}") }
    }
}
