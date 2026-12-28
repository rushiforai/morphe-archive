/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixRuntime.java
package app.zaxor.extension.netflix;

import app.zaxor.aurora.AuroraReflectCache;
import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanSettings;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.provider.Settings;
import android.telephony.CellInfo;
import android.telephony.SubscriptionInfo;
import android.telephony.TelephonyManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Unified DEX runtime bridge for Zaxor Netflix patches.
 * All methods are non-root, crash-safe, and respect live Settings toggles & Master Pause.
 */
@SuppressWarnings("unused")
public final class NetflixRuntime {

    private static boolean nativeLoadAttempted;
    private static volatile boolean nativeLoaded;
    private static volatile long lastInterrupterAtMs;
    private static volatile long lastWatchCreditsAtMs;
    private static volatile long lastProfileAutoAtMs;
    private static volatile boolean profileAutoSelectedThisSession;
    private static volatile WeakReference<Activity> activePlayerRef;
    private static volatile WeakReference<Object> activePlaybackSessionRef;
    private static volatile String activeSpeedSetMethod = "";
    private static volatile Handler sleepHandler;
    private static volatile Runnable sleepRunnable;
    private static volatile Runnable sleepFadeRunnable;
    private static volatile long sleepTimerEndElapsedMs;
    private static volatile boolean sleepAtEndOfEpisode;
    private static volatile int sleepRemainingEpisodes;
    private static volatile int sleepFadeOriginalVolume = -1;
    private static volatile int sleepFadeGeneration;
    private static volatile WeakReference<Object> activeVideoContainerRef;
    private static volatile WeakReference<View> activeVideoChildRef;
    private static volatile long lastBackPressElapsedMs;
    private static volatile long allowExitUntilElapsedMs;
    private static final Set<String> REGISTERED_BROWSE_ACTIVITIES =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static final Set<Window> OWNED_KEEP_SCREEN_ON_WINDOWS =
            Collections.newSetFromMap(new java.util.WeakHashMap<Window, Boolean>());
    private static final ConcurrentHashMap<Class<?>, Method> SUPPORT_FM_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> BACK_DISPATCHER_METHOD_CACHE = new ConcurrentHashMap<>();
    private static volatile String activeProfileGuid;
    private static volatile String lastCatalogLocaleLog;
    private static volatile String lastHomeFilterLog;
    private static volatile String lastSubtitleStyleLog;
    private static volatile String lastUmaBlockLog;
    private static volatile String lastSpeedApplyLog;
    private static volatile String lastShareSanitizeLog;
    private static volatile String lastButtonHideLog;
    private static volatile String lastPrefLangLog;
    private static volatile String lastSplashSkipLog;
    private static volatile String lastPromoNotifLog;
    private static volatile String playerListFactoryClass = "";
    private static volatile String playerListFactoryMethod = "";
    private static volatile Method cachedPlayerListFactory;
    private static volatile Method cachedSetZoomMethod;
    private static volatile Method cachedVibrateAttrsMethod;
    private static volatile String langDefaultAudioMethod = "";
    private static volatile String langAudiosListField = "";
    private static volatile String langSubsListField = "";
    private static volatile String langAudioCodeField = "";
    private static volatile String langAudioTrackTypeField = "";
    private static volatile String langAudioRankField = "";
    private static volatile String langAudioChannelsField = "";
    private static volatile String langAudioCompatMethod = "";
    private static volatile String langSubCodeMethod = "";
    private static volatile String langSubTrackTypeMethod = "";
    private static final ConcurrentHashMap<Class<?>, Field> LOMO_WRAPPER_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method> LOMO_TYPE_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> ENUM_STRING_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field> PINOT_FRAGMENT_FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Boolean> PINOT_NO_FRAGMENT_CACHE = new ConcurrentHashMap<>();
    private static volatile boolean pinotClassifierResolved;
    private static volatile Method pinotClassifyMethod;
    private static volatile Class<?> pinotFragmentClass;

    private NetflixRuntime() {
    }

    // JNI_OnLoad changes process-wide libc behavior. Leave Android 15+ and isolated
    // services untouched. Settings need an attached application, not the early base context.
    static boolean supportsNativeStartup(int sdk, boolean isolated) {
        return sdk < 35 && !isolated;
    }

    public static synchronized void onAttachBaseContext(Context context) {
        if (context == null || nativeLoadAttempted || !supportsNativeStartup(
                android.os.Build.VERSION.SDK_INT, android.os.Process.isIsolated())) return;
        nativeLoadAttempted = true;
        try {
            System.loadLibrary("kxguard");
            nativeLoaded = true;
        } catch (LinkageError | SecurityException error) {
            NetflixLogger.error("Failed to load libkxguard.so", error);
        }
    }

    public static void onApplicationCreate(Context context) {
        if (context == null || android.os.Process.isIsolated()) return;
        NetflixSettings.init(context);
        NetflixSubtitleCleaner.configureCueTextField(NetflixSettings.getCueTextFieldName());
        NetflixSpoilerGuard.configureEpisodeFields(NetflixSettings.getEpisodeFieldsPacked());
        NetflixLifecycleController.register(context);
        NetflixDeviceAudioProfile.register(context);
        NetflixNoisyGuard.register(context);
        NetflixProxyRouter.applyFromSettings();
        registerDynamicShortcuts(context);
    }

    public static void markApplied(String featureId) {
        if (NetflixPatchFeature.BYPASS_TAMPER.id.equals(featureId) && !nativeLoaded) return;
        NetflixSettings.markApplied(featureId);
    }

    public static void applyPatchDefault(String keyEqValue) {
        NetflixSettings.applyPatchDefault(keyEqValue);
    }

    public static boolean isFeatureActive(String featureId) {
        return NetflixSettings.isActive(featureId);
    }

    public static boolean shouldBlockBackExit(Activity activity) {
        return NetflixDoubleBackExit.shouldBlockBackExit(activity);
    }

