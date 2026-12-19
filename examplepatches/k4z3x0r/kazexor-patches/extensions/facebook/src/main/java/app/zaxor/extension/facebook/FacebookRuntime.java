/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookRuntime.java
// Java / Android API 26+ / Lifecycle runtime, Vivo badge sync, Tigon HD saver, 10-icon switcher & 52-switch engine

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.SystemClock;
import android.provider.MediaStore;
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
import android.widget.TextView;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;
import app.zaxor.aurora.AuroraOemBadgeSync;

public final class FacebookRuntime {

    private static final String SETTINGS_URI = "zaxor-facebook://settings";
    private static final String SHORTCUT_ID = "zaxor_facebook_settings";
    private static final String DEFAULT_LAUNCHER_CLASS = "com.facebook.katana.LoginActivity";
    private static final String TAG_PILL = "zaxor_fb_floating_pill";
    private static final String TAG_DIMMER = "zaxor_fb_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_fb_panic_veil";
    private static final int MAX_OBSERVED_MEDIA = 36;

    public static final String[] BUILTIN_LAUNCHER_ICON_ALIASES = {
            "com.facebook.katana.LoginActivity",
            "com.facebook.katana.LoginActivity.blue_fb",
            "com.facebook.katana.LoginActivity.katana",
            "com.facebook.katana.LoginActivity.quiet_cool",
            "com.facebook.katana.LoginActivity.dreamy_ic",
            "com.facebook.katana.LoginActivity.loved_ic",
            "com.facebook.katana.LoginActivity.fierce_ic",
            "com.facebook.katana.LoginActivity.vaporwave_ic",
            "com.facebook.katana.LoginActivity.fab_ic",
            "com.facebook.katana.LoginActivity.worldcup_ic"
    };

    private static final ExecutorService MEDIA_IO = Executors.newSingleThreadExecutor();
    private static final CopyOnWriteArrayList<String> OBSERVED_MEDIA_URLS = new CopyOnWriteArrayList<>();

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile long sessionStartMs = 0L;
    private static volatile long lastDoomscrollToastMs = 0L;
    private static volatile long lastBackPressMs = 0L;
    private static volatile long lastPausedAtMs = 0L;
    private static volatile String lastCleanedClipboard = null;
    private static volatile boolean reelsSessionMuted = false;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private static final List<String> SPONSORED_MARKERS = Arrays.asList(
            "sponsored", "được tài trợ", "paid partnership", "quan hệ đối tác trả phí"
    );
    private static final List<String> META_AI_MARKERS = Arrays.asList(
            "ask meta ai", "hỏi meta ai", "meta ai"
    );
    private static final List<String> PYMK_MARKERS = Arrays.asList(
            "people you may know", "những người bạn có thể biết"
    );
    private static final List<String> REELS_STORIES_MARKERS = Arrays.asList(
            "reels and short videos", "thước phim và video ngắn", "create story", "tạo tin"
    );
    private static final List<String> SUGGESTED_GROUPS_MARKERS = Arrays.asList(
            "suggested for you", "gợi ý cho bạn", "groups you might like", "nhóm bạn có thể thích", "suggested groups"
    );
    private static final List<String> BOOST_SELLER_MARKERS = Arrays.asList(
            "boost post", "quảng cáo bài viết", "boost reel", "quảng cáo thước phim", "boost listing"
    );
    private static final List<String> MEMORIES_EVENTS_MARKERS = Arrays.asList(
            "on this day", "ngày này năm xưa", "events you may like", "sự kiện gợi ý", "your memories on facebook"
    );
    private static final List<String> CREATOR_FOLLOW_MARKERS = Arrays.asList(
            "people you may follow", "reels creators", "suggested creators", "nhà sáng tạo gợi ý"
    );
    private static final List<String> ACTIVE_ONLINE_MARKERS = Arrays.asList(
            "active now", "đang hoạt động"
    );
    private static final List<String> COMPACT_COMPOSER_MARKERS = Arrays.asList(
            "create room", "phòng họp mặt"
    );
    private static final List<String> SEARCH_SUGGEST_MARKERS = Arrays.asList(
            "people also search for", "mọi người cũng tìm kiếm", "popular searches"
    );
    private static final List<String> REELS_SPONSORED_MARKERS = Arrays.asList(
            "shop now", "mua ngay", "install now", "cài đặt ngay"
    );

