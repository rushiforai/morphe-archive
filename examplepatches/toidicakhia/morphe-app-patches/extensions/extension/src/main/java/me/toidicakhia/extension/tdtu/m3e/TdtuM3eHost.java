package me.toidicakhia.extension.tdtu.m3e;

import android.Manifest;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.window.OnBackInvokedCallback;
import android.window.OnBackInvokedDispatcher;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.WeakHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import me.toidicakhia.extension.tdtu.TdtuExtraEntry;
import me.toidicakhia.extension.tdtu.TdtuLiveBridge;
import me.toidicakhia.extension.tdtu.TdtuPreferences;
import me.toidicakhia.extension.tdtu.TdtuRuntimeConfig;
import me.toidicakhia.extension.tdtu.TdtuWindowHook;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eApiClient;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eModels.ApiResult;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eSession;
import me.toidicakhia.extension.tdtu.m3e.data.TdtuM3eStrings;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eCampusScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eLoginScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eNoticesScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eQrScannerScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScheduleScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eScreen;
import me.toidicakhia.extension.tdtu.m3e.screens.M3eTodayScreen;
import me.toidicakhia.extension.tdtu.widget.TdtuWidgets;
import me.toidicakhia.extension.tdtu.TdtuTodayScheduleEngine;

/**
 * Activity host coordinator attaching the native Material 3 Expressive shell directly over
 * FlutterView. Manages idempotent attachment, edge-to-edge WindowInsets, system bar polarity,
 * Predictive Back (API 33+), floating Classic return pill, morphing FAB quick menu, live Theme
 * Studio propagation, session/login routing, and floating snackbar feedback.
 */
@SuppressWarnings({"unused", "deprecation"})
public final class TdtuM3eHost {

    public static final String ROOT_TAG = "tdtu_m3e_root";
    public static final String EXTRA_OPEN_TAB = "tdtu_m3e_open_tab";
    public static final String EXTRA_OPEN_DATE = "tdtu_m3e_open_date";
    public static final String EXTRA_OPEN_EXAMS = "tdtu_m3e_open_exams";

    public static final int TAB_TODAY = 0; // Home
    public static final int TAB_SCHEDULE = 1;
    public static final int TAB_NOTICES = 2;
    public static final int TAB_ME = 3;
    public static final int TAB_CAMPUS = TAB_ME;

    public static final int REQ_CAMERA_PERMISSION = 0x7D70;
    public static final int REQ_PICK_QR_IMAGE = 0x7D71;

    private static final int NAV_CLEARANCE_DP = 92;
    private static final int QR_SCANNER_TOAST_CLEARANCE_DP = 116;
    private static final long LAUNCH_REFRESH_DELAY_MS = 300L;
    private static final long MIN_AUTO_REFRESH_DELAY_MS = 30_000L;
    private static final long PENDING_QR_RESULT_TTL_MS = 60_000L;
    private static final int MAX_A11Y_WALK_DEPTH = 10;

