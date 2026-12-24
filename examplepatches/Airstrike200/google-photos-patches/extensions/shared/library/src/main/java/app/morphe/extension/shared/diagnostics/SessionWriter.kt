package app.morphe.extension.shared.diagnostics

import java.io.BufferedWriter
import java.io.File
import java.io.FileWriter
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

private const val TAG = "MorpheDiagnostics"
private const val HALT_NOTICE =
    "--- [Morphe Diagnostics: Session file size limit reached. " +
        "Log persistence halted for this session] ---"

/** When a written line reaches the disk. */
internal enum class Flush {
    /** At once, in case the process dies next. */
    NOW,

    /** Once no more lines are waiting. */
    BATCHED,
}

/**
 * Appends lines to the session file on one background thread. Lines beyond [maxPending] waiting
 * writes are dropped, and writing stops for good once the file reaches [maxChars].
 */
internal class SessionWriter(private val maxChars: Long, maxPending: Int) {
    private sealed interface Sink {
        data object Closed : Sink

        /** [written] counts characters, so the size limit is approximate. */
        class Open(val file: File, val writer: BufferedWriter, var written: Long) : Sink

        data object Halted : Sink
    }

    private val executor =
        ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            LinkedBlockingQueue(maxPending),
            { task ->
                Thread(task, "Morphe-SessionWriter").apply {
                    isDaemon = true
                    priority = Thread.MIN_PRIORITY
                }
            },
            ThreadPoolExecutor.DiscardPolicy(),
        )

    // Written only on the executor's thread; read by callers to stop queueing once halted.
    @Volatile private var sink: Sink = Sink.Closed

    fun append(file: File, line: String, flush: Flush) {
        if (sink == Sink.Halted) {
            return
        }
        executor.execute {
            runCatching { write(file, line, flush) }
                .onFailure {
                    SafeLog.w(TAG, "Session write failed", it)
                    close(Sink.Closed)
                }
        }
    }

    private fun write(file: File, line: String, flush: Flush) {
        val open = openFor(file) ?: return
        if (open.written >= maxChars) {
            open.writer.write(HALT_NOTICE)
            open.writer.newLine()
            close(Sink.Halted)
            return
        }
        open.writer.write(line)
        open.writer.newLine()
        open.written += line.length + 1
        if (flush == Flush.NOW || executor.queue.isEmpty()) {
            open.writer.flush()
        }
    }

    private fun openFor(file: File): Sink.Open? =
        when (val current = sink) {
            Sink.Halted -> null
            is Sink.Open ->
                if (current.file == file) {
                    current
                } else {
                    close(Sink.Closed)
                    open(file)
                }
            Sink.Closed -> open(file)
        }

    private fun open(file: File): Sink.Open =
        Sink.Open(file, BufferedWriter(FileWriter(file, true)), file.length()).also { sink = it }

    private fun close(next: Sink) {
        (sink as? Sink.Open)?.let { runCatching { it.writer.close() } }
        sink = next
    }
}
