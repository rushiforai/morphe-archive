package app.voidhack.extension.applemusic.diagnostics;

import android.app.ActivityManager;
import android.app.Application;
import android.app.ApplicationExitInfo;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Process;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public final class PatchDiagnostics {
    private static final String CRASH = "crash_capture_enabled";
    private static final String DEBUG = "debug_logging_enabled";
    private static volatile SharedPreferences preferences;
    private static volatile boolean crashEnabled = true;
    private static volatile boolean debugEnabled;
    static volatile DiagnosticsStore store;

    private PatchDiagnostics() {}

    public static synchronized void install(Application app) {
        try {
            if (store != null) return;
            preferences = app.getSharedPreferences("voidhack_diagnostics", Context.MODE_PRIVATE);
            crashEnabled = preferences.getBoolean(CRASH, true);
            debugEnabled = preferences.getBoolean(DEBUG, false);
            store = new DiagnosticsStore(new File(app.getFilesDir(), "voidhack_diagnostics"));
            ensureCrashHandler(app);
            if (crashEnabled && Build.VERSION.SDK_INT >= 30) {
                new Thread(() -> {
                    try {
                        ExitHistory.collect(app);
                    } catch (Exception | LinkageError ignored) {}
                }, "Nich87 exits").start();
            }
        } catch (Throwable ignored) {
            // Diagnostics must not prevent the application from starting.
        }
    }

    public static synchronized void ensureCrashHandler(Application app) {
        try {
            if (store == null) install(app);
            Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
            if (store != null && !(current instanceof CrashHandler)) {
                Thread.setDefaultUncaughtExceptionHandler(new CrashHandler(current));
            }
        } catch (Throwable ignored) {}
    }

    static final class CrashHandler implements Thread.UncaughtExceptionHandler {
        private final Thread.UncaughtExceptionHandler previous;
        private static final ThreadLocal<Boolean> writing = new ThreadLocal<>();
        private final ThreadLocal<Boolean> active = new ThreadLocal<>();

        CrashHandler(Thread.UncaughtExceptionHandler previous) {
            this.previous = previous;
        }

        @Override public void uncaughtException(Thread thread, Throwable error) {
            // Apple can install a handler that captured an earlier wrapper during startup.
            if (active.get() != null) return;
            active.set(true);
            boolean outer = writing.get() == null;
            try {
                if (outer) {
                    writing.set(true);
                    if (crashEnabled && store != null) store.emergencyWrite(thread, error);
                }
            } finally {
                try {
                    if (previous != null) previous.uncaughtException(thread, error);
                } catch (Throwable ignored) {
                    // Never retry a broken handler or let its failure replace the original crash.
                } finally {
                    if (outer) writing.remove();
                    active.remove();
                }
            }
        }
    }

    public static boolean crashEnabled() { return crashEnabled; }
    public static boolean debugEnabled() { return debugEnabled; }

    static void setCrashEnabled(boolean enabled) throws Exception {
        if (enabled && !crashEnabled) store.ignoreExitsThrough(System.currentTimeMillis());
        preferences.edit().putBoolean(CRASH, enabled).apply();
        crashEnabled = enabled;
    }

    static void setDebugEnabled(boolean enabled) {
        preferences.edit().putBoolean(DEBUG, enabled).apply();
        debugEnabled = enabled;
    }

    private static final class ExitHistory {
        static void collect(Application app) {
            ActivityManager manager = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
            List<ApplicationExitInfo> exits = manager.getHistoricalProcessExitReasons(app.getPackageName(), 0, 64);
            for (int i = exits.size() - 1; i >= 0 && crashEnabled; i--) {
                ApplicationExitInfo exit = exits.get(i);
                int reason = exit.getReason();
                long time = exit.getTimestamp();
                int pid = exit.getPid();
                String name = reasonName(reason);
                try {
                    if (name == null || !store.needsExit(time, pid, reason)) continue;
                    String text = name + " • " + exit.getProcessName() + " (pid " + pid
                            + ", status " + exit.getStatus() + ")\n"
                            + (exit.getDescription() == null ? "" : exit.getDescription()) + trace(exit);
                    if (crashEnabled) store.recordExit(time, pid, reason, text);
                } catch (Exception ignored) {}
            }
        }

        private static String reasonName(int reason) {
            switch (reason) {
                case ApplicationExitInfo.REASON_CRASH: return "App crash";
                case ApplicationExitInfo.REASON_CRASH_NATIVE: return "Native crash";
                case ApplicationExitInfo.REASON_ANR: return "ANR";
                case ApplicationExitInfo.REASON_LOW_MEMORY: return "System low-memory kill";
                case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "Excessive resource usage";
                case ApplicationExitInfo.REASON_SIGNALED: return "Terminated by signal";
                default: return null;
            }
        }

        private static String trace(ApplicationExitInfo exit) {
            try (InputStream input = exit.getTraceInputStream()) {
                if (input == null) return "";
                return "\n" + ProcessLogs.trace(ProcessLogs.read(input, 32 * 1024),
                        Build.VERSION.SDK_INT >= 31 && exit.getReason() == ApplicationExitInfo.REASON_CRASH_NATIVE);
            } catch (Exception ignored) {
                return "\n[Trace unavailable]";
            }
        }
    }

    public static String captureOwnLogcat() throws Exception {
        int pid = Process.myPid();
        String[] command = Build.VERSION.SDK_INT >= 24
                ? new String[]{"logcat", "-d", "-v", "threadtime", "--pid=" + pid, "-t", "500"}
                : new String[]{"logcat", "-d", "-v", "threadtime", "-t", "500"};
        java.lang.Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        FutureTask<byte[]> task = new FutureTask<>(() -> {
            try (InputStream input = process.getInputStream()) {
                return ProcessLogs.read(input, 128 * 1024);
            }
        });
        try {
            Thread reader = new Thread(task, "Nich87 logcat");
            reader.setDaemon(true);
            reader.start();
            byte[] data = task.get(3, TimeUnit.SECONDS);
            return ProcessLogs.ownLines(new String(data, StandardCharsets.UTF_8), pid);
        } finally {
            if (Build.VERSION.SDK_INT >= 26) process.destroyForcibly();
            else process.destroy();
            task.cancel(true);
        }
    }
}
