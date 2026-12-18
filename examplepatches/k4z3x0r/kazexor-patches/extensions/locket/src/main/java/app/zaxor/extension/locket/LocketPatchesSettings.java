/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchesSettings.java
// Java / Android API 26+ / Data-driven SharedPreferences-backed runtime toggle store

package app.zaxor.extension.locket;

import android.app.Activity;
import android.content.ContentProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.os.Bundle;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicIntegerArray;

/**
 * Persists runtime toggle states for Locket Patches in app-private {@link SharedPreferences},
 * driven entirely by the {@link LocketPatchFeature} registry.
 *
 * <p>Applied patches register themselves via {@link #markApplied(String)} during
 * {@code MainApplication.onCreate}, and live Dalvik hooks query {@link #isActive(String)}.
 */
@SuppressWarnings("unused")
public final class LocketPatchesSettings {

    private static final String PREFS_NAME = "locket_patches_prefs";
    static final String KEY_PAUSED = "lp_paused";
    static final String KEY_LOG_MODE = "lp_log_mode";
    static final String KEY_LANGUAGE = "lp_language";
    static final String KEY_CUSTOM_CAPTIONS_SPEC = "lp_custom_captions_spec";
    static final String KEY_VIEWFINDER_ICONS_VISIBLE = "lp_viewfinder_icons_visible";
    static final String KEY_FLOATING_HUB_PILL = "lp_floating_hub_pill";
    static final String KEY_TWO_FINGER_HUB_GESTURE = "lp_two_finger_hub_gesture";
    static final String KEY_LAST_CUSTOM_TIMER_SEC = "lp_last_custom_timer_sec";

    private static final EnumSet<LocketPatchFeature> APPLIED =
            EnumSet.noneOf(LocketPatchFeature.class);
    private static final Map<LocketPatchOption, String> PATCH_DEFAULTS =
            new EnumMap<>(LocketPatchOption.class);
    private static final AtomicIntegerArray HOOK_HIT_COUNTS =
            new AtomicIntegerArray(LocketPatchFeature.values().length);
    /** Tracks last logged state per feature ordinal (-1 = unseen, 0 = false, 1 = true) for detailed mode. */
    private static final AtomicIntegerArray LAST_HOOK_STATES =
            initLastHookStates(LocketPatchFeature.values().length);

    private static volatile Context appContext;
    private static volatile SharedPreferences cachedPrefs;
    private static volatile boolean pendingRestart;
    private static volatile boolean plainColdLauncherStart;
    private static volatile boolean launchIntentRecorded;
    private static volatile boolean crashRecorderInstalled;
    private static volatile LocketPatchesLogger.LogMode defaultLogMode = LocketPatchesLogger.LogMode.STANDARD;

    private static AtomicIntegerArray initLastHookStates(int size) {
        AtomicIntegerArray arr = new AtomicIntegerArray(size);
        for (int i = 0; i < size; i++) {
            arr.set(i, -1);
        }
        return arr;
    }

    private LocketPatchesSettings() {
    }

    public static void init(Context context) {
        if (context == null || isIsolatedProcess()) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        installColdStartCrashRecorder(appContext);
        try { LocketRemoteConfigStore.init(appContext); } catch (Throwable ignored) {}
        try { LocketPatchesLogger.init(appContext); } catch (Throwable ignored) {}
        try { LocketCustomFontManager.init(appContext); } catch (Throwable ignored) {}
        try { LocketScreenFlash.getCustomHex(appContext); } catch (Throwable ignored) {}
        try { LocketNowPlayingSync.init(appContext); } catch (Throwable ignored) {}
        try { LocketScheduleStore.rescheduleAllPending(appContext); } catch (Throwable ignored) {}
        try { LocketLifecycle.ensureRegistered(appContext); } catch (Throwable ignored) {}
    }

