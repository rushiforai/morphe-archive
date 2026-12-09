/*
 * Derived from ImNoammm/Noams-Morphe-Patches, hyzor/hyzor-morphe-patches,
 * quwi26/Quwis-Patches, and PrathxmOp/Prathxm-Patches (GPL-3.0),
 * expanded into KazeXor Chess X0R.
 */
package app.zaxor.extension.chess;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import app.zaxor.extension.chess.crash.CrashHandler;
import app.zaxor.extension.chess.discord.DiscordPresence;
import app.zaxor.extension.chess.gamereview.GameReview;
import app.zaxor.extension.chess.logs.AppLog;
import app.zaxor.extension.chess.misc.KeepScreenOn;
import app.zaxor.extension.chess.settings.GestureInterceptor;
import app.zaxor.extension.chess.settings.Welcome;
import app.zaxor.extension.chess.theme.Recolor;
import app.zaxor.extension.chess.x0r.BiometricAppLock;
import app.zaxor.extension.chess.x0r.ChessWaveRStudio;
import app.zaxor.extension.chess.x0r.ChessWaveVStudio;
import app.zaxor.extension.chess.x0r.DisplayControls;
import app.zaxor.extension.chess.x0r.HighRefreshRate;
import app.zaxor.extension.chess.x0r.NightDimmer;
import app.zaxor.extension.chess.x0r.PgnExport;
import app.zaxor.extension.chess.x0r.SessionStats;
import app.zaxor.extension.chess.x0r.TypographyAccessibility;
import app.zaxor.extension.chess.x0r.ZenMode;

public final class Utils {
    public static final String TAG = "ChessX0R";

    private static Application application;
    private static String resourcePackage;
    private static WeakReference<Activity> resumedActivity = new WeakReference<>(null);
    private static final List<WeakReference<Activity>> LIVE_ACTIVITIES = new ArrayList<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static int startedCount = 0;

    private Utils() {}

    /** Called by ChessExtensionHookPatch at the start of MainApplication.onCreate(). */
    public static void onApplicationCreate(Application app) {
        if (application != null || app == null) return;
        application = app;
        try {
            if (Features.logsPatched() && Features.isEnabled(Features.LOGS)) {
                AppLog.start(app);
            }
        } catch (Throwable ignored) {}
        try {
            if (Features.crashHandlerPatched() && Features.isEnabled(Features.CRASH_HANDLER)) {
                CrashHandler.install(app);
            }
        } catch (Throwable ignored) {}
        try {
            if (Features.discordPatched()) {
                DiscordPresence.install(app);
            }
        } catch (Throwable ignored) {}
        try {
            ChessWaveRStudio.installProxyRouter();
        } catch (Throwable ignored) {}
        app.registerActivityLifecycleCallbacks(new ActivityTracker());
    }

    public static Context context() {
        return application;
    }

