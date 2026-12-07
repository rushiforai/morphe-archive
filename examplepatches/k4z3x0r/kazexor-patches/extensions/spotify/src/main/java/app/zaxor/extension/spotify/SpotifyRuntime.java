// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRuntime.java
// Java / Android API 26+ / Unified lifecycle, CrashGuard, 120Hz, Comfort Dimmer, Floating Pill, Haptics, Keys & Hook Bridges

package app.zaxor.extension.spotify;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicLong;

import app.zaxor.extension.spotify.playback.SpotifyAudioStudio;
import app.zaxor.extension.spotify.playback.SpotifyPlaybackExtras;
import app.zaxor.extension.spotify.playback.SpotifySleepTimer;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;
import app.zaxor.extension.spotify.ui.SpotifyFontManager;
import app.zaxor.extension.spotify.ui.SpotifyNowPlayingScrollLock;

@SuppressWarnings("unused")
public final class SpotifyRuntime {

    private static final String SHORTCUT_ID = "zaxor_spotify_x0r_settings";
    public static final String EXTRA_OPEN_SETTINGS = "zaxor_open_spotify_settings";
    private static final String PILL_TAG = "zaxor_spotify_x0r_pill";
    private static final String TINT_TAG = "zaxor_spotify_warm_tint";
    private static final long DOUBLE_BACK_WINDOW_MS = 2000L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static final Set<String> TRUSTED_CAR_HOSTS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com.google.android.projection.gearhead",
            "com.google.android.apps.auto.dhu",
            "com.google.android.gms",
            "com.spotify.auto.mediatest",
            "com.android.car.media",
            "com.android.bluetooth",
            "com.android.systemui",
            "gb.xxy.hr",
            "com.headunit.reloaded",
            "com.carstream",
            "com.fermata.auto"
    )));

    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile boolean lifecycleRegistered;
    private static volatile long lastBackPressMs;
    private static final AtomicLong pendingOpenSettingsUntilMs = new AtomicLong(0L);
    private static final long PENDING_OPEN_SETTINGS_TTL_MS = 10_000L;
    private static int startedActivityCount;
    private static final WeakHashMap<Activity, Integer> ORIGINAL_ORIENTATIONS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Boolean> KEEP_SCREEN_ON_BY_US = new WeakHashMap<>();

    private SpotifyRuntime() {
    }

    // ---- Application & Activity Lifecycle Entrypoints ----

    public static void onApplicationCreate(Application app) {
        if (app == null) return;
        SpotifySettings.init(app);
        initCrashGuard(app);
        registerLifecycle(app);
        SpotifyPlaybackExtras.registerNoisyGuard(app);
        registerDynamicShortcut(app);
        SpotifyLogger.info("Spotify X0R initialized (applied=" + SpotifySettings.getAppliedFeatureCount()
                + ", safeMode=" + SpotifySettings.isSafeModeActive() + ", pkg=" + app.getPackageName() + ")");
    }

    public static void onActivityCreate(Activity activity) {
        if (activity == null) return;
        SpotifySettings.init(activity);
        currentActivity = new WeakReference<>(activity);
        captureOpenSettingsIntent(activity);
        if (activity.getApplication() != null) {
            registerLifecycle(activity.getApplication());
        }
        applyWindowEnhancements(activity);
    }

    private static void initCrashGuard(Application app) {
        try {
            int strikes = SpotifySettings.getInt(SpotifySettings.KEY_BOOT_STRIKES, 0);
            if (strikes >= 3 && !SpotifySettings.isSafeModeActive()) {
                SpotifySettings.setSafeModeActive(true);
                SpotifyLogger.warn("CrashGuard activated Safe Mode after 3 consecutive early exits");
            }
            SpotifySettings.putInt(SpotifySettings.KEY_BOOT_STRIKES, strikes + 1);
            MAIN.postDelayed(() -> SpotifySettings.putInt(SpotifySettings.KEY_BOOT_STRIKES, 0), 8000L);
        } catch (Throwable ignored) {
        }
    }

    private static void registerLifecycle(Application app) {
        synchronized (SpotifyRuntime.class) {
            if (lifecycleRegistered || app == null) return;
            app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity a, Bundle b) {
                    currentActivity = new WeakReference<>(a);
                    captureOpenSettingsIntent(a);
                    applyWindowEnhancements(a);
                }
                @Override public void onActivityStarted(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    synchronized (SpotifyRuntime.class) {
                        startedActivityCount++;
                    }
                }
                @Override public void onActivityResumed(Activity a) {
                    currentActivity = new WeakReference<>(a);
                    applyWindowEnhancements(a);
                    SpotifyPlaybackExtras.onActivityResumed(a);
                    if (a instanceof SpotifySettingsActivity) {
                        pendingOpenSettingsUntilMs.set(0L);
                    }
                    boolean openHub = !(a instanceof SpotifySettingsActivity)
                            && (consumeOpenSettingsIntent(a) || consumePendingOpenSettings(nowElapsedMs()));
                    if (openHub) {
                        SpotifyAppLock.runWhenUnlocked(a, () -> openSettings(a));
                    } else {
                        SpotifyAppLock.checkAndPromptIfLocked(a);
                    }
                    if (!(a instanceof SpotifySettingsActivity)) {
                        attachOrUpdateFloatingPill(a);
                    }
                }
                @Override public void onActivityPaused(Activity a) {
                    SpotifyPlaybackExtras.onActivityPaused();
                }
                @Override public void onActivityStopped(Activity a) {
                    boolean wentBackground = false;
                    synchronized (SpotifyRuntime.class) {
                        startedActivityCount = Math.max(0, startedActivityCount - 1);
                        if (startedActivityCount == 0 && !a.isChangingConfigurations()) {
                            wentBackground = true;
                        }
                    }
                    if (wentBackground) {
                        SpotifyAppLock.onAppBackgrounded();
                    }
                }
                @Override public void onActivitySaveInstanceState(Activity a, Bundle out) {}
                @Override public void onActivityDestroyed(Activity a) {
                    SpotifyAppLock.onActivityDestroyed(a);
                    if (currentActivity.get() == a) {
                        currentActivity = new WeakReference<>(null);
                    }
                }
            });
            lifecycleRegistered = true;
        }
    }

    public static Activity getCurrentActivity() {
        Activity a = currentActivity.get();
        return (a != null && !a.isFinishing() && !a.isDestroyed()) ? a : null;
    }

    private static long nowElapsedMs() {
        try {
            long v = SystemClock.elapsedRealtime();
            if (v > 0L) return v;
        } catch (Throwable ignored) {
        }
        return System.currentTimeMillis();
    }

    /**
     * Captures {@link #EXTRA_OPEN_SETTINGS} during {@code onCreate} so launcher-shortcut launches
     * survive immediate trampoline redirects (e.g., {@code MainActivity -> LoginActivity + finish()}
     * on fresh/signed-out installs where {@code MainActivity.onResume} never runs).
     */
    private static void captureOpenSettingsIntent(Activity activity) {
        if (activity == null || activity instanceof SpotifySettingsActivity) return;
        if (consumeOpenSettingsIntent(activity)) {
            markPendingOpenSettings(nowElapsedMs());
        }
    }

    static void markPendingOpenSettings(long nowMs) {
        long base = Math.max(0L, nowMs);
        pendingOpenSettingsUntilMs.set(base + PENDING_OPEN_SETTINGS_TTL_MS);
    }

    static boolean consumePendingOpenSettings(long nowMs) {
        long until = pendingOpenSettingsUntilMs.getAndSet(0L);
        if (until <= 0L) return false;
        return nowMs >= 0L && nowMs <= until;
    }

    private static boolean consumeOpenSettingsIntent(Activity activity) {
        try {
            Intent intent = activity.getIntent();
            if (intent != null && intent.getBooleanExtra(EXTRA_OPEN_SETTINGS, false)) {
                intent.removeExtra(EXTRA_OPEN_SETTINGS);
                return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /** True when opt-in Android Auto support is active (used by CarAppBinder validator hook). */
    public static boolean isAndroidAutoSupportActive() {
        return SpotifySettings.isActive("android_auto_support");
    }

    /**
     * Scoped allowlist for Android Auto / MediaBrowser callers (prevents arbitrary untrusted apps
     * from enumerating private library or recently-played history when opt-in AA support is enabled).
     */
    public static boolean isAllowedCarCaller(String callerPackage) {
        if (!SpotifySettings.isActive("android_auto_support") || callerPackage == null || callerPackage.isEmpty()) {
            return false;
        }
        Context app = SpotifySettings.getAppContext();
        if (app != null && callerPackage.equals(app.getPackageName())) {
            return true;
        }
        return TRUSTED_CAR_HOSTS.contains(callerPackage);
    }

    // ---- Dynamic Localized Launcher Shortcut ----

    public static void registerDynamicShortcut(Context context) {
        if (context == null || Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = context.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (intent == null) return;
            intent.setAction(Intent.ACTION_MAIN);
            intent.putExtra(EXTRA_OPEN_SETTINGS, true);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            ShortcutInfo info = new ShortcutInfo.Builder(context, SHORTCUT_ID)
                    .setShortLabel("Spotify X0R")
                    .setLongLabel(SpotifyI18n.t("Spotify X0R Settings", "Cài đặt Spotify X0R"))
                    .setIcon(Icon.createWithResource(context, context.getApplicationInfo().icon))
                    .setIntent(intent)
                    .build();
            sm.setDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable e) {
            SpotifyLogger.warn("Dynamic shortcut registration skipped", e);
        }
    }

    // ---- Window Enhancements: 120Hz, Screen Comfort, Dimmer, Warm Tint, Orientation, Font, Haptics, Recents ----

    public static void applyWindowEnhancements(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        applyHighRefreshRate(activity);
        applyScreenComfort(activity);
        applyOrientationMode(activity);
        applyHapticPreference(activity);
        SpotifyAppLock.applyRecentsShield(activity);
        SpotifyFontManager.applyToActivity(activity);
    }

    public static void refreshCurrentActivity() {
        Activity a = getCurrentActivity();
        if (a != null) {
            a.runOnUiThread(() -> {
                applyWindowEnhancements(a);
                SpotifyPlaybackExtras.onActivityResumed(a);
                SpotifyNowPlayingScrollLock.refresh();
                if (!(a instanceof SpotifySettingsActivity)) {
                    attachOrUpdateFloatingPill(a);
                }
                SpotifyAudioStudio.refresh();
                registerDynamicShortcut(a);
            });
        }
    }

    private static void applyHighRefreshRate(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            if (!SpotifySettings.isActive("high_refresh_rate")) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp.preferredDisplayModeId != 0) {
                    lp.preferredDisplayModeId = 0;
                    w.setAttributes(lp);
                }
                return;
            }
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null && best.getRefreshRate() >= 89.0f) {
                WindowManager.LayoutParams lp = w.getAttributes();
                if (lp.preferredDisplayModeId != best.getModeId()) {
                    lp.preferredDisplayModeId = best.getModeId();
                    w.setAttributes(lp);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyScreenComfort(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            boolean active = SpotifySettings.isActive("screen_comfort_dimmer");
            boolean lyricsAwake = SpotifySettings.isActive("lyrics_studio_comfort")
                    && activity.getClass().getName().contains("Lyrics");
            if ((active && SpotifySettings.isKeepScreenOnEnabled()) || lyricsAwake) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                synchronized (KEEP_SCREEN_ON_BY_US) {
                    KEEP_SCREEN_ON_BY_US.put(activity, Boolean.TRUE);
                }
            } else {
                Boolean ours;
                synchronized (KEEP_SCREEN_ON_BY_US) {
                    ours = KEEP_SCREEN_ON_BY_US.remove(activity);
                }
                if (Boolean.TRUE.equals(ours)) {
                    w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            }
            int dimmerPct = active ? SpotifySettings.getNightDimmerPercent() : 0;
            WindowManager.LayoutParams lp = w.getAttributes();
            float desired = dimmerPct > 0
                    ? Math.max(0.01f, (100 - dimmerPct) / 100f * 0.45f)
                    : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            if (Math.abs(lp.screenBrightness - desired) > 0.005f) {
                lp.screenBrightness = desired;
                w.setAttributes(lp);
            }
            // Optional warm blue-light tint overlay
            View decor = w.getDecorView();
            if (decor instanceof FrameLayout) {
                FrameLayout fl = (FrameLayout) decor;
                View existing = fl.findViewWithTag(TINT_TAG);
                boolean wantTint = active && SpotifySettings.isWarmTintEnabled();
                if (wantTint && existing == null) {
                    View overlay = new View(activity);
                    overlay.setTag(TINT_TAG);
                    overlay.setBackgroundColor(0x28FF8C24);
                    overlay.setClickable(false);
                    overlay.setFocusable(false);
                    fl.addView(overlay, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                } else if (!wantTint && existing != null) {
                    fl.removeView(existing);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressLint("SourceLockedOrientationActivity")
    private static void applyOrientationMode(Activity activity) {
        if (activity instanceof SpotifySettingsActivity) return;
        try {
            if (!SpotifySettings.isActive("orientation_car_mode")) {
                Integer orig;
                synchronized (ORIGINAL_ORIENTATIONS) {
                    orig = ORIGINAL_ORIENTATIONS.remove(activity);
                }
                if (orig != null && activity.getRequestedOrientation() != orig) {
                    activity.setRequestedOrientation(orig);
                }
                return;
            }
            int mode = SpotifySettings.getOrientationMode();
            int requested;
            switch (mode) {
                case 1: requested = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT; break;
                case 2: requested = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE; break;
                case 3: requested = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR; break;
                default: requested = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED; break;
            }
            synchronized (ORIGINAL_ORIENTATIONS) {
                if (!ORIGINAL_ORIENTATIONS.containsKey(activity)) {
                    ORIGINAL_ORIENTATIONS.put(activity, activity.getRequestedOrientation());
                }
            }
            if (activity.getRequestedOrientation() != requested) {
                activity.setRequestedOrientation(requested);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyHapticPreference(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        try {
            View decor = w.getDecorView();
            if (decor != null) {
                decor.setHapticFeedbackEnabled(!SpotifySettings.isActive("disable_haptics"));
            }
        } catch (Throwable ignored) {
        }
    }

    // ---- Floating X0R Quick-Access Pill ----

    @SuppressLint("ClickableViewAccessibility")
    public static void attachOrUpdateFloatingPill(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        Window w = activity.getWindow();
        if (w == null) return;
        View content = w.findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) return;
        FrameLayout container = (FrameLayout) content;
        View existing = container.findViewWithTag(PILL_TAG);
        boolean want = SpotifySettings.isActive("floating_settings_pill");
        if (!want) {
            if (existing != null) container.removeView(existing);
            return;
        }
        if (existing != null) {
            if (existing instanceof TextView) {
                ((TextView) existing).setText(buildPillBadgeText());
            }
            return;
        }

        float d = activity.getResources().getDisplayMetrics().density;
        DisplayMetrics dm = activity.getResources().getDisplayMetrics();
        TextView pill = new TextView(activity);
        pill.setTag(PILL_TAG);
        pill.setText(buildPillBadgeText());
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(Math.round(10 * d), Math.round(6 * d), Math.round(10 * d), Math.round(6 * d));
        pill.setElevation(10f * d);
        pill.setAlpha(0.86f);
        pill.setContentDescription(SpotifyI18n.t("Open Spotify X0R Settings", "Mở cài đặt Spotify X0R"));

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD9101C16);
        bg.setCornerRadius(16 * d);
        bg.setStroke(Math.round(1.2f * d), SpotifySettings.getAccentColor());
        pill.setBackground(bg);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = Math.round(dm.heightPixels * 0.14f);
        lp.rightMargin = Math.round(12 * d);
        container.addView(pill, lp);

        int touchSlop = ViewConfiguration.get(activity).getScaledTouchSlop();
        float[] start = new float[4];
        boolean[] dragged = {false};
        long[] downTime = {0L};
        pill.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    start[0] = ev.getRawX();
                    start[1] = ev.getRawY();
                    start[2] = v.getTranslationX();
                    start[3] = v.getTranslationY();
                    dragged[0] = false;
                    downTime[0] = SystemClock.uptimeMillis();
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = ev.getRawX() - start[0];
                    float dy = ev.getRawY() - start[1];
                    if (!dragged[0] && Math.hypot(dx, dy) > touchSlop) dragged[0] = true;
                    if (dragged[0]) {
                        v.setTranslationX(start[2] + dx);
                        v.setTranslationY(start[3] + dy);
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    if (!dragged[0]) {
                        if (SystemClock.uptimeMillis() - downTime[0] >= 550L) {
                            SpotifySleepTimer.showDialog(activity);
                        } else {
                            openSettings(activity);
                        }
                    }
                    return true;
                default:
                    return false;
            }
        });
    }

    /** Live-updates the floating X0R pill badge when Sleep Timer or A-B Loop state changes. */
    public static void updateFloatingPillBadge() {
        MAIN.post(() -> {
            Activity a = getCurrentActivity();
            if (a == null || a.isFinishing() || a.isDestroyed()) return;
            Window w = a.getWindow();
            if (w == null) return;
            View content = w.findViewById(android.R.id.content);
            if (!(content instanceof FrameLayout)) return;
            View existing = content.findViewWithTag(PILL_TAG);
            if (existing instanceof TextView) {
                ((TextView) existing).setText(buildPillBadgeText());
            }
        });
    }

    private static String buildPillBadgeText() {
        if (SpotifySleepTimer.isRunning()) {
            long remMs = SpotifySleepTimer.remainingMillis();
            if (remMs > 0L) {
                long mins = Math.max(1L, (remMs + 59_999L) / 60_000L);
                return "X0R · " + mins + "m";
            }
            if (SpotifySleepTimer.isEndOfTrackArmed()) {
                return "X0R · ⏰";
            }
        }
        if (SpotifyPlaybackExtras.isAbLoopActive()) {
            return "X0R · A⇄B";
        }
        return "X0R";
    }

    public static void openSettings(Context context) {
        Activity a = context instanceof Activity ? (Activity) context : getCurrentActivity();
        Context hostCtx = a != null ? a : (context != null ? context.getApplicationContext() : SpotifySettings.getAppContext());
        if (hostCtx != null) {
            try {
                Intent i = new Intent(hostCtx, SpotifySettingsActivity.class);
                if (!(hostCtx instanceof Activity)) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                hostCtx.startActivity(i);
                return;
            } catch (Throwable e) {
                SpotifyLogger.warn("Failed to launch SpotifySettingsActivity, falling back to inline dialog", e);
            }
        }
        if (a != null && !a.isFinishing() && !a.isDestroyed()) {
            a.runOnUiThread(() -> new SpotifySettingsDialog(a).show());
        }
    }

    // ---- Bytecode Hook Bridges ----

    /** Hooked on View.performHapticFeedback when Disable Haptics is active. */
    public static boolean shouldAllowHaptics() {
        return !SpotifySettings.isActive("disable_haptics");
    }

    /** Direct 1-instruction replacement for View.performHapticFeedback(int). */
    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null || SpotifySettings.isActive("disable_haptics")) return false;
        return view.performHapticFeedback(feedbackConstant);
    }

    /** Direct 1-instruction replacement for View.performHapticFeedback(int, int). */
    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (view == null || SpotifySettings.isActive("disable_haptics")) return false;
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    /** Hooked on ComponentActivity/SpotifyMainActivity.onBackPressed(): returns true to consume first Back tap. */
    public static boolean shouldBlockFirstBackPress(Activity activity) {
        if (activity == null || !SpotifySettings.isActive("confirm_before_exit")) return false;
        if (!activity.getClass().getName().endsWith("SpotifyMainActivity")) return false;
        if (!activity.isTaskRoot()) return false;
        long now = SystemClock.uptimeMillis();
        if (now - lastBackPressMs <= DOUBLE_BACK_WINDOW_MS) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        Toast.makeText(activity, SpotifyI18n.t("Press Back again to exit Spotify", "Nhấn Quay lại thêm lần nữa để thoát"),
                Toast.LENGTH_SHORT).show();
        return true;
    }

    /** Hooked on SpotifyMainActivity ancestor dispatchKeyEvent(KeyEvent): long-press volume skips tracks. */
    public static boolean onDispatchKeyEvent(Activity activity, KeyEvent event) {
        if (activity == null || event == null || !SpotifySettings.isActive("volume_key_track_skip")) return false;
        if (activity instanceof SpotifySettingsActivity) return false;
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN) return false;
        if (event.getAction() == KeyEvent.ACTION_DOWN && event.isLongPress()) {
            if (code == KeyEvent.KEYCODE_VOLUME_UP) {
                SpotifyPlaybackExtras.nextTrack(activity);
            } else {
                SpotifyPlaybackExtras.previousTrack(activity);
            }
            return true;
        }
        return false;
    }

    /** Hooked on Smart Shuffle default remote-config getters. */
    public static boolean shouldAllowSmartShuffleDefault(boolean original) {
        if (SpotifySettings.isActive("disable_smart_shuffle_default")) return false;
        return original;
    }

    /** Hooked on Home SwipeRefreshLayout pull-to-refresh flag. */
    public static boolean shouldEnableHomePullToRefresh(boolean original) {
        if (SpotifySettings.isActive("home_pull_to_refresh")) return true;
        return original;
    }

    /** Hooked on android-zephyr native song speed flag getters. */
    public static boolean shouldEnableZephyrSpeed(boolean original) {
        if (SpotifySettings.isActive("playback_speed_zephyr")) return true;
        return original;
    }

    /** Direct 1-instruction replacement for Activity.setRequestedOrientation(int) so Car/Landscape Mode wins cleanly. */
    @SuppressLint("SourceLockedOrientationActivity")
    public static void setRequestedOrientation(Activity activity, int requestedOrientation) {
        if (activity == null) return;
        int effective = requestedOrientation;
        if (!(activity instanceof SpotifySettingsActivity) && SpotifySettings.isActive("orientation_car_mode")) {
            int mode = SpotifySettings.getOrientationMode();
            switch (mode) {
                case 1: effective = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT; break;
                case 2: effective = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE; break;
                case 3: effective = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR; break;
                default: effective = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED; break;
            }
            synchronized (ORIGINAL_ORIENTATIONS) {
                if (!ORIGINAL_ORIENTATIONS.containsKey(activity)) {
                    ORIGINAL_ORIENTATIONS.put(activity, requestedOrientation);
                }
            }
        }
        try {
            activity.setRequestedOrientation(effective);
        } catch (IllegalStateException ignored) {
            // Android API 26 throws IllegalStateException when setting orientation on translucent Activities.
        }
    }

    /** Hooked on apps-music-libs-canvas / video-first RemoteConfig getters when Audio-Only Mode is active. */
    public static boolean shouldAllowCanvasVideo(boolean original) {
        if (SpotifySettings.isActive("audio_only_mode")) return false;
        return original;
    }

    /** Hooked on create_button_enabled / create_menu_entry_point_enabled RemoteConfig getters. */
    public static boolean shouldShowCreateButton(boolean original) {
        if (SpotifySettings.isActive("hide_create_button")) return false;
        return original;
    }

    /** Hooked on android-libs-lyrics enable_fullscreen_track_change RemoteConfig getter. */
    public static boolean shouldEnableLyricsTrackSwipe(boolean original) {
        if (SpotifySettings.isActive("lyrics_studio_comfort")) return true;
        return original;
    }

    /** Hooked on android-libs-concerts-properties promo/nudge RemoteConfig getters. */
    public static boolean shouldShowConcertsPromos(boolean original) {
        if (SpotifySettings.isActive("hide_concerts_promos")) return false;
        return original;
    }

    /** Hooked on BIND_APPWIDGET stock launcher check (<=9.1.x boolean method). */
    public static boolean shouldAllowThirdPartyWidgets(boolean original) {
        if (SpotifySettings.isActive("fix_third_party_widgets")) return true;
        return original;
    }

    /** Hooked on MediaProvider PackageManager.checkPermission("android.permission.BIND_APPWIDGET", pkg) (9.2.4+/9.2.6+). */
    public static int overrideBindWidgetPermissionResult(int permResult) {
        if (SpotifySettings.isActive("fix_third_party_widgets")) {
            return android.content.pm.PackageManager.PERMISSION_GRANTED;
        }
        return permResult;
    }

    /** Direct read replacement for PackageInfo.versionCode field access. */
    public static int getSpoofedVersionCode(PackageInfo info) {
        if (info == null) return 0;
        int realVc = SpotifySettings.getRealVersionCode();
        if (realVc > 0 && info.versionCode == Integer.MAX_VALUE) {
            Context ctx = SpotifySettings.getAppContext();
            if (ctx == null || ctx.getPackageName().equals(info.packageName)) {
                return realVc;
            }
        }
        return info.versionCode;
    }

    /** Direct call replacement for PackageInfo.getLongVersionCode() (API 28+). */
    public static long getSpoofedLongVersionCode(PackageInfo info) {
        if (info == null) return 0L;
        long actual = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
        int realVc = SpotifySettings.getRealVersionCode();
        if (realVc > 0 && actual == (long) Integer.MAX_VALUE) {
            Context ctx = SpotifySettings.getAppContext();
            if (ctx == null || ctx.getPackageName().equals(info.packageName)) {
                return realVc;
            }
        }
        return actual;
    }
}
