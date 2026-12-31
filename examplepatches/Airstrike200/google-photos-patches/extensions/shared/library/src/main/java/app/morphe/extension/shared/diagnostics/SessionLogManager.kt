package app.morphe.extension.shared.diagnostics

import android.Manifest
import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresApi
import app.morphe.extension.shared.Utils
import app.morphe.extension.shared.patches.GmsCoreSupportPatch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Local, session-based diagnostic log and crash recorder. Each app start writes one redacted
 * session file holding Morphe logger events, relevant logcat lines and any uncaught crash; only the
 * latest few sessions are kept.
 */
object SessionLogManager {
    private const val TAG = "MorpheDiagnostics"
    private const val LOGS_DIR_NAME = "morphe_logs"
    private const val SESSION_PREFIX = "session_"
    private const val SESSION_SUFFIX = ".log"
    private const val CRASHED_SUFFIX = "_crashed.log"
    private const val MAX_SESSIONS = 5
    private const val MAX_IN_MEMORY_LINES = 600
    private const val MAX_SESSION_FILE_CHARS = 5L * 1024 * 1024
    private const val MAX_PENDING_WRITES = 2_048
    private const val MAX_STACK_LINES = 7
    private const val MAX_HEADER_LINES = 40
    private const val MAX_VIEW_LINES = 1_000

    // Keeps a whole report under DiagnosticRedactor's 32 KiB cut, so the newest lines survive.
    private const val MAX_BODY_CHARS = 24_000
    private const val MAX_EXCERPT_LINES = 60
    private const val MAX_EXCERPT_CHARS = 4_096
    private const val MAX_EXIT_REASONS = 5
    private const val BYTES_PER_MB = 1024 * 1024
    private val EXIT_REASON_MAX_AGE_MS = TimeUnit.DAYS.toMillis(1)
    private val GMS_PACKAGES =
        listOf(
            GmsCoreSupportPatch.gmsCorePackage(),
            "app.revanced.android.gms",
            "com.google.android.gms",
            "org.microg.gms.core",
        )

    private val recorder = AtomicReference<Recorder>(Recorder.Idle)
    private val control = Executors.newSingleThreadExecutor()
    private val writer = SessionWriter(MAX_SESSION_FILE_CHARS, MAX_PENDING_WRITES)
    private val recent = RecentLines(MAX_IN_MEMORY_LINES)
    private val compactor = RepeatCompactor()

    @Volatile private var previousCrash: PreviousCrash? = null

    /** One stored session; [crashSummary] is null when the session did not crash. */
    data class SessionInfo(
        @JvmField val id: String,
        @JvmField val file: File,
        @JvmField val date: Date,
        @JvmField val isCurrent: Boolean,
        @JvmField val crashSummary: String?,
    ) {
        val isCrashed: Boolean
            get() = crashSummary != null
    }

    private data class SessionStart(val id: String, val time: Long, val context: Context)

    private sealed interface Recorder {
        data object Idle : Recorder

        /** Started; the session file is being created. */
        data class Opening(val start: SessionStart) : Recorder

        data class Recording(val start: SessionStart, val file: File) : Recorder
    }

    private sealed interface PreviousCrash {
        val summary: String
        val exitReason: String?

        /** The last session file holds a crash dump. */
        data class Logged(
            val file: File,
            override val summary: String,
            override val exitReason: String?,
        ) : PreviousCrash

        /** Only Android's exit record tells of the crash. */
        data class ExitOnly(override val exitReason: String) : PreviousCrash {
            override val summary: String
                get() = exitReason
        }
    }

    private val Recorder.start: SessionStart?
        get() =
            when (this) {
                Recorder.Idle -> null
                is Recorder.Opening -> start
                is Recorder.Recording -> start
            }

    private val Recorder.file: File?
        get() = (this as? Recorder.Recording)?.file

