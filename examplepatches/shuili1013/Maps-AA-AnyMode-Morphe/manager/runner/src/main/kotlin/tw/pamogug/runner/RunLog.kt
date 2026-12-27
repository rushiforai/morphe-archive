package tw.pamogug.runner

import java.io.File
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * The log of one run, made to be shared: it names the phone model and Maps version, but no account,
 * location, language, file name of the user or key. Written through at once, as the process may be killed.
 */
internal class RunLog(file: File) {
    private val started = System.nanoTime()
    private val out = file.also { it.parentFile?.mkdirs() }.outputStream()
    @Volatile private var secrets = emptyList<String>()

    /** Never to be written, whatever a library puts in a message. */
    fun hide(secret: String) { secrets = secrets + secret }

    @Synchronized
    fun line(text: String) {
        val clean = secrets.fold(text) { line, secret -> line.replace(secret, "***") }
        val seconds = (System.nanoTime() - started) / 1_000_000 / 1000.0
        runCatching { out.write("%8.3f  %s\n".format(java.util.Locale.ROOT, seconds, clean).toByteArray()) }
    }

    fun error(e: Throwable) = line(e.stackTraceToString())

    /** Takes in what the patcher logs, and nothing of it goes to logcat. */
    fun captureLibraries() {
        val root = Logger.getLogger("")
        root.handlers.forEach(root::removeHandler)
        root.addHandler(object : Handler() {
            init { level = Level.INFO }
            override fun publish(record: LogRecord) {
                if (!isLoggable(record)) return
                line("${record.level.name.first()} ${record.message}")
                record.thrown?.let(::error)
            }
            override fun flush() = Unit
            override fun close() = Unit
        })
    }
}
