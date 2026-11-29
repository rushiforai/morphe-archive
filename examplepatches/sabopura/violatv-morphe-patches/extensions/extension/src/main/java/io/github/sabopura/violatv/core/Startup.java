package io.github.sabopura.violatv.core;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.util.Arrays;

/** ViolaTV's first code in each process, run at the start of Twitch's Application.onCreate. */
public final class Startup {
    static final String FILE = "violatv_startup";
    static final String STATE = "crashLoop";
    static final String CRASHED = "crashedEarly";
    static final String UPDATE = "lastUpdate";

    private Startup() {
    }

    /** Hook (SkipIf at the start of TwitchApplication.onCreate). Never skips Twitch's own start. */
    public static boolean onCreate(Object application) {
        try {
            Context context = (Context) application;
            App.set(context);
            Settings.load(context);
            Journal.attach(context);
            Trace.attach(context);
            Log.i(Guard.TAG, "started in " + context.getPackageName() + "; patches: " + Applied.json());
            Journal.info("started; " + Patched.read().appliedCount() + " features patched" + (Settings.paused() ? ", ViolaTV paused" : ""));
            if (Settings.enabled(Features.CORE_SELF_REPAIR)) watch(context);
            AppStart.run((android.app.Application) context, Patched.read());
        } catch (Throwable error) {
            Guard.failed(Features.CORE_SELF_REPAIR, error);
        }
        return false;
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
