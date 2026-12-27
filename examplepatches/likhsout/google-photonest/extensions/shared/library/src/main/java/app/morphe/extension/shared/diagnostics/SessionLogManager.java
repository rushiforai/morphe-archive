package app.morphe.extension.shared.diagnostics;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;
import app.morphe.extension.shared.settings.MorpheUiPrimitives;

/** Local-first, session-based diagnostic log and crash manager (pruned to {@value #MAX_SESSIONS} sessions). */
public final class SessionLogManager {

    private static final String TAG = "MorpheDiagnostics", LOGS_DIR_NAME = "morphe_logs",
            FATAL_MARKER = "[FATAL UNCAUGHT EXCEPTION]",
            SIZE_LIMIT_NOTICE = "--- [Morphe Diagnostics: Session file size exceeded 5MB limit. Log persistence halted] ---";
    private static final int MAX_SESSIONS = 5, MAX_IN_MEMORY_LOGS = 600;
    private static final long MAX_SESSION_FILE_SIZE_BYTES = 5 * 1024 * 1024L, ONE_DAY_MS = 86_400_000L;

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final AtomicBoolean sInitialized = new AtomicBoolean(false), sCrashHandlerInstalled = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> sHandlingCrash = new ThreadLocal<>();
    private static final Object BUFFER_LOCK = new Object();
    private static final Deque<String> sRecentLogBuffer = new ArrayDeque<>();

    private static volatile Context sContext;
    private static volatile File sCurrentSessionFile, sLastCrashFile;
    private static volatile String sCurrentSessionId, sLastCrashSummary, sLastExitReasonSummary, sLastAppendedMessage;
    private static volatile long sSessionStartTime;
    private static volatile boolean sLastSessionCrashed, sSessionFileSizeExceeded;
    private static volatile int sAppendedRepeatCount;
    private static volatile Thread.UncaughtExceptionHandler sOriginalCrashHandler;

    private static final String[] HEADER_PREFIXES = {
        "==", "\uD83D\uDCF1", "Session", "Device:", "Android", "Security",
        "Photos", "Morphe", "MORPHE", "Package:", "GmsCore", "Start Time:"
    };
    private static final String[] LOGCAT_EXCLUDES = {
        "morphe: ", "I/morphe", "D/morphe", "[INFO] ", "[ERROR] ", "ImeTracker",
        "DynamiteContextFactory", "ProviderInstaller", "GraphicsEnvironment", "nativeloader",
        "JobInfo", "requestLayout() improperly called", "PRAGMA journal_mode=TRUNCATE",
        "Not starting debugger since process cannot load"
    };
    private static final String[] LOGCAT_INCLUDES = {
        "AndroidRuntime", "FATAL EXCEPTION", "DEBUG   :", "crash_dump", "Fatal signal",
        "Exception", "Error", "System.err", "StrictMode", " E/", " F/",
        "W/morphe", "E/morphe", "GmsCore", "GmsMap", "Mapbox", "PhenotypeFlag"
    };

    public static class SessionInfo {
        public final String id, crashSummary;
        public final File file;
        public final Date date;
        public final boolean isCurrent, isCrashed;
        public final long sizeBytes;

        public SessionInfo(String id, File file, Date date, boolean isCurrent, boolean isCrashed, String crashSummary, long sizeBytes) {
            this.id = id;
            this.file = file;
            this.date = date;
            this.isCurrent = isCurrent;
            this.isCrashed = isCrashed;
            this.crashSummary = crashSummary;
            this.sizeBytes = sizeBytes;
        }

