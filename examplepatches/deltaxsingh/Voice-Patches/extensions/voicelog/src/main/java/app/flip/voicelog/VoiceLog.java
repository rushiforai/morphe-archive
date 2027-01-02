package app.flip.voicelog;

import android.Manifest;
import android.app.AppOpsManager;
import android.content.ContentProvider;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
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
    private static volatile String currentFilePath = "";
    private static volatile OutputStream activeOut;
    private static volatile java.lang.Process activeProcess;
    private static int generation;

    private static final String[] LOGCAT_CMD = new String[]{"logcat", "-v", "threadtime", "-T", "2000"};

    private static final String[] ALWAYS_INCLUDE_TOKENS = {
            "MorpheVoiceLog",
            "MorpheReliability",
            "MorpheWatchdog",
            "MorpheEmergency",
            "MorphePatchSettings",
            "MorpheCallRecord",
            "MorpheCallRecorder",
            "MorpheMicroG",
            "MorpheMicroGSupport",
            "MorpheCallStyleGuard",
            "GmsGcm",
            "McsService",
            "GmsGcmTrigger",
            "googlevoice",
            "VoipCallActivity",
            "VoipConnection",
            "CallForeground",
            "CallStyle",
            "GV:ON_CALL_DISCONNECTED",
            "ANR in ",
            "BAL_BLOCK",
    };

    private static final String[] SCOPED_INCLUDE_TOKENS = {
            "GreezeManager",
            "BroadcastQueueInjector",
            "SwipeUpClean",
            "FirebaseMessaging",
            "ActivityManager",
            "Telecom",
            "PermissionManager",
            "AppOps",
            "AS.AudioService",
            "MediaFocusControl",
            "SensorPrivacyService",
            "AudioFlinger",
    };

    private static final String[] PROTECTED_TOKENS = {
            "MorpheVoiceLog",
            "MorpheReliability",
            "MorpheWatchdog",
            "MorpheEmergency",
            "MorphePatchSettings",
            "MorpheCallRecord",
            "MorpheCallRecorder",
            "MorpheMicroG",
            "MorpheCallStyleGuard",
            "AndroidRuntime",
            "FATAL EXCEPTION",
            "VoipCall",
            "VoipConnection",
            "CallForeground",
            "CallStyle",
            "birdsong",
            "WebRtc",
            "AudioRecord",
            "AudioTrack",
            "GV:ON_CALL_DISCONNECTED",
            "DISCONNECTED",
            "TIMEOUT",
            "ANR",
            "not responding",
            "SecurityException",
            "IllegalStateException",
            "BAL_BLOCK",
            "Force stopping",
            "GmsGcm",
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
            "SSRU-CpuResourceTracker",
            "MIPOWERHALSERVICE-NETLINK",
            "Unexpected non-cached process",
            "GreezeManager: can not found",
            "Calling a method in the system process without a qualified user",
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
            "hyos_spawner",
            "RecentsTaskLoader",
            "Launcher.IconCacheV2",
            "TaskWidget",
            "HyperLauncher-HyperTheme",
            "MiSightJni",
            "MiEvent",
            "SceneContextCollector",
            "iui.powerkeeper",
            "FocusPlugin",
            "AlarmScheduler-",
            "WearNotifPipeline",
            "WearNotifDismiss",
            "Notification4Watch7_NB",
            "MiuiBubbleSettings",
            "AlertCoordinator",
            // GMS / network / third-party spam
            "SpoofUtils: package name of",
            "PhenotypeService:",
            "ClearcutLoggerService:",
            "WifiNetworkFactory",
            "UntrustedWifiNetworkFactory",
            "OemPaidWifiNetworkFactory",
            "MultiInternetWifiNetworkFactory",
            "StatsigNetwork",
            "Permutive",
            "Braze v",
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

    private static boolean isOwnOrMicroGLine(String line, String myUidStr, String myAppIdTag) {
        return line.contains("googlevoice")
                || line.contains("app.morphe.android.gms")
                || line.contains("MorpheWatchdog")
                || line.contains("MorpheReliability")
                || line.contains(myUidStr)
                || (myAppIdTag != null && line.contains(myAppIdTag));
    }

    private static boolean isFromPid(String line, String pidStr) {
        if (line == null || pidStr == null || pidStr.isEmpty()) return false;
        int len = line.length();
        // logcat -v threadtime format: "MM-DD HH:MM:SS.mmm <PID> <TID> ..."
        // Extract column 3 (PID) without regex or split allocations.
        int idx = 0;
        for (int col = 0; col < 2; col++) {
            while (idx < len && line.charAt(idx) <= ' ') idx++;
            while (idx < len && line.charAt(idx) > ' ') idx++;
        }
        while (idx < len && line.charAt(idx) <= ' ') idx++;
        int start = idx;
        while (idx < len && line.charAt(idx) > ' ') idx++;
        int pidLen = pidStr.length();
        if (idx - start != pidLen) return false;
        for (int i = 0; i < pidLen; i++) {
            if (line.charAt(start + i) != pidStr.charAt(i)) return false;
        }
        return true;
    }

    private static boolean shouldIncludeLine(String line, String myPidStr, String myUidStr, String myAppIdTag) {
        if (isFromPid(line, myPidStr)) {
            return true;
        }
        if (containsAny(line, ALWAYS_INCLUDE_TOKENS)) {
            return true;
        }
        return containsAny(line, SCOPED_INCLUDE_TOKENS) && isOwnOrMicroGLine(line, myUidStr, myAppIdTag);
    }

    @SuppressWarnings("deprecation")
    private static String checkPermEntry(Context context, String perm, String label, AppOpsManager aom, boolean includeOp) {
        boolean granted = Build.VERSION.SDK_INT < 23;
        if (!granted) {
            try {
                granted = context.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
            } catch (Throwable ignored) {
            }
        }
        StringBuilder entry = new StringBuilder(label).append('=').append(granted ? "ok" : "DENIED");
        if (includeOp && aom != null && Build.VERSION.SDK_INT >= 23) {
            try {
                String op = AppOpsManager.permissionToOp(perm);
                if (op != null && !op.isEmpty()) {
                    int mode = Build.VERSION.SDK_INT >= 29
                            ? aom.unsafeCheckOpRawNoThrow(op, Process.myUid(), context.getPackageName())
                            : aom.checkOpNoThrow(op, Process.myUid(), context.getPackageName());
                    String modeLabel;
                    if (mode == AppOpsManager.MODE_ALLOWED) modeLabel = "allowed";
                    else if (mode == AppOpsManager.MODE_IGNORED) modeLabel = "ignored";
                    else if (mode == AppOpsManager.MODE_ERRORED) modeLabel = "errored";
                    else if (mode == AppOpsManager.MODE_DEFAULT) modeLabel = "default";
                    else if (Build.VERSION.SDK_INT >= 29 && mode == AppOpsManager.MODE_FOREGROUND) modeLabel = "foreground";
                    else modeLabel = "mode=" + mode;
                    entry.append('(').append(modeLabel).append(')');
                }
            } catch (Throwable ignored) {
            }
        }
        return entry.toString();
    }

    private static String buildPermissionHeader(Context context) {
        AppOpsManager aom = null;
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                aom = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
            } catch (Throwable ignored) {
            }
        }
        StringBuilder sb = new StringBuilder("Permissions: ");
        sb.append(checkPermEntry(context, Manifest.permission.RECORD_AUDIO, "RECORD_AUDIO", aom, true));
        sb.append(", ").append(checkPermEntry(context, Manifest.permission.CALL_PHONE, "CALL_PHONE", aom, false));
        sb.append(", ").append(checkPermEntry(context, Manifest.permission.READ_PHONE_STATE, "READ_PHONE_STATE", aom, true));
        if (Build.VERSION.SDK_INT >= 26) {
            sb.append(", ").append(checkPermEntry(context, "android.permission.READ_PHONE_NUMBERS", "READ_PHONE_NUMBERS", aom, false));
        }
        if (Build.VERSION.SDK_INT >= 33) {
            sb.append(", ").append(checkPermEntry(context, "android.permission.POST_NOTIFICATIONS", "POST_NOTIFICATIONS", aom, false));
        }
        @SuppressWarnings("deprecation")
        String processOutgoing = Manifest.permission.PROCESS_OUTGOING_CALLS;
        sb.append(", ").append(checkPermEntry(context, processOutgoing, "PROCESS_OUTGOING_CALLS", aom, false));
        if (Build.VERSION.SDK_INT >= 31) {
            sb.append(", ").append(checkPermEntry(context, "android.permission.BLUETOOTH_CONNECT", "BLUETOOTH_CONNECT", aom, false));
        }
        sb.append(", ").append(checkPermEntry(context, Manifest.permission.READ_CONTACTS, "READ_CONTACTS", aom, false));
        sb.append('\n');
        return sb.toString();
    }

    @SuppressWarnings("deprecation")
    private static String formatPackageEntry(PackageManager pm, String pkg) {
        try {
            PackageInfo pi = Build.VERSION.SDK_INT >= 33
                    ? pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                    : pm.getPackageInfo(pkg, 0);
            if (pi == null) return "not_installed";
            String ver = (pi.versionName != null && !pi.versionName.isEmpty()) ? ("v" + pi.versionName) : "installed";
            boolean enabled = pi.applicationInfo != null && pi.applicationInfo.enabled;
            return ver + "(enabled=" + enabled + ")";
        } catch (Throwable ignored) {
            return "not_installed";
        }
    }

    private static String buildPackagesHeader(Context context) {
        PackageManager pm = context.getPackageManager();
        if (pm == null) return "Packages: unknown\n";
        return "Packages: StockVoice=" + formatPackageEntry(pm, "com.google.android.apps.googlevoice")
                + ", MicroG=" + formatPackageEntry(pm, "app.morphe.android.gms") + "\n";
    }

    private static String sanitizePkg(String pkg) {
        if (pkg == null) return "";
        StringBuilder sb = new StringBuilder(pkg.length());
        for (int i = 0; i < pkg.length(); i++) {
            char c = pkg.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '_') {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static String readWatchdogSnapshotViaShizuku(Context context) {
        String selfPkg = sanitizePkg(context.getPackageName());
        if (selfPkg.isEmpty()) return "";
        try {
            String cmd = "PIDFILE='/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".pid'\n"
                    + "SCRIPT='/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".sh'\n"
                    + "LOGFILE='/data/local/tmp/morphe_native_watchdog_" + selfPkg + ".log'\n"
                    + "u0() { l=$(dumpsys -t 3 package \"$1\" 2>/dev/null | grep 'User 0:.*stopped=' | head -n 1); echo \"${l:-unavailable}\"; }\n"
                    + "if [ -f \"$PIDFILE\" ]; then p=$(cat \"$PIDFILE\" 2>/dev/null); "
                    + "if [ -n \"$p\" ] && kill -0 \"$p\" 2>/dev/null; then st='alive'; else st='dead'; fi; "
                    + "echo \"watchdog_pid=${p:-none} status=$st\"; else echo 'watchdog_pid=none status=not_started'; fi\n"
                    + "ver=$(grep '^# MORPHE_NWD_VER=' \"$SCRIPT\" 2>/dev/null | head -n 1); echo \"watchdog_script=${ver:-missing}\"\n"
                    + "echo \"self(" + selfPkg + ") pid=$(pidof '" + selfPkg + "' 2>/dev/null || echo none) state=$(u0 '" + selfPkg + "')\"\n"
                    + "echo \"microg(app.morphe.android.gms) pid=$(pidof 'app.morphe.android.gms' 2>/dev/null || echo none) persistent_pid=$(pidof 'app.morphe.android.gms:persistent' 2>/dev/null || echo none) state=$(u0 'app.morphe.android.gms')\"\n"
                    + "if pm path 'com.google.android.apps.googlevoice' >/dev/null 2>&1; then "
                    + "echo \"stock(com.google.android.apps.googlevoice) installed=true pid=$(pidof 'com.google.android.apps.googlevoice' 2>/dev/null || echo none) state=$(u0 'com.google.android.apps.googlevoice')\"; "
                    + "else echo 'stock(com.google.android.apps.googlevoice) installed=false'; fi\n"
                    + "if [ -f \"$LOGFILE\" ]; then tail -n 40 \"$LOGFILE\" 2>/dev/null; else echo '(no watchdog log yet)'; fi\n";
            Class<?> bridge = Class.forName("app.flip.emergency.ShizukuBridge");
            java.lang.reflect.Method exec = bridge.getMethod("exec", Context.class, String[].class, long.class);
            Object res = exec.invoke(null, context, new String[]{"sh", "-c", cmd}, 2000L);
            if (res == null) return "";
            Object outObj = res.getClass().getField("output").get(res);
            String out = outObj instanceof String ? ((String) outObj).trim() : "";
            if (out.isEmpty()) return "";
            return "\n--- Watchdog & Package Snapshot ---\n" + out + "\n--- End Snapshot ---\n";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String buildGsfIdHeader() {
        try {
            Class<?> support = Class.forName("app.flip.microg.MicroGSupport");
            Object val = support.getMethod("getGsfAndroidIdStatus").invoke(null);
            if (val instanceof String && !((String) val).isEmpty()) {
                return "GSF android_id: " + val + "\n";
            }
        } catch (Throwable ignored) {
        }
        return "";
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
                || line.contains("MorpheWatchdog")
                || line.contains("MorpheReliability")
                || line.contains("MorpheVoiceLog")
                || line.contains("MorpheEmergency")
                || line.contains("MorpheMicroGSupport")
                || line.contains("MorpheCallStyleGuard")
                || line.contains("MorpheCallRecorder")
                || line.contains("GV:ON_CALL_DISCONNECTED")
                || line.contains("ANR")
                || line.contains("not responding")
                || line.contains("CallStyle")
                || line.contains("Force stopping");
    }

    private static final class OpenedOutput {
        final OutputStream stream;
        final String displayPath;

        OpenedOutput(OutputStream stream, String displayPath) {
            this.stream = stream;
            this.displayPath = displayPath;
        }
    }

    private static void run(Context context, String name, int myGen) {
        OutputStream out = null;
        java.lang.Process logcat = null;
        Object shizukuProc = null;
        try {
            java.io.InputStream inputStream = null;
            Object candidate = tryStartShizukuLogcat(context);
            if (candidate == null) {
                // Give Shizuku's cold-start sendBinder handshake a brief window before falling back
                // to own-uid (which avoids creating a duplicate "(1)" log file on immediate upgrade).
                for (int i = 0; i < 14 && enabled && generation == myGen; i++) {
                    try {
                        Thread.sleep(25L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    candidate = tryStartShizukuLogcat(context);
                    if (candidate != null) break;
                }
            }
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
            if (generation != myGen || !enabled) {
                destroyShizukuProcess(shizukuProc);
                return;
            }
            if (inputStream == null) {
                activeCaptureMode = "own-uid";
                activeOwnUidFallback = true;
                // Own-UID logs only (no READ_LOGS needed); includes the last part of the buffer.
                logcat = Runtime.getRuntime().exec(LOGCAT_CMD);
                inputStream = logcat.getInputStream();
            }

            OpenedOutput opened = open(context, name);
            if (opened == null || opened.stream == null) {
                if (logcat != null) logcat.destroy();
                destroyShizukuProcess(shizukuProc);
                return;
            }
            out = opened.stream;
            currentFilePath = opened.displayPath;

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

            String snapshot = shizukuProc != null ? readWatchdogSnapshotViaShizuku(context) : "";
            String header = "Morphe Voice logcat (" + activeCaptureMode + "), pid " + Process.myPid()
                    + ", " + Build.MANUFACTURER + " " + Build.MODEL
                    + ", Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")\n"
                    + buildPermissionHeader(context)
                    + buildPackagesHeader(context)
                    + buildGsfIdHeader()
                    + snapshot;
            byte[] headerBytes = header.getBytes(StandardCharsets.UTF_8);
            synchronized (OUT_LOCK) {
                out.write(headerBytes);
                out.flush();
            }
            Log.w(TAG, "Debug log capture started (" + activeCaptureMode + "): " + opened.displayPath);

            boolean filterShizuku = shizukuProc != null;
            int myPid = Process.myPid();
            String myPidStr = String.valueOf(myPid);
            int myUid = Process.myUid();
            String myUidStr = String.valueOf(myUid);
            int appId = myUid % 100000;
            String myAppIdTag = appId >= 10000 ? ("u0a" + (appId - 10000)) : null;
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
                    } else if (!shouldIncludeLine(line, myPidStr, myUidStr, myAppIdTag)) {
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

    private static OpenedOutput open(Context context, String name) throws Exception {
        if (Build.VERSION.SDK_INT < 29) {
            File dir = context.getExternalFilesDir(null);
            if (dir == null) return null;
            File file = new File(dir, name);
            return new OpenedOutput(new FileOutputStream(file), file.getAbsolutePath());
        }
        try {
            ContentResolver resolver = context.getContentResolver();
            ContentValues values = new ContentValues();
            values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
            values.put(MediaStore.MediaColumns.MIME_TYPE, "text/plain");
            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                OutputStream stream = resolver.openOutputStream(uri, "w");
                if (stream != null) {
                    return new OpenedOutput(stream, "Downloads/" + name);
                }
            }
            Log.e(TAG, "MediaStore open returned null, trying app external dir");
        } catch (Throwable t) {
            Log.e(TAG, "MediaStore open failed, trying app external dir", t);
        }
        File dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) {
            dir = context.getExternalFilesDir(null);
        }
        if (dir == null) return null;
        if (!dir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
        }
        File file = new File(dir, name);
        return new OpenedOutput(new FileOutputStream(file), file.getAbsolutePath());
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
        b.putString("filePath", currentFilePath == null ? "" : currentFilePath);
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