    /** Starts recording this app session. Later calls do nothing. */
    @JvmStatic
    fun initialize(context: Context?) {
        if (context == null) {
            return
        }
        val now = System.currentTimeMillis()
        val id = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now))
        val opening = Recorder.Opening(SessionStart(id, now, context.applicationContext ?: context))
        if (!recorder.compareAndSet(Recorder.Idle, opening)) {
            return
        }
        control.execute {
            runCatching { openSession(opening) }
                .onFailure { SafeLog.e(TAG, "Failed to initialize session log file", it) }
        }
        installCrashHandler()
        LogcatCapture.start(::onLogcatLine)
    }

    /**
     * Records one Morphe logger event; identical consecutive messages are counted, not repeated.
     */
    @JvmStatic
    fun appendLog(tag: String?, level: String?, message: String?, ex: Throwable?) {
        if (message == null) {
            return
        }
        val text = clean(message)
        when (val compaction = compactor.offer(text, ex)) {
            Compaction.Repeat -> Unit
            is Compaction.Emit ->
                record(clean(logEntry(compaction.repeatNote, tag, level, text, ex)))
        }
    }

    @JvmStatic fun sanitize(input: String?): String? = DiagnosticRedactor.sanitize(input)

    @JvmStatic fun didLastSessionCrash(): Boolean = previousCrash != null

    @JvmStatic fun getLastCrashSummary(): String? = previousCrash?.summary

    /** Stored sessions, newest first. Reads the disk: call off the main thread. */
    @JvmStatic
    fun getAllSessions(): List<SessionInfo> {
        val state = recorder.get()
        val dir = state.start?.let { logsDir(it.context) } ?: return emptyList()
        val current = state.file?.absolutePath
        return sessionFiles(dir).map { file ->
            SessionInfo(
                id = file.name,
                file = file,
                date = Date(file.lastModified()),
                isCurrent = file.absolutePath == current,
                crashSummary = if (file.name.contains("_crashed")) readCrashSummary(file) else null,
            )
        }
    }

    /** The session's header and newest matching lines. Reads the disk: call off the main thread. */
    internal fun readSession(session: SessionInfo, filter: LogFilter): String {
        if (!session.file.exists()) {
            return "Log file not found."
        }
        val collector = SessionCollector(filter, MAX_HEADER_LINES, MAX_VIEW_LINES, MAX_BODY_CHARS)
        val failure =
            runCatching { session.file.useLines { it.map(::clean).forEach(collector::offer) } }
                .exceptionOrNull()
        val header =
            collector.header + failure?.let { "\nFailed to read log file: ${it.message}" }.orEmpty()
        return clean(sessionText(header, collector.text(), filter))
    }

    /** A redacted report of the session in [format]. Reads the disk: call off the main thread. */
    internal fun buildReport(
        session: SessionInfo,
        filter: LogFilter,
        format: ReportFormat,
    ): String {
        val log = readSession(session, filter)
        return when (format) {
            ReportFormat.LOG -> {
                log
            }
            ReportFormat.MARKDOWN -> {
                val context = ReportContext(environment(), session, filter, previousCrashText())
                clean(markdownReport(context, log))
            }
        }
    }

    /** Deletes every session but the current one. Touches the disk: call off the main thread. */
    internal fun clearOldSessions() {
        val state = recorder.get()
        val dir = state.start?.let { logsDir(it.context) } ?: return
        val current = state.file?.absolutePath
        sessionFiles(dir).filter { it.absolutePath != current }.forEach { it.delete() }
    }

    private fun openSession(opening: Recorder.Opening) {
        val session = opening.start
        val dir = logsDir(session.context)
        dir.mkdirs()
        previousCrash = detectPreviousCrash(dir, session.context)
        sessionFiles(dir).drop(MAX_SESSIONS - 1).forEach { it.delete() }
        val file = File(dir, SESSION_PREFIX + session.id + SESSION_SUFFIX)
        writeHeader(file, session)
        // A crash while opening has already moved on to its own file.
        recorder.compareAndSet(opening, Recorder.Recording(session, file))
        SafeLog.i(TAG, "Initialized session log: ${file.name}")
    }

    private fun writeHeader(file: File, session: SessionStart) {
        runCatching {
                val header =
                    sessionHeader(
                        session.id,
                        Date(session.time),
                        environment(),
                        gmsCoreStatus(session.context),
                    )
                file.writeText(header)
            }
            .onFailure { SafeLog.e(TAG, "Error writing session header", it) }
    }

    private fun onLogcatLine(line: String) {
        val text = clean(line)
        recent.add(text)
        recorder.get().file?.let { writer.append(it, text, logcatFlush(line)) }
    }

    private fun record(line: String) {
        recent.add(line)
        recorder.get().file?.let { writer.append(it, line, Flush.BATCHED) }
    }

    private fun logEntry(
        repeatNote: String?,
        tag: String?,
        level: String?,
        text: String,
        ex: Throwable?,
    ): String = buildString {
        repeatNote?.let { append(it).append('\n') }
        append(SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date()))
        append(" [").append(level).append("] ").append(tag).append(": ").append(text)
        if (ex != null) {
            append("\n  Exception: ").append(ex.javaClass.name).append(": ").append(ex.message)
            ex.stackTraceToString().lineSequence().take(MAX_STACK_LINES).forEach {
                append("\n  ").append(it.trim())
            }
        }
    }

    private fun installCrashHandler() {
        val original = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching { handleCrash(thread, throwable) }
                .onFailure { SafeLog.e(TAG, "Failed inside crash handler", it) }
            original?.uncaughtException(thread, throwable)
        }
    }

    // Writes on the crashing thread, main or not: the process is about to die. SecurityProbe calls
    // this by reflection.
    @JvmStatic
    @Suppress("DEPRECATION") // Thread.threadId() needs API 36
    private fun handleCrash(thread: Thread, throwable: Throwable) {
        val runtime = Runtime.getRuntime()
        val facts =
            CrashFacts(
                time = Date(),
                threadName = thread.name,
                threadId = thread.id,
                exception = "${throwable.javaClass.name}: ${throwable.message}",
                foregroundActivity = Utils.getActivity()?.javaClass?.name,
                memory =
                    "Free=${runtime.freeMemory() / BYTES_PER_MB}MB, " +
                        "Total=${runtime.totalMemory() / BYTES_PER_MB}MB, " +
                        "Max=${runtime.maxMemory() / BYTES_PER_MB}MB",
            )
        val dump = clean(crashDump(facts, throwable.stackTraceToString(), recent.snapshot()))
        runCatching { writeCrash(dump) }
            .onFailure { SafeLog.e(TAG, "Error writing crash report", it) }
    }

    private fun writeCrash(dump: String) {
        when (val state = recorder.get()) {
            Recorder.Idle -> {}
            is Recorder.Opening -> {
                val dir = logsDir(state.start.context).apply { mkdirs() }
                val fallback = File(dir, SESSION_PREFIX + state.start.id + CRASHED_SUFFIX)
                writeHeader(fallback, state.start)
                fallback.appendText(dump)
                recorder.set(Recorder.Recording(state.start, fallback))
            }
            is Recorder.Recording -> {
                state.file.appendText(dump)
                val crashed =
                    File(
                        state.file.parentFile,
                        state.file.name.replace(SESSION_SUFFIX, CRASHED_SUFFIX),
                    )
                if (state.file.renameTo(crashed)) {
                    recorder.set(Recorder.Recording(state.start, crashed))
                }
            }
        }
    }

    private fun detectPreviousCrash(dir: File, context: Context): PreviousCrash? {
        val exitReason =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) lastExitReason(context) else null
        return sessionFiles(dir)
            .firstOrNull()
            ?.takeIf { it.name.contains("_crashed") || containsCrashMarker(it) }
            ?.let { PreviousCrash.Logged(it, readCrashSummary(it), exitReason) }
            ?: exitReason?.let(PreviousCrash::ExitOnly)
    }

    private fun containsCrashMarker(file: File): Boolean =
        runCatching { file.useLines { lines -> lines.any { clean(it).contains(CRASH_MARKER) } } }
            .getOrDefault(false)

    @RequiresApi(Build.VERSION_CODES.R)
    private fun lastExitReason(context: Context): String? =
        runCatching {
                val manager = context.getSystemService(ActivityManager::class.java)
                val now = System.currentTimeMillis()
                manager
                    ?.getHistoricalProcessExitReasons(context.packageName, 0, MAX_EXIT_REASONS)
                    .orEmpty()
                    .firstOrNull { info ->
                        exitLabel(info.reason) != null &&
                            (info.timestamp <= 0 || now - info.timestamp <= EXIT_REASON_MAX_AGE_MS)
                    }
                    ?.let(::describeExit)
            }
            .onFailure { SafeLog.w(TAG, "Failed reading historical exit reasons", it) }
            .getOrNull()

    @RequiresApi(Build.VERSION_CODES.R)
    private fun describeExit(info: ApplicationExitInfo): String {
        val description = info.description?.trim()?.takeIf { it.isNotEmpty() }
        val text =
            "${exitLabel(info.reason)} (status=${info.status}, at=${Date(info.timestamp)})" +
                description?.let { ": $it" }.orEmpty()
        return clean(text)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun exitLabel(reason: Int): String? =
        when (reason) {
            ApplicationExitInfo.REASON_CRASH -> "JAVA_CRASH"
            ApplicationExitInfo.REASON_CRASH_NATIVE -> "NATIVE_CRASH"
            ApplicationExitInfo.REASON_ANR -> "ANR"
            else -> null
        }

    private fun previousCrashText(): String? {
        val crash = previousCrash ?: return null
        val excerpt =
            when (crash) {
                is PreviousCrash.Logged -> crashExcerptOf(crash.file)
                is PreviousCrash.ExitOnly -> null
            }
        return listOfNotNull(crash.exitReason, excerpt).joinToString("\n\n").ifEmpty { null }
    }

    private fun crashExcerptOf(file: File): String? =
        runCatching {
                file.useLines { lines ->
                    crashExcerpt(lines.map(::clean), MAX_EXCERPT_LINES, MAX_EXCERPT_CHARS)
                }
            }
            .getOrNull()

    private fun readCrashSummary(file: File): String =
        runCatching { clean(file.useLines { crashSummary(it) }) }
            .getOrDefault("App crashed in previous session")

    @Suppress("DEPRECATION") // getPackageInfo(String, int) is the only form before API 33
    private fun gmsCoreStatus(context: Context): String {
        val pm = context.packageManager
        return GMS_PACKAGES.firstNotNullOfOrNull { pkg ->
            runCatching {
                    val info = pm.getPackageInfo(pkg, 0)
                    val granted =
                        pm.checkPermission(Manifest.permission.ACCESS_FINE_LOCATION, pkg) ==
                            PackageManager.PERMISSION_GRANTED
                    "$pkg (v${info.versionName}, LocGranted: ${if (granted) "YES" else "NO"})"
                }
                .getOrNull()
        } ?: "None detected"
    }

    private fun environment(): Environment =
        Environment(
            androidRelease = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            photosVersion = Utils.getAppVersionName(),
            patchesVersion = Utils.getPatchesReleaseVersion(),
            packageName = recorder.get().start?.context?.packageName ?: "unknown",
        )

    private fun logsDir(context: Context): File = File(context.filesDir, LOGS_DIR_NAME)

    private fun sessionFiles(dir: File): List<File> =
        dir.listFiles { _, name ->
                name.startsWith(SESSION_PREFIX) && name.endsWith(SESSION_SUFFIX)
            }
            .orEmpty()
            .sortedByDescending { it.lastModified() }

    private fun clean(text: String): String = DiagnosticRedactor.sanitize(text).orEmpty()
}
