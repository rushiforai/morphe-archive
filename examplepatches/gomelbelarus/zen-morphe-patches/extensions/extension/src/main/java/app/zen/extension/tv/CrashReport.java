package app.zen.extension.tv;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.Charset;

/**
 * Если «Дзен» закрылся с ошибкой, при следующем запуске показывается её текст, чтобы его можно было
 * сфотографировать и прислать (на телевизоре logcat обычно недоступен).
 */
final class CrashReport {
    private static final String FILE = "zen_tv_crash.txt";
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static boolean shown;

    private CrashReport() {}

    static void install(final Application app) {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread thread, Throwable error) {
                try {
                    StringWriter sw = new StringWriter();
                    PrintWriter pw = new PrintWriter(sw);
                    pw.println("Дзен " + version(app) + ", Android " + Build.VERSION.RELEASE + " (API "
                            + Build.VERSION.SDK_INT + "), " + Build.MANUFACTURER + " " + Build.MODEL
                            + (TvMode.isTvDevice() ? ", TV" : ""));
                    pw.println("Поток: " + thread.getName());
                    error.printStackTrace(pw);
                    pw.flush();
                    FileOutputStream out = new FileOutputStream(new File(app.getFilesDir(), FILE));
                    try {
                        out.write(sw.toString().getBytes(UTF8));
                    } finally {
                        out.close();
                    }
                } catch (Throwable ignored) {
                }
                if (previous != null) previous.uncaughtException(thread, error);
            }
        });
    }

    private static String version(Context c) {
        try {
            return c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "?";
        }
    }

    static void showIfAny(final Activity activity) {
        if (shown) return;
        shown = true;
        try {
            File f = new File(activity.getFilesDir(), FILE);
            if (!f.exists()) return;
            byte[] data = new byte[(int) Math.min(f.length(), 64 * 1024)];
            FileInputStream in = new FileInputStream(f);
            int read;
            try {
                read = in.read(data);
            } finally {
                in.close();
            }
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            if (read <= 0) return;
            final String full = new String(data, 0, read, UTF8);
            // Самое полезное — начало и строки с кодом патча; ограничиваем длину для экрана.
            String[] lines = full.split("\n");
            StringBuilder sb = new StringBuilder();
            int n = 0;
            for (String line : lines) {
                String l = line.trim();
                boolean keep = n < 14 || l.startsWith("Caused by") || l.contains("app.zen.extension");
                if (keep && sb.length() < 3500) {
                    sb.append(l).append('\n');
                }
                n++;
            }
            final String text = sb.toString();
            new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Дзен закрылся с ошибкой (TV mode)")
                    .setMessage("Сфотографируйте этот текст и пришлите разработчику патчей:\n\n" + text)
                    .setPositiveButton("Закрыть", null)
                    .setNeutralButton("Копировать", new DialogInterface.OnClickListener() {
                        @Override public void onClick(DialogInterface dialog, int which) {
                            try {
                                ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                                cm.setPrimaryClip(ClipData.newPlainText("crash", full));
                                Toast.makeText(activity, "Скопировано", Toast.LENGTH_SHORT).show();
                            } catch (Throwable ignored) {
                            }
                        }
                    })
                    .show();
        } catch (Throwable t) {
            Log.e(TvMode.TAG, "crash report", t);
        }
    }
}