    private FacebookRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        FacebookSettings.init(app);
        sessionStartMs = SystemClock.elapsedRealtime();
        installShortcut(app);
        installClipboardSanitizer(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                if (shouldBlockFullscreenWatchJump(activity)) {
                    activity.finish();
                    return;
                }
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                FacebookAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                FacebookAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                checkDoomscrollReminder(activity);
                syncVivoLauncherBadgeIfEnabled(activity);
                if (FacebookSettings.isActive(FacebookPatchFeature.AUTO_REFRESH_GUARD) && lastPausedAtMs > 0L) {
                    Intent in = activity.getIntent();
                    if (in != null) {
                        in.removeExtra("force_refresh");
                        in.removeExtra("refresh_feed");
                    }
                }
                String cls = activity.getClass().getName();
                if (cls.contains("SettingsActivity") && !cls.contains("FacebookSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("FbMainTabActivity") || cls.contains("FullscreenVideoPlayerActivity")) {
                    installSwipeGuardCallback(activity);
                    syncFloatingPill(activity);
                    scheduleFeedDeclutter(activity);
                }
            }

            @Override
            public void onActivityPaused(Activity activity) {
                lastPausedAtMs = SystemClock.elapsedRealtime();
                unregisterFlipGuard(activity);
            }

            @Override
            public void onActivityStopped(Activity activity) {
                reelsSessionMuted = false;
                FacebookAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !FacebookSettings.isActive(FacebookPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        boolean vi = FacebookSettings.isVietnamese();
        Toast.makeText(activity,
                vi ? "Bấm Quay lại lần nữa để thoát Facebook" : "Press Back again to exit Facebook",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void syncVivoLauncherBadgeIfEnabled(Context context) {
        if (context == null) return;
        if (FacebookHooks.shouldSilenceLauncherBadges()) {
            AuroraOemBadgeSync.clearStaleVivoLauncherBadge(context, DEFAULT_LAUNCHER_CLASS);
        }
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof FacebookSettingsActivity) return;
        AuroraBackExitGuard.sync(activity, FacebookHooks::shouldInterceptBackPress, "Facebook");
        syncVivoLauncherBadgeIfEnabled(activity);
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, FacebookSettings.isActive(FacebookPatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, FacebookAppLock.isLocked());

            if (FacebookSettings.isActive(FacebookPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }

            if (FacebookSettings.isActive(FacebookPatchFeature.LIVE_ICON_NATIVE_LABS)) {
                window.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT);
                WindowManager.LayoutParams lp = window.getAttributes();
                if (lp != null && lp.screenBrightness > 0.85f) {
                    lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
                    window.setAttributes(lp);
                }
            }

            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (FacebookSettings.isActive(FacebookPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }

            if (FacebookSettings.isActive(FacebookPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }

            enforceAudioPolicies(activity);
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static boolean shouldBlockFullscreenWatchJump(Activity activity) {
        if (activity == null || !FacebookSettings.isActive(FacebookPatchFeature.DISABLE_FULLSCREEN_WATCH_JUMP)) {
            return false;
        }
        String cls = activity.getClass().getName();
        if (!cls.contains("VideoHome") && !cls.contains("WatchFeed")) return false;
        Intent i = activity.getIntent();
        return i != null && i.getBooleanExtra("from_inline_autoplay_chaining", false);
    }

    private static void installClipboardSanitizer(final Context appCtx) {
        try {
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    boolean cleanClip = FacebookSettings.isActive(FacebookPatchFeature.CLIPBOARD_LINK_CLEANER)
                            || FacebookSettings.isActive(FacebookPatchFeature.LINK_TRACKING_STRIPPER);
                    boolean guardPhish = FacebookSettings.isActive(FacebookPatchFeature.ANTIPHISHING_GUARD)
                            || FacebookSettings.isActive(FacebookPatchFeature.COMMENT_PHISHING_LINK_GUARD);
                    if (!cleanClip && !guardPhish) return;
                    if (!cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (raw.isEmpty() || raw.equals(lastCleanedClipboard)) return;
                    if (guardPhish && FacebookLinkSanitizer.isSuspiciousPhishingUrl(raw)) {
                        boolean vi = FacebookSettings.isVietnamese();
                        Toast.makeText(appCtx,
                                vi ? "⚠️ Liên kết vừa sao chép có dấu hiệu giả mạo / Punycode!"
                                        : "⚠️ Copied link matches a Punycode / phishing pattern!",
                                Toast.LENGTH_LONG).show();
                    }
                    if (cleanClip) {
                        String sanitized = FacebookLinkSanitizer.sanitizeTextWithLinks(raw);
                        if (sanitized != null && !sanitized.equals(raw)) {
                            lastCleanedClipboard = sanitized;
                            cm.setPrimaryClip(ClipData.newPlainText("Facebook Clean Link", sanitized));
                        }
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    public static boolean isActiveNetworkMetered() {
        try {
            Context ctx = FacebookSettings.getAppContext();
            if (ctx == null) return false;
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void recordObservedMediaUrl(String rawUrl) {
        if (rawUrl == null || !rawUrl.startsWith("https://")) return;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (!lower.contains("fbcdn.net")) return;
        boolean isMedia = lower.contains(".mp4") || lower.contains(".jpg")
                || lower.contains(".webp") || lower.contains(".jpeg");
        if (!isMedia) return;
        if (OBSERVED_MEDIA_URLS.contains(rawUrl)) return;
        OBSERVED_MEDIA_URLS.add(0, rawUrl);
        while (OBSERVED_MEDIA_URLS.size() > MAX_OBSERVED_MEDIA) {
            OBSERVED_MEDIA_URLS.remove(OBSERVED_MEDIA_URLS.size() - 1);
        }
    }

    public static List<String> getObservedMediaUrls() {
        return new ArrayList<>(OBSERVED_MEDIA_URLS);
    }

    public static void downloadMediaUrlToGallery(final Activity activity, final String urlStr, final boolean vi) {
        if (activity == null || urlStr == null || !urlStr.startsWith("https://")) return;
        final Context appCtx = activity.getApplicationContext();
        Toast.makeText(activity,
                vi ? "⬇️ Đang tải media HD về Thư viện..." : "⬇️ Saving HD media to Gallery...",
                Toast.LENGTH_SHORT).show();
        MEDIA_IO.execute(() -> {
            HttpURLConnection conn = null;
            try {
                conn = (HttpURLConnection) new URL(urlStr).openConnection();
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);
                conn.setInstanceFollowRedirects(true);
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    postUiToast(activity, vi ? ("Lỗi tải HTTP " + code) : ("Download failed HTTP " + code));
                    return;
                }
                String mime = conn.getContentType();
                boolean isVideo = (mime != null && mime.startsWith("video/"))
                        || urlStr.toLowerCase(Locale.ROOT).contains(".mp4");
                String ext = isVideo ? ".mp4" : ".jpg";
                String finalMime = isVideo ? "video/mp4" : "image/jpeg";
                String fileName = "FB_X0R_" + System.currentTimeMillis() + ext;

                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, finalMime);
                if (Build.VERSION.SDK_INT >= 29) {
                    cv.put("relative_path",
                            (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES) + "/FacebookX0R");
                }
                Uri collection = isVideo
                        ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                        : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                Uri outUri = appCtx.getContentResolver().insert(collection, cv);
                if (outUri == null) {
                    postUiToast(activity, vi ? "Không thể ghi vào MediaStore" : "Failed to create MediaStore entry");
                    return;
                }
                try (InputStream in = conn.getInputStream();
                     OutputStream out = appCtx.getContentResolver().openOutputStream(outUri)) {
                    if (out == null) return;
                    byte[] buf = new byte[16384];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                    }
                    out.flush();
                }
                postUiToast(activity, (vi ? "✅ Đã lưu: " : "✅ Saved: ") + fileName);
            } catch (Throwable ex) {
                postUiToast(activity, (vi ? "Lỗi lưu media: " : "Save error: ") + ex.getClass().getSimpleName());
            } finally {
                if (conn != null) conn.disconnect();
            }
        });
    }

    public static boolean switchBuiltInLauncherIcon(Context ctx, String targetAliasClass) {
        if (ctx == null || targetAliasClass == null || targetAliasClass.isEmpty()) return false;
        boolean valid = false;
        for (String a : BUILTIN_LAUNCHER_ICON_ALIASES) {
            if (a.equals(targetAliasClass)) {
                valid = true;
                break;
            }
        }
        if (!valid) return false;
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            pm.setComponentEnabledSetting(
                    new ComponentName(pkg, targetAliasClass),
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP);
            for (String alias : BUILTIN_LAUNCHER_ICON_ALIASES) {
                if (!alias.equals(targetAliasClass)) {
                    pm.setComponentEnabledSetting(
                            new ComponentName(pkg, alias),
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void postUiToast(final Activity activity, final String msg) {
        if (activity == null || activity.isFinishing()) return;
        activity.runOnUiThread(() -> Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show());
    }

    private static void requestHighestRefreshRate(Activity activity, Window window) {
        try {
            Display display = Build.VERSION.SDK_INT >= 30
                    ? Api30DisplayHelper.getDisplay(activity)
                    : activity.getWindowManager().getDefaultDisplay();
            if (display == null) return;
            Display.Mode best = null;
            for (Display.Mode m : display.getSupportedModes()) {
                if (best == null || m.getRefreshRate() > best.getRefreshRate()) {
                    best = m;
                }
            }
            if (best != null) {
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.preferredDisplayModeId = best.getModeId();
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {}
    }

    private static void enforceAudioPolicies(Activity activity) {
        try {
            AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return;
            if (!reelsSessionMuted && (FacebookSettings.isActive(FacebookPatchFeature.REELS_AUTO_MUTE)
                    || FacebookSettings.isActive(FacebookPatchFeature.DISABLE_LIVE_SCROLL_AUDIO)
                    || FacebookSettings.isActive(FacebookPatchFeature.DISABLE_SEARCH_VIDEO_AUTOPLAY))) {
                reelsSessionMuted = true;
                int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
                int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int softCap = Math.max(0, (max * 20) / 100);
                if (FacebookSettings.isActive(FacebookPatchFeature.REELS_AUTO_MUTE) && cur > softCap) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, softCap, 0);
                }
            }
            if (FacebookSettings.isActive(FacebookPatchFeature.VIDEO_AUDIO_GUARD)) {
                int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                int cap = Math.max(1, (max * FacebookSettings.getVolumeCeilingPercent()) / 100);
                if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > cap) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, cap, 0);
                }
            }
            if (FacebookSettings.isActive(FacebookPatchFeature.DISABLE_INAPP_NOTIFY_SOUND)) {
                activity.setVolumeControlStream(AudioManager.STREAM_MUSIC);
            }
        } catch (Throwable ignored) {}
    }

    private static void syncBedtimeDimmer(Activity activity) {
        View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        ViewGroup root = (ViewGroup) decor;
        View existing = root.findViewWithTag(TAG_DIMMER);
        if (!FacebookSettings.isActive(FacebookPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (FacebookSettings.getDimmerAlpha() * 255) / 100;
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
        if (!FacebookSettings.isFloatingPillEnabled() || !FacebookSettings.isApplied(FacebookPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xCC1877F2);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> FacebookSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!FacebookSettings.isApplied(FacebookPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = FacebookSettings.isVietnamese();
            int active = 0;
            for (FacebookPatchFeature f : FacebookPatchFeature.values()) {
                if (FacebookSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Facebook X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, FacebookSettings.isSafeMode()),
                            "X0R",
                            0xFF1877F2,
                            0xFF06B6D4,
                            FacebookSettings.isSafeMode(),
                            () -> FacebookSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean hasAnyActiveViewPass() {
        return FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER)
                || FacebookSettings.isActive(FacebookPatchFeature.META_AI_PURGE)
                || FacebookSettings.isActive(FacebookPatchFeature.PYMK_HIDER)
                || FacebookSettings.isActive(FacebookPatchFeature.REELS_STORIES_HIDER)
                || FacebookSettings.isActive(FacebookPatchFeature.KEYWORD_FILTER)
                || FacebookSettings.isActive(FacebookPatchFeature.BADGE_PROMO_SILENCER)
                || FacebookSettings.isActive(FacebookPatchFeature.SUGGESTED_GROUPS_DECLUTTER)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_BOOST_SELLER_NAGS)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_MEMORIES_EVENTS_CARDS)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_CREATOR_FOLLOW_CARDS)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_REELS_SPONSORED_OVERLAY)
                || FacebookSettings.isActive(FacebookPatchFeature.HIDE_ACTIVE_ONLINE_BAR)
                || FacebookSettings.isActive(FacebookPatchFeature.COMPACT_COMPOSER_BAR)
                || FacebookSettings.isActive(FacebookPatchFeature.SEARCH_SUGGEST_CLEANER)
                || FacebookSettings.isActive(FacebookPatchFeature.QUICK_TEXT_COPY)
                || FacebookSettings.isActive(FacebookPatchFeature.COMMENT_PHISHING_LINK_GUARD);
    }

    private static void scheduleFeedDeclutter(final Activity activity) {
        if (!hasAnyActiveViewPass() || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndEnhanceViews(decor), 750L);
    }

    private static void scanAndEnhanceViews(View v) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        Object tag = v.getTag();
        if (TAG_PILL.equals(tag) || TAG_DIMMER.equals(tag) || TAG_PANIC.equals(tag)) return;
        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            CharSequence cs = tv.getText();
            if (cs != null) {
                String text = cs.toString();
                if (FacebookHooks.shouldSilenceLauncherBadges() && isSmallNumericBadgeView(tv, text)) {
                    tv.setVisibility(View.GONE);
                    return;
                }
                if (shouldFilterFeedText(text)) {
                    View target = v;
                    if (v.getParent() instanceof ViewGroup) {
                        ViewGroup parent = (ViewGroup) v.getParent();
                        if (parent.getId() != android.R.id.content
                                && parent.getChildCount() <= 6
                                && !parent.getClass().getName().contains("DecorView")) {
                            target = parent;
                        }
                    }
                    target.setVisibility(View.GONE);
                    return;
                }
                if (FacebookSettings.isActive(FacebookPatchFeature.COMMENT_PHISHING_LINK_GUARD)
                        && text.contains("http") && !text.startsWith("⚠️ ")
                        && containsSuspiciousLinkToken(text)) {
                    tv.setText("⚠️ " + text);
                    tv.setTextColor(0xFFEF4444);
                }
                if (FacebookSettings.isActive(FacebookPatchFeature.QUICK_TEXT_COPY)
                        && isSafeForTextSelection(tv, text)) {
                    try {
                        tv.setTextIsSelectable(true);
                    } catch (Throwable ignored) {}
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanAndEnhanceViews(vg.getChildAt(i));
            }
        }
    }

    /**
     * Prevents {@code setTextIsSelectable(true)} from hijacking tap events on search result rows,
     * profile cards, or clickable navigation items (Issue #322). Calling setTextIsSelectable(true)
     * makes a TextView clickable + focusable and consumes touches that should open the parent row.
     */
    static boolean isSafeForTextSelection(TextView tv, String text) {
        if (tv == null || text == null || text.length() < 36) return false;
        if (tv.isClickable() || tv.isLongClickable() || tv.hasOnClickListeners()) return false;
        android.view.ViewParent p = tv.getParent();
        for (int depth = 0; depth < 6 && p instanceof View; depth++) {
            View pv = (View) p;
            if (pv.isClickable() || pv.isLongClickable() || pv.hasOnClickListeners()) {
                return false;
            }
            p = pv.getParent();
        }
        return true;
    }

    private static boolean isSmallNumericBadgeView(TextView tv, String text) {
        String trimmed = text.trim();
        if (trimmed.isEmpty() || trimmed.length() > 4) return false;
        if (!trimmed.matches("^\\d+\\+?$")) return false;
        int w = tv.getWidth();
        int h = tv.getHeight();
        return w > 0 && h > 0 && w <= 96 && h <= 72;
    }

    private static boolean containsSuspiciousLinkToken(String text) {
        for (String token : text.split("\\s+")) {
            if ((token.startsWith("http://") || token.startsWith("https://"))
                    && FacebookLinkSanitizer.isSuspiciousPhishingUrl(token)) {
                return true;
            }
        }
        return false;
    }

    public static boolean shouldFilterFeedText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        if (FacebookSettings.isActive(FacebookPatchFeature.SPONSORED_FILTER) && matchesAny(lower, SPONSORED_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.META_AI_PURGE) && matchesAny(lower, META_AI_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.PYMK_HIDER) && matchesAny(lower, PYMK_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.REELS_STORIES_HIDER) && matchesAny(lower, REELS_STORIES_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.SUGGESTED_GROUPS_DECLUTTER) && matchesAny(lower, SUGGESTED_GROUPS_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.HIDE_BOOST_SELLER_NAGS) && matchesAny(lower, BOOST_SELLER_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.HIDE_MEMORIES_EVENTS_CARDS) && matchesAny(lower, MEMORIES_EVENTS_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.HIDE_CREATOR_FOLLOW_CARDS) && matchesAny(lower, CREATOR_FOLLOW_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.HIDE_ACTIVE_ONLINE_BAR) && matchesAny(lower, ACTIVE_ONLINE_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.COMPACT_COMPOSER_BAR) && matchesAny(lower, COMPACT_COMPOSER_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.SEARCH_SUGGEST_CLEANER) && matchesAny(lower, SEARCH_SUGGEST_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.HIDE_REELS_SPONSORED_OVERLAY) && matchesAny(lower, REELS_SPONSORED_MARKERS)) {
            return true;
        }
        if (FacebookSettings.isActive(FacebookPatchFeature.KEYWORD_FILTER)) {
            String csv = FacebookSettings.getMutedKeywords();
            if (!csv.isEmpty()) {
                for (String token : csv.split(",")) {
                    String kw = token.trim().toLowerCase(Locale.ROOT);
                    if (kw.length() >= 2 && lower.contains(kw)) return true;
                }
            }
        }
        return false;
    }

    private static boolean matchesAny(String lower, List<String> markers) {
        for (String m : markers) {
            if (lower.equals(m) || lower.contains(m)) return true;
        }
        return false;
    }

    private static void installSwipeGuardCallback(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        Window w = activity.getWindow();
        Window.Callback cur = w.getCallback();
        if (cur == null || cur instanceof SwipeGuardWindowCallback) return;
        w.setCallback(new SwipeGuardWindowCallback(activity, cur));
    }

    private static final class SwipeGuardWindowCallback implements Window.Callback {
        private final WeakReference<Activity> actRef;
        private final Window.Callback delegate;
        private float downX;
        private float downY;
        private boolean suppressHorizontalSwipe;

        SwipeGuardWindowCallback(Activity activity, Window.Callback delegate) {
            this.actRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            Activity a = actRef.get();
            if (a != null && ev != null && FacebookSettings.isActive(FacebookPatchFeature.DISABLE_SWIPE_CAMERA_REELS)) {
                float dp = a.getResources().getDisplayMetrics().density;
                int width = a.getResources().getDisplayMetrics().widthPixels;
                int act = ev.getActionMasked();
                if (act == MotionEvent.ACTION_DOWN) {
                    downX = ev.getX();
                    downY = ev.getY();
                    suppressHorizontalSwipe = false;
                } else if (suppressHorizontalSwipe) {
                    if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                        suppressHorizontalSwipe = false;
                    }
                    return true;
                } else if (act == MotionEvent.ACTION_MOVE) {
                    boolean edgeStart = downX < 34f * dp || downX > (width - 34f * dp);
                    float dx = Math.abs(ev.getX() - downX);
                    float dy = Math.abs(ev.getY() - downY);
                    if (edgeStart && dx > 46f * dp && dx > dy * 1.6f) {
                        suppressHorizontalSwipe = true;
                        MotionEvent cancel = MotionEvent.obtain(ev);
                        try {
                            cancel.setAction(MotionEvent.ACTION_CANCEL);
                            delegate.dispatchTouchEvent(cancel);
                        } finally {
                            cancel.recycle();
                        }
                        return true;
                    }
                }
            }
            return delegate.dispatchTouchEvent(ev);
        }

        @Override public boolean dispatchKeyEvent(KeyEvent event) { return delegate.dispatchKeyEvent(event); }
        @Override public boolean dispatchKeyShortcutEvent(KeyEvent event) { return delegate.dispatchKeyShortcutEvent(event); }
        @Override public boolean dispatchTrackballEvent(MotionEvent event) { return delegate.dispatchTrackballEvent(event); }
        @Override public boolean dispatchGenericMotionEvent(MotionEvent event) { return delegate.dispatchGenericMotionEvent(event); }
        @Override public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) { return delegate.dispatchPopulateAccessibilityEvent(event); }
        @Override public View onCreatePanelView(int featureId) { return delegate.onCreatePanelView(featureId); }
        @Override public boolean onCreatePanelMenu(int featureId, Menu menu) { return delegate.onCreatePanelMenu(featureId, menu); }
        @Override public boolean onPreparePanel(int featureId, View view, Menu menu) { return delegate.onPreparePanel(featureId, view, menu); }
        @Override public boolean onMenuOpened(int featureId, Menu menu) { return delegate.onMenuOpened(featureId, menu); }
        @Override public boolean onMenuItemSelected(int featureId, MenuItem item) { return delegate.onMenuItemSelected(featureId, item); }
        @Override public void onWindowAttributesChanged(WindowManager.LayoutParams attrs) { delegate.onWindowAttributesChanged(attrs); }
        @Override public void onContentChanged() { delegate.onContentChanged(); }
        @Override public void onWindowFocusChanged(boolean hasFocus) { delegate.onWindowFocusChanged(hasFocus); }
        @Override public void onAttachedToWindow() { delegate.onAttachedToWindow(); }
        @Override public void onDetachedFromWindow() { delegate.onDetachedFromWindow(); }
        @Override public void onPanelClosed(int featureId, Menu menu) { delegate.onPanelClosed(featureId, menu); }
        @Override public boolean onSearchRequested() { return delegate.onSearchRequested(); }
        @Override public boolean onSearchRequested(SearchEvent searchEvent) { return delegate.onSearchRequested(searchEvent); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback) { return delegate.onWindowStartingActionMode(callback); }
        @Override public ActionMode onWindowStartingActionMode(ActionMode.Callback callback, int type) { return delegate.onWindowStartingActionMode(callback, type); }
        @Override public void onActionModeStarted(ActionMode mode) { delegate.onActionModeStarted(mode); }
        @Override public void onActionModeFinished(ActionMode mode) { delegate.onActionModeFinished(mode); }
    }

    private static void checkDoomscrollReminder(Activity activity) {
        if (!FacebookSettings.isActive(FacebookPatchFeature.DOOMSCROLL_GUARD)) return;
        long now = SystemClock.elapsedRealtime();
        long limitMs = FacebookSettings.getDoomscrollMinutes() * 60_000L;
        if ((now - sessionStartMs) >= limitMs && (now - lastDoomscrollToastMs) >= 300_000L) {
            lastDoomscrollToastMs = now;
            boolean vi = FacebookSettings.isVietnamese();
            Toast.makeText(activity,
                    vi ? "⏳ Bạn đã lướt Facebook hơn " + FacebookSettings.getDoomscrollMinutes() + " phút — nghỉ mắt chút nhé!"
                            : "⏳ You've browsed Facebook for " + FacebookSettings.getDoomscrollMinutes() + " min — time for a quick break!",
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void registerFlipGuard(final Activity activity) {
        if (!FacebookSettings.isActive(FacebookPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                        if (now - faceDownSinceMs >= 250L) {
                            showPanicVeil(activity);
                        }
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
                    .setShortLabel("Facebook X0R")
                    .setLongLabel(FacebookSettings.isVietnamese() ? "Cài đặt Facebook X0R" : "Facebook X0R Settings")
                    .setIcon(Icon.createWithResource(ctx, android.R.drawable.ic_menu_preferences))
                    .setIntent(i)
                    .build();
            sm.addDynamicShortcuts(Collections.singletonList(info));
        } catch (Throwable ignored) {}
    }

    private static final class Api30DisplayHelper {
        static Display getDisplay(Activity activity) {
            return activity.getDisplay();
        }
    }
}
