package app.morphe.extension.shared.diagnostics;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import app.morphe.extension.shared.diagnostics.SafeLog;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.Utils;

/**
 * Local-First, Session-Based Diagnostic Log and Crash Manager.
 *
 * Captures:
 * 1. Uncaught crashes & exceptions with full stack traces and system diagnostics.
 * 2. In-app logger events (Morphe, GmsCore, Maps, Phenotype flags).
 * 3. Relevant process logcat messages in a bounded circular buffer.
 *
 * Sessions are stored locally in internal storage and automatically pruned to the 5 most recent sessions.
 */
public final class SessionLogManager {

    private static final String TAG = "MorpheDiagnostics";
    private static final String LOGS_DIR_NAME = "morphe_logs";
    private static final int MAX_SESSIONS = 5;
    private static final int MAX_IN_MEMORY_LOGS = 600;
    private static final long MAX_SESSION_FILE_SIZE_BYTES = 5 * 1024 * 1024L; // 5 MB safety limit per session

    private static final ExecutorService IO_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    private static final AtomicBoolean sInitialized = new AtomicBoolean(false);
    private static volatile Context sContext;
    private static volatile File sCurrentSessionFile;
    private static volatile String sCurrentSessionId;
    private static volatile long sSessionStartTime = 0;
    private static volatile boolean sLastSessionCrashed = false;
    private static volatile String sLastCrashSummary = null;
    private static volatile File sLastCrashFile = null;
    private static volatile String sLastExitReasonSummary = null;
    private static volatile boolean sSessionFileSizeExceeded = false;

    private static final Deque<String> sRecentLogBuffer = new ArrayDeque<>();
    private static final Object BUFFER_LOCK = new Object();
    private static volatile String sLastAppendedMessage = null;
    private static volatile int sAppendedRepeatCount = 0;
    private static volatile Thread.UncaughtExceptionHandler sOriginalCrashHandler;
    private static final AtomicBoolean sCrashHandlerInstalled = new AtomicBoolean(false);
    private static final ThreadLocal<Boolean> sHandlingCrash = new ThreadLocal<>();

