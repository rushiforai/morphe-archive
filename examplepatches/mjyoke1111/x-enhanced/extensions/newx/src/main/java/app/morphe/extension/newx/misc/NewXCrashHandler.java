package app.morphe.extension.newx.misc;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import app.morphe.extension.crimera.logging.LogSanitizer;
import app.morphe.extension.newx.utils.NewXUtils;
import app.morphe.extension.shared.Utils;

/**
 * Captures uncaught NewX crashes to a sanitized log file and surfaces a notification
 * with share and copy-to-clipboard actions.
 *
 * <p>The report is written synchronously to app-private storage so it survives
 * scoped storage restrictions, then re-surfaced once on the next launch (when the
 * process is healthy enough to toast and notify reliably).</p>
 */
public final class NewXCrashHandler implements Thread.UncaughtExceptionHandler {
    static final String EXTRA_CRASH_PATH = "app.morphe.extension.newx.extra.CRASH_PATH";
    static final int MAX_REPORT_CHARS = 128 * 1024;
    /** Kept small enough to never trigger PendingIntent TransactionTooLargeException over Binder. */
    static final int MAX_SHARE_CHARS = 8 * 1024;

    private static final String PREFS_NAME = "piko_newx_crash";
    private static final String KEY_PENDING_CRASH = "pending_crash_path";
    private static final String CRASH_DIRECTORY = "piko-newx-crash";
    private static final String CHANNEL_ID = "piko_newx_crash";
    private static final int NOTIFICATION_ID = 0x50494B58;
    private static final int MAX_OLD_FILES = 5;
    private static final String TRUNCATION_SUFFIX = "\n[text truncated]";
    private static final LogSanitizer SANITIZER = LogSanitizer.withExtraKeys(
            "bounce[_-]?deeplink",
            "x-csrf-token",
            "auth[_-]?token",
            "ct0",
            "twid"
    );
    private static final Pattern AUTH_BEARER_PATTERN =
            Pattern.compile("(?i)\\bAuthorization\\s*:\\s*Bearer\\s+[A-Za-z0-9._~+/=-]+");
    private static final Pattern BEARER_PATTERN =
            Pattern.compile("(?i)\\bBearer\\s+[A-Za-z0-9._~+/=-]+");
    private static final String AUTH_BEARER_PLACEHOLDER = "\u0000AUTH_BEARER_REDACTED\u0000";
    private static final String BEARER_PLACEHOLDER = "\u0000BEARER_REDACTED\u0000";
    private static final Pattern URL_QUERY_PATTERN =
            Pattern.compile("(https?://[^\\s?#]+)\\?[^\\s#]+");
    private static final Pattern API_KEY_PATTERN =
            Pattern.compile("\\b(sk-[A-Za-z0-9_-]{12,}|AIza[0-9A-Za-z_-]{20,}|ghp_[A-Za-z0-9]{20,})\\b");

    private static volatile boolean installed;
    private static final ThreadLocal<Boolean> IN_CRASH_HANDLER = new ThreadLocal<>();

    private final Context context;
    private final Thread.UncaughtExceptionHandler defaultHandler;

    private NewXCrashHandler(Context context, Thread.UncaughtExceptionHandler defaultHandler) {
        this.context = context;
        this.defaultHandler = defaultHandler;
    }

    /**
     * Installs the crash handler and surfaces any crash left pending by the
     * previous process. Safe to call once from application init.
     */
    public static synchronized void install(Context context) {
        if (context == null) return;
        Context applicationContext = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        if (!installed) {
            installed = true;
            Thread.UncaughtExceptionHandler current = Thread.getDefaultUncaughtExceptionHandler();
            if (!(current instanceof NewXCrashHandler)) {
                Thread.setDefaultUncaughtExceptionHandler(
                        new NewXCrashHandler(applicationContext, current));
            }
        }
        try {
            pruneOldFilesAsync(applicationContext);
            showPendingCrash(applicationContext);
        } catch (Throwable ignored) {
            // Diagnostics must never break app startup.
        }
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        if (!Boolean.TRUE.equals(IN_CRASH_HANDLER.get())) {
            IN_CRASH_HANDLER.set(Boolean.TRUE);
            try {
                // Persist synchronously; notification and toast are surfaced once on the next launch
                // when the process is healthy, avoiding duplicate notifications and Binder hazards.
                saveCrashReport(context, thread, throwable);
            } catch (Throwable ignored) {
                // The original handler must still run even if reporting fails.
            } finally {
                IN_CRASH_HANDLER.remove();
            }
        }
        if (defaultHandler != null && defaultHandler != this) {
            defaultHandler.uncaughtException(thread, throwable);
            return;
        }
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(10);
    }

