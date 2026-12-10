// extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension/LocketPatchesSettings.java
// Java / Android API 26+ / Data-driven SharedPreferences-backed runtime toggle store

package io.github.ryuuseiakira.locket.extension;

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
    static final String KEY_CUSTOM_CAPTIONS_SPEC = "lp_custom_captions_spec";
    static final String KEY_VIEWFINDER_ICONS_VISIBLE = "lp_viewfinder_icons_visible";
    static final String KEY_LAST_CUSTOM_TIMER_SEC = "lp_last_custom_timer_sec";
    static final String KEY_MIC_PROMPTED = "lp_mic_prompted";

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
        if (context == null) {
            return;
        }
        Context application = context.getApplicationContext();
        appContext = application != null ? application : context;
        LocketRemoteConfigStore.init(appContext);
        LocketPatchesLogger.init(appContext);
        LocketUnsentStore.init(appContext);
        LocketDeletedMomentsStore.init(appContext);
        LocketDraftStore.init(appContext);
        LocketRecipientStore.init(appContext);
        LocketVipStore.setStorageDirOnly(appContext);
        LocketLifecycle.ensureRegistered(appContext);
        LocketLiveMusicReader.ensurePassiveReceiverRegistered(appContext);
    }

    /**
     * Records whether {@code MainActivity.onCreate(Bundle)} started from a plain launcher cold
     * launch (no deep link, notification payload, widget extra, or saved instance state).
     */
    public static void recordLaunchIntent(Activity activity, Bundle savedInstanceState) {
        if (activity != null) {
            LocketLifecycle.registerHostMainActivity(activity);
            LocketShareReceiver.onMainActivityCreated();
            LocketShortcutsManager.handleLaunchIntent(activity, activity.getIntent());
        }
        if (!launchIntentRecorded && activity != null) {
            launchIntentRecorded = true;
            Intent intent = activity.getIntent();
            plainColdLauncherStart = isPlainColdLauncherIntent(intent, savedInstanceState);
            LocketPatchesLogger.debug("Init", "MainActivity cold launch plainLauncher=" + plainColdLauncherStart);
        }
        if (activity != null) {
            Intent launchIntent = activity.getIntent();
            if (savedInstanceState == null) {
                LocketShareReceiver.handleShareIntent(activity, launchIntent);
            } else if (launchIntent != null && Intent.ACTION_SEND.equals(launchIntent.getAction())) {
                // Activity recreation replays AMS baseIntent; clear stale ACTION_SEND so onResume never re-imports it.
                LocketShareReceiver.clearShareIntent(launchIntent);
            }
        }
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
     * Initializes settings context &amp; SharedPreferences from an early
     * {@link ContentProvider#onCreate()} (such as {@code ReactNativeFirebaseCrashlyticsInitProvider})
     * that runs before {@code MainApplication.onCreate()}, without starting logger, shortcuts,
     * lifecycle callbacks, or music receivers prematurely.
     */
    public static void initFromProvider(ContentProvider provider) {
        if (provider == null) {
            return;
        }
        Context ctx = provider.getContext();
        if (ctx != null) {
            Context application = ctx.getApplicationContext();
            appContext = application != null ? application : ctx;
            preferences();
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

    /** Called from {@code MainApplication.onCreate} before {@link #init(Context)} to set the Morphe default log mode. */
    public static void setDefaultLogMode(String modeId) {
        defaultLogMode = LocketPatchesLogger.LogMode.fromId(modeId);
        if (LocketPatchesLogger.isInitialized()) {
            LocketPatchesLogger.applyMode(getLogMode());
        }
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

    public static void markApplied(String featureId) {
        LocketPatchFeature feature = LocketPatchFeature.fromId(featureId);
        if (feature == null) {
            LocketPatchesLogger.warn("Settings", "Unknown feature id in markApplied: " + featureId);
            return;
        }
        synchronized (APPLIED) {
            APPLIED.add(feature);
        }
        if (feature == LocketPatchFeature.QUICK_TILE_SHORTCUTS) {
            Context ctx = appContext;
            if (ctx != null) {
                LocketShortcutsManager.syncShortcuts(ctx);
            }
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

    static void setAppliedForTest(LocketPatchFeature feature, boolean applied) {
        if (feature == null) {
            return;
        }
        synchronized (APPLIED) {
            if (applied) {
                APPLIED.add(feature);
            } else {
                APPLIED.remove(feature);
            }
        }
    }

    public static boolean isPaused() {
        SharedPreferences prefs = preferences();
        return prefs != null && prefs.getBoolean(KEY_PAUSED, false);
    }

    public static void setPaused(Context context, boolean paused) {
        setBooleanSync(context, KEY_PAUSED, paused);
        if (paused) {
            LocketBridgeDispatcher.cancelTimerCountdown();
            LocketBridgeDispatcher.clearFrontBrightnessBoost();
            LocketScreenFlash.restoreImmediate();
            LocketGridDrawable.dismissCoverHeaderIfRevealed();
        }
        syncAllLiveSubsystems(context);
    }

    /**
     * Synchronizes all live native and JS subsystems with the current settings state.
     * Invoked on Master Pause changes, reset-to-defaults, and backup restore so camera optical
     * controls, launcher shortcuts, and custom caption presets stay in sync.
     */
    public static void syncAllLiveSubsystems(Context ctx) {
        Context effectiveCtx = ctx != null
                ? (ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx)
                : appContext;
        if (effectiveCtx != null && appContext == null) {
            appContext = effectiveCtx;
        }
        boolean paused = isPaused();
        LocketPatchesLogger.applyMode(getLogMode());
        LocketGridDrawable.refreshAll();
        LocketCameraProController.applyCurrentEv();
        LocketCameraProController.applyOpticalControls();
        LocketOverlayFallback.clearWeatherCache();
        LocketAppLock.onSettingsChanged();
        LocketLifecycle.refreshWindowFlags();
        LocketBackdropTheme.refreshMountedViews();
        if (effectiveCtx != null) {
            LocketWidgetController.rescheduleNow(effectiveCtx);
            LocketCleanWidget.requestWidgetRefresh(effectiveCtx);
            LocketShortcutsManager.syncShortcuts(effectiveCtx);
            if (!paused && isEnabled(LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD)) {
                LocketNotificationPrivacy.ensureScreenOffReceiverIfNeeded(effectiveCtx);
            }
        }
        LocketBridgeDispatcher.pushTimerConfigFromSettings();
        pushAllLiveConfigFlags();
        LocketCaptionPresets.pushLiveOverlayItemsToJs();
        LocketRecipientStore.pushLiveUpdate(effectiveCtx);
        pushLivePillConfig();
        if (!paused && isVipAutoSaveActive()) {
            LocketBulkSaveManager.maybeAutoSyncForVip();
        }
    }

    /** Pushes live {@code RNFBConfigModule} boolean flags for all LIVE features over {@link LocketJsChannel}. */
    static void pushAllLiveConfigFlags() {
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (feature.mode == LocketPatchFeature.ToggleMode.LIVE
                    && feature.runtimeConfigKey != null
                    && isApplied(feature)) {
                LocketPatchesRuntime.pushLiveConfigFlag(feature.runtimeConfigKey, isActive(feature));
            }
        }
        if (isApplied(LocketPatchFeature.STREAK_NUDGE_SILENCER)
                && LocketPatchOption.HIDE_STREAK_COUNTERS_UI.valueKey != null) {
            boolean hideCounters = isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER)
                    && getOptionBoolean(LocketPatchOption.HIDE_STREAK_COUNTERS_UI);
            LocketPatchesRuntime.pushLiveConfigFlag(
                    LocketPatchOption.HIDE_STREAK_COUNTERS_UI.valueKey,
                    hideCounters
            );
        }
        if (isApplied(LocketPatchFeature.UNLOCK_OVERLAYS)) {
            LocketPatchesRuntime.pushLiveConfigFlag(
                    "overlayItemsConfig",
                    isActive(LocketPatchFeature.UNLOCK_OVERLAYS)
            );
        }
        if (isApplied(LocketPatchFeature.WEATHER_LOCATION_SPOOFER)) {
            LocketPatchesRuntime.pushLiveConfigFlag(
                    "weatherCaptionData",
                    !isPaused()
            );
        }
        if (isApplied(LocketPatchFeature.CONFIRM_BEFORE_SEND)
                && LocketPatchOption.CONFIRM_SEND_SCOPE.valueKey != null) {
            boolean everyoneOnly = "everyone_only".equals(getOptionString(LocketPatchOption.CONFIRM_SEND_SCOPE));
            LocketPatchesRuntime.pushLiveConfigFlag(
                    LocketPatchOption.CONFIRM_SEND_SCOPE.valueKey,
                    everyoneOnly
            );
        }
        if (isApplied(LocketPatchFeature.DOUBLE_TAP_QUICK_REACT)) {
            LocketPatchesRuntime.pushLiveReactionEmoji(
                    getOptionString(LocketPatchOption.DOUBLE_TAP_REACT_EMOJI)
            );
        }
    }

    /** Builds the live quick-action pill visibility JSON for History & viewfinder controls. */
    public static String buildPillConfigJson() {
        boolean active = !isPaused() && isEnabled(LocketPatchFeature.BOOKMARKS_VAULT);
        boolean pill = active && getOptionBoolean(LocketPatchOption.SHOW_MOMENT_ACTION_PILL);
        boolean bm = active && getOptionBoolean(LocketPatchOption.PILL_SHOW_BOOKMARK_ICON);
        boolean s = active && getOptionBoolean(LocketPatchOption.PILL_SHOW_SEARCH_ICON);
        boolean v = active && getOptionBoolean(LocketPatchOption.PILL_SHOW_VIP_ICON);
        return "{\"pill\":" + pill
                + ",\"bm\":" + bm
                + ",\"s\":" + s
                + ",\"v\":" + v + "}";
    }

    static void pushLivePillConfig() {
        LocketJsChannel.emitJson("pill", buildPillConfigJson());
    }

    /** Returns {@code true} when VIP friends incoming auto-save is active under Bulk Save Moments. */
    public static boolean isVipAutoSaveActive() {
        return isApplied(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && isActive(LocketPatchFeature.BULK_SAVE_MOMENTS)
                && getOptionBoolean(LocketPatchOption.VIP_AUTO_SAVE_ENABLED);
    }

    /**
     * Enables {@link LocketPatchFeature#BULK_SAVE_MOMENTS} and
     * {@link LocketPatchOption#VIP_AUTO_SAVE_ENABLED} without triggering intermediate
     * {@link LocketBulkSaveManager#maybeAutoSyncForVip()} emits (caller triggers a single sync).
     */
    static void enableVipAutoSaveSilently(Context context) {
        setBoolean(context, LocketPatchFeature.BULK_SAVE_MOMENTS.prefKey, true);
        setBoolean(context, LocketPatchOption.VIP_AUTO_SAVE_ENABLED.prefKey, true);
    }

    /** Returns the cached application {@link Context}, or {@code null} if not initialized. */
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

    /** Called from {@code MainApplication.onCreate} by {@code UnlockOverlaysPatch} to register patch-time custom caption cards. */
    public static void setPatchCustomPresets(String spec) {
        LocketCaptionPresets.setPatchCustomPresets(spec);
    }

    /** Returns sanitized user-created custom caption cards stored via {@link LocketCustomCaptionsDialog}. */
    public static String getCustomCaptionsSpec() {
        SharedPreferences prefs = preferences();
        if (prefs != null && prefs.contains(KEY_CUSTOM_CAPTIONS_SPEC)) {
            return LocketCaptionPresets.sanitizeCustomSpec(prefs.getString(KEY_CUSTOM_CAPTIONS_SPEC, ""));
        }
        return "";
    }

    /** Persists sanitized user-created custom caption cards into {@code locket_patches_prefs}. */
    public static void setCustomCaptionsSpec(Context context, String spec) {
        init(context);
        String clean = LocketCaptionPresets.sanitizeCustomSpec(spec);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            SharedPreferences.Editor editor = clean.isEmpty()
                    ? prefs.edit().remove(KEY_CUSTOM_CAPTIONS_SPEC)
                    : prefs.edit().putString(KEY_CUSTOM_CAPTIONS_SPEC, clean);
            editor.apply();
            LocketPatchesLogger.info("Settings", "Saved custom captions spec (len=" + clean.length() + ")");
        } else {
            LocketPatchesLogger.warn("Settings", "Skipped saving custom captions spec (prefs unavailable)");
        }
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

    /** True when at least one patch that renders a viewfinder overlay button is applied. */
    public static boolean hasAnyViewfinderIconFeatureApplied() {
        return isApplied(LocketPatchFeature.CAMERA_GRID_OVERLAY)
                || isApplied(LocketPatchFeature.VOLUME_ZOOM_AND_TIMER)
                || isApplied(LocketPatchFeature.MICROPHONE_AUDIO)
                || isApplied(LocketPatchFeature.CAMERA_EXPOSURE_FOCUS)
                || isApplied(LocketPatchFeature.MOMENT_DRAFTS);
    }

    /** True when the History/Viewfinder quick-action pill feature is applied. */
    public static boolean hasAnyQuickActionPillFeatureApplied() {
        return isApplied(LocketPatchFeature.BOOKMARKS_VAULT)
                || isApplied(LocketPatchFeature.HISTORY_SEARCH_FILTER);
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
        if (feature == LocketPatchFeature.CAMERA_GRID_OVERLAY
                || feature == LocketPatchFeature.MICROPHONE_AUDIO
                || feature == LocketPatchFeature.MOMENT_DRAFTS) {
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.WIDGET_CONTROL) {
            LocketWidgetController.rescheduleNow(appContext);
        } else if (feature == LocketPatchFeature.CLEAN_MINIMAL_WIDGET) {
            LocketWidgetController.rescheduleNow(appContext);
            LocketCleanWidget.requestWidgetRefresh(appContext);
        } else if (feature == LocketPatchFeature.AMOLED_BACKDROP_THEME) {
            LocketBackdropTheme.refreshMountedViews();
        } else if (feature == LocketPatchFeature.BULK_SAVE_MOMENTS) {
            if (enabled && isVipAutoSaveActive()) {
                LocketBulkSaveManager.maybeAutoSyncForVip();
            }
        } else if (feature == LocketPatchFeature.HIGH_REFRESH_RATE
                || feature == LocketPatchFeature.RECENTS_PRIVACY_SHIELD
                || feature == LocketPatchFeature.KEEP_SCREEN_AWAKE) {
            LocketLifecycle.refreshWindowFlags();
        } else if (feature == LocketPatchFeature.ALWAYS_ON_TORCH) {
            if (!enabled) {
                LocketBridgeDispatcher.clearFrontBrightnessBoost();
                LocketLifecycle.refreshWindowFlags();
            }
        } else if (feature == LocketPatchFeature.CAMERA_EXPOSURE_FOCUS) {
            LocketCameraProController.applyCurrentEv();
            LocketCameraProController.applyOpticalControls();
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.QUICK_TILE_SHORTCUTS) {
            if (appContext != null) {
                LocketShortcutsManager.syncShortcuts(appContext);
            }
        } else if (feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
            LocketOverlayFallback.clearWeatherCache();
        } else if (feature == LocketPatchFeature.VOLUME_ZOOM_AND_TIMER) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            if (!enabled) {
                LocketBridgeDispatcher.cancelTimerCountdown();
            }
            LocketGridDrawable.refreshAll();
        } else if (feature == LocketPatchFeature.APP_CHAT_LOCK) {
            LocketAppLock.onSettingsChanged();
        } else if (feature == LocketPatchFeature.SELFIE_SCREEN_FLASH) {
            if (!enabled) {
                LocketScreenFlash.restoreImmediate();
            }
            if (!LocketScreenFlash.TONE_WHITE.equals(getOptionString(LocketPatchOption.SELFIE_FLASH_TONE))) {
                markPendingRestart();
            }
        } else if (feature == LocketPatchFeature.SCREENSHOT_PRIVACY) {
            if (enabled && !isPaused() && !LocketAppLock.isLocked()) {
                Activity cur = LocketPatchesEntry.getCurrentActivity();
                if (cur != null) {
                    LocketPatchesEntry.enforceScreenshotPrivacy(cur);
                } else {
                    LocketLifecycle.syncSecureFlagOnDialogs(false);
                }
            }
        } else if (feature == LocketPatchFeature.NOTIFICATION_PRIVACY_SHIELD) {
            if (enabled && appContext != null) {
                LocketNotificationPrivacy.ensureScreenOffReceiverIfNeeded(appContext);
            }
        } else if (feature == LocketPatchFeature.REMOTE_CONFIG_EXPLORER) {
            if (LocketRemoteConfigStore.getOverrideCount() > 0) {
                markPendingRestart();
            }
        } else if (feature == LocketPatchFeature.COVER_SCREEN_LAYOUT && !enabled) {
            LocketGridDrawable.dismissCoverHeaderIfRevealed();
        } else if (feature == LocketPatchFeature.REMEMBER_RECIPIENTS) {
            LocketRecipientStore.pushLiveUpdate(appContext);
        } else if (feature == LocketPatchFeature.CONFIRM_BEFORE_SEND
                && LocketPatchOption.CONFIRM_SEND_SCOPE.valueKey != null) {
            boolean everyoneOnly = "everyone_only".equals(getOptionString(LocketPatchOption.CONFIRM_SEND_SCOPE));
            LocketPatchesRuntime.pushLiveConfigFlag(
                    LocketPatchOption.CONFIRM_SEND_SCOPE.valueKey,
                    everyoneOnly
            );
        } else if (feature == LocketPatchFeature.DOUBLE_TAP_QUICK_REACT) {
            LocketPatchesRuntime.pushLiveReactionEmoji(
                    getOptionString(LocketPatchOption.DOUBLE_TAP_REACT_EMOJI)
            );
        }
        if (feature.mode == LocketPatchFeature.ToggleMode.LIVE && feature.runtimeConfigKey != null) {
            LocketPatchesRuntime.pushLiveConfigFlag(feature.runtimeConfigKey, isActive(feature));
        }
        if (feature == LocketPatchFeature.STREAK_NUDGE_SILENCER
                && LocketPatchOption.HIDE_STREAK_COUNTERS_UI.valueKey != null) {
            boolean hideCounters = isActive(feature)
                    && getOptionBoolean(LocketPatchOption.HIDE_STREAK_COUNTERS_UI);
            LocketPatchesRuntime.pushLiveConfigFlag(
                    LocketPatchOption.HIDE_STREAK_COUNTERS_UI.valueKey,
                    hideCounters
            );
        }
        if (feature == LocketPatchFeature.UNLOCK_OVERLAYS) {
            LocketPatchesRuntime.pushLiveConfigFlag(
                    "overlayItemsConfig",
                    isActive(LocketPatchFeature.UNLOCK_OVERLAYS)
            );
        } else if (feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
            LocketPatchesRuntime.pushLiveConfigFlag(
                    "weatherCaptionData",
                    !isPaused()
            );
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
                return LocketEmojiParser.toDisplayString(raw, option.minValue, option.maxValue);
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
                return "Manual";
            }
            if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
                return val <= 0 ? "Off" : (val + " " + option.unit);
            }
            if (option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC) {
                if (val <= 0) {
                    return "Immediately";
                }
                if (val >= 60 && (val % 60) == 0) {
                    return (val / 60) + " min";
                }
                return val + " " + option.unit;
            }
            if (option == LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS) {
                if (val == 0) {
                    return "Never";
                }
                if (val >= 24 && (val % 24) == 0) {
                    int days = val / 24;
                    return days == 1 ? "24h" : (days + "d");
                }
                return val + " " + option.unit;
            }
            if (option == LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) {
                return LocketCameraProController.formatEvLabel(val);
            }
            if (option.unit.isEmpty()) {
                return Integer.toString(val);
            }
            if ("%".equals(option.unit) || "p".equals(option.unit) || "×".equals(option.unit) || "°C".equals(option.unit)) {
                return val + option.unit;
            }
            return val + " " + option.unit;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            return getOptionBoolean(option) ? "ON" : "OFF";
        }
        if (option.type == LocketPatchOption.Type.PRESET_CHOICE) {
            return option.presetLabelFor(getOptionString(option));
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
        if (option == LocketPatchOption.ANTI_UNSEND_RETENTION_HOURS) {
            LocketUnsentStore.pruneNow();
        }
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
        if (option == LocketPatchOption.HIDE_STREAK_COUNTERS_UI && option.valueKey != null) {
            boolean hideCounters = isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER) && value;
            LocketPatchesRuntime.pushLiveConfigFlag(option.valueKey, hideCounters);
        }
        notifyLiveOptionChanged(option);
    }

    public static void setOptionString(Context context, LocketPatchOption option, String value) {
        if (option == null) {
            return;
        }
        String normalized;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            normalized = LocketEmojiParser.toDisplayString(value, option.minValue, option.maxValue);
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
        if (option == LocketPatchOption.ANTI_UNSEND_MODE) {
            LocketUnsentStore.pruneNow();
        } else if (option == LocketPatchOption.COVER_SCREEN_MODE) {
            LocketGridDrawable.dismissCoverHeaderIfRevealed();
        }
        notifyLiveOptionChanged(option);
    }

    private static String resolvePresetValue(LocketPatchOption option, String candidate) {
        if (candidate != null) {
            for (LocketPatchOption.Preset p : option.presets) {
                if (candidate.equals(p.value)) {
                    return p.value;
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
        } else if (option == LocketPatchOption.WIDGET_PRIVACY_BLUR
                || option == LocketPatchOption.WIDGET_BLUR_STRENGTH) {
            if (appContext != null) {
                LocketCleanWidget.requestWidgetRefresh(appContext);
            }
        } else if (option.feature == LocketPatchFeature.CLEAN_MINIMAL_WIDGET) {
            LocketWidgetController.rescheduleNow(appContext);
            LocketCleanWidget.requestWidgetRefresh(appContext);
        } else if (option == LocketPatchOption.BACKDROP_THEME_PRESET) {
            LocketBackdropTheme.refreshMountedViews();
        } else if (option == LocketPatchOption.HIGH_REFRESH_RATE_MODE) {
            LocketLifecycle.refreshWindowFlags();
        } else if (option == LocketPatchOption.CAMERA_SELF_TIMER_SEC) {
            LocketBridgeDispatcher.pushTimerConfigFromSettings();
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.TIMER_QUICK_TOGGLE
                || option == LocketPatchOption.MIC_QUICK_TOGGLE
                || option == LocketPatchOption.EXPOSURE_QUICK_TOGGLE
                || option == LocketPatchOption.DRAFTS_QUICK_TOGGLE
                || option == LocketPatchOption.FOCUS_RING_HUD) {
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.VIP_AUTO_SAVE_ENABLED) {
            if (isVipAutoSaveActive()) {
                LocketBulkSaveManager.maybeAutoSyncForVip();
            }
        } else if (option == LocketPatchOption.CAMERA_EXPOSURE_EV_TENTHS) {
            LocketCameraProController.applyCurrentEv();
            LocketGridDrawable.refreshAll();
        } else if (option == LocketPatchOption.CAMERA_LOW_LIGHT_BOOST
                || option == LocketPatchOption.CAMERA_SMOOTH_AUTO_FOCUS
                || option == LocketPatchOption.CAMERA_DISTORTION_CORRECTION
                || option == LocketPatchOption.CAMERA_TORCH_STRENGTH_PCT) {
            LocketCameraProController.applyOpticalControls();
        } else if (option.feature == LocketPatchFeature.WEATHER_LOCATION_SPOOFER) {
            LocketOverlayFallback.clearWeatherCache();
        } else if (option == LocketPatchOption.APP_LOCK_SCOPE || option == LocketPatchOption.APP_LOCK_TIMEOUT_SEC) {
            LocketAppLock.onSettingsChanged();
        } else if (option == LocketPatchOption.SELFIE_FLASH_PEAK_BRIGHTNESS) {
            if (!getOptionBoolean(option)) {
                LocketScreenFlash.restoreImmediate();
            }
        } else if (option == LocketPatchOption.NOTIF_PRIVACY_MODE) {
            if (appContext != null) {
                LocketNotificationPrivacy.ensureScreenOffReceiverIfNeeded(appContext);
            }
        } else if (option == LocketPatchOption.COVER_SCREEN_SWIPE_DOWN_HEADER) {
            if (!getOptionBoolean(option)) {
                LocketGridDrawable.dismissCoverHeaderIfRevealed();
            }
        } else if (option == LocketPatchOption.CUSTOM_CAPTION_PRESETS) {
            LocketCaptionPresets.pushLiveOverlayItemsToJs();
        } else if (option == LocketPatchOption.RECIPIENTS_MODE) {
            LocketRecipientStore.pushLiveUpdate(appContext);
        } else if (option == LocketPatchOption.CONFIRM_SEND_SCOPE && option.valueKey != null) {
            boolean everyoneOnly = "everyone_only".equals(getOptionString(option));
            LocketPatchesRuntime.pushLiveConfigFlag(option.valueKey, everyoneOnly);
        } else if (option == LocketPatchOption.DOUBLE_TAP_REACT_EMOJI) {
            LocketPatchesRuntime.pushLiveReactionEmoji(getOptionString(option));
        } else if (option.feature == LocketPatchFeature.BOOKMARKS_VAULT) {
            pushLivePillConfig();
            LocketGridDrawable.refreshAll();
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
            int defVal = option.clampInt(parseIntOrDefault(effectiveDefault(option), option.minValue));
            return getOptionInt(option) != defVal;
        }
        if (option.type == LocketPatchOption.Type.BOOL) {
            boolean defVal = "true".equalsIgnoreCase(effectiveDefault(option));
            return getOptionBoolean(option) != defVal;
        }
        String defRaw = effectiveDefault(option);
        String defDisplay = defRaw;
        if (option.type == LocketPatchOption.Type.EMOJI_TEXT) {
            try {
                defDisplay = LocketEmojiParser.toDisplayString(defRaw, option.minValue, option.maxValue);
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
        if (option == LocketPatchOption.HIDE_STREAK_COUNTERS_UI && option.valueKey != null) {
            boolean hideCounters = isActive(LocketPatchFeature.STREAK_NUDGE_SILENCER)
                    && getOptionBoolean(option);
            LocketPatchesRuntime.pushLiveConfigFlag(option.valueKey, hideCounters);
        }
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
            if (LocketPatchOption.isViewfinderIconQuickToggle(opt)
                    || LocketPatchOption.isQuickActionPillOption(opt)) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(formatCompactOptionToken(opt));
        }
        return sb.toString();
    }

    private static String stripDefaultAnnotations(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text
                .replace(" (Default)", "")
                .replace(" — Default", "")
                .trim();
    }

    private static String formatCompactOptionToken(LocketPatchOption option) {
        switch (option) {
            case CAPTIONS_UNCAP_HISTORY:
                return getOptionBoolean(option) ? "Full History" : "Capped History";
            case CUSTOM_CAPTION_PRESETS:
                return getOptionBoolean(option) ? "Custom presets ON" : "Custom presets OFF";
            case QUICK_REACTIONS_PIN_ORDER:
                return getOptionBoolean(option) ? "Pinned" : "Smart sort";
            case CATCH_UP_ALWAYS_OPEN:
                return "Always open: " + (getOptionBoolean(option) ? "ON" : "OFF");
            case UNSEND_SKIP_CONFIRMATION:
                return "Skip prompts: " + (getOptionBoolean(option) ? "ON" : "OFF");
            case VIDEO_MAX_SIZE_MIB:
                return "Max " + formatOptionValue(option);
            case GRID_STYLE: {
                String style = getOptionString(option);
                if (LocketGridDrawable.STYLE_GRID4.equals(style)) {
                    return "4×4";
                }
                if (LocketGridDrawable.STYLE_GOLDEN.equals(style)) {
                    return "Golden";
                }
                if (LocketGridDrawable.STYLE_CROSSHAIR.equals(style)) {
                    return "Crosshair";
                }
                return "3×3";
            }
            case GRID_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Quick btn ON" : "Quick btn OFF";
            case ZOOM_TAP_STOPS_LIST:
                return stripDefaultAnnotations(formatOptionValue(option));
            case TIMESTAMPS_24_HOUR:
                return getOptionBoolean(option) ? "24h" : "12h";
            case TIMESTAMPS_ALWAYS_IN_CHAT:
                return getOptionBoolean(option) ? "All chat bubbles" : "Grouped chat";
            case WIDGET_REFRESH_MINUTES: {
                int min = getOptionInt(option);
                return min == 0 ? "Manual only" : ("Every " + min + " min");
            }
            case ANTI_UNSEND_CHAT_ENABLED:
                return getOptionBoolean(option) ? "Chat ON" : "Chat OFF";
            case ANTI_UNSEND_SHOW_BADGE:
                return getOptionBoolean(option) ? "[unsent] badge ON" : "No badge";
            case ANTI_UNSEND_KEEP_LOCKETS:
                return getOptionBoolean(option) ? "Lockets ON" : "Lockets OFF";
            case ANTI_UNSEND_SHOW_LOCKET_BADGE:
                return getOptionBoolean(option) ? "Deleted badge ON" : "No Locket badge";
            case FLASHLIST_FAST_GALLERY:
                return getOptionBoolean(option) ? "FlashList ON" : "FlashList OFF";
            case VOLUME_KEY_ACTION: {
                String mode = getOptionString(option);
                if ("zoom_stops".equals(mode)) {
                    return "Vol: Zoom stops";
                }
                if ("zoom_smooth".equals(mode)) {
                    return "Vol: Smooth ±0.5×";
                }
                if ("system".equals(mode)) {
                    return "Vol: System";
                }
                return "Vol: Stock shutter";
            }
            case CAMERA_SELF_TIMER_SEC: {
                int sec = getOptionInt(option);
                return sec <= 0 ? "Timer OFF" : ("Timer " + sec + "s");
            }
            case TIMER_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Timer btn ON" : "Timer btn OFF";
            case SILENCE_DAILY_STREAK_REMINDERS:
                return getOptionBoolean(option) ? "Reminders muted" : "Reminders on";
            case SILENCE_ROLLCALL_PROMPTS:
                return getOptionBoolean(option) ? "Rollcall prompts muted" : "Prompts on";
            case HIDE_STREAK_COUNTERS_UI:
                return getOptionBoolean(option) ? "Counters hidden" : "Counters visible";
            case WIDGET_STEALTH_OPEN:
                return getOptionBoolean(option) ? "Stealth open ON" : "Stealth open OFF";
            case APP_LOCK_SCOPE: {
                String scope = getOptionString(option);
                if (LocketAppLock.SCOPE_APP.equals(scope)) {
                    return "App only";
                }
                if (LocketAppLock.SCOPE_CHAT.equals(scope)) {
                    return "Chat only";
                }
                return "App & Chat";
            }
            case APP_LOCK_TIMEOUT_SEC:
                return "Timeout: " + stripDefaultAnnotations(formatOptionValue(option));
            case DEFAULT_START_TAB_TARGET: {
                String tab = getOptionString(option);
                if ("history".equals(tab)) {
                    return "History";
                }
                if ("chat".equals(tab)) {
                    return "Chat";
                }
                return "Camera";
            }
            case SELFIE_FLASH_TONE: {
                String tone = getOptionString(option);
                if (LocketScreenFlash.TONE_WARM.equals(tone)) {
                    return "Warm";
                }
                if (LocketScreenFlash.TONE_ROSE.equals(tone)) {
                    return "Rose";
                }
                if (LocketScreenFlash.TONE_GOLD.equals(tone)) {
                    return "Gold";
                }
                return "White";
            }
            case SELFIE_FLASH_PEAK_BRIGHTNESS:
                return getOptionBoolean(option) ? "100% brightness" : "Stock brightness";
            case TORCH_AUTO_OFF_AFTER_CAPTURE:
                return getOptionBoolean(option) ? "Auto-off" : "Stay on";
            case TORCH_FRONT_BRIGHTNESS_BOOST:
                return getOptionBoolean(option) ? "Front boost ON" : "Front boost OFF";
            case FRIEND_MUTE_ALLOW_DMS:
                return "Allow DMs: " + (getOptionBoolean(option) ? "ON" : "OFF");
            case VIDEO_START_MUTED:
                return getOptionBoolean(option) ? "Start muted" : "Sound ON";
            case WIDGET_HIDE_CAPTIONS:
                return getOptionBoolean(option) ? "No captions" : "Show captions";
            case WIDGET_HIDE_SENDER_AVATAR:
                return getOptionBoolean(option) ? "No avatar" : "Show avatar";
            case WIDGET_HIDE_BADGES:
                return getOptionBoolean(option) ? "No badges" : "Show badges";
            case WIDGET_HIDE_FRAME:
                return getOptionBoolean(option) ? "No frame" : "Show frame";
            case CAMERA_EXPOSURE_EV_TENTHS:
                return LocketCameraProController.formatEvLabel(getOptionInt(option));
            case EXPOSURE_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "EV btn ON" : "EV btn OFF";
            case FOCUS_RING_HUD:
                return getOptionBoolean(option) ? "Focus ring ON" : "Focus ring OFF";
            case VIP_AUTO_SAVE_ENABLED:
                return getOptionBoolean(option) ? "VIP auto-save ON" : "VIP auto-save OFF";
            case VIP_AUTO_SAVE_SUBFOLDER:
                return getOptionBoolean(option) ? "VIP subfolder" : "DCIM/Locket";
            case SPOOF_WEATHER_ENABLED:
                return getOptionBoolean(option) ? "Weather spoof ON" : "Weather spoof OFF";
            case SPOOF_WEATHER_DAYLIGHT:
                return getOptionBoolean(option) ? "Daytime" : "Nighttime";
            case SPOOF_LOCATION_ENABLED:
                return getOptionBoolean(option) ? "Location spoof ON" : "Location spoof OFF";
            case CAMERA_JPEG_QUALITY_PCT:
                return "JPEG " + formatOptionValue(option);
            case NO_CROP_PHOTO_FIT:
                return getOptionBoolean(option) ? "Photos ON" : "Photos OFF";
            case VIDEO_NO_CROP_FIT:
                return getOptionBoolean(option) ? "Videos ON" : "Videos OFF";
            case GHOST_MOMENTS:
                return getOptionBoolean(option) ? "Moments ON" : "Moments OFF";
            case GHOST_CHAT:
                return getOptionBoolean(option) ? "Chat ON" : "Chat OFF";
            case GHOST_REACT_UNSEEN:
                return getOptionBoolean(option) ? "React unseen ON" : "React marks viewed";
            case DRAFTS_RETURN_TO_CAMERA:
                return getOptionBoolean(option) ? "Return to camera" : "Stay on preview";
            case DRAFTS_AUTO_DELETE_ON_SEND:
                return getOptionBoolean(option) ? "Auto-delete on send" : "Keep after send";
            case DRAFTS_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Drafts btn ON" : "Drafts btn OFF";
            case COVER_SCREEN_MODE: {
                String mode = getOptionString(option);
                if ("always".equals(mode)) {
                    return "Always on";
                }
                if ("off".equals(mode)) {
                    return "Off";
                }
                return "Auto";
            }
            case COVER_SCREEN_LAYOUT: {
                String layout = getOptionString(option);
                return "vertical".equals(layout) ? "Compact Vertical" : "Split Studio";
            }
            case COVER_SCREEN_NAV_BAR: {
                String nav = getOptionString(option);
                if ("compact".equals(nav)) {
                    return "Compact nav";
                }
                if ("stock".equals(nav)) {
                    return "Stock nav";
                }
                return "Hide nav";
            }
            case COVER_SCREEN_SWIPE_DOWN_HEADER:
                return getOptionBoolean(option) ? "Swipe-down ON" : "Swipe-down OFF";
            case INCLUDE_POLL_CAPTION:
                return getOptionBoolean(option) ? "Poll ON" : "Poll OFF";
            case INCLUDE_STREAK_CAPTION:
                return getOptionBoolean(option) ? "Streak ON" : "Streak OFF";
            case INCLUDE_STAR_SIGN_CAPTION:
                return getOptionBoolean(option) ? "Zodiac ON" : "Zodiac OFF";
            case CAMERA_LOW_LIGHT_BOOST:
                return getOptionBoolean(option) ? "Low-light ON" : "Low-light OFF";
            case CAMERA_SMOOTH_AUTO_FOCUS:
                return getOptionBoolean(option) ? "Smooth AF ON" : "Smooth AF OFF";
            case CAMERA_DISTORTION_CORRECTION:
                return getOptionBoolean(option) ? "Lens corr ON" : "Lens corr OFF";
            case WIDGET_PRIVACY_BLUR:
                return getOptionBoolean(option) ? "Blur ON" : "Blur OFF";
            case MUSIC_AUTO_SYNC_LIVE:
                return getOptionBoolean(option) ? "Live sync ON" : "Live sync OFF";
            case VIDEO_MUTE_EXPORT:
                return getOptionBoolean(option) ? "Mute export" : "Keep audio";
            case EXIF_STRIP_CAMERA_MODEL:
                return getOptionBoolean(option) ? "Strip model ON" : "GPS only";
            case MIC_QUICK_TOGGLE:
                return getOptionBoolean(option) ? "Mic btn ON" : "Mic btn OFF";
            case UNLOCK_BIRTHDAY_CONFIG:
                return getOptionBoolean(option) ? "Birthday ON" : "Birthday OFF";
            case RECIPIENTS_MODE:
                return LocketRecipientStore.MODE_ACTIVE_PRESET.equals(getOptionString(option))
                        ? "Active preset"
                        : "Remember last";
            case CONFIRM_SEND_SCOPE:
                return "always".equals(getOptionString(option))
                        ? "Always confirm"
                        : "Everyone only";
            case DOUBLE_TAP_REACT_EMOJI:
                return "React: " + getOptionString(option);
            case SHOW_MOMENT_ACTION_PILL:
                return getOptionBoolean(option) ? "Pill ON" : "Pill OFF";
            case PILL_SHOW_BOOKMARK_ICON:
                return getOptionBoolean(option) ? "Bookmark icon ON" : "Bookmark icon OFF";
            case PILL_SHOW_SEARCH_ICON:
                return getOptionBoolean(option) ? "Search icon ON" : "Search icon OFF";
            case PILL_SHOW_VIP_ICON:
                return getOptionBoolean(option) ? "VIP icon ON" : "VIP icon OFF";
            default:
                return stripDefaultAnnotations(formatOptionValue(option));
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

    static void markApplied(LocketPatchFeature feature) {
        if (feature != null) {
            synchronized (APPLIED) {
                APPLIED.add(feature);
            }
        }
    }

    static void resetAppliedForTest() {
        synchronized (APPLIED) {
            APPLIED.clear();
        }
    }

    public static int getAppliedPatchCount() {
        Set<String> groups = new HashSet<>();
        synchronized (APPLIED) {
            for (LocketPatchFeature f : APPLIED) {
                groups.add(f.patchGroup);
            }
        }
        return groups.size();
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
        sb.append("Akira Patches v").append(BuildConfig.BUNDLE_VERSION).append('\n');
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
            boolean preservedMicPrompted = prefs.getBoolean(KEY_MIC_PROMPTED, false);
            SharedPreferences.Editor editor = prefs.edit().clear();
            if (preservedMicPrompted) {
                editor.putBoolean(KEY_MIC_PROMPTED, true);
            }
            if (!editor.commit()) {
                LocketPatchesLogger.warn("Settings", "Failed to persist reset to defaults");
            }
        }
        LocketBridgeDispatcher.cancelTimerCountdown();
        LocketBridgeDispatcher.clearFrontBrightnessBoost();
        LocketScreenFlash.restoreImmediate();
        syncAllLiveSubsystems(context);
        markPendingRestart();
        LocketPatchesLogger.info("Settings", "Reset all toggles to defaults");
    }

    /**
     * Synchronously flushes any queued async {@link SharedPreferences.Editor#apply()} writes to
     * disk before killing the process during an explicit app restart.
     */
    public static void flushPendingWritesSync() {
        SharedPreferences prefs = preferences();
        if (prefs == null) {
            return;
        }
        try {
            if (!prefs.edit().commit()) {
                LocketPatchesLogger.warn("Settings", "flushPendingWritesSync commit returned false");
            }
        } catch (RuntimeException t) {
            LocketPatchesLogger.warn("Settings", "flushPendingWritesSync failed: " + t.getClass().getSimpleName());
        }
    }

    /** Package-private accessor used by {@link LocketBackupManager} for atomic backup restore. */
    static SharedPreferences getSharedPreferencesForBackup() {
        return preferences();
    }

    /** Package-private test hook for injecting an in-memory {@link SharedPreferences} on pure JVM. */
    static void setPrefsForTest(SharedPreferences prefs) {
        cachedPrefs = prefs;
    }

    /**
     * Persists asynchronously via {@code apply()} for live UI toggles & options (Android updates
     * SharedPreferences' in-memory map immediately so subsequent reads observe the new value with
     * zero main-thread disk-sync jank).
     */
    private static void setBoolean(Context context, String key, boolean value) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null) {
            prefs.edit().putBoolean(key, value).apply();
        }
        LocketPatchesLogger.info("Settings", "Toggle " + key + " = " + value);
    }

    /** Synchronous {@code commit()} path reserved for Master Pause before an immediate app restart. */
    private static void setBooleanSync(Context context, String key, boolean value) {
        init(context);
        SharedPreferences prefs = preferences();
        if (prefs != null && !prefs.edit().putBoolean(key, value).commit()) {
            LocketPatchesLogger.warn("Settings", "Failed to persist " + key + " = " + value);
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
        if (context == null) {
            return null;
        }
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        cachedPrefs = prefs;
        return prefs;
    }
}
