package fr.josselinonduty.snapchat;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import fr.josselinonduty.snapchat.filter.UpsellHider;
import fr.josselinonduty.snapchat.tools.AutoSnapScheduler;
import fr.josselinonduty.snapchat.tools.BatteryOptimization;
import fr.josselinonduty.snapchat.tools.LinkTools;
import fr.josselinonduty.snapchat.travel.LocationSpoofer;
import fr.josselinonduty.snapchat.ui.ChatMenuInjector;
import fr.josselinonduty.snapchat.ui.MenuGear;
import fr.josselinonduty.snapchat.ui.MessageSheetInjector;
import fr.josselinonduty.snapchat.ui.ProfilePillInjector;
import fr.josselinonduty.snapchat.ui.ModPanel;
import fr.josselinonduty.snapchat.vault.MediaVault;

/**
 * Hooks Snapchat's activity lifecycle for window flags (keep awake / screen shield), the clipboard
 * cleaner and upsell filter. The control panel itself is NOT drawn over Snapchat: it opens from the
 * SnapTweaks launcher activity (or long-press free in-app hooks) so no floating view ever sits on
 * top of the app.
 *
 * Context-dependent setup is deferred until the first Activity is created because
 * AppComponentFactory.instantiateApplication runs before Application.attachBaseContext().
 */
public final class ModOverlay implements Application.ActivityLifecycleCallbacks {
    private static ModOverlay instance;
    private static volatile boolean initialized;
    private static Context appContext;
    private static volatile java.lang.ref.WeakReference<Activity> currentActivity;
    private static volatile java.lang.ref.WeakReference<Activity> resumedActivity;

    /** Last resumed Snapchat activity, used by injected menu rows to open the panel. */
    public static Activity getCurrentActivity() {
        java.lang.ref.WeakReference<Activity> ref = currentActivity;
        Activity a = ref == null ? null : ref.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        return null;
    }

