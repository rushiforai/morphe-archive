package app.flip.voicelog;

import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Process;
import android.provider.MediaStore;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Records this app's own logcat (all of its processes) into Downloads/morphe-voice-logcat-<time>.txt,
 * so a log can be collected from the phone without a computer.
 * Started by a content provider before Application.onCreate when enabled, and can be toggled on/off
 * live from Patch settings without repatching or restarting the app.
 */
public class VoiceLog extends ContentProvider {
    private static final String TAG = "MorpheVoiceLog";
    private static final String PREFS_NAME = "morphe_patch_settings";
    private static final String KEY_DEBUGLOG_ENABLED = "debuglog_enabled";
    private static final String META_START_ENABLED = "app.flip.voicelog.START_ENABLED";
    private static final long MAX_BYTES = 8L * 1024 * 1024;

    private static final Object LOCK = new Object();
    private static volatile boolean enabled;
    private static volatile boolean running;
    private static volatile String currentFileName = "";
    private static volatile java.lang.Process activeProcess;
    private static int generation;

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            boolean shouldStart = resolveInitialEnabled(ctx);
            enabled = shouldStart;
            if (shouldStart) {
                start(ctx);
            }
        }
        return true;
    }

    private static boolean resolveInitialEnabled(Context context) {
        Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        SharedPreferences prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        if (prefs.contains(KEY_DEBUGLOG_ENABLED)) {
            return prefs.getBoolean(KEY_DEBUGLOG_ENABLED, false);
        }
        try {
            ApplicationInfo ai = app.getPackageManager().getApplicationInfo(
                    app.getPackageName(), PackageManager.GET_META_DATA);
            if (ai != null && ai.metaData != null && ai.metaData.containsKey(META_START_ENABLED)) {
                return ai.metaData.getBoolean(META_START_ENABLED, false);
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static void start(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        final int myGen;
        final String name;
        synchronized (LOCK) {
            enabled = true;
            if (running) return;
            running = true;
            myGen = ++generation;
            name = "morphe-voice-logcat-"
                    + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
            currentFileName = name;
        }
        Thread thread = new Thread(() -> run(app, name, myGen), "MorpheVoiceLog");
        thread.setDaemon(true);
        thread.start();
    }

    static void stop() {
        java.lang.Process procToKill;
        synchronized (LOCK) {
            enabled = false;
            running = false;
            generation++;
            procToKill = activeProcess;
            activeProcess = null;
        }
        if (procToKill != null) {
            try {
                procToKill.destroy();
            } catch (Throwable ignored) {
            }
        }
        Log.w(TAG, "Debug log capture stopped");
    }

    private static void run(Context context, String name, int myGen) {
        OutputStream out = null;
        java.lang.Process logcat = null;
        try {
            out = open(context, name);
            if (out == null) return;
            String header = "Morphe Voice logcat, pid " + Process.myPid() + ", " + Build.MANUFACTURER + " " + Build.MODEL
                    + ", Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n";
            out.write(header.getBytes(StandardCharsets.UTF_8));
            out.flush();

            // Own-UID logs only (no READ_LOGS needed); includes the last part of the buffer.
            logcat = Runtime.getRuntime().exec(new String[]{"logcat", "-v", "threadtime", "-T", "2000"});
            synchronized (LOCK) {
                if (generation != myGen || !enabled) {
                    logcat.destroy();
                    return;
                }
                activeProcess = logcat;
            }
            Log.w(TAG, "Debug log capture started: Downloads/" + name);

            BufferedReader reader = new BufferedReader(new InputStreamReader(logcat.getInputStream(), StandardCharsets.UTF_8));
            long written = header.length();
            long lastFlush = System.currentTimeMillis();
            String line;
            while (enabled && generation == myGen && (line = reader.readLine()) != null) {
                byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
                out.write(bytes);
                written += bytes.length;
                long now = System.currentTimeMillis();
                if (now - lastFlush > 1000) {
                    out.flush();
                    lastFlush = now;
                }
                if (written > MAX_BYTES) {
                    out.write("\n--- log size limit reached, stopped ---\n".getBytes(StandardCharsets.UTF_8));
                    break;
                }
            }
            if (!enabled) {
                out.write("\n--- debug log stopped ---\n".getBytes(StandardCharsets.UTF_8));
            }
            out.flush();
        } catch (Throwable t) {
            if (enabled && generation == myGen) {
                Log.e(TAG, "Log capture failed", t);
            }
        } finally {
            if (logcat != null) {
                try {
                    logcat.destroy();
                } catch (Throwable ignored) {
                }
            }
            synchronized (LOCK) {
                if (generation == myGen) {
                    running = false;
                    activeProcess = null;
                }
            }
            try {
                if (out != null) out.close();
            } catch (Throwable ignored) {
            }
        }
    }

    private static OutputStream open(Context context, String name) throws Exception {
        if (Build.VERSION.SDK_INT < 29) {
            File dir = context.getExternalFilesDir(null);
            return dir == null ? null : new FileOutputStream(new File(dir, name));
        }
        ContentResolver resolver = context.getContentResolver();
        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
        Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        return uri == null ? null : resolver.openOutputStream(uri, "w");
    }

    /** Called at the start of FirebaseMessagingService's intent handler: logs every push that arrives. */
    public static void onPush(Intent intent) {
        if (!enabled) return;
        try {
            StringBuilder sb = new StringBuilder("PUSH action=").append(intent == null ? null : intent.getAction());
            Bundle extras = intent == null ? null : intent.getExtras();
            if (extras != null) {
                for (String key : extras.keySet()) {
                    @SuppressWarnings("deprecation")
                    Object value = extras.get(key);
                    String text = String.valueOf(value);
                    if (text.length() > 400) text = text.substring(0, 400) + "...";
                    sb.append("\n  ").append(key).append(" = ").append(text);
                }
            }
            Log.w(TAG, sb.toString());
        } catch (Throwable t) {
            Log.e(TAG, "onPush logging failed", t);
        }
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (method == null) return null;
        Context ctx = getContext();
        if ("setEnabled".equals(method)) {
            boolean enable = "true".equalsIgnoreCase(arg);
            if (ctx != null) {
                Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
                app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_DEBUGLOG_ENABLED, enable)
                        .apply();
            }
            if (enable) {
                start(ctx);
            } else {
                stop();
            }
            return buildStatusBundle();
        }
        if ("status".equals(method)) {
            return buildStatusBundle();
        }
        return null;
    }

    private static Bundle buildStatusBundle() {
        Bundle b = new Bundle();
        b.putBoolean("installed", true);
        b.putBoolean("enabled", enabled);
        b.putBoolean("running", running);
        b.putString("fileName", currentFileName == null ? "" : currentFileName);
        return b;
    }

    @Override
    public Cursor query(Uri uri, String[] p, String s, String[] a, String o) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String s, String[] a) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String s, String[] a) {
        return 0;
    }
}