    /** Redacts auth tokens, bearer credentials, API keys, and sensitive URLs/query params. */
    static String sanitize(String value) {
        if (value == null || value.isEmpty()) return value;
        String sanitized = value;
        boolean hasBearer = NewXUtils.containsIgnoreCaseAscii(sanitized, "bearer");
        if (hasBearer) {
            if (NewXUtils.containsIgnoreCaseAscii(sanitized, "authorization")) {
                sanitized = AUTH_BEARER_PATTERN.matcher(sanitized).replaceAll(AUTH_BEARER_PLACEHOLDER);
            }
            sanitized = BEARER_PATTERN.matcher(sanitized).replaceAll(BEARER_PLACEHOLDER);
        }
        if (sanitized.contains("sk-") || sanitized.contains("AIza") || sanitized.contains("ghp_")) {
            sanitized = API_KEY_PATTERN.matcher(sanitized).replaceAll("[redacted]");
        }
        try {
            sanitized = SANITIZER.sanitize(sanitized);
        } catch (Throwable ignored) {
            // Fallback if LogSanitizer is unavailable: at least strip query parameters from URLs.
            if (sanitized.indexOf('?') >= 0 && sanitized.contains("://")) {
                sanitized = URL_QUERY_PATTERN.matcher(sanitized).replaceAll("$1?[redacted]");
            }
        }
        if (hasBearer) {
            sanitized = sanitized.replace(AUTH_BEARER_PLACEHOLDER, "Authorization: Bearer [redacted]");
            sanitized = sanitized.replace(BEARER_PLACEHOLDER, "Bearer [redacted]");
        }
        return sanitized;
    }

    /** Pure report assembly; kept android-free so it stays unit-testable. */
    static String formatReport(
            String deviceInfo,
            String appInfo,
            String threadName,
            String stackTrace) {
        String safeDeviceInfo = deviceInfo != null ? sanitize(deviceInfo) : "Unavailable";
        String safeAppInfo = appInfo != null ? sanitize(appInfo) : "Unavailable";
        String safeThreadName = threadName != null ? sanitize(threadName) : "unknown";
        String safeStackTrace = stackTrace != null ? sanitize(stackTrace) : "Unavailable";
        StringBuilder report = new StringBuilder();
        report.append("--- Device Info ---\n").append(safeDeviceInfo).append("\n\n");
        report.append("--- App Info ---\n").append(safeAppInfo).append("\n\n");
        report.append("Thread: ").append(safeThreadName).append("\n\n");
        report.append("--- Stack Trace ---\n");
        int headroom = MAX_REPORT_CHARS - TRUNCATION_SUFFIX.length() - report.length();
        if (headroom < 0) headroom = 0;
        report.append(boundText(safeStackTrace, headroom));
        return report.toString();
    }

    static String boundText(String value, int maxChars) {
        if (value == null) return "";
        if (maxChars < 0) maxChars = 0;
        if (value.length() <= maxChars) return value;
        return value.substring(0, maxChars) + TRUNCATION_SUFFIX;
    }

    static File saveCrashReport(Context context, Throwable throwable) throws IOException {
        return saveCrashReport(context, Thread.currentThread(), throwable);
    }

    static File saveCrashReport(Context context, Thread thread, Throwable throwable) throws IOException {
        String stackTrace;
        try {
            stackTrace = Log.getStackTraceString(throwable);
        } catch (Throwable ignored) {
            stackTrace = String.valueOf(throwable);
        }
        String threadName;
        try {
            threadName = thread != null ? thread.getName() : Thread.currentThread().getName();
        } catch (Throwable ignored) {
            threadName = "unknown";
        }
        String report = formatReport(
                collectDeviceInfo(), collectAppInfo(context), threadName, stackTrace);
        File directory = crashDirectory(context);
        if (!directory.isDirectory() && !directory.mkdirs()) {
            throw new IOException("Could not create crash directory");
        }
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss-SSS", Locale.US)
                .format(new Date());
        File destination = new File(directory, "x-enhanced-crash-" + timestamp + ".txt");
        writeBytes(destination, report.getBytes(StandardCharsets.UTF_8));
        crashPrefs(context).edit().putString(KEY_PENDING_CRASH, destination.getAbsolutePath()).commit();
        return destination;
    }

