// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketLifecycle.java
// Java / Android API 26+ / Shared Application.ActivityLifecycleCallbacks dispatcher for Stage 1+ subsystems

package io.github.ryuuseiakira.locket.extension;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Registers a single {@link Application.ActivityLifecycleCallbacks} observer on the host
 * {@link Application} so pause/resume/background transitions flow to {@link LocketAppLock},
 * {@link LocketScreenFlash}, {@link LocketMicrophone}, {@link LocketGridDrawable},
 * {@link LocketDisplayRefresh}, {@link LocketBulkSaveManager},
 * Recents Privacy Shield (API 33+), Keep Screen Awake, and Camera Brightness Boost without adding
 * per-patch DEX hooks on {@code MainActivity}.
 *
 * <p>Recents privacy, keep-screen-awake, and display refresh window hooks adapted from
 * {@code k4z3x0r/kazexor-patches} (GPL-3.0).
 */
public final class LocketLifecycle implements Application.ActivityLifecycleCallbacks {

    private static final long VIP_AUTO_SYNC_DELAY_MS = 2_000L;

    private static final AtomicBoolean REGISTERED = new AtomicBoolean(false);
    private static final Object DIALOGS_LOCK = new Object();
    private static final Set<Dialog> ACTIVE_DIALOGS =
            Collections.newSetFromMap(new WeakHashMap<Dialog, Boolean>());
    private static final ExecutorService STORE_WARMUP_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "LocketLifecycle-Warmup");
        t.setDaemon(true);
        return t;
    });
    private static volatile boolean dialogsSecureFlag;
    private static volatile Context appContext;
    private static volatile Handler mainHandler;
    private static volatile String hostMainActivityClassName = "com.locket.Locket.MainActivity";
    private static volatile WeakReference<Activity> resumedActivityRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> keepScreenOnOwnerRef = new WeakReference<>(null);
    private static volatile WeakReference<Activity> brightnessBoostOwnerRef = new WeakReference<>(null);
    private static volatile boolean recentsMethodLookedUp;
    private static volatile Method setRecentsScreenshotEnabledMethod;

    private static final Runnable VIP_AUTO_SYNC_TASK = () -> {
        if (getResumedActivity() != null && LocketPatchesSettings.isVipAutoSaveActive()) {
            LocketBulkSaveManager.maybeAutoSyncForVip();
        }
    };

    private int startedCount;

    private LocketLifecycle() {
    }

    /** Records the host MainActivity class name so SDK/library activities are ignored by lifecycle hooks. */
    static void registerHostMainActivity(Activity activity) {
        if (activity != null && !(activity instanceof LocketResultActivity)) {
            hostMainActivityClassName = activity.getClass().getName();
        }
    }

    /** Idempotently attaches {@link LocketLifecycle} to the host {@link Application}. */
    public static void ensureRegistered(Context context) {
        if (context == null) {
            return;
        }
        Context app = context.getApplicationContext();
        Context effective = app != null ? app : context;
        if (appContext == null) {
            appContext = effective;
        }
        if (REGISTERED.get() || !(app instanceof Application)) {
            return;
        }
        if (REGISTERED.compareAndSet(false, true)) {
            ((Application) app).registerActivityLifecycleCallbacks(new LocketLifecycle());
            LocketPatchesLogger.debug("Lifecycle", "Registered Application.ActivityLifecycleCallbacks");
        }
    }

    /** Returns the cached host application {@link Context}, falling back to {@link LocketJsChannel}. */
    public static Context getAppContext() {
        Context ctx = appContext;
        if (ctx != null) {
            return ctx;
        }
        return LocketJsChannel.resolveAppContext();
    }

    /** Returns the currently resumed host {@link Activity}, or {@code null} if unavailable. */
    public static Activity getResumedActivity() {
        Activity activity = resumedActivityRef.get();
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return null;
        }
        return activity;
    }

    /**
     * Registers an active extension {@link Dialog} in a thread-safe weak set so App Lock can
     * dismiss floating {@code PhoneWindow}s and mirror {@code FLAG_SECURE} across every open dialog.
     */
    public static void registerDialog(Dialog d) {
        if (d == null) {
            return;
        }
        synchronized (DIALOGS_LOCK) {
            ACTIVE_DIALOGS.add(d);
        }
        boolean secure = dialogsSecureFlag || LocketAppLock.isLocked();
        if (secure) {
            runOnMainOrDirect(() -> applySecureFlagToDialogWindow(d, true));
        }
    }

    /** Unregisters an extension {@link Dialog} on dismissal. */
    public static void unregisterDialog(Dialog d) {
        if (d == null) {
            return;
        }
        synchronized (DIALOGS_LOCK) {
            ACTIVE_DIALOGS.remove(d);
        }
    }

    /** Dismisses all tracked extension {@link Dialog}s belonging to {@code activity} before teardown. */
    public static void dismissDialogsForActivity(final Activity activity) {
        if (activity == null) {
            return;
        }
        final List<Dialog> toDismiss = new ArrayList<>();
        synchronized (DIALOGS_LOCK) {
            if (!ACTIVE_DIALOGS.isEmpty()) {
                for (Dialog d : new ArrayList<>(ACTIVE_DIALOGS)) {
                    if (d == null) {
                        continue;
                    }
                    Activity owner = resolveDialogActivity(d);
                    if (owner == null || owner == activity) {
                        toDismiss.add(d);
                        ACTIVE_DIALOGS.remove(d);
                    }
                }
            }
        }
        if (toDismiss.isEmpty()) {
            return;
        }
        runOnMainOrDirect(() -> {
            for (Dialog d : toDismiss) {
                try {
                    if (d.isShowing()) {
                        d.dismiss();
                    }
                } catch (RuntimeException ignored) {
                    // Ignore window teardown races.
                }
            }
        });
    }

    private static Activity resolveDialogActivity(Dialog d) {
        if (d == null) {
            return null;
        }
        Activity owner = d.getOwnerActivity();
        if (owner != null) {
            return owner;
        }
        Context ctx = d.getContext();
        int guard = 0;
        while (ctx instanceof android.content.ContextWrapper && guard++ < 8) {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
            ctx = ((android.content.ContextWrapper) ctx).getBaseContext();
        }
        return ctx instanceof Activity ? (Activity) ctx : null;
    }

    /** Dismisses all tracked extension {@link Dialog}s so none float above the App Lock shield. */
    public static void dismissAllDialogs() {
        final List<Dialog> snapshot;
        synchronized (DIALOGS_LOCK) {
            if (ACTIVE_DIALOGS.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(ACTIVE_DIALOGS);
            ACTIVE_DIALOGS.clear();
        }
        runOnMainOrDirect(() -> {
            for (Dialog d : snapshot) {
                if (d == null) {
                    continue;
                }
                try {
                    if (d.isShowing()) {
                        d.dismiss();
                    }
                } catch (RuntimeException ignored) {
                    // Ignore window teardown races.
                }
            }
        });
    }

    /** Mirrors {@link WindowManager.LayoutParams#FLAG_SECURE} onto every active registered dialog window. */
    public static void syncSecureFlagOnDialogs(final boolean secure) {
        dialogsSecureFlag = secure;
        final List<Dialog> snapshot;
        synchronized (DIALOGS_LOCK) {
            if (ACTIVE_DIALOGS.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<>(ACTIVE_DIALOGS);
        }
        runOnMainOrDirect(() -> {
            for (Dialog d : snapshot) {
                applySecureFlagToDialogWindow(d, secure);
            }
        });
    }

    private static void applySecureFlagToDialogWindow(Dialog d, boolean secure) {
        if (d == null) {
            return;
        }
        try {
            Window w = d.getWindow();
            if (w != null) {
                if (secure) {
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                } else {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
        } catch (RuntimeException ignored) {
            // Ignore detached or headless dialog windows.
        }
    }

    private static void runOnMainOrDirect(Runnable task) {
        try {
            Looper main = Looper.getMainLooper();
            if (main == null || Looper.myLooper() == main) {
                task.run();
                return;
            }
            Handler h = resolveMainHandler();
            if (h != null) {
                h.post(task);
            } else {
                task.run();
            }
        } catch (RuntimeException ignored) {
            // Pure-JVM unit tests without Android Looper.
            task.run();
        }
    }

    /**
     * Applies Recents Privacy Shield ({@link LocketPatchFeature#RECENTS_PRIVACY_SHIELD}) using
     * Android 13+ (API 33+) {@code Activity.setRecentsScreenshotEnabled(!active)} so Recent Apps
     * thumbnails stay blank without touching {@code FLAG_SECURE} (preserving in-app screenshots and
     * avoiding conflicts on API 26–32).
     */
    public static void applyRecentsPrivacy(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.RECENTS_PRIVACY_SHIELD)) {
            return;
        }
        boolean active = LocketPatchesSettings.isActive(LocketPatchFeature.RECENTS_PRIVACY_SHIELD);
        if (Build.VERSION.SDK_INT >= 33) {
            invokeSetRecentsScreenshotEnabled(activity, !active);
        } else if (active) {
            LocketPatchesLogger.debug("RecentsPrivacy",
                    "API " + Build.VERSION.SDK_INT + " < 33: skipping FLAG_SECURE to avoid conflicts");
        }
    }

    /**
     * Applies or clears {@link WindowManager.LayoutParams#FLAG_KEEP_SCREEN_ON} for
     * {@link LocketPatchFeature#KEEP_SCREEN_AWAKE} without disturbing flags owned by other flows.
     */
    public static void applyKeepScreenAwake(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!LocketPatchesSettings.isApplied(LocketPatchFeature.KEEP_SCREEN_AWAKE)) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            boolean active = LocketPatchesSettings.isActive(LocketPatchFeature.KEEP_SCREEN_AWAKE);
            if (active) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                keepScreenOnOwnerRef = new WeakReference<>(activity);
                LocketPatchesLogger.debug("KeepScreenAwake", "Applied FLAG_KEEP_SCREEN_ON");
            } else if (keepScreenOnOwnerRef.get() == activity) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                keepScreenOnOwnerRef = new WeakReference<>(null);
                LocketPatchesLogger.debug("KeepScreenAwake", "Cleared FLAG_KEEP_SCREEN_ON");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("KeepScreenAwake", "Failed updating window flag: " + ex.getMessage());
        }
    }

    /**
     * Pure deterministic window brightness coordinator shared by {@link #syncWindowBrightnessOnUi(Activity)}
     * and JVM unit tests.
     */
    static float computeDesiredWindowBrightness(
            boolean flashPeakActive,
            boolean cameraBoostActive,
            boolean hasAttachedPreview,
            float fallbackBrightness
    ) {
        if (flashPeakActive || (cameraBoostActive && hasAttachedPreview)) {
            return 1.0f;
        }
        return LocketScreenFlash.sanitizeSavedBrightness(fallbackBrightness);
    }

    /**
     * Single coordinator for {@link WindowManager.LayoutParams#screenBrightness} across
     * {@link LocketScreenFlash} and front-camera {@link LocketPatchFeature#ALWAYS_ON_TORCH}
     * brightness boost so screen-flash end never wipes an active front-camera torch boost.
     */
    public static void syncWindowBrightnessOnUi(Activity activity) {
        syncWindowBrightnessOnUi(activity, WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE);
    }

    static void syncWindowBrightnessOnUi(Activity activity, float fallbackBrightness) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        boolean flashActive = LocketScreenFlash.isPeakBrightnessActive();
        boolean frontBoostActive = LocketBridgeDispatcher.isFrontBrightnessBoostActive()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.ALWAYS_ON_TORCH)
                && LocketPatchesSettings.isActive(LocketPatchFeature.ALWAYS_ON_TORCH)
                && LocketPatchesSettings.getOptionBoolean(LocketPatchOption.TORCH_FRONT_BRIGHTNESS_BOOST);
        boolean cameraActive = frontBoostActive && LocketBridgeDispatcher.isCameraConsumingEvents();
        float desired = computeDesiredWindowBrightness(
                flashActive,
                frontBoostActive,
                cameraActive,
                fallbackBrightness
        );
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp == null) {
                return;
            }
            if (desired >= 1.0f) {
                if (lp.screenBrightness != 1.0f) {
                    lp.screenBrightness = 1.0f;
                    window.setAttributes(lp);
                }
                if (frontBoostActive && cameraActive) {
                    brightnessBoostOwnerRef = new WeakReference<>(activity);
                }
                LocketPatchesLogger.debug("BrightnessBoost",
                        "Synced screenBrightness=1.0 (flash=" + flashActive + ", frontBoost=" + cameraActive + ")");
            } else {
                boolean wasOwner = brightnessBoostOwnerRef.get() == activity;
                if (wasOwner) {
                    brightnessBoostOwnerRef = new WeakReference<>(null);
                }
                if (wasOwner || lp.screenBrightness >= LocketScreenFlash.MAX_SAVABLE_BRIGHTNESS) {
                    lp.screenBrightness = desired;
                    window.setAttributes(lp);
                    LocketPatchesLogger.debug("BrightnessBoost", "Restored screenBrightness=" + desired);
                }
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("BrightnessBoost", "Failed updating screenBrightness: " + ex.getMessage());
        }
    }

    /**
     * Applies or restores the window {@code screenBrightness = 1.0f} override for
     * front-camera {@link LocketPatchFeature#ALWAYS_ON_TORCH} via {@link #syncWindowBrightnessOnUi(Activity)}.
     */
    public static void applyBrightnessBoost(Activity activity) {
        syncWindowBrightnessOnUi(activity);
    }

    /** Re-syncs window brightness on the currently resumed host Activity (safe from any thread). */
    static void syncBrightnessForResumedActivity() {
        final Activity activity = getResumedActivity();
        if (activity == null) {
            return;
        }
        runOnMainOrDirect(() -> syncWindowBrightnessOnUi(activity));
    }

    private static void clearBrightnessBoostOnLeave(Activity activity) {
        if (brightnessBoostOwnerRef.get() != activity) {
            return;
        }
        brightnessBoostOwnerRef = new WeakReference<>(null);
        if (activity == null || activity.isDestroyed() || LocketScreenFlash.isPeakBrightnessActive()) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null) {
                return;
            }
            WindowManager.LayoutParams lp = window.getAttributes();
            if (lp != null) {
                lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Re-applies Recents Privacy Shield, Keep Screen Awake, Camera Brightness Boost, and
     * High Refresh Rate live to the currently resumed host activity when settings change.
     */
    public static void refreshWindowFlags() {
        final Activity activity = getResumedActivity();
        if (activity == null) {
            return;
        }
        Runnable task = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            applyRecentsPrivacy(activity);
            applyKeepScreenAwake(activity);
            applyBrightnessBoost(activity);
            LocketDisplayRefresh.applyTo(activity);
        };
        if (Looper.myLooper() == Looper.getMainLooper()) {
            task.run();
        } else {
            activity.runOnUiThread(task);
        }
    }

    private static Handler resolveMainHandler() {
        Handler h = mainHandler;
        if (h == null) {
            Looper main = Looper.getMainLooper();
            if (main == null) {
                return null;
            }
            h = new Handler(main);
            mainHandler = h;
        }
        return h;
    }

    private static void invokeSetRecentsScreenshotEnabled(Activity activity, boolean enabled) {
        try {
            if (!recentsMethodLookedUp) {
                recentsMethodLookedUp = true;
                setRecentsScreenshotEnabledMethod = Activity.class.getMethod(
                        "setRecentsScreenshotEnabled", boolean.class);
            }
            Method m = setRecentsScreenshotEnabledMethod;
            if (m != null) {
                m.invoke(activity, Boolean.valueOf(enabled));
                LocketPatchesLogger.debug("RecentsPrivacy", "setRecentsScreenshotEnabled(" + enabled + ")");
            }
        } catch (Throwable ex) {
            LocketPatchesLogger.warn("RecentsPrivacy", "setRecentsScreenshotEnabled failed: " + ex.getMessage());
        }
    }

    private static boolean isHostMainActivity(Activity activity) {
        if (activity == null || activity instanceof LocketResultActivity) {
            return false;
        }
        String expected = hostMainActivityClassName;
        return expected == null || expected.equals(activity.getClass().getName());
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (activity == null || activity instanceof LocketResultActivity) {
            return;
        }
        boolean wasBackground = startedCount == 0;
        startedCount++;
        if (wasBackground && isHostMainActivity(activity)) {
            LocketAppLock.onAppForegrounded(activity);
        }
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!isHostMainActivity(activity)) {
            return;
        }
        resumedActivityRef = new WeakReference<>(activity);
        final Context warmupCtx = activity.getApplicationContext() != null
                ? activity.getApplicationContext()
                : activity;
        STORE_WARMUP_EXECUTOR.execute(() -> {
            try {
                LocketFriendMuteStore.init(warmupCtx);
                LocketVipStore.init(warmupCtx);
                LocketDeletedMomentsStore.init(warmupCtx);
            } catch (Throwable ignored) {
                // Best-effort async store warmup.
            }
        });
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.VIDEO_PLAYBACK_CONTROL)) {
            LocketNetworkMonitor.init(activity);
        }
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
            LocketNotificationPrivacy.ensureScreenOffReceiverIfNeeded(activity);
        }
        LocketAppLock.onActivityResumed(activity);
        applyRecentsPrivacy(activity);
        applyKeepScreenAwake(activity);
        applyBrightnessBoost(activity);
        LocketDisplayRefresh.applyTo(activity);
        if (LocketPatchesSettings.isApplied(LocketPatchFeature.MICROPHONE_AUDIO)) {
            LocketGridDrawable.refreshAll();
        }
        if (LocketPatchesSettings.isVipAutoSaveActive()) {
            Handler h = resolveMainHandler();
            if (h != null) {
                h.removeCallbacks(VIP_AUTO_SYNC_TASK);
                h.postDelayed(VIP_AUTO_SYNC_TASK, VIP_AUTO_SYNC_DELAY_MS);
            }
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {
        if (!isHostMainActivity(activity)) {
            return;
        }
        if (resumedActivityRef.get() == activity) {
            resumedActivityRef = new WeakReference<>(null);
        }
        Handler h = mainHandler;
        if (h != null) {
            h.removeCallbacks(VIP_AUTO_SYNC_TASK);
        }
        clearBrightnessBoostOnLeave(activity);
        LocketGridDrawable.clearTouchTracking();
        LocketScreenFlash.onActivityPaused(activity);
        LocketAppLock.onActivityPaused(activity);
    }

    @Override
    public void onActivityStopped(Activity activity) {
        if (activity == null || activity instanceof LocketResultActivity) {
            return;
        }
        if (startedCount > 0) {
            startedCount--;
        }
        if (startedCount == 0 && !activity.isChangingConfigurations()) {
            if (!LocketResultActivity.isKeyguardAuthInFlightOrRecentlyCompleted()) {
                LocketAppLock.onAppBackgrounded();
            }
        }
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        dismissDialogsForActivity(activity);
        if (isHostMainActivity(activity)) {
            LocketPatchesEntry.dismissIfOwnedBy(activity);
            if (resumedActivityRef.get() == activity) {
                resumedActivityRef = new WeakReference<>(null);
            }
            if (keepScreenOnOwnerRef.get() == activity) {
                keepScreenOnOwnerRef = new WeakReference<>(null);
            }
            LocketBridgeDispatcher.clearFrontBrightnessBoost();
            clearBrightnessBoostOnLeave(activity);
            LocketGridDrawable.clearTouchTracking();
            LocketScreenFlash.onActivityPaused(activity);
            LocketAppLock.onActivityDestroyed(activity);
        }
    }
}