    public static boolean onPlayerDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (NetflixVolumeKeySeek.onDispatchKeyEvent(activity, event)) {
            return true;
        }
        return NetflixKeyMapper.onDispatchKeyEvent(activity, event);
    }

    // ---------------------------------------------------------------- Playback & Player Hooks

    public static boolean shouldAllowBackgroundPlayback(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.BACKGROUND_PLAYBACK)) {
            return true;
        }
        return original;
    }

    public static boolean shouldDisablePip(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.ENABLE_PIP)) {
            return false;
        }
        return original;
    }

    public static boolean filterPipAdSupported(boolean isAdSupported) {
        if (NetflixSettings.isActive(NetflixPatchFeature.ENABLE_PIP)) {
            return false;
        }
        return isAdSupported;
    }

    public static boolean shouldDisablePauseTimeout() {
        return NetflixSettings.isActive(NetflixPatchFeature.DISABLE_PAUSE_TIMEOUT);
    }

    public static boolean shouldDisablePreviews(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_AUTOPLAY) && NetflixSettings.isDisablePreviews()) {
            return true;
        }
        return original;
    }

    public static boolean shouldAllowNextEpisode(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_AUTOPLAY) && NetflixSettings.isDisableNextEpisode()) {
            return false;
        }
        return original;
    }

    public static float getHoldPlaybackSpeed(float original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_HOLD_SPEED)) {
            return NetflixSettings.getHoldSpeedFloat();
        }
        return original;
    }

    public static float getMaxPlaybackSpeedCap(float originalMax) {
        float cap = originalMax;
        if (NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_HOLD_SPEED)) {
            cap = Math.max(cap, NetflixSettings.getHoldSpeedFloat());
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) {
            cap = Math.max(cap, Math.max(NetflixSettings.getPersistentSpeedFloat(), NetflixSettings.getSpeedSliderMaxFloat()));
        }
        return cap;
    }

    public static float getSpeedSliderMax(float originalMax) {
        if (NetflixSettings.isActive(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) {
            return Math.max(originalMax, NetflixSettings.getSpeedSliderMaxFloat());
        }
        return originalMax;
    }

    public static int getSpeedSliderSteps(int originalSteps) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) {
            return originalSteps;
        }
        float max = getSpeedSliderMax(1.5f);
        int intervals = Math.round((max - 0.5f) / 0.25f);
        return Math.max(originalSteps, intervals - 1);
    }

    public static void onUserSelectedPlaybackSpeed(float speed) {
        if (speed >= 0.5f && speed <= 3.0f) {
            int x100 = Math.round(speed * 100.0f);
            NetflixSettings.setPersistentSpeedX100(x100);
            NetflixLogger.info("Saved playback speed preference: " + (x100 / 100.0f) + "x");
        }
    }

    public static void applyPersistentSpeedIfNeeded(Object session, boolean playWhenReady, String setMethodName, String getMethodName) {
        if (session != null && setMethodName != null && !setMethodName.isEmpty()) {
            activePlaybackSessionRef = new WeakReference<>(session);
            activeSpeedSetMethod = setMethodName;
        }
        if (!playWhenReady || session == null || !NetflixSettings.isActive(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED)) {
            return;
        }
        try {
            float target = NetflixSettings.getPersistentSpeedFloat();
            if (target < 0.5f || target > 3.0f || Math.abs(target - 1.0f) < 0.01f) {
                return;
            }
            float current = 1.0f;
            if (getMethodName != null && !getMethodName.isEmpty()) {
                Method gm = findCachedPublicMethod(session.getClass(), getMethodName);
                if (gm != null) {
                    Object r = gm.invoke(session);
                    if (r instanceof Float) {
                        current = (Float) r;
                    }
                }
            }
            if (Math.abs(current - 1.0f) > 0.02f) {
                return;
            }
            Method sm = findCachedPublicMethod(session.getClass(), setMethodName, float.class);
            if (sm == null) {
                return;
            }
            sm.invoke(session, target);
            String sig = "speed:" + target;
            if (!sig.equals(lastSpeedApplyLog)) {
                lastSpeedApplyLog = sig;
                NetflixLogger.info("Applied persistent playback speed: " + target + "x");
            }
        } catch (Throwable t) {
            NetflixLogger.error("applyPersistentSpeedIfNeeded failed", t);
        }
    }

    private static final java.util.concurrent.ConcurrentHashMap<String, Method> REFLECT_METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static Method findCachedPublicMethod(Class<?> cls, String name, Class<?>... params) {
        if (cls == null || name == null || name.isEmpty()) {
            return null;
        }
        StringBuilder key = new StringBuilder(cls.getName()).append('#').append(name);
        for (Class<?> p : params) {
            key.append(':').append(p.getName());
        }
        String cacheKey = key.toString();
        Method cached = REFLECT_METHOD_CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }
        try {
            Method resolved = cls.getMethod(name, params);
            Method prev = REFLECT_METHOD_CACHE.putIfAbsent(cacheKey, resolved);
            return prev != null ? prev : resolved;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Applies a new playback speed immediately on the active session (if live) and persists it. */
    public static boolean applyLivePlaybackSpeed(float speed) {
        if (speed < 0.5f || speed > 3.0f) {
            return false;
        }
        onUserSelectedPlaybackSpeed(speed);
        WeakReference<Object> ref = activePlaybackSessionRef;
        Object session = ref != null ? ref.get() : null;
        String methodName = activeSpeedSetMethod;
        if (session == null || methodName == null || methodName.isEmpty()) {
            return false;
        }
        try {
            Method sm = findCachedPublicMethod(session.getClass(), methodName, float.class);
            if (sm == null) {
                return false;
            }
            sm.invoke(session, speed);
            NetflixLogger.info("Applied live playback speed: " + speed + "x");
            return true;
        } catch (Throwable t) {
            NetflixLogger.warn("applyLivePlaybackSpeed fallback to saved: " + t.getMessage());
            return false;
        }
    }

    /** Registers a structural BottomTab browse Activity class name for Double-Back Exit detection. */
    public static void registerBrowseActivityClass(String className) {
        if (className != null && !className.isEmpty()) {
            REGISTERED_BROWSE_ACTIVITIES.add(className);
        }
    }

    static boolean isBrowseExitCandidate(Activity activity) {
        if (activity == null) return false;
        if (NetflixLifecycleController.isPlayerActivity(activity)
                || activity instanceof NetflixSettingsActivity
                || activity instanceof HiddenCategoriesActivity
                || activity instanceof SurpriseMeActivity) {
            return false;
        }
        String name = activity.getClass().getName();
        if (name.contains("Settings") || name.contains("Login") || name.contains("ProfileSelection")) {
            return false;
        }
        if (REGISTERED_BROWSE_ACTIVITIES.contains(name)
                || name.contains("HomeActivity")
                || name.contains("MainActivity")) {
            return true;
        }
        try {
            return activity.isTaskRoot();
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasSupportFragmentBackStack(Object fm, int depth) {
        if (fm == null || depth > 4) return false;
        try {
            Method countMethod = findCachedPublicMethod(fm.getClass(), "getBackStackEntryCount");
            if (countMethod != null) {
                Object cnt = countMethod.invoke(fm);
                if (cnt instanceof Integer && ((Integer) cnt) > 0) return true;
            }
            Method fragsMethod = findCachedPublicMethod(fm.getClass(), "getFragments");
            Object frags = fragsMethod != null ? fragsMethod.invoke(fm) : null;
            if (frags instanceof List) {
                for (Object f : (List<?>) frags) {
                    if (f == null) continue;
                    try {
                        Method visMethod = findCachedPublicMethod(f.getClass(), "isVisible");
                        Object visible = visMethod != null ? visMethod.invoke(f) : null;
                        if (!Boolean.TRUE.equals(visible)) continue;
                        Method childFmMethod = findCachedPublicMethod(f.getClass(), "getChildFragmentManager");
                        Object childFm = childFmMethod != null ? childFmMethod.invoke(f) : null;
                        if (hasSupportFragmentBackStack(childFm, depth + 1)) return true;
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static boolean hasEnabledOnBackPressedCallback(Activity activity) {
        if (activity == null) return false;
        try {
            Class<?> cls = activity.getClass();
            Method m = BACK_DISPATCHER_METHOD_CACHE.get(cls);
            if (m == null && !BACK_DISPATCHER_METHOD_CACHE.containsKey(cls)) {
                try { m = cls.getMethod("getOnBackPressedDispatcher"); } catch (NoSuchMethodException ignored) { m = null; }
                if (m != null) BACK_DISPATCHER_METHOD_CACHE.put(cls, m);
            }
            if (m != null) {
                Object disp = m.invoke(activity);
                if (disp != null) {
                    Method hasEnabled = findCachedPublicMethod(disp.getClass(), "hasEnabledCallbacks");
                    Object has = hasEnabled != null ? hasEnabled.invoke(disp) : null;
                    if (Boolean.TRUE.equals(has)) return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    static boolean hasOpenFragmentBackStack(Activity activity) {
        if (activity == null) return false;
        try {
            if (activity.getFragmentManager() != null
                    && activity.getFragmentManager().getBackStackEntryCount() > 0) {
                return true;
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> cls = activity.getClass();
            Method m = SUPPORT_FM_METHOD_CACHE.get(cls);
            if (m == null && !SUPPORT_FM_METHOD_CACHE.containsKey(cls)) {
                try {
                    m = cls.getMethod("getSupportFragmentManager");
                } catch (NoSuchMethodException ignored) {
                    m = null;
                }
                if (m != null) {
                    SUPPORT_FM_METHOD_CACHE.put(cls, m);
                }
            }
            if (m != null) {
                Object fm = m.invoke(activity);
                if (hasSupportFragmentBackStack(fm, 0)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    static boolean hasActiveNavigationHandler(Activity activity) {
        if (activity == null) return false;
        try {
            if (!activity.isTaskRoot()) return true;
        } catch (Throwable ignored) {}
        return hasOpenFragmentBackStack(activity) || hasEnabledOnBackPressedCallback(activity);
    }

    public static boolean shouldConsumeBackExit(Activity activity) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.DOUBLE_BACK_EXIT)) {
            return false;
        }
        if (NetflixAppLock.isLocked()) {
            return true;
        }
        if (!isBrowseExitCandidate(activity) || hasActiveNavigationHandler(activity)) {
            return false;
        }
        long now = monotonicNowMs();
        if (allowExitUntilElapsedMs > 0L && now <= allowExitUntilElapsedMs) {
            return false;
        }
        if (lastBackPressElapsedMs > 0L && now - lastBackPressElapsedMs <= 2000L) {
            lastBackPressElapsedMs = 0L;
            allowExitUntilElapsedMs = now + 250L;
            return false;
        }
        lastBackPressElapsedMs = now;
        try {
            Toast.makeText(
                    activity,
                    NetflixI18n.t("Nhấn Quay lại lần nữa để thoát Netflix", "Press Back again to exit Netflix"),
                    Toast.LENGTH_SHORT
            ).show();
        } catch (Throwable ignored) {
        }
        return true;
    }

    static void resetBackExitForTest() {
        lastBackPressElapsedMs = 0L;
        allowExitUntilElapsedMs = 0L;
    }

    private static long monotonicNowMs() {
        try {
            long e = SystemClock.elapsedRealtime();
            if (e > 0L) return e;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    /** Pauses active playback cleanly when headphones disconnect (ACTION_AUDIO_BECOMING_NOISY). */
    public static void pausePlaybackForStudy() {
        WeakReference<Activity> playerRef = activePlayerRef;
        Activity player = playerRef != null ? playerRef.get() : null;
        boolean playerAlive = player != null && !player.isFinishing() && !player.isDestroyed();
        if (!playerAlive) {
            return;
        }
        Context app = NetflixSettings.getAppContext();
        if (app == null) {
            return;
        }
        try {
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                long t = monotonicNowMs();
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
            }
        } catch (Throwable ignored) {
        }
    }

    public static void pausePlaybackForNoisyOutput(Context ctx) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.AUTO_PAUSE_NOISY)) {
            return;
        }
        WeakReference<Activity> playerRef = activePlayerRef;
        Activity player = playerRef != null ? playerRef.get() : null;
        boolean playerAlive = player != null && !player.isFinishing() && !player.isDestroyed();
        WeakReference<Object> sessionRef = activePlaybackSessionRef;
        boolean sessionAlive = sessionRef != null && sessionRef.get() != null;
        if (!playerAlive && !sessionAlive) {
            return;
        }
        Context app = ctx != null ? ctx.getApplicationContext() : NetflixSettings.getAppContext();
        if (app == null) return;
        try {
            AudioManager am = (AudioManager) app.getSystemService(Context.AUDIO_SERVICE);
            if (am != null && (playerAlive || am.isMusicActive())) {
                long t = monotonicNowMs();
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
                am.dispatchMediaKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0));
                NetflixLogger.info("Audio output became noisy (headphones unplugged) -> dispatched MEDIA_PAUSE");
            }
        } catch (Throwable t) {
            NetflixLogger.warn("pausePlaybackForNoisyOutput skipped: " + t.getMessage());
        }
    }

    public static boolean shouldDisableContentAdvisory(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_CONTENT_ADVISORY)) {
            return true;
        }
        return original;
    }

    public static void onWatchCreditsCta(final Object onClickZeroArg) {
        if (consumeEndOfEpisodeSleepTimer()) {
            return;
        }
        if (onClickZeroArg == null || !NetflixSettings.isActive(NetflixPatchFeature.DISABLE_POST_PLAY_SHRINK)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastWatchCreditsAtMs < 2000L) {
            return;
        }
        lastWatchCreditsAtMs = now;
        try {
            final Method invoke = findZeroArgMethod(onClickZeroArg.getClass());
            if (invoke == null) {
                return;
            }
            invoke.setAccessible(true);
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invoke.invoke(onClickZeroArg);
                        NetflixLogger.info("Auto-expanded Watch Credits (disabled Post-Play shrink)");
                    } catch (Throwable t) {
                        NetflixLogger.error("onWatchCreditsCta invoke failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("onWatchCreditsCta error", t);
        }
    }

    public static int getSeekStepSeconds(int originalSeconds) {
        if (NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SEEK_STEP)) {
            return NetflixSettings.getSeekStepSeconds();
        }
        return originalSeconds;
    }

    public static boolean shouldKeepBrightness() {
        return NetflixSettings.isActive(NetflixPatchFeature.KEEP_BRIGHTNESS);
    }

    public static void onInterrupterCta(final Object onClickZeroArg) {
        if (onClickZeroArg == null || !NetflixSettings.isActive(NetflixPatchFeature.SKIP_STILL_WATCHING)) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastInterrupterAtMs < 1500L) {
            return;
        }
        lastInterrupterAtMs = now;
        try {
            final Method invoke = findZeroArgMethod(onClickZeroArg.getClass());
            if (invoke == null) {
                return;
            }
            invoke.setAccessible(true);
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        invoke.invoke(onClickZeroArg);
                        NetflixLogger.info("Auto-confirmed Still Watching interrupter");
                    } catch (Throwable t) {
                        NetflixLogger.error("Interrupter auto-confirm failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("onInterrupterCta error", t);
        }
    }

    // ---------------------------------------------------------------- Keep Screen Awake & Sleep Timer

    public static void onPlayerResume(Activity activity) {
        if (activity == null) {
            return;
        }
        activePlayerRef = new WeakReference<>(activity);
        applyPlayerKeepScreenAwake(activity);
        rescheduleSleepTimerIfNeeded();
    }

    public static void onPlayerPause(Activity activity) {
        // Keep weak ref in case user resumes, do not cancel sleep timer across brief pauses.
    }

    public static void onPlayerDestroy(Activity activity) {
        WeakReference<Activity> ref = activePlayerRef;
        if (ref != null && ref.get() == activity) {
            activePlayerRef = null;
        }
        if (activity != null) {
            try {
                Window w = activity.getWindow();
                if (w != null) {
                    synchronized (OWNED_KEEP_SCREEN_ON_WINDOWS) {
                        OWNED_KEEP_SCREEN_ON_WINDOWS.remove(w);
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        releaseAudioVolumeBoost();
    }

    static boolean shouldClearKeepScreenOn(boolean featureActive, boolean ownedByZaxor) {
        return !featureActive && ownedByZaxor;
    }

    public static void applyPlayerKeepScreenAwake(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            Window w = activity.getWindow();
            if (w == null) {
                return;
            }
            boolean want = NetflixSettings.isActive(NetflixPatchFeature.KEEP_SCREEN_AWAKE);
            if (want) {
                WindowManager.LayoutParams lp = w.getAttributes();
                int flags = lp != null ? lp.flags : 0;
                if ((flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
                    synchronized (OWNED_KEEP_SCREEN_ON_WINDOWS) {
                        OWNED_KEEP_SCREEN_ON_WINDOWS.add(w);
                    }
                    w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            } else {
                boolean owned;
                synchronized (OWNED_KEEP_SCREEN_ON_WINDOWS) {
                    owned = OWNED_KEEP_SCREEN_ON_WINDOWS.remove(w);
                }
                if (shouldClearKeepScreenOn(false, owned)) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void refreshActiveKeepScreenAwake() {
        WeakReference<Activity> ref = activePlayerRef;
        Activity act = ref != null ? ref.get() : null;
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            applyPlayerKeepScreenAwake(act);
        }
    }

    public static void startSleepTimer(int minutes) {
        if (minutes <= 0) {
            cancelSleepTimer();
            return;
        }
        int clamped = Math.min(240, minutes);
        sleepFadeGeneration++;
        sleepAtEndOfEpisode = false;
        sleepRemainingEpisodes = 0;
        restoreFadeVolumeIfNeeded();
        long delayMs = clamped * 60_000L;
        sleepTimerEndElapsedMs = monotonicNowMs() + delayMs;
        long endWallMs = System.currentTimeMillis() + delayMs;
        NetflixSettings.setSleepTimerMinutes(clamped);
        NetflixSettings.setSleepTimerEndMs(endWallMs);
        rescheduleSleepTimerIfNeeded();
        NetflixPlayerToolbox.refreshActivePlayerUi();
        NetflixLogger.info("Sleep timer started for " + clamped + " min");
    }

    public static void startSleepAtEndOfEpisode() {
        startSleepAfterEpisodes(1);
    }

    public static void startSleepAfterEpisodes(int episodeCount) {
        if (episodeCount <= 0) {
            cancelSleepTimer();
            return;
        }
        int clamped = Math.min(5, episodeCount);
        cancelSleepTimer();
        sleepAtEndOfEpisode = true;
        sleepRemainingEpisodes = clamped;
        NetflixPlayerToolbox.refreshActivePlayerUi();
        NetflixLogger.info("Sleep timer armed for " + clamped + " episode(s)");
    }

    public static int getSleepRemainingEpisodes() {
        return sleepAtEndOfEpisode ? Math.max(1, sleepRemainingEpisodes) : 0;
    }

    public static boolean isSleepAtEndOfEpisode() {
        return sleepAtEndOfEpisode && sleepRemainingEpisodes > 0;
    }

    public static boolean consumeEndOfEpisodeSleepTimer() {
        if (!sleepAtEndOfEpisode || sleepRemainingEpisodes <= 0) {
            return false;
        }
        if (sleepRemainingEpisodes > 1) {
            sleepRemainingEpisodes--;
            final int rem = sleepRemainingEpisodes;
            NetflixPlayerToolbox.refreshActivePlayerUi();
            Context ctx = NetflixSettings.getAppContext();
            if (ctx != null) {
                try {
                    Toast.makeText(ctx,
                            NetflixI18n.t("Hẹn giờ ngủ: còn " + rem + " tập nữa.",
                                    "Sleep Timer: " + rem + " episode(s) remaining."),
                            Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
            return false;
        }
        sleepAtEndOfEpisode = false;
        sleepRemainingEpisodes = 0;
        executeSleepStop();
        return true;
    }

    public static void extendSleepTimer(int deltaMinutes) {
        if (deltaMinutes <= 0) return;
        int cur = getSleepTimerRemainingMinutes();
        startSleepTimer(Math.min(240, cur + deltaMinutes));
    }

    public static void cancelSleepTimer() {
        sleepFadeGeneration++;
        sleepAtEndOfEpisode = false;
        sleepRemainingEpisodes = 0;
        sleepTimerEndElapsedMs = 0L;
        NetflixSettings.setSleepTimerMinutes(0);
        NetflixSettings.setSleepTimerEndMs(0L);
        Handler h = sleepHandler;
        Runnable r = sleepRunnable;
        if (h != null && r != null) {
            h.removeCallbacks(r);
        }
        Runnable fr = sleepFadeRunnable;
        if (h != null && fr != null) {
            h.removeCallbacks(fr);
        }
        sleepRunnable = null;
        sleepFadeRunnable = null;
        restoreFadeVolumeIfNeeded();
        NetflixPlayerToolbox.refreshActivePlayerUi();
        NetflixLogger.info("Sleep timer cancelled");
    }

    public static int getSleepTimerRemainingMinutes() {
        long rem = getSleepTimerRemainingMs();
        if (rem <= 0L) {
            return 0;
        }
        return (int) Math.max(1L, (rem + 59_999L) / 60_000L);
    }

    private static long getSleepTimerRemainingMs() {
        long mono = sleepTimerEndElapsedMs;
        if (mono > 0L) {
            return mono - monotonicNowMs();
        }
        long wallEnd = NetflixSettings.getSleepTimerEndMs();
        if (wallEnd <= 0L) {
            return 0L;
        }
        long rem = wallEnd - System.currentTimeMillis();
        if (rem > 0L) {
            sleepTimerEndElapsedMs = monotonicNowMs() + rem;
        }
        return rem;
    }

    private static void rescheduleSleepTimerIfNeeded() {
        long delay = getSleepTimerRemainingMs();
        if (delay <= 0L) {
            if (NetflixSettings.getSleepTimerEndMs() > 0L || sleepTimerEndElapsedMs > 0L) {
                executeSleepStop();
            }
            return;
        }
        try {
            if (sleepHandler == null) {
                sleepHandler = new Handler(Looper.getMainLooper());
            }
        } catch (Throwable ignored) {
            return;
        }
        if (sleepRunnable != null) {
            sleepHandler.removeCallbacks(sleepRunnable);
        }
        if (sleepFadeRunnable != null) {
            sleepHandler.removeCallbacks(sleepFadeRunnable);
        }
        sleepRunnable = new Runnable() {
            @Override
            public void run() {
                executeSleepStop();
            }
        };
        sleepHandler.postDelayed(sleepRunnable, delay);
        if (delay > 32_000L) {
            sleepFadeRunnable = new Runnable() {
                @Override
                public void run() {
                    beginSmoothSleepFadeOut();
                }
            };
            sleepHandler.postDelayed(sleepFadeRunnable, delay - 30_000L);
        }
    }

    private static void beginSmoothSleepFadeOut() {
        final Context ctx = NetflixSettings.getAppContext();
        if (ctx == null || sleepHandler == null) return;
        try {
            final AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            final int orig = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            if (orig <= 1) return;
            if (sleepFadeOriginalVolume < 0) {
                sleepFadeOriginalVolume = orig;
            }
            final int gen = ++sleepFadeGeneration;
            final int steps = 5;
            for (int step = 1; step <= steps; step++) {
                final int targetVol = Math.max(0, Math.round(orig * (1.0f - (step / (float) steps))));
                sleepHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (sleepFadeGeneration != gen || sleepTimerEndElapsedMs <= 0L) return;
                        try {
                            am.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0);
                        } catch (Throwable ignored) {
                        }
                    }
                }, step * 5_500L);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void restoreFadeVolumeIfNeeded() {
        final int orig = sleepFadeOriginalVolume;
        if (orig < 0) return;
        sleepFadeOriginalVolume = -1;
        Context ctx = NetflixSettings.getAppContext();
        if (ctx == null) return;
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, orig, 0);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void executeSleepStop() {
        sleepFadeGeneration++;
        sleepAtEndOfEpisode = false;
        sleepRemainingEpisodes = 0;
        sleepTimerEndElapsedMs = 0L;
        NetflixSettings.setSleepTimerMinutes(0);
        NetflixSettings.setSleepTimerEndMs(0L);
        final int volumeToRestore = sleepFadeOriginalVolume;
        sleepFadeOriginalVolume = -1;
        try {
            final Context ctx = NetflixSettings.getAppContext();
            if (ctx != null) {
                final AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
                }
            }
            WeakReference<Activity> ref = activePlayerRef;
            Activity act = ref == null ? null : ref.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                act.finish();
            }
            if (volumeToRestore >= 0 && ctx != null && sleepHandler != null) {
                sleepHandler.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                            if (am != null) {
                                am.setStreamVolume(AudioManager.STREAM_MUSIC, volumeToRestore, 0);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }, 1500L);
            }
            if (ctx != null) {
                Toast.makeText(
                        ctx,
                        NetflixI18n.t("Hẹn giờ ngủ Zaxor: Đã dừng phát.", "Zaxor Sleep Timer: Playback stopped."),
                        Toast.LENGTH_LONG
                ).show();
            }
            NetflixPlayerToolbox.refreshActivePlayerUi();
            NetflixLogger.info("Sleep timer triggered; playback stopped");
        } catch (Throwable t) {
            NetflixLogger.error("Sleep timer execution failed", t);
        }
    }

    // ---------------------------------------------------------------- Ads & Declutter Hooks

    @SuppressWarnings("rawtypes")
    public static List filterAdBreaks(List original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.SKIP_ADS)) {
            if (original != null && !original.isEmpty()) {
                NetflixSettings.incrementAdsSkipped();
            }
            return Collections.emptyList();
        }
        return original;
    }

    public static boolean shouldHidePauseAds() {
        return NetflixSettings.isActive(NetflixPatchFeature.HIDE_PAUSE_ADS);
    }

    /** Secondary runtime view-hierarchy guard ensuring V2 pause-ad containers stay hidden if mounted. */
    public static void suppressPauseAdViewsIfPresent(View root) {
        if (root == null || !shouldHidePauseAds()) return;
        scanAndHidePauseAdViews(root, 0);
    }

    private static void scanAndHidePauseAdViews(View view, int depth) {
        if (view == null || depth > 12 || view.getVisibility() == View.GONE) return;
        String cls = view.getClass().getName().toLowerCase(Locale.US);
        if (cls.contains("pauseads") || cls.contains("pausead")) {
            view.setVisibility(View.GONE);
            return;
        }
        int id = view.getId();
        if (id != View.NO_ID && id != 0) {
            try {
                String entry = view.getResources().getResourceEntryName(id).toLowerCase(Locale.US);
                if (entry.contains("pause_ad") || entry.contains("pauseads")) {
                    view.setVisibility(View.GONE);
                    return;
                }
            } catch (Throwable ignored) {}
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int count = Math.min(vg.getChildCount(), 40);
            for (int i = 0; i < count; i++) {
                scanAndHidePauseAdViews(vg.getChildAt(i), depth + 1);
            }
        }
    }

    public static boolean isNavTabVisible(String tabKey, boolean original) {
        if (!original) {
            return false;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.REMOVE_NAV_TABS) || tabKey == null) {
            return true;
        }
        if ("clips".equals(tabKey) && NetflixSettings.isHideTabClips()) {
            return false;
        }
        if ("upnext".equals(tabKey) && NetflixSettings.isHideTabUpNext()) {
            return false;
        }
        if ("search".equals(tabKey) && NetflixSettings.isHideTabSearch()) {
            return false;
        }
        if ("mynetflix".equals(tabKey) && NetflixSettings.isHideTabMyNetflix()) {
            return false;
        }
        if ("games".equals(tabKey) && NetflixSettings.isHideTabGames()) {
            return false;
        }
        return true;
    }

    @SuppressWarnings("rawtypes")
    public static List filterHomeRows(List rows) {
        boolean hideGames = NetflixSettings.isActive(NetflixPatchFeature.HIDE_GAMES_ROWS);
        boolean declutter = NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED);
        boolean pinMyList = NetflixSettings.isActive(NetflixPatchFeature.PIN_MY_LIST_TOP);
        if (rows == null || rows.isEmpty() || (!hideGames && !declutter && !pinMyList)) {
            return rows;
        }
        try {
            ArrayList<Object> pinned = pinMyList ? new ArrayList<>(rows.size()) : null;
            ArrayList<Object> filtered = new ArrayList<>(rows.size());
            for (Object item : rows) {
                if (item == null) {
                    continue;
                }
                String lower = extractRowTypeDescriptor(item);
                if (hideGames && isGamesRowText(lower)) {
                    continue;
                }
                if (declutter && (isDeclutteredRowText(lower) || isBlacklistedHomeItem(item, lower))) {
                    continue;
                }
                if (pinned != null && (lower.contains("mylist") || lower.contains("my_list")
                        || lower.contains("continuewatching") || lower.contains("continue_watching"))) {
                    pinned.add(item);
                } else {
                    filtered.add(item);
                }
            }
            if (pinned != null && !pinned.isEmpty()) {
                pinned.addAll(filtered);
                filtered = pinned;
            }
            if (filtered.size() != rows.size()) {
                String sig = rows.size() + "->" + filtered.size();
                if (!sig.equals(lastHomeFilterLog)) {
                    lastHomeFilterLog = sig;
                    NetflixLogger.info("Filtered Home rows: " + sig);
                }
            }
            return filtered;
        } catch (Throwable t) {
            NetflixLogger.error("filterHomeRows failed", t);
            return rows;
        }
    }

    public static boolean shouldHideHomeRow(Object item) {
        if (item == null) {
            return false;
        }
        boolean hideGames = NetflixSettings.isActive(NetflixPatchFeature.HIDE_GAMES_ROWS);
        boolean declutter = NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED);
        if (!hideGames && !declutter) {
            return false;
        }
        try {
            String lower = extractRowTypeDescriptor(item);
            boolean hide = (hideGames && isGamesRowText(lower))
                    || (declutter && (isDeclutteredRowText(lower) || isBlacklistedHomeItem(item, lower)));
            if (hide) {
                String sig = "hide:" + lower;
                if (!sig.equals(lastHomeFilterLog)) {
                    lastHomeFilterLog = sig;
                    NetflixLogger.info("Hidden Home row: " + lower);
                }
            }
            return hide;
        } catch (Throwable t) {
            NetflixLogger.error("shouldHideHomeRow failed", t);
            return false;
        }
    }

    public static boolean shouldShowBillboard(boolean original) {
        if (!original) {
            return false;
        }
        return !(NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED)
                && NetflixSettings.isHideBillboard());
    }

    /**
     * Filters Netflix 9.95+ Compose Pinot Home sections (PinotSectionServerElement) by classifying
     * their embedded GraphQL section fragment via GraphQLLomoOnDepp's own static row-type classifier.
     * Non-section Pinot nodes (PinotPageData, individual movie cards) have no section fragment and
     * always return {@code false} so pagination and movie cards are never disturbed.
     */
    public static boolean shouldHidePinotSection(Object pinotNode) {
        if (pinotNode == null) {
            return false;
        }
        boolean hideGames = NetflixSettings.isActive(NetflixPatchFeature.HIDE_GAMES_ROWS);
        boolean declutter = NetflixSettings.isActive(NetflixPatchFeature.DECLUTTER_HOME_FEED);
        if (!hideGames && !declutter) {
            return false;
        }
        try {
            Object fragment = extractPinotSectionFragment(pinotNode);
            if (fragment == null) {
                return declutter && NetflixHomeFeedGuard.shouldHidePinotEntityNode(pinotNode);
            }
            Method classifier = pinotClassifyMethod;
            if (classifier == null) {
                return false;
            }
            Object rawEnum = classifier.invoke(null, fragment);
            if (!(rawEnum instanceof Enum<?>)) {
                return false;
            }
            Enum<?> typeEnum = (Enum<?>) rawEnum;
            String name = typeEnum.name().toLowerCase(Locale.US);
            String strVal = readEnumStringField(typeEnum);
            String lower = (strVal != null && !strVal.isEmpty())
                    ? (name + " " + strVal.toLowerCase(Locale.US))
                    : name;
            boolean hide = (hideGames && isGamesRowText(lower))
                    || (declutter && (isDeclutteredRowText(lower) || isBlacklistedHomeItem(pinotNode, lower)));
            if (hide) {
                String sig = "pinot:" + lower;
                if (!sig.equals(lastHomeFilterLog)) {
                    lastHomeFilterLog = sig;
                    NetflixLogger.info("Hidden Pinot Home section: " + lower);
                }
            }
            return hide;
        } catch (Throwable t) {
            NetflixLogger.error("shouldHidePinotSection failed", t);
            return false;
        }
    }

    private static void ensurePinotClassifier() {
        if (pinotClassifierResolved) {
            return;
        }
        synchronized (NetflixRuntime.class) {
            if (pinotClassifierResolved) {
                return;
            }
            try {
                Class<?> outer = AuroraReflectCache.findClass(
                        "com.netflix.mediaclient.ui.home.impl.repository.graphql.transformers.depp.GraphQLLomoOnDepp");
                if (outer == null) {
                    return;
                }
                for (Class<?> inner : outer.getDeclaredClasses()) {
                    for (Method m : inner.getDeclaredMethods()) {
                        if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                            continue;
                        }
                        Class<?>[] params = m.getParameterTypes();
                        if (params.length != 1) {
                            continue;
                        }
                        if (isLoMoTypeEnumClass(m.getReturnType())) {
                            m.setAccessible(true);
                            pinotClassifyMethod = m;
                            pinotFragmentClass = params[0];
                            break;
                        }
                    }
                    if (pinotClassifyMethod != null) {
                        break;
                    }
                }
            } catch (Throwable t) {
                NetflixLogger.warn("ensurePinotClassifier unavailable: " + t.getMessage());
            } finally {
                pinotClassifierResolved = true;
            }
        }
    }

    private static Object extractPinotSectionFragment(Object node) {
        ensurePinotClassifier();
        Class<?> fragCls = pinotFragmentClass;
        if (fragCls == null || node == null) {
            return null;
        }
        Class<?> nodeCls = node.getClass();
        if (Boolean.TRUE.equals(PINOT_NO_FRAGMENT_CACHE.get(nodeCls))) {
            return null;
        }
        Field cached = PINOT_FRAGMENT_FIELD_CACHE.get(nodeCls);
        if (cached != null) {
            try {
                Object val = cached.get(node);
                return fragCls.isInstance(val) ? val : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        boolean anyAssignable = false;
        Class<?> cur = nodeCls;
        while (cur != null && cur != Object.class) {
            for (Field f : cur.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                if (f.getType().isAssignableFrom(fragCls)) {
                    anyAssignable = true;
                    try {
                        f.setAccessible(true);
                        Object val = f.get(node);
                        if (fragCls.isInstance(val)) {
                            PINOT_FRAGMENT_FIELD_CACHE.put(nodeCls, f);
                            return val;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            cur = cur.getSuperclass();
        }
        if (!anyAssignable) {
            PINOT_NO_FRAGMENT_CACHE.put(nodeCls, Boolean.TRUE);
        }
        return null;
    }

    private static boolean isLoMoTypeEnumClass(Class<?> rt) {
        if (rt == null || !rt.isEnum()) {
            return false;
        }
        Object[] constants = rt.getEnumConstants();
        if (constants == null || constants.length < 5) {
            return false;
        }
        boolean hasBillboard = false;
        boolean hasStandard = false;
        for (Object c : constants) {
            String cn = ((Enum<?>) c).name();
            if ("BILLBOARD".equals(cn)) {
                hasBillboard = true;
            } else if ("STANDARD".equals(cn)) {
                hasStandard = true;
            }
        }
        return hasBillboard && hasStandard;
    }

    private static String extractRowTypeDescriptor(Object item) {
        try {
            Object lomo = unwrapLoMo(item);
            if (lomo != null) {
                Enum<?> typeEnum = resolveLoMoTypeEnum(lomo);
                if (typeEnum != null) {
                    String name = typeEnum.name().toLowerCase(Locale.US);
                    String strVal = readEnumStringField(typeEnum);
                    if (strVal != null && !strVal.isEmpty()) {
                        return name + " " + strVal.toLowerCase(Locale.US);
                    }
                    return name;
                }
            }
        } catch (Throwable ignored) {
        }
        return safeLower(item);
    }

    private static Object unwrapLoMo(Object item) {
        if (item == null) {
            return null;
        }
        if (isLoMoType(item.getClass())) {
            return item;
        }
        Class<?> cls = item.getClass();
        Field cached = LOMO_WRAPPER_FIELD_CACHE.get(cls);
        if (cached != null) {
            try {
                return cached.get(item);
            } catch (Throwable ignored) {
                return null;
            }
        }
        for (Field f : cls.getDeclaredFields()) {
            if (isLoMoType(f.getType())) {
                try {
                    f.setAccessible(true);
                    LOMO_WRAPPER_FIELD_CACHE.put(cls, f);
                    return f.get(item);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static boolean isLoMoType(Class<?> cls) {
        if (cls == null) {
            return false;
        }
        String n = cls.getName();
        if (n.endsWith(".LoMo") || n.contains("GraphQLLomoOnDepp") || n.contains("GraphQLLoMo")) {
            return true;
        }
        for (Class<?> iface : cls.getInterfaces()) {
            if (iface.getName().endsWith(".LoMo")) {
                return true;
            }
        }
        return false;
    }

    private static Enum<?> resolveLoMoTypeEnum(Object lomo) {
        Class<?> cls = lomo.getClass();
        Method cached = LOMO_TYPE_METHOD_CACHE.get(cls);
        if (cached != null) {
            try {
                Object r = cached.invoke(lomo);
                return r instanceof Enum ? (Enum<?>) r : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        for (Method m : cls.getMethods()) {
            if (m.getParameterTypes().length != 0) {
                continue;
            }
            Class<?> rt = m.getReturnType();
            if (!rt.isEnum()) {
                continue;
            }
            Object[] constants = rt.getEnumConstants();
            if (constants == null || constants.length < 5) {
                continue;
            }
            boolean hasBillboard = false;
            boolean hasStandard = false;
            for (Object c : constants) {
                String cn = ((Enum<?>) c).name();
                if ("BILLBOARD".equals(cn)) {
                    hasBillboard = true;
                } else if ("STANDARD".equals(cn)) {
                    hasStandard = true;
                }
            }
            if (hasBillboard && hasStandard) {
                try {
                    m.setAccessible(true);
                    LOMO_TYPE_METHOD_CACHE.put(cls, m);
                    Object r = m.invoke(lomo);
                    return r instanceof Enum ? (Enum<?>) r : null;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static String readEnumStringField(Enum<?> e) {
        Class<?> cls = e.getDeclaringClass();
        Field cached = ENUM_STRING_FIELD_CACHE.get(cls);
        if (cached != null) {
            try {
                Object v = cached.get(e);
                return v instanceof String ? (String) v : null;
            } catch (Throwable ignored) {
                return null;
            }
        }
        for (Field f : cls.getDeclaredFields()) {
            if (f.getType() == String.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                try {
                    f.setAccessible(true);
                    ENUM_STRING_FIELD_CACHE.put(cls, f);
                    Object v = f.get(e);
                    return v instanceof String ? (String) v : null;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static String safeLower(Object item) {
        try {
            String s = item.toString();
            return s == null ? "" : s.toLowerCase(Locale.US);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static boolean isGamesRowText(String lower) {
        return lower.contains("gamesbillboard")
                || lower.contains("game_billboard")
                || lower.contains("populargames")
                || lower.contains("popular_games")
                || lower.contains("toptengames")
                || lower.contains("top_ten_games")
                || lower.contains("gamesgenre")
                || lower.contains("editorial_games")
                || lower.contains("gamestrailer")
                || lower.contains("games_trailers")
                || lower.contains("gameidentity")
                || lower.contains("game_identity")
                || lower.contains("configbased_gamesplaylist")
                || lower.contains("my_games")
                || lower.contains("configbased_ipbasedgames")
                || lower.contains("recentlyreleasedgames")
                || lower.contains("graphqldefaultgamesui")
                || lower.contains("default_games")
                || lower.contains("gamecontentupdate")
                || lower.contains("game_content_update")
                || lower.contains("readytoplay")
                || lower.contains("ready_to_play");
    }

    private static boolean isDeclutteredRowText(String lower) {
        if (isGamesRowText(lower)) {
            return false;
        }
        if (NetflixSettings.isHideBillboard()
                && (lower.equals("billboard") || lower.startsWith("billboard ")
                || lower.contains("=billboard") || lower.contains("type=billboard")
                || lower.contains("billboard,") || lower.contains("billboard)"))) {
            return true;
        }
        if (NetflixSettings.isHideComingSoon()
                && (lower.contains("comingsoon") || lower.contains("reminders")
                || lower.contains("trailers") || lower.contains("contentpreview"))) {
            return true;
        }
        if (NetflixSettings.isHideTopTen()
                && (lower.contains("mostwatched") || lower.contains("topten")
                || lower.equals("top_ten") || lower.startsWith("top_ten "))) {
            return true;
        }
        if (NetflixSettings.isHideTrendingClips()
                && NetflixHomeFeedGuard.isExpandedClipsRowText(lower)) {
            return true;
        }
        if (NetflixSettings.isHidePodcasts()
                && NetflixHomeFeedGuard.isPodcastRowText(lower)) {
            return true;
        }
        return false;
    }

    private static boolean isBlacklistedHomeItem(Object item, String lowerType) {
        String bl = NetflixSettings.getHomeBlacklistKeywords();
        if (bl == null || bl.trim().isEmpty()) {
            return false;
        }
        if (lowerType != null && (lowerType.contains("continuewatching") || lowerType.contains("continue_watching")
                || lowerType.contains("mylist") || lowerType.contains("my_list"))) {
            return false;
        }
        String title = NetflixHomeFeedGuard.extractRowTitleSafe(item);
        return NetflixHomeFeedGuard.matchesBlacklist(title, bl);
    }

    // ---------------------------------------------------------------- Wave 2: Codecs, Offline, Gestures & Screenshots

    public static boolean shouldEnableAv1(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CODECS_HDR) && NetflixSettings.isForceAv1()) {
            return true;
        }
        return original;
    }

    public static boolean shouldEnableHdr10(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CODECS_HDR)) {
            if (NetflixSettings.isForceSdr()) {
                return false;
            }
            if (NetflixSettings.isForceHdr10()) {
                return true;
            }
        }
        return original;
    }

    public static boolean shouldEnableDolbyVision(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CODECS_HDR)) {
            if (NetflixSettings.isForceSdr()) {
                return false;
            }
            if (NetflixSettings.isForceDolbyVision()) {
                return true;
            }
        }
        return original;
    }

    public static boolean shouldEnableAv1Hdr10Plus(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CODECS_HDR)) {
            if (NetflixSettings.isForceSdr()) {
                return false;
            }
            if (NetflixSettings.isForceAv1Hdr10Plus()) {
                return true;
            }
        }
        return original;
    }

    public static boolean shouldEnableMultiChannelOffline(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS) && NetflixSettings.isOfflineMultiChannel()) {
            return true;
        }
        return original;
    }

    public static boolean shouldDisableOfflineFeature(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.OFFLINE_DOWNLOAD_TWEAKS) && NetflixSettings.isOfflineForceEnable()) {
            return false;
        }
        return original;
    }

    public static boolean onPlayerTouchEvent(Activity activity, MotionEvent ev) {
        return NetflixPlayerGestures.onTouchEvent(activity, ev);
    }

    /**
     * Injects a sleek native "Netflix X0R" entry card directly at the top of Netflix's App Settings screen
     * using pure Android SDK View APIs (100% immune to R8 renaming of androidx.preference methods).
     */
    public static void attachSettingsBanner(final View rootView) {
        if (!(rootView instanceof ViewGroup)) {
            return;
        }
        try {
            final ViewGroup group = (ViewGroup) rootView;
            if (group.findViewWithTag("zaxor_netflix_settings_banner") != null) {
                return;
            }
            final Context ctx = group.getContext();
            if (ctx == null) {
                return;
            }
            NetflixSettings.init(ctx);
            float d = ctx.getResources().getDisplayMetrics().density;
            boolean vi = NetflixI18n.isVietnamese();
            int active = 0;
            for (NetflixPatchFeature f : NetflixPatchFeature.values()) {
                if (NetflixSettings.isActive(f)) active++;
            }
            String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                    vi, active, NetflixSettings.isPaused());
            app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                    new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                            "Netflix X0R",
                            sub,
                            "CINEMA",
                            0xFFE50914,
                            0xFFB91C1C,
                            NetflixSettings.isPaused(),
                            new Runnable() {
                                @Override
                                public void run() {
                                    openSettings(ctx);
                                }
                            }
                    );
            View card = app.zaxor.aurora.AuroraExclusiveSettingsEntry.buildCard(ctx, spec);
            card.setTag("zaxor_netflix_settings_banner");

            if (group instanceof LinearLayout) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                group.addView(card, 0, lp);
            } else {
                FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.gravity = Gravity.TOP;
                if (group.getChildCount() > 0) {
                    View child0 = group.getChildAt(0);
                    child0.setPadding(
                            child0.getPaddingLeft(),
                            child0.getPaddingTop() + Math.round(74 * d),
                            child0.getPaddingRight(),
                            child0.getPaddingBottom());
                }
                group.addView(card, lp);
            }
            NetflixLogger.info("Attached Netflix X0R banner to App Settings");
        } catch (Throwable t) {
            NetflixLogger.error("attachSettingsBanner failed", t);
        }
    }

    /**
     * Attaches an always-visible bottom action bar + top-right X0R chip on Netflix's App Settings Activity
     * (works for both Jetpack Compose App Settings on 9.95.0+ and legacy PreferenceFragment).
     */
    public static void attachSettingsActivityOverlay(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            NetflixSettings.init(activity);
            final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) {
                return;
            }
            decor.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        View content = activity.findViewById(android.R.id.content);
                        if (!(content instanceof ViewGroup)) {
                            return;
                        }
                        ViewGroup root = (ViewGroup) content;
                        if (root.findViewWithTag("zaxor_settings_overlay_bar") != null) {
                            return;
                        }
                        float d = activity.getResources().getDisplayMetrics().density;
                        int padH = Math.round(16 * d);
                        int padV = Math.round(12 * d);

                        LinearLayout bar = new LinearLayout(activity);
                        bar.setTag("zaxor_settings_overlay_bar");
                        bar.setOrientation(LinearLayout.HORIZONTAL);
                        bar.setGravity(Gravity.CENTER_VERTICAL);
                        bar.setPadding(padH, padV, padH, padV);
                        bar.setElevation(12 * d);
                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(0xF2181818);
                        bg.setCornerRadius(16 * d);
                        bg.setStroke(Math.round(1.5f * d), 0xFFE50914);
                        bar.setBackground(bg);

                        LinearLayout textCol = new LinearLayout(activity);
                        textCol.setOrientation(LinearLayout.VERTICAL);
                        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                        TextView title = new TextView(activity);
                        title.setText("Netflix X0R  •  " + NetflixSettings.getAppliedCount() + NetflixI18n.t(" bản vá", " patches"));
                        title.setTextColor(Color.WHITE);
                        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                        title.setTypeface(Typeface.DEFAULT_BOLD);
                        textCol.addView(title);

                        TextView sub = new TextView(activity);
                        sub.setText(NetflixI18n.t(
                                "Bật/tắt tính năng • Thể loại ẩn • Hẹn giờ ngủ",
                                "Toggle features • Hidden Categories • Sleep Timer"));
                        sub.setTextColor(0xFFCCCCCC);
                        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        textCol.addView(sub);
                        bar.addView(textCol);

                        TextView pill = new TextView(activity);
                        pill.setText(NetflixI18n.t("MỞ", "OPEN"));
                        pill.setTextColor(Color.WHITE);
                        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        pill.setTypeface(Typeface.DEFAULT_BOLD);
                        pill.setPadding(Math.round(14 * d), Math.round(7 * d), Math.round(14 * d), Math.round(7 * d));
                        GradientDrawable pillBg = new GradientDrawable();
                        pillBg.setColor(0xFFE50914);
                        pillBg.setCornerRadius(18 * d);
                        pill.setBackground(pillBg);
                        bar.addView(pill);

                        bar.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openSettings(activity);
                            }
                        });

                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.gravity = Gravity.BOTTOM;
                        lp.setMargins(Math.round(14 * d), 0, Math.round(14 * d), Math.round(32 * d));
                        root.addView(bar, lp);
                        NetflixLogger.info("Attached Netflix X0R overlay bar to App Settings Activity");
                    } catch (Throwable t) {
                        NetflixLogger.error("attachSettingsActivityOverlay inner failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("attachSettingsActivityOverlay failed", t);
        }
    }

    /**
     * Attaches a compact floating "⚙ X0R" quick-settings pill on the My Netflix tab screen
     * so users can open Netflix X0R toggles in 1 tap without digging into App Settings.
     */
    private static volatile WeakReference<Activity> myNetflixHost = new WeakReference<>(null);

    static void refreshMyNetflixPill() {
        attachMyNetflixPill(myNetflixHost.get());
    }

    public static void attachMyNetflixPill(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            NetflixSettings.init(activity);
            final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
            if (decor == null) {
                return;
            }
            decor.post(new Runnable() {
                @Override
                public void run() {
                    try {
                        if (activity.isFinishing() || activity.isDestroyed()) {
                            return;
                        }
                        View content = activity.findViewById(android.R.id.content);
                        if (!(content instanceof ViewGroup)) {
                            return;
                        }
                        ViewGroup root = (ViewGroup) content;
                        myNetflixHost = new WeakReference<>(activity);
                        View existing = root.findViewWithTag("zaxor_my_netflix_pill");
                        if (!NetflixSettings.showMyNetflixPill()) {
                            if (existing != null) root.removeView(existing);
                            return;
                        }
                        if (existing != null) {
                            return;
                        }
                        float d = activity.getResources().getDisplayMetrics().density;

                        TextView pill = new TextView(activity);
                        pill.setTag("zaxor_my_netflix_pill");
                        pill.setText("⚙ X0R");
                        pill.setTextColor(Color.WHITE);
                        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                        pill.setTypeface(Typeface.DEFAULT_BOLD);
                        pill.setGravity(Gravity.CENTER);
                        pill.setPadding(Math.round(14 * d), Math.round(8 * d), Math.round(14 * d), Math.round(8 * d));
                        pill.setElevation(10 * d);
                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(0xE6E50914);
                        bg.setCornerRadius(20 * d);
                        bg.setStroke(Math.round(1 * d), 0x66FFFFFF);
                        pill.setBackground(bg);

                        pill.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                openSettings(activity);
                            }
                        });

                        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        lp.gravity = Gravity.BOTTOM | Gravity.END;
                        lp.setMargins(0, 0, Math.round(16 * d), Math.round(92 * d));
                        root.addView(pill, lp);
                        NetflixLogger.info("Attached Netflix X0R pill to My Netflix");
                    } catch (Throwable t) {
                        NetflixLogger.error("attachMyNetflixPill inner failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            NetflixLogger.error("attachMyNetflixPill failed", t);
        }
    }

    // ---------------------------------------------------------------- AMOLED Appearance Hooks

    public static void setViewBackgroundColor(View view, int color) {
        if (view == null) {
            return;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.AMOLED_DARK_THEME)) {
            color = remapAmoledColor(color);
        }
        view.setBackgroundColor(color);
    }

    public static void applyActivityAmoled(final Activity activity) {
        if (activity == null || !NetflixSettings.isActive(NetflixPatchFeature.AMOLED_DARK_THEME)) {
            return;
        }
        try {
            Window w = activity.getWindow();
            if (w != null) {
                final View decor = w.getDecorView();
                decor.setBackgroundColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
                w.setStatusBarColor(Color.BLACK);
                Runnable pass = new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (!activity.isFinishing() && !activity.isDestroyed()) {
                                remapViewTreeAmoled(decor, 0);
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                };
                decor.post(pass);
                decor.postDelayed(pass, 350L);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void remapViewTreeAmoled(View view, int depth) {
        if (view == null || depth > 14) {
            return;
        }
        Drawable bg = view.getBackground();
        if (bg instanceof ColorDrawable) {
            int orig = ((ColorDrawable) bg).getColor();
            int mapped = remapAmoledColor(orig);
            if (mapped != orig) {
                view.setBackgroundColor(mapped);
            }
        }
        if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            int n = vg.getChildCount();
            for (int i = 0; i < n; i++) {
                remapViewTreeAmoled(vg.getChildAt(i), depth + 1);
            }
        }
    }

    public static int remapAmoledColor(int color) {
        int rgb = color & 0x00FFFFFF;
        int alpha = color & 0xFF000000;
        if (alpha == 0) {
            return color;
        }
        if (rgb == 0x0F0F0F || rgb == 0x101010 || rgb == 0x121212 || rgb == 0x141414
                || rgb == 0x161616 || rgb == 0x181818 || rgb == 0x191919 || rgb == 0x1A1A1A
                || rgb == 0x1C1C1C || rgb == 0x1E1E1E || rgb == 0x1F1F1F) {
            return alpha; // #xx000000
        }
        if (rgb == 0x202020 || rgb == 0x222222 || rgb == 0x232323 || rgb == 0x242424
                || rgb == 0x262626 || rgb == 0x282828 || rgb == 0x2B2B2B) {
            return NetflixSettings.isAmoledElevated() ? (alpha | 0x0E0E0E) : alpha;
        }
        return color;
    }

    // ---------------------------------------------------------------- Privacy & Forced Update Hooks

    public static boolean shouldBlockTelemetry() {
        return NetflixSettings.isActive(NetflixPatchFeature.BLOCK_TELEMETRY);
    }

    public static boolean shouldReportRooted(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.BLOCK_TELEMETRY)) {
            return false;
        }
        return original;
    }

    public static boolean shouldBypassForcedUpdate() {
        return NetflixSettings.isActive(NetflixPatchFeature.BYPASS_FORCED_UPDATE);
    }

    public static String filterAndroidId(String original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isSpoofAndroidId()) {
            return "0000000000000000";
        }
        return original;
    }

    public static String filterSecureSetting(ContentResolver cr, String name) {
        if ("android_id".equals(name)
                && NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS)
                && NetflixSettings.isSpoofAndroidId()) {
            return "0000000000000000";
        }
        if (cr == null) {
            return null;
        }
        try {
            return Settings.Secure.getString(cr, name);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static boolean shouldSpoofWifi() {
        return NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isSpoofWifi();
    }

    public static boolean shouldHideVpn() {
        return NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideVpn();
    }

    public static String filterAdvertisingId(String original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isZeroAdId()) {
            return "00000000-0000-0000-0000-000000000000";
        }
        return original;
    }

    public static boolean shouldLimitAdTracking(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isZeroAdId()) {
            return true;
        }
        return original;
    }

    public static String filterLocalIp(String original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return null;
        }
        return original;
    }

    public static InetAddress filterLocalInetAddress(InetAddress original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return null;
        }
        return original;
    }

    public static int filterWifiNetworkId(int original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return -1;
        }
        return original;
    }

    public static String getWifiSsid(WifiInfo info) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return "<unknown ssid>";
        }
        return info == null ? "<unknown ssid>" : info.getSSID();
    }

    public static String filterCarrierString(String original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return NetflixSettings.getCustomCarrierName();
        }
        return original;
    }

    public static String getNetworkOperatorName(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return NetflixSettings.getCustomCarrierName();
        }
        try {
            return tm == null ? "" : tm.getNetworkOperatorName();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String getSimOperatorName(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return NetflixSettings.getCustomCarrierName();
        }
        try {
            return tm == null ? "" : tm.getSimOperatorName();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String getNetworkOperator(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return "";
        }
        try {
            return tm == null ? "" : tm.getNetworkOperator();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static String getSimOperator(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return "";
        }
        try {
            return tm == null ? "" : tm.getSimOperator();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static int getSimCarrierId(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return -1;
        }
        if (tm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return getSimCarrierIdApi28(tm);
        }
        return -1;
    }

    @TargetApi(Build.VERSION_CODES.P)
    private static int getSimCarrierIdApi28(TelephonyManager tm) {
        try {
            return tm.getSimCarrierId();
        } catch (Throwable ignored) {
            return -1;
        }
    }

    public static CharSequence getSimCarrierIdName(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return NetflixSettings.getCustomCarrierName();
        }
        if (tm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            return getSimCarrierIdNameApi28(tm);
        }
        return "";
    }

    @TargetApi(Build.VERSION_CODES.P)
    private static CharSequence getSimCarrierIdNameApi28(TelephonyManager tm) {
        try {
            return tm.getSimCarrierIdName();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static CharSequence getSubscriptionCarrierName(SubscriptionInfo info) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return NetflixSettings.getCustomCarrierName();
        }
        try {
            return info == null ? "" : info.getCarrierName();
        } catch (Throwable ignored) {
            return "";
        }
    }

    public static int getRestrictBackgroundStatus(ConnectivityManager cm) {
        if (shouldSpoofWifi()) {
            return ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED;
        }
        try {
            return cm == null ? ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED : cm.getRestrictBackgroundStatus();
        } catch (Throwable ignored) {
            return ConnectivityManager.RESTRICT_BACKGROUND_STATUS_DISABLED;
        }
    }

    public static boolean hasNetworkCapability(NetworkCapabilities caps, int capability) {
        if (caps == null) {
            return false;
        }
        if (capability == NetworkCapabilities.NET_CAPABILITY_NOT_VPN && shouldHideVpn()) {
            return true;
        }
        if (capability == NetworkCapabilities.NET_CAPABILITY_NOT_METERED && shouldSpoofWifi()) {
            return true;
        }
        try {
            return caps.hasCapability(capability);
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Direct replacement for {@link NetworkCapabilities#hasTransport(int)} handling all registers
     * (including {@code v16+}) and both constant and dynamic transport type arguments.
     */
    public static boolean hasNetworkTransport(NetworkCapabilities caps, int transportType) {
        boolean raw = false;
        if (caps != null) {
            try {
                raw = caps.hasTransport(transportType);
            } catch (Throwable ignored) {
                raw = false;
            }
        }
        return evaluateNetworkTransport(transportType, raw, shouldHideVpn(), shouldSpoofWifi());
    }

    /** Pure deterministic transport policy evaluator (unit-tested on JVM). */
    static boolean evaluateNetworkTransport(
            int transportType,
            boolean rawHasTransport,
            boolean hideVpn,
            boolean spoofWifi
    ) {
        if (transportType == NetworkCapabilities.TRANSPORT_VPN) {
            return rawHasTransport && !hideVpn;
        }
        if (transportType == NetworkCapabilities.TRANSPORT_WIFI) {
            return rawHasTransport || spoofWifi;
        }
        if (transportType == NetworkCapabilities.TRANSPORT_CELLULAR) {
            return rawHasTransport && !spoofWifi;
        }
        return rawHasTransport;
    }

    public static int filterForcedUpdateInt(int original) {
        return shouldBypassForcedUpdate() ? 0 : original;
    }

    public static int filterMaxAppLifeDays(int original) {
        return shouldBypassForcedUpdate() ? Integer.MAX_VALUE : original;
    }

    public static boolean filterForcedUpdateBool(boolean original) {
        return !shouldBypassForcedUpdate() && original;
    }

    public static boolean isVpnInterfaceName(String name) {
        if (name == null) {
            return false;
        }
        String lower = name.toLowerCase(Locale.US);
        return lower.startsWith("tun") || lower.startsWith("tap") || lower.startsWith("wg")
                || lower.startsWith("ppp") || lower.startsWith("ipsec");
    }

    public static Enumeration<NetworkInterface> getFilteredNetworkInterfaces() throws SocketException {
        Enumeration<NetworkInterface> orig = NetworkInterface.getNetworkInterfaces();
        if (orig == null || !shouldHideVpn()) {
            return orig;
        }
        ArrayList<NetworkInterface> filtered = new ArrayList<>();
        while (orig.hasMoreElements()) {
            NetworkInterface ni = orig.nextElement();
            if (ni != null && !isVpnInterfaceName(ni.getName())) {
                filtered.add(ni);
            }
        }
        return Collections.enumeration(filtered);
    }

    public static NetworkInterface getFilteredNetworkInterfaceByName(String name) throws SocketException {
        if (shouldHideVpn() && isVpnInterfaceName(name)) {
            return null;
        }
        return NetworkInterface.getByName(name);
    }

    @SuppressWarnings({"rawtypes", "deprecation"})
    public static List getWifiScanResults(WifiManager wm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return Collections.emptyList();
        }
        try {
            return wm == null ? Collections.emptyList() : wm.getScanResults();
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    public static List<CellInfo> getAllCellInfo(TelephonyManager tm) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isMinimizeNetFp()) {
            return Collections.emptyList();
        }
        try {
            return tm == null ? Collections.emptyList() : tm.getAllCellInfo();
        } catch (Throwable ignored) {
            return Collections.emptyList();
        }
    }

    private static boolean shouldBlockBluetoothScan() {
        return NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS)
                && NetflixSettings.isBlockBluetoothScan();
    }

    public static Set<BluetoothDevice> getBluetoothBondedDevices(BluetoothAdapter adapter) {
        if (shouldBlockBluetoothScan()) {
            return Collections.emptySet();
        }
        try {
            return adapter == null ? Collections.<BluetoothDevice>emptySet() : adapter.getBondedDevices();
        } catch (Throwable ignored) {
            return Collections.emptySet();
        }
    }

    public static boolean startBluetoothDiscovery(BluetoothAdapter adapter) {
        if (shouldBlockBluetoothScan()) {
            return false;
        }
        try {
            return adapter != null && adapter.startDiscovery();
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static boolean startBluetoothLeScan(BluetoothAdapter adapter, BluetoothAdapter.LeScanCallback cb) {
        if (shouldBlockBluetoothScan()) {
            return false;
        }
        try {
            return adapter != null && adapter.startLeScan(cb);
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("deprecation")
    public static boolean startBluetoothLeScanUuids(
            BluetoothAdapter adapter,
            java.util.UUID[] uuids,
            BluetoothAdapter.LeScanCallback cb
    ) {
        if (shouldBlockBluetoothScan()) {
            return false;
        }
        try {
            return adapter != null && adapter.startLeScan(uuids, cb);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void startBleScanner(BluetoothLeScanner scanner, ScanCallback cb) {
        if (shouldBlockBluetoothScan() || scanner == null) {
            return;
        }
        try {
            scanner.startScan(cb);
        } catch (Throwable ignored) {
        }
    }

    public static void startBleScannerFiltered(
            BluetoothLeScanner scanner,
            List<ScanFilter> filters,
            ScanSettings settings,
            ScanCallback cb
    ) {
        if (shouldBlockBluetoothScan() || scanner == null) {
            return;
        }
        try {
            scanner.startScan(filters, settings, cb);
        } catch (Throwable ignored) {
        }
    }

    public static int startBleScannerPending(
            BluetoothLeScanner scanner,
            List<ScanFilter> filters,
            ScanSettings settings,
            PendingIntent callbackIntent
    ) {
        if (shouldBlockBluetoothScan() || scanner == null) {
            return 0;
        }
        try {
            return scanner.startScan(filters, settings, callbackIntent);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static int filterSimCarrierId(int original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return -1;
        }
        return original;
    }

    public static JSONObject filterCarrierJson(JSONObject original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HIDE_DEVICE_IDS) && NetflixSettings.isHideCarrier()) {
            return null;
        }
        return original;
    }

    public static boolean isActiveNetworkMetered(ConnectivityManager cm) {
        if (shouldSpoofWifi()) {
            return false;
        }
        return cm != null && cm.isActiveNetworkMetered();
    }

    public static boolean shouldReportMobileNetwork(boolean original) {
        if (shouldSpoofWifi()) {
            return false;
        }
        return original;
    }

    public static boolean shouldReportWifiOrWired(boolean original) {
        if (shouldSpoofWifi()) {
            return true;
        }
        return original;
    }

    // ---------------------------------------------------------------- Wave 4: Share Sanitizer, Audio Boost, Player UI, Zoom, Bitrate, Language & Haptics

    public static String sanitizeShareUrl(String url) {
        if (url == null || url.isEmpty() || !NetflixSettings.isActive(NetflixPatchFeature.SANITIZE_SHARE_LINKS)) {
            return url;
        }
        try {
            String fragment = "";
            String work = url;
            int hashIdx = work.indexOf('#');
            if (hashIdx >= 0) {
                fragment = work.substring(hashIdx);
                work = work.substring(0, hashIdx);
            }
            String query = null;
            int qIdx = work.indexOf('?');
            if (qIdx >= 0) {
                query = work.substring(qIdx + 1);
                work = work.substring(0, qIdx);
            }
            if (NetflixSettings.isStripShareLocale()) {
                int schemeEnd = work.indexOf("://");
                int pathStart = schemeEnd >= 0 ? work.indexOf('/', schemeEnd + 3) : -1;
                if (pathStart > 0 && pathStart + 4 <= work.length()) {
                    // Strip leading 2-letter locale segment such as /vn/title/80057281 or /us/watch/80057281
                    if (work.charAt(pathStart) == '/'
                            && Character.isLetter(work.charAt(pathStart + 1))
                            && Character.isLetter(work.charAt(pathStart + 2))
                            && work.charAt(pathStart + 3) == '/') {
                        String tail = work.substring(pathStart + 3);
                        if (tail.startsWith("/title/") || tail.startsWith("/watch/") || tail.startsWith("/browse/")) {
                            work = work.substring(0, pathStart) + tail;
                        }
                    }
                }
            }
            StringBuilder kept = new StringBuilder();
            if (query != null && !query.isEmpty()) {
                String[] parts = query.split("&");
                for (String part : parts) {
                    if (part.isEmpty()) {
                        continue;
                    }
                    int eq = part.indexOf('=');
                    String key = eq >= 0 ? part.substring(0, eq) : part;
                    if ("t".equals(key) || "d".equals(key) || "momentUuid".equals(key)) {
                        if (kept.length() > 0) {
                            kept.append('&');
                        }
                        kept.append(part);
                    }
                }
            }
            String cleaned = kept.length() > 0 ? (work + "?" + kept + fragment) : (work + fragment);
            if (!cleaned.equals(url) && !cleaned.equals(lastShareSanitizeLog)) {
                lastShareSanitizeLog = cleaned;
                NetflixLogger.info("Sanitized share URL: " + cleaned);
            }
            return cleaned;
        } catch (Throwable t) {
            NetflixLogger.error("sanitizeShareUrl failed", t);
            return url;
        }
    }

    public static int getAudioBoostGainMb() {
        return NetflixAudioDsp.getBoostGainMb();
    }

    public static AudioTrack onAudioTrackBuilt(AudioTrack track) {
        return NetflixAudioDsp.onAudioTrackBuilt(track);
    }

    public static int setAudioTrackVolume(AudioTrack track, float volume) {
        return NetflixAudioDsp.setAudioTrackVolume(track, volume);
    }

    public static void refreshAudioVolumeBoost() {
        NetflixAudioDsp.refresh();
    }

    public static void releaseAudioVolumeBoost() {
        NetflixAudioDsp.releaseAll();
    }

    public static void configurePlayerListFactory(String className, String methodName) {
        if (className != null) {
            playerListFactoryClass = className;
        }
        if (methodName != null) {
            playerListFactoryMethod = methodName;
        }
        cachedPlayerListFactory = null;
    }

    public static boolean shouldHidePlayerButtonLabel(String label, boolean isTopBar) {
        if (label == null || label.isEmpty() || !NetflixSettings.isActive(NetflixPatchFeature.HIDE_PLAYER_BUTTONS)) {
            return false;
        }
        if (isTopBar) {
            if ("CAST".equals(label)) {
                return NetflixSettings.isHideBtnCast();
            }
            if ("LOCK".equals(label)) {
                return NetflixSettings.isHideBtnLock();
            }
            if ("REPORT_A_PROBLEM".equals(label)) {
                return NetflixSettings.isHideBtnReport();
            }
            return false;
        }
        if ("Moments".equals(label)) {
            return NetflixSettings.isHideBtnMoments();
        }
        if ("Altcast".equals(label)) {
            return NetflixSettings.isHideBtnCast();
        }
        if ("NextEpisode".equals(label)) {
            return NetflixSettings.isHideBtnNext();
        }
        if ("KeyPlays".equals(label)) {
            return NetflixSettings.isHideBtnKeyPlays();
        }
        return false;
    }

    public static Object filterPlayerBottomBar(Object origList) {
        return filterPlayerBarActions(origList, false);
    }

    public static Object filterPlayerTopBar(Object origList) {
        return filterPlayerBarActions(origList, true);
    }

    private static Object filterPlayerBarActions(Object origList, boolean isTopBar) {
        if (!(origList instanceof Iterable<?>) || !NetflixSettings.isActive(NetflixPatchFeature.HIDE_PLAYER_BUTTONS)) {
            return origList;
        }
        try {
            ArrayList<Object> kept = new ArrayList<>();
            boolean changed = false;
            for (Object item : (Iterable<?>) origList) {
                String label = item == null ? null : item.toString();
                if (shouldHidePlayerButtonLabel(label, isTopBar)) {
                    changed = true;
                } else {
                    kept.add(item);
                }
            }
            if (!changed) {
                return origList;
            }
            Method factory = resolvePlayerListFactory();
            if (factory == null) {
                return origList;
            }
            Object rebuilt = factory.invoke(null, (Object) kept.toArray(new Object[0]));
            if (rebuilt != null) {
                String sig = (isTopBar ? "top:" : "bot:") + kept.size();
                if (!sig.equals(lastButtonHideLog)) {
                    lastButtonHideLog = sig;
                    NetflixLogger.info("Filtered player " + (isTopBar ? "top" : "bottom") + " bar buttons -> " + kept.size() + " remaining");
                }
                return rebuilt;
            }
        } catch (Throwable t) {
            NetflixLogger.error("filterPlayerBarActions failed", t);
        }
        return origList;
    }

    private static Method resolvePlayerListFactory() {
        Method cached = cachedPlayerListFactory;
        if (cached != null) {
            return cached;
        }
        if (playerListFactoryClass.isEmpty() || playerListFactoryMethod.isEmpty()) {
            return null;
        }
        try {
            Class<?> cls = AuroraReflectCache.findClass(playerListFactoryClass);
            Method m = AuroraReflectCache.findPublicMethod(cls, playerListFactoryMethod, Object[].class);
            if (m == null) {
                m = AuroraReflectCache.findMethod(cls, playerListFactoryMethod, Object[].class);
            }
            if (m == null) {
                return null;
            }
            cachedPlayerListFactory = m;
            return m;
        } catch (Throwable t) {
            NetflixLogger.error("resolvePlayerListFactory failed", t);
            return null;
        }
    }

    public static float computeVideoZoomScale(int zoomPct) {
        if (zoomPct <= 0 || zoomPct == 100) {
            return 1.0f;
        }
        return Math.max(1.0f, Math.min(1.35f, zoomPct / 100.0f));
    }

    public static void onVideoViewAdded(Object container, View child) {
        if (child instanceof SurfaceView) {
            NetflixCinemaHud.registerSurfaceView((SurfaceView) child);
        }
        if (container != null && child instanceof SurfaceView) {
            activeVideoContainerRef = new WeakReference<>(container);
            activeVideoChildRef = new WeakReference<>(child);
        }
        if (container == null || !(child instanceof SurfaceView) || !NetflixSettings.isActive(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM)) {
            return;
        }
        applyVideoZoomTo(container, child, NetflixSettings.getVideoZoomPercent());
    }

    public static void applyActiveVideoZoom() {
        final Object container = activeVideoContainerRef != null ? activeVideoContainerRef.get() : null;
        final View child = activeVideoChildRef != null ? activeVideoChildRef.get() : null;
        if (container == null) {
            return;
        }
        final int targetPct = NetflixSettings.isActive(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM)
                ? NetflixSettings.getVideoZoomPercent()
                : 100;
        try {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    applyVideoZoomTo(container, child, targetPct);
                }
            });
        } catch (Throwable ignored) {
            applyVideoZoomTo(container, child, targetPct);
        }
    }

    private static void applyVideoZoomTo(Object container, View child, int zoomPct) {
        if (container == null) return;
        try {
            boolean useStockFill = zoomPct <= 0;
            Method m = cachedSetZoomMethod;
            if (m == null || !m.getDeclaringClass().isInstance(container)) {
                m = AuroraReflectCache.findPublicMethod(container.getClass(), "setZoom", boolean.class);
                if (m != null) {
                    cachedSetZoomMethod = m;
                }
            }
            if (m != null) {
                m.invoke(container, Boolean.valueOf(useStockFill));
            }
            float scale = useStockFill ? 1.0f : computeVideoZoomScale(zoomPct);
            View targetView = container instanceof View ? (View) container : child;
            if (targetView != null) {
                targetView.setScaleX(scale);
                targetView.setScaleY(scale);
            }
            NetflixLogger.info("Applied video zoom mode=" + NetflixCinemaHud.formatZoomLabel(zoomPct));
        } catch (Throwable t) {
            NetflixLogger.error("applyVideoZoomTo failed", t);
        }
    }

    public static int filterCellularBitrateCap(int originalKbps) {
        if (NetflixSettings.isActive(NetflixPatchFeature.REMOVE_BITRATE_CAP)) {
            int manualCeiling = NetflixSettings.getManualBitrateCeilingKbps();
            if (manualCeiling > 0) {
                return manualCeiling;
            }
            return Math.max(originalKbps, 20000);
        }
        return originalKbps;
    }

    public static boolean shouldThrottleCellularBandwidth(boolean original) {
        if (NetflixSettings.isActive(NetflixPatchFeature.REMOVE_BITRATE_CAP)) {
            return false;
        }
        return original;
    }

    public static void configureLanguageManagerPacked(String packed) {
        if (packed == null || packed.isEmpty()) {
            return;
        }
        String[] parts = packed.split("\\|", -1);
        if (parts.length >= 10) {
            langAudiosListField = parts[8];
            langSubsListField = parts[9];
        }
        if (parts.length >= 8) {
            configureLanguageManager(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], parts[6], parts[7]);
        }
    }

    public static void configureLanguageManager(
            String defaultAudioMethod,
            String audioCodeField,
            String audioTrackTypeField,
            String audioRankField,
            String audioChannelsField,
            String audioCompatMethod,
            String subCodeMethod,
            String subTrackTypeMethod
    ) {
        if (defaultAudioMethod != null) langDefaultAudioMethod = defaultAudioMethod;
        if (audioCodeField != null) langAudioCodeField = audioCodeField;
        if (audioTrackTypeField != null) langAudioTrackTypeField = audioTrackTypeField;
        if (audioRankField != null) langAudioRankField = audioRankField;
        if (audioChannelsField != null) langAudioChannelsField = audioChannelsField;
        if (audioCompatMethod != null) langAudioCompatMethod = audioCompatMethod;
        if (subCodeMethod != null) langSubCodeMethod = subCodeMethod;
        if (subTrackTypeMethod != null) langSubTrackTypeMethod = subTrackTypeMethod;
    }

    public static boolean matchesLanguageTag(String trackLang, String prefLang) {
        if (trackLang == null || prefLang == null) {
            return false;
        }
        String t = trackLang.trim().toLowerCase(Locale.US).replace('_', '-');
        String p = prefLang.trim().toLowerCase(Locale.US).replace('_', '-');
        if (t.isEmpty() || p.isEmpty()) {
            return false;
        }
        return t.equals(p) || t.startsWith(p + "-") || p.startsWith(t + "-");
    }

    public static Object selectPreferredAudio(Object langMgr, Object currentAudio, List<?> audios) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.PREFERRED_LANGUAGE)) {
            return currentAudio;
        }
        String prefAudio = NetflixSettings.getPrefAudioLang();
        String prefSub = NetflixSettings.getPrefSubLang();
        if ("default".equals(prefAudio) && "default".equals(prefSub)) {
            return currentAudio;
        }
        if ("default".equals(prefAudio)) {
            // Ensure currentAudio is non-null when user only configured a preferred subtitle,
            // so Netflix's manifest selector takes the USER_OVERRIDE branch cleanly.
            if (currentAudio != null) {
                return currentAudio;
            }
            try {
                if (langMgr != null && !langDefaultAudioMethod.isEmpty()) {
                    Method m = langMgr.getClass().getMethod(langDefaultAudioMethod);
                    m.setAccessible(true);
                    Object def = m.invoke(langMgr);
                    if (def != null) {
                        return def;
                    }
                }
            } catch (Throwable ignored) {
            }
            return (audios != null && !audios.isEmpty()) ? audios.get(0) : null;
        }
        if (audios == null || audios.isEmpty() || langAudioCodeField.isEmpty()) {
            return currentAudio;
        }
        try {
            Object best = null;
            int bestScore = Integer.MIN_VALUE;
            for (Object item : audios) {
                if (item == null) {
                    continue;
                }
                Class<?> cls = item.getClass();
                String code = readStringFieldSafe(cls, item, langAudioCodeField);
                int trackType = readIntFieldSafe(cls, item, langAudioTrackTypeField, 0);
                int rank = readIntFieldSafe(cls, item, langAudioRankField, 999);
                int channels = readIntFieldSafe(cls, item, langAudioChannelsField, 2);

                if ("original".equals(prefAudio)) {
                    // Original audio is PRIMARY (trackType == 0) with lowest rank (0) and highest channels.
                    int score = (trackType == 0 ? 10000 : 0) - (rank * 100) + channels;
                    if (score > bestScore) {
                        bestScore = score;
                        best = item;
                    }
                } else if (matchesLanguageTag(code, prefAudio)) {
                    int exactBonus = (code != null && code.equalsIgnoreCase(prefAudio)) ? 500 : 0;
                    int score = (trackType == 0 ? 10000 : 0) + exactBonus + channels;
                    if (score > bestScore) {
                        bestScore = score;
                        best = item;
                    }
                }
            }
            if (best != null) {
                String sig = "audio:" + prefAudio;
                if (!sig.equals(lastPrefLangLog)) {
                    lastPrefLangLog = sig;
                    NetflixLogger.info("Selected preferred audio track (" + prefAudio + ")");
                }
                return best;
            }
        } catch (Throwable t) {
            NetflixLogger.error("selectPreferredAudio failed", t);
        }
        return currentAudio;
    }

    public static Object selectPreferredSubtitle(Object currentSub, List<?> subtitles, Object selectedAudio) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.PREFERRED_LANGUAGE)) {
            return currentSub;
        }
        String prefSub = NetflixSettings.getPrefSubLang();
        if (subtitles == null || subtitles.isEmpty() || langSubCodeMethod.isEmpty()) {
            return currentSub;
        }
        if ("default".equals(prefSub)) {
            // Even when keeping Netflix's default language, prefer clean non-CC/SDH track over CLOSED_CAPTION_SUBTITLE
            if (currentSub != null && NetflixSettings.isPreferNonSdh()) {
                try {
                    String curType = readEnumNameMethodSafe(currentSub, langSubTrackTypeMethod);
                    if ("CLOSED_CAPTION_SUBTITLE".equals(curType)) {
                        String curCode = readStringMethodSafe(currentSub, langSubCodeMethod);
                        if (curCode != null && !curCode.isEmpty()) {
                            for (Object sub : subtitles) {
                                if (sub == null || sub == currentSub) continue;
                                String t = readEnumNameMethodSafe(sub, langSubTrackTypeMethod);
                                String c = readStringMethodSafe(sub, langSubCodeMethod);
                                if ("PRIMARY_SUBTITLE".equals(t) && matchesLanguageTag(c, curCode)
                                        && isSubtitleCompatible(selectedAudio, sub)) {
                                    NetflixLogger.info("Upgraded subtitle from CC/SDH to clean PRIMARY (" + curCode + ")");
                                    return sub;
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            return currentSub;
        }
        try {
            if ("off".equals(prefSub)) {
                // First try an explicit NONE track that is compatible with selectedAudio
                for (Object sub : subtitles) {
                    if (sub == null) {
                        continue;
                    }
                    String typeName = readEnumNameMethodSafe(sub, langSubTrackTypeMethod);
                    if ("NONE".equals(typeName) && isSubtitleCompatible(selectedAudio, sub)) {
                        NetflixLogger.info("Selected preferred subtitle: OFF (NONE track)");
                        return sub;
                    }
                }
                if (isSubtitleCompatible(selectedAudio, null)) {
                    NetflixLogger.info("Selected preferred subtitle: OFF (null)");
                    return null;
                }
                return currentSub;
            }
            Object best = null;
            int bestScore = Integer.MIN_VALUE;
            for (Object sub : subtitles) {
                if (sub == null) {
                    continue;
                }
                String code = readStringMethodSafe(sub, langSubCodeMethod);
                if (!matchesLanguageTag(code, prefSub)) {
                    continue;
                }
                if (!isSubtitleCompatible(selectedAudio, sub)) {
                    continue;
                }
                String typeName = readEnumNameMethodSafe(sub, langSubTrackTypeMethod);
                if ("NONE".equals(typeName) || "FORCED_NARRATIVE".equals(typeName)) {
                    continue;
                }
                int score = "PRIMARY_SUBTITLE".equals(typeName) ? 1000 : ("CLOSED_CAPTION_SUBTITLE".equals(typeName) ? 500 : 100);
                if (code != null && code.equalsIgnoreCase(prefSub)) {
                    score += 200;
                }
                if (score > bestScore) {
                    bestScore = score;
                    best = sub;
                }
            }
            if (best != null) {
                NetflixLogger.info("Selected preferred subtitle track (" + prefSub + ")");
                return best;
            }
        } catch (Throwable t) {
            NetflixLogger.error("selectPreferredSubtitle failed", t);
        }
        return currentSub;
    }

    public static Object selectPreferredAudioFromMgr(Object langMgr, Object currentAudio) {
        if (langMgr == null || !NetflixSettings.isActive(NetflixPatchFeature.PREFERRED_LANGUAGE)) {
            return currentAudio;
        }
        String prefAudio = NetflixSettings.getPrefAudioLang();
        if ("default".equals(prefAudio)) {
            return currentAudio;
        }
        List<?> audios = readListFieldSafe(langMgr, langAudiosListField);
        return selectPreferredAudio(null, currentAudio, audios);
    }

    public static Object selectPreferredSubtitleFromMgr(Object langMgr, Object currentSub) {
        if (langMgr == null || !NetflixSettings.isActive(NetflixPatchFeature.PREFERRED_LANGUAGE)) {
            return currentSub;
        }
        String prefSub = NetflixSettings.getPrefSubLang();
        if ("default".equals(prefSub) && !NetflixSettings.isPreferNonSdh()) {
            return currentSub;
        }
        List<?> subtitles = readListFieldSafe(langMgr, langSubsListField);
        List<?> audios = readListFieldSafe(langMgr, langAudiosListField);
        Object audio = selectPreferredAudio(null, null, audios);
        return selectPreferredSubtitle(currentSub, subtitles, audio);
    }

    private static List<?> readListFieldSafe(Object obj, String fieldName) {
        Object v = AuroraReflectCache.readField(obj, fieldName);
        return v instanceof List<?> ? (List<?>) v : null;
    }

    private static boolean isSubtitleCompatible(Object audioTrack, Object subTrack) {
        if (audioTrack == null || langAudioCompatMethod.isEmpty()) {
            return true;
        }
        try {
            for (Method m : audioTrack.getClass().getMethods()) {
                if (m.getName().equals(langAudioCompatMethod)
                        && m.getParameterTypes().length == 1
                        && m.getReturnType() == boolean.class) {
                    Object res = m.invoke(audioTrack, subTrack);
                    return !(res instanceof Boolean) || (Boolean) res;
                }
            }
        } catch (Throwable ignored) {
        }
        return true;
    }

    private static String readStringFieldSafe(Class<?> cls, Object obj, String name) {
        Field f = AuroraReflectCache.findField(cls, name);
        if (f == null) {
            return null;
        }
        try {
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int readIntFieldSafe(Class<?> cls, Object obj, String name, int fallback) {
        Field f = AuroraReflectCache.findField(cls, name);
        if (f == null) {
            return fallback;
        }
        try {
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static String readStringMethodSafe(Object obj, String methodName) {
        Object v = AuroraReflectCache.invoke(obj, methodName);
        return v instanceof String ? (String) v : null;
    }

    private static String readEnumNameMethodSafe(Object obj, String methodName) {
        if (methodName == null || methodName.isEmpty()) {
            return "";
        }
        Object v = AuroraReflectCache.invoke(obj, methodName);
        return v == null ? "" : v.toString();
    }

    public static boolean shouldDisableHaptics() {
        return NetflixSettings.isActive(NetflixPatchFeature.DISABLE_HAPTIC_FEEDBACK);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null || shouldDisableHaptics()) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (view == null || shouldDisableHaptics()) {
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    @SuppressWarnings("deprecation")
    public static void vibrateMs(Vibrator vibrator, long milliseconds) {
        if (vibrator == null || shouldDisableHaptics()) {
            return;
        }
        vibrator.vibrate(milliseconds);
    }

    public static void vibrateEffect(Vibrator vibrator, VibrationEffect effect) {
        if (vibrator == null || effect == null || shouldDisableHaptics()) {
            return;
        }
        vibrator.vibrate(effect);
    }

    public static void vibrateEffectCompat(Vibrator vibrator, VibrationEffect effect, Object attrs) {
        if (vibrator == null || effect == null || shouldDisableHaptics()) {
            return;
        }
        if (attrs != null && Build.VERSION.SDK_INT >= 33) {
            try {
                Method m = cachedVibrateAttrsMethod;
                if (m == null) {
                    Class<?> attrsClass = AuroraReflectCache.findClass("android.os.VibrationAttributes");
                    m = attrsClass != null
                            ? AuroraReflectCache.findPublicMethod(Vibrator.class, "vibrate", VibrationEffect.class, attrsClass)
                            : null;
                    if (m != null) {
                        cachedVibrateAttrsMethod = m;
                    }
                }
                if (m != null) {
                    m.invoke(vibrator, effect, attrs);
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        vibrator.vibrate(effect);
    }

    // ---------------------------------------------------------------- Catalog Language Unlock Hooks

    public static String getActiveProfileGuid() {
        return activeProfileGuid;
    }

    public static void captureActiveProfileFromHeaders(Map<?, ?> headers) {
        if (headers == null) {
            return;
        }
        try {
            Object v = headers.get("x-netflix.client.current-profile-guid");
            if (v instanceof String) {
                String guid = ((String) v).trim();
                if (!guid.isEmpty() && !"TEMP_PROFILE_ID".equals(guid)) {
                    activeProfileGuid = guid;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void overrideCatalogLocaleMap(Map map) {
        if (map == null) {
            return;
        }
        captureActiveProfileFromHeaders(map);
        if (!NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
            return;
        }
        try {
            String target = NetflixSettings.getCatalogLocale();
            if (target == null || target.isEmpty()) {
                return;
            }
            String[] keys = new String[]{
                    "x-netflix.context.locales",
                    "x-netflix.request.client.languages",
                    "languages"
            };
            for (String key : keys) {
                if (!map.containsKey(key)) {
                    continue;
                }
                Object cur = map.get(key);
                if (cur instanceof String && !((String) cur).trim().isEmpty()) {
                    String orig = (String) cur;
                    if (!target.equals(orig)) {
                        // remove() before put() handles Netflix's MultiMap (o.pFz) cleanly without duplicating values.
                        map.remove(key);
                        map.put(key, target);
                        String sig = key + ":" + orig + "->" + target;
                        if (!sig.equals(lastCatalogLocaleLog)) {
                            lastCatalogLocaleLog = sig;
                            NetflixLogger.info("Catalog locale override: " + sig);
                        }
                    }
                }
            }
        } catch (Throwable t) {
            NetflixLogger.error("overrideCatalogLocaleMap failed", t);
        }
    }

    public static void overrideManifestLanguages(JSONObject json) {
        if (json == null || !NetflixSettings.isActive(NetflixPatchFeature.UNLOCK_CATALOG_LANGUAGES)) {
            return;
        }
        try {
            if (!json.has("languages")) {
                return;
            }
            String target = NetflixSettings.getCatalogLocale();
            if (target == null || target.isEmpty()) {
                return;
            }
            JSONArray existing = json.optJSONArray("languages");
            JSONArray updated = new JSONArray();
            updated.put(target);
            if (NetflixSettings.isCatalogMergeTracks() && existing != null) {
                for (int i = 0; i < existing.length(); i++) {
                    String entry = existing.optString(i, "");
                    if (entry != null && !entry.trim().isEmpty() && !target.equalsIgnoreCase(entry.trim())) {
                        updated.put(entry.trim());
                    }
                }
            }
            json.put("languages", updated);
        } catch (Throwable t) {
            NetflixLogger.error("overrideManifestLanguages failed", t);
        }
    }

    public static void openProfileLanguages(Context context) {
        if (context == null) {
            return;
        }
        try {
            String className = NetflixSettings.getProfileDetailsClassName();
            String guid = activeProfileGuid;
            if (className == null || className.isEmpty()) {
                Toast.makeText(
                        context,
                        NetflixI18n.t(
                                "Không tìm thấy màn hình Cài đặt Profile trên phiên bản này.",
                                "Profile Settings screen was not resolved on this Netflix version."
                        ),
                        Toast.LENGTH_LONG
                ).show();
                return;
            }
            if (guid == null || guid.isEmpty()) {
                Toast.makeText(
                        context,
                        NetflixI18n.t(
                                "Chưa nhận diện được Profile đang mở. Hãy lướt Trang chủ 1 giây rồi thử lại.",
                                "Active profile ID not captured yet. Browse Home briefly and try again."
                        ),
                        Toast.LENGTH_LONG
                ).show();
                return;
            }
            Class<?> cls = AuroraReflectCache.findClass(className);
            if (cls == null) {
                throw new ClassNotFoundException("ProfileDetailsActivity unavailable: " + className);
            }
            Intent i = new Intent(context, cls);
            i.putExtra("extra_profile_id", guid);
            if (!(context instanceof Activity)) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(i);
            NetflixLogger.info("Opened native ProfileDetailsActivity for profile=" + guid);
        } catch (Throwable t) {
            NetflixLogger.error("openProfileLanguages failed", t);
            Toast.makeText(
                    context,
                    NetflixI18n.t(
                            "Không thể mở Cài đặt Profile trực tiếp. Vào Netflix của tôi -> Quản lý hồ sơ.",
                            "Could not open Profile Settings directly. Open My Netflix -> Manage Profiles."
                    ),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // ---------------------------------------------------------------- Wave 3: Profile Gate, Subtitles & UMA Popups

    public static void onProfileTileClicked(Object onClickLambda) {
        if (onClickLambda == null) {
            return;
        }
        try {
            if (hasTrueBooleanField(onClickLambda)) {
                return;
            }
            String modelStr = findProfileGridModelString(onClickLambda);
            if (modelStr == null) {
                return;
            }
            String guid = extractModelProp(modelStr, "profileGuid=");
            String name = extractModelProp(modelStr, "name=");
            if (guid != null && !guid.isEmpty()) {
                NetflixSettings.setDefaultProfileGuid(guid);
                activeProfileGuid = guid;
                if (name != null && !name.isEmpty()) {
                    NetflixSettings.setDefaultProfileName(name);
                }
                NetflixLogger.info("Remembered selected profile: " + name + " (" + guid + ")");
            }
        } catch (Throwable t) {
            NetflixLogger.error("onProfileTileClicked failed", t);
        }
    }

    public static void onProfileTileBound(final Object onClickLambda) {
        if (onClickLambda == null || !NetflixSettings.isActive(NetflixPatchFeature.AUTO_SELECT_PROFILE)) {
            return;
        }
        try {
            if (NetflixSettings.isAutoProfileColdOnly() && profileAutoSelectedThisSession) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now - lastProfileAutoAtMs < 4000L) {
                return;
            }
            if (hasTrueBooleanField(onClickLambda)) {
                return;
            }
            String modelStr = findProfileGridModelString(onClickLambda);
            if (modelStr == null) {
                return;
            }
            if (modelStr.contains("locked=true") || modelStr.contains("nonSelectable=true") || modelStr.contains("restricted=true")) {
                return;
            }
            String guid = extractModelProp(modelStr, "profileGuid=");
            String name = extractModelProp(modelStr, "name=");
            if (guid == null || guid.isEmpty()) {
                return;
            }
            String savedGuid = NetflixSettings.getDefaultProfileGuid();
            String savedName = NetflixSettings.getDefaultProfileName();
            boolean match;
            if (!savedGuid.isEmpty()) {
                match = savedGuid.equals(guid);
            } else if (!savedName.isEmpty() && name != null) {
                match = savedName.equalsIgnoreCase(name);
            } else if (activeProfileGuid != null && !activeProfileGuid.isEmpty()) {
                match = activeProfileGuid.equals(guid);
            } else {
                match = modelStr.contains("isCurrentProfile=true") || !modelStr.contains("isKids=true");
            }
            if (!match) {
                return;
            }
            final Method invoke = findZeroArgMethod(onClickLambda.getClass());
            if (invoke == null) {
                return;
            }
            invoke.setAccessible(true);
            lastProfileAutoAtMs = now;
            profileAutoSelectedThisSession = true;
            if (savedGuid.isEmpty()) {
                NetflixSettings.setDefaultProfileGuid(guid);
                if (name != null && !name.isEmpty()) {
                    NetflixSettings.setDefaultProfileName(name);
                }
            }
            NetflixLogger.info("Auto-selecting profile: " + name + " (" + guid + ")");
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    try {
                        invoke.invoke(onClickLambda);
                    } catch (Throwable t) {
                        NetflixLogger.error("Auto-select profile invoke failed", t);
                    }
                }
            }, 180L);
        } catch (Throwable t) {
            NetflixLogger.error("onProfileTileBound failed", t);
        }
    }

    static void resetProfileAutoStateForTest() {
        lastProfileAutoAtMs = 0L;
        profileAutoSelectedThisSession = false;
    }

    private static boolean hasTrueBooleanField(Object obj) {
        Class<?> c = obj.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (f.getType() == boolean.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    try {
                        f.setAccessible(true);
                        if (f.getBoolean(obj)) {
                            return true;
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            c = c.getSuperclass();
        }
        return false;
    }

    private static String findProfileGridModelString(Object lambda) {
        Class<?> c = lambda.getClass();
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    Object v = f.get(lambda);
                    if (v != null) {
                        String s = v.toString();
                        if (s != null && s.startsWith("ProfileGridItemUiModel(")) {
                            return s;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }

    private static String extractModelProp(String modelStr, String keyEq) {
        int start = modelStr.indexOf(keyEq);
        if (start < 0) {
            return null;
        }
        start += keyEq.length();
        int end = modelStr.indexOf(',', start);
        if (end < 0) {
            end = modelStr.indexOf(')', start);
        }
        if (end <= start) {
            return null;
        }
        return modelStr.substring(start, end).trim();
    }

    public static Object overrideSubtitlePref(Object original) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return original;
        }
        try {
            String prefClassName = NetflixSettings.getSubtitlePrefClassName();
            if (prefClassName == null || prefClassName.isEmpty()) {
                return original;
            }
            JSONObject json = new JSONObject();
            String color = NetflixSettings.getSubtitleColor();
            String jsonColor = ("dim_gray".equals(color) || "cream".equals(color)) ? "white" : color;
            String charOpacity = "dim_gray".equals(color)
                    ? "SEMI_TRANSPARENT"
                    : NetflixSettings.getSubtitleCharOpacity();
            String bgOpacity = NetflixSettings.getSubtitleBgOpacity();
            String edge = NetflixSettings.getSubtitleEdgeStyle();
            int sizePct = NetflixSettings.getSubtitleSizePercent();
            String charSize = sizePct <= 85 ? "SMALL" : (sizePct >= 135 ? "LARGE" : "MEDIUM");

            json.put("charColor", jsonColor);
            json.put("charOpacity", charOpacity);
            json.put("charSize", charSize);
            String fontStyle = NetflixSettings.getSubtitleFontFamily();
            String charStyle = "proportional_sans_serif";
            if ("serif".equals(fontStyle)) {
                charStyle = "proportional_serif";
            } else if ("mono".equals(fontStyle)) {
                charStyle = "monospaced_sans_serif";
            }
            json.put("charStyle", charStyle);
            json.put("charEdgeAttrs", edge);
            json.put("charEdgeColor", "black");
            json.put("backgroundColor", "NONE".equals(bgOpacity) ? "transparent" : "black");
            json.put("backgroundOpacity", bgOpacity);
            json.put("windowColor", "transparent");
            json.put("windowOpacity", "NONE");

            Class<?> cls = AuroraReflectCache.findClass(prefClassName);
            java.lang.reflect.Constructor<?> ctor = cls != null
                    ? AuroraReflectCache.findConstructor(cls, String.class)
                    : null;
            if (ctor == null) {
                return original;
            }
            Object custom = ctor.newInstance(json.toString());
            String sig = color + "/" + sizePct + "%/" + bgOpacity + "/" + edge;
            if (!sig.equals(lastSubtitleStyleLog)) {
                lastSubtitleStyleLog = sig;
                NetflixLogger.info("Applied custom subtitle style: " + sig);
            }
            return custom;
        } catch (Throwable t) {
            NetflixLogger.error("overrideSubtitlePref failed", t);
            return original;
        }
    }

    public static Object overrideSubtitleTextStyle(Object textStyle) {
        if (textStyle == null || !NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return textStyle;
        }
        try {
            int sizePct = NetflixSettings.getSubtitleSizePercent();
            for (Field f : textStyle.getClass().getDeclaredFields()) {
                if (f.getType() == Integer.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    f.set(textStyle, Integer.valueOf(sizePct));
                    break;
                }
            }
        } catch (Throwable t) {
            NetflixLogger.error("overrideSubtitleTextStyle failed", t);
        }
        return textStyle;
    }

    public static float overrideSubtitleBottomPadding(float original) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return original;
        }
        return NetflixSettings.getSubtitleBottomMarginPct() / 100.0f;
    }

    public static Typeface overrideSubtitleTypeface(Typeface original) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return original;
        }
        String font = NetflixSettings.getSubtitleFontFamily();
        if ("bold".equals(font)) {
            return Typeface.DEFAULT_BOLD;
        }
        if ("serif".equals(font)) {
            return Typeface.SERIF;
        }
        if ("mono".equals(font)) {
            return Typeface.MONOSPACE;
        }
        return original;
    }

    /** Overrides ExoPlayer CaptionStyleCompat foreground color for OLED-safe HDR Soft Gray / Warm Cream subtitles. */
    public static int overrideSubtitleForegroundColor(int originalColor) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE)) {
            return originalColor;
        }
        String color = NetflixSettings.getSubtitleColor();
        if ("dim_gray".equals(color)) {
            return 0xFFB8B8B8;
        }
        if ("cream".equals(color)) {
            return 0xFFEAE0C8;
        }
        return originalColor;
    }

    /** Hooked at SubtitleView.setCues(List): strips CC/SDH noise &amp; guards against Xiaomi HyperOS subtitle dimming. */
    @SuppressWarnings("rawtypes")
    public static List filterNativeSubtitleCues(View subtitleView, List cues) {
        return NetflixSubtitleCleaner.filterNativeCues(subtitleView, cues);
    }

    /** Hooked at DpEpisodeRowModel.bind(ViewHolder): masks unwatched episode synopses &amp; blurs thumbnails against spoilers. */
    public static void onEpisodeRowBound(Object model, Object holder) {
        NetflixSpoilerGuard.onEpisodeRowBound(model, holder);
    }

    // ---------------------------------------------------------------- Wave 5: Ultimate Suite Bridges

    public static boolean shouldSkipStartupSplash() {
        boolean skip = NetflixSettings.isActive(NetflixPatchFeature.SKIP_STARTUP_SPLASH);
        if (skip && !"skipped".equals(lastSplashSkipLog)) {
            lastSplashSkipLog = "skipped";
            NetflixLogger.info("Skipped startup splash video & Tudum sound");
        }
        return skip;
    }

    public static int overridePlayerControlsTimeoutMs(int originalMs) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.CUSTOM_CONTROLS_TIMEOUT)) {
            return originalMs;
        }
        int custom = NetflixSettings.getControlsTimeoutMs();
        if (custom <= 0) {
            return Integer.MAX_VALUE; // Never auto-hide
        }
        return custom;
    }

    public static void configurePlayerSeekMethod(String name) {
        NetflixPlayerToolbox.configureSeekMethodName(name);
    }

    public static void registerActivePlayerFragment(Object playerFragment) {
        NetflixPlayerToolbox.registerActivePlayerFragment(playerFragment);
    }

    public static void onPlaybackPositionMs(long posMs) {
        NetflixPlayerToolbox.onPlaybackPositionMs(posMs);
    }

    public static void onPlaybackPositionTick(Object playerFragment, long posMs) {
        NetflixPlayerToolbox.onPlaybackPositionTick(playerFragment, posMs);
    }

    public static boolean shouldMuteFeedTrailers(boolean originalMuted) {
        if (NetflixSettings.isActive(NetflixPatchFeature.MUTE_FEED_TRAILERS)) {
            return true;
        }
        return originalMuted;
    }

    public static boolean shouldDisableSmartDownloads(boolean originalEnabled) {
        if (NetflixSettings.isActive(NetflixPatchFeature.DISABLE_SMART_DOWNLOADS)) {
            return false;
        }
        return originalEnabled;
    }

    public static boolean shouldBlockPromoNotification(Notification notification) {
        if (notification == null || !NetflixSettings.isActive(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS)) {
            return false;
        }
        String ch = notification.getChannelId();
        if (ch == null) {
            return false;
        }
        // Block marketing/recommendation push channels; always keep playback, downloads, help & MDX/Cast.
        if ("messages_notitication_channel".equals(ch)
                || "ngc_notification_channel".equals(ch)
                || ch.contains("promo")
                || ch.contains("marketing")) {
            if (!ch.equals(lastPromoNotifLog)) {
                lastPromoNotifLog = ch;
                NetflixLogger.info("Blocked promo push notification on channel: " + ch);
            }
            return true;
        }
        return false;
    }

    public static void notifyCompat(NotificationManager nm, int id, Notification notification) {
        if (nm == null || shouldBlockPromoNotification(notification)) {
            return;
        }
        nm.notify(id, notification);
    }

    public static void notifyTaggedCompat(NotificationManager nm, String tag, int id, Notification notification) {
        if (nm == null || shouldBlockPromoNotification(notification)) {
            return;
        }
        nm.notify(tag, id, notification);
    }

    public static boolean shouldSuppressNotificationPermissionNag(boolean originalShouldShow) {
        if (NetflixSettings.isActive(NetflixPatchFeature.BLOCK_PROMO_NOTIFICATIONS)) {
            return false;
        }
        return originalShouldShow;
    }

    public static boolean shouldBlockRatingPrompt() {
        boolean block = NetflixSettings.isActive(NetflixPatchFeature.HIDE_RATING_PROMPT);
        if (block) {
            NetflixLogger.info("Blocked Google Play In-App Review rating prompt");
        }
        return block;
    }

    public static boolean shouldAllowRatingPrompt(boolean original) {
        if (original && shouldBlockRatingPrompt()) {
            return false;
        }
        return original;
    }

    public static boolean shouldAllowUmaAlert(boolean original, Object umaAlert) {
        if (!original) {
            return false;
        }
        if (NetflixSettings.isActive(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD)
                && isHouseholdOrTravelPrompt(umaAlert)) {
            String sig = "uma_mhu:" + (umaAlert == null ? "null" : umaAlert.getClass().getSimpleName());
            if (!sig.equals(lastUmaBlockLog)) {
                lastUmaBlockLog = sig;
                NetflixLogger.info("Suppressed Household/Travel UMA alert");
            }
            return false;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.BLOCK_UMA_POPUPS)) {
            return original;
        }
        if (umaAlert != null && !NetflixSettings.isBlockHardUma() && isUmaBlockingAlert(umaAlert)) {
            return original;
        }
        String sig = "uma:" + (umaAlert == null ? "null" : umaAlert.getClass().getSimpleName());
        if (!sig.equals(lastUmaBlockLog)) {
            lastUmaBlockLog = sig;
            NetflixLogger.info("Blocked UMA promo/upsell alert");
        }
        return false;
    }

    public static boolean shouldBlockUmaDialog(Object umaDialogFrag) {
        if (NetflixSettings.isActive(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD)
                && isHouseholdOrTravelPrompt(umaDialogFrag)) {
            NetflixLogger.info("Suppressed Household/Travel UmaDialogFrag modal");
            return true;
        }
        if (!NetflixSettings.isActive(NetflixPatchFeature.BLOCK_UMA_POPUPS)) {
            return false;
        }
        if (umaDialogFrag != null && !NetflixSettings.isBlockHardUma()) {
            try {
                for (Field f : umaDialogFrag.getClass().getDeclaredFields()) {
                    if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) {
                        continue;
                    }
                    f.setAccessible(true);
                    Object v = f.get(umaDialogFrag);
                    if (v != null && isUmaBlockingAlert(v)) {
                        return false;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        NetflixLogger.info("Blocked UmaDialogFrag modal popup");
        return true;
    }

    public static boolean shouldSuppressClcsScreen(Object screen) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD)) {
            return false;
        }
        if (screen == null) {
            return false;
        }
        if (isHouseholdOrTravelPrompt(screen)) {
            NetflixLogger.info("Suppressed CLCS Household/Travel interstitial screen");
            return true;
        }
        return false;
    }

    public static boolean shouldSuppressMultihouseholdNudge(Object nudgeInstance) {
        if (!NetflixSettings.isActive(NetflixPatchFeature.HOUSEHOLD_PROMPT_GUARD)) {
            return false;
        }
        NetflixLogger.info("Suppressed MultihouseholdNudgeImpl CTA modal");
        return true;
    }

    static boolean isHouseholdOrTravelPrompt(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            String raw = obj.toString();
            if (raw == null || raw.isEmpty()) {
                return false;
            }
            String lower = raw.toLowerCase(java.util.Locale.ROOT);
            return lower.contains("household")
                    || lower.contains("multihousehold")
                    || lower.contains("updateprimaryhome")
                    || lower.contains("manageprimaryhome")
                    || lower.contains("verifytravel")
                    || lower.contains("mhuverifytravel")
                    || lower.contains("mhuupdatehousehold")
                    || lower.contains("mhunudge")
                    || lower.contains("misdetectionresolution")
                    || lower.contains("extramemberloss")
                    || lower.contains("update-household-cta")
                    || lower.contains("manage-household-cta");
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isUmaBlockingAlert(Object umaAlert) {
        try {
            String s = umaAlert.toString();
            if (s != null && s.contains("blocking=true")) {
                return true;
            }
            for (Field f : umaAlert.getClass().getDeclaredFields()) {
                if (f.getType() != boolean.class) {
                    continue;
                }
                for (java.lang.annotation.Annotation ann : f.getAnnotations()) {
                    if (ann.toString().contains("blocking")) {
                        f.setAccessible(true);
                        return f.getBoolean(umaAlert);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    // ---------------------------------------------------------------- Settings & Shortcuts Integration

    public static void onSettingsFragmentResume(final Activity activity) {
        if (activity == null) {
            return;
        }
        // Check if launched via deep link or show quick floating/toast entry if desired; primary entry is via
        // injected preference / deep link / launcher shortcut.
        NetflixSettings.init(activity);
    }

    public static void openSettings(final Context context) {
        if (context == null) {
            return;
        }
        try {
            if (context instanceof Activity) {
                final Activity act = (Activity) context;
                if (NetflixAppLock.isLockEnabled()) {
                    NetflixAppLock.ensureUnlocked(act, new Runnable() {
                        @Override
                        public void run() {
                            NetflixSettingsDialog.show(act);
                        }
                    });
                } else {
                    NetflixSettingsDialog.show(act);
                }
            } else {
                Intent i = new Intent(context, NetflixSettingsActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        } catch (Throwable t) {
            NetflixLogger.error("openSettings failed", t);
        }
    }

    public static void openHiddenCategories(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent i = new Intent(context, HiddenCategoriesActivity.class);
            if (!(context instanceof Activity)) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(i);
        } catch (Throwable t) {
            NetflixLogger.error("openHiddenCategories failed", t);
        }
    }

    public static void openSurpriseMe(Context context) {
        if (context == null) {
            return;
        }
        try {
            Intent i = new Intent(context, SurpriseMeActivity.class);
            if (!(context instanceof Activity)) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            context.startActivity(i);
        } catch (Throwable t) {
            NetflixLogger.error("openSurpriseMe failed", t);
        }
    }

    private static void registerDynamicShortcuts(Context context) {
        if (context == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            return;
        }
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) {
                return;
            }
            List<ShortcutInfo> list = new ArrayList<>();

            Intent settingsIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("zaxor-netflix://settings"), context, NetflixSettingsActivity.class);
            list.add(new ShortcutInfo.Builder(context, "zaxor_netflix_settings")
                    .setShortLabel("Netflix X0R")
                    .setLongLabel(NetflixI18n.t("Cài đặt Netflix X0R", "Netflix X0R Settings"))
                    .setIcon(Icon.createWithResource(context, android.R.drawable.ic_menu_preferences))
                    .setIntent(settingsIntent)
                    .build());

            if (NetflixSettings.isApplied(NetflixPatchFeature.HIDDEN_CATEGORIES)
                    && NetflixSettings.isActive(NetflixPatchFeature.HIDDEN_CATEGORIES)) {
                Intent catIntent = new Intent(Intent.ACTION_MAIN, null, context, HiddenCategoriesActivity.class);
                list.add(new ShortcutInfo.Builder(context, "zaxor_netflix_categories")
                        .setShortLabel(NetflixI18n.t("Thể loại ẩn", "Categories"))
                        .setLongLabel(NetflixI18n.t("Duyệt thể loại ẩn Netflix", "Browse hidden categories"))
                        .setIcon(Icon.createWithResource(context, android.R.drawable.ic_menu_search))
                        .setIntent(catIntent)
                        .build());

                Intent surpriseIntent = new Intent(Intent.ACTION_MAIN, null, context, SurpriseMeActivity.class);
                list.add(new ShortcutInfo.Builder(context, "zaxor_netflix_surprise")
                        .setShortLabel(NetflixI18n.t("Ngẫu nhiên", "Surprise me"))
                        .setLongLabel(NetflixI18n.t("Mở thể loại ngẫu nhiên", "Surprise me (random genre)"))
                        .setIcon(Icon.createWithResource(context, android.R.drawable.ic_menu_slideshow))
                        .setIntent(surpriseIntent)
                        .build());
            }
            sm.setDynamicShortcuts(list);
        } catch (Throwable t) {
            NetflixLogger.warn("registerDynamicShortcuts skipped: " + t.getMessage());
        }
    }

    private static Method findZeroArgMethod(Class<?> type) {
        for (Method m : type.getMethods()) {
            if (m.getParameterTypes().length == 0 && !m.getDeclaringClass().equals(Object.class)) {
                return m;
            }
        }
        for (Method m : type.getDeclaredMethods()) {
            if (m.getParameterTypes().length == 0) {
                return m;
            }
        }
        return null;
    }
}