    /** Resolves the crash file referenced by a share/copy action, if it still exists. */
    static File reportForIntent(Context context, Intent intent) {
        if (intent != null) {
            File fromExtra = fileIfExists(intent.getStringExtra(EXTRA_CRASH_PATH));
            if (fromExtra != null) return fromExtra;
        }
        File pending = fileIfExists(crashPrefs(context).getString(KEY_PENDING_CRASH, null));
        if (pending != null) return pending;
        return newestCrashFile(context);
    }

    static String readBounded(File file, int maxChars) {
        if (file == null || !file.isFile()) return null;
        try (InputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            int total = 0;
            int cap = Math.max(maxChars, 0) * 4;
            while ((read = input.read(buffer)) != -1) {
                int remaining = cap - total;
                if (remaining <= 0) break;
                output.write(buffer, 0, Math.min(read, remaining));
                total += Math.min(read, remaining);
            }
            return boundText(output.toString(StandardCharsets.UTF_8.name()), maxChars);
        } catch (Throwable ignored) {
            return null;
        }
    }

    static PendingIntent actionIntent(Context context, Class<?> receiver, File report, int requestCode) {
        Intent intent = new Intent(context, receiver);
        intent.setAction(receiver.getName() + ".ACTION");
        intent.putExtra(EXTRA_CRASH_PATH, report.getAbsolutePath());
        return PendingIntent.getBroadcast(context, requestCode, intent, pendingIntentFlags());
    }