    /** Activity that is resumed right now (cleared on pause), used by native UI automation. */
    public static Activity getResumedActivity() {
        java.lang.ref.WeakReference<Activity> ref = resumedActivity;
        Activity a = ref == null ? null : ref.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) return a;
        return null;
    }
    private static final Handler main = new Handler(Looper.getMainLooper());
    private static final Map<Activity, Boolean> tracked = new WeakHashMap<>();

    private ModOverlay() {}

    /** Safe to call from instantiateApplication: only registers callbacks, never touches Context. */
    public static synchronized void attach(Application app) {
        if (app == null || instance != null) return;
        instance = new ModOverlay();
        app.registerActivityLifecycleCallbacks(instance);
    }

    /** Idempotent runtime init. Also called by SnapTweaksActivity so it works without Snapchat UI. */
    public static synchronized void ensureInit(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        if (initialized) {
            if (appContext == null) appContext = app;
            return;
        }
        // SafeMode runs below after Prefs.init; first resume of the process is the earliest safe point.
        initialized = true;
        appContext = app;
        Prefs.init(app);
        FeatureFlags.load(app);
        try {
            fr.josselinonduty.snapchat.Loc.syncAppLocale(app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.SafeMode.onProcessStart((Application) app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.LookRepair.applyIfNeeded(app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.BootstrapOverride.apply(app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.AccountSwitcher.onProcessStart(app);
        } catch (Throwable ignored) {
        }
        LocationSpoofer.init(app);
        MediaVault.init(app);
        Prefs.addListener(ModOverlay::onPrefChanged);
        try {
            fr.josselinonduty.snapchat.tools.CallRecorder.sync(app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.DeviceSpoofer.sync(app);
        } catch (Throwable ignored) {
        }
        try {
            AutoSnapScheduler.rescheduleIfEnabled(app);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.AutoSpotlightScheduler.rescheduleIfEnabled(app);
        } catch (Throwable ignored) {
        }
        try {
            LocationSpoofer.resumeIfNeeded(app);
        } catch (Throwable ignored) {
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    private static boolean isOwnUi(Activity activity) {
        return activity.getClass().getName().startsWith("fr.josselinonduty.snapchat.");
    }

    private static boolean shouldSkip(Activity activity) {
        if (activity == null || activity.isFinishing()) return true;
        String name = activity.getClass().getName();
        return name.contains("GrantPermissions") || name.contains("RequestPermission")
                || name.contains("BiometricPrompt") || name.contains("ShareReceiver")
                || name.contains("CropActivity") || name.contains("FileChooser");
    }

    private static void onPrefChanged(String key) {
        if (key == null) return;
        if (Prefs.APP_LANGUAGE.equals(key)) {
            try {
                fr.josselinonduty.snapchat.Loc.syncAppLocale(appContext);
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.APP_NIGHT_MODE.equals(key)) {
            try {
                fr.josselinonduty.snapchat.filter.AppearanceMode.apply(appContext, Prefs.getInt(Prefs.APP_NIGHT_MODE, 0));
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.BOOTSTRAP_APPEARANCE.equals(key)) {
            try {
                fr.josselinonduty.snapchat.tools.BootstrapOverride.apply(appContext);
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.CALL_RECORDER.equals(key) && appContext != null) {
            try {
                fr.josselinonduty.snapchat.tools.CallRecorder.sync(appContext);
            } catch (Throwable ignored) {
            }
        }
        if ((Prefs.DEVICE_SPOOFER.equals(key) || Prefs.DEVICE_SPOOF_CONFIG.equals(key)) && appContext != null) {
            try {
                fr.josselinonduty.snapchat.tools.DeviceSpoofer.sync(appContext);
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.AUTO_SPOTLIGHT_ENABLED.equals(key)) {
            try {
                fr.josselinonduty.snapchat.tools.AutoSpotlightScheduler.applyPref(appContext);
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.AUTO_SPOTLIGHT_INTERVAL_MIN.equals(key) && appContext != null) {
            try {
                if (fr.josselinonduty.snapchat.tools.AutoSpotlightScheduler.isEnabled()) {
                    fr.josselinonduty.snapchat.tools.AutoSpotlightScheduler.scheduleAfterRun(appContext);
                }
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.KEEP_SCREEN_ON.equals(key) || Prefs.SECURE_WINDOW.equals(key) || Prefs.GLOBAL_TINT.equals(key)
                || Prefs.GLOBAL_FILTER.equals(key) || Prefs.WINDOW_BG.equals(key) || Prefs.WINDOW_CHROME.equals(key)
                || Prefs.APP_THEME.equals(key)) {
            main.post(ModOverlay::applyWindowFlagsToAll);
        }
    }

    private static void applyWindowFlagsToAll() {
        List<Activity> snapshot = new ArrayList<>(tracked.keySet());
        for (Activity activity : snapshot) {
            if (activity != null) applyWindowFlags(activity);
        }
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (activity == null) return;
        tracked.put(activity, Boolean.TRUE);
        try {
            ensureInit(activity.getApplicationContext());
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onActivityResumed(final Activity activity) {
        if (activity == null) return;
        ensureInit(activity.getApplicationContext());
        try {
            fr.josselinonduty.snapchat.tools.AccountSwitcher.onActivityResumed(activity);
        } catch (Throwable ignored) {
        }
        if (!isOwnUi(activity)) {
            currentActivity = new java.lang.ref.WeakReference<>(activity);
            resumedActivity = new java.lang.ref.WeakReference<>(activity);
            try {
                fr.josselinonduty.snapchat.tools.PhotoSnapRunner.onActivityResumed(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.AutoSpotlightRunner.onActivityResumed(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.HeadlessSnapRunner.syncWarmService(activity.getApplicationContext());
            } catch (Throwable ignored) {
            }
        }
        applyWindowFlags(activity);
        if (!isOwnUi(activity)) {
            try {
                long queuedAt = Prefs.getLong(Prefs.AUTO_PENDING_UI_TIME, 0L);
                if (Prefs.getBool(Prefs.AUTO_PENDING_UI_RUN, false)
                        && System.currentTimeMillis() - queuedAt < 30000L) {
                    Prefs.setBool(Prefs.AUTO_PENDING_UI_RUN, false);
                    runQueuedBackgroundAuto(activity.getApplicationContext(), activity, 0);
                }
            } catch (Throwable ignored) {
            }
        }
        if (!isOwnUi(activity) && !shouldSkip(activity)) {
            UpsellHider.attach(activity);
            ChatMenuInjector.attach(activity);
            MessageSheetInjector.attach(activity);
            ProfilePillInjector.attach(activity);
            fr.josselinonduty.snapchat.ui.EmojiImageInjector.attach(activity);
            fr.josselinonduty.snapchat.ui.LiquidGlassNav.attach(activity);
            MenuGear.attach(activity);
            try {
                fr.josselinonduty.snapchat.tools.EditTextOverride.attach(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.AppLock.onActivityResumed(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.travel.SnapMapRail.attach(activity);
            } catch (Throwable t) {
                android.util.Log.w("SnapTweaksMapRail", "attach failed", t);
            }
            try {
                BatteryOptimization.maybePromptOnFirstRun(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.DialogAutoConfirm.attach(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.CallButtonsHider.attach(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.CallTools.attach(activity);
            } catch (Throwable ignored) {
            }
            try {
                fr.josselinonduty.snapchat.tools.WideChat.attach(activity);
            } catch (Throwable ignored) {
            }
        }
        if (Prefs.getBool(Prefs.AUTO_CLEAN_LINKS, true)) {
            main.postDelayed(() -> {
                try {
                    if (!activity.isFinishing()) LinkTools.cleanClipboard(activity.getApplicationContext());
                } catch (Throwable ignored) {
                }
            }, 500L);
        }
    }

    private static void runQueuedBackgroundAuto(final Context app, final Activity activity, final int attempt) {
        main.postDelayed(() -> {
            try {
                if (!fr.josselinonduty.snapchat.tools.NativeSender.isReady()) {
                    if (attempt < 18) {
                        runQueuedBackgroundAuto(app, activity, attempt + 1);
                    } else {
                        android.util.Log.w("SnapTweaksAutoSnap", "queued background run aborted: native sender not captured");
                        fr.josselinonduty.snapchat.tools.AutoSnapScheduler.scheduleAfterRun(app);
                        try {
                            activity.moveTaskToBack(true);
                        } catch (Throwable ignored) {
                        }
                    }
                    return;
                }
                android.util.Log.i("SnapTweaksAutoSnap", "queued background UI-init run starting attempt=" + attempt);
                fr.josselinonduty.snapchat.tools.AutoSnapRunner.run(app, (success, status) -> {
                    try {
                        fr.josselinonduty.snapchat.tools.AutoSnapScheduler.scheduleAfterRun(app);
                    } catch (Throwable ignored) {
                    }
                    try {
                        activity.moveTaskToBack(true);
                    } catch (Throwable ignored) {
                    }
                });
            } catch (Throwable t) {
                android.util.Log.w("SnapTweaksAutoSnap", "queued background run error: " + t);
            }
        }, attempt == 0 ? 500L : 500L);
    }

    @Override
    public void onActivityPaused(Activity activity) {
        java.lang.ref.WeakReference<Activity> ref = resumedActivity;
        if (activity != null && ref != null && ref.get() == activity) {
            resumedActivity = null;
        }
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        if (activity == null) return;
        UpsellHider.stop(activity);
        try {
            ChatMenuInjector.detach(activity);
            MessageSheetInjector.detach(activity);
            ProfilePillInjector.detach(activity);
            fr.josselinonduty.snapchat.ui.EmojiImageInjector.detach(activity);
            fr.josselinonduty.snapchat.ui.LiquidGlassNav.detach(activity);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.travel.SnapMapRail.detach(activity);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.DialogAutoConfirm.detach(activity);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.CallButtonsHider.detach(activity);
        } catch (Throwable ignored) {
        }
        try {
            fr.josselinonduty.snapchat.tools.CallTools.detach(activity);
        } catch (Throwable ignored) {
        }
        tracked.remove(activity);
    }

    public static void openPanel(Activity activity, String tab) {
        if (activity == null || activity.isFinishing()) return;
        try {
            new ModPanel(activity, tab == null ? "home" : tab).show();
        } catch (Throwable ignored) {
        }
    }

    public static void openTraveler(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            // snapchat://map opens Snapchat's own Map screen directly; the spoofer now lives on
            // the real Snap Map rail, never in a separate second map.
            Intent map = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse("snapchat://map"));
            map.setPackage(activity.getPackageName());
            map.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            activity.startActivity(map);
        } catch (Throwable ignored) {
            try {
                Intent launch = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
                if (launch != null) activity.startActivity(launch);
            } catch (Throwable ignored2) {
            }
        }
    }

    /**
     * Applies SnapTweaks window flags to a Snapchat activity: FLAG_KEEP_SCREEN_ON and the
     * "Screen Shield" FLAG_SECURE. SnapTweaks' own launcher activity is skipped so its settings
     * panel stays capturable.
     */
    public static void applyWindowFlags(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        if (isOwnUi(activity)) return;
        try {
            Window window = activity.getWindow();
            if (Prefs.getBool(Prefs.KEEP_SCREEN_ON, false)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            if (Prefs.getBool(Prefs.SECURE_WINDOW, false)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            }
            try {
                int refreshHz = Prefs.getIntRaw("lustx_refresh_rate", 0);
                if (refreshHz > 0) {
                    WindowManager.LayoutParams lp = window.getAttributes();
                    if (lp.preferredRefreshRate != (float) refreshHz) {
                        lp.preferredRefreshRate = (float) refreshHz;
                        window.setAttributes(lp);
                        android.util.Log.i("SnapTweaksRefresh", "preferredRefreshRate=" + refreshHz);
                    }
                }
            } catch (Throwable ignored) {
            }
            fr.josselinonduty.snapchat.filter.GlobalTint.apply(activity);
            applyWindowBg(activity, window);
            applyWindowChrome(activity, window);
        } catch (Throwable ignored) {
        }
    }

    private static volatile int lastChromeLogged = -1;

    /** Applies status/navigation bar theming to Snapchat windows (system bars). */
    private static void applyWindowChrome(Activity activity, Window window) {
        try {
            int preset = fr.josselinonduty.snapchat.filter.AppTheme.preset();
            int mode = Prefs.getInt(Prefs.WINDOW_CHROME, 0);
            int logKey = preset != 0 ? 100 + preset : mode;
            int color = preset != 0 ? fr.josselinonduty.snapchat.filter.AppTheme.chrome(preset)
                    : (mode == 0 ? 0 : mode == 1 ? 0xFF000000 : mode == 2 ? fr.josselinonduty.snapchat.ui.BC.accent(activity) : 0xFF101218);
            android.view.View decor = window.getDecorView();
            boolean wasApplied = chromeAppliedViews.containsKey(decor);
            if (color == 0) {
                if (wasApplied) {
                    window.setStatusBarColor(android.graphics.Color.TRANSPARENT);
                    window.setNavigationBarColor(android.graphics.Color.TRANSPARENT);
                    chromeAppliedViews.remove(decor);
                }
                if (logKey != lastChromeLogged) {
                    lastChromeLogged = logKey;
                    android.util.Log.i("SnapTweaksChrome", preset != 0 ? ("chrome cleared preset=" + fr.josselinonduty.snapchat.filter.AppTheme.name(preset)) : "chrome mode=0");
                }
                return;
            }
            window.setStatusBarColor(color);
            window.setNavigationBarColor(color);
            chromeAppliedViews.put(decor, Boolean.TRUE);
            if (logKey != lastChromeLogged) {
                lastChromeLogged = logKey;
                String src = preset != 0 ? ("preset=" + fr.josselinonduty.snapchat.filter.AppTheme.name(preset)) : ("mode=" + mode);
                android.util.Log.i("SnapTweaksChrome", "chrome " + src + " color=#" + Integer.toHexString(color));
            }
        } catch (Throwable t) {
            if (lastChromeError == null || !lastChromeError.equals(t.toString())) {
                lastChromeError = t.toString();
                android.util.Log.w("SnapTweaksChrome", "chrome failed: " + t);
            }
        }
    }

    private static volatile String lastChromeError;
    private static final WeakHashMap<android.view.View, Boolean> chromeAppliedViews = new WeakHashMap<>();

    private static volatile int lastBgLogged = -1;

    /** Applies the Snapchat window background theme color (behind content, insets, transitions). */
    private static void applyWindowBg(Activity activity, Window window) {
        try {
            int preset = fr.josselinonduty.snapchat.filter.AppTheme.preset();
            int mode = Prefs.getInt(Prefs.WINDOW_BG, 0);
            int logKey = preset != 0 ? 100 + preset : mode;
            int color = preset != 0 ? fr.josselinonduty.snapchat.filter.AppTheme.windowBg(preset) : 0;
            if (preset == 0) {
                switch (mode) {
                    case 1: color = 0xFF000000; break;
                    case 2: color = 0xFF0A1226; break;
                    case 3: color = 0xFF18191D; break;
                    case 4: color = fr.josselinonduty.snapchat.ui.BC.accent(activity); break;
                    default: break;
                }
            }
            if (color != 0) window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(color));
            else window.setBackgroundDrawable(null);
            if (logKey != lastBgLogged) {
                lastBgLogged = logKey;
                String src = preset != 0 ? ("preset=" + fr.josselinonduty.snapchat.filter.AppTheme.name(preset)) : ("mode=" + mode);
                android.util.Log.i("SnapTweaksBg", "windowBg " + src + " color=#" + Integer.toHexString(color));
            }
        } catch (Throwable ignored) {
        }
    }

    /** Backwards-compatible alias used by older panel builds. */
    public static void applyKeepScreenOn(Activity activity) {
        applyWindowFlags(activity);
    }

    @Override public void onActivityStarted(Activity activity) {}
    @Override public void onActivityStopped(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
}
