package dev.vortexnode.sbrowserx.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class SBrowserXLogManager {
    private static final String TAG = "SBrowserXLog";
    private static final String LAST_CRASH_FILE = "sbrowserx_last_crash.txt";
    private static final String DOWNLOAD_SUBDIR = "SBrowserX-logs";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static volatile boolean sCrashHandlerInstalled = false;

    private SBrowserXLogManager() {}

    public static synchronized void installCrashHandler(final Context ctx) {
        if (sCrashHandlerInstalled || ctx == null) return;
        final Context appCtx = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        if (previous instanceof SbxCrashHandler) {
            sCrashHandlerInstalled = true;
            return;
        }
        Thread.setDefaultUncaughtExceptionHandler(new SbxCrashHandler(appCtx, previous));
        sCrashHandlerInstalled = true;
    }

    private static final class SbxCrashHandler implements Thread.UncaughtExceptionHandler {
        private final Context appCtx;
        private final Thread.UncaughtExceptionHandler previous;

        SbxCrashHandler(Context appCtx, Thread.UncaughtExceptionHandler previous) {
            this.appCtx = appCtx;
            this.previous = previous;
        }

        @Override
        public void uncaughtException(Thread thread, Throwable throwable) {
            try {
                String report = buildCrashReport(appCtx, thread, throwable);
                writeInternalCrash(appCtx, report);
                SBrowserXPrefs.setPendingCrashDialog(appCtx, true);
                try {
                    saveLogToDownloads(appCtx, report, "sbrowserx-crash");
                } catch (Throwable ignored) {}
            } catch (Throwable ignored) {}
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            } else {
                Process.killProcess(Process.myPid());
                System.exit(10);
            }
        }
    }

    private static boolean isRu(Context ctx) {
        String lang = Locale.getDefault().getLanguage();
        return "ru".equalsIgnoreCase(lang);
    }

    private static String timestamp() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date());
    }

    private static String readableTimestamp() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date());
    }

    private static String buildHeader(Context ctx, String kind) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== SBrowserX ").append(kind).append(" ===\n");
        sb.append("Time: ").append(readableTimestamp()).append('\n');
        sb.append("SBrowserX: v").append(SBrowserXChangelogDialog.CURRENT_VERSION).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("PID: ").append(Process.myPid()).append('\n');
        if (ctx != null) {
            sb.append("Debug logging: ").append(SBrowserXPrefs.isDebugLoggingEnabled(ctx)).append('\n');
        }
        sb.append('\n');
        return sb.toString();
    }

    private static String capturePidLogcat(Context ctx, int maxLines) {
        StringBuilder sb = new StringBuilder();
        java.lang.Process proc = null;
        try {
            int pid = Process.myPid();
            long clearSince = ctx != null ? SBrowserXPrefs.getLogClearSinceMs(ctx) : 0L;
            String[] cmd;
            if (clearSince > 0L) {
                String sinceStr = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date(clearSince));
                cmd = new String[]{
                        "logcat", "-d", "-v", "threadtime", "-T", sinceStr, "-t", String.valueOf(maxLines), "--pid=" + pid
                };
            } else {
                cmd = new String[]{
                        "logcat", "-d", "-v", "threadtime", "-t", String.valueOf(maxLines), "--pid=" + pid
                };
            }
            proc = Runtime.getRuntime().exec(cmd);
            int filteredInvalidRes = 0;
            try (BufferedReader br = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.contains("Invalid resource ID 0x00000000")) {
                        filteredInvalidRes++;
                        continue;
                    }
                    sb.append(line).append('\n');
                }
            }
            if (filteredInvalidRes > 0) {
                sb.append("[SBrowserXLogManager] Filtered ")
                  .append(filteredInvalidRes)
                  .append(" stock \"Invalid resource ID 0x00000000\" noise lines.\n");
            }
        } catch (Throwable t) {
            sb.append("logcat capture error: ").append(t).append('\n');
        } finally {
            if (proc != null) {
                try { proc.destroy(); } catch (Throwable ignored) {}
            }
        }
        return sb.toString();
    }

    private static String buildCrashReport(Context ctx, Thread thread, Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append(buildHeader(ctx, "CRASH REPORT"));
        sb.append("Thread: ").append(thread != null ? thread.getName() : "unknown").append('\n');
        sb.append("Exception:\n");
        sb.append(Log.getStackTraceString(throwable)).append('\n');
        sb.append("=== Process Logcat (tail) ===\n");
        sb.append(capturePidLogcat(ctx, 450));
        return sb.toString();
    }

    public static String collectLiveLog(Context ctx) {
        StringBuilder sb = new StringBuilder();
        sb.append(buildHeader(ctx, "DIAGNOSTIC LOG"));
        sb.append("=== Process Logcat ===\n");
        sb.append(capturePidLogcat(ctx, 1500));
        String lastCrash = readInternalCrash(ctx);
        if (lastCrash != null && !lastCrash.isEmpty()) {
            sb.append("\n=== Last Recorded Crash ===\n");
            sb.append(lastCrash);
        }
        return sb.toString();
    }

    private static void writeInternalCrash(Context ctx, String content) {
        try {
            File f = new File(ctx.getFilesDir(), LAST_CRASH_FILE);
            try (FileOutputStream fos = new FileOutputStream(f, false)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
        } catch (Throwable ignored) {}
    }

    public static String readInternalCrash(Context ctx) {
        if (ctx == null) return null;
        try {
            File f = new File(ctx.getFilesDir(), LAST_CRASH_FILE);
            if (!f.exists() || f.length() <= 0) return null;
            byte[] buf = new byte[(int) Math.min(f.length(), 512 * 1024)];
            try (FileInputStream fis = new FileInputStream(f)) {
                int read = fis.read(buf);
                if (read > 0) {
                    return new String(buf, 0, read, StandardCharsets.UTF_8);
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static void clearInternalCrash(Context ctx) {
        if (ctx == null) return;
        try {
            File f = new File(ctx.getFilesDir(), LAST_CRASH_FILE);
            if (f.exists()) f.delete();
        } catch (Throwable ignored) {}
        SBrowserXPrefs.setPendingCrashDialog(ctx, false);
    }

    public static void clearAllLogsAsync(final Activity act) {
        if (act == null) return;
        final boolean ru = isRu(act);
        new Thread(() -> {
            clearInternalCrash(act);
            SBrowserXPrefs.setLogClearSinceMs(act, System.currentTimeMillis());
            java.lang.Process proc = null;
            try {
                proc = Runtime.getRuntime().exec(new String[]{"logcat", "-c"});
                proc.waitFor();
            } catch (Throwable ignored) {
            } finally {
                if (proc != null) {
                    try { proc.destroy(); } catch (Throwable ignored) {}
                }
            }
            MAIN_HANDLER.post(() -> {
                if (!act.isFinishing() && !act.isDestroyed()) {
                    Toast.makeText(act,
                            ru ? "Логи и прошлый сбой очищены" : "Logs and last crash cleared",
                            Toast.LENGTH_SHORT).show();
                }
            });
        }, "sbx-clear-logs").start();
    }

    public static String saveLogToDownloads(Context ctx, String content, String prefix) {
        if (ctx == null || content == null) return null;
        String fileName = prefix + "-" + timestamp() + ".txt";
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentResolver cr = ctx.getContentResolver();
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                cv.put(MediaStore.Downloads.MIME_TYPE, "text/plain");
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/" + DOWNLOAD_SUBDIR);
                cv.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri uri = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri != null) {
                    try (OutputStream os = cr.openOutputStream(uri)) {
                        if (os != null) {
                            os.write(bytes);
                            os.flush();
                        }
                    }
                    cv.clear();
                    cv.put(MediaStore.Downloads.IS_PENDING, 0);
                    cr.update(uri, cv, null, null);
                    return Environment.DIRECTORY_DOWNLOADS + "/" + DOWNLOAD_SUBDIR + "/" + fileName;
                }
            } else {
                File dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), DOWNLOAD_SUBDIR);
                if (!dir.exists()) dir.mkdirs();
                File out = new File(dir, fileName);
                try (FileOutputStream fos = new FileOutputStream(out)) {
                    fos.write(bytes);
                    fos.flush();
                }
                return out.getAbsolutePath();
            }
        } catch (Throwable t) {
            Log.w(TAG, "saveLogToDownloads failed", t);
        }
        return null;
    }

    public static void saveLiveLogAsync(final Activity act) {
        if (act == null) return;
        final boolean ru = isRu(act);
        new Thread(() -> {
            String log = collectLiveLog(act);
            final String savedPath = saveLogToDownloads(act, log, "sbrowserx-log");
            MAIN_HANDLER.post(() -> {
                if (!act.isFinishing() && !act.isDestroyed()) {
                    String msg = (savedPath != null)
                            ? (ru ? "Лог сохранён: " + savedPath : "Log saved: " + savedPath)
                            : (ru ? "Не удалось сохранить лог" : "Failed to save log");
                    Toast.makeText(act, msg, Toast.LENGTH_LONG).show();
                }
            });
        }, "sbx-save-log").start();
    }

    public static void shareLiveLogAsync(final Activity act) {
        if (act == null) return;
        new Thread(() -> {
            String log = collectLiveLog(act);
            MAIN_HANDLER.post(() -> shareTextAsFile(act, log, "sbrowserx-log-" + timestamp() + ".txt"));
        }, "sbx-share-log").start();
    }

    public static void shareTextAsFile(Activity act, String content, String fileName) {
        if (act == null || content == null) return;
        final boolean ru = isRu(act);
        try {
            File dir = new File(act.getFilesDir(), "Download");
            if (!dir.exists()) dir.mkdirs();
            File outFile = new File(dir, fileName);
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                fos.write(content.getBytes(StandardCharsets.UTF_8));
                fos.flush();
            }
            Class<?> fpCls = Class.forName("androidx.core.content.FileProvider");
            Method m = fpCls.getMethod("getUriForFile", Context.class, String.class, File.class);
            Uri uri = (Uri) m.invoke(null, act, act.getPackageName() + ".FileProvider", outFile);
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.putExtra(Intent.EXTRA_SUBJECT, fileName);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            act.startActivity(Intent.createChooser(send, ru ? "Отправить лог" : "Share log"));
        } catch (Throwable t) {
            Log.w(TAG, "shareTextAsFile failed", t);
            Toast.makeText(act, ru ? "Не удалось отправить лог" : "Failed to share log", Toast.LENGTH_SHORT).show();
        }
    }

    public static void showPendingCrashDialogIfNeeded(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        if (!SBrowserXPrefs.hasPendingCrashDialog(act)) return;
        SBrowserXPrefs.setPendingCrashDialog(act, false);
        final String crashText = readInternalCrash(act);
        if (crashText == null || crashText.isEmpty()) return;
        showCrashViewerDialog(act, crashText, true);
    }

    public static void showLastCrashDialog(final Activity act) {
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        final String crashText = readInternalCrash(act);
        if (crashText == null || crashText.isEmpty()) {
            boolean ru = isRu(act);
            Toast.makeText(act, ru ? "Сохранённых сбоев нет" : "No recorded crashes", Toast.LENGTH_SHORT).show();
            return;
        }
        showCrashViewerDialog(act, crashText, false);
    }

    private static void showCrashViewerDialog(final Activity act, final String crashText, final boolean fromStartup) {
        final boolean ru = isRu(act);
        boolean night = SBrowserXHooks.isBrowserNightMode(act);
        int dialogTheme = night
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert;

        String preview = crashText.length() > 4000 ? crashText.substring(0, 4000) + "\n..." : crashText;
        ScrollView sv = new ScrollView(act);
        int pad = Math.round(16f * act.getResources().getDisplayMetrics().density);
        sv.setPadding(pad, pad / 2, pad, pad / 2);
        TextView tv = new TextView(act);
        tv.setText(fromStartup
                ? (ru ? "Предыдущая сессия завершилась сбоем. Копия отчёта сохранена в Загрузки/SBrowserX-logs.\n\n"
                        : "The previous session crashed. A copy was saved to Downloads/SBrowserX-logs.\n\n") + preview
                : preview);
        tv.setTextSize(12f);
        tv.setTypeface(android.graphics.Typeface.MONOSPACE);
        tv.setTextIsSelectable(true);
        sv.addView(tv);

        AlertDialog.Builder b = new AlertDialog.Builder(act, dialogTheme);
        b.setTitle(fromStartup
                ? (ru ? "Обнаружен сбой SBrowserX" : "SBrowserX crash detected")
                : (ru ? "Последний сбой" : "Last crash report"));
        b.setView(sv);
        b.setPositiveButton(ru ? "Отправить" : "Share", (d, w) ->
                shareTextAsFile(act, crashText, "sbrowserx-crash-" + timestamp() + ".txt"));
        b.setNeutralButton(ru ? "В Загрузки" : "Save", (d, w) -> {
            String path = saveLogToDownloads(act, crashText, "sbrowserx-crash");
            Toast.makeText(act,
                    path != null
                            ? (ru ? "Сохранено: " + path : "Saved: " + path)
                            : (ru ? "Ошибка сохранения" : "Save failed"),
                    Toast.LENGTH_LONG).show();
        });
        b.setNegativeButton(fromStartup ? (ru ? "Закрыть" : "Close") : (ru ? "Очистить" : "Clear"), (d, w) -> {
            if (!fromStartup) {
                clearInternalCrash(act);
                Toast.makeText(act, ru ? "Лог сбоя очищен" : "Crash log cleared", Toast.LENGTH_SHORT).show();
            }
        });
        b.show();
    }
}