    /**
     * Direct share intent for the notification action. Android 12+ blocks
     * notification trampolines, so share must not hop through a broadcast
     * receiver that calls startActivity; it launches the chooser directly.
     */
    static PendingIntent shareIntent(Context context, File report) {
        String text = shareText(report);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, "X Enhanced crash log: " + report.getName());
        share.putExtra(Intent.EXTRA_TEXT, text != null ? text : report.getName());
        Intent chooser = Intent.createChooser(share, "Share crash log");
        return PendingIntent.getActivity(context, 1, chooser, pendingIntentFlags());
    }

    static String shareText(File report) {
        String raw = readBounded(report, MAX_SHARE_CHARS);
        return raw == null ? null : sanitize(raw);
    }

    static String readSanitizedBounded(File report, int maxChars) {
        String raw = readBounded(report, maxChars);
        return raw == null ? null : sanitize(raw);
    }

    private static int pendingIntentFlags() {
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            flags |= PendingIntent.FLAG_IMMUTABLE;
        }
        return flags;
    }

    /**
     * Throws to simulate a crash for testing crash logging. Uses {@link Error}
     * instead of {@link Exception} so it escapes the settings action try/catch
     * and reaches this handler as an uncaught throwable.
     */
    public static void testCrash(String source) {
        throw new AssertionError("X Enhanced requested test crash" + (source != null ? ": " + source : ""));
    }

    static void showToast(Context context, String message) {
        if (context == null || message == null) return;
        Runnable show = () -> {
            try {
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            } catch (Throwable ignored) {
            }
        };
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                show.run();
                return;
            }
            new Handler(Looper.getMainLooper()).post(show);
        } catch (Throwable ignored) {
        }
    }

    private static void showPendingCrash(Context context) {
        SharedPreferences prefs = crashPrefs(context);
        File pending = fileIfExists(prefs.getString(KEY_PENDING_CRASH, null));
        if (pending == null) return;
        prefs.edit().remove(KEY_PENDING_CRASH).apply();
        showToast(context, "X Enhanced crash detected, log saved: " + pending.getName());
        try {
            showCrashNotification(context, pending);
        } catch (Throwable ignored) {
        }
    }

    private static void pruneOldFilesAsync(Context context) {
        try {
            Thread pruner = new Thread(() -> pruneOldFiles(context), "piko-newx-crash-prune");
            pruner.setDaemon(true);
            pruner.start();
        } catch (Throwable ignored) {
        }
    }

    static void showCrashNotification(Context context, File report) {
        if (context == null || report == null) return;
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null || !notificationsAllowed(context)) return;
        createChannel(manager);
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(context);
        }
        String preview = readSanitizedBounded(report, 512);
        builder.setSmallIcon(android.R.drawable.stat_notify_error)
                .setContentTitle("X Enhanced crash detected")
                .setContentText("Crash log saved: " + report.getName())
                .setStyle(new Notification.BigTextStyle().bigText(
                        preview != null ? preview : report.getName()))
                .addAction(android.R.drawable.ic_menu_share, "Share",
                        shareIntent(context, report))
                .addAction(android.R.drawable.ic_menu_edit, "Copy",
                        actionIntent(context, NewXCrashCopyReceiver.class, report, 2))
                .setAutoCancel(true);
        PendingIntent content = launchIntent(context);
        if (content != null) builder.setContentIntent(content);
        try {
            manager.notify(NOTIFICATION_ID, builder.build());
        } catch (Throwable ignored) {
            // Missing runtime permission or a dead manager must not crash the reporter.
        }
    }

    private static PendingIntent launchIntent(Context context) {
        try {
            Intent launch = context.getPackageManager()
                    .getLaunchIntentForPackage(context.getPackageName());
            if (launch == null) return null;
            return PendingIntent.getActivity(context, 0, launch, pendingIntentFlags());
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean notificationsAllowed(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                return context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void createChannel(NotificationManager manager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        try {
            manager.createNotificationChannel(new NotificationChannel(
                    CHANNEL_ID, "X Enhanced crash logs", NotificationManager.IMPORTANCE_HIGH));
        } catch (Throwable ignored) {
        }
    }

    static String collectDeviceInfo() {
        try {
            return "Brand: " + Build.BRAND + "\n"
                    + "Model: " + Build.MODEL + "\n"
                    + "OS Version: " + Build.VERSION.RELEASE + "\n"
                    + "SDK Level: " + Build.VERSION.SDK_INT;
        } catch (Throwable ignored) {
            return "Unavailable";
        }
    }

    static String collectAppInfo(Context context) {
        try {
            PackageManager manager = context.getPackageManager();
            PackageInfo info = manager.getPackageInfo(context.getPackageName(), 0);
            String patchVersion;
            try {
                patchVersion = Utils.getPatchesReleaseVersion();
            } catch (Throwable ignored) {
                patchVersion = "Unknown";
            }
            return "Package Name: " + context.getPackageName() + "\n"
                    + "Version Name: " + info.versionName + "\n"
                    + "Version Code: " + info.versionCode + "\n"
                    + "Patch version: " + patchVersion;
        } catch (Throwable ignored) {
            return "Unavailable";
        }
    }

    /** Returns saved crash report files ordered newest-first. */
    static List<File> listCrashFiles(Context context) {
        if (context == null) return Collections.emptyList();
        try {
            File[] files = crashDirectory(context).listFiles();
            if (files == null || files.length == 0) return Collections.emptyList();
            Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
            List<File> result = new ArrayList<>(files.length);
            for (File file : files) {
                if (file.isFile()) result.add(file);
            }
            return result;
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static void pruneOldFiles(Context context) {
        try {
            File directory = crashDirectory(context);
            File[] files = directory.listFiles();
            if (files == null || files.length <= MAX_OLD_FILES) return;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            for (int index = 0; index < files.length - MAX_OLD_FILES; index++) {
                try {
                    // Never delete the file a posted notification may still reference.
                    if (files[index].getAbsolutePath().equals(
                            crashPrefs(context).getString(KEY_PENDING_CRASH, null))) {
                        continue;
                    }
                    files[index].delete();
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static File newestCrashFile(Context context) {
        try {
            File[] files = crashDirectory(context).listFiles();
            if (files == null || files.length == 0) return null;
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));
            return files[files.length - 1].isFile() ? files[files.length - 1] : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static File fileIfExists(String path) {
        if (path == null || path.isEmpty()) return null;
        try {
            File file = new File(path);
            return file.isFile() ? file : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static File crashDirectory(Context context) {
        return new File(context.getFilesDir(), CRASH_DIRECTORY);
    }

    private static SharedPreferences crashPrefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    private static void writeBytes(File destination, byte[] bytes) throws IOException {
        try (OutputStream output = new FileOutputStream(destination, false)) {
            output.write(bytes);
            output.flush();
        }
    }
}