    public static class SessionInfo {
        public final String id;
        public final File file;
        public final Date date;
        public final boolean isCurrent;
        public final boolean isCrashed;
        public final String crashSummary;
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
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault());
            String formattedDate = sdf.format(date);
            if (isCurrent) {
                return "● Current (" + formattedDate + ")";
            } else if (isCrashed) {
                return "Crashed (" + formattedDate + ")";
            } else {
                return "Session " + formattedDate;
            }
        }
    }

    private SessionLogManager() {}

    /**
     * Initialize SessionLogManager at app startup.
     */
    public static void initialize(Context context) {
        if (context == null || !sInitialized.compareAndSet(false, true)) {
            return;
        }

        sContext = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        sSessionStartTime = System.currentTimeMillis();
        sSessionFileSizeExceeded = false;

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
        sCurrentSessionId = sdf.format(new Date(sSessionStartTime));

        IO_EXECUTOR.execute(() -> {
            try {
                File dir = getLogsDir();
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                // Check if last session crashed before pruning
                checkPreviousSessionStatus(dir);

                // Prune older sessions (keep only the latest MAX_SESSIONS - 1)
                pruneOldSessions(dir);

                // Create new session file
                sCurrentSessionFile = new File(dir, "session_" + sCurrentSessionId + ".log");
                writeSessionHeader(sCurrentSessionFile);

                SafeLog.i(TAG, "Initialized session log: " + sCurrentSessionFile.getName());
            } catch (Throwable t) {
                SafeLog.e(TAG, "Failed to initialize session log file", t);
            }
        });

        // Register uncaught crash handler
        setupCrashHandler();

        // Start bounded process logcat reader in background
        startLogcatReader();
    }

    private static File getLogsDir() {
        return new File(sContext.getFilesDir(), LOGS_DIR_NAME);
    }

    private static void setupCrashHandler() {
        if (!sCrashHandlerInstalled.compareAndSet(false, true)) {
            return;
        }
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        sOriginalCrashHandler = previous;
        final Thread.UncaughtExceptionHandler[] selfRef = new Thread.UncaughtExceptionHandler[1];
        selfRef[0] = (thread, throwable) -> {
            if (Boolean.TRUE.equals(sHandlingCrash.get())) {
                if (previous != null && previous != selfRef[0]) {
                    previous.uncaughtException(thread, throwable);
                }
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
                if (next != null && next != selfRef[0]) {
                    next.uncaughtException(thread, throwable);
                }
            }
        };
        Thread.setDefaultUncaughtExceptionHandler(selfRef[0]);
    }

    private static void handleCrash(Thread thread, Throwable throwable) {
        try {
            StringWriter sw = new StringWriter();
            PrintWriter pw = new PrintWriter(sw);
            if (throwable != null) {
                throwable.printStackTrace(pw);
            } else {
                pw.println("<null throwable>");
            }
            String stackTrace = sw.toString();

            StringBuilder crashDump = new StringBuilder();
            crashDump.append("\n=======================================================\n");
            crashDump.append("[FATAL UNCAUGHT EXCEPTION] CRASH DUMP\n");
            crashDump.append("Timestamp: ").append(new Date().toString()).append("\n");
            String threadName = thread != null ? thread.getName() : "unknown";
            long threadId = thread != null ? thread.getId() : -1L;
            crashDump.append("Thread: ").append(threadName).append(" (ID: ").append(threadId).append(")\n");
            crashDump.append("Exception: ").append(throwable.getClass().getName()).append(": ").append(throwable.getMessage()).append("\n");

            Activity currentAct = Utils.getActivity();
            if (currentAct != null) {
                crashDump.append("Foreground Activity: ").append(currentAct.getClass().getName()).append("\n");
            }

            Runtime rt = Runtime.getRuntime();
            long freeMb = rt.freeMemory() / (1024 * 1024);
            long totalMb = rt.totalMemory() / (1024 * 1024);
            long maxMb = rt.maxMemory() / (1024 * 1024);
            crashDump.append("Memory: Free=").append(freeMb).append("MB, Total=").append(totalMb).append("MB, Max=").append(maxMb).append("MB\n");

            crashDump.append("\n--- STACK TRACE ---\n");
            crashDump.append(stackTrace);
            crashDump.append("\n--- RECENT BUFFER LOGS BEFORE CRASH ---\n");

            synchronized (BUFFER_LOCK) {
                for (String line : sRecentLogBuffer) {
                    crashDump.append(line).append("\n");
                }
            }
            crashDump.append("=======================================================\n");

            String fullCrash = sanitize(crashDump.toString());

            // Write synchronously to current session file (or fallback if early startup)
            if (sCurrentSessionFile != null) {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(sCurrentSessionFile, true))) {
                    writer.write(fullCrash);
                    writer.flush();
                }
                // Also rename file with _crashed suffix for instant indexing
                File crashedFile = new File(sCurrentSessionFile.getParentFile(), sCurrentSessionFile.getName().replace(".log", "_crashed.log"));
                if (sCurrentSessionFile.renameTo(crashedFile)) {
                    sCurrentSessionFile = crashedFile;
                }
            } else if (sContext != null) {
                try {
                    File dir = getLogsDir();
                    if (!dir.exists()) dir.mkdirs();
                    File fallbackFile = new File(dir, "session_" + (sCurrentSessionId != null ? sCurrentSessionId : "startup") + "_crashed.log");
                    writeSessionHeader(fallbackFile);
                    try (BufferedWriter writer = new BufferedWriter(new FileWriter(fallbackFile, true))) {
                        writer.write(fullCrash);
                        writer.flush();
                    }
                    sCurrentSessionFile = fallbackFile;
                } catch (Throwable ignored) {}
            }
        } catch (Throwable t) {
            SafeLog.e(TAG, "Error writing crash report", t);
        }
    }

    private static void writeSessionHeader(File file) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            writer.write("=======================================================\n");
            writer.write("MORPHE DIAGNOSTICS LOG SESSION\n");
            writer.write("Session ID:        " + sCurrentSessionId + "\n");
            writer.write("Start Time:        " + new Date(sSessionStartTime).toString() + "\n");
            writer.write("Android OS:        " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n");
            writer.write("Photos App Ver:    " + Utils.getAppVersionName() + "\n");
            writer.write("Morphe Patches:    " + Utils.getPatchesReleaseVersion() + "\n");
            writer.write("Package:           " + (sContext != null ? sContext.getPackageName() : "unknown") + "\n");
            String gmsStatus = checkGmsCoreStatus();
            writer.write("GmsCore Status:    " + gmsStatus + "\n");
            writer.write("=======================================================\n\n");
            writer.flush();
        } catch (Throwable t) {
            SafeLog.e(TAG, "Error writing session header", t);
        }
    }

    private static String checkGmsCoreStatus() {
        if (sContext == null) return "Context not available";
        PackageManager pm = sContext.getPackageManager();
        String[] packages = {"app.revanced.android.gms", "com.google.android.gms", "org.microg.gms.core"};
        for (String pkg : packages) {
            try {
                PackageInfo pi = pm.getPackageInfo(pkg, 0);
                boolean locGranted = pm.checkPermission(android.Manifest.permission.ACCESS_FINE_LOCATION, pkg) == PackageManager.PERMISSION_GRANTED;
                return pkg + " (v" + pi.versionName + ", LocGranted: " + (locGranted ? "YES" : "NO") + ")";
            } catch (Throwable ignored) {}
        }
        return "None detected";
    }

    private static void checkPreviousSessionStatus(File dir) {
        try {
            File[] files = dir.listFiles((d, name) -> name.startsWith("session_") && name.endsWith(".log"));
            if (files != null && files.length > 0) {
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                File latest = files[0];
                if (latest.getName().contains("_crashed")) {
                    sLastSessionCrashed = true;
                    sLastCrashFile = latest;
                    sLastCrashSummary = readCrashSummary(latest);
                } else {
                    // Check if file content contains crash marker
                    try (BufferedReader br = new BufferedReader(new FileReader(latest))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            line = sanitize(line);
                            if (line.contains("[FATAL UNCAUGHT EXCEPTION]")) {
                                sLastSessionCrashed = true;
                                sLastCrashFile = latest;
                                sLastCrashSummary = readCrashSummary(latest);
                                break;
                            }
                        }
                    }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && sContext != null) {
                String exitSummary = readHistoricalCrashReason(sContext);
                if (exitSummary != null) {
                    sLastExitReasonSummary = exitSummary;
                    if (!sLastSessionCrashed) {
                        sLastSessionCrashed = true;
                        sLastCrashSummary = exitSummary;
                    }
                }
            }
        } catch (Throwable t) {
            SafeLog.w(TAG, "Failed checking previous session", t);
        }
    }

    private static String readHistoricalCrashReason(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || context == null) {
            return null;
        }
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) return null;
            List<ApplicationExitInfo> reasons = am.getHistoricalProcessExitReasons(context.getPackageName(), 0, 5);
            if (reasons == null) return null;
            long now = System.currentTimeMillis();
            for (ApplicationExitInfo info : reasons) {
                if (info == null) continue;
                int reason = info.getReason();
                boolean isCrashReason = reason == ApplicationExitInfo.REASON_CRASH
                        || reason == ApplicationExitInfo.REASON_CRASH_NATIVE
                        || reason == ApplicationExitInfo.REASON_ANR;
                if (!isCrashReason) continue;
                long ts = info.getTimestamp();
                if (ts > 0 && (now - ts) > 24L * 60L * 60L * 1000L) continue;
                String label = reason == ApplicationExitInfo.REASON_CRASH_NATIVE
                        ? "NATIVE_CRASH"
                        : (reason == ApplicationExitInfo.REASON_ANR ? "ANR" : "JAVA_CRASH");
                String desc = info.getDescription();
                StringBuilder out = new StringBuilder();
                out.append(label).append(" (status=").append(info.getStatus())
                        .append(", at=").append(new Date(ts)).append(")");
                if (desc != null && !desc.trim().isEmpty()) {
                    out.append(": ").append(desc.trim());
                }
                return sanitize(out.toString());
            }
        } catch (Throwable t) {
            SafeLog.w(TAG, "Failed reading historical exit reasons", t);
        }
        return null;
    }

    private static String readRecentCrashExcerpt(int maxLines) {
        File crashFile = sLastCrashFile;
        if (crashFile == null || !crashFile.exists()) return null;
        StringBuilder sb = new StringBuilder();
        boolean inCrash = false;
        int count = 0;
        try (BufferedReader br = new BufferedReader(new FileReader(crashFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!inCrash) {
                    if (line.contains("[FATAL UNCAUGHT EXCEPTION]")) {
                        inCrash = true;
                    } else {
                        continue;
                    }
                }
                sb.append(sanitize(line)).append("\n");
                count++;
                if (count >= maxLines || sb.length() >= 4096) {
                    break;
                }
            }
        } catch (Throwable t) {
            SafeLog.w(TAG, "Failed reading recent crash excerpt", t);
        }
        return sb.length() > 0 ? sb.toString().trim() : null;
    }

    private static String readCrashSummary(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            StringBuilder sb = new StringBuilder();
            int linesRead = 0;
            while ((line = br.readLine()) != null && linesRead < 5) {
                if (line.contains("Exception:")) {
                    sb.append(line.trim());
                    linesRead++;
                } else if (line.contains("Foreground Activity:")) {
                    sb.append(" (").append(line.trim()).append(")");
                    linesRead++;
                }
            }
            return sb.length() > 0 ? sanitize(sb.toString()) : "App crashed unexpectedly";
        } catch (Throwable ignored) {
            return "App crashed in previous session";
        }
    }

    private static void pruneOldSessions(File dir) {
        try {
            File[] files = dir.listFiles((d, name) -> name.startsWith("session_") && name.endsWith(".log"));
            if (files != null && files.length >= MAX_SESSIONS) {
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                for (int i = MAX_SESSIONS - 1; i < files.length; i++) {
                    files[i].delete();
                }
            }
        } catch (Throwable t) {
            SafeLog.w(TAG, "Error pruning old sessions", t);
        }
    }

    /**
     * Appends an in-app log entry from Morphe Logger with consecutive repeat compaction.
     */
    public static void appendLog(String tag, String level, String message, Throwable ex) {
        if (message == null) return;

        String sanitizedMsg = sanitize(message);

        // Repetition compaction: suppress consecutive identical messages
        String repeatNotice = null;
        synchronized (BUFFER_LOCK) {
            if (sanitizedMsg.equals(sLastAppendedMessage) && ex == null) {
                sAppendedRepeatCount++;
                return;
            } else {
                if (sAppendedRepeatCount > 0) {
                    repeatNotice = "  ... [repeated " + sAppendedRepeatCount + " times]";
                    sAppendedRepeatCount = 0;
                }
                sLastAppendedMessage = sanitizedMsg;
            }
        }

        SimpleDateFormat timeFmt = new SimpleDateFormat("HH:mm:ss.SSS", Locale.US);
        String timestamp = timeFmt.format(new Date());

        StringBuilder entry = new StringBuilder();
        if (repeatNotice != null) {
            entry.append(repeatNotice).append("\n");
        }
        entry.append(timestamp).append(" [").append(level).append("] ").append(tag).append(": ").append(sanitizedMsg);

        if (ex != null) {
            entry.append("\n  Exception: ").append(ex.getClass().getName()).append(": ").append(ex.getMessage());
            StringWriter sw = new StringWriter();
            ex.printStackTrace(new PrintWriter(sw));
            String stack = sw.toString();
            // Cap stacktrace in log lines to 6 frames
            String[] lines = stack.split("\n");
            for (int i = 0; i < Math.min(lines.length, 7); i++) {
                entry.append("\n  ").append(lines[i].trim());
            }
        }

        String logLine = sanitize(entry.toString());

        synchronized (BUFFER_LOCK) {
            if (sRecentLogBuffer.size() >= MAX_IN_MEMORY_LOGS) {
                sRecentLogBuffer.pollFirst();
            }
            sRecentLogBuffer.addLast(logLine);
        }

        // Asynchronously persist to current session file
        final File targetFile = sCurrentSessionFile;
        if (targetFile != null && !sSessionFileSizeExceeded) {
            IO_EXECUTOR.execute(() -> {
                if (targetFile.length() >= MAX_SESSION_FILE_SIZE_BYTES) {
                    if (!sSessionFileSizeExceeded) {
                        sSessionFileSizeExceeded = true;
                        try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, true))) {
                            writer.write("--- [Morphe Diagnostics: Session file size exceeded 5MB limit. Log persistence halted for this session] ---");
                            writer.newLine();
                        } catch (Throwable ignored) {}
                    }
                    return;
                }
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(targetFile, true))) {
                    writer.write(logLine);
                    writer.newLine();
                } catch (Throwable ignored) {}
            });
        }
    }

    private static void startLogcatReader() {
        Thread logcatThread = new Thread(() -> {
            Process process = null;
            BufferedReader reader = null;
            BufferedWriter fileWriter = null;
            File activeFile = null;
            int flushCountdown = 0;

            try {
                int myPid = android.os.Process.myPid();
                List<String> cmd = new ArrayList<>();
                cmd.add("logcat");
                cmd.add("-v");
                cmd.add("time");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    cmd.add("--pid=" + myPid);
                }

                process = new ProcessBuilder(cmd).redirectErrorStream(true).start();
                reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

                String line;
                while (!Thread.currentThread().isInterrupted() && (line = reader.readLine()) != null) {
                    if (isRelevantLogcatLine(line)) {
                        String sanitized = sanitize(line);
                        synchronized (BUFFER_LOCK) {
                            if (sRecentLogBuffer.size() >= MAX_IN_MEMORY_LOGS) {
                                sRecentLogBuffer.pollFirst();
                            }
                            sRecentLogBuffer.addLast(sanitized);
                        }

                        File current = sCurrentSessionFile;
                        if (current != null) {
                            if (fileWriter == null || activeFile == null || !activeFile.equals(current)) {
                                if (fileWriter != null) {
                                    try { fileWriter.flush(); fileWriter.close(); } catch (Throwable ignored) {}
                                }
                                try {
                                    fileWriter = new BufferedWriter(new FileWriter(current, true));
                                    activeFile = current;
                                } catch (Throwable t) {
                                    fileWriter = null;
                                    activeFile = null;
                                }
                            }

                            if (fileWriter != null) {
                                try {
                                    if (current.length() >= MAX_SESSION_FILE_SIZE_BYTES) {
                                        if (!sSessionFileSizeExceeded) {
                                            sSessionFileSizeExceeded = true;
                                            fileWriter.write("--- [Morphe Diagnostics: Session file size exceeded 5MB limit. Log persistence halted for this session] ---");
                                            fileWriter.newLine();
                                            fileWriter.flush();
                                        }
                                        continue;
                                    }
                                    fileWriter.write(sanitized);
                                    fileWriter.newLine();
                                    boolean isUrgent = line.contains("FATAL") || line.contains("Exception") ||
                                                       line.contains("Error") || line.contains(" E/") ||
                                                       line.contains("DEBUG   :") || line.contains("crash_dump");
                                    if (isUrgent || ++flushCountdown >= 5) {
                                        fileWriter.flush();
                                        flushCountdown = 0;
                                    }
                                } catch (Throwable ignored) {}
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                SafeLog.d(TAG, "Logcat capture completed or unavailable: " + t.getMessage());
            } finally {
                if (fileWriter != null) try { fileWriter.flush(); fileWriter.close(); } catch (Throwable ignored) {}
                if (reader != null) try { reader.close(); } catch (Throwable ignored) {}
                if (process != null) process.destroy();
            }
        }, "Morphe-LogcatReader");
        logcatThread.setDaemon(true);
        logcatThread.setPriority(Thread.MIN_PRIORITY);
        logcatThread.start();
    }

    private static boolean isExcludedLogcatLine(String line) {
        if (line == null) return true;
        // 1. Skip duplicate Morphe logger entries (already logged directly via appendLog)
        if (line.contains("morphe: ") || line.contains("I/morphe") || line.contains("D/morphe") || line.contains("[INFO] ") || line.contains("[ERROR] ")) {
            return true;
        }
        // 2. Framework UI / System churn
        if (line.contains("ImeTracker") ||
            line.contains("DynamiteContextFactory") ||
            line.contains("ProviderInstaller") ||
            line.contains("GraphicsEnvironment") ||
            line.contains("nativeloader") ||
            line.contains("JobInfo") ||
            line.contains("requestLayout() improperly called") ||
            line.contains("PRAGMA journal_mode=TRUNCATE") ||
            line.contains("Not starting debugger since process cannot load")) {
            return true;
        }
        return false;
    }

    private static boolean isRelevantLogcatLine(String line) {
        if (line == null || isExcludedLogcatLine(line)) return false;

        // Fatal and runtime crashes
        if (line.contains("AndroidRuntime") ||
            line.contains("FATAL EXCEPTION") ||
            line.contains("DEBUG   :") ||
            line.contains("crash_dump") ||
            line.contains("Fatal signal")) {
            return true;
        }

        // Uncaught exceptions & standard errors
        if (line.contains("Exception") ||
            line.contains("Error") ||
            line.contains("System.err") ||
            line.contains("StrictMode") ||
            line.contains(" E/") ||
            line.contains(" F/")) {
            return true;
        }

        // Warnings from Morphe or critical database warnings
        if (line.contains("W/morphe") || line.contains("E/morphe")) {
            return true;
        }

        // Specific sub-features of interest
        if (line.contains("GmsCore") ||
            line.contains("GmsMap") ||
            line.contains("Mapbox") ||
            line.contains("PhenotypeFlag")) {
            return true;
        }

        return false;
    }

    public static String sanitize(String input) {
        return DiagnosticRedactor.sanitize(input);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Querying & Management API
    // ─────────────────────────────────────────────────────────────────────────

    public static boolean didLastSessionCrash() {
        return sLastSessionCrashed;
    }

    public static String getLastCrashSummary() {
        return sLastCrashSummary;
    }

    public static List<SessionInfo> getAllSessions() {
        List<SessionInfo> list = new ArrayList<>();
        if (sContext == null) return list;

        File dir = getLogsDir();
        if (!dir.exists()) return list;

        File[] files = dir.listFiles((d, name) -> name.startsWith("session_") && name.endsWith(".log"));
        if (files == null || files.length == 0) return list;

        Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));

        for (File f : files) {
            String name = f.getName();
            boolean isCurrent = sCurrentSessionFile != null && f.getAbsolutePath().equals(sCurrentSessionFile.getAbsolutePath());
            boolean isCrashed = name.contains("_crashed");
            String crashSummary = null;

            if (isCrashed) {
                crashSummary = readCrashSummary(f);
            }

            Date date = new Date(f.lastModified());
            list.add(new SessionInfo(name, f, date, isCurrent, isCrashed, crashSummary, f.length()));
        }

        return list;
    }

    public static String readSessionContent(SessionInfo session, String filterQuery, String levelFilter) {
        return readSessionContent(session, filterQuery, levelFilter, 0);
    }

    public static String readSessionContent(SessionInfo session, String filterQuery, String levelFilter, int maxLines) {
        if (session == null || session.file == null || !session.file.exists()) {
            return "Log file not found.";
        }

        StringBuilder headerSb = new StringBuilder();
        List<String> matchedLines = new ArrayList<>();
        String q = filterQuery != null ? filterQuery.toLowerCase(java.util.Locale.ROOT).trim() : "";
        String lvl = levelFilter != null ? levelFilter.toUpperCase(java.util.Locale.ROOT) : "ALL";

        try (BufferedReader br = new BufferedReader(new FileReader(session.file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = sanitize(line);
                if (line.startsWith("==") || line.startsWith("📱") || line.startsWith("Session") ||
                    line.startsWith("Device:") || line.startsWith("Android") || line.startsWith("Security") ||
                    line.startsWith("Photos") || line.startsWith("Morphe") || line.startsWith("MORPHE") ||
                    line.startsWith("Package:") || line.startsWith("GmsCore") || line.startsWith("Start Time:")) {
                    // Always include header lines
                    headerSb.append(line).append("\n");
                    continue;
                }

                if (!lvl.equals("ALL")) {
                    boolean matchesCategory = false;
                    if (lvl.equals("ERROR")) {
                        matchesCategory = line.contains("[ERROR]") || line.contains("FATAL") || line.contains("Exception") ||
                                          line.contains("🚨") || line.contains(" E/") || line.contains(" F/") ||
                                          line.contains("Crash") || line.contains("crash_dump") || line.contains("WindowLeaked");
                    } else if (lvl.equals("WARN")) {
                        matchesCategory = line.contains("[WARN]") || line.contains(" W/") || line.contains("Warning") || line.contains("⚠️");
                    } else if (lvl.equals("INFO")) {
                        matchesCategory = line.contains("[INFO]") || line.contains(" I/") || line.contains("ℹ️");
                    } else if (lvl.equals("MORPHE")) {
                        matchesCategory = line.contains("morphe") || line.contains("Morphe") || line.contains("app.morphe") ||
                                          line.contains("[INFO]") || line.contains("[WARN]") || line.contains("[ERROR]");
                    }
                    if (!matchesCategory) {
                        continue;
                    }
                }

                if (!q.isEmpty() && !line.toLowerCase(java.util.Locale.ROOT).contains(q)) {
                    continue;
                }

                matchedLines.add(line);
            }
        } catch (Throwable t) {
            headerSb.append("\nFailed to read log file: ").append(t.getMessage());
        }

        StringBuilder sb = new StringBuilder(headerSb);
        if (maxLines > 0 && matchedLines.size() > maxLines) {
            sb.append("\n[... Displaying latest ").append(maxLines).append(" of ").append(matchedLines.size()).append(" matching lines. Export file for complete history ...]\n\n");
            int startIndex = matchedLines.size() - maxLines;
            for (int i = startIndex; i < matchedLines.size(); i++) {
                sb.append(matchedLines.get(i)).append("\n");
            }
        } else {
            for (String l : matchedLines) {
                sb.append(l).append("\n");
            }
        }

        return sanitize(sb.toString());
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
        if (lvl != null && q != null) {
            return lvl + " + \"" + q + "\"";
        } else if (lvl != null) {
            return lvl;
        } else if (q != null) {
            return "\"" + q + "\"";
        } else {
            return "All";
        }
    }

    public static String formatGitHubReport(SessionInfo session, String content) {
        return formatGitHubReport(session, content, null, "ALL");
    }

    public static String formatGitHubReport(SessionInfo session, String content, String filterQuery, String levelFilter) {
        StringBuilder sb = new StringBuilder();
        sb.append("### Environment Information\n");
        sb.append("- **Android OS**: ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("- **Photos Version**: ").append(Utils.getAppVersionName()).append("\n");
        sb.append("- **Morphe Version**: ").append(Utils.getPatchesReleaseVersion()).append("\n");
        if (session != null) {
            sb.append("- **Session ID**: `").append(session.id).append("`\n");
            sb.append("- **Session Date**: ").append(session.date.toString()).append("\n");
            if (session.isCrashed) {
                sb.append("- **Crashed**: Yes\n");
            }
        }
        boolean isFiltered = (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) || (filterQuery != null && !filterQuery.trim().isEmpty());
        if (isFiltered) {
            sb.append("- **Active Filter**: `").append(getFilterDescription(levelFilter, filterQuery)).append("`\n");
        }
        sb.append("\n");

        if (session != null && session.isCrashed && session.crashSummary != null && !session.crashSummary.isEmpty()) {
            sb.append("### Crash Summary\n");
            sb.append("```\n").append(session.crashSummary.trim()).append("\n```\n\n");
        } else if (sLastExitReasonSummary != null || sLastCrashFile != null) {
            sb.append("### Previous Session Crash / Exit Info\n```\n");
            if (sLastExitReasonSummary != null) {
                sb.append(sLastExitReasonSummary).append("\n");
            }
            String excerpt = readRecentCrashExcerpt(60);
            if (excerpt != null) {
                if (sLastExitReasonSummary != null) sb.append("\n");
                sb.append(excerpt);
            }
            sb.append("\n```\n\n");
        }

        sb.append("<details>\n");
        sb.append("<summary>📄 Diagnostics Log (").append(isFiltered ? "Filtered: " + getFilterDescription(levelFilter, filterQuery) : "click to expand").append(")</summary>\n\n");
        sb.append("```log\n");
        if (content != null) {
            sb.append(content.trim());
        }
        sb.append("\n```\n");
        sb.append("</details>\n");

        return sanitize(sb.toString());
    }

    public static void previewAction(Activity activity, SessionInfo session, boolean markdown, String query, String level, java.util.function.Consumer<String> action) {
        IO_EXECUTOR.execute(() -> {
            String raw = readSessionContent(session, query, level, 0);
            String preview = sanitize(markdown ? formatGitHubReport(session, raw, query, level) : raw);
            MAIN_HANDLER.post(() -> {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                android.widget.TextView text = new android.widget.TextView(activity);
                text.setTextIsSelectable(true);
                text.setText(preview);
                android.widget.ScrollView scroll = new android.widget.ScrollView(activity);
                scroll.addView(text);
                app.morphe.extension.shared.settings.MorpheUiPrimitives.showStyledAlertDialog(
                    activity,
                    new android.app.AlertDialog.Builder(activity).setTitle("Review diagnostics: technical device information remains")
                        .setView(scroll).setNegativeButton("Cancel", null).setPositiveButton("Continue", (d, w) -> action.accept(preview)));
            });
        });
    }

    public static Uri exportSessionToFile(Context context, SessionInfo session, boolean asMarkdown) {
        return exportSessionToFile(context, session, asMarkdown, null, "ALL");
    }

    public static Uri exportSessionToFile(Context context, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter) {
        return exportSessionToFile(context, session, asMarkdown, filterQuery, levelFilter, null);
    }

    public static Uri exportSessionToFile(Context context, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter, String snapshot) {
        if (context == null || session == null) return null;
        try {
            boolean isFiltered = (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) || (filterQuery != null && !filterQuery.trim().isEmpty());
            String rawContent = readSessionContent(session, filterQuery, levelFilter, 0);
            String content = sanitize(snapshot != null ? snapshot : asMarkdown ? formatGitHubReport(session, rawContent, filterQuery, levelFilter) : rawContent);
            String ext = asMarkdown ? ".md" : ".log";
            String mimeType = asMarkdown ? "text/markdown" : "text/plain";
            String baseName = session.id.replace(".log", "");
            String suffix = isFiltered ? ("_" + ((levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) ? levelFilter.toLowerCase(java.util.Locale.ROOT) : "filtered")) : "";
            String fileName = "morphe_photos_diagnostics_" + baseName + suffix + ext;

            Uri resultUri = null;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Morphe");
                resultUri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (resultUri != null) {
                    try (OutputStream os = context.getContentResolver().openOutputStream(resultUri)) {
                        if (os != null) {
                            os.write(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                            os.flush();
                        }
                    }
                }
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                File targetDir = new File(downloadsDir, "Morphe");
                if (!targetDir.exists()) {
                    targetDir.mkdirs();
                }
                File targetFile = new File(targetDir, fileName);
                try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                    fos.write(content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                    fos.flush();
                }
                resultUri = Uri.fromFile(targetFile);
            }

            final String toastMsg = "✓ Saved to Downloads/Morphe/" + fileName;
            MAIN_HANDLER.post(() -> Toast.makeText(context, toastMsg, Toast.LENGTH_LONG).show());
            return resultUri;
        } catch (Throwable t) {
            SafeLog.e(TAG, "Failed exporting session to file", t);
            MAIN_HANDLER.post(() -> Toast.makeText(context, "Export failed: " + t.getMessage(), Toast.LENGTH_SHORT).show());
            return null;
        }
    }

    public static void shareSessionFile(Activity activity, SessionInfo session, boolean asMarkdown) {
        shareSessionFile(activity, session, asMarkdown, null, "ALL");
    }

    public static void shareSessionFile(Activity activity, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter) {
        shareSessionFile(activity, session, asMarkdown, filterQuery, levelFilter, null);
    }

    public static void shareSessionFile(Activity activity, SessionInfo session, boolean asMarkdown, String filterQuery, String levelFilter, String snapshot) {
        if (activity == null || session == null) return;
        IO_EXECUTOR.execute(() -> {
            try {
                String text = snapshot != null ? sanitize(snapshot) : sanitize(asMarkdown ? formatGitHubReport(session, readSessionContent(session, filterQuery, levelFilter, 0), filterQuery, levelFilter) : readSessionContent(session, filterQuery, levelFilter, 0));
                File shareDir = new File(activity.getCacheDir(), "morphe_share");
                shareDir.mkdirs();
                File[] oldShares = shareDir.listFiles();
                if (oldShares != null) for (File old : oldShares) {
                    if (System.currentTimeMillis() - old.lastModified() > 86400000L) old.delete();
                }
                File shareFile = File.createTempFile("report_", asMarkdown ? ".md" : ".log", shareDir);
                try (OutputStream out = new FileOutputStream(shareFile)) { out.write(text.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
                Uri fileUri = new Uri.Builder().scheme("content").authority(activity.getPackageName() + ".morphe.diagnostics").appendPath(shareFile.getName()).build();
                MAIN_HANDLER.post(() -> {
                    try {
                        Intent sendIntent = new Intent(Intent.ACTION_SEND);
                        sendIntent.setType(asMarkdown ? "text/markdown" : "text/plain");
                        boolean isFiltered = (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) || (filterQuery != null && !filterQuery.trim().isEmpty());
                        String subject = "Morphe Photos Diagnostics (" + session.id + (isFiltered ? " - " + getFilterDescription(levelFilter, filterQuery) : "") + ")";
                        sendIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
                        if (fileUri != null) {
                            sendIntent.putExtra(Intent.EXTRA_STREAM, fileUri);
                            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } else {
                            String raw = readSessionContent(session, filterQuery, levelFilter, 0);
                            sendIntent.putExtra(Intent.EXTRA_TEXT, asMarkdown ? formatGitHubReport(session, raw, filterQuery, levelFilter) : raw);
                        }
                        activity.startActivity(Intent.createChooser(sendIntent, "Share Diagnostics Log"));
                    } catch (Throwable t) {
                        Toast.makeText(activity, "Failed to share: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Throwable t) {
                SafeLog.e(TAG, "shareSessionFile failed", t);
            }
        });
    }

    public static void copyGitHubMarkdown(Context context, SessionInfo session) {
        copyGitHubMarkdown(context, session, null, "ALL");
    }

    public static void copyGitHubMarkdown(Context context, SessionInfo session, String filterQuery, String levelFilter) {
        if (context == null || session == null) return;
        IO_EXECUTOR.execute(() -> {
            String rawContent = readSessionContent(session, filterQuery, levelFilter, 0);
            String markdown = formatGitHubReport(session, rawContent, filterQuery, levelFilter);
            MAIN_HANDLER.post(() -> {
                try {
                    ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        ClipData clip = ClipData.newPlainText("Morphe GitHub Diagnostics", markdown);
                        cm.setPrimaryClip(clip);
                        boolean isFiltered = (levelFilter != null && !levelFilter.equalsIgnoreCase("ALL")) || (filterQuery != null && !filterQuery.trim().isEmpty());
                        String msg = isFiltered
                                ? "✓ Copied Filtered GitHub Markdown (" + getFilterDescription(levelFilter, filterQuery) + ")"
                                : "✓ Copied GitHub Markdown (pre-formatted with <details>)";
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show();
                    }
                } catch (Throwable t) {
                    Toast.makeText(context, "Failed to copy: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    public static void shareSession(Activity activity, SessionInfo session) {
        shareSessionFile(activity, session, false, null, "ALL");
    }

    public static void copyToClipboard(Context context, SessionInfo session) {
        copyGitHubMarkdown(context, session, null, "ALL");
    }

    public static void copyToClipboard(Context context, SessionInfo session, String filterQuery, String levelFilter) {
        copyGitHubMarkdown(context, session, filterQuery, levelFilter);
    }

    public static void clearAllSessions(Runnable onComplete) {
        IO_EXECUTOR.execute(() -> {
            try {
                File dir = getLogsDir();
                if (dir.exists()) {
                    File[] files = dir.listFiles((d, name) -> name.startsWith("session_") && name.endsWith(".log"));
                    if (files != null) {
                        for (File f : files) {
                            if (sCurrentSessionFile == null || !f.getAbsolutePath().equals(sCurrentSessionFile.getAbsolutePath())) {
                                f.delete();
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}

            if (onComplete != null) {
                MAIN_HANDLER.post(onComplete);
            }
        });
    }
}