        public String getDisplayName() {
            String d = new SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault()).format(date);
            return isCurrent ? "● Current (" + d + ")" : (isCrashed ? "Crashed (" + d + ")" : "Session " + d);
        }
    }

    private SessionLogManager() {}

    public static void initialize(Context context) {
        if (context == null || !sInitialized.compareAndSet(false, true)) return;
        sContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        sSessionStartTime = System.currentTimeMillis();
        sSessionFileSizeExceeded = false;
        sCurrentSessionId = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date(sSessionStartTime));
        IO_EXECUTOR.execute(() -> {
            try {
                File dir = getLogsDir();
                if (!dir.exists()) dir.mkdirs();
                checkPreviousSessionStatus(dir);
                File[] old = listSessionFilesSorted(dir);
                if (old != null) for (int i = MAX_SESSIONS - 1; i < old.length; i++) old[i].delete();
                sCurrentSessionFile = new File(dir, "session_" + sCurrentSessionId + ".log");
                writeSessionHeader(sCurrentSessionFile);
                SafeLog.i(TAG, "Initialized session log: " + sCurrentSessionFile.getName());
            } catch (Throwable t) {
                SafeLog.e(TAG, "Failed to initialize session log file", t);
            }
        });
        setupCrashHandler();
        startLogcatReader();
    }

    private static File getLogsDir() { return new File(sContext.getFilesDir(), LOGS_DIR_NAME); }

    private static File[] listSessionFilesSorted(File dir) {
        File[] files = dir != null && dir.exists()
                ? dir.listFiles((d, name) -> name.startsWith("session_") && name.endsWith(".log")) : null;
        if (files != null && files.length > 1) Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
        return files;
    }

    private static void setupCrashHandler() {
        if (!sCrashHandlerInstalled.compareAndSet(false, true)) return;
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        sOriginalCrashHandler = previous;
        final Thread.UncaughtExceptionHandler[] selfRef = new Thread.UncaughtExceptionHandler[1];
        selfRef[0] = (thread, throwable) -> {
            if (Boolean.TRUE.equals(sHandlingCrash.get())) {
                if (previous != null && previous != selfRef[0]) previous.uncaughtException(thread, throwable);
                return;
            }
            sHandlingCrash.set(Boolean.TRUE);
            try {
                handleCrash(thread, throwable);
            } catch (Throwable t) {
                SafeLog.e(TAG, "Failed inside crash handler", t);
            } finally {
                sHandlingCrash.remove();
                Thread.UncaughtExceptionHandler next = sOriginalCrashHandler;
                if (next != null && next != selfRef[0]) next.uncaughtException(thread, throwable);
            }
        };
        Thread.setDefaultUncaughtExceptionHandler(selfRef[0]);
    }

    private static String stackTraceOf(Throwable t) {
        StringWriter sw = new StringWriter();
        if (t != null) t.printStackTrace(new PrintWriter(sw));
        else sw.write("<null throwable>\n");
        return sw.toString();
    }

    private static void handleCrash(Thread thread, Throwable throwable) {
        try {
            Runtime rt = Runtime.getRuntime();
            long mb = 1024L * 1024L;
            StringBuilder dump = new StringBuilder("\n=======================================================\n")
                    .append(FATAL_MARKER).append(" CRASH DUMP\nTimestamp: ").append(new Date())
                    .append("\nThread: ").append(thread != null ? thread.getName() : "unknown")
                    .append(" (ID: ").append(thread != null ? thread.getId() : -1L).append(")\n");
            if (throwable != null) {
                dump.append("Exception: ").append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append('\n');
            }
            Activity act = Utils.getActivity();
            if (act != null) dump.append("Foreground Activity: ").append(act.getClass().getName()).append('\n');
            dump.append("Memory: Free=").append(rt.freeMemory() / mb).append("MB, Total=").append(rt.totalMemory() / mb)
                    .append("MB, Max=").append(rt.maxMemory() / mb).append("MB\n\n--- STACK TRACE ---\n")
                    .append(stackTraceOf(throwable)).append("\n--- RECENT BUFFER LOGS BEFORE CRASH ---\n");
            synchronized (BUFFER_LOCK) { for (String line : sRecentLogBuffer) dump.append(line).append('\n'); }
            dump.append("=======================================================\n");
            String fullCrash = sanitize(dump.toString());

            if (sCurrentSessionFile != null) {
                writeText(sCurrentSessionFile, fullCrash, true);
                File crashed = new File(sCurrentSessionFile.getParentFile(), sCurrentSessionFile.getName().replace(".log", "_crashed.log"));
                if (sCurrentSessionFile.renameTo(crashed)) sCurrentSessionFile = crashed;
            } else if (sContext != null) {
                File dir = getLogsDir();
                if (!dir.exists()) dir.mkdirs();
                File fallback = new File(dir, "session_" + (sCurrentSessionId != null ? sCurrentSessionId : "startup") + "_crashed.log");
                writeSessionHeader(fallback);
                writeText(fallback, fullCrash, true);
                sCurrentSessionFile = fallback;
            }
        } catch (Throwable t) {
            SafeLog.e(TAG, "Error writing crash report", t);
        }
    }

    private static void writeText(File file, String content, boolean append) {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(file, append))) { w.write(content); w.flush(); }
        catch (Throwable ignored) {}
    }

    private static void writeSessionHeader(File file) {
        writeText(file, "=======================================================\nMORPHE DIAGNOSTICS LOG SESSION\n"
                + "Session ID:        " + sCurrentSessionId + "\n"
                + "Start Time:        " + new Date(sSessionStartTime) + "\n"
                + "Android OS:        " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "Photos App Ver:    " + Utils.getAppVersionName() + "\n"
                + "Morphe Patches:    " + Utils.getPatchesReleaseVersion() + "\n"
                + "Package:           " + (sContext != null ? sContext.getPackageName() : "unknown") + "\n"
                + "GmsCore Status:    " + checkGmsCoreStatus() + "\n"
                + "=======================================================\n\n", false);
    }

    private static String checkGmsCoreStatus() {
        if (sContext == null) return "Context not available";
        PackageManager pm = sContext.getPackageManager();
        for (String pkg : new String[]{GmsCoreSupportPatch.getGmsCorePackageName(), "app.morphe.android.gms", "app.revanced.android.gms", "com.google.android.gms", "org.microg.gms.core"}) {
            try {
                PackageInfo pi = pm.getPackageInfo(pkg, 0);
                boolean loc = pm.checkPermission(android.Manifest.permission.ACCESS_FINE_LOCATION, pkg) == PackageManager.PERMISSION_GRANTED;
                return pkg + " (v" + pi.versionName + ", LocGranted: " + (loc ? "YES" : "NO") + ")";
            } catch (Throwable ignored) {}
        }
        return "None detected";
    }

    private static void checkPreviousSessionStatus(File dir) {
        try {
            File[] files = listSessionFilesSorted(dir);
            if (files != null && files.length > 0) {
                File latest = files[0];
                boolean crashed = latest.getName().contains("_crashed");
                if (!crashed) {
                    try (BufferedReader br = new BufferedReader(new FileReader(latest))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            if (sanitize(line).contains(FATAL_MARKER)) { crashed = true; break; }
                        }
                    }
                }
                if (crashed) { sLastSessionCrashed = true; sLastCrashFile = latest; sLastCrashSummary = readCrashSummary(latest); }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && sContext != null) {
                String exitSummary = readHistoricalCrashReason(sContext);
                if (exitSummary != null) {
                    sLastExitReasonSummary = exitSummary;
                    if (!sLastSessionCrashed) { sLastSessionCrashed = true; sLastCrashSummary = exitSummary; }
                }
            }
        } catch (Throwable t) {
            SafeLog.w(TAG, "Failed checking previous session", t);
        }
    }

    private static String readHistoricalCrashReason(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || context == null) return null;
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ApplicationExitInfo> reasons = am != null ? am.getHistoricalProcessExitReasons(context.getPackageName(), 0, 5) : null;
            if (reasons == null) return null;
            long now = System.currentTimeMillis();
            for (ApplicationExitInfo info : reasons) {
                if (info == null) continue;
                int r = info.getReason();
                if (r != ApplicationExitInfo.REASON_CRASH && r != ApplicationExitInfo.REASON_CRASH_NATIVE && r != ApplicationExitInfo.REASON_ANR) continue;
                long ts = info.getTimestamp();
                if (ts > 0 && (now - ts) > ONE_DAY_MS) continue;
                String label = r == ApplicationExitInfo.REASON_CRASH_NATIVE ? "NATIVE_CRASH"
                        : (r == ApplicationExitInfo.REASON_ANR ? "ANR" : "JAVA_CRASH");
                String desc = info.getDescription();
                return sanitize(label + " (status=" + info.getStatus() + ", at=" + new Date(ts) + ")"
                        + (desc != null && !desc.trim().isEmpty() ? ": " + desc.trim() : ""));
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Failed reading historical exit reasons", t); }
        return null;
    }

    private static String readRecentCrashExcerpt(int maxLines) {
        File f = sLastCrashFile;
        if (f == null || !f.exists()) return null;
        StringBuilder sb = new StringBuilder();
        boolean inCrash = false;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            for (int count = 0; (line = br.readLine()) != null; ) {
                if (!inCrash && !(inCrash = line.contains(FATAL_MARKER))) continue;
                sb.append(sanitize(line)).append('\n');
                if (++count >= maxLines || sb.length() >= 4096) break;
            }
        } catch (Throwable t) { SafeLog.w(TAG, "Failed reading recent crash excerpt", t); }
        return sb.length() > 0 ? sb.toString().trim() : null;
    }

    private static String readCrashSummary(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            StringBuilder sb = new StringBuilder();
            for (int found = 0; (line = br.readLine()) != null && found < 5; ) {
                if (line.contains("Exception:")) { sb.append(line.trim()); found++; }
                else if (line.contains("Foreground Activity:")) { sb.append(" (").append(line.trim()).append(')'); found++; }
            }
            return sb.length() > 0 ? sanitize(sb.toString()) : "App crashed unexpectedly";
        } catch (Throwable ignored) { return "App crashed in previous session"; }
    }

    public static void appendLog(String tag, String level, String message, Throwable ex) {
        if (message == null) return;
        String sanitizedMsg = sanitize(message), repeatNotice = null;
        synchronized (BUFFER_LOCK) {
            if (sanitizedMsg.equals(sLastAppendedMessage) && ex == null) { sAppendedRepeatCount++; return; }
            if (sAppendedRepeatCount > 0) { repeatNotice = "  ... [repeated " + sAppendedRepeatCount + " times]"; sAppendedRepeatCount = 0; }
            sLastAppendedMessage = sanitizedMsg;
        }
        StringBuilder entry = new StringBuilder();
        if (repeatNotice != null) entry.append(repeatNotice).append('\n');
        entry.append(new SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(new Date()))
                .append(" [").append(level).append("] ").append(tag).append(": ").append(sanitizedMsg);
        if (ex != null) {
            entry.append("\n  Exception: ").append(ex.getClass().getName()).append(": ").append(ex.getMessage());
            String[] lines = stackTraceOf(ex).split("\n");
            for (int i = 0; i < Math.min(lines.length, 7); i++) entry.append("\n  ").append(lines[i].trim());
        }
        String logLine = sanitize(entry.toString());
        pushRecentLog(logLine);
        final File targetFile = sCurrentSessionFile;
        if (targetFile != null && !sSessionFileSizeExceeded) {
            IO_EXECUTOR.execute(() -> {
                if (targetFile.length() >= MAX_SESSION_FILE_SIZE_BYTES) {
                    if (!sSessionFileSizeExceeded) { sSessionFileSizeExceeded = true; writeText(targetFile, SIZE_LIMIT_NOTICE + "\n", true); }
                    return;
                }
                writeText(targetFile, logLine + "\n", true);
            });
        }
    }

    private static void pushRecentLog(String line) {
        synchronized (BUFFER_LOCK) {
            if (sRecentLogBuffer.size() >= MAX_IN_MEMORY_LOGS) sRecentLogBuffer.pollFirst();
            sRecentLogBuffer.addLast(line);
        }
    }

    private static void startLogcatReader() {
        Thread t = new Thread(() -> {
            java.lang.Process proc = null;
            BufferedReader reader = null;
            BufferedWriter fw = null;
            File active = null;
            int flushCountdown = 0;
            try {
                List<String> cmd = new ArrayList<>(Arrays.asList("logcat", "-v", "time"));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) cmd.add("--pid=" + android.os.Process.myPid());
                proc = new ProcessBuilder(cmd).redirectErrorStream(true).start();
                reader = new BufferedReader(new InputStreamReader(proc.getInputStream()));
                String line;
                while (!Thread.currentThread().isInterrupted() && (line = reader.readLine()) != null) {
                    if (containsAny(line, LOGCAT_EXCLUDES) || !containsAny(line, LOGCAT_INCLUDES)) continue;
                    String sanitized = sanitize(line);
                    pushRecentLog(sanitized);
                    File cur = sCurrentSessionFile;
                    if (cur == null) continue;
                    if (fw == null || !cur.equals(active)) {
                        closeQuietly(fw);
                        fw = openAppendWriter(cur);
                        active = fw != null ? cur : null;
                    }
                    if (fw == null) continue;
                    try {
                        if (cur.length() >= MAX_SESSION_FILE_SIZE_BYTES) {
                            if (!sSessionFileSizeExceeded) { sSessionFileSizeExceeded = true; fw.write(SIZE_LIMIT_NOTICE); fw.newLine(); fw.flush(); }
                            continue;
                        }
                        fw.write(sanitized); fw.newLine();
                        if (containsAny(line, "FATAL", "Exception", "Error", " E/", "DEBUG   :", "crash_dump") || ++flushCountdown >= 5) {
                            fw.flush(); flushCountdown = 0;
                        }
                    } catch (Throwable ignored) {}
                }
            } catch (Throwable err) {
                SafeLog.d(TAG, "Logcat capture completed or unavailable: " + err.getMessage());
            } finally {
                closeQuietly(fw);
                if (reader != null) try { reader.close(); } catch (Throwable ignored) {}
                if (proc != null) proc.destroy();
            }
        }, "Morphe-LogcatReader");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        t.start();
    }

    private static BufferedWriter openAppendWriter(File f) {
        try { return new BufferedWriter(new FileWriter(f, true)); } catch (Throwable t) { return null; }
    }

    private static void closeQuietly(BufferedWriter w) {
        if (w != null) try { w.flush(); w.close(); } catch (Throwable ignored) {}
    }

    private static boolean containsAny(String line, String... tokens) {
        for (String tok : tokens) if (line.contains(tok)) return true;
        return false;
    }

    public static String sanitize(String input) { return DiagnosticRedactor.sanitize(input); }
    public static boolean didLastSessionCrash() { return sLastSessionCrashed; }
    public static String getLastCrashSummary() { return sLastCrashSummary; }

    public static List<SessionInfo> getAllSessions() {
        List<SessionInfo> list = new ArrayList<>();
        File[] files = sContext != null ? listSessionFilesSorted(getLogsDir()) : null;
        if (files == null) return list;
        for (File f : files) {
            String name = f.getName();
            boolean isCurrent = sCurrentSessionFile != null && f.getAbsolutePath().equals(sCurrentSessionFile.getAbsolutePath());
            boolean isCrashed = name.contains("_crashed");
            list.add(new SessionInfo(name, f, new Date(f.lastModified()), isCurrent, isCrashed,
                    isCrashed ? readCrashSummary(f) : null, f.length()));
        }
        return list;
    }

    public static String readSessionContent(SessionInfo session, String filterQuery, String levelFilter) {
        return readSessionContent(session, filterQuery, levelFilter, 0);
    }

    public static String readSessionContent(SessionInfo session, String filterQuery, String levelFilter, int maxLines) {
        if (session == null || session.file == null || !session.file.exists()) return "Log file not found.";
        StringBuilder headerSb = new StringBuilder();
        List<String> matched = new ArrayList<>();
        String q = filterQuery != null ? filterQuery.toLowerCase(Locale.ROOT).trim() : "";
        String lvl = levelFilter != null ? levelFilter.toUpperCase(Locale.ROOT) : "ALL";
        try (BufferedReader br = new BufferedReader(new FileReader(session.file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = sanitize(line);
                if (startsWithAny(line, HEADER_PREFIXES)) { headerSb.append(line).append('\n'); continue; }
                if (matchesLevel(line, lvl) && (q.isEmpty() || line.toLowerCase(Locale.ROOT).contains(q))) matched.add(line);
            }
        } catch (Throwable t) {
            headerSb.append("\nFailed to read log file: ").append(t.getMessage());
        }
        StringBuilder sb = new StringBuilder(headerSb);
        int start = (maxLines > 0 && matched.size() > maxLines) ? matched.size() - maxLines : 0;
        if (start > 0) {
            sb.append("\n[... Displaying latest ").append(maxLines).append(" of ").append(matched.size())
                    .append(" matching lines. Export file for complete history ...]\n\n");
        }
        for (int i = start; i < matched.size(); i++) sb.append(matched.get(i)).append('\n');
        return sanitize(sb.toString());
    }

    private static boolean startsWithAny(String s, String[] prefixes) {
        for (String p : prefixes) if (s.startsWith(p)) return true;
        return false;
    }

    private static boolean matchesLevel(String line, String lvl) {
        switch (lvl) {
            case "ERROR": return containsAny(line, "[ERROR]", "FATAL", "Exception", "🚨", " E/", " F/", "Crash", "crash_dump", "WindowLeaked");
            case "WARN": return containsAny(line, "[WARN]", " W/", "Warning", "⚠");
            case "INFO": return containsAny(line, "[INFO]", " I/", "ℹ");
            case "MORPHE": return containsAny(line, "morphe", "Morphe", "app.morphe", "[INFO]", "[WARN]", "[ERROR]");
            default: return true;
        }
    }

    private static boolean isFiltered(String levelFilter, String filterQuery) {
        return (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL"))
                || (filterQuery != null && !filterQuery.trim().isEmpty());
    }

    public static String getFilterDescription(String levelFilter, String filterQuery) {
        String lvl = null;
        if (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) {
            if (levelFilter.equalsIgnoreCase("ERROR")) lvl = "Errors & Crashes";
            else if (levelFilter.equalsIgnoreCase("WARN")) lvl = "Warnings";
            else if (levelFilter.equalsIgnoreCase("INFO")) lvl = "Info";
            else if (levelFilter.equalsIgnoreCase("MORPHE")) lvl = "Morphe";
            else lvl = levelFilter;
        }
        String q = (filterQuery != null && !filterQuery.trim().isEmpty()) ? filterQuery.trim() : null;
        if (lvl != null && q != null) return lvl + " + \"" + q + "\"";
        return lvl != null ? lvl : (q != null ? "\"" + q + "\"" : "All");
    }

    public static String formatGitHubReport(SessionInfo session, String content) {
        return formatGitHubReport(session, content, null, "ALL");
    }

    public static String formatGitHubReport(SessionInfo session, String content, String filterQuery, String levelFilter) {
        boolean filtered = isFiltered(levelFilter, filterQuery);
        String desc = getFilterDescription(levelFilter, filterQuery);
        StringBuilder sb = new StringBuilder("### Environment Information\n")
                .append("- **Android OS**: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
                .append("- **Photos Version**: ").append(Utils.getAppVersionName()).append('\n')
                .append("- **Morphe Version**: ").append(Utils.getPatchesReleaseVersion()).append('\n');
        if (session != null) {
            sb.append("- **Session ID**: `").append(session.id).append("`\n- **Session Date**: ").append(session.date).append('\n');
            if (session.isCrashed) sb.append("- **Crashed**: Yes\n");
        }
        if (filtered) sb.append("- **Active Filter**: `").append(desc).append("`\n");
        sb.append('\n');
        if (session != null && session.isCrashed && session.crashSummary != null && !session.crashSummary.isEmpty()) {
            sb.append("### Crash Summary\n```\n").append(session.crashSummary.trim()).append("\n```\n\n");
        } else if (sLastExitReasonSummary != null || sLastCrashFile != null) {
            sb.append("### Previous Session Crash / Exit Info\n```\n");
            if (sLastExitReasonSummary != null) sb.append(sLastExitReasonSummary).append('\n');
            String excerpt = readRecentCrashExcerpt(60);
            if (excerpt != null) sb.append(excerpt);
            sb.append("\n```\n\n");
        }
        sb.append("<details>\n<summary>📄 Diagnostics Log (").append(filtered ? "Filtered: " + desc : "click to expand")
                .append(")</summary>\n\n```log\n").append(content != null ? content.trim() : "").append("\n```\n</details>\n");
        return sanitize(sb.toString());
    }

    private static String buildReportText(SessionInfo session, boolean asMarkdown, String query, String level, String snapshot) {
        if (snapshot != null) return sanitize(snapshot);
        String raw = readSessionContent(session, query, level, 0);
        return sanitize(asMarkdown ? formatGitHubReport(session, raw, query, level) : raw);
    }

    public static void previewAction(Activity activity, SessionInfo session, boolean markdown, String query, String level,
                                     java.util.function.Consumer<String> action) {
        IO_EXECUTOR.execute(() -> {
            String preview = buildReportText(session, markdown, query, level, null);
            MAIN_HANDLER.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                TextView text = new TextView(activity);
                text.setTextIsSelectable(true);
                text.setText(preview);
                ScrollView scroll = new ScrollView(activity);
                scroll.addView(text);
                MorpheUiPrimitives.showStyledAlertDialog(activity, new AlertDialog.Builder(activity)
                        .setTitle("Review diagnostics: technical device information remains")
                        .setView(scroll).setNegativeButton("Cancel", null)
                        .setPositiveButton("Continue", (d, w) -> action.accept(preview)));
            });
        });
    }

    public static Uri exportSessionToFile(Context c, SessionInfo s, boolean md) { return exportSessionToFile(c, s, md, null, "ALL", null); }
    public static Uri exportSessionToFile(Context c, SessionInfo s, boolean md, String q, String lvl) { return exportSessionToFile(c, s, md, q, lvl, null); }

    public static Uri exportSessionToFile(Context context, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter, String snapshot) {
        if (context == null || session == null) return null;
        try {
            byte[] bytes = buildReportText(session, asMarkdown, filterQuery, levelFilter, snapshot).getBytes(StandardCharsets.UTF_8);
            String suffix = isFiltered(levelFilter, filterQuery)
                    ? "_" + ((levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) ? levelFilter.toLowerCase(Locale.ROOT) : "filtered") : "";
            String fileName = "morphe_photos_diagnostics_" + session.id.replace(".log", "") + suffix + (asMarkdown ? ".md" : ".log");
            Uri resultUri = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues v = new ContentValues();
                v.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                v.put(MediaStore.MediaColumns.MIME_TYPE, asMarkdown ? "text/markdown" : "text/plain");
                v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Morphe");
                resultUri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                if (resultUri != null) {
                    try (OutputStream os = context.getContentResolver().openOutputStream(resultUri)) { if (os != null) os.write(bytes); }
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "Morphe");
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(f)) { fos.write(bytes); }
                resultUri = Uri.fromFile(f);
            }
            MAIN_HANDLER.post(() -> MorpheUiPrimitives.toast(context, "✓ Saved to Downloads/Morphe/" + fileName, true));
            return resultUri;
        } catch (Throwable t) {
            SafeLog.e(TAG, "Failed exporting session to file", t);
            MAIN_HANDLER.post(() -> MorpheUiPrimitives.toast(context, "Export failed: " + t.getMessage()));
            return null;
        }
    }

    public static void shareSessionFile(Activity a, SessionInfo s, boolean md) { shareSessionFile(a, s, md, null, "ALL", null); }
    public static void shareSessionFile(Activity a, SessionInfo s, boolean md, String q, String lvl) { shareSessionFile(a, s, md, q, lvl, null); }

    public static void shareSessionFile(Activity activity, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter, String snapshot) {
        if (activity == null || session == null) return;
        IO_EXECUTOR.execute(() -> {
            try {
                String text = buildReportText(session, asMarkdown, filterQuery, levelFilter, snapshot);
                File shareDir = new File(activity.getCacheDir(), "morphe_share");
                shareDir.mkdirs();
                File[] oldShares = shareDir.listFiles();
                if (oldShares != null) {
                    long cutoff = System.currentTimeMillis() - ONE_DAY_MS;
                    for (File old : oldShares) if (old.lastModified() < cutoff) old.delete();
                }
                File shareFile = File.createTempFile("report_", asMarkdown ? ".md" : ".log", shareDir);
                try (OutputStream out = new FileOutputStream(shareFile)) { out.write(text.getBytes(StandardCharsets.UTF_8)); }
                Uri fileUri = new Uri.Builder().scheme("content")
                        .authority(activity.getPackageName() + ".morphe.diagnostics").appendPath(shareFile.getName()).build();
                MAIN_HANDLER.post(() -> {
                    try {
                        String subject = "Morphe Photos Diagnostics (" + session.id
                                + (isFiltered(levelFilter, filterQuery) ? " - " + getFilterDescription(levelFilter, filterQuery) : "") + ")";
                        Intent intent = new Intent(Intent.ACTION_SEND).setType(asMarkdown ? "text/markdown" : "text/plain")
                                .putExtra(Intent.EXTRA_SUBJECT, subject).putExtra(Intent.EXTRA_STREAM, fileUri)
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        activity.startActivity(Intent.createChooser(intent, "Share Diagnostics Log"));
                    } catch (Throwable t) {
                        MorpheUiPrimitives.toast(activity, "Failed to share: " + t.getMessage());
                    }
                });
            } catch (Throwable t) { SafeLog.e(TAG, "shareSessionFile failed", t); }
        });
    }

    public static void copyGitHubMarkdown(Context context, SessionInfo session) { copyGitHubMarkdown(context, session, null, "ALL"); }

    public static void copyGitHubMarkdown(Context context, SessionInfo session, String filterQuery, String levelFilter) {
        if (context == null || session == null) return;
        IO_EXECUTOR.execute(() -> {
            String md = buildReportText(session, true, filterQuery, levelFilter, null);
            MAIN_HANDLER.post(() -> {
                try {
                    ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("Morphe GitHub Diagnostics", md));
                        MorpheUiPrimitives.toast(context, isFiltered(levelFilter, filterQuery)
                                ? "✓ Copied Filtered GitHub Markdown (" + getFilterDescription(levelFilter, filterQuery) + ")"
                                : "✓ Copied GitHub Markdown (pre-formatted with <details>)", true);
                    }
                } catch (Throwable t) { MorpheUiPrimitives.toast(context, "Failed to copy: " + t.getMessage()); }
            });
        });
    }

    public static void shareSession(Activity a, SessionInfo s) { shareSessionFile(a, s, false, null, "ALL", null); }
    public static void copyToClipboard(Context c, SessionInfo s) { copyGitHubMarkdown(c, s, null, "ALL"); }
    public static void copyToClipboard(Context c, SessionInfo s, String q, String lvl) { copyGitHubMarkdown(c, s, q, lvl); }

    public static void clearAllSessions(Runnable onComplete) {
        IO_EXECUTOR.execute(() -> {
            try {
                File[] files = listSessionFilesSorted(getLogsDir());
                if (files != null) {
                    for (File f : files) {
                        if (sCurrentSessionFile == null || !f.getAbsolutePath().equals(sCurrentSessionFile.getAbsolutePath())) f.delete();
                    }
                }
            } catch (Throwable ignored) {}
            if (onComplete != null) MAIN_HANDLER.post(onComplete);
        });
    }
}
