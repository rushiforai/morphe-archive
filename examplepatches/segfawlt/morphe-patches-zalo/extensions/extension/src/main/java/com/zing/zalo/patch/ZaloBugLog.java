package com.zing.zalo.patch;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bounded local bug/crash logger stored in private app files (no personal or chat data).
 */
public final class ZaloBugLog {
    public static final String KEY_BUG_LOG_ENABLED = "bug_log_enabled";
    private static final String LOG_FILE_NAME = "zalo_tweaks_buglog.txt";
    private static final int MAX_LOG_BYTES = 256 * 1024;
    private static final int TRIM_TO_BYTES = 160 * 1024;
    private static final Object LOCK = new Object();
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);

    private static volatile Context sAppContext;
    private static volatile boolean sEnabled = true;

    private ZaloBugLog() {
    }

    public static void install(Context ctx) {
        if (ctx != null) {
            Context app = ctx.getApplicationContext();
            sAppContext = app != null ? app : ctx;
            try {
                SharedPreferences prefs = sAppContext.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE);
                sEnabled = prefs.getBoolean(KEY_BUG_LOG_ENABLED, true);
            } catch (Throwable ignored) {
            }
        }
        if (!INSTALLED.compareAndSet(false, true)) {
            return;
        }
        try {
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable throwable) {
                    try {
                        e("UncaughtException", "Thread: " + (thread != null ? thread.getName() : "unknown"), throwable);
                    } catch (Throwable ignored) {
                    }
                    if (previous != null) {
                        previous.uncaughtException(thread, throwable);
                    }
                }
            });
            i("ZaloBugLog", "installed (bundle v" + ZaloBuildInfo.version() + ")");
        } catch (Throwable t) {
            Log.e("ZaloTweaks", "ZaloBugLog.install failed", t);
        }
    }

    public static boolean isEnabled(Context ctx) {
        if (ctx != null) {
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE);
                sEnabled = prefs.getBoolean(KEY_BUG_LOG_ENABLED, true);
            } catch (Throwable ignored) {
            }
        }
        return sEnabled;
    }

    public static void setEnabled(Context ctx, boolean enabled) {
        sEnabled = enabled;
        Context target = ctx != null ? ctx : sAppContext;
        if (target != null) {
            try {
                target.getSharedPreferences(ZaloTweaks.PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean(KEY_BUG_LOG_ENABLED, enabled)
                    .apply();
            } catch (Throwable ignored) {
            }
        }
        if (enabled) {
            i("ZaloBugLog", "logging enabled");
        }
    }

    public static void i(String tag, String msg) {
        appendLine("I", tag, msg, null);
    }

    public static void e(String tag, String msg, Throwable t) {
        Log.e("ZaloTweaks", "[" + tag + "] " + msg, t);
        appendLine("E", tag, msg, t);
    }

    private static void appendLine(String level, String tag, String msg, Throwable t) {
        if (!sEnabled) {
            return;
        }
        Context ctx = resolveContext();
        if (ctx == null) {
            return;
        }
        try {
            String ts = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date());
            StringBuilder sb = new StringBuilder();
            sb.append(ts).append(' ').append(level).append('/').append(tag != null ? tag : "ZaloTweaks")
                .append(": ").append(msg != null ? msg : "").append('\n');
            if (t != null) {
                StringWriter sw = new StringWriter();
                PrintWriter pw = new PrintWriter(sw);
                t.printStackTrace(pw);
                pw.flush();
                sb.append(sw.toString());
                if (!sw.toString().endsWith("\n")) {
                    sb.append('\n');
                }
            }
            byte[] entry = sb.toString().getBytes(StandardCharsets.UTF_8);
            synchronized (LOCK) {
                File file = new File(ctx.getFilesDir(), LOG_FILE_NAME);
                if (file.exists() && file.length() + entry.length > MAX_LOG_BYTES) {
                    trimFileLocked(file, TRIM_TO_BYTES);
                }
                FileOutputStream fos = new FileOutputStream(file, true);
                try {
                    fos.write(entry);
                } finally {
                    fos.close();
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void trimFileLocked(File file, int keepBytes) {
        try {
            byte[] all = readFileBytes(file);
            if (all.length <= keepBytes) {
                return;
            }
            int start = all.length - keepBytes;
            while (start < all.length && all[start] != '\n') {
                start++;
            }
            if (start < all.length) {
                start++;
            } else {
                start = all.length - keepBytes;
            }
            FileOutputStream fos = new FileOutputStream(file, false);
            try {
                fos.write(all, start, all.length - start);
            } finally {
                fos.close();
            }
        } catch (Throwable ignored) {
        }
    }

    public static String buildReport(Context ctx) {
        Context target = ctx != null ? ctx : resolveContext();
        StringBuilder sb = new StringBuilder();
        sb.append("=== Zalo Tweaks Bug Report ===\n");
        sb.append("Bundle version: ").append(ZaloBuildInfo.version()).append('\n');
        if (target != null) {
            try {
                PackageInfo pi = target.getPackageManager().getPackageInfo(target.getPackageName(), 0);
                long verCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
                sb.append("Zalo app: ").append(pi.packageName)
                    .append(" ").append(pi.versionName).append(" (").append(verCode).append(")\n");
            } catch (Throwable ignored) {
            }
        }
        sb.append("Android: ").append(Build.VERSION.RELEASE)
            .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        sb.append("Toggles: ")
            .append("zstyle=").append(ZaloTweaks.hideZStyle())
            .append(", media=").append(ZaloTweaks.hideMediaBox())
            .append(", biz=").append(ZaloTweaks.hideBizBox())
            .append(", contacts=").append(ZaloTweaks.hideContactsTab())
            .append(", discovery=").append(ZaloTweaks.hideDiscoveryTab())
            .append(", timeline=").append(ZaloTweaks.hideTimelineTab())
            .append(", video=").append(ZaloTweaks.hideZaloVideo())
            .append(", feedCards=").append(ZaloTweaks.hideFeedCards())
            .append(", hideSeen=").append(ZaloTweaks.hideMySeen())
            .append("\n\n=== Log ===\n");

        if (target != null) {
            synchronized (LOCK) {
                File file = new File(target.getFilesDir(), LOG_FILE_NAME);
                if (file.exists() && file.length() > 0) {
                    try {
                        sb.append(new String(readFileBytes(file), StandardCharsets.UTF_8));
                    } catch (Throwable t) {
                        sb.append("(failed to read log: ").append(t.getMessage()).append(")\n");
                    }
                } else {
                    sb.append("(empty)\n");
                }
            }
        } else {
            sb.append("(no context)\n");
        }
        return sb.toString();
    }

    public static void exportLog(Context ctx) {
        if (ctx == null) {
            return;
        }
        boolean vi = ZaloTweaksUI.isVietnamese(ctx);
        String report = buildReport(ctx);
        String fileName = "ZaloTweaks-buglog-"
            + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";

        if (Build.VERSION.SDK_INT >= 29) {
            try {
                ContentResolver resolver = ctx.getContentResolver();
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream os = resolver.openOutputStream(uri);
                    if (os != null) {
                        try {
                            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8));
                            writer.write(report);
                            writer.flush();
                        } finally {
                            os.close();
                        }
                        ContentValues done = new ContentValues();
                        done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                        resolver.update(uri, done, null, null);
                        Toast.makeText(
                            ctx,
                            vi ? "Đã lưu nhật ký vào Tải xuống: " + fileName : "Saved bug log to Downloads: " + fileName,
                            Toast.LENGTH_LONG
                        ).show();
                        return;
                    }
                }
            } catch (Throwable t) {
                e("ZaloBugLog", "Downloads export failed, falling back to share/clipboard", t);
            }
        }

        // Fallback: copy to clipboard and launch share sheet.
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Zalo Tweaks Bug Log", report));
            }
        } catch (Throwable ignored) {
        }

        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_SUBJECT, fileName);
            share.putExtra(Intent.EXTRA_TEXT, report);
            Intent chooser = Intent.createChooser(share, vi ? "Chia sẻ nhật ký lỗi" : "Share bug log");
            if (!(ctx instanceof Activity)) {
                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            ctx.startActivity(chooser);
        } catch (Throwable t) {
            Toast.makeText(
                ctx,
                vi ? "Đã sao chép nhật ký lỗi vào bộ nhớ tạm" : "Copied bug log to clipboard",
                Toast.LENGTH_LONG
            ).show();
        }
    }

    public static void clearLog(Context ctx) {
        Context target = ctx != null ? ctx : resolveContext();
        if (target == null) {
            return;
        }
        synchronized (LOCK) {
            try {
                File file = new File(target.getFilesDir(), LOG_FILE_NAME);
                if (file.exists()) {
                    file.delete();
                }
            } catch (Throwable ignored) {
            }
        }
        boolean vi = ZaloTweaksUI.isVietnamese(target);
        Toast.makeText(
            target,
            vi ? "Đã xóa nhật ký lỗi" : "Bug log cleared",
            Toast.LENGTH_SHORT
        ).show();
    }

    private static Context resolveContext() {
        if (sAppContext != null) {
            return sAppContext;
        }
        try {
            return com.zing.zalocore.CoreUtility.getAppContext();
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static byte[] readFileBytes(File file) throws Exception {
        FileInputStream fis = new FileInputStream(file);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(file.length(), MAX_LOG_BYTES));
            byte[] buf = new byte[4096];
            int n;
            while ((n = fis.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } finally {
            fis.close();
        }
    }
}