    /**
     * Installs a chained cold-start UncaughtExceptionHandler so early crashes on Android 17+ /
     * HyperOS (#208) are captured into AuroraCrashFlightRecorder and persisted as a PII-redacted
     * trace at {@code Android/data/<pkg>/files/locket-last-crash.txt}.
     */
    private static void installColdStartCrashRecorder(final Context ctx) {
        if (ctx == null || crashRecorderInstalled) {
            return;
        }
        crashRecorderInstalled = true;
        try {
            final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
                String tName = thread != null ? thread.getName() : "unknown";
                try {
                    app.zaxor.aurora.AuroraCrashFlightRecorder.recordFaultEvent(ctx, "Locket Aurora", tName, throwable);
                } catch (Throwable ignored) {}
                try {
                    java.io.StringWriter sw = new java.io.StringWriter();
                    java.io.PrintWriter pw = new java.io.PrintWriter(sw);
                    pw.println("Locket Aurora Cold-Start Crash Trace");
                    pw.println("Android API: " + android.os.Build.VERSION.SDK_INT);
                    pw.println("Thread: " + tName);
                    if (throwable != null) {
                        throwable.printStackTrace(pw);
                    }
                    pw.flush();
                    String redacted = app.zaxor.aurora.AuroraRedactor.redact(sw.toString());
                    java.io.File dir = ctx.getExternalFilesDir(null);
                    if (dir == null) dir = ctx.getFilesDir();
                    if (dir != null) {
                        java.io.File out = new java.io.File(dir, "locket-last-crash.txt");
                        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out, false)) {
                            fos.write(redacted.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                            fos.flush();
                        }
                    }
                } catch (Throwable ignored) {}
                if (previous != null) {
                    previous.uncaughtException(thread, throwable);
                }
            });
        } catch (Throwable ignored) {}
    }

    /**
     * Returns {@code true} when running inside an Android isolated/sandboxed process (such as a
     * Chromium WebView renderer) where {@code SharedPreferences} and app-private storage access
     * throw {@link IllegalStateException}. Safe under unmocked JVM unit tests.
     */
    static boolean isIsolatedProcess() {
        try {
            return android.os.Process.isIsolated();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Records whether {@code MainActivity.onCreate(Bundle)} started from a plain launcher cold
     * launch (no deep link, notification payload, widget extra, or saved instance state).
     */
    public static void recordLaunchIntent(Activity activity, Bundle savedInstanceState) {
        if (activity != null) {
            LocketLifecycle.registerHostMainActivity(activity);
        }
        if (launchIntentRecorded || activity == null) {
            return;
        }
        launchIntentRecorded = true;
        Intent intent = activity.getIntent();
        plainColdLauncherStart = isPlainColdLauncherIntent(intent, savedInstanceState);
        LocketPatchesLogger.debug("Init", "MainActivity cold launch plainLauncher=" + plainColdLauncherStart);
    }

    /** Pure classifier for plain launcher cold starts (used by Default Start Tab & unit tests). */
    public static boolean isPlainColdLauncherIntent(Intent intent, Bundle savedInstanceState) {
        if (savedInstanceState != null || intent == null) {
            return false;
        }
        if (!Intent.ACTION_MAIN.equals(intent.getAction()) || !intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            return false;
        }
        if (intent.getData() != null) {
            return false;
        }
        Bundle extras = intent.getExtras();
        if (extras != null && !extras.isEmpty()) {
            for (String key : extras.keySet()) {
                if (isLaunchPayloadExtraKey(key)) {
                    LocketPatchesLogger.debug("Init", "Cold launch extra treated as non-plain payload: " + key);
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Returns {@code true} when an intent extra key signals a push notification, widget tap,
     * shortcut, or deep-link payload rather than benign OEM launcher metadata.
     */
    static boolean isLaunchPayloadExtraKey(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        String lower = key.toLowerCase(java.util.Locale.US);
        return "from".equals(lower)
                || "link".equals(lower)
                || "url".equals(lower)
                || "uri".equals(lower)
                || "route".equals(lower)
                || "screen".equals(lower)
                || "type".equals(lower)
                || "target".equals(lower)
                || lower.startsWith("google.")
                || lower.startsWith("gcm.")
                || lower.startsWith("fcm")
                || lower.startsWith("firebase")
                || lower.startsWith("onesignal")
                || lower.startsWith("com.locket.")
                || lower.contains("notification")
                || lower.contains("widget")
                || lower.contains("moment")
                || lower.contains("conversation")
                || lower.contains("deep_link")
                || lower.contains("deeplink")
                || lower.contains("shortcut");
    }

    /** Returns {@code true} when this process started from a plain launcher cold launch. */
    public static boolean isPlainColdLauncherStart() {
        return plainColdLauncherStart;
    }

    /**
     * Initializes settings from an early {@link ContentProvider#onCreate()} (such as
     * {@code ReactNativeFirebaseCrashlyticsInitProvider}) that runs before
     * {@code MainApplication.onCreate()}.
     */
    public static void initFromProvider(ContentProvider provider) {
        if (provider == null) {
            return;
        }
        Context ctx = provider.getContext();
        if (ctx != null) {
            init(ctx);
        }
    }

    public static boolean isPendingRestart() {
        return pendingRestart;
    }

    public static void markPendingRestart() {
        pendingRestart = true;
    }

    public static void clearPendingRestart() {
        pendingRestart = false;
    }

    /** Called from {@code MainApplication.onCreate} by each applied Morphe patch. */
    /** Called from {@code MainApplication.onCreate} before {@link #init(Context)} to set the Morphe default log mode. */
    public static void setDefaultLogMode(String modeId) {
        defaultLogMode = LocketPatchesLogger.LogMode.fromId(modeId);
    }

    public static LocketPatchesLogger.LogMode getLogMode() {
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(KEY_LOG_MODE)) {
            return LocketPatchesLogger.LogMode.fromId(prefs.getString(KEY_LOG_MODE, defaultLogMode.id));
        }
        return defaultLogMode;
    }

    public static void setLogMode(Context context, LocketPatchesLogger.LogMode mode) {
        LocketPatchesLogger.LogMode target = mode != null ? mode : LocketPatchesLogger.LogMode.STANDARD;
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putString(KEY_LOG_MODE, target.id).apply();
        }
        LocketPatchesLogger.applyMode(target);
    }

    public static LocketI18n.Language getLanguage() {
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(KEY_LANGUAGE)) {
            return LocketI18n.Language.fromId(prefs.getString(KEY_LANGUAGE, LocketI18n.Language.AUTO.id));
        }
        return LocketI18n.Language.AUTO;
    }

    public static void setLanguage(Context context, LocketI18n.Language language) {
        LocketI18n.Language target = language != null ? language : LocketI18n.Language.AUTO;
        app.zaxor.aurora.AuroraI18n.syncActiveLanguageMode(target.id);
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putString(KEY_LANGUAGE, target.id).apply();
        }
        LocketPatchesLogger.info("Settings", "Language = " + target.id);
    }

    /** Returns user-created custom caption cards stored via {@link LocketCustomCaptionsDialog}. */
    public static String getCustomCaptionsSpec() {
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(KEY_CUSTOM_CAPTIONS_SPEC)) {
            String raw = prefs.getString(KEY_CUSTOM_CAPTIONS_SPEC, "");
            return raw == null ? "" : raw.trim();
        }
        return "";
    }

    public static void setCustomCaptionsSpec(Context context, String spec) {
        init(context);
        String clean = spec == null ? "" : spec.trim();
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putString(KEY_CUSTOM_CAPTIONS_SPEC, clean).apply();
        }
        LocketPatchesLogger.info("Settings", "Saved custom captions spec (len=" + clean.length() + ")");
    }

    public static void markApplied(String featureId) {
        LocketPatchFeature feature = LocketPatchFeature.fromId(featureId);
        if (feature == null) {
            LocketPatchesLogger.warn("Settings", "Unknown feature id in markApplied: " + featureId);
            return;
        }
        if (!feature.hasRuntimeControl()) return;
        synchronized (APPLIED) {
            APPLIED.add(feature);
        }
        LocketPatchesLogger.debug("Init", "Registered applied patch feature: " + feature.id);
    }

    public static boolean isApplied(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        synchronized (APPLIED) {
            return APPLIED.contains(feature);
        }
    }

    public static boolean isPaused() {
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.getBoolean(KEY_PAUSED, false);
    }

    public static void setPaused(Context context, boolean paused) {
        setBoolean(context, KEY_PAUSED, paused);
        LocketComposeThemeEngine.invalidateCache();
        LocketCustomFontManager.invalidateCache();
        LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        LocketComposeThemeEngine.refreshLiveHostUi(LocketPatchesEntry.getCurrentActivity());
        LocketPhotoProcessor.syncPreviewImplementationMode();
        LocketGridDrawable.refreshAll();
        if (paused) {
            LocketBridgeDispatcher.cancelTimerCountdown();
            LocketScreenFlash.restoreImmediate();
            LocketDualCamEngine.setArmed(false);
            LocketHalfFrameEngine.setArmed(false);
            LocketBurstPhotoboothEngine.setArmed(false);
            LocketVideoHelper.clearVideoRgbMatrix();
            LocketHorizonSensor.unregister();
            LocketPanicShield.dismissPanicShield(LocketPatchesEntry.getCurrentActivity());
        }
        LocketCameraProController.applyCurrentExposureBiasLive();
        LocketCameraHardwarePro.applyLiveOpticalConfig();
        LocketCameraGestures.refreshRegistration();
        LocketPanicShield.refreshRegistration();
        LocketAppLock.onSettingsChanged();
        LocketWidgetController.rescheduleNow(appContext);
        LocketCleanWidget.requestWidgetRefresh(appContext);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
    }

    /** Master live visibility toggle for all custom viewfinder overlay icons (grid, timer, etc.). */
    public static boolean isViewfinderIconsVisible() {
        SharedPreferences prefs = preferences();
        return prefs == null || prefs.getBoolean(KEY_VIEWFINDER_ICONS_VISIBLE, true);
    }

    public static void setViewfinderIconsVisible(Context context, boolean visible) {
        setBoolean(context, KEY_VIEWFINDER_ICONS_VISIBLE, visible);
        LocketGridDrawable.refreshAll();
    }

    /**
     * Live visibility preference for the floating "X0R" corner pill (#116):
     * defaults to {@code false} whenever the native in-Settings entry row is installed (keeping
     * screenshots clean), while automatically falling back to {@code true} only if native
     * Settings row injection was unavailable.
     */
    public static boolean isFloatingHubPillVisible() {
        boolean defaultVisible = defaultFloatingHubPillVisible(LocketPatchesEntry.isNativeSettingsEntryInstalled());
        SharedPreferences prefs = preferences();
        if (prefs == null || !prefs.contains(KEY_FLOATING_HUB_PILL)) {
            return defaultVisible;
        }
        return prefs.getBoolean(KEY_FLOATING_HUB_PILL, defaultVisible);
    }

    static boolean defaultFloatingHubPillVisible(boolean nativeSettingsEntryInstalled) {
        return !nativeSettingsEntryInstalled;
    }

    public static void setFloatingHubPillVisible(Context context, boolean visible) {
        setBoolean(context, KEY_FLOATING_HUB_PILL, visible);
        LocketPatchesEntry.refreshFloatingHubPill(context);
    }

    /**
     * Live toggle for the 2-finger hold gesture that opens Locket Aurora Settings (#153).
     * Defaults strictly to {@code false} (OFF) so pinching to zoom the camera never opens
     * Settings accidentally; users can opt in live from the CHUNG / MASTER section.
     */
    public static boolean isTwoFingerHubGestureEnabled() {
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.getBoolean(KEY_TWO_FINGER_HUB_GESTURE, false);
    }

    public static void setTwoFingerHubGestureEnabled(Context context, boolean enabled) {
        setBoolean(context, KEY_TWO_FINGER_HUB_GESTURE, enabled);
    }

    public static Context getAppContext() {
        return appContext;
    }

    /** Reads an auxiliary string preference stored alongside Locket Patches settings. */
    public static String getExtraString(String key, String defaultValue) {
        if (key == null || key.isEmpty()) {
            return defaultValue == null ? "" : defaultValue;
        }
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return defaultValue == null ? "" : defaultValue;
        }
        String val = prefs.getString(key, defaultValue);
        return val == null ? (defaultValue == null ? "" : defaultValue) : val;
    }

    /** Persists an auxiliary string preference safely into {@code locket_patches_prefs}. */
    public static void setExtraString(Context context, String key, String value) {
        if (key == null || key.isEmpty()) {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            String clean = value == null ? "" : value;
            prefs.edit().putString(key, clean).apply();
        }
    }

    private static volatile String oneShotShortcutTab = "";

    public static void setOneShotShortcutTab(String tab) {
        oneShotShortcutTab = tab == null ? "" : tab.trim();
    }

    public static String consumeOneShotShortcutTab() {
        String val = oneShotShortcutTab;
        oneShotShortcutTab = "";
        return val;
    }

    /** True when at least one patch that renders a viewfinder overlay button is applied. */
    public static boolean hasAnyViewfinderIconFeatureApplied() {
        return isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                || isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                || isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                || isApplied(LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST)
                || isApplied(LocketPatchFeature.LIVE_CAMERA_FILTERS)
                || isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                || isApplied(LocketPatchFeature.INTERACTIVE_ZOOM_PICKER)
                || isApplied(LocketPatchFeature.DUAL_CAMERA_PIP);
    }

    public static boolean isEnabled(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        if (!feature.isToggleable()) {
            return true;
        }
        SharedPreferences prefs = preferences();
        return prefs == null ? feature.defaultEnabled : prefs.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setEnabled(Context context, LocketPatchFeature feature, boolean enabled) {
        if (feature == null || !feature.isToggleable()) {
            return;
        }
        setBoolean(context, feature.prefKey, enabled);
        if (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY) {
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.WIDGET_CONTROL) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (feature == LocketPatchFeature.VOLUME_ZOOM_AND_TIMER) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            if (!enabled) {
                LocketBridgeDispatcher.cancelTimerCountdown();
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.MICROPHONE_AUDIO) {
            if (enabled) {
                LocketMicrophone.requestIfNeeded(LocketPatchesEntry.getCurrentActivity());
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.KEEP_SCREEN_AWAKE
                || feature == LocketPatchFeature.HIGH_REFRESH_RATE
                || feature == LocketPatchFeature.RECENTS_PRIVACY_SHIELD) {
            LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        } else if (feature == LocketPatchFeature.CLEAN_MINIMAL_WIDGET
                || feature == LocketPatchFeature.VIP_WIDGET_STUDIO
                || feature == LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP) {
            LocketCleanWidget.requestWidgetRefresh(appContext);
        } else if (feature == LocketPatchFeature.PRO_COLOR_TONE_STUDIO
                || feature == LocketPatchFeature.CUSTOM_LUT_3D_STUDIO) {
            LocketPhotoProcessor.syncPreviewImplementationMode();
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER) {
            LocketNowPlayingSync.pushEffectiveMusicToJs();
        } else if (feature == LocketPatchFeature.FIX_WEATHER_LOCATION_OVERLAYS
                || feature == LocketPatchFeature.STREAK_NUDGE_SILENCER
                || feature == LocketPatchFeature.COPY_TEXT) {
            markPendingRestart();
        } else if (feature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER) {
            if (LocketRemoteConfigStore.getOverrideCount() > 0) {
                markPendingRestart();
            }
        } else if (feature == LocketPatchFeature.MEMORIES_CALENDAR_FAVORITES) {
            LocketStreakGuard.scheduleNextDailyReminder(appContext);
        } else if (feature == LocketPatchFeature.CAMERA_GESTURES_REMOTE) {
            LocketCameraGestures.refreshRegistration();
        } else if (feature == LocketPatchFeature.CAMERA_BRIGHTNESS_BOOST) {
            LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.LIVE_CAMERA_FILTERS) {
            LocketPhotoProcessor.syncPreviewImplementationMode();
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.CAMERA_EXPOSURE_FOCUS) {
            LocketCameraProController.applyCurrentExposureBiasLive();
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.INTERACTIVE_ZOOM_PICKER
                || feature == LocketPatchFeature.VIRTUAL_HORIZON_HUD) {
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO) {
            LocketCameraHardwarePro.applyLiveOpticalConfig();
        } else if (feature == LocketPatchFeature.DUAL_CAMERA_PIP) {
            if (!enabled) {
                LocketDualCamEngine.setArmed(false);
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.HALF_FRAME_DIPTYCH) {
            if (!enabled) {
                LocketHalfFrameEngine.setArmed(false);
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.HIGH_CONTRAST_CAMERA_HUD) {
            LocketWaveVEngines.applyHighContrastCameraHud(LocketPatchesEntry.getCurrentActivity());
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.WIDGET_BATTERY_THROTTLE) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (feature == LocketPatchFeature.BURST_PHOTOBOOTH_LIVE) {
            if (!enabled) {
                LocketBurstPhotoboothEngine.setArmed(false);
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.PANIC_PRIVACY_SHIELD) {
            LocketPanicShield.refreshRegistration();
            if (!enabled) {
                LocketPanicShield.dismissPanicShield(LocketPatchesEntry.getCurrentActivity());
            }
        } else if (feature == LocketPatchFeature.QUICK_TILE_SHORTCUTS) {
            Context scCtx = appContext != null ? appContext : LocketPatchesEntry.getCurrentActivity();
            LocketPatchesEntry.refreshLauncherShortcuts(scCtx);
        } else if (feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
            LocketOverlayFallback.clearWeatherCache();
        } else if (feature == LocketPatchFeature.APP_CHAT_LOCK) {
            LocketAppLock.onSettingsChanged();
        } else if (feature == LocketPatchFeature.AMOLED_BACKDROP_THEME
                || feature == LocketPatchFeature.CUSTOM_GOLD_COLOR
                || feature == LocketPatchFeature.BACKGROUND_BLUR) {
            LocketComposeThemeEngine.invalidateCache();
            LocketBackdropTheme.refreshAttachedViews();
            LocketComposeThemeEngine.refreshLiveHostUi(null);
            if (feature == LocketPatchFeature.CUSTOM_GOLD_COLOR) {
                LocketCleanWidget.requestWidgetRefresh(appContext);
                LocketGridDrawable.refreshAll();
            }
        } else if (feature == LocketPatchFeature.CUSTOM_APP_FONT) {
            LocketCustomFontManager.invalidateCache();
            LocketComposeThemeEngine.refreshLiveHostUi(null);
        } else if (feature == LocketPatchFeature.SELFIE_SCREEN_FLASH) {
            if (!enabled) {
                LocketScreenFlash.restoreImmediate();
            }
            markPendingRestart();
        }
    }

    /** Effective runtime state for a feature (`false` when master Pause is enabled). */
    public static boolean isActive(LocketPatchFeature feature) {
        if (feature == null) {
            return false;
        }
        boolean active = !isPaused() && isEnabled(feature);
        if (LocketPatchesLogger.isDetailed()) {
            int ord = feature.ordinal();
            int hits = HOOK_HIT_COUNTS.incrementAndGet(ord);
            int stateInt = active ? 1 : 0;
            int prev = LAST_HOOK_STATES.getAndSet(ord, stateInt);
            if (prev == -1) {
                LocketPatchesLogger.debug("Hook", "First live check: " + feature.id + " -> " + active);
            } else if (prev != stateInt) {
                LocketPatchesLogger.debug("Hook", "Live state changed: " + feature.id + " -> " + active + " (hits=" + hits + ")");
            }
        }
        return active;
    }

    /** Formats per-feature live hook invocation counts collected during {@link LocketPatchesLogger.LogMode#DETAILED}. */
    static String buildHookStatsSummary() {
        LocketPatchFeature[] all = LocketPatchFeature.values();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < all.length; i++) {
            int hits = HOOK_HIT_COUNTS.get(i);
            if (hits > 0) {
                sb.append("- ").append(all[i].id).append(": ").append(hits).append(" checks\n");
            }
        }
        return sb.toString().trim();
    }

    /** Called from {@code MainApplication.onCreate} by patches to record Morphe patch-time option defaults. */
    public static void applyPatchDefault(String idEqValue) {
        if (idEqValue == null) {
            return;
        }
        int sep = idEqValue.indexOf('=');
        if (sep <= 0 || sep >= idEqValue.length() - 1) {
            LocketPatchesLogger.warn("Settings", "Malformed applyPatchDefault entry: " + idEqValue);
            return;
        }
        String id = idEqValue.substring(0, sep);
        String rawValue = idEqValue.substring(sep + 1);
        LocketPatchOption option = LocketPatchOption.fromId(id);
        if (option == null) {
            LocketPatchesLogger.warn("Settings", "Unknown option id in applyPatchDefault: " + id);
            return;
        }
        synchronized (PATCH_DEFAULTS) {
            PATCH_DEFAULTS.put(option, rawValue);
        }
        LocketPatchesLogger.debug("Init", "Registered patch default: " + option.id + "=" + rawValue);
    }

    private static String effectiveDefault(LocketPatchOption option) {
        synchronized (PATCH_DEFAULTS) {
            String patchDefault = PATCH_DEFAULTS.get(option);
            if (patchDefault != null && !patchDefault.isEmpty()) {
                return patchDefault;
            }
        }
        return option.defaultValue;
    }

    public static int getOptionInt(LocketPatchOption option) {
        if (option == null) {
            return 0;
        }
        int fallback = parseIntOrDefault(effectiveDefault(option), option.minValue);
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(option.prefKey)) {
            try {
                return option.clampInt(prefs.getInt(option.prefKey, fallback));
            } catch (ClassCastException ignored) {
                // Migrate legacy String-stored options (e.g. CAMERA_SELF_TIMER_SEC upgraded from PRESET_CHOICE).
                String legacy = prefs.getString(option.prefKey, null);
                return option.clampInt(parseIntOrDefault(legacy, fallback));
            }
        }
        return option.clampInt(fallback);
    }

    public static boolean getOptionBoolean(LocketPatchOption option) {
        if (option == null) {
            return false;
        }
        boolean fallback = "true".equalsIgnoreCase(effectiveDefault(option));
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(option.prefKey)) {
            return prefs.getBoolean(option.prefKey, fallback);
        }
        return fallback;
    }

    public static String getOptionString(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        String fallback = effectiveDefault(option);
        SharedPreferences prefs = preferences();
        String raw = (prefs != null && prefs.contains(option.prefKey))
                ? prefs.getString(option.prefKey, fallback)
                : fallback;
        if (raw == null || raw.trim().isEmpty()) {
            return fallback;
        }
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                return LocketEmojiParser.toDisplayString(raw);
            } catch (IllegalArgumentException ignored) {
                return fallback;
            }
        }
        if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                return LocketZoomStopsParser.toEditableString(raw);
            } catch (IllegalArgumentException ignored) {
                return fallback;
            }
        }
        return raw;
    }

    public static String formatOptionValue(LocketPatchOption option) {
        if (option == null) {
            return "";
        }
        if (option.isNumeric()) {
            int val = getOptionInt(option);
            if (option == LocketPatchOption.WIDGET_REFRESH_MINUTES && val == 0) {
                return LocketI18n.tr("Thủ công", "Manual");
            }
            if (option == LocketPatchOption.HQ_VIDEO_BITRATE_KBPS && val == 0) {
                return LocketI18n.tr("Tự động", "Auto");
            }
            if (option == LocketPatchOption.HQ_MAX_RECORDING_SEC && LocketLifecycle.isNative223Host()) {
                int nativeCap = option.effectiveMaxValue(true);
                if (val > nativeCap) {
                    return nativeCap + " " + LocketI18n.unitLabel(option.unit)
                            + LocketI18n.tr(" (tối đa 2.2.3+)", " (2.2.3+ cap)");
                }
            }
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
                return val <= 0 ? LocketI18n.tr("Tắt", "Off") : (val + " " + LocketI18n.tr("giây", "s"));
            }
            if (option == LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) {
                return LocketCameraProController.formatEvLabel(val);
            }
            if (option == LocketPatchOption.SPOOF_WEATHER_TEMP_C) {
                return val + " °C";
            }
            if (option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC) {
                if (val <= 0) {
                    return LocketI18n.tr("Ngay lập tức", "Immediately");
                }
                if (val >= 60 && (val % 60) == 0) {
                    return (val / 60) + " " + LocketI18n.tr("phút", "min");
                }
                return val + " " + LocketI18n.tr("giây", "s");
            }
            if (option.unit.isEmpty()) {
                return Integer.toString(val);
            }
            if ("%".equals(option.unit) || "p".equals(option.unit) || "×".equals(option.unit)) {
                return val + option.unit;
            }
            return val + " " + LocketI18n.unitLabel(option.unit);
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            return getOptionBoolean(option)
                    ? LocketI18n.tr("BẬT", "ON")
                    : LocketI18n.tr("TẮT", "OFF");
        }
        if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            String raw = getOptionString(option);
            for (LocketPatchOption.Preset p : option.presets) {
                if (raw.equals(p.value)) {
                    return LocketI18n.presetLabel(option, p);
                }
            }
            return option.presetLabelFor(raw);
        }
        if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                return LocketZoomStopsParser.toDisplayString(getOptionString(option));
            } catch (IllegalArgumentException ignored) {
                return LocketZoomStopsParser.toDisplayString(option.defaultValue);
            }
        }
        return getOptionString(option);
    }

    public static void setOptionInt(Context context, LocketPatchOption option, int value) {
        if (option == null || !option.isNumeric()) {
            return;
        }
        int clamped = option.clampInt(value);
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            SharedPreferences.Editor editor = prefs.edit().putInt(option.prefKey, clamped);
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC
                    && clamped > 0 && clamped != 3 && clamped != 5 && clamped != 10) {
                editor.putInt(KEY_LAST_CUSTOM_TIMER_SEC, clamped);
            }
            editor.apply();
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + clamped);
        notifyLiveOptionChanged(option);
    }

    /** Returns the last user-chosen custom non-preset timer duration (1–60 s), or {@code 0} if none. */
    public static int getLastCustomTimerSec() {
        SharedPreferences prefs = preferences();
        if (prefs == null || !prefs.contains(KEY_LAST_CUSTOM_TIMER_SEC)) {
            return 0;
        }
        try {
            int val = prefs.getInt(KEY_LAST_CUSTOM_TIMER_SEC, 0);
            if (val <= 0 || val > 60 || val == 3 || val == 5 || val == 10) {
                return 0;
            }
            return val;
        } catch (ClassCastException ignored) {
            return 0;
        }
    }

    public static void setOptionBoolean(Context context, LocketPatchOption option, boolean value) {
        if (option == null || option.type != LocketPatchOption.Type.BOOL) {
            return;
        }
        setBoolean(context, option.prefKey, value);
        notifyLiveOptionChanged(option);
    }

    public static void setOptionString(Context context, LocketPatchOption option, String value) {
        if (option == null) {
            return;
        }
        String normalized;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            normalized = LocketEmojiParser.toDisplayString(value);
        } else if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            normalized = resolvePresetValue(option, value);
        } else if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            normalized = LocketZoomStopsParser.toEditableString(value);
        } else {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putString(option.prefKey, normalized).apply();
        }
        LocketPatchesLogger.info("Settings", "Option " + option.id + " = " + normalized);
        notifyLiveOptionChanged(option);
    }

    private static String resolvePresetValue(LocketPatchOption option, String candidate) {
        if (candidate != null) {
            for (LocketPatchOption.Preset p : option.presets) {
                if (candidate.equals(p.value)) {
                    return p.value;
                }
            }
            if (option == LocketPatchOption.GOLD_ACCENT_COLOR
                    || option == LocketPatchOption.BACKDROP_THEME_PRESET) {
                String validHex = LocketAccentColorEngine.normalizeValidHexOrNull(candidate);
                if (validHex != null) {
                    return validHex;
                }
            }
        }
        return option.defaultValue;
    }

    private static void notifyLiveOptionChanged(LocketPatchOption option) {
        if (option == null || !option.isLive()) {
            return;
        }
        if (option.feature == LocketPatchFeature.CAMERA_GRID_OVERLAY) {
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.WIDGET_REFRESH_MINUTES) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.TIMER_QUICK_TOGGLE
                || option == LocketPatchOption.CAMERA_FILTER_PRESET
                || option == LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT
                || option == LocketPatchOption.FILTER_QUICK_TOGGLE
                || option == LocketPatchOption.EXPOSURE_QUICK_TOGGLE
                || option == LocketPatchOption.FRONT_CAMERA_FILTER_PRESET) {
            if (option == LocketPatchOption.CAMERA_FILTER_PRESET
                    || option == LocketPatchOption.CAMERA_FILTER_INTENSITY_PCT
                    || option == LocketPatchOption.FRONT_CAMERA_FILTER_PRESET) {
                LocketPhotoProcessor.syncPreviewImplementationMode();
            }
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) {
            LocketCameraProController.applyCurrentExposureBiasLive();
            LocketGridDrawable.refreshAll();
        } else if (option.feature == LocketPatchFeature.INTERACTIVE_ZOOM_PICKER
                || option.feature == LocketPatchFeature.VIRTUAL_HORIZON_HUD
                || option.feature == LocketPatchFeature.DUAL_CAMERA_PIP) {
            LocketGridDrawable.refreshAll();
        } else if (option.feature == LocketPatchFeature.NIGHT_BOOST_OPTICAL_PRO) {
            LocketCameraHardwarePro.applyLiveOpticalConfig();
        } else if (option.feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
            LocketOverlayFallback.clearWeatherCache();
        } else if (option == LocketPatchOption.DISPLAY_REFRESH_MODE) {
            LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        } else if (option.feature == LocketPatchFeature.CLEAN_MINIMAL_WIDGET
                || option.feature == LocketPatchFeature.VIP_WIDGET_STUDIO
                || option.feature == LocketPatchFeature.WIDGET_PRO_ENCRYPTED_BACKUP) {
            LocketCleanWidget.requestWidgetRefresh(appContext);
        } else if (option.feature == LocketPatchFeature.PRO_COLOR_TONE_STUDIO
                || option.feature == LocketPatchFeature.CUSTOM_LUT_3D_STUDIO) {
            LocketPhotoProcessor.syncPreviewImplementationMode();
            LocketGridDrawable.refreshAll();
        } else if (option.feature == LocketPatchFeature.MUSIC_CAPTION_SPOOFER) {
            LocketNowPlayingSync.pushEffectiveMusicToJs();
        } else if (option == LocketPatchOption.GOLD_ACCENT_COLOR) {
            LocketComposeThemeEngine.invalidateCache();
            LocketComposeThemeEngine.refreshLiveHostUi(null);
            LocketCleanWidget.requestWidgetRefresh(appContext);
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.BACKDROP_THEME_PRESET
                || option == LocketPatchOption.BACKDROP_SURFACE_STYLE) {
            LocketComposeThemeEngine.invalidateCache();
            LocketBackdropTheme.refreshAttachedViews();
            LocketComposeThemeEngine.refreshLiveHostUi(null);
        } else if (option == LocketPatchOption.CUSTOM_FONT_PRESET
                || option == LocketPatchOption.CUSTOM_FONT_WEIGHT_BOLD
                || option == LocketPatchOption.CUSTOM_FONT_SCALE_PCT) {
            LocketCustomFontManager.invalidateCache();
            LocketComposeThemeEngine.refreshLiveHostUi(null);
        } else if (option == LocketPatchOption.STREAK_GUARD_ENABLED
                || option == LocketPatchOption.STREAK_GUARD_HOUR) {
            LocketStreakGuard.scheduleNextDailyReminder(appContext);
        } else if (option.feature == LocketPatchFeature.CAMERA_GESTURES_REMOTE) {
            LocketCameraGestures.refreshRegistration();
        } else if (option.feature == LocketPatchFeature.PANIC_PRIVACY_SHIELD) {
            LocketPanicShield.refreshRegistration();
        } else if (option == LocketPatchOption.APP_LOCK_SCOPE || option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC) {
            LocketAppLock.onSettingsChanged();
        } else if (option == LocketPatchOption.SELFIE_FLASH_PEAK_BRIGHTNESS) {
            if (!getOptionBoolean(option)) {
                LocketScreenFlash.restoreImmediate();
            }
        }
    }

    /** Live predicate for {@code PhotoOutputOptions.getQuality()} in Faster Photo Fallback. */
    public static boolean isCameraFallbackJpegQualityOverridden() {
        return isApplied(LocketPatchFeature.FASTER_PHOTO_FALLBACK)
                && isActive(LocketPatchFeature.FASTER_PHOTO_FALLBACK);
    }

    /** Live camera JPEG quality (0.60..1.00) returned to {@code PhotoOutputOptions.getQuality()}. */
    public static double getCameraFallbackJpegQuality() {
        int pct = getOptionInt(LocketPatchOption.CAMERA_JPEG_QUALITY_PCT);
        return Math.max(60, Math.min(100, pct)) / 100.0d;
    }

    /** Returns {@code true} when the user has overridden [option] away from its effective default. */
    public static boolean isOptionModified(LocketPatchOption option) {
        if (option == null) {
            return false;
        }
        SharedPreferences prefs = preferences();
        if (prefs == null || !prefs.contains(option.prefKey)) {
            return false;
        }
        if (option.isNumeric()) {
            int effectiveMax = option.effectiveMaxValue(LocketLifecycle.isNative223Host());
            int defVal = Math.min(option.clampInt(parseIntOrDefault(effectiveDefault(option), option.minValue)), effectiveMax);
            int curVal = Math.min(getOptionInt(option), effectiveMax);
            return curVal != defVal;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            boolean defVal = "true".equalsIgnoreCase(effectiveDefault(option));
            return getOptionBoolean(option) != defVal;
        }
        String defRaw = effectiveDefault(option);
        String defDisplay = defRaw;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                defDisplay = LocketEmojiParser.toDisplayString(defRaw);
            } catch (IllegalArgumentException ignored) {
                defDisplay = defRaw;
            }
        } else if (option.type == LocketPatchOption.Type.ZOOM_STOPS_TEXT) {
            try {
                defDisplay = LocketZoomStopsParser.toEditableString(defRaw);
            } catch (IllegalArgumentException ignored) {
                defDisplay = defRaw;
            }
        }
        return !getOptionString(option).equals(defDisplay);
    }

    /** Restores a single option back to its Morphe patch default (or built-in registry default). */
    public static void resetOptionToDefault(Context context, LocketPatchOption option) {
        if (option == null) {
            return;
        }
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && (prefs.contains(option.prefKey)
                || (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC && prefs.contains(KEY_LAST_CUSTOM_TIMER_SEC)))) {
            SharedPreferences.Editor editor = prefs.edit().remove(option.prefKey);
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
                editor.remove(KEY_LAST_CUSTOM_TIMER_SEC);
            }
            editor.apply();
        }
        LocketPatchesLogger.info("Settings", "Reset option " + option.id + " to default");
        notifyLiveOptionChanged(option);
    }

    /** Formats a compact one-line summary of all sub-options belonging to [feature]. */
    public static String formatFeatureOptionsSummary(LocketPatchFeature feature) {
        List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
        if (options.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(64);
        for (int i = 0; i < options.size(); i++) {
            LocketPatchOption opt = options.get(i);
            if (i > 0) {
                sb.append(" · ");
            }
            sb.append(formatCompactOptionToken(opt));
        }
        return sb.toString();
    }

    private static String formatCompactOptionToken(LocketPatchOption option) {
        switch (option) {
            case CAPTIONS_UNCAP_HISTORY:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Lịch sử đầy đủ", "Full History")
                        : LocketI18n.tr("Giới hạn 4 dòng", "Capped History");
            case QUICK_REACTIONS_PIN_ORDER:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Ghim thứ tự", "Pinned")
                        : LocketI18n.tr("Tự sắp xếp", "Smart sort");
            case CATCH_UP_ALWAYS_OPEN:
                return LocketI18n.tr("Luôn mở: ", "Always open: ")
                        + (getOptionBoolean(option) ? LocketI18n.tr("BẬT", "ON") : LocketI18n.tr("TẮT", "OFF"));
            case UNSEND_SKIP_CONFIRMATION:
                return LocketI18n.tr("Bỏ hỏi lại: ", "Skip prompts: ")
                        + (getOptionBoolean(option) ? LocketI18n.tr("BẬT", "ON") : LocketI18n.tr("TẮT", "OFF"));
            case GRID_STYLE: {
                String style = getOptionString(option);
                if (LocketGridDrawable.STYLE_GRID4.equals(style)) {
                    return "4×4";
                }
                if (LocketGridDrawable.STYLE_GOLDEN.equals(style)) {
                    return LocketI18n.tr("Tỷ lệ vàng", "Golden");
                }
                if (LocketGridDrawable.STYLE_CROSSHAIR.equals(style)) {
                    return LocketI18n.tr("Chữ thập", "Crosshair");
                }
                return "3×3";
            }
            case GRID_QUICK_TOGGLE:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Nút lưới BẬT", "Quick btn ON")
                        : LocketI18n.tr("Nút lưới TẮT", "Quick btn OFF");
            case ZOOM_TAP_STOPS_LIST:
                return formatOptionValue(option);
            case TIMESTAMPS_24_HOUR:
                return getOptionBoolean(option) ? "24h" : "12h";
            case TIMESTAMPS_ALWAYS_IN_CHAT:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Mọi bong bóng chat", "All chat bubbles")
                        : LocketI18n.tr("Gộp theo nhóm", "Grouped chat");
            case WIDGET_REFRESH_MINUTES: {
                int min = getOptionInt(option);
                return min == 0
                        ? LocketI18n.tr("Chỉ thủ công", "Manual only")
                        : LocketI18n.tr("Mỗi " + min + " phút", "Every " + min + " min");
            }
            case VOLUME_KEY_ACTION: {
                String mode = getOptionString(option);
                if ("zoom_smooth".equals(mode)) {
                    return LocketI18n.tr("Âm lượng: Zoom mượt ±0.5×", "Vol: Smooth ±0.5×");
                }
                if ("shutter".equals(mode)) {
                    return LocketI18n.tr("Âm lượng: Chụp gốc", "Vol: Stock shutter");
                }
                if ("system".equals(mode)) {
                    return LocketI18n.tr("Âm lượng: Hệ thống", "Vol: System");
                }
                return LocketI18n.tr("Âm lượng: Zoom mức", "Vol: Zoom stops");
            }
            case CAMERA_SELF_TIMER_SEC: {
                int sec = getOptionInt(option);
                return sec <= 0
                        ? LocketI18n.tr("Hẹn giờ TẮT", "Timer OFF")
                        : LocketI18n.tr("Hẹn giờ " + sec + "s", "Timer " + sec + "s");
            }
            case TIMER_QUICK_TOGGLE:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Nút hẹn giờ BẬT", "Timer btn ON")
                        : LocketI18n.tr("Nút hẹn giờ TẮT", "Timer btn OFF");
            case SILENCE_DAILY_STREAK_REMINDERS:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Đã tắt nhắc chuỗi", "Reminders muted")
                        : LocketI18n.tr("Bật nhắc chuỗi", "Reminders on");
            case SILENCE_ROLLCALL_PROMPTS:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Đã tắt Rollcall", "Rollcall prompts muted")
                        : LocketI18n.tr("Bật Rollcall", "Prompts on");
            case HIDE_STREAK_COUNTERS_UI:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Đã ẩn bộ đếm", "Counters hidden")
                        : LocketI18n.tr("Hiện bộ đếm", "Counters visible");
            case WIDGET_STEALTH_OPEN:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Mở ẩn BẬT", "Stealth open ON")
                        : LocketI18n.tr("Mở ẩn TẮT", "Stealth open OFF");
            case CAMERA_FILTER_PRESET:
                return LocketPhotoProcessor.filterDisplayName(
                        getOptionString(option), LocketI18n.isVietnamese());
            case FILTER_QUICK_TOGGLE:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Nút lọc BẬT", "Filter btn ON")
                        : LocketI18n.tr("Nút lọc TẮT", "Filter btn OFF");
            case DATE_STAMP_STYLE:
                return formatOptionValue(option);
            case NO_CROP_FIT_STYLE:
                return formatOptionValue(option);
            case APP_LOCK_SCOPE: {
                String scope = getOptionString(option);
                if (LocketAppLock.SCOPE_APP.equals(scope)) {
                    return LocketI18n.tr("Chỉ ứng dụng", "App only");
                }
                if (LocketAppLock.SCOPE_CHAT.equals(scope)) {
                    return LocketI18n.tr("Chỉ Chat", "Chat only");
                }
                return LocketI18n.tr("Ứng dụng & Chat", "App & Chat");
            }
            case APP_LOCK_TIMEOUT_SEC:
                return LocketI18n.tr("Khóa lại: ", "Timeout: ") + formatOptionValue(option);
            case DEFAULT_START_TAB_TARGET: {
                String tab = getOptionString(option);
                if ("history".equals(tab)) {
                    return LocketI18n.tr("Lịch sử", "History");
                }
                if ("chat".equals(tab)) {
                    return "Chat";
                }
                return "Camera";
            }
            case SELFIE_FLASH_TONE: {
                String tone = getOptionString(option);
                if (LocketScreenFlash.TONE_CUSTOM.equals(tone)) {
                    return LocketScreenFlash.getCustomHex();
                }
                return LocketScreenFlash.getToneDisplayName(tone, LocketI18n.isVietnamese());
            }
            case SELFIE_FLASH_PEAK_BRIGHTNESS:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Độ sáng 100%", "100% brightness")
                        : LocketI18n.tr("Độ sáng gốc", "Stock brightness");
            case TORCH_AUTO_OFF_AFTER_CAPTURE:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Tắt sau khi chụp", "Auto-off ON")
                        : LocketI18n.tr("Giữ đèn", "Keep latched");
            case SWAP_FLASH_TO_GALLERY:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Nút Flash → Thư viện", "Flash → Gallery")
                        : LocketI18n.tr("Giữ nút Flash gốc", "Stock Flash button");
            case GALLERY_UPLOAD_AUTO_SHUTTER:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Tự mở màn xem trước", "Auto-preview ON")
                        : LocketI18n.tr("Bấm chụp thủ công", "Manual shutter");
            case FRIEND_MUTE_ALLOW_DMS:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Giữ tin nhắn 1-1", "Keep 1-on-1 DMs")
                        : LocketI18n.tr("Tắt toàn bộ", "Mute all");
            case VIDEO_START_MUTED:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Mặc định tắt tiếng", "Start muted")
                        : LocketI18n.tr("Có tiếng sẵn", "Sound on");
            case CAMERA_JPEG_QUALITY_PCT:
                return "JPEG " + formatOptionValue(option);
            case AUTO_SAVE_SENT_SCOPE:
                return formatOptionValue(option);
            case HQ_VIDEO_BITRATE_KBPS: {
                int kbps = getOptionInt(option);
                return kbps <= 0
                        ? LocketI18n.tr("Bitrate: Tự động", "Bitrate: Auto")
                        : (kbps + " kbps");
            }
            case CAMERA_FILTER_INTENSITY_PCT:
                return LocketI18n.tr("Độ mạnh ", "Strength ") + getOptionInt(option) + "%";
            case CAMERA_FILM_EFFECT: {
                String eff = getOptionString(option);
                if (LocketPhotoProcessor.FILM_EFFECT_VIGNETTE.equals(eff)) {
                    return LocketI18n.tr("Viền tối Vignette", "Vignette");
                }
                if (LocketPhotoProcessor.FILM_EFFECT_GRAIN.equals(eff)) {
                    return LocketI18n.tr("Nhiễu hạt 35mm", "35mm Grain");
                }
                if (LocketPhotoProcessor.FILM_EFFECT_ANALOG.equals(eff)) {
                    return LocketI18n.tr("Analog đầy đủ", "Full Analog");
                }
                return LocketI18n.tr("Hạt phim TẮT", "Film FX OFF");
            }
            case DATE_STAMP_POSITION:
            case DATE_STAMP_COLOR:
            case NOTIF_PRIVACY_MODE:
            case NOTIF_PRIVACY_TEXT:
            case DISPLAY_REFRESH_MODE:
                return formatOptionValue(option);
            case WIDGET_HIDE_CAPTIONS:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Ẩn chú thích", "No captions")
                        : LocketI18n.tr("Hiện chú thích", "Show captions");
            case WIDGET_HIDE_SENDER_AVATAR:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Ẩn ảnh đại diện", "No avatar")
                        : LocketI18n.tr("Hiện ảnh đại diện", "Show avatar");
            case WIDGET_HIDE_BADGES:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Ẩn huy hiệu", "No badges")
                        : LocketI18n.tr("Hiện huy hiệu", "Show badges");
            case WIDGET_HIDE_FRAME:
                return getOptionBoolean(option)
                        ? LocketI18n.tr("Ẩn khung viền", "No frame")
                        : LocketI18n.tr("Hiện khung viền", "Show frame");
            default:
                return formatOptionValue(option);
        }
    }

    private static int parseIntOrDefault(String raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    /** Called directly by live Dalvik hooks (`invoke-static {v0}, ...->isActive(Ljava/lang/String;)Z`). */
    public static boolean isActive(String featureId) {
        return isActive(LocketPatchFeature.fromId(featureId));
    }

    public static int getAppliedPatchCount() {
        Set<String> groups = new HashSet<>();
        synchronized (APPLIED) {
            for (LocketPatchFeature f : APPLIED) {
                groups.add(f.patchGroup);
            }
        }
        return 1 + groups.size(); // Settings menu + distinct applied patches
    }

    public static String getLocketVersion(Context context) {
        if (context == null) {
            return "unknown";
        }
        try {
            PackageInfo info = context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            return info != null && info.versionName != null ? info.versionName : "unknown";
        } catch (Exception ignored) {
            return "unknown";
        }
    }

    public static String buildDebugSummary(Context context) {
        boolean paused = isPaused();
        StringBuilder sb = new StringBuilder();
        sb.append("Locket Patches v").append(BuildConfig.BUNDLE_VERSION).append('\n');
        sb.append("Locket version: ").append(getLocketVersion(context)).append('\n');
        sb.append("Android: ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Paused: ").append(paused).append('\n');
        sb.append("Viewfinder icons: ").append(isViewfinderIconsVisible() ? "visible" : "hidden").append('\n');
        sb.append("Log mode: ").append(getLogMode().id).append('\n');
        int rcCount = LocketRemoteConfigStore.getOverrideCount();
        if (rcCount > 0) {
            sb.append("RC overrides: ").append(rcCount).append('\n');
        }
        sb.append("Applied patches (").append(getAppliedPatchCount()).append("):\n");
        sb.append("- Settings menu: ON\n");
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (!isApplied(feature)) {
                continue;
            }
            boolean enabled = isEnabled(feature);
            sb.append("- ").append(feature.title).append(": ").append(enabled ? "ON" : "OFF");
            if (paused && feature.isToggleable() && enabled) {
                sb.append(" (paused)");
            }
            sb.append('\n');
            List<LocketPatchOption> options = LocketPatchOption.forFeature(feature);
            for (LocketPatchOption opt : options) {
                sb.append("  * ").append(opt.title).append(": ").append(formatOptionValue(opt)).append('\n');
            }
        }
        return sb.toString().trim();
    }

    public static void resetToDefaults(Context context) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            boolean hasLock = prefs.contains(LocketPatchFeature.APP_CHAT_LOCK.prefKey);
            boolean keepLock = prefs.getBoolean(LocketPatchFeature.APP_CHAT_LOCK.prefKey, false);
            boolean hasPanic = prefs.contains(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey);
            boolean keepPanic = prefs.getBoolean(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey, false);
            Map<String, Object> preservedSecurityOptions = new java.util.LinkedHashMap<>();
            Map<String, ?> currentAll = prefs.getAll();
            for (LocketPatchOption opt : LocketPatchOption.values()) {
                if (LocketBackupManager.isSecurityExcludedOption(opt)
                        && currentAll != null && currentAll.containsKey(opt.prefKey)) {
                    Object existingOpt = currentAll.get(opt.prefKey);
                    if (existingOpt != null) {
                        preservedSecurityOptions.put(opt.prefKey, existingOpt);
                    }
                }
            }
            SharedPreferences.Editor ed = prefs.edit().clear();
            if (hasLock) {
                ed.putBoolean(LocketPatchFeature.APP_CHAT_LOCK.prefKey, keepLock);
            }
            if (hasPanic) {
                ed.putBoolean(LocketPatchFeature.PANIC_PRIVACY_SHIELD.prefKey, keepPanic);
            }
            for (Map.Entry<String, Object> entry : preservedSecurityOptions.entrySet()) {
                Object val = entry.getValue();
                if (val instanceof Boolean) {
                    ed.putBoolean(entry.getKey(), (Boolean) val);
                } else if (val instanceof Integer) {
                    ed.putInt(entry.getKey(), (Integer) val);
                } else if (val instanceof String) {
                    ed.putString(entry.getKey(), (String) val);
                }
            }
            if (!ed.commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to persist reset to defaults");
            }
        }
        LocketPatchesLogger.applyMode(getLogMode());
        LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        LocketPhotoProcessor.syncPreviewImplementationMode();
        LocketGridDrawable.refreshAll();
        LocketBridgeDispatcher.cancelTimerCountdown();
        LocketWidgetController.rescheduleNow(appContext);
        LocketCleanWidget.requestWidgetRefresh(appContext);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
        LocketAppLock.onSettingsChanged();
        LocketScreenFlash.resetCustomHexCache();
        LocketScreenFlash.restoreImmediate();
        LocketDualCamEngine.setArmed(false);
        LocketHalfFrameEngine.setArmed(false);
        LocketBurstPhotoboothEngine.setArmed(false);
        LocketVideoHelper.clearVideoRgbMatrix();
        LocketCameraProController.applyCurrentExposureBiasLive();
        LocketCameraHardwarePro.applyLiveOpticalConfig();
        LocketCameraGestures.refreshRegistration();
        LocketPanicShield.refreshRegistration();
        LocketPanicShield.dismissPanicShield(LocketPatchesEntry.getCurrentActivity());
        LocketHorizonSensor.unregister();
        LocketPatchesEntry.refreshLauncherShortcuts(appContext != null ? appContext : LocketPatchesEntry.getCurrentActivity());
        markPendingRestart();
        LocketPatchesLogger.info("Settings", "Reset all toggles to defaults");
    }

    /**
     * Enables every applied runtime feature in {@link LocketPatchFeature} except lock/panic
     * shields ({@link LocketPatchFeature#APP_CHAT_LOCK}, {@link LocketPatchFeature#PANIC_PRIVACY_SHIELD})
     * so users and testers can activate the full suite in one tap without triggering an immediate
     * biometric/panic lockout.
     *
     * @return number of applied features enabled.
     */
    public static int enableAllAppliedFeatures(Context context) {
        init(context);
        SharedPreferences prefs = preferences();
        int enabledCount = 0;
        if (prefs != null) {
            SharedPreferences.Editor ed = prefs.edit();
            ed.putBoolean(KEY_PAUSED, false);
            ed.putBoolean(KEY_VIEWFINDER_ICONS_VISIBLE, false);
            ed.putBoolean(KEY_FLOATING_HUB_PILL, false);
            for (LocketPatchFeature feature : LocketPatchFeature.values()) {
                if (!isApplied(feature)) {
                    continue;
                }
                if (feature == LocketPatchFeature.APP_CHAT_LOCK
                        || feature == LocketPatchFeature.PANIC_PRIVACY_SHIELD) {
                    continue;
                }
                if (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY
                        || feature == LocketPatchFeature.VIRTUAL_HORIZON_HUD
                        || feature == LocketPatchFeature.HIGH_CONTRAST_CAMERA_HUD
                        || feature == LocketPatchFeature.LIVE_FOCUS_PEAKING
                        || feature == LocketPatchFeature.CINEMA_ASPECT_MASKS
                        || feature == LocketPatchFeature.OPTICAL_VIGNETTE_GLOW
                        || feature == LocketPatchFeature.WARM_RING_LIGHT_FILL
                        || feature == LocketPatchFeature.MOOD_AURA_RING_OVERLAYS
                        || feature == LocketPatchFeature.POCKET_SHUTTER_TOUCH_LOCK
                        || feature == LocketPatchFeature.ONE_HANDED_SHUTTER_SHIFT) {
                    ed.putBoolean(feature.prefKey, false);
                    continue;
                }
                ed.putBoolean(feature.prefKey, true);
                enabledCount++;
            }
            if (!ed.commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to persist enableAllAppliedFeatures");
            }
        }
        LocketPatchesLogger.applyMode(getLogMode());
        LocketPatchesEntry.applyWindowPreferences(LocketPatchesEntry.getCurrentActivity());
        LocketPhotoProcessor.syncPreviewImplementationMode();
        LocketGridDrawable.refreshAll();
        LocketWidgetController.rescheduleNow(appContext);
        LocketCleanWidget.requestWidgetRefresh(appContext);
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
        LocketCameraProController.applyCurrentExposureBiasLive();
        LocketCameraHardwarePro.applyLiveOpticalConfig();
        LocketCameraGestures.refreshRegistration();
        LocketComposeThemeEngine.invalidateCache();
        LocketBackdropTheme.refreshAttachedViews();
        LocketComposeThemeEngine.refreshLiveHostUi(null);
        LocketCustomFontManager.invalidateCache();
        LocketPatchesEntry.refreshLauncherShortcuts(appContext != null ? appContext : LocketPatchesEntry.getCurrentActivity());
        markPendingRestart();
        LocketPatchesLogger.info("Settings", "Enabled all applied features (" + enabledCount + ")");
        return enabledCount;
    }

    /** Package-private accessor used by {@link LocketBackupManager} for atomic backup restore. */
    static SharedPreferences getSharedPreferencesForBackup() {
        return preferences();
    }

    /**
     * Persists synchronously with {@code commit()} (tiny XML, user-initiated only) so the
     * "Restart Locket" action, which kills the process right after, never drops the last toggle
     * still queued by {@code apply()}.
     */
    private static void setBoolean(Context context, String key, boolean value) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
        LocketPatchesLogger.info("Settings", "Toggle " + key + " = " + value);
    }

    /**
     * Returns the cached preferences instance: live Dalvik hooks call {@link #isActive(String)} on
     * hot paths (analytics dispatch, share export), so this skips {@code ContextImpl}'s locked
     * name-to-file lookup after the first call.
     */
    private static SharedPreferences preferences() {
        SharedPreferences prefs = cachedPrefs;
        if (prefs != null) {
            return prefs;
        }
        Context context = appContext;
        if (context == null || isIsolatedProcess()) {
            return null;
        }
        try {
            prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        } catch (IllegalStateException | SecurityException ignored) {
            return null;
        }
        cachedPrefs = prefs;
        return prefs;
    }
}
