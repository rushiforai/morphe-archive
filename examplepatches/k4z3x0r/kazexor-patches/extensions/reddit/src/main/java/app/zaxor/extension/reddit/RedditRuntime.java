/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditRuntime.java

package app.zaxor.extension.reddit;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Display;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraReflectCache;

public final class RedditRuntime {

    private static final String SETTINGS_URI = "zaxor-reddit://settings";
    private static final String SHORTCUT_ID = "zaxor_reddit_settings";
    private static final String TAG_PILL = "zaxor_rd_floating_pill";
    private static final String TAG_DIMMER = "zaxor_rd_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_rd_panic_veil";
    private static final String TAG_SCROLL_TOP = "zaxor_rd_scroll_top_zone";

    private static final List<String> PROMOTED_MARKERS = Arrays.asList("promoted", "được quảng bá", "sponsored");
    private static final List<String> RECOMMENDED_MARKERS = Arrays.asList(
            "recommended for you", "because you visited", "popular near you", "similar to r/", "reddit answers"
    );

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long lastBackPressMs = 0L;
    private static volatile long lastTopTapMs = 0L;
    private static volatile boolean sanitizingClipboard = false;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private RedditRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        RedditSettings.init(app);
        RedditPowerToolsEngine.applyNetworkProxyPolicy();
        RedditPowerToolsEngine.upgradeNotificationChannels(app);
        installShortcut(app);
        installClipboardGuard(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                RedditAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                RedditAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsScreenActivity") && !cls.contains("RedditSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("MainActivity")) {
                    syncFloatingPill(activity);
                    scheduleDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                RedditAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !RedditSettings.isActive(RedditPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                RedditSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Reddit" : "Press Back again to exit Reddit",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof RedditSettingsActivity) return;
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, RedditSettings.isActive(RedditPatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, RedditAppLock.isLocked());
            if (RedditSettings.isActive(RedditPatchFeature.KEEP_SCREEN_AWAKE)
                    || RedditSettings.isActive(RedditPatchFeature.LONGFORM_READING_COMFORT)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (RedditSettings.isActive(RedditPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (RedditSettings.isActive(RedditPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            if (RedditSettings.isActive(RedditPatchFeature.TRANSPARENT_BARS_IMMERSIVE)) {
                window.setStatusBarColor(Color.TRANSPARENT);
                window.setNavigationBarColor(Color.TRANSPARENT);
            }
            String clsName = activity.getClass().getName();
            if (RedditSettings.isActive(RedditPatchFeature.MEDIA_VIEWER_BLACK_LOCK)
                    && (clsName.contains("Media") || clsName.contains("Gallery") || clsName.contains("Video"))) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            }
            installKeyCallbackWrapper(activity, window);
            AuroraBackExitGuard.sync(activity, RedditHooks::shouldInterceptBackPress, "Reddit");
            syncSavedImageAttributionPref(activity);
            syncScrollTopDoubleTapZone(activity);
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
            RedditPowerToolsEngine.syncParentCommentJumper(activity);
            RedditPowerToolsEngine.syncFeedAutoScrollOverlay(activity);
        } catch (Throwable ignored) {}
    }

    private static void installKeyCallbackWrapper(final Activity activity, Window window) {
        if (!RedditSettings.isActive(RedditPatchFeature.VOLUME_KEY_NAV)) return;
        final Window.Callback orig = window.getCallback();
        if (orig == null || orig.getClass().getName().contains("$Proxy")) return;
        try {
            Window.Callback wrapped = (Window.Callback) java.lang.reflect.Proxy.newProxyInstance(
                    Window.Callback.class.getClassLoader(),
                    new Class<?>[]{Window.Callback.class},
                    (proxy, method, args) -> {
                        if ("dispatchKeyEvent".equals(method.getName())
                                && args != null && args.length == 1
                                && args[0] instanceof android.view.KeyEvent) {
                            if (RedditPowerToolsEngine.handleVolumeKeyNavigation(activity, (android.view.KeyEvent) args[0])) {
                                return Boolean.TRUE;
                            }
                        }
                        return method.invoke(orig, args);
                    });
            window.setCallback(wrapped);
        } catch (Throwable ignored) {}
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? activity.getDisplay()
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) best = m;
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!RedditSettings.isActive(RedditPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (RedditSettings.getDimmerAlpha() * 255) / 100;
        int tint = Color.argb(alpha, 255, 145, 55);
        if (existing == null) {
            View overlay = new View(activity);
            overlay.setTag(TAG_DIMMER);
            overlay.setClickable(false);
            overlay.setFocusable(false);
            overlay.setBackgroundColor(tint);
            root.addView(overlay, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            existing.setBackgroundColor(tint);
        }
    }

    public static void syncFloatingPill(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_PILL);
        if (!RedditSettings.isFloatingPillEnabled() || !RedditSettings.isApplied(RedditPatchFeature.SETTINGS_HUB)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        TextView pill = new TextView(activity);
        pill.setTag(TAG_PILL);
        pill.setText("X0R");
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f);
        int padH = Math.round(10 * activity.getResources().getDisplayMetrics().density);
        int padV = Math.round(5 * activity.getResources().getDisplayMetrics().density);
        pill.setPadding(padH, padV, padH, padV);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFFFF4500);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> RedditSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!RedditSettings.isApplied(RedditPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = RedditSettings.isVietnamese();
            int active = 0;
            for (RedditPatchFeature f : RedditPatchFeature.values()) {
                if (RedditSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Reddit X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, RedditSettings.isSafeMode()),
                            "X0R",
                            0xFFFF4500,
                            0xFFFF8717,
                            RedditSettings.isSafeMode(),
                            () -> RedditSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean hasActiveUiPolicyPass() {
        return RedditSettings.isActive(RedditPatchFeature.PROMOTED_FILTER)
                || RedditSettings.isActive(RedditPatchFeature.RECOMMENDED_AI_HIDER)
                || RedditSettings.isActive(RedditPatchFeature.SPOILER_KEYWORD_SHIELD)
                || RedditSettings.isActive(RedditPatchFeature.JOIN_COMMUNITY_NAG_HIDER)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_AWARDS_GOLD_BUTTONS)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_TRENDING_SEARCH_BANNER)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_RELATED_POSTS_FOOTER)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_RECENTLY_VISITED_SIDEBAR)
                || RedditSettings.isActive(RedditPatchFeature.DISABLE_VOTE_HAPTICS)
                || RedditSettings.isActive(RedditPatchFeature.DISABLE_MIDSCROLL_REFRESH)
                || RedditSettings.isActive(RedditPatchFeature.HIGH_CONTRAST_LINKS_QUOTES)
                || RedditSettings.isActive(RedditPatchFeature.LONGFORM_READING_COMFORT)
                || RedditSettings.isActive(RedditPatchFeature.COMPACT_MONOSPACE_READER)
                || RedditSettings.isActive(RedditPatchFeature.COMMENT_RAINBOW_INDENT)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_HIGHLIGHTS_STREAMS)
                || RedditSettings.isActive(RedditPatchFeature.HIDE_SEARCH_ASK_CLUTTER)
                || RedditSettings.isActive(RedditPatchFeature.FINER_TEXT_AND_FONT);
    }

    private static void scheduleDeclutter(final Activity activity) {
        if (!hasActiveUiPolicyPass() || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndHideCards(decor), 900L);
    }

    private static void scanAndHideCards(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        if (RedditSettings.isActive(RedditPatchFeature.DISABLE_VOTE_HAPTICS)) {
            v.setHapticFeedbackEnabled(false);
        }
        if (RedditSettings.isActive(RedditPatchFeature.DISABLE_MIDSCROLL_REFRESH)
                && v.getClass().getName().contains("SwipeRefreshLayout")) {
            try {
                Method distMethod = AuroraReflectCache.findPublicMethod(
                        v.getClass(), "setDistanceToTriggerSync", int.class);
                if (distMethod != null) {
                    distMethod.invoke(v, Integer.valueOf(999999));
                }
            } catch (Throwable ignored) {}
        }
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            if (RedditSettings.isActive(RedditPatchFeature.HIGH_CONTRAST_LINKS_QUOTES)
                    || RedditSettings.isActive(RedditPatchFeature.LONGFORM_READING_COMFORT)) {
                tv.setLinkTextColor(0xFF38BDF8);
            }
            if (RedditSettings.isActive(RedditPatchFeature.COMPACT_MONOSPACE_READER)) {
                CharSequence rawText = tv.getText();
                if (rawText != null && (rawText.toString().contains("```") || rawText.toString().contains("    "))) {
                    tv.setTypeface(Typeface.MONOSPACE);
                }
            }
            CharSequence cs = tv.getText();
            if (cs != null && shouldFilterText(cs.toString())) {
                View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                target.setVisibility(View.GONE);
                return;
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) scanAndHideCards(vg.getChildAt(i));
        }
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.trim().toLowerCase(Locale.ROOT);
        if (RedditSettings.isActive(RedditPatchFeature.PROMOTED_FILTER)) {
            for (String m : PROMOTED_MARKERS) {
                if (lower.equals(m)) return true;
            }
        }
        if (RedditSettings.isActive(RedditPatchFeature.RECOMMENDED_AI_HIDER)) {
            for (String m : RECOMMENDED_MARKERS) {
                if (lower.equals(m) || lower.startsWith(m)) return true;
            }
        }
        if (RedditSettings.isActive(RedditPatchFeature.JOIN_COMMUNITY_NAG_HIDER)
                && (lower.equals("join community") || lower.contains("updates from this community"))) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_AWARDS_GOLD_BUTTONS)
                && (lower.equals("give award") || lower.equals("give gold"))) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_TRENDING_SEARCH_BANNER)
                && lower.equals("trending today")) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_RELATED_POSTS_FOOTER)
                && (lower.equals("more posts you may like") || lower.equals("related posts"))) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_RECENTLY_VISITED_SIDEBAR)
                && lower.equals("recently visited")) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_HIGHLIGHTS_STREAMS)
                && (lower.equals("community highlights") || lower.equals("happening now"))) {
            return true;
        }
        if (RedditSettings.isActive(RedditPatchFeature.HIDE_SEARCH_ASK_CLUTTER)
                && (lower.equals("people also search for") || lower.equals("ask reddit"))) {
            return true;
        }
        return RedditFeedFilterStudio.matchesTitleOrBodyText(raw);
    }

    private static void syncSavedImageAttributionPref(Context context) {
        if (!RedditSettings.isActive(RedditPatchFeature.IMAGE_WATERMARK_REMOVER)) return;
        try {
            String defaultPrefsName = context.getPackageName() + "_preferences";
            SharedPreferences sp = context.getSharedPreferences(defaultPrefsName, Context.MODE_PRIVATE);
            if (sp != null && sp.getBoolean("saved_image_attribution", false)) {
                sp.edit().putBoolean("saved_image_attribution", false).apply();
            }
        } catch (Throwable ignored) {}
    }

    private static void syncScrollTopDoubleTapZone(final Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_SCROLL_TOP);
        if (!RedditSettings.isActive(RedditPatchFeature.SCROLL_TOP_DOUBLETAP)
                || !activity.getClass().getName().contains("MainActivity")) {
            if (existing != null) root.removeView(existing);
            return;
        }
        if (existing != null) return;
        View zone = new View(activity);
        zone.setTag(TAG_SCROLL_TOP);
        zone.setBackgroundColor(Color.TRANSPARENT);
        zone.setOnClickListener(v -> {
            long now = SystemClock.elapsedRealtime();
            if (now - lastTopTapMs < 400L) {
                scrollFirstScrollableToTop(root);
                lastTopTapMs = 0L;
            } else {
                lastTopTapMs = now;
            }
        });
        int widthPx = Math.round(120 * activity.getResources().getDisplayMetrics().density);
        int heightPx = Math.round(28 * activity.getResources().getDisplayMetrics().density);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                widthPx, heightPx, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        root.addView(zone, lp);
    }

    private static boolean scrollFirstScrollableToTop(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return false;
        if (v instanceof ScrollView) {
            ((ScrollView) v).smoothScrollTo(0, 0);
            return true;
        }
        if (v.getClass().getName().contains("RecyclerView")) {
            try {
                Method m = AuroraReflectCache.findPublicMethod(v.getClass(), "scrollToPosition", int.class);
                if (m != null) {
                    m.invoke(v, Integer.valueOf(0));
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                if (scrollFirstScrollableToTop(vg.getChildAt(i))) return true;
            }
        }
        return false;
    }

    private static void installClipboardGuard(final Application app) {
        try {
            final ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                if (sanitizingClipboard) return;
                if (!RedditSettings.isActive(RedditPatchFeature.CLEAN_SHARE_URL_SANITIZER)
                        && !RedditSettings.isActive(RedditPatchFeature.LINK_SANITIZER)
                        && !RedditSettings.isIncognitoClipboardEnabled()) {
                    return;
                }
                try {
                    ClipData current = cm.getPrimaryClip();
                    if (current == null || current.getItemCount() == 0) return;
                    CharSequence cs = current.getItemAt(0).getText();
                    if (cs == null || !cs.toString().contains("reddit.com")) return;
                    ClipData sanitized = RedditHooks.sanitizeOutgoingClipData(current);
                    if (sanitized != current) {
                        sanitizingClipboard = true;
                        try {
                            cm.setPrimaryClip(sanitized);
                        } finally {
                            sanitizingClipboard = false;
                        }
                    }
                } catch (Throwable ignored) {
                    sanitizingClipboard = false;
                }
            });
        } catch (Throwable ignored) {}
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!RedditSettings.isActive(RedditPatchFeature.FLIP_TO_HIDE_PANIC)) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm == null) return;
            Sensor accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accel == null) return;
            unregisterFlipGuard(activity);
            flipListener = new SensorEventListener() {
                @Override
                public void onSensorChanged(SensorEvent event) {
                    float z = event.values[2];
                    long now = SystemClock.elapsedRealtime();
                    if (z <= -7.5f) {
                        if (faceDownSinceMs == 0L) faceDownSinceMs = now;
                        if (now - faceDownSinceMs >= 250L) showPanicVeil(activity);
                    } else {
                        faceDownSinceMs = 0L;
                    }
                }
                @Override public void onAccuracyChanged(Sensor sensor, int accuracy) {}
            };
            sm.registerListener(flipListener, accel, SensorManager.SENSOR_DELAY_UI);
        } catch (Throwable ignored) {}
    }

    private static void unregisterFlipGuard(Activity activity) {
        if (flipListener == null || activity == null) return;
        try {
            SensorManager sm = (SensorManager) activity.getSystemService(Context.SENSOR_SERVICE);
            if (sm != null) sm.unregisterListener(flipListener);
        } catch (Throwable ignored) {}
        flipListener = null;
        faceDownSinceMs = 0L;
    }

    private static void showPanicVeil(final Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        if (root.findViewWithTag(TAG_PANIC) != null) return;
        View veil = new View(activity);
        veil.setTag(TAG_PANIC);
        veil.setBackgroundColor(Color.BLACK);
        veil.setClickable(true);
        veil.setOnClickListener(v -> root.removeView(v));
        root.addView(veil, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private static void installShortcut(Context ctx) {
        if (Build.VERSION.SDK_INT < 25) return;
        try {
            ShortcutManager sm = ctx.getSystemService(ShortcutManager.class);
            if (sm == null) return;
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(SETTINGS_URI));
            i.setPackage(ctx.getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ShortcutInfo info = new ShortcutInfo.Builder(ctx, SHORTCUT_ID)
                    .setShortLabel("Reddit X0R")
                    .setLongLabel(RedditSettings.isVietnamese() ? "Cài đặt Reddit X0R" : "Reddit X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }
}
