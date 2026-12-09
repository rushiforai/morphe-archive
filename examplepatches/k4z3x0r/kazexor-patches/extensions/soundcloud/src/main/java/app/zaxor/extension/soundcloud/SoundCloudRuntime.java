// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudRuntime.java
// Java / Android API 26+ / Unified runtime bridge for Zaxor SoundCloud customization, UI, DSP & UX hooks

package app.zaxor.extension.soundcloud;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Display;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.compose.runtime.Composer;

import com.soundcloud.android.ui.components.compose.actionlists.ActionListItemKt;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Calendar;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.extension.soundcloud.audio.SoundCloudDeviceAudioProfile;
import app.zaxor.extension.soundcloud.audio.SoundCloudNoisyGuard;
import app.zaxor.extension.soundcloud.audio.SoundCloudPlaybackSpeed;
import app.zaxor.extension.soundcloud.audio.SoundCloudShakeDetector;
import app.zaxor.extension.soundcloud.audio.SoundCloudVolumeKeySkip;
import app.zaxor.extension.soundcloud.sleeptimer.SleepTimerDialog;
import app.zaxor.extension.soundcloud.ui.SoundCloudDoubleBackExit;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

@SuppressWarnings("unused")
public final class SoundCloudRuntime {

    private static final int ACTION_ITEM_DEFAULT_MASK = 1980;
    private static final String WARM_TINT_TAG = "zaxor_sc_warm_tint";
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;
    private static volatile Unit cachedKotlinUnit;
    private static int startedActivities;
    private static volatile long lastBackPressElapsedMs;
    private static final Map<Activity, Object> BACK_CALLBACKS = Collections.synchronizedMap(new WeakHashMap<>());
    private static final ConcurrentHashMap<Class<?>, Method> SUPPORT_FM_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> BACK_DISPATCHER_CACHE = new ConcurrentHashMap<>();
    private static final WeakHashMap<Window, Boolean> OWNED_KEEP_SCREEN_ON = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Integer> OWNED_ORIENTATION = new WeakHashMap<>();

    private SoundCloudRuntime() {
    }

