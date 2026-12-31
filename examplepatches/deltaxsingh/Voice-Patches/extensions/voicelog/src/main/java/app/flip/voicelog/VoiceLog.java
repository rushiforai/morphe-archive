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
    private static final Object OUT_LOCK = new Object();
    private static volatile boolean enabled;
    private static volatile boolean running;
    private static volatile boolean crashHandlerInstalled;
    private static volatile String currentFileName = "";
    private static volatile OutputStream activeOut;
    private static volatile java.lang.Process activeProcess;
    private static int generation;

    private static final String[] LOGCAT_CMD = new String[]{"logcat", "-v", "threadtime", "-T", "2000"};

    private static final String[] INCLUDE_TOKENS = {
            "Morphe",
            "GmsGcm",
            "McsService",
            "GmsGcmTrigger",
            "BroadcastQueueInjector",
            "GreezeManager",
            "SwipeUpClean",
            "MorpheReliability",
            "googlevoice",
            "VoipConnection",
            "FirebaseMessaging",
            "CallForeground",
            "CallStyle",
            "BAL_BLOCK",
    };

    private static final String[] PROTECTED_TOKENS = {
            "Morphe",
            "MorpheReliability",
            "AndroidRuntime",
            "FATAL EXCEPTION",
            "CallStyle",
            "BAL_BLOCK",
            "Force stopping",
    };

    private static final String[] EXCLUDE_TOKENS = {
            // Visual / UI compositor noise
            "SurfaceFlinger",
            "SurfaceComposer",
            "LayerHistory",
            "BLAST",
            "InsetsSource",
            "CoreBackPreview",
            "Kumiho",
            "RenderEngine",
            "VRI[",
            "WindowManager: ",
            "ViewRootImpl",
            "ExpandableNotifRow",
            "AppIconSolution",
            "HoneySpace",
            "StatusBarIconView",
            "LegacyNotificationIconArea",
            "StackScroller",
            "NowBarItemManager",
            "NowBarCallCard",
            "NowBarCard",
            "OngoingActivity",
            "InsignificantCoordinator",
            "InputDispatcher",
            "ImeTracker",
            "GoogleInputMethodService",
            "DesktopModeLaunchParamsModifier",
            "TaskLaunchParamsModifier",
            // Samsung One UI noise
            "SGM:",
            "SDHMS:",
            "SemApe",
            "PkgPredictorService",
            "AppButtonsPrefCtl",
            "ManageStorage",
            "Bubbles :",
            "ChangeTransitionController",
            "FreecessHandler",
            "FreecessController",
            "NotifHistoryProto",
            "NotificationContentView",
            "io_stats:",
            "[AirCmd]",
            "MdnieScenarioControl",
            "ScreenCurtainController",
            "SystemKeyManager",
            "Pageboost",
            "Layer   :",
            "WindowManagerShell:",
            "WindowManagerServiceExt:",
            "InsetsController:",
            // Xiaomi HyperOS noise
            "MiuiInputUtil",
            "MiInputBoostRt",
            "MIUIInput",
            "SchedBoost",
            "PerfBoostPolicy",
            "ScrollScenario",
            "PowerInsight_",
            "HyperHeroTag",
            "MiuiDecoration",
            "DynamicIsland",
            "GameBoosterService",
            "ProcessMonitor",
            "SSRU-RUS",
            "HyperComm_AppMonitor",
            "PerfEngineController",
            "hyper_launcher_app",
            "TransitionImpl",
            "TransitionChain",
            "SmartPower",
            "Aurogon",
            "AppCachedDataRepo",
            "PowerRankHelperHolder",
            "MiuiFreeform",
            "MiuiMultiWindow",
            // Misc camera / install-time noise
            "CameraProviderManager",
            "reported as REPLACED, but missing application info",
    };

    private static volatile Object activeShizukuProcess;
    private static volatile String activeCaptureMode = "own-uid";
    private static volatile boolean activeOwnUidFallback;
    private static volatile boolean shizukuUpgradeListenerRegistered;

    @Override
    public boolean onCreate() {
        Context ctx = getContext();
        if (ctx != null) {
            registerShizukuUpgradeListenerOnce(ctx);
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

    private static void registerShizukuUpgradeListenerOnce(Context context) {
        if (context == null || shizukuUpgradeListenerRegistered) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        synchronized (LOCK) {
            if (shizukuUpgradeListenerRegistered) return;
            shizukuUpgradeListenerRegistered = true;
        }
        try {
            Class<?> bridge = Class.forName("app.flip.emergency.ShizukuBridge");
            java.lang.reflect.Method addListener = bridge.getMethod("addOnAuthorizedListener", Runnable.class);
            addListener.invoke(null, (Runnable) () -> upgradeToShizukuIfNeeded(app));
        } catch (Throwable ignored) {
        }
    }

    private static void upgradeToShizukuIfNeeded(Context context) {
        if (context == null || !enabled) return;
        java.lang.Process procToKill;
        synchronized (LOCK) {
            if (!enabled || !running || !activeOwnUidFallback) {
                return;
            }
            Log.w(TAG, "Shizuku attached after cold start; upgrading capture to shizuku-unified");
            activeOwnUidFallback = false;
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
        start(context);
    }

    static void start(Context context) {
        if (context == null) return;
        final Context app = context.getApplicationContext() != null ? context.getApplicationContext() : context;
        registerShizukuUpgradeListenerOnce(app);
        final int myGen;
        final String name;
        synchronized (LOCK) {
            installCrashHandlerOnce();
            enabled = true;
            if (running) return;
            running = true;
            activeOwnUidFallback = false;
            myGen = ++generation;
            name = "morphe-voice-logcat-"
                    + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(new Date()) + ".txt";
            currentFileName = name;
        }
        Thread thread = new Thread(() -> run(app, name, myGen), "MorpheVoiceLog");
        thread.setDaemon(true);
        thread.start();
    }

    private static void installCrashHandlerOnce() {
        if (crashHandlerInstalled) return;
        crashHandlerInstalled = true;
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                if (enabled) {
                    OutputStream out = activeOut;
                    if (out != null) {
                        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US)
                                .format(new Date());
                        String threadName = thread != null ? thread.getName() : "unknown";
                        String report = "\n=== UNCAUGHT EXCEPTION ===\n"
                                + "Time: " + timestamp + " | PID: " + Process.myPid()
                                + " | Thread: " + threadName + "\n"
                                + Log.getStackTraceString(throwable)
                                + "=== END UNCAUGHT EXCEPTION ===\n";
                        byte[] bytes = report.getBytes(StandardCharsets.UTF_8);
                        synchronized (OUT_LOCK) {
                            OutputStream current = activeOut;
                            if (current != null) {
                                current.write(bytes);
                                current.flush();
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            if (previous != null) {
                previous.uncaughtException(thread, throwable);
            }
        });
    }

    static void stop() {
        java.lang.Process procToKill;
        Object shizukuProcToKill;
        synchronized (LOCK) {
            enabled = false;
            running = false;
            generation++;
            procToKill = activeProcess;
            activeProcess = null;
            shizukuProcToKill = activeShizukuProcess;
            activeShizukuProcess = null;
        }
        if (procToKill != null) {
            try {
                procToKill.destroy();
            } catch (Throwable ignored) {
            }
        }
        destroyShizukuProcess(shizukuProcToKill);
        Log.w(TAG, "Debug log capture stopped");
    }

    private static Object tryStartShizukuLogcat(Context context) {
        try {
            Class<?> bridge = Class.forName("app.flip.emergency.ShizukuBridge");
            java.lang.reflect.Method start = bridge.getMethod(
                    "startStreamingProcess", Context.class, String[].class);
            return start.invoke(null, context, (Object) LOGCAT_CMD);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static java.io.InputStream getShizukuInputStream(Object shizukuProc) {
        if (shizukuProc == null) return null;
        try {
            return (java.io.InputStream) shizukuProc.getClass().getMethod("getInputStream").invoke(shizukuProc);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void destroyShizukuProcess(Object shizukuProc) {
        if (shizukuProc == null) return;
        try {
            shizukuProc.getClass().getMethod("destroy").invoke(shizukuProc);
        } catch (Throwable ignored) {
        }
    }

    private static boolean containsAny(String line, String[] tokens) {
        for (String token : tokens) {
            if (line.contains(token)) return true;
        }
        return false;
    }

    private static boolean isCrashBurstTrigger(String line) {
        return line.contains("FATAL EXCEPTION")
                || line.contains("E AndroidRuntime:")
                || line.contains("CallStyle notifications");
    }

    private static boolean isCrashContinuation(String line) {
        return line.contains("AndroidRuntime")
                || line.contains("System.err")
                || line.contains("ActivityManager:")
                || line.contains("\tat ")
                || line.contains("    at ")
                || line.contains("Caused by:")
                || line.contains("Suppressed:");
    }

    private static boolean isCriticalLine(String line) {
        return line.contains("AndroidRuntime")
                || line.contains("FATAL")
                || line.contains("Exception")
                || line.contains("Morphe")
                || line.contains("CallStyle")
                || line.contains("Force stopping");
    }

    private static void run(Context context, String name, int myGen) {
        OutputStream out = null;
        java.lang.Process logcat = null;
        Object shizukuProc = null;
        try {
            out = open(context, name);
            if (out == null) return;

            java.io.InputStream inputStream = null;
            Object candidate = tryStartShizukuLogcat(context);
            if (candidate != null) {
                inputStream = getShizukuInputStream(candidate);
                if (inputStream != null) {
                    shizukuProc = candidate;
                    activeCaptureMode = "shizuku-unified";
                    activeOwnUidFallback = false;
                } else {
                    destroyShizukuProcess(candidate);
                }
            }
            if (inputStream == null) {
                activeCaptureMode = "own-uid";
                activeOwnUidFallback = true;
                // Own-UID logs only (no READ_LOGS needed); includes the last part of the buffer.
                logcat = Runtime.getRuntime().exec(LOGCAT_CMD);
                inputStream = logcat.getInputStream();
            }

            synchronized (LOCK) {
                if (generation != myGen || !enabled) {
                    if (logcat != null) logcat.destroy();
                    destroyShizukuProcess(shizukuProc);
                    return;
                }
                activeProcess = logcat;
                activeShizukuProcess = shizukuProc;
            }
            synchronized (OUT_LOCK) {
                activeOut = out;
            }

            String header = "Morphe Voice logcat (" + activeCaptureMode + "), pid " + Process.myPid()
                    + ", " + Build.MANUFACTURER + " " + Build.MODEL
                    + ", Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n";
            byte[] headerBytes = header.getBytes(StandardCharsets.UTF_8);
            synchronized (OUT_LOCK) {
                out.write(headerBytes);
                out.flush();
            }
            Log.w(TAG, "Debug log capture started (" + activeCaptureMode + "): Downloads/" + name);

            boolean filterShizuku = shizukuProc != null;
            int crashBurstLines = 0;
            long crashBurstUntilMs = 0L;

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            long written = headerBytes.length;
            long lastFlush = System.currentTimeMillis();
            String line;
            while (enabled && generation == myGen && (line = reader.readLine()) != null) {
                long now = System.currentTimeMillis();
                if (filterShizuku) {
                    if (isCrashBurstTrigger(line)) {
                        crashBurstLines = 60;
                        crashBurstUntilMs = now + 2000L;
                    } else if (crashBurstLines > 0 && now <= crashBurstUntilMs && isCrashContinuation(line)) {
                        crashBurstLines--;
                    } else if (!containsAny(line, INCLUDE_TOKENS)) {
                        continue;
                    } else if (!containsAny(line, PROTECTED_TOKENS) && containsAny(line, EXCLUDE_TOKENS)) {
                        continue;
                    }
                }
                byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
                boolean critical = isCriticalLine(line);
                synchronized (OUT_LOCK) {
                    out.write(bytes);
                    written += bytes.length;
                    if (critical || now - lastFlush > 1000) {
                        out.flush();
                        lastFlush = now;
                    }
                    if (written > MAX_BYTES) {
                        out.write("\n--- log size limit reached, stopped ---\n".getBytes(StandardCharsets.UTF_8));
                        out.flush();
                        break;
                    }
                }
            }
            synchronized (OUT_LOCK) {
                if (!enabled) {
                    out.write("\n--- debug log stopped ---\n".getBytes(StandardCharsets.UTF_8));
                }
                out.flush();
            }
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
            destroyShizukuProcess(shizukuProc);
            synchronized (LOCK) {
                if (generation == myGen) {
                    running = false;
                    activeProcess = null;
                    activeShizukuProcess = null;
                }
            }
            synchronized (OUT_LOCK) {
                if (activeOut == out) {
                    activeOut = null;
                }
                if (out != null) {
                    try {
                        out.close();
                    } catch (Throwable ignored) {
                    }
                }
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
        b.putString("captureMode", activeCaptureMode == null ? "own-uid" : activeCaptureMode);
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
