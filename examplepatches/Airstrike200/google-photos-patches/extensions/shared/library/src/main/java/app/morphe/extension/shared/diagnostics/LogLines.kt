package app.morphe.extension.shared.diagnostics

/** Which lines of a session log to show. */
internal enum class LogLevelFilter(val label: String) {
    ALL("All"),
    ERROR("Errors & Crashes"),
    WARN("Warnings"),
    INFO("Info"),
    MORPHE(MORPHE_WORD);

    fun matches(line: String): Boolean =
        when (this) {
            ALL -> true
            ERROR -> ERROR_MARKERS.any(line::contains)
            WARN -> WARN_MARKERS.any(line::contains)
            INFO -> INFO_MARKERS.any(line::contains)
            MORPHE -> MORPHE_MARKERS.any(line::contains)
        }
}

/** A level and a case-insensitive text query, applied to the body of a session log. */
internal data class LogFilter(
    val level: LogLevelFilter = LogLevelFilter.ALL,
    val query: String = "",
) {
    val isActive: Boolean
        get() = level != LogLevelFilter.ALL || query.isNotBlank()

    val description: String
        get() {
            val quoted = query.trim().takeIf { it.isNotEmpty() }?.let { "\"$it\"" }
            val levelLabel = level.label.takeIf { level != LogLevelFilter.ALL }
            return listOfNotNull(levelLabel, quoted).joinToString(" + ").ifEmpty { "All" }
        }
}

internal fun LogFilter.matches(line: String): Boolean {
    val needle = query.trim().lowercase()
    return level.matches(line) && (needle.isEmpty() || line.lowercase().contains(needle))
}

/** File formats a session can be shared or saved as. */
internal enum class ReportFormat(val extension: String, val mimeType: String) {
    LOG(".log", "text/plain"),
    MARKDOWN(".md", "text/markdown"),
}

private const val EXCEPTION = "Exception"
private const val CRASH_DUMP = "crash_dump"
private const val MORPHE_WORD = "Morphe"

private val ERROR_MARKERS =
    listOf(
        "[ERROR]",
        "FATAL",
        EXCEPTION,
        " E/",
        " F/",
        "Crash",
        CRASH_DUMP,
        "WindowLeaked",
    )
private val WARN_MARKERS = listOf("[WARN]", " W/", "Warning")
private val INFO_MARKERS = listOf("[INFO]", " I/")
private val MORPHE_MARKERS =
    listOf("morphe", MORPHE_WORD, "app.morphe", "[INFO]", "[WARN]", "[ERROR]")

private val HEADER_PREFIXES =
    listOf(
        "==",
        "Session",
        "Device:",
        "Android",
        "Security",
        "Photos",
        MORPHE_WORD,
        "MORPHE",
        "Package:",
        "GmsCore",
        "Start Time:",
    )

// Morphe's own logger lines reach the session through appendLog already.
private val LOGCAT_DUPLICATES = listOf("morphe: ", "I/morphe", "D/morphe", "[INFO] ", "[ERROR] ")
private val LOGCAT_NOISE =
    listOf(
        "ImeTracker",
        "DynamiteContextFactory",
        "ProviderInstaller",
        "GraphicsEnvironment",
        "nativeloader",
        "JobInfo",
        "requestLayout() improperly called",
        "PRAGMA journal_mode=TRUNCATE",
        "Not starting debugger since process cannot load",
    )
private val LOGCAT_RELEVANT =
    listOf(
        "AndroidRuntime",
        "FATAL EXCEPTION",
        "DEBUG   :",
        CRASH_DUMP,
        "Fatal signal",
        EXCEPTION,
        "Error",
        "System.err",
        "StrictMode",
        " E/",
        " F/",
        "W/morphe",
        "E/morphe",
        "GmsCore",
        "GmsMap",
        "Mapbox",
        "PhenotypeFlag",
    )
private val LOGCAT_URGENT = listOf("FATAL", EXCEPTION, "Error", " E/", "DEBUG   :", CRASH_DUMP)

/** Session header lines are always shown, whatever the filter. */
internal fun isHeaderLine(line: String): Boolean = HEADER_PREFIXES.any(line::startsWith)

internal fun isRelevantLogcatLine(line: String): Boolean =
    LOGCAT_DUPLICATES.none(line::contains) &&
        LOGCAT_NOISE.none(line::contains) &&
        LOGCAT_RELEVANT.any(line::contains)

internal fun logcatFlush(line: String): Flush =
    if (LOGCAT_URGENT.any(line::contains)) Flush.NOW else Flush.BATCHED

/** The newest lines that fit both a line count and a character budget, oldest first. */
internal class TailLines(private val maxLines: Int, private val maxChars: Int) {
    private val lines = ArrayDeque<String>()
    private var chars = 0

    var offered = 0
        private set

    val kept: List<String>
        get() = lines.toList()

    fun offer(line: String) {
        offered++
        lines.addLast(line)
        chars += line.length + 1
        while (lines.isNotEmpty() && (lines.size > maxLines || chars > maxChars)) {
            chars -= lines.removeFirst().length + 1
        }
    }
}

/** Splits a session file into its first header lines and its newest lines matching [filter]. */
internal class SessionCollector(
    private val filter: LogFilter,
    private val maxHeaderLines: Int,
    maxLines: Int,
    maxChars: Int,
) {
    private val headerLines = ArrayList<String>()
    private val body = TailLines(maxLines, maxChars)

    val header: String
        get() = headerLines.joinToString("") { "$it\n" }

    fun offer(line: String) {
        when {
            isHeaderLine(line) -> if (headerLines.size < maxHeaderLines) headerLines.add(line)
            filter.matches(line) -> body.offer(line)
        }
    }

    fun text(): SessionText =
        body.kept.let { SessionText(it.joinToString("\n"), it.size, body.offered) }
}

/** A bounded, thread-safe ring of the latest log lines, for crash dumps. */
internal class RecentLines(private val capacity: Int) {
    private val lines = ArrayDeque<String>(capacity)

    @Synchronized
    fun add(line: String) {
        if (lines.size >= capacity) {
            lines.removeFirst()
        }
        lines.addLast(line)
    }

    @Synchronized fun snapshot(): List<String> = lines.toList()
}

/** What to do with a log message after comparing it with the one before. */
internal sealed interface Compaction {
    /** Same as the previous message: count it, write nothing. */
    data object Repeat : Compaction

    /** A new message, preceded by a note about how often the previous one repeated, if it did. */
    data class Emit(val repeatNote: String?) : Compaction
}

/** Collapses runs of identical messages into one line and a repeat count. */
internal class RepeatCompactor {
    private var last: String? = null
    private var repeats = 0

    @Synchronized
    fun offer(message: String, error: Throwable?): Compaction {
        if (message == last && error == null) {
            repeats++
            return Compaction.Repeat
        }
        val note = if (repeats > 0) "  ... [repeated $repeats times]" else null
        repeats = 0
        last = message
        return Compaction.Emit(note)
    }
}
