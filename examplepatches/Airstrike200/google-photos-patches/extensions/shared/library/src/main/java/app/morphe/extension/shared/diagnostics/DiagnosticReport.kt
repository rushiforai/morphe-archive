package app.morphe.extension.shared.diagnostics

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal const val CRASH_MARKER = "[FATAL UNCAUGHT EXCEPTION]"
private const val RULE = "======================================================="
private const val MAX_SUMMARY_LINES = 5

/** Facts about the device and build that head every session file and report. */
internal data class Environment(
    val androidRelease: String,
    val sdkInt: Int,
    val photosVersion: String,
    val patchesVersion: String,
    val packageName: String,
)

/** What a crash dump records besides the stack trace. */
internal data class CrashFacts(
    val time: Date,
    val threadName: String,
    val threadId: Long,
    val exception: String,
    val foregroundActivity: String?,
    val memory: String,
)

/** The text of a session, ready to show or wrap in a report. */
internal data class SessionText(val text: String, val shownLines: Int, val matchedLines: Int)

internal fun sessionHeader(id: String, start: Date, env: Environment, gmsCore: String): String =
    listOf(
            RULE,
            "MORPHE DIAGNOSTICS LOG SESSION",
            "Session ID:        $id",
            "Start Time:        $start",
            "Android OS:        ${env.androidRelease} (API ${env.sdkInt})",
            "Photos App Ver:    ${env.photosVersion}",
            "Morphe Patches:    ${env.patchesVersion}",
            "Package:           ${env.packageName}",
            "GmsCore Status:    $gmsCore",
            RULE,
        )
        .joinToString(separator = "\n", postfix = "\n\n")

internal fun crashDump(facts: CrashFacts, stackTrace: String, recent: List<String>): String =
    buildString {
        append('\n').append(RULE).append('\n')
        append(CRASH_MARKER).append(" CRASH DUMP\n")
        append("Timestamp: ").append(facts.time).append('\n')
        append("Thread: ").append(facts.threadName)
        append(" (ID: ").append(facts.threadId).append(")\n")
        append("Exception: ").append(facts.exception).append('\n')
        facts.foregroundActivity?.let { append("Foreground Activity: ").append(it).append('\n') }
        append("Memory: ").append(facts.memory).append('\n')
        append("\n--- STACK TRACE ---\n").append(stackTrace)
        append("\n--- RECENT BUFFER LOGS BEFORE CRASH ---\n")
        recent.forEach { append(it).append('\n') }
        append(RULE).append('\n')
    }

/** The exception and activity lines of a crashed session, joined into one line. */
internal fun crashSummary(lines: Sequence<String>): String {
    val summary =
        lines
            .mapNotNull { line ->
                when {
                    line.contains("Exception:") -> line.trim()
                    line.contains("Foreground Activity:") -> " (${line.trim()})"
                    else -> null
                }
            }
            .take(MAX_SUMMARY_LINES)
            .joinToString("")
    return summary.ifEmpty { "App crashed unexpectedly" }
}

/** The lines from the crash marker on, up to the given limits. */
internal fun crashExcerpt(lines: Sequence<String>, maxLines: Int, maxChars: Int): String? {
    var chars = 0
    val excerpt =
        lines
            .dropWhile { !it.contains(CRASH_MARKER) }
            .take(maxLines)
            .takeWhile { line ->
                val fits = chars < maxChars
                chars += line.length + 1
                fits
            }
            .joinToString("\n")
            .trim()
    return excerpt.ifEmpty { null }
}

internal fun sessionTitle(session: SessionLogManager.SessionInfo): String {
    val date = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()).format(session.date)
    return when {
        session.isCurrent -> "Current session, $date"
        session.isCrashed -> "Crashed session, $date"
        else -> "Session, $date"
    }
}

internal fun sessionText(header: String, body: SessionText, filter: LogFilter): String =
    buildString {
        append(header)
        if (body.matchedLines > body.shownLines) {
            append("\n[... Showing the latest ${body.shownLines} of ${body.matchedLines}")
            append(" lines matching ${filter.description} ...]\n\n")
        }
        append(body.text)
    }

/** What a report says about the session it covers and the crash before it. */
internal data class ReportContext(
    val env: Environment,
    val session: SessionLogManager.SessionInfo,
    val filter: LogFilter,
    val previousCrash: String?,
)

/** A GitHub-ready markdown report: environment, crash summary, then the log in a details block. */
internal fun markdownReport(context: ReportContext, log: String): String = buildString {
    val env = context.env
    val session = context.session
    val filter = context.filter
    append("### Environment Information\n")
    append("- **Android OS**: ${env.androidRelease} (API ${env.sdkInt})\n")
    append("- **Photos Version**: ${env.photosVersion}\n")
    append("- **Morphe Version**: ${env.patchesVersion}\n")
    append("- **Session ID**: `${session.id}`\n")
    append("- **Session Date**: ${session.date}\n")
    if (session.isCrashed) {
        append("- **Crashed**: Yes\n")
    }
    if (filter.isActive) {
        append("- **Active Filter**: `${filter.description}`\n")
    }
    append('\n')
    val summary = session.crashSummary?.trim()?.takeIf { it.isNotEmpty() }
    if (summary != null) {
        append("### Crash Summary\n```\n").append(summary).closeCodeBlock()
    } else if (context.previousCrash != null) {
        append("### Previous Session Crash / Exit Info\n```\n")
        append(context.previousCrash).closeCodeBlock()
    }
    val label = if (filter.isActive) "Filtered: ${filter.description}" else "click to expand"
    append("<details>\n").append("<summary>Diagnostics Log ($label)</summary>\n")
    append("\n```log\n").append(log.trim()).append("\n```\n")
    append("</details>\n")
}

private fun StringBuilder.closeCodeBlock(): StringBuilder =
    append('\n').append("```").append('\n').append('\n')

internal fun exportFileName(
    session: SessionLogManager.SessionInfo,
    filter: LogFilter,
    format: ReportFormat,
): String {
    val suffix =
        when {
            filter.level != LogLevelFilter.ALL -> "_" + filter.level.name.lowercase(Locale.ROOT)
            filter.isActive -> "_filtered"
            else -> ""
        }
    val base = session.id.removeSuffix(".log")
    return "morphe_photos_diagnostics_$base$suffix${format.extension}"
}
