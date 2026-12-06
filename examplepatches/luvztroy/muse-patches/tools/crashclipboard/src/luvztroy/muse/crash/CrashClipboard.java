package luvztroy.muse.crash;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Process;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.atomic.AtomicBoolean;

public final class CrashClipboard {
    private static final AtomicBoolean INSTALLED = new AtomicBoolean(false);
    private static Context appContext;
    private static Thread.UncaughtExceptionHandler previous;

    private CrashClipboard() {
    }

    public static void install(Context context) {
        if (context == null || !INSTALLED.compareAndSet(false, true)) return;
        try {
            appContext = context.getApplicationContext();
            if (appContext == null) appContext = context;
            previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                @Override
                public void uncaughtException(Thread thread, Throwable error) {
                    try {
                        copyToClipboard(buildReport(thread, error));
                    } catch (Throwable ignored) {
                    }
                    Thread.UncaughtExceptionHandler handler = previous;
                    if (handler != null && handler != this) {
                        handler.uncaughtException(thread, error);
                    } else {
                        Process.killProcess(Process.myPid());
                        System.exit(10);
                    }
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static String buildReport(Thread thread, Throwable error) {
        StringBuilder out = new StringBuilder();
        out.append("Muse crash log\n");
        try {
            Context context = appContext;
            if (context != null) {
                out.append("Package: ").append(context.getPackageName()).append('\n');
                try {
                    PackageInfo info = context.getPackageManager()
                            .getPackageInfo(context.getPackageName(), 0);
                    out.append("Version: ").append(info.versionName)
                            .append(" (").append(info.versionCode).append(")\n");
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        out.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n');
        out.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        out.append("Thread: ").append(thread == null ? "?" : thread.getName()).append("\n\n");
        StringWriter writer = new StringWriter();
        if (error != null) error.printStackTrace(new PrintWriter(writer));
        out.append(writer.toString());
        return out.toString();
    }

    private static void copyToClipboard(String text) {
        Context context = appContext;
        if (context == null) return;
        ClipboardManager clipboard =
                (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard != null) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Muse crash log", text));
        }
    }
}