    public static void startScreen(Context context, Intent intent) {
        Context target = context != null ? context : application;
        if (target == null || intent == null) return;
        if (!(target instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        target.startActivity(intent);
    }

    public static Activity resumedActivity() {
        return resumedActivity.get();
    }

    /** The resumed activity, else the newest one still alive (one being created), or null. */
    public static Activity topActivity() {
        Activity resumed = resumedActivity.get();
        if (resumed != null && !resumed.isFinishing()) return resumed;
        synchronized (LIVE_ACTIVITIES) {
            for (int i = LIVE_ACTIVITIES.size() - 1; i >= 0; i--) {
                Activity activity = LIVE_ACTIVITIES.get(i).get();
                if (activity != null && !activity.isFinishing()) return activity;
            }
        }
        return null;
    }

    /** Returns true if any non-finishing Activity on the back stack is an active live/daily/puzzle match. */
    public static boolean hasActiveLiveGameplayActivity() {
        synchronized (LIVE_ACTIVITIES) {
            for (WeakReference<Activity> reference : LIVE_ACTIVITIES) {
                Activity activity = reference.get();
                if (activity == null || activity.isFinishing() || activity.isDestroyed()) continue;
                if (GameReview.isActiveLiveMatchActivity(activity.getClass().getName())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static Activity activityOwning(Object fragmentManager) {
        if (fragmentManager == null) return null;
        synchronized (LIVE_ACTIVITIES) {
            for (WeakReference<Activity> reference : LIVE_ACTIVITIES) {
                Activity activity = reference.get();
                if (activity == null) continue;
                try {
                    Method getter = activity.getClass().getMethod("getSupportFragmentManager");
                    if (getter.invoke(activity) == fragmentManager) return activity;
                } catch (Throwable ignored) {}
            }
        }
        return null;
    }

    public static void toast(CharSequence text) {
        if (application == null || text == null || text.length() == 0) return;
        Runnable show = () -> {
            try {
                Toast.makeText(application, text, Toast.LENGTH_SHORT).show();
            } catch (Throwable t) {
                logError("toast failed", t);
            }
        };
        if (Looper.myLooper() == Looper.getMainLooper()) show.run();
        else MAIN.post(show);
    }

    public static String appString(String name, String fallback) {
        Context c = application;
        if (c == null) return fallback;
        try {
            int id = c.getResources().getIdentifier(name, "string", resourcePackage(c));
            return id == 0 ? fallback : c.getString(id);
        } catch (Throwable t) {
            return fallback;
        }
    }

    public static int resourceId(String name, String type) {
        Context c = application;
        if (c == null) return 0;
        return c.getResources().getIdentifier(name, type, resourcePackage(c));
    }

    public static String resourcePackage(Context c) {
        if (resourcePackage == null) {
            String name = c.getPackageName();
            try {
                int label = c.getApplicationInfo().labelRes;
                if (label != 0) {
                    name = c.getResources().getResourcePackageName(label);
                } else {
                    int icon = c.getApplicationInfo().icon;
                    if (icon != 0) {
                        name = c.getResources().getResourcePackageName(icon);
                    } else if (c.getApplicationInfo().theme != 0) {
                        name = c.getResources().getResourcePackageName(c.getApplicationInfo().theme);
                    } else if (c.getResources().getIdentifier("app_name", "string", "com.chess") != 0) {
                        name = "com.chess";
                    }
                }
            } catch (Throwable ignored) {
                try {
                    if (c.getResources().getIdentifier("app_name", "string", "com.chess") != 0) {
                        name = "com.chess";
                    }
                } catch (Throwable ignored2) {}
            }
            resourcePackage = name;
        }
        return resourcePackage;
    }

    public static int dp(float value) {
        Context c = application;
        float density = c == null ? 2.75f : c.getResources().getDisplayMetrics().density;
        return Math.round(value * density);
    }

    public static void log(String message) {
        String safe = redact(message);
        Log.d(TAG, safe);
        try {
            if (Features.logsPatched() && Features.isEnabled(Features.LOGS)) {
                AppLog.write("D", TAG, safe);
            }
        } catch (Throwable ignored) {}
    }

    public static void logError(String message, Throwable throwable) {
        String safe = redact(message);
        Log.e(TAG, safe, throwable);
        try {
            if (Features.logsPatched() && Features.isEnabled(Features.LOGS)) {
                AppLog.write("E", TAG, safe + (throwable == null ? "" : ": " + throwable));
            }
        } catch (Throwable ignored) {}
    }

    /** Redacts Bearer tokens, full Cookie headers, lila2 sessions, bridge auth lines, and JSON/KV secrets. */
    public static String redact(String raw) {
        if (raw == null) return "";
        return raw
            .replaceAll("(?i)(bearer\\s+)[A-Za-z0-9._~+/=-]+", "$1<redacted>")
            .replaceAll("(?i)((?:set-)?cookie\\s*[:=]\\s*)[^\\r\\n]+", "$1<redacted>")
            .replaceAll("(?i)(\\blila2\\s*=\\s*)[^\\s;,\"'}]+", "$1<redacted>")
            .replaceAll("(?i)(\\bauth\\s+)\\S+", "$1<redacted>")
            .replaceAll("(?i)([\"']?[\\w-]*(?:token|secret|password|authorization|verifier)[\"']?\\s*[:=]\\s*[\"']?)[^\\s,;\"'}]+", "$1<redacted>");
    }

    private static final class ActivityTracker implements Application.ActivityLifecycleCallbacks {
        @Override
        public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            synchronized (LIVE_ACTIVITIES) {
                LIVE_ACTIVITIES.add(new WeakReference<>(activity));
            }
            safeRun("Typography", () -> TypographyAccessibility.applyOnCreate(activity));
            safeRun("Recolor", () -> Recolor.onActivityCreated(activity));
            safeRun("DisplayControls", () -> DisplayControls.apply(activity));
            safeRun("HighRefreshRate", () -> HighRefreshRate.apply(activity));
            safeRun("RecentsShield", () -> BiometricAppLock.applyRecentsShield(activity));
        }

        @Override
        public void onActivityStarted(Activity activity) {
            startedCount++;
            safeRun("BiometricStart", () -> BiometricAppLock.onActivityStarted(activity));
        }

        @Override
        public void onActivityResumed(Activity activity) {
            resumedActivity = new WeakReference<>(activity);
            safeRun("KeepScreenOn", () -> KeepScreenOn.apply(activity));
            safeRun("HighRefreshRate", () -> HighRefreshRate.apply(activity));
            safeRun("DisplayControls", () -> DisplayControls.apply(activity));
            safeRun("NightDimmer", () -> NightDimmer.apply(activity));
            safeRun("WaveRMonochrome", () -> ChessWaveRStudio.applyMonochrome(activity));
            safeRun("WaveRBrightness", () -> ChessWaveRStudio.applyOutdoorBrightness(activity));
            safeRun("WaveVStudio", () -> ChessWaveVStudio.onActivityResumed(activity));
            safeRun("RecentsShield", () -> BiometricAppLock.applyRecentsShield(activity));
            safeRun("BiometricLock", () -> BiometricAppLock.onActivityResumed(activity));
            safeRun("ZenMode", () -> ZenMode.applyToActivity(activity));
            safeRun("SessionStats", () -> SessionStats.onActivityResumed(activity));
            safeRun("PgnExport", () -> PgnExport.onActivityResumed(activity));
            safeRun("GestureInterceptor", () -> {
                if (Features.quickMenuPatched() && Features.isEnabled(Features.QUICK_MENU)) {
                    GestureInterceptor.attach(activity);
                }
            });
            safeRun("DiscordPresence", () -> {
                if (Features.discordPatched() && Features.isEnabled(Features.DISCORD)) {
                    DiscordPresence.onActivityResumed(activity);
                }
            });
            safeRun("Welcome", () -> Welcome.maybeShow(activity));
        }

        @Override
        public void onActivityPaused(Activity activity) {
            if (resumedActivity.get() == activity) {
                resumedActivity = new WeakReference<>(null);
            }
            safeRun("BiometricPause", () -> BiometricAppLock.onActivityPaused(activity));
            safeRun("SessionStatsPause", () -> SessionStats.onActivityPaused(activity));
            safeRun("WaveRBrightnessPause", () -> ChessWaveRStudio.onActivityPaused(activity));
            safeRun("WaveVStudioPause", ChessWaveVStudio::onActivityPaused);
        }

        @Override
        public void onActivityStopped(Activity activity) {
            startedCount = Math.max(0, startedCount - 1);
            if (startedCount == 0 && !activity.isChangingConfigurations()) {
                safeRun("SessionStatsBg", SessionStats::onAppBackgrounded);
                safeRun("BiometricBg", BiometricAppLock::onAppBackgrounded);
                safeRun("DiscordBg", () -> {
                    if (Features.discordPatched()) {
                        DiscordPresence.onAppBackgrounded();
                    }
                });
            }
        }

        @Override
        public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

        @Override
        public void onActivityDestroyed(Activity activity) {
            safeRun("WaveVStudioDestroy", () -> ChessWaveVStudio.onActivityDestroyed(activity));
            synchronized (LIVE_ACTIVITIES) {
                for (Iterator<WeakReference<Activity>> it = LIVE_ACTIVITIES.iterator(); it.hasNext(); ) {
                    Activity live = it.next().get();
                    if (live == null || live == activity) it.remove();
                }
            }
            safeRun("BiometricDestroyClean", () -> BiometricAppLock.onActivityDestroyed(activity));
            safeRun("NightDimmerClean", () -> NightDimmer.detach(activity));
            safeRun("PgnExportClean", () -> PgnExport.detach(activity));
        }

        private void safeRun(String label, Runnable r) {
            try {
                r.run();
            } catch (Throwable t) {
                Log.w(TAG, label + " hook failed: " + t.getMessage());
            }
        }
    }
}
