package io.github.kvmy666.gboardplus.extension

import android.content.Context
import java.io.File

/**
 * Process-local log sink for the static Gboard+ extension.
 *
 * There is no Xposed channel here: the extension writes an append-only, bounded text file under
 * Gboard's own `filesDir` and mirrors each line to `android.util.Log` on the fixed `GboardPlus`
 * tag. Every entry point is best-effort; a logging failure must never reach Gboard.
 *
 * The sink is deliberately content-free: callers pass short facts (hook names, counts, class
 * names), never clipboard text, editor text, field contents, URIs or preference blobs.
 */
object GbpLog {
    const val TAG = "GboardPlus"

    /** Lines retained by the ring. */
    const val MAX_LINES = 200

    /** Longest single line, so one event cannot flood the device log or the file. */
    const val MAX_LINE_CHARS = 300

    @Volatile
    private var sink: File? = null

    private val seen = HashSet<String>()

    /** The per-device log path for [context]; created lazily by the first append. */
    @JvmStatic
    fun devicePath(context: Context): File =
        File(File(context.filesDir, "gboardplus"), "log.txt")

    /** Point the process sink at a device context. Called once by [GbpRuntime] after the gate. */
    @JvmStatic
    fun init(context: Context) {
        sink = devicePath(context)
    }

    /** Point the sink at an explicit file. Used by the pure-JVM tests. */
    @JvmStatic
    fun init(file: File) {
        sink = file
    }

    /**
     * Emit [event] at most once per process for [key]. Returns true only for the first call.
     * This is how the lifecycle hooks avoid per-selection chatter.
     */
    @JvmStatic
    @Synchronized
    fun once(key: String, event: String): Boolean {
        if (!seen.add(key)) return false
        write(event)
        return true
    }

    /** Emit [event] unconditionally. Callers still keep this event-driven, never per selection. */
    @JvmStatic
    fun log(event: String) {
        write(event)
    }

    /**
     * Append one sanitized line to [file] and trim the file to the newest [maxLines] lines when it
     * grows past the cap. The cap rewrite uses a temp file plus rename so a partial write cannot
     * truncate the history.
     *
     * Never throws: an unwritable path (or a filesystem that refuses the rename) is swallowed.
     */
    @JvmStatic
    @Synchronized
    fun appendLine(file: File, line: String, maxLines: Int = MAX_LINES) {
        try {
            val clean = sanitize(line)
            val target = file.absoluteFile
            val dir = target.parentFile
            if (dir != null && !dir.exists()) dir.mkdirs()
            target.appendText(clean + "\n")

            if (maxLines <= 0) return
            val lines = target.readLines()
            if (lines.size <= maxLines) return

            val retained = lines.takeLast(maxLines)
            val content = retained.joinToString(separator = "\n", postfix = "\n")
            val tmp = File(dir, target.name + ".tmp")
            tmp.writeText(content)
            if (!tmp.renameTo(target)) {
                target.writeText(content)
                tmp.delete()
            }
        } catch (_: Throwable) {
            // Never throw: the host keyboard must keep working even if logging cannot.
        }
    }

    private fun write(event: String) {
        val line = format(event)
        try {
            sink?.let { appendLine(it, line) }
        } catch (_: Throwable) {
            // Best effort.
        }
        try {
            android.util.Log.d(TAG, line)
        } catch (_: Throwable) {
            // The platform logger may be absent or unmocked; the file sink still ran.
        }
    }

    private fun format(event: String): String {
        val pid = try {
            android.os.Process.myPid()
        } catch (_: Throwable) {
            0
        }
        return "${System.currentTimeMillis()} pid=$pid $event"
    }

    private fun sanitize(raw: String): String {
        val flat = raw
            .replace('\r', ' ')
            .replace('\n', ' ')
            .replace('\t', ' ')
        return if (flat.length > MAX_LINE_CHARS) flat.substring(0, MAX_LINE_CHARS) else flat
    }
}
