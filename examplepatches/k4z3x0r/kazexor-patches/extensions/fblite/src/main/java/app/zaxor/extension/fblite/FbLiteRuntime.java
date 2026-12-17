/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteRuntime.java
// Java / Android API 26+ / Activity lifecycle runtime: Exclusive Settings Entry, Floating Pill (default OFF), OLED, 120Hz, Veil & Audio

package app.zaxor.extension.fblite;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.Display;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class FbLiteRuntime {

    private static final String TAG_PILL = "kazexor_fblite_x0r_pill";
    private static final String TAG_VEIL = "kazexor_fblite_oled_veil";
    private static final int FB_BLUE = 0xFF1877F2;
    private static final int FB_CYAN = 0xFF00C6FF;

    private static volatile boolean installed;
    private static volatile int resumedActivities = 0;
    private static volatile String lastSanitizedClip = null;
    private static volatile boolean sessionMutedApplied = false;
    private static volatile long lastBackPressMs = 0L;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final WeakHashMap<Activity, android.view.ViewTreeObserver.OnGlobalLayoutListener> SETTINGS_WATCHERS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, android.view.ViewTreeObserver.OnScrollChangedListener> SCROLL_DECLUTTER_WATCHERS = new WeakHashMap<>();
    private static final WeakHashMap<Activity, android.view.ViewTreeObserver.OnGlobalLayoutListener> LAYOUT_DECLUTTER_WATCHERS = new WeakHashMap<>();

    private FbLiteRuntime() {}

    public static void install(Context ctx) {
        if (installed || ctx == null) return;
        Context appCtx = ctx.getApplicationContext();
        if (!(appCtx instanceof Application)) return;
        installed = true;
        installClipboardSanitizer(appCtx);

        ((Application) appCtx).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                FbLiteSurfaceEngine.interceptActivityIfNeeded(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {}

            @Override
            public void onActivityResumed(Activity activity) {
                if (activity == null) return;
                if (FbLiteSurfaceEngine.interceptActivityIfNeeded(activity)) return;
                resumedActivities++;
                FbLiteReelsAndFontEngine.onForeground();
                FbLiteAppLock.onActivityResumed(activity);
                enforceAudioRules(activity);
                applyWindowPreferences(activity);
                FbLiteApexVaultAndGuardEngine.applyForceSdrAntiHdr(activity);
                applyFontScaleIfEnabled(activity);
                if (!(activity instanceof FbLiteSettingsActivity)) {
                    AuroraBackExitGuard.sync(
                            activity,
                            FbLiteHooks::shouldInterceptBackPress,
                            "Facebook Lite"
                    );
                    FbLiteApexVaultAndGuardEngine.registerFlipSensor(activity);
                    syncFloatingPill(activity);
                    syncExclusiveSettingsEntry(activity);
                    AuroraExclusiveSettingsEntry.ensureLauncherShortcut(
                            activity,
                            "kazexor_fblite_settings",
                            "Facebook Lite X0R",
                            "Facebook Lite X0R Settings Hub",
                            "zaxor-fblite://settings"
                    );
                    attachBedtimeVeil(activity);
                    scheduleDeclutterPass(activity);
                    installLiveDeclutterWatchers(activity);
                    FbLiteReelsAndFontEngine.checkDoomscrollFocusGuard(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                removeLiveDeclutterWatchers(activity);
                FbLiteApexVaultAndGuardEngine.unregisterFlipSensor();
                resumedActivities = Math.max(0, resumedActivities - 1);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                if (resumedActivities == 0) {
                    sessionMutedApplied = false;
                    FbLiteAppLock.lockSession();
                    FbLiteReelsAndFontEngine.onBackground();
                    FbLiteSurfaceEngine.cleanCacheIfNeeded(activity, false);
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}

            @Override
            public void onActivityDestroyed(Activity activity) {
                removeLiveDeclutterWatchers(activity);
            }
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || activity instanceof FbLiteSettingsActivity) return false;
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.uptimeMillis();
        if (now - lastBackPressMs < 2000L) {
            lastBackPressMs = 0L;
            return false;
        }
        lastBackPressMs = now;
        boolean vi = FbLiteSettings.isVietnamese();
        Toast.makeText(activity, vi ? "Nhấn Back lần nữa để thoát" : "Press Back again to exit", Toast.LENGTH_SHORT).show();
        return true;
    }

    private static void installClipboardSanitizer(final Context appCtx) {
        try {
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    if (!cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (raw.equals(lastSanitizedClip)) return;
                    String cleaned = FbLiteHooks.sanitizeClipboardText(raw);
                    if (cleaned != null && !cleaned.equals(raw)) {
                        lastSanitizedClip = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("Facebook Lite Clean Link", cleaned));
                    }
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void enforceAudioRules(Activity activity) {
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            if (!sessionMutedApplied && FbLiteSettings.isFeatureActive(FbLitePatchFeature.VIDEO_AUTO_MUTE)) {
                sessionMutedApplied = true;
                am.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0);
                return;
            }
            if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.EAR_VOLUME_CEILING)) {
                int maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int cap = Math.round(maxVol * (FbLiteSettings.getEarCeilingPercent() / 100f));
                int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                if (cur > cap) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyWindowPreferences(Activity activity) {
        Window w = activity.getWindow();
        if (w == null) return;
        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.KEEP_SCREEN_AWAKE)) {
            w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        } else {
            w.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        app.zaxor.aurora.AuroraWindowPrivacy.privacy(w,
                FbLiteSettings.isFeatureActive(FbLitePatchFeature.RECENTS_PRIVACY_VEIL));
        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.OLED_BLACK)) {
            try {
                w.getDecorView().setBackgroundColor(Color.BLACK);
                w.setStatusBarColor(Color.BLACK);
                w.setNavigationBarColor(Color.BLACK);
            } catch (Throwable ignored) {
            }
        }
        if (FbLiteSettings.isFeatureActive(FbLitePatchFeature.REFRESH_120HZ)) {
            applyHighRefreshRate(activity, w);
        }
    }

    private static void applyHighRefreshRate(Activity activity, Window w) {
        try {
            Display d = Build.VERSION.SDK_INT >= 30
                    ? Api30Helper.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (d == null) return;
            Display.Mode best = null;
            for (Display.Mode m : d.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                w.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    private static void applyFontScaleIfEnabled(Activity activity) {
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.FONT_SCALE)) return;
        try {
            float scale = FbLiteSettings.getFontScalePercent() / 100f;
            Configuration cfg = activity.getResources().getConfiguration();
            if (Math.abs(cfg.fontScale - scale) > 0.01f) {
                cfg.fontScale = scale;
                activity.getResources().updateConfiguration(cfg, activity.getResources().getDisplayMetrics());
            }
        } catch (Throwable ignored) {
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        boolean shouldShow = FbLiteSettings.isApplied(FbLitePatchFeature.SETTINGS_HUB)
                && FbLiteSettings.isFloatingPillEnabled();
        if (!shouldShow) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;

        float dp = activity.getResources().getDisplayMetrics().density;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(11.5f);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(Math.round(12 * dp), Math.round(7 * dp), Math.round(12 * dp), Math.round(7 * dp));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{FB_BLUE, FB_CYAN}
        );
        bg.setCornerRadius(20 * dp);
        pill.setBackground(bg);
        pill.setElevation(8 * dp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END | Gravity.CENTER_VERTICAL
        );
        lp.setMarginEnd(Math.round(10 * dp));
        pill.setOnClickListener(v -> FbLiteSettingsDialog.show(activity));
        pill.setOnTouchListener(new View.OnTouchListener() {
            float downY;
            float startY;
            boolean dragged;

            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downY = ev.getRawY();
                        startY = v.getTranslationY();
                        dragged = false;
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        float dy = ev.getRawY() - downY;
                        if (Math.abs(dy) > 8f) {
                            dragged = true;
                            v.setTranslationY(startY + dy);
                            return true;
                        }
                        return false;
                    case MotionEvent.ACTION_UP:
                        return dragged;
                    default:
                        return false;
                }
            }
        });
        root.addView(pill, lp);
    }

    private static void syncExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (!FbLiteSettings.isApplied(FbLitePatchFeature.SETTINGS_HUB)) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        evaluateExclusiveSettingsEntry(activity);
        installSettingsWatcher(activity);
    }

    private static void evaluateExclusiveSettingsEntry(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean onSettings = AuroraExclusiveSettingsEntry.isLikelySettingsScreen(
                activity, "settings", "preferences");
        if (!onSettings) {
            AuroraExclusiveSettingsEntry.detachFromActivity(activity);
            return;
        }
        boolean vi = FbLiteSettings.isVietnamese();
        int active = FbLiteSettings.activeCount();
        int applied = FbLiteSettings.appliedCount();
        String sub = vi
                ? (active + "/" + applied + " tính năng đang bật • Aurora v6.0")
                : (active + "/" + applied + " features active • Aurora v6.0");
        AuroraExclusiveSettingsEntry.EntrySpec spec = new AuroraExclusiveSettingsEntry.EntrySpec(
                "Facebook Lite X0R",
                sub,
                "X0R",
                FB_BLUE,
                FB_CYAN,
                FbLiteSettings.isMasterPaused(),
                () -> FbLiteSettingsDialog.show(activity)
        );
        AuroraExclusiveSettingsEntry.attachToSettingsActivity(activity, spec);
    }

    private static void installSettingsWatcher(final Activity activity) {
        Window w = activity.getWindow();
        final View decor = w != null ? w.getDecorView() : null;
        if (decor == null) return;
        synchronized (SETTINGS_WATCHERS) {
            if (SETTINGS_WATCHERS.containsKey(activity)) return;
            final long[] lastCheckMs = new long[] { 0L };
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            android.view.ViewTreeObserver.OnGlobalLayoutListener listener = () -> {
                long now = SystemClock.uptimeMillis();
                if (now - lastCheckMs[0] < 450L) return;
                lastCheckMs[0] = now;
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) return;
                try {
                    evaluateExclusiveSettingsEntry(act);
                } catch (Throwable ignored) {
                }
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

    private static void attachBedtimeVeil(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_VEIL);
        if (!FbLiteSettings.isFeatureActive(FbLitePatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = Math.round(255f * (FbLiteSettings.getVeilAlphaPercent() / 100f));
        int color = Color.argb(alpha, 0, 0, 0);
        if (existing != null) {
            existing.setBackgroundColor(color);
            return;
        }
        View veil = new View(activity);
        veil.setTag(TAG_VEIL);
        veil.setBackgroundColor(color);
        veil.setClickable(false);
        veil.setFocusable(false);
        root.addView(veil, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
    }

    private static void scheduleDeclutterPass(Activity activity) {
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        MAIN.postDelayed(() -> {
            Activity act = ref.get();
            if (act != null && !act.isFinishing()) {
                FbLiteSurfaceEngine.runDeclutterPass(act);
                FbLiteSurfaceEngine.runNavBarDeclutterPass(act);
                FbLiteApexVaultAndGuardEngine.hideStoriesAndReelsShelves(act);
                FbLiteApexVaultAndGuardEngine.captureVisibleMessages(act);
                FbLiteReelsAndFontEngine.applySystemFonts(act);
                FbLiteReelsAndFontEngine.applyCopyStudioPass(act);
                FbLiteReelsAndFontEngine.runCreatorProfileRoutingPass(act);
                FbLiteReelsAndFontEngine.syncVideoAndReelsControls(act);
            }
        }, 450L);
    }

    /**
     * Watches Feed scrolls & Reels view updates (debounced 240ms) so newly rendered Sponsored
     * cards and Reels ads are hidden immediately as the user scrolls inside MainActivity.
     */
    private static void installLiveDeclutterWatchers(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        final View decor = activity.getWindow().getDecorView();
        if (decor == null) return;
        synchronized (SCROLL_DECLUTTER_WATCHERS) {
            if (SCROLL_DECLUTTER_WATCHERS.containsKey(activity)) return;
            final long[] lastRunMs = new long[] { 0L };
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            final Runnable trigger = () -> {
                long now = SystemClock.uptimeMillis();
                if (now - lastRunMs[0] < 240L) return;
                lastRunMs[0] = now;
                Activity act = actRef.get();
                if (act == null || act.isFinishing() || act.isDestroyed()) return;
                try {
                    FbLiteSurfaceEngine.runDeclutterPass(act);
                    FbLiteApexVaultAndGuardEngine.hideStoriesAndReelsShelves(act);
                } catch (Throwable ignored) {
                }
            };
            android.view.ViewTreeObserver.OnScrollChangedListener scrollListener = trigger::run;
            android.view.ViewTreeObserver.OnGlobalLayoutListener layoutListener = trigger::run;
            try {
                android.view.ViewTreeObserver vto = decor.getViewTreeObserver();
                if (vto != null && vto.isAlive()) {
                    vto.addOnScrollChangedListener(scrollListener);
                    vto.addOnGlobalLayoutListener(layoutListener);
                    SCROLL_DECLUTTER_WATCHERS.put(activity, scrollListener);
                    LAYOUT_DECLUTTER_WATCHERS.put(activity, layoutListener);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    private static void removeLiveDeclutterWatchers(final Activity activity) {
        if (activity == null) return;
        android.view.ViewTreeObserver.OnScrollChangedListener scrollListener;
        android.view.ViewTreeObserver.OnGlobalLayoutListener layoutListener;
        synchronized (SCROLL_DECLUTTER_WATCHERS) {
            scrollListener = SCROLL_DECLUTTER_WATCHERS.remove(activity);
            layoutListener = LAYOUT_DECLUTTER_WATCHERS.remove(activity);
        }
        if (scrollListener == null && layoutListener == null) return;
        try {
            Window w = activity.getWindow();
            View decor = w != null ? w.getDecorView() : null;
            android.view.ViewTreeObserver vto = decor != null ? decor.getViewTreeObserver() : null;
            if (vto != null && vto.isAlive()) {
                if (scrollListener != null) vto.removeOnScrollChangedListener(scrollListener);
                if (layoutListener != null) vto.removeOnGlobalLayoutListener(layoutListener);
            }
        } catch (Throwable ignored) {
        }
    }

    private static final class Api30Helper {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }
}
