/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRuntime.java
// Java 8 / Android API 26+ / Unified lifecycle coordinator, Window.Callback key/touch guard,
// Floating X0R Pill, OLED Night Veil, 120Hz Lock, Touch Lock Overlay & Driving/Desk Big-Button HUD.

package app.zaxor.extension.spotify;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.ActionMode;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.SearchEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class SpotifyRuntime {

    public static final String SHORTCUT_ID = "zaxor_spotify_x0r_settings";
    public static final String DEEP_LINK_SCHEME = "zaxor-spotify";
    public static final String DEEP_LINK_HOST = "settings";

    private static final String TAG_PILL = "zaxor_spotify_x0r_pill";
    private static final String TAG_NIGHT_VEIL = "zaxor_spotify_night_veil";
    private static final String TAG_TOUCH_LOCK = "zaxor_spotify_touch_lock";
    private static final String TAG_DRIVING_HUD = "zaxor_spotify_driving_hud";

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicInteger STARTED_COUNT = new AtomicInteger(0);
    private static final java.util.WeakHashMap<Activity, android.view.ViewTreeObserver.OnGlobalLayoutListener> SETTINGS_WATCHERS =
            new java.util.WeakHashMap<>();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final Set<Window> OWNED_KEEP_AWAKE =
            Collections.newSetFromMap(new WeakHashMap<Window, Boolean>());
    private static volatile WeakReference<Activity> topActivityRef = new WeakReference<>(null);
    private static volatile boolean touchLockActive = false;
    private static volatile boolean drivingHudActive = false;
    private static volatile long lastBackPressMs = 0L;

    private SpotifyRuntime() {
    }

    public static void markApplied(String featureId) {
        SpotifySettings.markApplied(featureId);
    }

    public static void applyPatchDefault(String keyValue) {
        SpotifySettings.applyPatchDefault(keyValue);
    }

    public static void configureSectionCaseMap(String spec) {
        SpotifyHooks.configureSectionCaseMap(spec);
    }

    public static void onApplicationCreate(Context context) {
        if (context == null || !INITIALIZED.compareAndSet(false, true)) return;
        SpotifySettings.init(context);
        SpotifyLogger.init(context);
        SpotifyLogger.installCrashHandler(context.getApplicationContext());
        boolean masterPaused = SpotifySettings.isMasterPaused();
        if (!masterPaused) {
            PodcastSponsors.sync();
            SpotifyProAudioSuite.refreshAccentCache();
            SpotifyAudioGuard.init(context.getApplicationContext());
            SpotifyProAudioSuite.applyVinylReverbFromSettings();
            SpotifyAudiophileApexSuite.init(context.getApplicationContext());
            SpotifyProxyRouter.applyFromSettings();
        }
        if (context instanceof Application) {
            registerLifecycle((Application) context);
        }
        registerDynamicShortcut(context);
        SpotifyLogger.info("Spotify Aurora ready v" + BuildConfig.BUNDLE_VERSION
                + " applied=" + SpotifySettings.getAppliedCount()
                + " paused=" + masterPaused
                + " pkg=" + context.getPackageName());
    }

    private static void registerDynamicShortcut(Context ctx) {
        app.zaxor.aurora.AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                ctx,
                SHORTCUT_ID,
                "Spotify Aurora",
                "Spotify Aurora Settings Hub",
                DEEP_LINK_SCHEME + "://" + DEEP_LINK_HOST,
                SpotifySettingsActivity.class.getName()
        );
    }

    private static void registerLifecycle(Application app) {
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                if (activity instanceof SpotifySettingsActivity) return;
                handleDeepLinkIfPresent(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                STARTED_COUNT.incrementAndGet();
            }

            @Override
            public void onActivityResumed(final Activity activity) {
                topActivityRef = new WeakReference<>(activity);
                if (activity instanceof SpotifySettingsActivity) return;
                if (SpotifySettings.isMasterPaused()) {
                    registerDynamicShortcut(activity);
                    handleDeepLinkIfPresent(activity);
                    syncExclusiveSettingsEntry(activity);
                    if (activity.getWindow() != null) {
                        activity.getWindow().getDecorView().postDelayed(
                                () -> syncExclusiveSettingsEntry(activity), 650L);
                    }
                    return;
                }
                SpotifyAppLock.applyWindowSecurity(activity.getWindow());
                SpotifyAppLock.ensureUnlocked(activity, new Runnable() {
                    @Override
                    public void run() {
                        attachWindowCallback(activity);
                        applyWindowEnhancements(activity);
                        SpotifyProAudioSuite.applyAccentThemeToActivity(activity);
                        registerDynamicShortcut(activity);
                        handleDeepLinkIfPresent(activity);
                        syncExclusiveSettingsEntry(activity);
                        installSettingsFragmentWatcher(activity);
                        maybeShowFirstHubDiscoveryHint(activity);
                        if (activity.getWindow() != null) {
                            activity.getWindow().getDecorView().postDelayed(
                                    () -> syncExclusiveSettingsEntry(activity), 650L);
                        }
                    }
                });
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (STARTED_COUNT.decrementAndGet() <= 0) {
                    STARTED_COUNT.set(0);
                    SpotifyAppLock.onAppBackgrounded();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void handleDeepLinkIfPresent(Activity activity) {
        try {
            if (app.zaxor.aurora.AuroraExclusiveSettingsEntry.consumeOpenHubIntent(activity)) {
                MAIN.post(() -> openSettingsHub(activity));
                return;
            }
            Intent intent = activity.getIntent();
            Uri data = intent != null ? intent.getData() : null;
            if (data != null && DEEP_LINK_SCHEME.equals(data.getScheme()) && DEEP_LINK_HOST.equals(data.getHost())) {
                intent.setData(null);
                openSettingsHub(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void openSettingsHub(Activity host) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        try {
            new SpotifySettingsDialog(host).show();
        } catch (Throwable t) {
            SpotifyLogger.error("openSettingsHub failed", t);
        }
    }

    /**
     * Clean non-root process restart that works identically for stock `com.spotify.music`
     * and cloned packages (`com.spotify.music.x0r`), ensuring cached RemoteConfig flags reload.
     */
    public static boolean restartApp(final Activity activity) {
        Context ctx = activity != null ? activity : SpotifySettings.getAppContext();
        if (ctx == null) return false;
        try {
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            if (launch == null) return false;
            Intent restartIntent = launch.getComponent() != null
                    ? Intent.makeRestartActivityTask(launch.getComponent())
                    : new Intent(launch).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            restartIntent.setPackage(ctx.getPackageName());
            // Issue #199: Start the fresh task and exit synchronously via AuroraMotion.killProcessCleanly()
            // instead of a 150ms delayed killProcess (which kills the newly relaunched Activity on Android 14–17).
            ctx.startActivity(restartIntent);
            if (activity != null && !activity.isFinishing()) {
                try {
                    activity.finishAffinity();
                } catch (Throwable ignored) {
                }
            }
            app.zaxor.aurora.AuroraMotion.killProcessCleanly();
            return true;
        } catch (Throwable t) {
            SpotifyLogger.error("restartApp failed", t);
            return false;
        }
    }

    public static Activity getTopActivity() {
        return topActivityRef.get();
    }

    public static void refreshActiveWindow() {
        final Activity act = topActivityRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        MAIN.post(new Runnable() {
            @Override
            public void run() {
                if (!act.isFinishing() && !act.isDestroyed()) {
                    applyWindowEnhancements(act);
                }
            }
        });
    }

    public static void toggleTouchLock(Activity act) {
        touchLockActive = !touchLockActive;
        if (act != null) applyWindowEnhancements(act);
    }

    public static void toggleDrivingHud(Activity act) {
        drivingHudActive = !drivingHudActive;
        if (act != null) applyWindowEnhancements(act);
    }

    public static boolean isDrivingHudActive() {
        return drivingHudActive;
    }

    public static void applyWindowEnhancements(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        Window w = activity.getWindow();
        if (w == null) return;

        // 1. FLAG_SECURE Recents Shield
        SpotifyAppLock.applyWindowSecurity(w);

        // 2. Keep Screen Awake (owned via WeakHashMap so we never clobber Spotify's own flag)
        try {
            if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.KEEP_AWAKE_ENHANCED_LYRICS)) {
                w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                OWNED_KEEP_AWAKE.add(w);
            } else if (OWNED_KEEP_AWAKE.remove(w)) {
                w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
        } catch (Throwable ignored) {
        }

        // 3. 120Hz High Refresh Rate Lock
        try {
            if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.HIGH_REFRESH_120HZ)) {
                Display disp = activity.getWindowManager().getDefaultDisplay();
                if (disp != null) {
                    Display.Mode best = null;
                    for (Display.Mode m : disp.getSupportedModes()) {
                        if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
                    }
                    if (best != null) {
                        WindowManager.LayoutParams lp = w.getAttributes();
                        if (lp.preferredDisplayModeId != best.getModeId()) {
                            lp.preferredDisplayModeId = best.getModeId();
                            w.setAttributes(lp);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }

        // 4. Driving Landscape Orientation Lock
        try {
            if (drivingHudActive && SpotifySettings.isFeatureActive(SpotifyPatchFeature.DRIVING_DESK_HUD)
                    && SpotifySettings.isDrivingLandscapeLockEnabled()) {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);
            } else if (activity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            }
        } catch (Throwable ignored) {
        }

        // DecorView overlays (Night Veil, Driving HUD, Touch Lock, Floating X0R Pill)
        View decorRaw = w.getDecorView();
        if (!(decorRaw instanceof FrameLayout)) return;
        FrameLayout decor = (FrameLayout) decorRaw;

        syncNightVeil(activity, decor);
        syncDrivingHud(activity, decor);
        syncTouchLockOverlay(activity, decor);
        syncFloatingPill(activity, decor);
    }

    private static void syncNightVeil(Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(TAG_NIGHT_VEIL);
        boolean active = SpotifySettings.isFeatureActive(SpotifyPatchFeature.OLED_NIGHT_VEIL);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        int dim = SpotifySettings.getNightDimPct();
        int warm = SpotifySettings.getNightWarmthPct();
        int alpha = Math.min(205, Math.round((dim * 2.3f) + (warm * 0.9f)));
        int red = Math.min(255, warm * 2);
        int green = Math.min(255, Math.round(warm * 0.95f));
        int color = Color.argb(alpha, red, green, 0);
        if (existing == null) {
            View veil = new View(activity);
            veil.setTag(TAG_NIGHT_VEIL);
            veil.setClickable(false);
            veil.setFocusable(false);
            veil.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            veil.setBackgroundColor(color);
            decor.addView(veil, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(color);
        }
    }

    private static void syncTouchLockOverlay(final Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(TAG_TOUCH_LOCK);
        boolean active = touchLockActive && SpotifySettings.isFeatureActive(SpotifyPatchFeature.TOUCH_LOCK_VOL_SKIP);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;
        FrameLayout blocker = new FrameLayout(activity);
        blocker.setTag(TAG_TOUCH_LOCK);
        blocker.setBackgroundColor(Color.argb(110, 0, 0, 0));
        blocker.setClickable(true);
        blocker.setFocusable(true);

        final TextView badge = new TextView(activity);
        boolean vi = SpotifySettings.isVietnameseUi();
        badge.setText(vi ? "KHÓA CHẠM ĐANG BẬT\nNhấn giữ để mở khóa" : "TOUCH LOCK ACTIVE\nLong-press to unlock");
        badge.setTextColor(Color.WHITE);
        badge.setGravity(Gravity.CENTER);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        int p = dp(activity, 14);
        badge.setPadding(p, p, p, p);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(activity, 20));
        bg.setColor(Color.argb(225, 16, 22, 18));
        bg.setStroke(dp(activity, 2), Color.parseColor("#1DB954"));
        badge.setBackground(bg);
        badge.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                touchLockActive = false;
                applyWindowEnhancements(activity);
                return true;
            }
        });
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        blocker.addView(badge, blp);
        decor.addView(blocker, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void syncDrivingHud(final Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(TAG_DRIVING_HUD);
        boolean active = drivingHudActive && SpotifySettings.isFeatureActive(SpotifyPatchFeature.DRIVING_DESK_HUD);
        if (!active) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) return;

        LinearLayout hud = new LinearLayout(activity);
        hud.setTag(TAG_DRIVING_HUD);
        hud.setOrientation(LinearLayout.VERTICAL);
        hud.setGravity(Gravity.CENTER);
        hud.setBackgroundColor(Color.parseColor("#EE050706"));
        hud.setClickable(true);
        int pad = dp(activity, 20);
        hud.setPadding(pad, pad, pad, pad);

        TextView header = new TextView(activity);
        header.setText(SpotifySettings.isVietnameseUi() ? "SPOTIFY Aurora • CHẾ ĐỘ LÁI XE" : "SPOTIFY Aurora • DRIVING HUD");
        header.setTextColor(Color.parseColor("#1ED760"));
        header.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        header.setTypeface(Typeface.DEFAULT_BOLD);
        header.setGravity(Gravity.CENTER);
        hud.addView(header);

        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(activity, 24);
        hud.addView(row, rlp);

        row.addView(makeHudButton(activity, "<<", Color.parseColor("#22302A"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpotifyAudioGuard.sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            }
        }));
        row.addView(makeHudButton(activity, "PLAY / PAUSE", Color.parseColor("#1DB954"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpotifyAudioGuard.sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            }
        }));
        row.addView(makeHudButton(activity, ">>", Color.parseColor("#22302A"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SpotifyAudioGuard.sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_NEXT);
            }
        }));

        LinearLayout row2 = new LinearLayout(activity);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams r2lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        r2lp.topMargin = dp(activity, 18);
        hud.addView(row2, r2lp);

        row2.addView(makeHudButton(activity, "VOL -", Color.parseColor("#1B2420"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adjustMusicVolume(activity, AudioManager.ADJUST_LOWER);
            }
        }));
        row2.addView(makeHudButton(activity, "VOL +", Color.parseColor("#1B2420"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                adjustMusicVolume(activity, AudioManager.ADJUST_RAISE);
            }
        }));
        row2.addView(makeHudButton(activity, SpotifySettings.isVietnameseUi() ? "ĐÓNG HUD" : "EXIT HUD",
                Color.parseColor("#8B2635"), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        drivingHudActive = false;
                        applyWindowEnhancements(activity);
                    }
                }));

        decor.addView(hud, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static TextView makeHudButton(Activity act, String label, int bgColor, View.OnClickListener l) {
        TextView btn = new TextView(act);
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setGravity(Gravity.CENTER);
        int ph = dp(act, 16);
        int pv = dp(act, 24);
        btn.setPadding(ph, pv, ph, pv);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(act, 18));
        bg.setColor(bgColor);
        bg.setStroke(dp(act, 2), Color.argb(120, 255, 255, 255));
        btn.setBackground(bg);
        btn.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        int m = dp(act, 6);
        lp.setMargins(m, 0, m, 0);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void adjustMusicVolume(Context ctx, int dir) {
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am != null) am.adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI);
        } catch (Throwable ignored) {
        }
    }

    private static void maybeShowFirstHubDiscoveryHint(Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        if (!SpotifySettings.isApplied(SpotifyPatchFeature.X0R_SETTINGS_HUB)) return;
        if (SpotifySettings.isFeatureActive(SpotifyPatchFeature.X0R_SETTINGS_HUB)) return;
        try {
            android.content.SharedPreferences prefs = activity.getApplicationContext()
                    .getSharedPreferences("zaxor_spotify_runtime_hints", Context.MODE_PRIVATE);
            if (prefs.getBoolean("sp_first_hub_hint_v1", false)) return;
            prefs.edit().putBoolean("sp_first_hub_hint_v1", true).apply();
            String lang = SpotifySettings.getLanguage();
            boolean vi = "vi".equalsIgnoreCase(lang)
                    || ("auto".equalsIgnoreCase(lang)
                    && "vi".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage()));
            String msg = vi
                    ? "Spotify Aurora đã bật! Nhấn giữ icon app → 'Spotify X0R Settings' để mở cài đặt."
                    : "Spotify Aurora active! Long-press app icon → 'Spotify X0R Settings' to open Hub.";
            Toast.makeText(activity, msg, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }

    private static boolean hasVisibleSettingsHeader(View root, int depth, int maxY) {
        if (root == null || depth > 18 || root.getVisibility() != View.VISIBLE) return false;
        CharSequence label = (root instanceof android.widget.TextView)
                ? ((android.widget.TextView) root).getText()
                : root.getContentDescription();
        if (label != null) {
            String t = label.toString().trim();
            if ("Settings".equalsIgnoreCase(t)
                    || "Cài đặt".equalsIgnoreCase(t)
                    || "Settings and privacy".equalsIgnoreCase(t)
                    || "Cài đặt và quyền riêng tư".equalsIgnoreCase(t)
                    || "Preferences".equalsIgnoreCase(t)) {
                int[] loc = new int[2];
                root.getLocationInWindow(loc);
                if (loc[1] >= 0 && loc[1] <= maxY) return true;
            }
        }
        if (root instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) root;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (hasVisibleSettingsHeader(vg.getChildAt(i), depth + 1, maxY)) return true;
            }
        }
        return false;
    }

    /**
     * Spotify renders its Settings screen as a Fragment inside MainActivity (without firing a new
     * onActivityResumed). This throttled layout watcher mounts the exclusive "Spotify X0R" row as
     * soon as Settings becomes visible and detaches it cleanly when navigating back.
     */
    private static void installSettingsFragmentWatcher(final Activity activity) {
        if (activity == null || activity instanceof SpotifySettingsActivity) return;
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null) return;
        synchronized (SETTINGS_WATCHERS) {
            if (SETTINGS_WATCHERS.containsKey(activity)) return;
            final long[] lastCheckMs = new long[] { 0L };
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            android.view.ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = android.os.SystemClock.uptimeMillis();
                if (now - lastCheckMs[0] < 450L) return;
                lastCheckMs[0] = now;
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) return;
                syncExclusiveSettingsEntry(act);
            };
            try {
                android.view.ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnGlobalLayoutListener(listener);
                    SETTINGS_WATCHERS.put(activity, listener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity instanceof SpotifySettingsActivity) return;
        try {
            boolean isSettings = app.zaxor.aurora.AuroraExclusiveSettingsEntry.isLikelySettingsScreen(activity, "settings");
            if (!isSettings && activity.getWindow() != null) {
                int maxY = Math.round(200f * activity.getResources().getDisplayMetrics().density);
                isSettings = hasVisibleSettingsHeader(activity.getWindow().getDecorView(), 0, maxY);
            }
            if (isSettings) {
                String lang = SpotifySettings.getLanguage();
                boolean vi = "vi".equalsIgnoreCase(lang)
                        || ("auto".equalsIgnoreCase(lang)
                        && "vi".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage()));
                int active = 0;
                for (SpotifyPatchFeature f : SpotifyPatchFeature.values()) {
                    if (SpotifySettings.isFeatureActive(f)) active++;
                }
                String sub = app.zaxor.aurora.AuroraExclusiveSettingsEntry.formatLiveSubtitle(
                        vi, active, SpotifySettings.isMasterPaused());
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec spec =
                        new app.zaxor.aurora.AuroraExclusiveSettingsEntry.EntrySpec(
                                "Spotify X0R",
                                sub,
                                "STUDIO",
                                Color.parseColor("#1DB954"),
                                Color.parseColor("#0EA5E9"),
                                SpotifySettings.isMasterPaused(),
                                () -> openSettingsHub(activity)
                        );
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
            } else {
                app.zaxor.aurora.AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void syncFloatingPill(final Activity activity, FrameLayout decor) {
        View existing = decor.findViewWithTag(TAG_PILL);
        boolean show = SpotifySettings.isFeatureActive(SpotifyPatchFeature.X0R_SETTINGS_HUB);
        if (!show) {
            if (existing != null) decor.removeView(existing);
            return;
        }
        if (existing != null) {
            existing.bringToFront();
            return;
        }

        final TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("Hub");
        pill.setTextColor(Color.parseColor("#E8FFF0"));
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        int ph = dp(activity, 11);
        int pv = dp(activity, 6);
        pill.setPadding(ph, pv, ph, pv);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(activity, 18));
        bg.setColor(Color.argb(205, 16, 32, 22));
        bg.setStroke(dp(activity, 1), Color.parseColor("#1DB954"));
        pill.setBackground(bg);
        pill.setElevation(dp(activity, 6));

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.gravity = Gravity.TOP | Gravity.END;
        lp.topMargin = dp(activity, 96);
        lp.rightMargin = dp(activity, 12);

        pill.setOnTouchListener(new View.OnTouchListener() {
            private float downRawX, downRawY, startX, startY;
            private boolean dragged;
            private long downAt;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = event.getRawX();
                        downRawY = event.getRawY();
                        startX = v.getX();
                        startY = v.getY();
                        dragged = false;
                        downAt = SystemClock.elapsedRealtime();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - downRawX;
                        float dy = event.getRawY() - downRawY;
                        if (Math.abs(dx) > 10 || Math.abs(dy) > 10) dragged = true;
                        if (dragged) {
                            v.setX(startX + dx);
                            v.setY(startY + dy);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (!dragged) {
                            long held = SystemClock.elapsedRealtime() - downAt;
                            if (held >= 550L && SpotifySettings.isFeatureActive(SpotifyPatchFeature.TOUCH_LOCK_VOL_SKIP)) {
                                toggleTouchLock(activity);
                            } else {
                                openSettingsHub(activity);
                            }
                        }
                        return true;
                    default:
                        return false;
                }
            }
        });
        decor.addView(pill, lp);
    }

    // ---- Window.Callback wrapper: Double-Back Exit & Long-Press Volume-Key Track Skip ----

    private static void attachWindowCallback(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        Window.Callback current = w.getCallback();
        if (current == null || current instanceof SpotifyWindowCallback) return;
        w.setCallback(new SpotifyWindowCallback(current, activity));
    }

    private static final class SpotifyWindowCallback implements Window.Callback {
        private final Window.Callback delegate;
        private final WeakReference<Activity> actRef;
        private boolean volHoldHandled = false;
        private Runnable pendingVolSkip = null;

        SpotifyWindowCallback(Window.Callback delegate, Activity act) {
            this.delegate = delegate;
            this.actRef = new WeakReference<>(act);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent event) {
            final Activity act = actRef.get();
            if (act != null && event != null) {
                int code = event.getKeyCode();
                // 1. Long-Press Volume Up / Down -> Next / Previous track
                if ((code == KeyEvent.KEYCODE_VOLUME_UP || code == KeyEvent.KEYCODE_VOLUME_DOWN)
                        && SpotifySettings.isFeatureActive(SpotifyPatchFeature.TOUCH_LOCK_VOL_SKIP)) {
                    if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                        volHoldHandled = false;
                        final int mediaKey = (code == KeyEvent.KEYCODE_VOLUME_UP)
                                ? KeyEvent.KEYCODE_MEDIA_NEXT : KeyEvent.KEYCODE_MEDIA_PREVIOUS;
                        pendingVolSkip = new Runnable() {
                            @Override
                            public void run() {
                                volHoldHandled = true;
                                SpotifyAudioGuard.sendMediaKey(act, mediaKey);
                            }
                        };
                        MAIN.postDelayed(pendingVolSkip, SpotifySettings.getVolSkipHoldMs());
                    } else if (event.getAction() == KeyEvent.ACTION_UP) {
                        if (pendingVolSkip != null) {
                            MAIN.removeCallbacks(pendingVolSkip);
                            pendingVolSkip = null;
                        }
                        if (volHoldHandled) {
                            volHoldHandled = false;
                            return true;
                        }
                    }
                }
                // 2. Double-Back to Exit Guard on root MainActivity
                if (code == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP
                        && SpotifySettings.isFeatureActive(SpotifyPatchFeature.DOUBLE_BACK_EXIT)
                        && act.isTaskRoot()) {
                    long now = SystemClock.elapsedRealtime();
                    if (now - lastBackPressMs > 2000L) {
                        lastBackPressMs = now;
                        Toast.makeText(act,
                                SpotifySettings.isVietnameseUi()
                                        ? "Bấm Back lần nữa để thoát Spotify"
                                        : "Press Back again to exit Spotify",
                                Toast.LENGTH_SHORT).show();
                        return true;
                    }
                }
            }
            return delegate.dispatchKeyEvent(event);
        }

        private float npDownX = 0f;
        private float npDownY = 0f;
        private boolean npDownInNowPlaying = false;
        private boolean npBlockingVertical = false;

        private static boolean isNowPlayingScreenActive(Activity act) {
            if (act == null || act.isFinishing() || act.isDestroyed()) return false;
            String actName = act.getClass().getName().toLowerCase(java.util.Locale.ROOT);
            if (actName.contains("nowplaying") || actName.contains("npv") || actName.contains("playeractivity")) {
                return true;
            }
            Window w = act.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            if (decor == null) return false;
            int screenW = decor.getWidth();
            int screenH = decor.getHeight();
            if (screenW <= 0 || screenH <= 0) return false;

            // Single-Activity Spotify (9.x): Now Playing covers the entire viewport (hiding bottom nav)
            // and exposes a visible SeekBar or Now Playing / NPV view ID.
            boolean[] found = new boolean[2]; // [0]=hasNowPlayingMarker, [1]=hasVisibleBottomNav
            int[] visited = new int[1];
            scanForNowPlayingMarkers(decor, screenW, screenH, found, visited);
            return found[0] && !found[1];
        }

        private static void scanForNowPlayingMarkers(
                View node, int screenW, int screenH, boolean[] found, int[] visited) {
            if (node == null || !node.isShown() || visited[0] >= 260) return;
            visited[0]++;

            if (node instanceof android.widget.SeekBar && node.getWidth() >= screenW / 2) {
                found[0] = true;
            }
            int id = node.getId();
            if (id != View.NO_ID && id > 0) {
                try {
                    String entry = node.getResources().getResourceEntryName(id);
                    if (entry != null) {
                        String low = entry.toLowerCase(java.util.Locale.ROOT);
                        if (low.contains("now_playing") || low.contains("nowplaying")
                                || low.startsWith("npv_") || low.contains("npv_container")
                                || low.contains("playback_controls") || low.contains("seekbar_container")) {
                            found[0] = true;
                        } else if ((low.contains("bottom_navigation") || low.contains("navigation_bar")
                                || low.equals("tab_bar") || low.contains("main_nav_bar"))
                                && node.getHeight() > 0 && node.getWidth() >= screenW / 2) {
                            int[] loc = new int[2];
                            node.getLocationOnScreen(loc);
                            if (loc[1] >= screenH * 2 / 3) {
                                found[1] = true;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (found[1]) return;
            if (node instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) node;
                int count = vg.getChildCount();
                for (int i = 0; i < count && visited[0] < 260; i++) {
                    scanForNowPlayingMarkers(vg.getChildAt(i), screenW, screenH, found, visited);
                    if (found[1]) return;
                }
            }
        }

        @Override public boolean dispatchKeyShortcutEvent(KeyEvent e) { return delegate.dispatchKeyShortcutEvent(e); }
        @Override public boolean dispatchTouchEvent(MotionEvent e) {
            if (e != null && SpotifySettings.isFeatureActive(SpotifyPatchFeature.NOW_PLAYING_SCROLL_LOCK)) {
                int action = e.getActionMasked();
                if (action == MotionEvent.ACTION_DOWN) {
                    npDownX = e.getRawX();
                    npDownY = e.getRawY();
                    npBlockingVertical = false;
                    // Issue #284: Only engage vertical scroll lock when the Now Playing screen is actually open!
                    npDownInNowPlaying = isNowPlayingScreenActive(actRef.get());
                } else if (action == MotionEvent.ACTION_MOVE && npDownInNowPlaying) {
                    float dx = Math.abs(e.getRawX() - npDownX);
                    float dyUp = npDownY - e.getRawY(); // positive when swiping UP (scrolling down into cards)
                    // Block upward vertical scroll into extra cards while preserving swipe-down to dismiss Now Playing.
                    if (!npBlockingVertical && dyUp > 28f && dyUp > dx * 1.4f) {
                        npBlockingVertical = true;
                    }
                    if (npBlockingVertical) return true;
                } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                    boolean wasBlocking = npBlockingVertical;
                    npBlockingVertical = false;
                    npDownInNowPlaying = false;
                    if (wasBlocking) return true;
                }
            } else {
                npDownInNowPlaying = false;
                npBlockingVertical = false;
            }
            return delegate.dispatchTouchEvent(e);
        }
        @Override public boolean dispatchTrackballEvent(MotionEvent e) { return delegate.dispatchTrackballEvent(e); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { return delegate.dispatchGenericMotionEvent(e); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent e) { return delegate.dispatchPopulateAccessibilityEvent(e); }
        @Override public View onCreatePanelView(int f) { return delegate.onCreatePanelView(f); }
        @Override public boolean onCreatePanelMenu(int f, Menu m) { return delegate.onCreatePanelMenu(f, m); }
        @Override public boolean onPreparePanel(int f, View v, Menu m) { return delegate.onPreparePanel(f, v, m); }
        @Override public boolean onMenuOpened(int f, Menu m) { return delegate.onMenuOpened(f, m); }
        @Override public boolean onMenuItemSelected(int f, MenuItem i) { return delegate.onMenuItemSelected(f, i); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams a) { delegate.onWindowAttributesChanged(a); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean h) { delegate.onWindowFocusChanged(h); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int f, Menu m) { delegate.onPanelClosed(f, m); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent e) { return delegate.onSearchRequested(e); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c) { return delegate.onWindowStartingActionMode(c); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback c, int t) { return delegate.onWindowStartingActionMode(c, t); }
        @Override public void onActionModeStarted(ActionMode m) { delegate.onActionModeStarted(m); }
        @Override public void onActionModeFinished(ActionMode m) { delegate.onActionModeFinished(m); }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