    // ---- Lifecycle & Activity tracking ----

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        SoundCloudSettings.init(app);
        if (SoundCloudSettings.isApplied(SoundCloudPatchFeature.CRASH_LOG_DIAGNOSTICS.id)) {
            SoundCloudLogger.installCrashHandler(app);
        }
        registerLifecycle(app);
        SoundCloudNoisyGuard.register(app);
        SoundCloudDeviceAudioProfile.register(app);
        SoundCloudWaveVController.registerBluetoothGuard(app);
        SoundCloudLogger.info("Zaxor SoundCloud runtime attached to " + app.getPackageName());
    }

    public static void onActivityCreate(Activity activity) {
        if (activity == null) return;
        SoundCloudSettings.init(activity);
        currentActivity = new WeakReference<>(activity);
        if (activity.getApplication() != null) {
            registerLifecycle(activity.getApplication());
        }
        applyScreenComfort(activity);
    }

    private static void registerLifecycle(Application app) {
        synchronized (SoundCloudRuntime.class) {
            if (lifecycleRegistered || app == null) return;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {
                    currentActivity = new WeakReference<>(a);
                    applyScreenComfort(a);
                }
                @Override public void onActivityStarted(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    startedActivities++;
                    SoundCloudAppLock.onActivityStarted(a);
                }
                @Override public void onActivityResumed(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    applyScreenComfort(a);
                    syncPredictiveDoubleBack(a);
                    SoundCloudShakeDetector.onActivityResumed(a);
                    SoundCloudAppLock.onActivityResumed(a);
                }
                @Override public void onActivityPaused(Activity a) {
                    SoundCloudShakeDetector.onActivityPaused();
                    SoundCloudVolumeKeySkip.cancelPending();
                    SoundCloudAppLock.onActivityPaused(a);
                }
                @Override public void onActivityStopped(Activity a) {
                    startedActivities = Math.max(0, startedActivities - 1);
                    if (startedActivities == 0 && !a.isChangingConfigurations()) {
                        SoundCloudAppLock.onAppBackgrounded();
                    }
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
                @Override public void onActivityDestroyed(Activity a) {
                    unregisterPredictiveDoubleBack(a);
                    if (currentActivity.get() == a) {
                        currentActivity = new WeakReference<>(null);
                    }
                    SoundCloudAppLock.onActivityDestroyed(a);
                }
            });
            lifecycleRegistered = true;
        }
    }

    public static Activity getCurrentActivity() {
        Activity a = currentActivity.get();
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            return a;
        }
        return null;
    }

    /** Pure-JVM dusk-to-dawn schedule check (21:00–06:00). */
    public static boolean isDuskToDawnHour(int hourOfDay) {
        return hourOfDay >= 21 || hourOfDay < 6;
    }

    private static boolean isNightWindowActive() {
        if (!SoundCloudSettings.isNightDuskScheduleEnabled()) return true;
        try {
            return isDuskToDawnHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
        } catch (Throwable ignored) {
            return true;
        }
    }

    /** Applies Keep Screen Awake (decoupled), Night Dimmer, Warm Blue-Light Tint, Refresh Rate & Orientation Lock. */
    public static void applyScreenComfort(Activity activity) {
        if (activity == null) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            boolean comfort = SoundCloudSettings.isActive("screen_comfort");
            boolean wantAwake = comfort && SoundCloudSettings.isKeepScreenAwakeOnly();
            if (wantAwake) {
                synchronized (OWNED_KEEP_SCREEN_ON) {
                    OWNED_KEEP_SCREEN_ON.put(window, Boolean.TRUE);
                }
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_SCREEN_ON) {
                    owned = Boolean.TRUE.equals(OWNED_KEEP_SCREEN_ON.remove(window));
                }
                if (owned) {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }

            boolean nightOn = isNightWindowActive();
            int dimmerPct = (comfort && nightOn) ? SoundCloudSettings.getNightDimmerPercent() : 0;
            WindowManager.LayoutParams lp = window.getAttributes();
            boolean changed = false;
            float desired = dimmerPct > 0 ? Math.max(0.01f, dimmerPct / 100f) : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            if (Math.abs(lp.screenBrightness - desired) > 0.005f) {
                lp.screenBrightness = desired;
                changed = true;
            }

            // Display Studio: 60/90/120Hz preferred display mode + Orientation + Warm Tint
            boolean studio = SoundCloudSettings.isActive("display_studio");
            int targetModeId = 0;
            if (studio) {
                String hzMode = SoundCloudSettings.getDisplayRefreshHz();
                if (!"auto".equals(hzMode)) {
                    float targetHz = "120".equals(hzMode) ? 120f : ("90".equals(hzMode) ? 90f : 60f);
                    Display disp = activity.getWindowManager() != null ? activity.getWindowManager().getDefaultDisplay() : null;
                    if (disp != null) {
                        Display.Mode best = null;
                        float bestDiff = Float.MAX_VALUE;
                        Display.Mode cur = disp.getMode();
                        for (Display.Mode m : disp.getSupportedModes()) {
                            if (cur != null && (m.getPhysicalWidth() != cur.getPhysicalWidth()
                                    || m.getPhysicalHeight() != cur.getPhysicalHeight())) {
                                continue;
                            }
                            float diff = Math.abs(m.getRefreshRate() - targetHz);
                            if (diff < bestDiff) {
                                bestDiff = diff;
                                best = m;
                            }
                        }
                        if (best != null) targetModeId = best.getModeId();
                    }
                }
            }
            if (lp.preferredDisplayModeId != targetModeId) {
                lp.preferredDisplayModeId = targetModeId;
                changed = true;
            }
            if (changed) {
                window.setAttributes(lp);
            }

            // Orientation lock (reversible when Display Studio is toggled OFF)
            if (studio) {
                String orient = SoundCloudSettings.getDisplayOrientation();
                int req = "portrait".equals(orient)
                        ? ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        : ("landscape".equals(orient)
                        ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
                if (req != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                    synchronized (OWNED_ORIENTATION) {
                        if (!OWNED_ORIENTATION.containsKey(activity)) {
                            OWNED_ORIENTATION.put(activity, activity.getRequestedOrientation());
                        }
                    }
                    if (activity.getRequestedOrientation() != req) {
                        activity.setRequestedOrientation(req);
                    }
                } else {
                    restoreOwnedOrientation(activity);
                }
            } else {
                restoreOwnedOrientation(activity);
            }

            // Warm Blue-Light Tint Overlay
            applyWarmTintOverlay(activity, studio && nightOn ? SoundCloudSettings.getWarmTintMode() : "off");
        } catch (Throwable ignored) {
        }
    }

    private static void applyWarmTintOverlay(Activity activity, String mode) {
        try {
            View content = activity.findViewById(android.R.id.content);
            if (!(content instanceof ViewGroup)) return;
            ViewGroup root = (ViewGroup) content;
            View existing = root.findViewWithTag(WARM_TINT_TAG);
            int color = "amber".equals(mode) ? 0x42FF6A00 : ("warm".equals(mode) ? 0x26FF9E2C : 0);
            if (color == 0) {
                if (existing != null) root.removeView(existing);
                return;
            }
            if (existing == null) {
                View overlay = new View(activity);
                overlay.setTag(WARM_TINT_TAG);
                overlay.setClickable(false);
                overlay.setFocusable(false);
                overlay.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                overlay.setBackgroundColor(color);
                root.addView(overlay, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            } else {
                existing.setBackgroundColor(color);
                existing.bringToFront();
            }
        } catch (Throwable ignored) {
        }
    }

    public static void refreshScreenComfortOnCurrent() {
        Activity a = getCurrentActivity();
        if (a != null) {
            a.runOnUiThread(() -> {
                applyScreenComfort(a);
                syncPredictiveDoubleBack(a);
            });
        }
    }

    // ---- Double-Back Exit & Volume-Key Track Skip ----

    private static long monotonicNowMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    private static boolean isMainExitActivity(Activity activity) {
        if (activity == null || activity instanceof SoundCloudSettingsActivity) return false;
        String n = activity.getClass().getName();
        return n.endsWith(".MainActivity") || n.contains("ui.main.MainActivity");
    }

    private static void restoreOwnedOrientation(Activity activity) {
        Integer orig;
        synchronized (OWNED_ORIENTATION) {
            orig = OWNED_ORIENTATION.remove(activity);
        }
        if (orig != null && activity.getRequestedOrientation() != orig) {
            try { activity.setRequestedOrientation(orig); } catch (Throwable ignored) {}
        }
    }

    private static boolean hasSupportFragmentBackStack(Object fm, int depth) {
        if (fm == null || depth > 4) return false;
        try {
            Object cnt = fm.getClass().getMethod("getBackStackEntryCount").invoke(fm);
            if (cnt instanceof Integer && ((Integer) cnt) > 0) return true;
            Object frags = fm.getClass().getMethod("getFragments").invoke(fm);
            if (frags instanceof java.util.List) {
                for (Object f : (java.util.List<?>) frags) {
                    if (f == null) continue;
                    try {
                        Object vis = f.getClass().getMethod("isVisible").invoke(f);
                        if (!Boolean.TRUE.equals(vis)) continue;
                        Object child = f.getClass().getMethod("getChildFragmentManager").invoke(f);
                        if (hasSupportFragmentBackStack(child, depth + 1)) return true;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean hasEnabledOnBackPressedCallback(Activity activity) {
        if (activity == null) return false;
        try {
            Class<?> cls = activity.getClass();
            Method m = BACK_DISPATCHER_CACHE.get(cls);
            if (m == null && !BACK_DISPATCHER_CACHE.containsKey(cls)) {
                try { m = cls.getMethod("getOnBackPressedDispatcher"); } catch (NoSuchMethodException ignored) { m = null; }
                if (m != null) BACK_DISPATCHER_CACHE.put(cls, m);
            }
            if (m != null) {
                Object disp = m.invoke(activity);
                if (disp != null) {
                    Object has = disp.getClass().getMethod("hasEnabledCallbacks").invoke(disp);
                    if (Boolean.TRUE.equals(has)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static boolean hasOpenFragmentBackStack(Activity activity) {
        if (activity == null) return false;
        try {
            if (activity.getFragmentManager() != null && activity.getFragmentManager().getBackStackEntryCount() > 0) {
                return true;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> cls = activity.getClass();
            Method m = SUPPORT_FM_CACHE.get(cls);
            if (m == null && !SUPPORT_FM_CACHE.containsKey(cls)) {
                try { m = cls.getMethod("getSupportFragmentManager"); } catch (NoSuchMethodException ignored) { m = null; }
                if (m != null) SUPPORT_FM_CACHE.put(cls, m);
            }
            if (m != null) {
                Object fm = m.invoke(activity);
                if (hasSupportFragmentBackStack(fm, 0)) return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean hasActiveNavigationOrSheet(Activity activity) {
        if (activity == null) return false;
        try {
            if (!activity.isTaskRoot()) return true;
        } catch (Throwable ignored) {}
        return hasOpenFragmentBackStack(activity) || hasEnabledOnBackPressedCallback(activity);
    }

    public static boolean shouldConsumeBackExit(Activity activity) {
        if (!SoundCloudSettings.isActive("double_back_exit")) return false;
        if (SoundCloudAppLock.isLocked()) return true;
        if (!isMainExitActivity(activity) || hasActiveNavigationOrSheet(activity)) return false;
        long now = monotonicNowMs();
        if (lastBackPressElapsedMs > 0L && (now - lastBackPressElapsedMs) <= 2000L) {
            lastBackPressElapsedMs = 0L;
            return false;
        }
        lastBackPressElapsedMs = now;
        try {
            Toast.makeText(activity,
                    SoundCloudI18n.t("Press Back again to exit SoundCloud", "Nhấn Quay lại lần nữa để thoát SoundCloud"),
                    Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {}
        return true;
    }

    private static void syncPredictiveDoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || !isMainExitActivity(activity)) return;
        boolean want = SoundCloudSettings.isActive("double_back_exit");
        synchronized (BACK_CALLBACKS) {
            Object existing = BACK_CALLBACKS.get(activity);
            if (want && existing == null) {
                try {
                    final WeakReference<Activity> actRef = new WeakReference<>(activity);
                    android.window.OnBackInvokedCallback cb = () -> {
                        Activity act = actRef.get();
                        if (act == null || act.isFinishing() || act.isDestroyed()) return;
                        if (SoundCloudAppLock.isLocked()) {
                            try { act.moveTaskToBack(true); } catch (Throwable ignored) {}
                            return;
                        }
                        if (hasActiveNavigationOrSheet(act)) {
                            unregisterPredictiveDoubleBack(act);
                            try { act.onBackPressed(); } catch (Throwable ignored) {} finally {
                                if (!act.isFinishing() && !act.isDestroyed()) {
                                    syncPredictiveDoubleBack(act);
                                }
                            }
                            return;
                        }
                        if (!shouldConsumeBackExit(act)) {
                            unregisterPredictiveDoubleBack(act);
                            try { act.finish(); } catch (Throwable ignored) {}
                        }
                    };
                    activity.getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
                    BACK_CALLBACKS.put(activity, cb);
                } catch (Throwable ignored) {}
            } else if (!want && existing instanceof android.window.OnBackInvokedCallback) {
                BACK_CALLBACKS.remove(activity);
                try {
                    activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                            (android.window.OnBackInvokedCallback) existing);
                } catch (Throwable ignored) {}
            }
        }
    }

    private static void unregisterPredictiveDoubleBack(Activity activity) {
        if (Build.VERSION.SDK_INT < 33 || activity == null) return;
        Object cb;
        synchronized (BACK_CALLBACKS) { cb = BACK_CALLBACKS.remove(activity); }
        if (cb instanceof android.window.OnBackInvokedCallback) {
            try {
                activity.getOnBackInvokedDispatcher().unregisterOnBackInvokedCallback(
                        (android.window.OnBackInvokedCallback) cb);
            } catch (Throwable ignored) {}
        }
    }

    static void resetBackExitForTesting() {
        lastBackPressElapsedMs = 0L;
    }

    // ---- Settings Compose Entry & Launchers ----

    private static Unit kotlinUnit() {
        Unit u = cachedKotlinUnit;
        if (u != null) return u;
        try {
            for (Field f : Unit.class.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) && f.getType() == Unit.class) {
                    f.setAccessible(true);
                    u = (Unit) f.get(null);
                    if (u != null) {
                        cachedKotlinUnit = u;
                        return u;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Unit.INSTANCE;
    }

    private static final Function0<Unit> OPEN_SETTINGS_LAMBDA = () -> {
        openSettings();
        return kotlinUnit();
    };

    /** Injection point in SoundCloud SettingsScreenKt (Jetpack Compose). */
    public static void addSettingsEntry(Composer composer) {
        if (composer == null) return;
        try {
            Context ctx = SoundCloudSettings.getAppContext();
            int chevron = ctx == null ? 0
                    : ctx.getResources().getIdentifier("ic_actions_chevron_right", "drawable", ctx.getPackageName());
            ActionListItemKt.a(
                    "SoundCloud X0R",
                    OPEN_SETTINGS_LAMBDA,
                    null,
                    false,
                    false,
                    null,
                    chevron != 0 ? chevron : null,
                    null,
                    null,
                    null,
                    0f,
                    composer,
                    0,
                    ACTION_ITEM_DEFAULT_MASK
            );
        } catch (Throwable t) {
            SoundCloudLogger.error("Settings Compose row failed", t);
        }
    }

    public static void openSettings() {
        try {
            if (SoundCloudAppLock.isLocked()) return;
            Activity act = getCurrentActivity();
            if (act != null) {
                act.runOnUiThread(() -> {
                    if (SoundCloudAppLock.isLocked() || act.isFinishing() || act.isDestroyed()) return;
                    SoundCloudAppLock.ensureUnlocked(act, () -> {
                        if (SoundCloudAppLock.isLocked() || act.isFinishing() || act.isDestroyed()) return;
                        try {
                            new SoundCloudSettingsDialog(act).show();
                        } catch (Throwable t) {
                            launchSettingsActivity(act);
                        }
                    });
                });
                return;
            }
            Context ctx = SoundCloudSettings.getAppContext();
            if (ctx != null) launchSettingsActivity(ctx);
        } catch (Throwable t) {
            SoundCloudLogger.error("Failed to open Zaxor SoundCloud Settings", t);
        }
    }

    private static void launchSettingsActivity(Context ctx) {
        Intent intent = new Intent(ctx, SoundCloudSettingsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        ctx.startActivity(intent);
    }

    public static void openSleepTimer() {
        Activity act = getCurrentActivity();
        if (act == null) {
            SoundCloudLogger.warn("SleepTimer: no foreground Activity", null);
            return;
        }
        act.runOnUiThread(() -> {
            Activity live = getCurrentActivity();
            if (live != null) {
                try {
                    SleepTimerDialog.show(live);
                } catch (Throwable t) {
                    SoundCloudLogger.error("SleepTimerDialog failed", t);
                }
            }
        });
    }

    public static boolean shouldShowSleepTimerItem() {
        return SoundCloudSettings.isActive("sleep_timer");
    }

    // ---- Feature Gate Bridges for Smali Hooks ----

    public static boolean isFeatureActive(String featureId) {
        return SoundCloudSettings.isActive(featureId);
    }

    /** Replaces PlaylistImportBannerState with None/Hidden enum constant when Hide Import Banner is active. */
    public static Object filterImportBannerState(Object original) {
        if (original == null || !SoundCloudSettings.isActive("hide_import_banner")) {
            return original;
        }
        try {
            Class<?> cls = original.getClass();
            if (cls.isEnum()) {
                Object[] constants = cls.getEnumConstants();
                if (constants != null) {
                    for (Object c : constants) {
                        String n = ((Enum<?>) c).name();
                        if ("NONE".equalsIgnoreCase(n) || "HIDDEN".equalsIgnoreCase(n) || "DISABLED".equalsIgnoreCase(n)) {
                            return c;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return original;
    }

    public static boolean showPopupComments(boolean original) {
        if (SoundCloudSettings.isActive("hide_popup_comments")) {
            return false;
        }
        return original;
    }

    public static boolean shouldShareScreenshot() {
        return !SoundCloudSettings.isActive("disable_screenshot_share");
    }

    public static boolean allowScreenshotCallback(Object callback) {
        return !SoundCloudSettings.isActive("disable_screenshot_share");
    }

    /** Sets AMOLED #000000 on BottomTabBarRestyle unless Liquid Glass tab bar is active. */
    public static void applyAmoledBottomBar(View view) {
        if (view == null) return;
        if (!SoundCloudSettings.isActive("amoled_dark_theme")) return;
        if (SoundCloudSettings.isActive("liquid_glass_tab_bar")) return;
        view.setBackgroundColor(Color.BLACK);
    }

    public static long inboxPollSeconds(long originalSeconds) {
        if (!SoundCloudSettings.isActive("battery_optimization")) return originalSeconds;
        return Math.max(originalSeconds, SoundCloudSettings.getInboxPollSeconds());
    }

    public static boolean keepWifiAwake(boolean original) {
        if (!original) return false;
        return !SoundCloudSettings.isActive("battery_optimization");
    }

    public static String imageProviderPackage(String original) {
        if (!SoundCloudSettings.isActive("fix_notification_artwork")) return original;
        Context ctx = SoundCloudSettings.getAppContext();
        return ctx == null ? original : ctx.getPackageName();
    }

    // ---- Tracking URL Cleaner ----

    public static void interceptClipboard(ClipboardManager clipboard, ClipData clip) {
        if (clipboard == null) return;
        ClipData sanitized = clip;
        try {
            if (clip != null && clip.getItemCount() > 0 && SoundCloudSettings.isActive("clean_tracking_urls")) {
                ClipData.Item first = clip.getItemAt(0);
                CharSequence raw = first != null ? first.getText() : null;
                if (raw != null) {
                    String orig = raw.toString();
                    String cleaned = SoundCloudUrlCleaner.cleanText(orig);
                    if (!orig.equals(cleaned)) {
                        CharSequence label = clip.getDescription() != null ? clip.getDescription().getLabel() : "SoundCloud";
                        sanitized = ClipData.newPlainText(label, cleaned);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        clipboard.setPrimaryClip(sanitized);
    }

    public static Intent cleanShareIntent(Intent intent) {
        if (intent == null || !SoundCloudSettings.isActive("clean_tracking_urls")) return intent;
        try {
            CharSequence extra = intent.getCharSequenceExtra(Intent.EXTRA_TEXT);
            if (extra != null) {
                String orig = extra.toString();
                String cleaned = SoundCloudUrlCleaner.cleanText(orig);
                if (!orig.equals(cleaned)) {
                    intent.putExtra(Intent.EXTRA_TEXT, cleaned);
                }
            }
        } catch (Throwable ignored) {
        }
        return intent;
    }

    public static boolean shouldSuppressPlayServicesDialog() {
        return SoundCloudSettings.isActive("remove_play_services_dialog");
    }

    /** Hook for {@code PrivacyConsentControllerModule$Companion.a}: skips OneTrust initialization when enabled. */
    public static boolean shouldUseRealConsent(boolean stockNeedsConsent) {
        if (SoundCloudSettings.isActive("disable_consent_popup")) {
            return false;
        }
        return stockNeedsConsent;
    }

    /** Zero-scratch hook for {@code TitleBarInboxController.a}: forces MenuItem.setVisible(false) when active. */
    public static boolean filterInboxMenuVisible(boolean stockVisible) {
        if (SoundCloudSettings.isActive("hide_message_icon")) {
            return false;
        }
        return stockVisible;
    }

    /** Zero-scratch hook for Upload & ActivityFeed titlebar controllers. */
    public static boolean filterUploadAndBellMenuVisible(boolean stockVisible) {
        if (SoundCloudSettings.isActive("hide_upload_and_bell_icons")) {
            return false;
        }
        return stockVisible;
    }

    /** 1-for-1 MenuItem.setVisible(Z) replacement bridge covering all call sites without shifting branch targets. */
    public static android.view.MenuItem setUploadOrBellMenuVisible(android.view.MenuItem item, boolean stockVisible) {
        if (item == null) return null;
        return item.setVisible(filterUploadAndBellMenuVisible(stockVisible));
    }

    private static final Object NO_URN_MEMBER = new Object();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Object> SECTION_URN_MEMBER_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<Class<?>, Object> URN_CONTENT_METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** Filters noisy promotional/algorithmic SDUI carousels from SoundCloud Home results (fail-open, zero alloc when untouched). */
    public static java.util.List<?> filterHomeSections(java.util.List<?> list) {
        if (list == null || list.isEmpty() || !SoundCloudSettings.isActive("filter_home_sections")) {
            return list;
        }
        try {
            java.util.List<Object> kept = null;
            int n = list.size();
            for (int i = 0; i < n; i++) {
                Object section = list.get(i);
                if (shouldHideHomeSection(section)) {
                    if (kept == null) {
                        kept = new java.util.ArrayList<>(n - 1);
                        for (int j = 0; j < i; j++) {
                            kept.add(list.get(j));
                        }
                    }
                } else if (kept != null) {
                    kept.add(section);
                }
            }
            return kept != null ? kept : list;
        } catch (Throwable ignored) {
            return list;
        }
    }

    private static boolean shouldHideHomeSection(Object section) {
        if (section == null) return false;
        try {
            String content = extractSectionUrnContent(section);
            if (content == null) return false;
            return "soundcloud:sections:home-upsell".equals(content)
                    || "soundcloud:sections:home-buzzing".equals(content)
                    || "soundcloud:sections:home-hot-for-you".equals(content)
                    || "soundcloud:sections:home-trending-by-genre".equals(content)
                    || "soundcloud:sections:home-curated".equals(content)
                    || "soundcloud:sections:home-new-crew".equals(content)
                    || "soundcloud:sections:home-stations".equals(content)
                    || "soundcloud:sections:home-your-moods".equals(content)
                    || "soundcloud:sections:home-personalized-tracks".equals(content);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static String extractSectionUrnContent(Object section) {
        Class<?> cls = section.getClass();
        Object cached = SECTION_URN_MEMBER_CACHE.get(cls);
        if (cached == NO_URN_MEMBER) return null;
        if (cached instanceof java.lang.reflect.Method) {
            try {
                return extractUrnString(((java.lang.reflect.Method) cached).invoke(section));
            } catch (Throwable ignored) {
                return null;
            }
        }
        if (cached instanceof java.lang.reflect.Field) {
            try {
                String s = extractUrnString(((java.lang.reflect.Field) cached).get(section));
                return s != null && s.startsWith("soundcloud:sections:") ? s : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        try {
            java.lang.reflect.Method getUrn = cls.getMethod("getUrn");
            Object urn = getUrn.invoke(section);
            String s = extractUrnString(urn);
            if (s != null) {
                SECTION_URN_MEMBER_CACHE.put(cls, getUrn);
                return s;
            }
        } catch (Throwable ignored) {}
        try {
            for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Field f : c.getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                    String tn = f.getType().getName();
                    if (tn.endsWith(".Urn") || "java.lang.String".equals(tn)) {
                        f.setAccessible(true);
                        Object v = f.get(section);
                        String s = extractUrnString(v);
                        if (s != null && s.startsWith("soundcloud:sections:")) {
                            SECTION_URN_MEMBER_CACHE.put(cls, f);
                            return s;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        SECTION_URN_MEMBER_CACHE.putIfAbsent(cls, NO_URN_MEMBER);
        return null;
    }

    private static String extractUrnString(Object urn) {
        if (urn == null) return null;
        if (urn instanceof String) return (String) urn;
        Class<?> uCls = urn.getClass();
        Object cached = URN_CONTENT_METHOD_CACHE.get(uCls);
        if (cached instanceof java.lang.reflect.Method) {
            try {
                Object raw = ((java.lang.reflect.Method) cached).invoke(urn);
                if (raw instanceof String) return (String) raw;
            } catch (Throwable ignored) {}
        } else if (cached != NO_URN_MEMBER) {
            try {
                java.lang.reflect.Method getContent = uCls.getMethod("getContent");
                URN_CONTENT_METHOD_CACHE.put(uCls, getContent);
                Object raw = getContent.invoke(urn);
                if (raw instanceof String) return (String) raw;
            } catch (Throwable ignored) {
                URN_CONTENT_METHOD_CACHE.putIfAbsent(uCls, NO_URN_MEMBER);
            }
        }
        String ts = urn.toString();
        return ts != null && ts.startsWith("soundcloud:sections:") ? ts : null;
    }

    /** Zero-scratch hook for {@code DefaultCastButtonInstaller.a}: hides Cast MenuItem safely when active. */
    public static void maybeHideCastMenuItem(Object item) {
        if (item instanceof android.view.MenuItem && SoundCloudSettings.isActive("hide_cast_icon")) {
            try {
                ((android.view.MenuItem) item).setVisible(false);
            } catch (Throwable ignored) {}
        }
    }

    /** Zero-scratch hook for {@code DefaultCastButtonInstaller.b}: hides Cast MediaRouteButton safely when active. */
    public static void maybeHideCastView(android.view.View view) {
        if (view != null && SoundCloudSettings.isActive("hide_cast_icon")) {
            try {
                view.setVisibility(android.view.View.GONE);
            } catch (Throwable ignored) {}
        }
    }

    /** Hooked on MainActivity / ComponentActivity.onBackPressed()V for Double-Back Exit confirmation. */
    public static boolean shouldBlockFirstBackPress(Activity activity) {
        return shouldConsumeBackExit(activity);
    }

    /** Hooked on MainActivity / ancestor dispatchKeyEvent(KeyEvent)Z for long-press volume track skip. */
    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        return SoundCloudVolumeKeySkip.onDispatchKeyEvent(activity, event);
    }
}