    private static final Object HOST_LOCK = new Object();
    private static final WeakHashMap<Activity, HostState> HOST_STATES = new WeakHashMap<>();
    private static Uri pendingQrImageUri;
    private static long pendingQrImageAtMs;
    private static int pendingQrPermRequestCode;
    private static String[] pendingQrPermissions;
    private static int[] pendingQrGrantResults;
    private static long pendingQrPermAtMs;
    private static volatile Handler mainHandler;
    private static final AtomicBoolean LIFECYCLE_REGISTERED = new AtomicBoolean(false);
    private static final Application.ActivityLifecycleCallbacks LIFECYCLE_CALLBACKS =
            new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                }

                @Override
                public void onActivityStarted(Activity activity) {
                }

                @Override
                public void onActivityResumed(Activity activity) {
                }

                @Override
                public void onActivityPaused(Activity activity) {
                    onHostPaused(activity);
                }

                @Override
                public void onActivityStopped(Activity activity) {
                }

                @Override
                public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
                }

                @Override
                public void onActivityDestroyed(Activity activity) {
                    onDestroy(activity);
                }
            };
    private static volatile WeakReference<Activity> activeActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Window> activeWindowRef = new WeakReference<>(null);

    private static final long SIGN_OUT_RESTART_DELAY_MS = 300L;
    private static final long SIGN_OUT_RESTART_TIMEOUT_MS = 3_000L;
    private static final AtomicBoolean SIGN_OUT_RESTART_PENDING = new AtomicBoolean();

    private TdtuM3eHost() {
    }

    private static Handler getMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            synchronized (HOST_LOCK) {
                h = mainHandler;
                if (h == null) {
                    h = new Handler(Looper.getMainLooper());
                    mainHandler = h;
                }
            }
        }
        return h;
    }

    private static HostState getState(Activity activity) {
        if (activity == null) {
            return null;
        }
        synchronized (HOST_LOCK) {
            return HOST_STATES.get(activity);
        }
    }

    private static void putState(Activity activity, HostState state) {
        synchronized (HOST_LOCK) {
            HOST_STATES.put(activity, state);
        }
    }

    private static HostState removeState(Activity activity) {
        synchronized (HOST_LOCK) {
            return HOST_STATES.remove(activity);
        }
    }

    private static void onHostPaused(Activity activity) {
        HostState state = getState(activity);
        if (state != null) {
            state.onHostPaused();
        }
        // The home screen only shows once the app has paused, so this covers every change made in it.
        if ((TdtuRuntimeConfig.appliedPatchesMask & TdtuRuntimeConfig.BIT_WIDGETS) != 0) {
            // The classic UI signs out with remove/clear, which no hook reports.
            TdtuM3eSession.init(activity);
            TdtuWidgets.refresh(activity.getApplicationContext(),
                    EnumSet.allOf(TdtuWidgets.Kind.class), false, false, null);
        }
    }

    public static void onDestroy(Activity activity) {
        if (activity == null) {
            return;
        }
        HostState state = removeState(activity);
        if (activeActivityRef.get() == activity) {
            activeActivityRef = new WeakReference<>(null);
            activeWindowRef = new WeakReference<>(null);
        }
        if (state != null) {
            state.destroy();
        }
    }

    public static void trackDialog(Activity activity, Dialog dialog) {
        if (activity == null || dialog == null) {
            return;
        }
        HostState state = getState(activity);
        if (state != null) {
            state.trackDialogInternal(dialog);
        }
    }

    private static int consumeOpenTabExtra(Intent intent) {
        if (intent == null) {
            return -1;
        }
        try {
            if (intent.hasExtra(EXTRA_OPEN_TAB)) {
                int tab = intent.getIntExtra(EXTRA_OPEN_TAB, TAB_TODAY);
                intent.removeExtra(EXTRA_OPEN_TAB);
                return tab;
            }
        } catch (RuntimeException ignored) {
        }
        return -1;
    }

    /** Opens {@code tab}. Any app can send the date extras, so the date is validated before it changes anything. */
    private static void routeOpenTab(HostState state, Intent intent, int tab, boolean showExpressive) {
        if (state == null || intent == null || tab < 0) {
            return;
        }
        String date = null;
        boolean exams = false;
        try {
            // Relaunching from recents delivers the original intent again, extras included.
            if ((intent.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == 0) {
                date = TdtuTodayScheduleEngine.parseTdtuDate(intent.getStringExtra(EXTRA_OPEN_DATE));
                exams = intent.getBooleanExtra(EXTRA_OPEN_EXAMS, false);
            }
            intent.removeExtra(EXTRA_OPEN_DATE);
            intent.removeExtra(EXTRA_OPEN_EXAMS);
        } catch (RuntimeException ignored) {
            date = null;
        }
        if (date != null && tab == TAB_SCHEDULE) {
            TdtuExtraEntry.dismissForActivity(state.activityRef.get());
            state.closeQrScannerImmediate();
            state.dismissTrackedDialogs();
            // Set the destination and start its load before the first build of the schedule tab.
            state.scheduleScreen.openDate(date, exams);
            showExpressive = true;
        }
        if (showExpressive && !state.expressiveVisible) {
            state.setExpressiveVisible(true, false);
        }
        state.navigateToTab(tab);
    }

    // -------------------------------------------------------------------------
    // Public static contract for patch-wiring
    // -------------------------------------------------------------------------

    public static void attachOrSync(final Activity activity) {
        if (activity == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    attachOrSyncOnMain(a);
                }
            }
        });
    }

    public static boolean shouldTriggerLaunchRefresh(boolean didLaunchForceRefresh, boolean loggedIn) {
        return !didLaunchForceRefresh && loggedIn;
    }

    public static boolean shouldTriggerIntervalRefresh(int intervalMinutes, long elapsedMs) {
        return intervalMinutes > 0 && elapsedMs >= intervalMinutes * 60_000L;
    }

    public static void onActivityResult(final Activity activity, final int requestCode, final int resultCode, final Intent data) {
        if (activity == null || requestCode != REQ_PICK_QR_IMAGE || resultCode != Activity.RESULT_OK || data == null) {
            return;
        }
        final Uri uri = data.getData();
        if (uri == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                HostState state = getState(a);
                if (state != null) {
                    state.onQrImagePicked(uri);
                } else {
                    synchronized (HOST_LOCK) {
                        pendingQrImageUri = uri;
                        pendingQrImageAtMs = System.currentTimeMillis();
                    }
                }
            }
        });
    }

    public static void onRequestPermissionsResult(
            final Activity activity,
            final int requestCode,
            final String[] permissions,
            final int[] grantResults
    ) {
        if (activity == null || requestCode != REQ_CAMERA_PERMISSION) {
            return;
        }
        final String[] permsCopy = permissions != null ? permissions.clone() : null;
        final int[] grantsCopy = grantResults != null ? grantResults.clone() : null;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                HostState state = getState(a);
                if (state != null) {
                    state.onQrPermissionResult(requestCode, permsCopy, grantsCopy);
                } else {
                    synchronized (HOST_LOCK) {
                        pendingQrPermRequestCode = requestCode;
                        pendingQrPermissions = permsCopy;
                        pendingQrGrantResults = grantsCopy;
                        pendingQrPermAtMs = System.currentTimeMillis();
                    }
                }
            }
        });
    }

    public static void onNewIntent(final Activity activity, final Intent intent) {
        if (activity == null || intent == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                int tab = consumeOpenTabExtra(intent);
                // After process death this runs before attachOrSync, which must not then
                // go back to the date of the older launch intent.
                consumeOpenTabExtra(a.getIntent());
                if (tab >= 0) {
                    // This can create the state, which remembers the account it starts with.
                    TdtuPreferences.init(a);
                    syncPrefs(a);
                    TdtuM3eSession.init(a);
                    HostState state = ensureState(a);
                    if (state != null) {
                        state.handleAuthStateChanged();
                        routeOpenTab(state, intent, tab, true);
                    }
                }
            }
        });
    }

    public static boolean handleBackPressed(Activity activity) {
        if (activity == null || Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        HostState state = getState(activity);
        if (state == null) {
            return false;
        }
        return state.handleBack();
    }

    public static boolean isExpressiveUiVisible(Activity activity) {
        if (activity == null) {
            return false;
        }
        HostState state = getState(activity);
        return state != null && state.expressiveVisible;
    }

    public static void setExpressiveUiVisible(final Activity activity, final boolean visible) {
        if (activity == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                HostState state = ensureState(a);
                if (state != null) {
                    state.setExpressiveVisible(visible, true);
                }
            }
        });
    }

    public static boolean applySystemBarsIfActive(Activity activity) {
        if (activity == null || Looper.myLooper() != Looper.getMainLooper()) {
            return false;
        }
        HostState state = getState(activity);
        if (state == null || !state.expressiveVisible || state.scheme == null) {
            return false;
        }
        applySystemBars(activity.getWindow(), state.scheme);
        return true;
    }

    public static boolean applySystemBarsIfActive(Window window) {
        if (window == null) {
            return false;
        }
        Window activeWin = activeWindowRef.get();
        Activity activeAct = activeActivityRef.get();
        if (activeAct == null || activeAct.isFinishing() || activeAct.isDestroyed()) {
            return false;
        }
        if (activeWin != null && activeWin != window) {
            return false;
        }
        return applySystemBarsIfActive(activeAct);
    }

    public static void onAuthTokenChanged() {
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = activeActivityRef.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                TdtuM3eSession.init(a);
                HostState state = getState(a);
                if (state != null) {
                    state.handleAuthStateChanged();
                }
            }
        });
    }

    public static void onAuthTokenChanged(final String key, final String value) {
        if (activeActivityRef.get() == null) {
            return;
        }
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = activeActivityRef.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                HostState state = getState(a);
                if (state != null) {
                    state.handleAuthStateChanged();
                }
            }
        });
    }

    public static void onThemePreferencesChanged(final Activity activity) {
        if (activity == null) {
            return;
        }
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        TdtuLiveBridge.runOnMainThread(new Runnable() {
            @Override
            public void run() {
                Activity a = ref.get();
                if (a == null || a.isFinishing() || a.isDestroyed()) {
                    return;
                }
                syncPrefs(a);
                HostState state = getState(a);
                if (state != null) {
                    state.applyThemeLive();
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // Internal main-thread coordination
    // -------------------------------------------------------------------------

    private static void attachOrSyncOnMain(Activity activity) {
        try {
            Application app = activity.getApplication();
            if (app != null && LIFECYCLE_REGISTERED.compareAndSet(false, true)) {
                app.registerActivityLifecycleCallbacks(LIFECYCLE_CALLBACKS);
            }
        } catch (Throwable ignored) {
        }
        try {
            TdtuPreferences.init(activity);
        } catch (Throwable ignored) {
        }
        syncPrefs(activity);
        TdtuM3eSession.init(activity);
        TdtuM3eApiClient.getInstance(activity);

        activeActivityRef = new WeakReference<>(activity);
        activeWindowRef = new WeakReference<>(activity.getWindow());

        HostState state = ensureState(activity);
        if (state == null) {
            return;
        }
        state.handleAuthStateChanged();
        state.applyThemeLive();
        state.syncCoveredAccessibility(state.expressiveVisible);
        state.updatePredictiveBackRegistration();

        int tab = consumeOpenTabExtra(activity.getIntent());
        routeOpenTab(state, activity.getIntent(), tab, false);
        replayPendingQrResults(state);
        state.onHostResumedInternal();
    }

    private static void replayPendingQrResults(HostState state) {
        Uri uri;
        long uriAt;
        int permCode;
        String[] perms;
        int[] grants;
        long permAt;
        synchronized (HOST_LOCK) {
            uri = pendingQrImageUri;
            uriAt = pendingQrImageAtMs;
            pendingQrImageUri = null;
            pendingQrImageAtMs = 0L;

            permCode = pendingQrPermRequestCode;
            perms = pendingQrPermissions;
            grants = pendingQrGrantResults;
            permAt = pendingQrPermAtMs;
            pendingQrPermRequestCode = 0;
            pendingQrPermissions = null;
            pendingQrGrantResults = null;
            pendingQrPermAtMs = 0L;
        }
        if (!state.expressiveVisible || state.loginVisible) {
            return;
        }
        long now = System.currentTimeMillis();
        if (uri != null && uriAt > 0L && (now - uriAt) >= 0L && (now - uriAt) <= PENDING_QR_RESULT_TTL_MS) {
            state.openQrScanner();
            state.onQrImagePicked(uri);
        }
        if (permAt > 0L && (now - permAt) >= 0L && (now - permAt) <= PENDING_QR_RESULT_TTL_MS) {
            state.openQrScanner();
            state.onQrPermissionResult(permCode, perms, grants);
        }
    }

    /** {@code done} (may be null) runs on the main thread once cookie removal is flushed or has failed. */
    private static void clearWebViewSessionData(final Runnable done) {
        try {
            WebStorage ws = WebStorage.getInstance();
            if (ws != null) {
                ws.deleteAllData();
            }
        } catch (Throwable ignored) {
        }
        try {
            CookieManager cm = CookieManager.getInstance();
            if (cm != null) {
                cm.removeAllCookies(removed -> {
                    try {
                        cm.flush();
                    } catch (Throwable ignored) {
                    }
                    if (done != null) {
                        done.run();
                    }
                });
                return;
            }
        } catch (Throwable ignored) {
        }
        if (done != null) {
            done.run();
        }
    }

    /** Removes the session and its files before the process exits. */
    public static void wipeForRestart(Context app, Runnable redrawWidgets) {
        TdtuM3eSession.clearSession(app);
        // clearSession only queues this, and the exit would drop the queue.
        TdtuM3eApiClient.getInstance(app).clearDiskAndImageCaches();
        redrawWidgets.run();
        // Flutter may have written its token back during the redraw.
        TdtuM3eSession.clearSession(app);
    }

    /** Runs {@code action} once, when all signals have arrived or after {@code timeoutMs} in total. */
    public static Thread runAfter(Runnable action, long timeoutMs, CountDownLatch... signals) {
        Thread waiter = new Thread(() -> {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMs);
            try {
                for (CountDownLatch signal : signals) {
                    signal.await(deadline - System.nanoTime(), TimeUnit.NANOSECONDS);
                }
            } catch (InterruptedException ignored) {
            }
            action.run();
        });
        waiter.start();
        return waiter;
    }

    /**
     * The Flutter engine behind the overlay can write its token back after a native sign-out and sign
     * the user in again. A dead process writes nothing, so clear up and relaunch.
     */
    private static void restartAfterSignOut(Context context, CountDownLatch logoutSent) {
        Intent launch = context == null ? null
                : context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (launch == null || launch.getComponent() == null) {
            clearWebViewSessionData(null);
            return;
        }
        if (!SIGN_OUT_RESTART_PENDING.compareAndSet(false, true)) {
            return;
        }
        Context app = context.getApplicationContext();
        Intent restart = Intent.makeRestartActivityTask(launch.getComponent());
        // ponytail: WebStorage.deleteAllData has no completion callback, so allow it a fixed delay;
        // use androidx.webkit's WebStorageCompat callback if that dependency is ever added.
        CountDownLatch cookiesRemoved = new CountDownLatch(1);
        clearWebViewSessionData(cookiesRemoved::countDown);
        // The exit would drop an unsent logout request. Neither wait may hold up the restart for long.
        runAfter(() -> getMainHandler().postDelayed(() -> {
            try {
                wipeForRestart(app, () -> TdtuWidgets.redrawBeforeExit(app));
                app.startActivity(restart);
            } catch (Throwable t) {
                Log.w("TdtuM3eHost", "Could not restart after sign-out", t);
                SIGN_OUT_RESTART_PENDING.set(false);
                return;
            }
            Runtime.getRuntime().exit(0);
        }, SIGN_OUT_RESTART_DELAY_MS), SIGN_OUT_RESTART_TIMEOUT_MS, logoutSent, cookiesRemoved);
    }

    private static HostState ensureState(Activity activity) {
        ViewGroup contentParent = activity.findViewById(android.R.id.content);
        if (contentParent == null) {
            return null;
        }
        HostState existing = getState(activity);
        if (existing != null && existing.rootView != null && existing.rootView.getParent() == contentParent) {
            return existing;
        }
        if (existing != null) {
            existing.destroy();
        }
        // Check for orphaned tagged root view
        View tagged = contentParent.findViewWithTag(ROOT_TAG);
        if (tagged != null) {
            contentParent.removeView(tagged);
        }
        HostState state = new HostState(activity, contentParent);
        putState(activity, state);
        return state;
    }

    private static void syncPrefs(Context ctx) {
        try {
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
        SharedPreferences prefs = ctx.getSharedPreferences(TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
        String lang = prefs.getString(TdtuPreferences.M3E_LANGUAGE.key(), TdtuM3eStrings.LANG_VI);
        TdtuM3eStrings.setLanguage(lang);
        boolean motion = prefs.getBoolean(TdtuPreferences.M3E_EXPRESSIVE_MOTION.key(), TdtuRuntimeConfig.m3eExpressiveMotion);
        M3eMotion.expressiveMotionEnabled = motion;
    }

    private static String readSchemeId(Context ctx) {
        String fallback = TdtuRuntimeConfig.m3eColorScheme;
        String val = fallback;
        if (ctx != null) {
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
                if (prefs != null) {
                    val = prefs.getString(TdtuPreferences.M3E_COLOR_SCHEME.key(), fallback);
                }
            } catch (Throwable ignored) {
            }
        }
        return (val != null && !val.trim().isEmpty()) ? val : M3eColorScheme.SCHEME_TDTU_EXPRESSIVE;
    }

    private static String readThemeMode(Context ctx) {
        String fallback = TdtuRuntimeConfig.m3eThemeMode;
        String val = fallback;
        if (ctx != null) {
            try {
                SharedPreferences prefs = ctx.getSharedPreferences(TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
                if (prefs != null) {
                    val = prefs.getString(TdtuPreferences.M3E_THEME_MODE.key(), fallback);
                }
            } catch (Throwable ignored) {
            }
        }
        return (val != null && !val.trim().isEmpty()) ? val : M3eColorScheme.MODE_FOLLOW_SYSTEM;
    }

    private static void persistStringPref(Context ctx, String key, String value) {
        try {
            SharedPreferences prefs = ctx.getSharedPreferences(TdtuPreferences.PREFERENCES_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(key, value).apply();
            TdtuPreferences.syncToRuntimeConfig();
        } catch (Throwable ignored) {
        }
    }

    public static M3eColorScheme resolveScheme(Context context) {
        boolean sysNight = context != null
                ? TdtuRuntimeConfig.isSystemNight(context)
                : TdtuRuntimeConfig.lastSystemNight;
        TdtuRuntimeConfig.lastSystemNight = sysNight;
        return M3eColorScheme.resolve(context, readSchemeId(context), readThemeMode(context), sysNight);
    }

    private static void applySystemBars(Window window, M3eColorScheme scheme) {
        if (window == null || scheme == null) {
            return;
        }
        try {
            TdtuWindowHook.markM3eBarsApplied();
            window.setBackgroundDrawable(new ColorDrawable(scheme.background));
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
            boolean lightBars = !scheme.isDark;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Api30Bars.setDecorFitsAndLight(window, lightBars);
            } else {
                View decor = window.getDecorView();
                if (decor != null) {
                    int flags = decor.getSystemUiVisibility();
                    flags |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        flags = lightBars
                                ? (flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR)
                                : (flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        flags = lightBars
                                ? (flags | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR)
                                : (flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
                    }
                    decor.setSystemUiVisibility(flags);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30Bars {
        static void setDecorFitsAndLight(Window window, boolean light) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(light ? mask : 0, mask);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.R)
    private static final class Api30Insets {
        static int top(WindowInsets insets) {
            return insets.getInsets(
                    WindowInsets.Type.statusBars() | WindowInsets.Type.displayCutout()).top;
        }

        static int left(WindowInsets insets) {
            return insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).left;
        }

        static int right(WindowInsets insets) {
            return insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout()).right;
        }

        static int systemBottom(WindowInsets insets) {
            return insets.getInsets(WindowInsets.Type.systemBars()).bottom;
        }

        static int bottomWithIme(WindowInsets insets) {
            return insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.ime()).bottom;
        }
    }

    @TargetApi(Build.VERSION_CODES.TIRAMISU)
    private static final class Api33PredictiveBack {
        private OnBackInvokedCallback callback;
        private boolean registered = false;

        void sync(Activity activity, boolean shouldIntercept, HostState host) {
            if (activity == null) {
                return;
            }
            try {
                OnBackInvokedDispatcher dispatcher = activity.getOnBackInvokedDispatcher();
                if (dispatcher == null) {
                    return;
                }
                if (shouldIntercept && !registered) {
                    if (callback == null) {
                        callback = Build.VERSION.SDK_INT >= 34
                                ? Api34Back.create(host) : host::handleBack;
                    }
                    dispatcher.registerOnBackInvokedCallback(
                            OnBackInvokedDispatcher.PRIORITY_OVERLAY, callback);
                    registered = true;
                } else if (!shouldIntercept && registered && callback != null) {
                    dispatcher.unregisterOnBackInvokedCallback(callback);
                    registered = false;
                }
            } catch (Throwable ignored) {
            }
        }
    }

    // -------------------------------------------------------------------------
    @TargetApi(34)
    private static final class Api34Back {
        static OnBackInvokedCallback create(HostState host) {
            return new android.window.OnBackAnimationCallback() {
                @Override
                public void onBackStarted(android.window.BackEvent event) {
                    host.resetBackPreview(false);
                    host.previewingBack = !host.isAnyFabMenuOpen() && !host.isQrScannerOpen()
                            && M3eMotion.areAnimationsEnabled();
                }

                @Override
                public void onBackProgressed(android.window.BackEvent event) {
                    if (!host.previewingBack) return;
                    float progress = event.getProgress();
                    float scale = 1f - 0.06f * progress;
                    float direction = event.getSwipeEdge() == android.window.BackEvent.EDGE_RIGHT ? -1f : 1f;
                    host.screenHost.setScaleX(scale);
                    host.screenHost.setScaleY(scale);
                    host.screenHost.setTranslationX(direction * host.screenHost.getWidth() * 0.04f * progress);
                }

                @Override
                public void onBackCancelled() {
                    host.resetBackPreview(true);
                }

                @Override
                public void onBackInvoked() {
                    host.handleBack();
                }
            };
        }
    }

    // Per-Activity HostState
    // -------------------------------------------------------------------------

    @TargetApi(Build.VERSION_CODES.Q)
    private static final class Api29Delegate {
        static View.AccessibilityDelegate get(View view) {
            return view.getAccessibilityDelegate();
        }
    }

    private static final View.AccessibilityDelegate SILENT_ACCESSIBILITY_DELEGATE =
            new View.AccessibilityDelegate() {
                @Override
                public AccessibilityNodeProvider getAccessibilityNodeProvider(View host) {
                    return null;
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    if (info != null) {
                        info.setVisibleToUser(false);
                    }
                }

                @Override
                public boolean performAccessibilityAction(View host, int action, Bundle args) {
                    return false;
                }

                @Override
                public boolean onRequestSendAccessibilityEvent(
                        ViewGroup host, View child, AccessibilityEvent event) {
                    return false;
                }

                @Override
                public void sendAccessibilityEvent(View host, int eventType) {
                }

                @Override
                public void sendAccessibilityEventUnchecked(View host, AccessibilityEvent event) {
                }
            };

    private static final class HostState implements M3eScreen.HostActions {
        private final WeakReference<Activity> activityRef;
        private final WeakReference<ViewGroup> contentParentRef;
        private final WeakHashMap<View, Integer> savedAccessibility = new WeakHashMap<>();
        private final WeakHashMap<View, Integer> savedVisibility = new WeakHashMap<>();
        private final WeakHashMap<View, View.AccessibilityDelegate> savedDelegatesApi29 = new WeakHashMap<>();
        private final WeakHashMap<View, Boolean> silencedViews = new WeakHashMap<>();
        private final FrameLayout rootView;
        private final FrameLayout shellContainer;
        private final M3eBlur.BackdropSourceLayout screenHost;
        private final View statusBarScrim;
        private final FrameLayout fabMenuHost;
        private final FrameLayout loginHost;
        private final FrameLayout qrScannerHost;
        private final M3eComponents.FloatingPillNavBar navBar;
        private final M3eNavigationRail navRail;
        private boolean usingNavRail = false;
        private int lastUnreadBadgeCount = 0;
        private final LinearLayout classicReturnPill;
        private final TextView classicReturnLabel;
        private final ImageView classicReturnIcon;
        private final TextView toastPill;

        private final M3eTodayScreen todayScreen;
        private final M3eScheduleScreen scheduleScreen;
        private final M3eNoticesScreen noticesScreen;
        private final M3eCampusScreen campusScreen;
        private M3eLoginScreen loginScreen;
        private M3eQrScannerScreen qrScannerScreen;

        private final M3eScreen[] screens = new M3eScreen[4];
        private final View[] screenViews = new View[4];

        private final List<WeakReference<Dialog>> trackedDialogs = new ArrayList<>();
        private M3eColorScheme scheme;
        private boolean expressiveVisible = true;
        private boolean loginVisible = false;
        private int currentTab = TAB_TODAY;
        private final TabHistory history = new TabHistory();
        private int topInsetPx = 0;
        private int leftInsetPx = 0;
        private int rightInsetPx = 0;
        private int systemBottomInsetPx = 0;
        private int rawBottomInsetPx = 0;
        private int lastTopInsetPx = -1;
        private int lastLeftInsetPx = -1;
        private int lastRightInsetPx = -1;
        private int lastSystemBottomInsetPx = -1;
        private int lastRawBottomInsetPx = -1;
        private int savedScreenHostA11y = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO;
        private boolean screenHostTrapped = false;
        private boolean lastNavHidden = false;
        private boolean lastUsingNavRail = false;
        private boolean insetsAppliedOnce = false;
        private Runnable hideToastRunnable;
        private Runnable pendingAttachA11yRunnable;
        private Runnable pendingAttachA11yLateRunnable;
        private Runnable pendingTabA11yRunnable;
        private Runnable pendingLayoutA11yRunnable;
        private View.OnLayoutChangeListener contentLayoutChangeListener;
        private View.OnLayoutChangeListener rootLayoutChangeListener;
        private boolean didLaunchForceRefresh = false;
        private Runnable launchRefreshRunnable;
        private long lastAutoRefreshMs = System.currentTimeMillis();
        private Runnable autoRefreshRunnable;
        private Object predictiveBackHelper;
        private boolean previewingBack;
        private boolean imeVisible;
        private String lastLanguage;
        private String lastDefaultSemester;
        private String lastAccountScope;
        private boolean destroyed = false;

        HostState(Activity activity, ViewGroup contentParent) {
            this.activityRef = new WeakReference<>(activity);
            this.contentParentRef = new WeakReference<>(contentParent);
            this.scheme = resolveScheme(activity);
            this.lastLanguage = TdtuM3eStrings.getLanguage();
            this.lastDefaultSemester = TdtuPreferences.normalizeDefaultSemester(TdtuRuntimeConfig.m3eDefaultSemester);
            this.lastAccountScope = computeAccountScope();
            this.expressiveVisible = TdtuRuntimeConfig.m3eStartInExpressiveUi;

            rootView = new FrameLayout(activity);
            rootView.setTag(ROOT_TAG);
            rootView.setBackgroundColor(Color.TRANSPARENT);
            rootView.setClipChildren(false);

            // Shell container (holds active screens + floating pill nav + FAB menu host)
            shellContainer = new FrameLayout(activity);
            shellContainer.setBackgroundColor(scheme.background);
            shellContainer.setClipChildren(false);

            screenHost = new M3eBlur.BackdropSourceLayout(activity);
            shellContainer.addView(screenHost, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            statusBarScrim = new View(activity);
            statusBarScrim.setClickable(false);
            statusBarScrim.setFocusable(false);
            statusBarScrim.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams scrimLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, M3eComponents.dp(activity, 48));
            scrimLp.gravity = Gravity.TOP;
            shellContainer.addView(statusBarScrim, scrimLp);
            updateStatusBarScrim();

            fabMenuHost = new FrameLayout(activity);
            fabMenuHost.setClipChildren(false);
            shellContainer.addView(fabMenuHost, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            M3eComponents.FloatingPillNavBar.NavItem[] initialNavItems = buildNavItems();
            List<M3eComponents.FloatingPillNavBar.FabAction> initialFabActions = buildFabActions();
            M3eComponents.FloatingPillNavBar.OnNavSelected sharedNavSelected =
                    new M3eComponents.FloatingPillNavBar.OnNavSelected() {
                        @Override
                        public void onSelected(String id, int index) {
                            navigateToTab(index);
                        }
                    };
            M3eComponents.FloatingPillNavBar.OnNavReselected sharedNavReselected =
                    new M3eComponents.FloatingPillNavBar.OnNavReselected() {
                        @Override
                        public void onReselected(String id, int index) {
                            if (index >= 0 && index < screenViews.length && screenViews[index] != null) {
                                scrollFirstVisibleScrollViewToTop(screenViews[index]);
                            }
                        }
                    };
            M3eComponents.FloatingPillNavBar.OnFabAction sharedFabAction =
                    new M3eComponents.FloatingPillNavBar.OnFabAction() {
                        @Override
                        public void onAction(String id) {
                            handleFabAction(id);
                        }
                    };
            M3eComponents.FloatingPillNavBar.OnFabMenuStateChanged sharedFabMenuState =
                    new M3eComponents.FloatingPillNavBar.OnFabMenuStateChanged() {
                        @Override
                        public void onChanged(boolean open) {
                            boolean effectiveOpen = open || isAnyFabMenuOpen();
                            M3eBlur.applyViewBlur(screenHost, activityRef.get(), effectiveOpen);
                            if (effectiveOpen) {
                                if (!screenHostTrapped) {
                                    savedScreenHostA11y = screenHost.getImportantForAccessibility();
                                    screenHostTrapped = true;
                                }
                                screenHost.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                            } else if (screenHostTrapped) {
                                screenHost.setImportantForAccessibility(savedScreenHostA11y);
                                screenHostTrapped = false;
                            }
                            updatePredictiveBackRegistration();
                        }
                    };

            navBar = new M3eComponents.FloatingPillNavBar(activity, scheme, initialNavItems);
            navBar.setFabActions(initialFabActions);
            navBar.attachMenuHost(fabMenuHost);
            navBar.attachBackdropSource(screenHost);
            navBar.setOnNavSelectedListener(sharedNavSelected);
            navBar.setOnNavReselectedListener(sharedNavReselected);
            navBar.setOnFabActionListener(sharedFabAction);
            navBar.setOnFabMenuStateChangedListener(sharedFabMenuState);
            FrameLayout.LayoutParams navLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            navLp.gravity = Gravity.BOTTOM;
            shellContainer.addView(navBar, navLp);

            navRail = new M3eNavigationRail(activity, scheme, initialNavItems);
            navRail.setFabActions(initialFabActions);
            navRail.attachMenuHost(fabMenuHost);
            navRail.setOnNavSelectedListener(sharedNavSelected);
            navRail.setOnNavReselectedListener(sharedNavReselected);
            navRail.setOnFabActionListener(sharedFabAction);
            navRail.setOnFabMenuStateChangedListener(sharedFabMenuState);
            navRail.setVisibility(View.GONE);
            FrameLayout.LayoutParams railLp = new FrameLayout.LayoutParams(
                    M3eComponents.dp(activity, M3eNavigationRail.RAIL_WIDTH_DP),
                    ViewGroup.LayoutParams.MATCH_PARENT);
            railLp.gravity = Gravity.START;
            shellContainer.addView(navRail, railLp);

            rootView.addView(shellContainer, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Login host overlay
            loginHost = new FrameLayout(activity);
            loginHost.setVisibility(View.GONE);
            rootView.addView(loginHost, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Native QR Scanner host overlay (above shellContainer/loginHost, below toastPill)
            qrScannerHost = new FrameLayout(activity);
            qrScannerHost.setVisibility(View.GONE);
            qrScannerHost.setClickable(true);
            qrScannerHost.setFocusable(true);
            rootView.addView(qrScannerHost, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Sleek Classic Return Pill ("← M3E") positioned top-right below status bar inset
            classicReturnPill = M3eComponents.hRow(activity);
            classicReturnPill.setGravity(Gravity.CENTER_VERTICAL);
            classicReturnPill.setMinimumHeight(M3eComponents.dp(activity, 48));
            classicReturnPill.setPadding(
                    M3eComponents.dp(activity, 14), M3eComponents.dp(activity, 10),
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 10));
            classicReturnPill.setElevation(M3eComponents.dpF(activity, 10f));
            classicReturnPill.setClickable(true);
            classicReturnPill.setFocusable(true);
            classicReturnPill.setContentDescription(TdtuM3eStrings.get("cd_return_m3e"));
            classicReturnPill.setAccessibilityDelegate(new View.AccessibilityDelegate() {
                @Override
                public void onInitializeAccessibilityEvent(View host, AccessibilityEvent event) {
                    super.onInitializeAccessibilityEvent(host, event);
                    event.setClassName("android.widget.Button");
                }

                @Override
                public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                    super.onInitializeAccessibilityNodeInfo(host, info);
                    info.setClassName("android.widget.Button");
                }
            });
            classicReturnIcon = new ImageView(activity);
            classicReturnIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            classicReturnPill.addView(classicReturnIcon, M3eComponents.marginLp(
                    M3eComponents.dp(activity, 16), M3eComponents.dp(activity, 16),
                    0, 0, M3eComponents.dp(activity, 6), 0));
            classicReturnLabel = M3eTypography.text(activity, "M3E", M3eTypography.Role.LABEL_LARGE, scheme.onPrimary);
            classicReturnLabel.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            classicReturnPill.addView(classicReturnLabel, M3eComponents.wrapWrap());
            M3eMotion.attachSpringPress(classicReturnPill, 0.93f);
            classicReturnPill.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    setExpressiveVisible(true, true);
                }
            });
            FrameLayout.LayoutParams pillLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            pillLp.gravity = Gravity.TOP | Gravity.END;
            pillLp.rightMargin = M3eComponents.dp(activity, 14);
            pillLp.topMargin = M3eComponents.dp(activity, 44);
            classicReturnPill.setVisibility(View.GONE);
            rootView.addView(classicReturnPill, pillLp);

            // Floating MD3E snackbar toast pill
            toastPill = M3eTypography.text(activity, "", M3eTypography.Role.LABEL_LARGE, scheme.inverseOnSurface);
            toastPill.setGravity(Gravity.CENTER);
            toastPill.setMaxWidth(M3eComponents.dp(activity, 520));
            toastPill.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            toastPill.setPadding(
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 12),
                    M3eComponents.dp(activity, 18), M3eComponents.dp(activity, 12));
            toastPill.setElevation(M3eComponents.dpF(activity, 12f));
            toastPill.setVisibility(View.GONE);
            FrameLayout.LayoutParams toastLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            toastLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            toastLp.leftMargin = M3eComponents.dp(activity, 16);
            toastLp.rightMargin = M3eComponents.dp(activity, 16);
            toastLp.bottomMargin = M3eComponents.dp(activity, 98);
            rootView.addView(toastPill, toastLp);

            // Instantiate 4 screens (Home, Schedule, Notices, Cá nhân)
            todayScreen = new M3eTodayScreen(activity, scheme, this);
            scheduleScreen = new M3eScheduleScreen(activity, scheme, this);
            scheduleScreen.setFullScreenChromeListener(new M3eScheduleScreen.FullScreenChromeListener() {
                @Override
                public void onFullScreenChanged(boolean fullScreen) {
                    syncNavBarVisibility();
                    updatePredictiveBackRegistration();
                }
            });
            noticesScreen = new M3eNoticesScreen(activity, scheme, this);
            campusScreen = new M3eCampusScreen(activity, scheme, this);
            campusScreen.setSubScreenChromeListener(new M3eCampusScreen.SubScreenChromeListener() {
                @Override
                public void onFullScreenChanged(boolean fullScreen) {
                    syncNavBarVisibility();
                    updatePredictiveBackRegistration();
                }
            });
            campusScreen.setAccountActionCallback(new M3eCampusScreen.AccountActionCallback() {
                @Override
                public void onSignedOut(CountDownLatch logoutSent) {
                    Activity a = activityRef.get();
                    lastAccountScope = computeAccountScope();
                    didLaunchForceRefresh = false;
                    cancelRefreshRunnables();
                    closeQrScannerImmediate();
                    M3eBlur.applyViewBlur(screenHost, a, false);
                    resetAllScreensForAccountChange();
                    if (loginScreen != null) {
                        loginScreen.resetForDisplay();
                    }
                    showLoginOverlay();
                    restartAfterSignOut(a, logoutSent);
                }
            });

            screens[TAB_TODAY] = todayScreen;
            screens[TAB_SCHEDULE] = scheduleScreen;
            screens[TAB_NOTICES] = noticesScreen;
            screens[TAB_ME] = campusScreen;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                predictiveBackHelper = new Api33PredictiveBack();
            }

            // Attach root view to content parent
            contentParent.addView(rootView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            contentParent.setOnHierarchyChangeListener(new ViewGroup.OnHierarchyChangeListener() {
                @Override
                public void onChildViewAdded(View parent, View child) {
                    if (child != rootView && expressiveVisible) {
                        syncCoveredAccessibility(true);
                        rootView.bringToFront();
                    }
                }

                @Override
                public void onChildViewRemoved(View parent, View child) {
                    if (child != null) {
                        savedAccessibility.remove(child);
                        savedVisibility.remove(child);
                        savedDelegatesApi29.remove(child);
                        silencedViews.remove(child);
                    }
                }
            });

            final WeakReference<HostState> layoutStateRef = new WeakReference<>(this);
            contentLayoutChangeListener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(
                        View v,
                        int left, int top, int right, int bottom,
                        int oldLeft, int oldTop, int oldRight, int oldBottom
                ) {
                    if (destroyed || !expressiveVisible) {
                        return;
                    }
                    if (left == oldLeft && top == oldTop && right == oldRight && bottom == oldBottom) {
                        return;
                    }
                    if (pendingLayoutA11yRunnable != null) {
                        getMainHandler().removeCallbacks(pendingLayoutA11yRunnable);
                    }
                    pendingLayoutA11yRunnable = new Runnable() {
                        @Override
                        public void run() {
                            HostState s = layoutStateRef.get();
                            if (s != null && !s.destroyed && s.expressiveVisible) {
                                s.pendingLayoutA11yRunnable = null;
                                s.syncCoveredAccessibility(true);
                            }
                        }
                    };
                    getMainHandler().post(pendingLayoutA11yRunnable);
                    scheduleAttachAccessibilitySync();
                }
            };
            contentParent.addOnLayoutChangeListener(contentLayoutChangeListener);

            rootLayoutChangeListener = new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(
                        View v,
                        int left, int top, int right, int bottom,
                        int oldLeft, int oldTop, int oldRight, int oldBottom
                ) {
                    if (destroyed) {
                        return;
                    }
                    if ((right - left) != (oldRight - oldLeft) || (bottom - top) != (oldBottom - oldTop)) {
                        rootView.post(new Runnable() {
                            @Override
                            public void run() {
                                if (!destroyed) {
                                    syncAdaptiveNavigation(false);
                                }
                            }
                        });
                    }
                }
            };
            rootView.addOnLayoutChangeListener(rootLayoutChangeListener);

            setupInsetsListener();
            selectTabInternal(TAB_TODAY, false, false);
            setExpressiveVisible(expressiveVisible, false);
            updateUnreadBadge();
        }

        private void setupInsetsListener() {
            rootView.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    if (insets != null) {
                        int top = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                                ? Api30Insets.top(insets)
                                : insets.getSystemWindowInsetTop();
                        int left = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                                ? Api30Insets.left(insets)
                                : insets.getSystemWindowInsetLeft();
                        int right = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                                ? Api30Insets.right(insets)
                                : insets.getSystemWindowInsetRight();
                        int rawBottom = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                                ? Api30Insets.bottomWithIme(insets)
                                : insets.getSystemWindowInsetBottom();
                        int sysBottom;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            sysBottom = Api30Insets.systemBottom(insets);
                        } else {
                            int stableBottom = insets.getStableInsetBottom();
                            if (stableBottom >= 0
                                    && rawBottom - stableBottom > M3eComponents.dp(rootView.getContext(), 100)) {
                                sysBottom = stableBottom;
                            } else {
                                sysBottom = rawBottom;
                            }
                        }
                        topInsetPx = Math.max(0, top);
                        leftInsetPx = Math.max(0, left);
                        rightInsetPx = Math.max(0, right);
                        systemBottomInsetPx = Math.max(0, sysBottom);
                        rawBottomInsetPx = Math.max(0, rawBottom);
                        boolean keyboard = Build.VERSION.SDK_INT >= 33 && insets.isVisible(WindowInsets.Type.ime());
                        if (imeVisible != keyboard) {
                            imeVisible = keyboard;
                            updatePredictiveBackRegistration();
                        }
                        propagateInsets(false);
                    }
                    return insets;
                }
            });
            rootView.post(new Runnable() {
                @Override
                public void run() {
                    rootView.requestApplyInsets();
                }
            });
        }

        private void propagateInsets(boolean force) {
            Activity a = activityRef.get();
            if (a == null) {
                return;
            }
            if (!force && syncAdaptiveNavigation(false)) {
                return;
            }
            boolean navHidden = isNavChromeHidden();
            if (!force && insetsAppliedOnce
                    && topInsetPx == lastTopInsetPx
                    && leftInsetPx == lastLeftInsetPx
                    && rightInsetPx == lastRightInsetPx
                    && systemBottomInsetPx == lastSystemBottomInsetPx
                    && rawBottomInsetPx == lastRawBottomInsetPx
                    && navHidden == lastNavHidden
                    && usingNavRail == lastUsingNavRail) {
                return;
            }
            insetsAppliedOnce = true;
            lastTopInsetPx = topInsetPx;
            lastLeftInsetPx = leftInsetPx;
            lastRightInsetPx = rightInsetPx;
            lastSystemBottomInsetPx = systemBottomInsetPx;
            lastRawBottomInsetPx = rawBottomInsetPx;
            lastNavHidden = navHidden;
            lastUsingNavRail = usingNavRail;

            if (shellContainer.getPaddingLeft() != leftInsetPx
                    || shellContainer.getPaddingRight() != rightInsetPx) {
                shellContainer.setPadding(leftInsetPx, 0, rightInsetPx, 0);
            }
            if (loginHost.getPaddingLeft() != leftInsetPx
                    || loginHost.getPaddingRight() != rightInsetPx) {
                loginHost.setPadding(leftInsetPx, 0, rightInsetPx, 0);
            }
            if (qrScannerHost.getPaddingLeft() != leftInsetPx
                    || qrScannerHost.getPaddingRight() != rightInsetPx) {
                qrScannerHost.setPadding(leftInsetPx, 0, rightInsetPx, 0);
            }

            int clearance = usingNavRail
                    ? (systemBottomInsetPx + M3eComponents.dp(a, 12))
                    : (systemBottomInsetPx + M3eComponents.dp(a, NAV_CLEARANCE_DP));
            for (M3eScreen s : screens) {
                if (s != null) {
                    s.setTopInsetPx(topInsetPx);
                    s.setBottomClearancePx(clearance);
                }
            }
            campusScreen.setRawBottomInsetPx(rawBottomInsetPx);
            scheduleScreen.setSystemBottomInsetPx(systemBottomInsetPx);
            if (statusBarScrim.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams sLp = (FrameLayout.LayoutParams) statusBarScrim.getLayoutParams();
                int targetH = topInsetPx + M3eComponents.dp(a, 18);
                if (sLp.height != targetH) {
                    sLp.height = targetH;
                    statusBarScrim.setLayoutParams(sLp);
                }
            }
            if (loginScreen != null) {
                loginScreen.setInsets(topInsetPx, Math.max(systemBottomInsetPx, rawBottomInsetPx));
            }
            if (qrScannerScreen != null) {
                qrScannerScreen.setInsets(topInsetPx, rawBottomInsetPx);
            }
            if (navBar.getPaddingBottom() != systemBottomInsetPx) {
                navBar.setPadding(0, 0, 0, systemBottomInsetPx);
            }
            navBar.setSystemBottomInsetPx(systemBottomInsetPx);
            navRail.setInsets(topInsetPx, systemBottomInsetPx);
            if (classicReturnPill.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) classicReturnPill.getLayoutParams();
                // Position cleanly below Flutter's AppBar + logout action icon in portrait; compact in landscape.
                int targetTop = topInsetPx + M3eComponents.dp(a, M3eComponents.isCompactLandscape(a) ? 14 : 100);
                int targetRight = M3eComponents.dp(a, 14) + rightInsetPx;
                if (lp.topMargin != targetTop || lp.rightMargin != targetRight) {
                    lp.topMargin = targetTop;
                    lp.rightMargin = targetRight;
                    classicReturnPill.setLayoutParams(lp);
                }
            }
            updateToastBottomMargin(navHidden);
        }

        private static String computeAccountScope() {
            return TdtuM3eSession.getHostAccountScope();
        }

        private void resetAllScreensForAccountChange() {
            history.clear();
            selectTabInternal(TAB_TODAY, false, false);
            for (M3eScreen s : screens) {
                if (s != null) {
                    s.resetForAccountChange();
                }
            }
        }

        private void handleAuthStateChanged() {
            if (destroyed) {
                return;
            }
            String currentScope = computeAccountScope();
            String previousScope = lastAccountScope;
            boolean scopeChanged = !currentScope.equals(previousScope);
            if (scopeChanged) {
                lastAccountScope = currentScope;
                didLaunchForceRefresh = false;
                cancelRefreshRunnables();
                closeQrScannerImmediate();
                if (!TdtuM3eSession.isLoggedIn() || (previousScope != null && previousScope.startsWith("in:"))) {
                    clearWebViewSessionData(null);
                }
                resetAllScreensForAccountChange();
                if (loginScreen != null) {
                    loginScreen.resetForDisplay();
                }
                syncAuthState();
                syncCoveredAccessibility(expressiveVisible);
                if (TdtuM3eSession.isLoggedIn() && !loginVisible) {
                    refreshAllScreens();
                    lastAutoRefreshMs = System.currentTimeMillis();
                    didLaunchForceRefresh = true;
                    scheduleAutoRefreshIfNeeded();
                }
            } else {
                syncAuthState();
                syncCoveredAccessibility(expressiveVisible);
                if (!TdtuM3eSession.isLoggedIn()) {
                    didLaunchForceRefresh = false;
                    cancelRefreshRunnables();
                }
            }
        }

        private void scheduleAttachAccessibilitySync() {
            if (pendingAttachA11yRunnable != null) {
                getMainHandler().removeCallbacks(pendingAttachA11yRunnable);
            }
            if (pendingAttachA11yLateRunnable != null) {
                getMainHandler().removeCallbacks(pendingAttachA11yLateRunnable);
            }
            final WeakReference<HostState> stateRef = new WeakReference<>(this);
            rootView.post(new Runnable() {
                @Override
                public void run() {
                    HostState s = stateRef.get();
                    if (s != null && !s.destroyed && s.expressiveVisible) {
                        s.syncCoveredAccessibility(true);
                    }
                }
            });
            pendingAttachA11yRunnable = new Runnable() {
                @Override
                public void run() {
                    HostState s = stateRef.get();
                    if (s != null && !s.destroyed && s.expressiveVisible) {
                        s.syncCoveredAccessibility(true);
                    }
                }
            };
            pendingAttachA11yLateRunnable = new Runnable() {
                @Override
                public void run() {
                    HostState s = stateRef.get();
                    if (s != null && !s.destroyed && s.expressiveVisible) {
                        s.syncCoveredAccessibility(true);
                    }
                }
            };
            getMainHandler().postDelayed(pendingAttachA11yRunnable, 700L);
            getMainHandler().postDelayed(pendingAttachA11yLateRunnable, 1500L);
        }

        private void trackDialogInternal(Dialog dialog) {
            Iterator<WeakReference<Dialog>> it = trackedDialogs.iterator();
            while (it.hasNext()) {
                Dialog existing = it.next().get();
                if (existing == null || !existing.isShowing()) {
                    it.remove();
                }
            }
            trackedDialogs.add(new WeakReference<>(dialog));
        }

        private void dismissTrackedDialogs() {
            for (WeakReference<Dialog> ref : trackedDialogs) {
                Dialog d = ref.get();
                if (d != null && d.isShowing()) {
                    try {
                        d.dismiss();
                    } catch (Throwable ignored) {
                    }
                }
            }
            trackedDialogs.clear();
        }

        private void cancelLaunchRefreshRunnable() {
            if (launchRefreshRunnable != null) {
                getMainHandler().removeCallbacks(launchRefreshRunnable);
                launchRefreshRunnable = null;
            }
        }

        private void cancelAutoRefreshRunnable() {
            if (autoRefreshRunnable != null) {
                getMainHandler().removeCallbacks(autoRefreshRunnable);
                autoRefreshRunnable = null;
            }
        }

        private void cancelRefreshRunnables() {
            cancelLaunchRefreshRunnable();
            cancelAutoRefreshRunnable();
        }

        private void onHostResumedInternal() {
            if (destroyed) {
                return;
            }
            if (qrScannerScreen != null && qrScannerScreen.isOpen()) {
                qrScannerScreen.onHostResumed();
            }
            if (expressiveVisible) {
                syncCoveredAccessibility(true);
                scheduleAttachAccessibilitySync();
            }
            if (!TdtuM3eSession.isLoggedIn()) {
                didLaunchForceRefresh = false;
                cancelRefreshRunnables();
                return;
            }
            if (!expressiveVisible || loginVisible) {
                cancelRefreshRunnables();
                return;
            }
            if (shouldTriggerLaunchRefresh(didLaunchForceRefresh, true)) {
                didLaunchForceRefresh = true;
                lastAutoRefreshMs = System.currentTimeMillis();
                cancelLaunchRefreshRunnable();
                final WeakReference<HostState> stateRef = new WeakReference<>(this);
                launchRefreshRunnable = new Runnable() {
                    @Override
                    public void run() {
                        HostState s = stateRef.get();
                        if (s == null || s.destroyed) {
                            return;
                        }
                        s.launchRefreshRunnable = null;
                        if (s.expressiveVisible && !s.loginVisible && TdtuM3eSession.isLoggedIn()) {
                            s.lastAutoRefreshMs = System.currentTimeMillis();
                            s.refreshAllScreens();
                            s.scheduleAutoRefreshIfNeeded();
                        }
                    }
                };
                getMainHandler().postDelayed(launchRefreshRunnable, LAUNCH_REFRESH_DELAY_MS);
                scheduleAutoRefreshIfNeeded();
            } else {
                checkAutoRefreshOnResume();
            }
        }

        private void checkAutoRefreshOnResume() {
            if (destroyed || !expressiveVisible || loginVisible || !TdtuM3eSession.isLoggedIn()) {
                cancelAutoRefreshRunnable();
                return;
            }
            long now = System.currentTimeMillis();
            if (shouldTriggerIntervalRefresh(TdtuRuntimeConfig.m3eRefreshIntervalMinutes, now - lastAutoRefreshMs)) {
                lastAutoRefreshMs = now;
                refreshAllScreens();
            }
            scheduleAutoRefreshIfNeeded();
        }

        private void scheduleAutoRefreshIfNeeded() {
            cancelAutoRefreshRunnable();
            int intervalMin = TdtuRuntimeConfig.m3eRefreshIntervalMinutes;
            if (destroyed || intervalMin <= 0 || !expressiveVisible || loginVisible || !TdtuM3eSession.isLoggedIn()) {
                return;
            }
            long intervalMs = intervalMin * 60_000L;
            long elapsed = Math.max(0L, System.currentTimeMillis() - lastAutoRefreshMs);
            long delayMs = Math.max(MIN_AUTO_REFRESH_DELAY_MS, intervalMs - elapsed);
            final WeakReference<HostState> stateRef = new WeakReference<>(this);
            autoRefreshRunnable = new Runnable() {
                @Override
                public void run() {
                    HostState s = stateRef.get();
                    if (s == null || s.destroyed) {
                        return;
                    }
                    s.autoRefreshRunnable = null;
                    if (!s.expressiveVisible || s.loginVisible || !TdtuM3eSession.isLoggedIn()) {
                        return;
                    }
                    long now = System.currentTimeMillis();
                    if (shouldTriggerIntervalRefresh(TdtuRuntimeConfig.m3eRefreshIntervalMinutes, now - s.lastAutoRefreshMs)) {
                        s.lastAutoRefreshMs = now;
                        s.refreshAllScreens();
                    }
                    s.scheduleAutoRefreshIfNeeded();
                }
            };
            getMainHandler().postDelayed(autoRefreshRunnable, delayMs);
        }

        private void onHostPaused() {
            resetBackPreview(false);
            if (launchRefreshRunnable != null) {
                didLaunchForceRefresh = false;
            }
            cancelRefreshRunnables();
            if (qrScannerScreen != null) {
                qrScannerScreen.onHostPaused();
            }
            for (M3eScreen s : screens) {
                if (s != null) {
                    s.onHostPaused();
                }
            }
        }

        private void destroy() {
            if (destroyed) {
                return;
            }
            destroyed = true;
            if (pendingAttachA11yRunnable != null) {
                getMainHandler().removeCallbacks(pendingAttachA11yRunnable);
                pendingAttachA11yRunnable = null;
            }
            if (pendingAttachA11yLateRunnable != null) {
                getMainHandler().removeCallbacks(pendingAttachA11yLateRunnable);
                pendingAttachA11yLateRunnable = null;
            }
            if (pendingTabA11yRunnable != null) {
                getMainHandler().removeCallbacks(pendingTabA11yRunnable);
                pendingTabA11yRunnable = null;
            }
            if (pendingLayoutA11yRunnable != null) {
                getMainHandler().removeCallbacks(pendingLayoutA11yRunnable);
                pendingLayoutA11yRunnable = null;
            }
            if (hideToastRunnable != null) {
                getMainHandler().removeCallbacks(hideToastRunnable);
                hideToastRunnable = null;
            }
            cancelRefreshRunnables();
            toastPill.animate().cancel();
            for (View sv : screenViews) {
                if (sv != null) {
                    sv.animate().setListener(null).cancel();
                }
            }
            Activity a = activityRef.get();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && predictiveBackHelper != null && a != null) {
                ((Api33PredictiveBack) predictiveBackHelper).sync(a, false, null);
            }
            ViewGroup parent = contentParentRef.get();
            if (parent != null) {
                parent.setOnHierarchyChangeListener(null);
                if (contentLayoutChangeListener != null) {
                    parent.removeOnLayoutChangeListener(contentLayoutChangeListener);
                    contentLayoutChangeListener = null;
                }
            }
            if (rootLayoutChangeListener != null) {
                rootView.removeOnLayoutChangeListener(rootLayoutChangeListener);
                rootLayoutChangeListener = null;
            }
            dismissTrackedDialogs();
            navBar.closeFabMenu(false);
            navRail.closeFabMenu(false);
            navBar.detachBackdropSource();
            if (screenHost != null) {
                M3eBlur.applyViewBlur(screenHost, a, false);
            }
            campusScreen.releaseTransientState();
            onHostPaused();
            if (qrScannerScreen != null) {
                qrScannerScreen.destroy();
                qrScannerScreen = null;
            }
            if (loginScreen != null) {
                loginScreen.stopAnimations();
            }
            syncCoveredAccessibility(false);
            savedAccessibility.clear();
            savedVisibility.clear();
            savedDelegatesApi29.clear();
            silencedViews.clear();
            if (screenHostTrapped) {
                screenHost.setImportantForAccessibility(savedScreenHostA11y);
                screenHostTrapped = false;
            }
            activityRef.clear();
            contentParentRef.clear();
        }

        private void syncAuthState() {
            // A late Flutter write must not uncover the signed-in UI while the restart is pending.
            if (SIGN_OUT_RESTART_PENDING.get()
                    || (!TdtuM3eSession.isLoggedIn() && !TdtuM3eSession.isGuestMode())) {
                showLoginOverlay();
            } else {
                hideLoginOverlay();
            }
        }

        private void showLoginOverlay() {
            Activity a = activityRef.get();
            if (a == null) {
                return;
            }
            cancelRefreshRunnables();
            closeQrScannerImmediate();
            campusScreen.releaseTransientState();
            navBar.closeFabMenu(false);
            navRail.closeFabMenu(false);
            if (loginScreen == null) {
                loginScreen = new M3eLoginScreen(
                        a,
                        scheme,
                        new M3eLoginScreen.OnLoginListener() {
                            @Override
                            public void onLoginSuccess() {
                                // Portal cookies may belong to the previous account.
                                clearWebViewSessionData(null);
                                String scope = computeAccountScope();
                                if (!scope.equals(lastAccountScope)) {
                                    lastAccountScope = scope;
                                    resetAllScreensForAccountChange();
                                }
                                didLaunchForceRefresh = true;
                                lastAutoRefreshMs = System.currentTimeMillis();
                                hideLoginOverlay();
                                navigateToTab(TAB_TODAY);
                                refreshAllScreens();
                                updateUnreadBadge();
                                scheduleAutoRefreshIfNeeded();
                            }

                            @Override
                            public void onContinueAsGuest() {
                                lastAccountScope = computeAccountScope();
                                hideLoginOverlay();
                                navigateToTab(TAB_TODAY);
                                refreshAllScreens();
                            }

                            @Override
                            public void onThemeOrLangChanged() {
                                applyThemeLive();
                            }
                        },
                        new M3eLoginScreen.ThemeModeProvider() {
                            @Override
                            public void setThemeMode(String themeMode) {
                                Activity act = activityRef.get();
                                if (act != null) {
                                    persistStringPref(act, TdtuPreferences.M3E_THEME_MODE.key(), themeMode);
                                    applyThemeLive();
                                }
                            }
                        }
                );
                loginHost.removeAllViews();
                loginHost.addView(loginScreen.buildView(), new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                loginScreen.setInsets(topInsetPx, Math.max(systemBottomInsetPx, rawBottomInsetPx));
            } else {
                loginScreen.applyTheme(scheme);
            }
            loginVisible = true;
            loginHost.setVisibility(View.VISIBLE);
            shellContainer.setVisibility(View.GONE);
            syncNavBarVisibility();
            updatePredictiveBackRegistration();
        }

        private void hideLoginOverlay() {
            loginVisible = false;
            if (loginScreen != null) {
                loginScreen.stopAnimations();
            }
            loginHost.setVisibility(View.GONE);
            if (expressiveVisible) {
                shellContainer.setVisibility(View.VISIBLE);
            }
            syncNavBarVisibility();
            updatePredictiveBackRegistration();
        }

        private void setExpressiveVisible(boolean visible, boolean showFeedback) {
            boolean wasVisible = this.expressiveVisible;
            this.expressiveVisible = visible;
            Activity a = activityRef.get();
            if (!visible) {
                cancelRefreshRunnables();
                closeQrScannerImmediate();
                campusScreen.releaseTransientState();
                navBar.closeFabMenu(false);
                navRail.closeFabMenu(false);
                M3eBlur.applyViewBlur(screenHost, a, false);
                shellContainer.setVisibility(View.GONE);
                loginHost.setVisibility(View.GONE);
                classicReturnPill.setVisibility(View.VISIBLE);
                if (a != null) {
                    applyClassicPillStyle(a);
                    TdtuWindowHook.applyWindowPreferences(a);
                }
            } else {
                classicReturnPill.setVisibility(View.GONE);
                if (loginVisible) {
                    shellContainer.setVisibility(View.GONE);
                    loginHost.setVisibility(View.VISIBLE);
                } else {
                    loginHost.setVisibility(View.GONE);
                    shellContainer.setVisibility(View.VISIBLE);
                }
                if (a != null) {
                    applyThemeLive();
                }
                if (!wasVisible) {
                    TdtuM3eSession.init(a);
                    handleAuthStateChanged();
                    if (!loginVisible && TdtuM3eSession.isLoggedIn()) {
                        onHostResumedInternal();
                    }
                }
            }
            syncCoveredAccessibility(visible);
            syncNavBarVisibility();
            updatePredictiveBackRegistration();
            if (showFeedback && visible) {
                showToast("Material 3 Expressive");
            }
        }

        private boolean isAnyFabMenuOpen() {
            return navBar.isFabMenuOpen() || navRail.isFabMenuOpen();
        }

        private boolean isNavChromeHidden() {
            return !expressiveVisible || loginVisible || isQrScannerOpen()
                    || (currentTab == TAB_ME && campusScreen.isFullScreenSubScreen())
                    || (currentTab == TAB_SCHEDULE && scheduleScreen.isGridFullscreen());
        }

        private boolean syncAdaptiveNavigation(boolean force) {
            Activity a = activityRef.get();
            if (a == null || destroyed) {
                return false;
            }
            int w = rootView.getWidth();
            int h = rootView.getHeight();
            float density = a.getResources() != null ? a.getResources().getDisplayMetrics().density : 1f;
            boolean nextRail = (w > 0 && h > 0)
                    ? M3eComponents.shouldUseNavigationRail(w, h, density)
                    : M3eComponents.shouldUseNavigationRail(a);
            boolean modeChanged = (nextRail != usingNavRail);
            boolean hide = isNavChromeHidden();
            if (modeChanged) {
                if (usingNavRail) {
                    navRail.closeFabMenu(false);
                    navBar.setSelectedIndex(currentTab, false);
                    navBar.setBadge(TAB_NOTICES, lastUnreadBadgeCount);
                } else {
                    navBar.closeFabMenu(false);
                    navRail.setSelectedIndex(currentTab, false);
                    navRail.setBadge(TAB_NOTICES, lastUnreadBadgeCount);
                }
                usingNavRail = nextRail;
            }
            if (force || modeChanged || hide != lastNavHidden) {
                if (hide) {
                    navBar.closeFabMenu(false);
                    navRail.closeFabMenu(false);
                }
                boolean animate = !modeChanged;
                if (usingNavRail) {
                    navBar.setBarVisible(false, false);
                    navRail.setRailVisible(!hide, animate);
                } else {
                    navRail.setRailVisible(false, false);
                    navBar.setBarVisible(!hide, animate);
                }
            }
            int targetLeftMargin = (usingNavRail && !hide)
                    ? M3eComponents.dp(a, M3eNavigationRail.RAIL_WIDTH_DP)
                    : 0;
            if (screenHost.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams sLp = (FrameLayout.LayoutParams) screenHost.getLayoutParams();
                if (sLp.leftMargin != targetLeftMargin) {
                    sLp.leftMargin = targetLeftMargin;
                    screenHost.setLayoutParams(sLp);
                }
            }
            if (modeChanged) {
                propagateInsets(true);
            }
            return modeChanged;
        }

        private void syncNavBarVisibility() {
            boolean hide = isNavChromeHidden();
            syncAdaptiveNavigation(true);
            syncQrOverlayAccessibility();
            updateToastBottomMargin(hide);
            // Posted: this also runs mid-navigation, before the destination sub-screen is chosen.
            getMainHandler().removeCallbacks(restoreCampusWebView);
            getMainHandler().post(restoreCampusWebView);
        }

        private final Runnable restoreCampusWebView = new Runnable() {
            @Override
            public void run() {
                if (!destroyed && expressiveVisible && !loginVisible
                        && currentTab == TAB_ME && !isQrScannerOpen()) {
                    campusScreen.restoreWebViewIfDestroyed();
                }
            }
        };

        private void syncQrOverlayAccessibility() {
            int target = isQrScannerOpen()
                    ? View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
                    : View.IMPORTANT_FOR_ACCESSIBILITY_AUTO;
            if (shellContainer.getImportantForAccessibility() != target) {
                shellContainer.setImportantForAccessibility(target);
            }
            if (loginHost.getImportantForAccessibility() != target) {
                loginHost.setImportantForAccessibility(target);
            }
        }

        private void updateToastBottomMargin(boolean navHidden) {
            lastNavHidden = navHidden;
            Activity a = activityRef.get();
            if (a != null && toastPill.getLayoutParams() instanceof FrameLayout.LayoutParams) {
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) toastPill.getLayoutParams();
                int extraDp;
                int railOffset = 0;
                if (isQrScannerOpen()) {
                    extraDp = QR_SCANNER_TOAST_CLEARANCE_DP;
                } else if (usingNavRail) {
                    extraDp = 16;
                    if (!navHidden) {
                        railOffset = M3eComponents.dp(a, M3eNavigationRail.RAIL_WIDTH_DP);
                    }
                } else if (navHidden) {
                    extraDp = 24;
                } else {
                    extraDp = NAV_CLEARANCE_DP + 4;
                }
                int targetBottom = systemBottomInsetPx + M3eComponents.dp(a, extraDp);
                int targetLeft = M3eComponents.dp(a, 16) + leftInsetPx + railOffset;
                int targetRight = M3eComponents.dp(a, 16) + rightInsetPx;
                if (lp.bottomMargin != targetBottom
                        || lp.leftMargin != targetLeft
                        || lp.rightMargin != targetRight) {
                    lp.bottomMargin = targetBottom;
                    lp.leftMargin = targetLeft;
                    lp.rightMargin = targetRight;
                    toastPill.setLayoutParams(lp);
                }
            }
        }

        private void syncCoveredAccessibility(boolean hideCoveredSiblings) {
            ViewGroup parent = contentParentRef.get();
            if (hideCoveredSiblings) {
                if (parent == null) {
                    return;
                }
                for (int i = 0; i < parent.getChildCount(); i++) {
                    View child = parent.getChildAt(i);
                    if (child == null || child == rootView) {
                        continue;
                    }
                    int vis = child.getVisibility();
                    if (!savedVisibility.containsKey(child)) {
                        savedVisibility.put(child, vis);
                    }
                    if (vis == View.VISIBLE) {
                        child.setVisibility(View.INVISIBLE);
                    }
                    suppressAccessibilitySubtree(child, 0);
                }
            } else {
                List<View> visViews = new ArrayList<>(savedVisibility.keySet());
                for (View v : visViews) {
                    Integer prevVis = savedVisibility.remove(v);
                    if (v != null && prevVis != null && v.getVisibility() != prevVis) {
                        v.setVisibility(prevVis);
                    }
                }
                List<View> a11yViews = new ArrayList<>(savedAccessibility.keySet());
                for (View v : a11yViews) {
                    Integer prev = savedAccessibility.remove(v);
                    if (v != null && prev != null && v.getImportantForAccessibility() != prev) {
                        v.setImportantForAccessibility(prev);
                    }
                }
                List<View> delegatedViews = new ArrayList<>(silencedViews.keySet());
                for (View v : delegatedViews) {
                    silencedViews.remove(v);
                    if (v == null) {
                        continue;
                    }
                    View.AccessibilityDelegate prevDelegate = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                            ? savedDelegatesApi29.remove(v)
                            : null;
                    try {
                        v.setAccessibilityDelegate(prevDelegate);
                    } catch (Throwable ignored) {
                    }
                }
                savedDelegatesApi29.clear();
            }
        }

        private void suppressAccessibilitySubtree(View view, int depth) {
            if (view == null || view == rootView || depth > MAX_A11Y_WALK_DEPTH) {
                return;
            }
            boolean isGroup = view instanceof ViewGroup;
            boolean alreadySilenced = silencedViews.containsKey(view);
            boolean isFlutterOrProvider = isFlutterOrNodeProviderView(view, alreadySilenced);
            if (isGroup || isFlutterOrProvider || depth == 0) {
                int current = view.getImportantForAccessibility();
                if (!savedAccessibility.containsKey(view)) {
                    savedAccessibility.put(view, current);
                }
                if (current != View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS) {
                    view.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
                }
            }
            if (isFlutterOrProvider && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (!alreadySilenced) {
                    View.AccessibilityDelegate originalDelegate;
                    try {
                        originalDelegate = Api29Delegate.get(view);
                    } catch (Throwable ignored) {
                        // Skip installing SILENT_ACCESSIBILITY_DELEGATE when original delegate could not be captured.
                        if (isGroup && depth < MAX_A11Y_WALK_DEPTH) {
                            ViewGroup vg = (ViewGroup) view;
                            for (int i = 0; i < vg.getChildCount(); i++) {
                                suppressAccessibilitySubtree(vg.getChildAt(i), depth + 1);
                            }
                        }
                        return;
                    }
                    if (originalDelegate != SILENT_ACCESSIBILITY_DELEGATE && !savedDelegatesApi29.containsKey(view)) {
                        savedDelegatesApi29.put(view, originalDelegate);
                    }
                    silencedViews.put(view, Boolean.TRUE);
                    try {
                        view.setAccessibilityDelegate(SILENT_ACCESSIBILITY_DELEGATE);
                    } catch (Throwable ignored) {
                    }
                } else {
                    try {
                        if (Api29Delegate.get(view) != SILENT_ACCESSIBILITY_DELEGATE) {
                            view.setAccessibilityDelegate(SILENT_ACCESSIBILITY_DELEGATE);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (isGroup && depth < MAX_A11Y_WALK_DEPTH) {
                ViewGroup vg = (ViewGroup) view;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    suppressAccessibilitySubtree(vg.getChildAt(i), depth + 1);
                }
            }
        }

        private static boolean isFlutterOrNodeProviderView(View view, boolean alreadySilenced) {
            String className = view.getClass().getName();
            if (className != null && className.contains("Flutter")) {
                return true;
            }
            if (alreadySilenced) {
                return true;
            }
            try {
                return view.getAccessibilityNodeProvider() != null;
            } catch (Throwable ignored) {
                return false;
            }
        }

        private void updateStatusBarScrim() {
            if (statusBarScrim == null || scheme == null) {
                return;
            }
            int topColor = M3eColorScheme.withAlpha(scheme.background, 248);
            int midColor = M3eColorScheme.withAlpha(scheme.background, 175);
            int botColor = M3eColorScheme.withAlpha(scheme.background, 0);
            GradientDrawable gd = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topColor, midColor, botColor});
            statusBarScrim.setBackground(gd);
        }

        private void applyClassicPillStyle(Activity a) {
            classicReturnPill.setBackground(new RippleDrawable(
                    ColorStateList.valueOf(M3eColorScheme.withAlpha(scheme.onPrimary, 40)),
                    M3eShapes.pill(scheme.primary),
                    M3eShapes.pill(Color.WHITE)
            ));
            classicReturnIcon.setImageDrawable(M3eIcons.get(a, M3eIcons.Icon.BACK, 16f, scheme.onPrimary));
            classicReturnLabel.setTextColor(scheme.onPrimary);
            classicReturnPill.setContentDescription(TdtuM3eStrings.get("cd_return_m3e"));
        }

        private void applyThemeLive() {
            Activity a = activityRef.get();
            if (a == null || destroyed) {
                return;
            }
            scheme = resolveScheme(a);
            String currentLang = TdtuM3eStrings.getLanguage();
            boolean langChanged = lastLanguage == null || !lastLanguage.equals(currentLang);
            lastLanguage = currentLang;
            String currentDefaultSemester = TdtuPreferences.normalizeDefaultSemester(TdtuRuntimeConfig.m3eDefaultSemester);
            boolean defaultSemesterChanged = lastDefaultSemester != null
                    && !lastDefaultSemester.equals(currentDefaultSemester);
            lastDefaultSemester = currentDefaultSemester;

            shellContainer.setBackgroundColor(scheme.background);
            updateStatusBarScrim();
            if (langChanged) {
                M3eComponents.FloatingPillNavBar.NavItem[] navItems = buildNavItems();
                List<M3eComponents.FloatingPillNavBar.FabAction> fabActions = buildFabActions();
                navBar.setItems(navItems);
                navBar.setFabActions(fabActions);
                navBar.setSelectedIndex(currentTab, false);
                navBar.setBadge(TAB_NOTICES, lastUnreadBadgeCount);
                navRail.setItems(navItems);
                navRail.setFabActions(fabActions);
                navRail.setSelectedIndex(currentTab, false);
                navRail.setBadge(TAB_NOTICES, lastUnreadBadgeCount);
            }
            navBar.updateTheme(scheme);
            navRail.updateTheme(scheme);
            M3eBlur.applyViewBlur(screenHost, a, isAnyFabMenuOpen() && M3eBlur.isEnabled());
            applyClassicPillStyle(a);
            toastPill.setTextColor(scheme.inverseOnSurface);
            toastPill.setBackground(M3eShapes.pill(scheme.inverseSurface));

            for (M3eScreen s : screens) {
                if (s != null) {
                    s.onThemeChanged(scheme);
                }
            }
            if (langChanged) {
                refreshAllScreens();
            } else if (defaultSemesterChanged) {
                scheduleScreen.onDefaultSemesterChanged();
                todayScreen.onDefaultSemesterChanged();
                campusScreen.onDefaultSemesterChanged();
            }
            if (loginScreen != null) {
                loginScreen.applyTheme(scheme);
            }
            if (qrScannerScreen != null) {
                qrScannerScreen.onThemeChanged(scheme);
            }
            navBar.requestBackdropRefresh();
            scheduleAutoRefreshIfNeeded();
            if (expressiveVisible) {
                syncCoveredAccessibility(true);
                applySystemBars(a.getWindow(), scheme);
            }
        }

        private void refreshAllScreens() {
            for (M3eScreen s : screens) {
                if (s != null) {
                    s.onDataUpdated();
                }
            }
            updateUnreadBadge();
        }

        private void updateUnreadBadge() {
            if (!TdtuM3eSession.isLoggedIn()) {
                lastUnreadBadgeCount = 0;
                navBar.setBadge(TAB_NOTICES, 0);
                navRail.setBadge(TAB_NOTICES, 0);
                return;
            }
            Activity a = activityRef.get();
            if (a == null) {
                return;
            }
            final WeakReference<HostState> stateRef = new WeakReference<>(this);
            TdtuM3eApiClient.getInstance(a).getUnreadNotificationCount(
                    new TdtuM3eApiClient.Callback<ApiResult<Integer>>() {
                        @Override
                        public void onResult(ApiResult<Integer> r) {
                            HostState st = stateRef.get();
                            if (st == null || st.destroyed) {
                                return;
                            }
                            if (r != null && r.ok && r.data != null) {
                                st.lastUnreadBadgeCount = Math.max(0, r.data);
                                st.navBar.setBadge(TAB_NOTICES, st.lastUnreadBadgeCount);
                                st.navRail.setBadge(TAB_NOTICES, st.lastUnreadBadgeCount);
                            }
                        }
                    });
        }

        private static boolean scrollFirstVisibleScrollViewToTop(View view) {
            if (view == null || view.getVisibility() != View.VISIBLE) {
                return false;
            }
            if (view instanceof ScrollView) {
                ((ScrollView) view).smoothScrollTo(0, 0);
                return true;
            }
            if (view instanceof ViewGroup) {
                ViewGroup group = (ViewGroup) view;
                for (int i = 0; i < group.getChildCount(); i++) {
                    if (scrollFirstVisibleScrollViewToTop(group.getChildAt(i))) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void selectTabInternal(int clamped, boolean animate, boolean back) {
            int previousIndex = currentTab;
            if (previousIndex == TAB_ME && clamped != TAB_ME && campusScreen.isInSubScreen()) {
                campusScreen.releaseTransientState();
            }
            if (clamped != TAB_SCHEDULE) {
                scheduleScreen.exitFullscreenIfActive();
            }
            currentTab = clamped;
            if (screenViews[clamped] == null) {
                View v = screens[clamped].buildView();
                screenViews[clamped] = v;
                screenHost.addView(v, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                propagateInsets(true);
            }
            View incoming = screenViews[clamped];
            View outgoing = (previousIndex >= 0 && previousIndex < screenViews.length && previousIndex != clamped)
                    ? screenViews[previousIndex]
                    : null;
            for (int i = 0; i < screenViews.length; i++) {
                View sv = screenViews[i];
                if (sv != null && i != clamped && i != previousIndex) {
                    sv.animate().setListener(null).cancel();
                    sv.setVisibility(View.GONE);
                    sv.setTranslationX(0f);
                    sv.setAlpha(1f);
                }
            }
            if (!animate || outgoing == null || previousIndex == clamped) {
                if (outgoing != null) {
                    outgoing.animate().setListener(null).cancel();
                    outgoing.setVisibility(View.GONE);
                    outgoing.setTranslationX(0f);
                    outgoing.setAlpha(1f);
                }
                if (incoming != null) {
                    incoming.animate().setListener(null).cancel();
                    incoming.setVisibility(View.VISIBLE);
                    incoming.setTranslationX(0f);
                    incoming.setAlpha(1f);
                }
            } else {
                int dir = !back && clamped > previousIndex ? 1 : -1;
                M3eMotion.animateSharedAxisX(incoming, outgoing, dir, 260L);
            }
            navBar.setSelectedIndex(clamped, !usingNavRail && animate);
            navRail.setSelectedIndex(clamped, usingNavRail && animate);
            syncCoveredAccessibility(expressiveVisible);
            if (pendingTabA11yRunnable != null) {
                getMainHandler().removeCallbacks(pendingTabA11yRunnable);
                pendingTabA11yRunnable = null;
            }
            if (expressiveVisible) {
                final WeakReference<HostState> stateRef = new WeakReference<>(this);
                pendingTabA11yRunnable = new Runnable() {
                    @Override
                    public void run() {
                        HostState s = stateRef.get();
                        if (s != null && !s.destroyed && s.expressiveVisible) {
                            s.syncCoveredAccessibility(true);
                        }
                    }
                };
                getMainHandler().postDelayed(pendingTabA11yRunnable, 250L);
            }
            syncNavBarVisibility();
            updatePredictiveBackRegistration();
        }

        private void resetBackPreview(boolean animate) {
            previewingBack = false;
            screenHost.animate().cancel();
            if (animate && screenHost.getScaleX() != 1f && M3eMotion.areAnimationsEnabled()) {
                screenHost.animate().scaleX(1f).scaleY(1f).translationX(0f)
                        .setDuration(160L).setInterpolator(M3eMotion.defaultEffects()).start();
            } else {
                screenHost.setScaleX(1f);
                screenHost.setScaleY(1f);
                screenHost.setTranslationX(0f);
            }
        }

        @Override
        public boolean handleBack() {
            resetBackPreview(true);
            if (!expressiveVisible) {
                return false;
            }
            if (loginVisible) {
                return false;
            }
            if (isQrScannerOpen()) {
                qrScannerScreen.close();
                if (!qrScannerScreen.isOpen()) {
                    qrScannerHost.setVisibility(View.GONE);
                }
                syncNavBarVisibility();
                updatePredictiveBackRegistration();
                return true;
            }
            if (isAnyFabMenuOpen()) {
                navBar.closeFabMenu(true);
                navRail.closeFabMenu(true);
                updatePredictiveBackRegistration();
                return true;
            }
            if (screens[currentTab].onBackPressed()) {
                // Only pop a shortcut after the last nested screen (e.g. Skills → course) closes.
                if (!history.fromShortcut() || isDetailOpen()) {
                    updatePredictiveBackRegistration();
                    return true;
                }
            }
            if (!history.canPop()) return false;
            selectTabInternal(history.pop(), true, true);
            return true;
        }

        private boolean isDetailOpen() {
            return (currentTab == TAB_ME && campusScreen.isInSubScreen())
                    || (currentTab == TAB_NOTICES && noticesScreen.isReaderOpen());
        }

        private void updatePredictiveBackRegistration() {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || predictiveBackHelper == null) {
                return;
            }
            Activity a = activityRef.get();
            if (a == null) {
                return;
            }
            // The native shell sits above Flutter's default callback, but not above the keyboard.
            boolean shouldIntercept = expressiveVisible && !loginVisible && !imeVisible && (
                    isQrScannerOpen()
                            || isAnyFabMenuOpen()
                            || history.canPop()
                            || isDetailOpen()
                            || (currentTab == TAB_SCHEDULE && scheduleScreen.isGridFullscreen())
            );
            if (!shouldIntercept && previewingBack) resetBackPreview(false);
            ((Api33PredictiveBack) predictiveBackHelper).sync(a, shouldIntercept, this);
        }

        private void handleFabAction(String id) {
            if ("id_pass".equals(id)) {
                openStudentIdPass();
            } else if ("scan_qr".equals(id)) {
                openQrScanner();
            } else if ("patches".equals(id)) {
                openPatchesSheet();
            } else if ("classic_ui".equals(id)) {
                openClassicFlutter();
            }
        }

        private M3eComponents.FloatingPillNavBar.NavItem[] buildNavItems() {
            return new M3eComponents.FloatingPillNavBar.NavItem[]{
                    new M3eComponents.FloatingPillNavBar.NavItem(
                            "home", M3eIcons.Icon.HOME, TdtuM3eStrings.get("nav_today")),
                    new M3eComponents.FloatingPillNavBar.NavItem(
                            "schedule", M3eIcons.Icon.CALENDAR, TdtuM3eStrings.get("nav_schedule")),
                    new M3eComponents.FloatingPillNavBar.NavItem(
                            "notices", M3eIcons.Icon.BELL, TdtuM3eStrings.get("nav_notices")),
                    new M3eComponents.FloatingPillNavBar.NavItem(
                            "me", M3eIcons.Icon.PERSON, TdtuM3eStrings.get("nav_me"))
            };
        }

        private List<M3eComponents.FloatingPillNavBar.FabAction> buildFabActions() {
            boolean vi = TdtuM3eStrings.isVietnamese();
            List<M3eComponents.FloatingPillNavBar.FabAction> actions = new ArrayList<>();
            actions.add(new M3eComponents.FloatingPillNavBar.FabAction(
                    "id_pass", M3eIcons.Icon.BARCODE, TdtuM3eStrings.get("fab_student_id")));
            actions.add(new M3eComponents.FloatingPillNavBar.FabAction(
                    "scan_qr", M3eIcons.Icon.QR, vi ? "Quét QR điểm danh" : "Scan QR"));
            actions.add(new M3eComponents.FloatingPillNavBar.FabAction(
                    "patches", M3eIcons.Icon.TUNE, "TDTU Patches"));
            actions.add(new M3eComponents.FloatingPillNavBar.FabAction(
                    "classic_ui", M3eIcons.Icon.CLASSIC_APP, TdtuM3eStrings.get("classic_return_pill")));
            return actions;
        }

        // ---------------------------------------------------------------------
        // M3eScreen.HostActions implementation
        // ---------------------------------------------------------------------

        @Override
        public void navigateToTab(int tabIndex) {
            navigate(tabIndex, false);
        }

        private void navigate(int tabIndex, boolean shortcut) {
            if (previewingBack) resetBackPreview(false);
            navBar.closeFabMenu(false);
            navRail.closeFabMenu(false);
            int tab = Math.max(TAB_TODAY, Math.min(TAB_ME, tabIndex));
            history.visit(currentTab, tab, shortcut);
            selectTabInternal(tab, true, false);
            if (expressiveVisible && !destroyed) {
                syncCoveredAccessibility(true);
            }
            navBar.requestBackdropRefresh();
        }

        @Override
        public void openStudentIdPass() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openStudentIdPass();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openTuition() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openTuition();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openDrl() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openDrl();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openFullProfile() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openFullProfile();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openSkillsLms() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openSkills();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openHandbook() {
            navigate(TAB_CAMPUS, true);
            campusScreen.openHandbook();
            updatePredictiveBackRegistration();
        }

        private boolean isQrScannerOpen() {
            return qrScannerScreen != null && qrScannerScreen.isOpen();
        }

        private void closeQrScannerImmediate() {
            if (qrScannerScreen != null && qrScannerScreen.isOpen()) {
                qrScannerScreen.close();
            }
            if (qrScannerHost.getVisibility() != View.GONE) {
                qrScannerHost.setVisibility(View.GONE);
            }
            syncQrOverlayAccessibility();
            updateToastBottomMargin(isNavChromeHidden());
        }

        private void onQrImagePicked(Uri uri) {
            if (!destroyed && qrScannerScreen != null && uri != null) {
                qrScannerScreen.onImagePicked(uri);
            }
        }

        private void onQrPermissionResult(int requestCode, String[] permissions, int[] grantResults) {
            if (!destroyed && qrScannerScreen != null) {
                qrScannerScreen.onPermissionResult(requestCode, permissions, grantResults);
            }
        }

        private void ensureQrScanner() {
            if (qrScannerScreen != null) {
                return;
            }
            Activity a = activityRef.get();
            if (a == null) {
                return;
            }
            qrScannerScreen = new M3eQrScannerScreen(a, scheme, new M3eQrScannerScreen.HostBridge() {
                @Override
                public void onCloseScanner() {
                    qrScannerHost.setVisibility(View.GONE);
                    syncNavBarVisibility();
                    updatePredictiveBackRegistration();
                }

                @Override
                public void onOpenStudentId() {
                    closeQrScannerImmediate();
                    openStudentIdPass();
                }

                @Override
                public void onOpenPortalUrl(String title, String url) {
                    closeQrScannerImmediate();
                    openPortalWebView(title, url);
                }

                @Override
                public void onOpenClassicQr() {
                    closeQrScannerImmediate();
                    setExpressiveVisible(false, false);
                    showToast(TdtuM3eStrings.isVietnamese()
                            ? "Dùng máy quét QR trong giao diện cổ điển"
                            : "Use QR scanner in Classic UI");
                }

                @Override
                public void onRequestCameraPermission() {
                    Activity act = activityRef.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        try {
                            act.requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_CAMERA_PERMISSION);
                        } catch (Throwable ignored) {
                        }
                    }
                }

                @Override
                public void onLaunchGalleryPicker() {
                    Activity act = activityRef.get();
                    if (act == null || act.isFinishing() || act.isDestroyed()) {
                        return;
                    }
                    try {
                        Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                        pick.setType("image/*");
                        pick.addCategory(Intent.CATEGORY_OPENABLE);
                        act.startActivityForResult(
                                Intent.createChooser(pick, TdtuM3eStrings.isVietnamese() ? "Chọn ảnh QR" : "Select QR image"),
                                REQ_PICK_QR_IMAGE
                        );
                    } catch (Throwable ignored) {
                        showToast(TdtuM3eStrings.isVietnamese()
                                ? "Không thể mở thư viện ảnh"
                                : "Could not open gallery");
                    }
                }

                @Override
                public void onTrackDialog(Dialog dialog) {
                    if (dialog != null) {
                        trackDialogInternal(dialog);
                    }
                }

                @Override
                public void onShowToast(String message) {
                    showToast(message);
                }
            });
            View v = qrScannerScreen.getRootView();
            if (v != null) {
                qrScannerHost.removeAllViews();
                qrScannerHost.addView(v, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            }
            qrScannerScreen.setInsets(topInsetPx, rawBottomInsetPx);
        }

        @Override
        public void openQrScanner() {
            if (destroyed || !expressiveVisible || loginVisible) {
                return;
            }
            navBar.closeFabMenu(false);
            navRail.closeFabMenu(false);
            campusScreen.releaseTransientState();
            ensureQrScanner();
            if (qrScannerScreen == null) {
                return;
            }
            qrScannerScreen.setInsets(topInsetPx, rawBottomInsetPx);
            qrScannerHost.setVisibility(View.VISIBLE);
            qrScannerScreen.open();
            syncNavBarVisibility();
            updatePredictiveBackRegistration();
        }

        @Override
        public void openPortalWebView(String title, String url) {
            navigate(TAB_CAMPUS, true);
            campusScreen.openPortalWebView(title, url);
            updatePredictiveBackRegistration();
        }

        @Override
        public void openPatchesSheet() {
            Activity a = activityRef.get();
            if (a != null) {
                TdtuExtraEntry.show(a);
            }
        }

        @Override
        public void openClassicFlutter() {
            setExpressiveVisible(false, false);
        }

        @Override
        public void openLogin() {
            showLoginOverlay();
        }

        @Override
        public void refreshAll() {
            lastAutoRefreshMs = System.currentTimeMillis();
            refreshAllScreens();
            scheduleAutoRefreshIfNeeded();
        }

        @Override
        public void showToast(String msg) {
            if (destroyed || msg == null || msg.trim().isEmpty()) {
                return;
            }
            if (hideToastRunnable != null) {
                getMainHandler().removeCallbacks(hideToastRunnable);
            }
            toastPill.animate().cancel();
            updateToastBottomMargin(isNavChromeHidden());
            toastPill.setText(msg.trim());
            toastPill.setTextColor(scheme.inverseOnSurface);
            toastPill.setBackground(M3eShapes.pill(scheme.inverseSurface));
            toastPill.setVisibility(View.VISIBLE);
            if (M3eMotion.areAnimationsEnabled()) {
                toastPill.setAlpha(0f);
                toastPill.setTranslationY(M3eComponents.dpF(toastPill.getContext(), 14f));
                toastPill.animate()
                        .alpha(1f)
                        .translationY(0f)
                        .setDuration(220L)
                        .setInterpolator(M3eMotion.defaultSpatial())
                        .start();
            } else {
                toastPill.setAlpha(1f);
                toastPill.setTranslationY(0f);
            }
            hideToastRunnable = new Runnable() {
                @Override
                public void run() {
                    if (destroyed) {
                        return;
                    }
                    if (M3eMotion.areAnimationsEnabled()) {
                        toastPill.animate()
                                .alpha(0f)
                                .translationY(M3eComponents.dpF(toastPill.getContext(), 10f))
                                .setDuration(180L)
                                .withEndAction(new Runnable() {
                                    @Override
                                    public void run() {
                                        toastPill.setVisibility(View.GONE);
                                    }
                                })
                                .start();
                    } else {
                        toastPill.setVisibility(View.GONE);
                    }
                }
            };
            getMainHandler().postDelayed(hideToastRunnable, 2400L);
        }

        @Override
        public void scheduleSubView(int subMode) {
            navigateToTab(TAB_SCHEDULE);
            scheduleScreen.setMode(subMode);
        }

        @Override
        public void openExamDate(String dateIso) {
            scheduleScreen.openDate(dateIso, true);
            navigateToTab(TAB_SCHEDULE);
        }

        @Override
        public void openNoticesTab(int filterIndex) {
            navigateToTab(TAB_NOTICES);
            noticesScreen.setFilter(filterIndex);
        }

        @Override
        public void openNoticeItem(TdtuM3eModels.NoticeItem item) {
            navigate(TAB_NOTICES, item != null);
            if (item != null) {
                noticesScreen.openNotice(item);
            } else {
                noticesScreen.setFilter(0);
            }
            updatePredictiveBackRegistration();
        }

        @Override
        public void openNewsItem(TdtuM3eModels.NewsItem item) {
            if (!TdtuRuntimeConfig.m3eShowNews) {
                return;
            }
            navigate(TAB_NOTICES, item != null);
            if (item != null) {
                noticesScreen.openNews(item);
            } else {
                noticesScreen.setFilter(3);
            }
            updatePredictiveBackRegistration();
        }
    }
}
