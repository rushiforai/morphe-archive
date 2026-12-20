package io.github.sabopura.violatv.core;

import android.annotation.TargetApi;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.function.Supplier;

/** ViolaTV's first code in each process, run at the start of Twitch's Application.onCreate. */
public final class Startup {
    static final String FILE = "violatv_startup";
    static final String STATE = "crashLoop";
    static final String CRASHED = "crashedEarly";
    static final String UPDATE = "lastUpdate";
    static int sdk = Build.VERSION.SDK_INT;
    static String cmdlinePath = "/proc/self/cmdline";
    static Supplier<String> processName = Startup::readProcessName;
    static volatile boolean isolatedAsr;

    private Startup() {
    }

    /**
     * Hook (SkipIf at the start of TwitchApplication.onCreate). Never skips Twitch's own start in the main
     * process; in the isolated :asr service process, skips CrashLoop watch, AppStart, and TwitchApplication.onCreate
     * so :asr never corrupts violatv_startup or bloats RAM with Twitch's full application graph.
     */
    public static boolean onCreate(Object application) {
        try {
            isolatedAsr = false;
            Context context = (Context) application;
            App.set(context);
            Settings.load(context);
            String process = processName.get();
            if (Settings.enabled(Features.CORE_SELF_REPAIR) && isIsolatedAsrProcess(process)) {
                isolatedAsr = true;
                Log.i(Guard.TAG, "started isolated process " + process);
                return true;
            }
            Journal.attach(context);
            Trace.attach(context);
            Log.i(Guard.TAG, "started in " + context.getPackageName() + "; patches: " + Applied.json());
            Journal.info("started; " + Patched.read().appliedCount() + " features patched" + (Settings.paused() ? ", ViolaTV paused" : ""));
            if (Settings.enabled(Features.CORE_SELF_REPAIR)) watch(context);
            AppStart.run((Application) context, Patched.read());
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SELF_REPAIR, error);
        }
        return false;
    }

    /**
     * Hook (SkipIf at the start of TwitchApplication.onConfigurationChanged and onTrimMemory). Skips
     * callbacks that require TwitchApplication's delegate when onCreate was skipped in the isolated :asr process.
     */
    public static boolean skipInIsolatedAsr() {
        try {
            return Settings.enabled(Features.CORE_SELF_REPAIR) && isolatedAsr;
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SELF_REPAIR, error);
            return false;
        }
    }

    static boolean isIsolatedAsrProcess(String process) {
        return process != null && process.endsWith(":asr");
    }

    @TargetApi(28)
    static String readProcessName() {
        if (sdk >= Build.VERSION_CODES.P) {
            String name = Application.getProcessName();
            if (name != null && !name.isEmpty()) return name;
        }
        try (FileInputStream in = new FileInputStream(cmdlinePath)) {
            byte[] buf = new byte[256];
            int n = in.read(buf);
            if (n <= 0) return "";
            int end = 0;
            while (end < n && buf[end] != 0) end++;
            return new String(buf, 0, end, StandardCharsets.UTF_8).trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * The crash-loop search (goal R5, see CrashLoop): picks up an early crash of the last start, stops
     * this start's features, then records an early crash of this one, or that it survived.
     */
    static void watch(Context context) throws Exception {
        SharedPreferences store = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        // A new build starts with a clean slate: a culprit found in the old one may be fixed.
        long update = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).lastUpdateTime;
        CrashLoop state = store.getLong(UPDATE, 0) == update ? CrashLoop.read(store.getString(STATE, null)) : CrashLoop.CLEAR;
        if (store.getBoolean(CRASHED, false)) state = state.afterEarlyCrash(candidates(Patched.read(), state.culprit));
        store.edit().putLong(UPDATE, update).putString(STATE, state.write()).putBoolean(CRASHED, false).commit();
        int[] stopped = state.stopped();
        Guard.stop(stopped);
        if (stopped.length > 0) Journal.warn("the app closed right after starting; stopped for this start: " + names(stopped));
        long started = SystemClock.uptimeMillis();
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            if (SystemClock.uptimeMillis() - started < CrashLoop.EARLY_MILLIS) store.edit().putBoolean(CRASHED, true).commit();
            crashed(thread, error);
            if (previous != null) previous.uncaughtException(thread, error);
        });
        CrashLoop current = state;
        new Handler(Looper.getMainLooper()).postDelayed(() -> survived(store, current), CrashLoop.EARLY_MILLIS);
    }

    /** Keeps where an uncaught error happened, in the log and the detailed log; nothing here may stop the app from closing. */
    static void crashed(Thread thread, Throwable error) {
        try {
            Journal.crash(thread.getName(), error);
            Trace.crash(thread, error);
        } catch (Throwable ignored) {
            // The app closes all the same, through the handler before ViolaTV's.
        }
    }

    static void survived(SharedPreferences store, CrashLoop state) {
        try {
            CrashLoop next = state.survived();
            store.edit().putString(STATE, next.write()).commit();
            if (next.culprit >= 0 && next.culprit != state.culprit) {
                Journal.warn(Features.KEYS[next.culprit] + " kept the app from starting and is off until the app is updated");
            }
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SELF_REPAIR, error);
        }
    }

    /** The features the search may stop: every one applied, except self-repair itself and a culprit found before. */
    static int[] candidates(Patched patched, int culprit) {
        int[] all = new int[Features.COUNT];
        int count = 0;
        for (int feature = 0; feature < Features.COUNT; feature++) {
            if (patched.applied(feature) && feature != Features.CORE_SELF_REPAIR && feature != culprit) all[count++] = feature;
        }
        return Arrays.copyOf(all, count);
    }

    private static String names(int[] features) {
        StringBuilder text = new StringBuilder();
        for (int feature : features) text.append(text.length() == 0 ? "" : ", ").append(Features.KEYS[feature]);
        return text.toString();
    }
}
