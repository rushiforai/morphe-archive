/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/threads/src/main/java/app/zaxor/extension/threads/ThreadsRuntime.java

package app.zaxor.extension.threads;

import android.app.Activity;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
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
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import app.zaxor.aurora.AuroraBackExitGuard;
import app.zaxor.aurora.AuroraExclusiveSettingsEntry;

public final class ThreadsRuntime {

    private static final String SETTINGS_URI = "zaxor-threads://settings";
    private static final String SHORTCUT_ID = "zaxor_threads_settings";
    private static final String TAG_PILL = "zaxor_th_floating_pill";
    private static final String TAG_DIMMER = "zaxor_th_bedtime_dimmer";
    private static final String TAG_PANIC = "zaxor_th_panic_veil";
    private static final int MAX_OBSERVED_MEDIA = 36;

    private static final ExecutorService MEDIA_IO = Executors.newSingleThreadExecutor();
    private static final CopyOnWriteArrayList<String> OBSERVED_MEDIA_URLS = new CopyOnWriteArrayList<>();

    private static final List<String> META_AI_MARKERS = Arrays.asList(
            "sponsored", "được tài trợ", "meta ai", "ask meta ai"
    );
    private static final List<String> SUGGESTED_MARKERS = Arrays.asList(
            "suggested for you", "gợi ý cho bạn", "because you liked"
    );
    private static final List<String> REPOST_MARKERS = Arrays.asList(
            "reposted", "đã đăng lại"
    );
    private static final List<String> SIMILAR_ACCOUNTS_MARKERS = Arrays.asList(
            "similar accounts", "suggested accounts", "tài khoản tương tự", "gợi ý theo dõi"
    );
    private static final List<String> FEDIVERSE_MARKERS = Arrays.asList(
            "fediverse", "turn on fediverse sharing", "chia sẻ lên fediverse"
    );
    private static final List<String> STARTER_PROMPT_MARKERS = Arrays.asList(
            "what's new?", "có gì mới?", "start a thread", "bắt đầu chuỗi bài"
    );
    private static final List<String> RECOMMENDED_REPLY_MARKERS = Arrays.asList(
            "more replies", "recommended replies", "gợi ý trả lời"
    );
    private static final List<String> IG_CROSSPOST_MARKERS = Arrays.asList(
            "also share on instagram", "chia sẻ đồng thời lên instagram", "post to instagram"
    );
    private static final List<String> GHOST_POST_MARKERS = Arrays.asList(
            "ghost post", "bài viết ẩn danh", "bài viết tự hủy"
    );
    private static final List<String> INTEREST_PROMPT_MARKERS = Arrays.asList(
            "choose your interests", "topics you follow", "chọn sở thích", "chủ đề bạn theo dõi"
    );
    private static final List<String> NOTIFICATION_PROMPT_MARKERS = Arrays.asList(
            "turn on notifications", "enable notifications", "bật thông báo"
    );
    private static final List<String> CREATE_GROUP_MARKERS = Arrays.asList(
            "create group", "new group", "tạo nhóm"
    );
    private static final List<String> INSTAGRAM_BTN_MARKERS = Arrays.asList(
            "open instagram", "switch to instagram", "mở instagram"
    );

    private static volatile boolean initialized = false;
    private static volatile WeakReference<Activity> currentActivity = new WeakReference<>(null);
    private static volatile int startedActivities = 0;
    private static volatile long lastBackPressMs = 0L;
    private static volatile String lastCleanedClipboard = null;
    private static volatile boolean sessionClipsMuted = false;
    private static volatile SensorEventListener flipListener;
    private static volatile long faceDownSinceMs = 0L;

    private ThreadsRuntime() {}

    public static void init(Application app) {
        if (app == null || initialized) return;
        initialized = true;
        ThreadsSettings.init(app);
        installShortcut(app);
        installClipboardSanitizer(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
            }

            @Override
            public void onActivityStarted(Activity activity) {
                if (startedActivities == 0) {
                    ThreadsHooks.onAppForegrounded();
                }
                startedActivities++;
                currentActivity = new WeakReference<>(activity);
                ThreadsAppLock.onActivityStarted(activity);
            }

            @Override
            public void onActivityResumed(Activity activity) {
                currentActivity = new WeakReference<>(activity);
                applyPolicies(activity);
                ThreadsAppLock.onActivityResumed(activity);
                registerFlipGuard(activity);
                String cls = activity.getClass().getName();
                if (cls.contains("Settings") && !cls.contains("ThreadsSettingsActivity")) {
                    attachExclusiveSettingsEntry(activity);
                }
                if (cls.contains("BarcelonaActivity")) {
                    installTouchGuardCallback(activity);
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
                startedActivities = Math.max(0, startedActivities - 1);
                sessionClipsMuted = false;
                ThreadsAppLock.onActivityStopped(activity);
            }

            @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
            @Override public void onActivityDestroyed(Activity activity) {}
        });
    }

    public static Activity getCurrentActivity() {
        return currentActivity.get();
    }

    public static boolean shouldInterceptBackPress(Activity activity) {
        if (activity == null || !ThreadsSettings.isActive(ThreadsPatchFeature.DOUBLE_BACK_EXIT)) return false;
        long now = SystemClock.elapsedRealtime();
        if (now - lastBackPressMs < 2000L) return false;
        lastBackPressMs = now;
        Toast.makeText(activity,
                ThreadsSettings.isVietnamese() ? "Bấm Quay lại lần nữa để thoát Threads" : "Press Back again to exit Threads",
                Toast.LENGTH_SHORT).show();
        return true;
    }

    public static void applyPolicies(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        if (activity instanceof ThreadsSettingsActivity) return;
        AuroraBackExitGuard.sync(activity, ThreadsHooks::shouldInterceptBackPress, "Threads");
        Window window = activity.getWindow();
        if (window == null) return;
        try {
            app.zaxor.aurora.AuroraWindowPrivacy.privacy(window, ThreadsSettings.isActive(ThreadsPatchFeature.RECENTS_PRIVACY_VEIL));
            app.zaxor.aurora.AuroraWindowPrivacy.lock(window, ThreadsAppLock.isLocked());
            if (ThreadsSettings.isActive(ThreadsPatchFeature.KEEP_SCREEN_AWAKE)) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            }
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (ThreadsSettings.isActive(ThreadsPatchFeature.OLED_BLACK) && isDark) {
                window.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
                window.setStatusBarColor(Color.BLACK);
                window.setNavigationBarColor(Color.BLACK);
            }
            if (ThreadsSettings.isActive(ThreadsPatchFeature.REFRESH_120HZ)) {
                requestHighestRefreshRate(activity, window);
            }
            if (!sessionClipsMuted && ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_AUTOPLAY_CLIPS)) {
                sessionClipsMuted = true;
                AudioManager am = (AudioManager) activity.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    int soft = Math.max(0, (max * 15) / 100);
                    if (am.getStreamVolume(AudioManager.STREAM_MUSIC) > soft) {
                        am.setStreamVolume(AudioManager.STREAM_MUSIC, soft, 0);
                    }
                }
            }
            syncBedtimeDimmer(activity);
            syncFloatingPill(activity);
        } catch (Throwable ignored) {}
    }

    private static void installClipboardSanitizer(final Context appCtx) {
        try {
            final ClipboardManager cm = (ClipboardManager) appCtx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            cm.addPrimaryClipChangedListener(() -> {
                try {
                    boolean active = ThreadsSettings.isActive(ThreadsPatchFeature.INCOGNITO_CLIPBOARD)
                            || ThreadsSettings.isActive(ThreadsPatchFeature.CLEAN_XMT_SHARE_URL)
                            || ThreadsSettings.isActive(ThreadsPatchFeature.LINK_SANITIZER);
                    if (!active || !cm.hasPrimaryClip()) return;
                    ClipData clip = cm.getPrimaryClip();
                    if (clip == null || clip.getItemCount() == 0) return;
                    CharSequence cs = clip.getItemAt(0).getText();
                    if (cs == null) return;
                    String raw = cs.toString();
                    if (raw.isEmpty() || raw.equals(lastCleanedClipboard)) return;
                    String cleaned = ThreadsLinkSanitizer.sanitizeTextWithLinks(raw);
                    if (cleaned != null && !cleaned.equals(raw)) {
                        lastCleanedClipboard = cleaned;
                        cm.setPrimaryClip(ClipData.newPlainText("Threads Clean Link", cleaned));
                    }
                } catch (Throwable ignored) {}
            });
        } catch (Throwable ignored) {}
    }

    public static void recordObservedMediaUrl(String rawUrl) {
        if (rawUrl == null || !rawUrl.startsWith("https://")) return;
        String lower = rawUrl.toLowerCase(Locale.ROOT);
        if (!lower.contains("cdninstagram.com") && !lower.contains("fbcdn.net")) return;
        boolean isMedia = lower.contains(".mp4") || lower.contains(".jpg")
                || lower.contains(".webp") || lower.contains(".jpeg")
                || lower.contains(".m4a") || lower.contains(".aac");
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
        final boolean scrubExif = ThreadsSettings.isActive(ThreadsPatchFeature.EXIF_METADATA_SCRUBBER);
        Toast.makeText(activity,
                vi ? "⬇️ Đang lưu media Threads HD..." : "⬇️ Saving high-res Threads media...",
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
                String lower = urlStr.toLowerCase(Locale.ROOT);
                boolean isAudio = (mime != null && mime.startsWith("audio/"))
                        || lower.contains(".m4a") || lower.contains(".aac");
                boolean isVideo = !isAudio && ((mime != null && mime.startsWith("video/")) || lower.contains(".mp4"));
                String ext = isAudio ? ".m4a" : (isVideo ? ".mp4" : ".jpg");
                String finalMime = isAudio ? "audio/mp4" : (isVideo ? "video/mp4" : "image/jpeg");
                String fileName = "Threads_X0R_" + System.currentTimeMillis() + ext;

                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, finalMime);
                if (Build.VERSION.SDK_INT >= 29) {
                    String folder = isAudio ? Environment.DIRECTORY_MUSIC
                            : (isVideo ? Environment.DIRECTORY_MOVIES : Environment.DIRECTORY_PICTURES);
                    cv.put("relative_path", folder + "/ThreadsX0R");
                }
                Uri collection = isAudio ? MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                        : (isVideo ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI : MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                Uri outUri = appCtx.getContentResolver().insert(collection, cv);
                if (outUri == null) {
                    postUiToast(activity, vi ? "Không thể ghi vào MediaStore" : "Failed to create MediaStore entry");
                    return;
                }
                try (InputStream in = conn.getInputStream();
                     OutputStream out = appCtx.getContentResolver().openOutputStream(outUri)) {
                    if (out == null) return;
                    if (!isVideo && !isAudio && scrubExif) {
                        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
                        byte[] chunk = new byte[16384];
                        int n;
                        while ((n = in.read(chunk)) > 0) {
                            buffer.write(chunk, 0, n);
                        }
                        byte[] cleanJpeg = ThreadsHooks.stripJpegExifMetadata(buffer.toByteArray());
                        out.write(cleanJpeg);
                    } else {
                        byte[] buf = new byte[16384];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                        }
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

    public static String unrollVisibleThreadText(Activity activity) {
        if (activity == null || activity.getWindow() == null) return "";
        Set<String> lines = new LinkedHashSet<>();
        collectVisibleText(activity.getWindow().getDecorView(), lines);
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            if (sb.length() > 0) sb.append("\n\n");
            sb.append(line);
        }
        return sb.toString();
    }

    private static void collectVisibleText(View v, Set<String> out) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        Object tag = v.getTag();
        if (TAG_PILL.equals(tag) || TAG_DIMMER.equals(tag) || TAG_PANIC.equals(tag)) return;
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            if (cs != null) {
                String t = cs.toString().trim();
                if (t.length() >= 18) {
                    out.add(t);
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                collectVisibleText(vg.getChildAt(i), out);
            }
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
        if (!ThreadsSettings.isActive(ThreadsPatchFeature.BEDTIME_DIMMER)) {
            if (existing != null) root.removeView(existing);
            return;
        }
        int alpha = (ThreadsSettings.getDimmerAlpha() * 255) / 100;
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
        if (!ThreadsSettings.isFloatingPillEnabled() || !ThreadsSettings.isApplied(ThreadsPatchFeature.SETTINGS_HUB)) {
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
        bg.setColor(0xFF1F2937);
        bg.setCornerRadius(999f);
        pill.setBackground(bg);
        pill.setOnClickListener(v -> ThreadsSettingsDialog.show(activity));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.END);
        lp.topMargin = Math.round(88 * activity.getResources().getDisplayMetrics().density);
        lp.rightMargin = Math.round(12 * activity.getResources().getDisplayMetrics().density);
        root.addView(pill, lp);
    }

    private static void attachExclusiveSettingsEntry(final Activity activity) {
        if (!ThreadsSettings.isApplied(ThreadsPatchFeature.SETTINGS_HUB)) return;
        try {
            boolean vi = ThreadsSettings.isVietnamese();
            int active = 0;
            for (ThreadsPatchFeature f : ThreadsPatchFeature.values()) {
                if (ThreadsSettings.isActive(f)) active++;
            }
            AuroraExclusiveSettingsEntry.attachToSettingsActivity(
                    activity,
                    new AuroraExclusiveSettingsEntry.EntrySpec(
                            "Threads X0R",
                            AuroraExclusiveSettingsEntry.formatLiveSubtitle(vi, active, ThreadsSettings.isSafeMode()),
                            "X0R",
                            0xFF1F2937,
                            0xFF06B6D4,
                            ThreadsSettings.isSafeMode(),
                            () -> ThreadsSettingsDialog.show(activity)
                    )
            );
        } catch (Throwable ignored) {}
    }

    private static boolean hasAnyActiveViewPass() {
        return ThreadsSettings.isActive(ThreadsPatchFeature.META_AI_DECLUTTER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.SUGGESTED_FEED_FILTER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.SPOILER_MUTE_SHIELD)
                || ThreadsSettings.isActive(ThreadsPatchFeature.REPOST_SPAM_DECLUTTER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.SIMILAR_ACCOUNTS_HIDER)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_VANITY_COUNTERS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_FEDIVERSE_BANNERS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_THREAD_STARTER_PROMPTS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.QUIET_QUOTE_NOTIFICATIONS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_RECOMMENDED_REPLIES)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_IG_CROSSPOST_PROMPT)
                || ThreadsSettings.isActive(ThreadsPatchFeature.THREAD_UNROLL_COPY)
                || ThreadsSettings.isActive(ThreadsPatchFeature.EXACT_TIMESTAMP_CLARITY)
                || ThreadsSettings.isActive(ThreadsPatchFeature.OLED_BLACK)
                || ThreadsSettings.isActive(ThreadsPatchFeature.CUSTOM_TYPOGRAPHY)
                || ThreadsSettings.isActive(ThreadsPatchFeature.FLOATING_TAB_BAR)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_POST_BUTTONS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.FILTER_COMMENTS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_GHOST_POST_BUBBLES)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_INTEREST_PROMPTS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_NOTIFICATION_PROMPTS)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_CREATE_GROUP_BTN)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_INSTAGRAM_BTN)
                || ThreadsSettings.isActive(ThreadsPatchFeature.HOLD_TO_REPOST);
    }

    private static void scheduleDeclutter(final Activity activity) {
        if (!hasAnyActiveViewPass() || activity.getWindow() == null) return;
        View decor = activity.getWindow().getDecorView();
        decor.postDelayed(() -> scanAndEnhanceViews(decor, activity), 750L);
    }

    private static void scanAndEnhanceViews(View v, Activity activity) {
        if (v == null || v.getVisibility() != View.VISIBLE) return;
        Object tag = v.getTag();
        if (TAG_PILL.equals(tag) || TAG_DIMMER.equals(tag) || TAG_PANIC.equals(tag)) return;

        if (ThreadsSettings.isActive(ThreadsPatchFeature.OLED_BLACK) && activity != null) {
            boolean isDark = (activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
            if (isDark) {
                Drawable bg = v.getBackground();
                if (bg instanceof ColorDrawable) {
                    int c = ((ColorDrawable) bg).getColor();
                    int a = Color.alpha(c);
                    int r = Color.red(c);
                    int g = Color.green(c);
                    int b = Color.blue(c);
                    if (a >= 220 && r <= 42 && g <= 42 && b <= 42 && (r != 0 || g != 0 || b != 0)) {
                        v.setBackgroundColor(Color.BLACK);
                    }
                }
            }
        }

        CharSequence desc = v.getContentDescription();
        if (desc != null && desc.length() > 0) {
            String descLower = desc.toString().toLowerCase(Locale.ROOT);
            if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_INSTAGRAM_BTN)
                    && (descLower.equals("instagram") || matchesAny(descLower, INSTAGRAM_BTN_MARKERS))) {
                v.setVisibility(View.GONE);
                return;
            }
            if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_CREATE_GROUP_BTN)
                    && matchesAny(descLower, CREATE_GROUP_MARKERS)) {
                v.setVisibility(View.GONE);
                return;
            }
            if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_POST_BUTTONS)) {
                String hiddenCsv = ThreadsSettings.getHiddenPostButtons();
                if (!hiddenCsv.isEmpty()) {
                    for (String btn : hiddenCsv.split(",")) {
                        String b = btn.trim();
                        if (!b.isEmpty() && descLower.contains(b)) {
                            v.setVisibility(View.GONE);
                            return;
                        }
                    }
                }
            }
            if (ThreadsSettings.isActive(ThreadsPatchFeature.HOLD_TO_REPOST)
                    && (descLower.contains("repost") || descLower.contains("đăng lại"))
                    && !"zaxor_hold_repost_guarded".equals(tag)) {
                v.setTag("zaxor_hold_repost_guarded");
                final long[] downTime = new long[1];
                v.setOnTouchListener((target, ev) -> {
                    if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
                        downTime[0] = SystemClock.uptimeMillis();
                    } else if (ev.getActionMasked() == MotionEvent.ACTION_UP) {
                        long held = SystemClock.uptimeMillis() - downTime[0];
                        if (held < 420L) {
                            Toast.makeText(target.getContext(),
                                    ThreadsSettings.isVietnamese()
                                            ? "Giữ lâu (>=0.4s) để Đăng lại"
                                            : "Hold (>=0.4s) to Repost",
                                    Toast.LENGTH_SHORT).show();
                            return true;
                        }
                    }
                    return false;
                });
            }
        }

        if (v instanceof TextView) {
            TextView tv = (TextView) v;
            if (ThreadsSettings.isActive(ThreadsPatchFeature.CUSTOM_TYPOGRAPHY)) {
                int style = ThreadsSettings.getFontStyle();
                if (style == 1) tv.setTypeface(Typeface.SERIF);
                else if (style == 2) tv.setTypeface(Typeface.MONOSPACE);
                else if (style == 3) tv.setTypeface(Typeface.create("sans-serif-condensed", Typeface.NORMAL));
            }
            CharSequence cs = tv.getText();
            if (cs != null) {
                String raw = cs.toString();
                if (ThreadsSettings.isActive(ThreadsPatchFeature.QUIET_QUOTE_NOTIFICATIONS)
                        && isSmallBadgeCounter(tv, raw)) {
                    tv.setVisibility(View.GONE);
                    return;
                }
                if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_VANITY_COUNTERS)
                        && isVanityCounterLabel(raw)) {
                    tv.setVisibility(View.INVISIBLE);
                    return;
                }
                if (shouldFilterText(raw)) {
                    View target = v.getParent() instanceof View ? (View) v.getParent() : v;
                    target.setVisibility(View.GONE);
                    return;
                }
                if (ThreadsSettings.isActive(ThreadsPatchFeature.EXACT_TIMESTAMP_CLARITY)
                        && isTimestampLabel(raw)) {
                    tv.setAlpha(1.0f);
                    tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
                }
                if (ThreadsSettings.isActive(ThreadsPatchFeature.THREAD_UNROLL_COPY)
                        && raw.length() >= 14 && !tv.isClickable()) {
                    try {
                        tv.setTextIsSelectable(true);
                    } catch (Throwable ignored) {}
                }
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            if (ThreadsSettings.isActive(ThreadsPatchFeature.FLOATING_TAB_BAR)
                    && activity != null
                    && vg.getChildCount() >= 4 && vg.getChildCount() <= 6
                    && !"zaxor_floating_tab".equals(tag)) {
                int[] loc = new int[2];
                vg.getLocationOnScreen(loc);
                int screenH = activity.getResources().getDisplayMetrics().heightPixels;
                int screenW = activity.getResources().getDisplayMetrics().widthPixels;
                float dp = activity.getResources().getDisplayMetrics().density;
                if (vg.getWidth() >= screenW * 0.85f && vg.getHeight() > 0 && vg.getHeight() <= 84 * dp
                        && loc[1] >= screenH - 110 * dp) {
                    vg.setTag("zaxor_floating_tab");
                    GradientDrawable pillBg = new GradientDrawable();
                    pillBg.setColor(0xE6141820);
                    pillBg.setCornerRadius(28f * dp);
                    pillBg.setStroke(Math.max(1, Math.round(1f * dp)), 0x33FFFFFF);
                    vg.setBackground(pillBg);
                    int mH = Math.round(14 * dp);
                    int mV = Math.round(6 * dp);
                    if (vg.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) vg.getLayoutParams();
                        mlp.setMargins(mH, 0, mH, mV);
                        vg.setLayoutParams(mlp);
                    }
                }
            }
            for (int i = 0; i < vg.getChildCount(); i++) {
                scanAndEnhanceViews(vg.getChildAt(i), activity);
            }
        }
    }

    private static boolean isSmallBadgeCounter(TextView tv, String raw) {
        String s = raw.trim();
        if (s.isEmpty() || s.length() > 4 || !s.matches("^\\d+\\+?$")) return false;
        return tv.getWidth() > 0 && tv.getWidth() <= 84 && tv.getHeight() > 0 && tv.getHeight() <= 68;
    }

    private static boolean isVanityCounterLabel(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT);
        return s.matches("^\\d+[.,]?\\d*\\s*(k|m)?\\s*(likes|replies|reposts|lượt thích|trả lời|đăng lại)$");
    }

    private static boolean isTimestampLabel(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT);
        return s.matches("^\\d+\\s*(m|h|d|w|giờ|phút|ngày|tuần)$");
    }

    public static boolean shouldFilterText(String raw) {
        if (raw == null || raw.isEmpty()) return false;
        String lower = raw.toLowerCase(Locale.ROOT);
        if (ThreadsSettings.isActive(ThreadsPatchFeature.META_AI_DECLUTTER) && matchesAny(lower, META_AI_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SUGGESTED_FEED_FILTER) && matchesAny(lower, SUGGESTED_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.REPOST_SPAM_DECLUTTER) && matchesAny(lower, REPOST_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SIMILAR_ACCOUNTS_HIDER) && matchesAny(lower, SIMILAR_ACCOUNTS_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_FEDIVERSE_BANNERS) && matchesAny(lower, FEDIVERSE_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_THREAD_STARTER_PROMPTS) && matchesAny(lower, STARTER_PROMPT_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_RECOMMENDED_REPLIES) && matchesAny(lower, RECOMMENDED_REPLY_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_IG_CROSSPOST_PROMPT) && matchesAny(lower, IG_CROSSPOST_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_GHOST_POST_BUBBLES) && matchesAny(lower, GHOST_POST_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_INTEREST_PROMPTS) && matchesAny(lower, INTEREST_PROMPT_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_NOTIFICATION_PROMPTS) && matchesAny(lower, NOTIFICATION_PROMPT_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_CREATE_GROUP_BTN) && matchesAny(lower, CREATE_GROUP_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.HIDE_INSTAGRAM_BTN) && matchesAny(lower, INSTAGRAM_BTN_MARKERS)) {
            return true;
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.FILTER_COMMENTS)) {
            String commentCsv = ThreadsSettings.getCommentFilterKeywords();
            if (!commentCsv.isEmpty()) {
                for (String token : commentCsv.split(",")) {
                    String kw = token.trim().toLowerCase(Locale.ROOT);
                    if (kw.length() >= 2 && lower.contains(kw)) return true;
                }
            }
        }
        if (ThreadsSettings.isActive(ThreadsPatchFeature.SPOILER_MUTE_SHIELD)) {
            String csv = ThreadsSettings.getSpoilerKeywords();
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

    private static void installTouchGuardCallback(Activity activity) {
        if (activity == null || activity.getWindow() == null) return;
        Window w = activity.getWindow();
        Window.Callback cur = w.getCallback();
        if (cur == null || cur instanceof ThreadsGestureCallback) return;
        w.setCallback(new ThreadsGestureCallback(activity, cur));
    }

    private static final class ThreadsGestureCallback implements Window.Callback {
        private final WeakReference<Activity> actRef;
        private final Window.Callback delegate;
        private float downX;
        private float downY;
        private long lastTapMs;
        private float lastTapX;
        private float lastTapY;
        private long lastHomeTabTapMs;
        private boolean suppressGesture;

        ThreadsGestureCallback(Activity activity, Window.Callback delegate) {
            this.actRef = new WeakReference<>(activity);
            this.delegate = delegate;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            Activity a = actRef.get();
            if (a != null && ev != null) {
                int act = ev.getActionMasked();
                float dp = a.getResources().getDisplayMetrics().density;
                int w = a.getResources().getDisplayMetrics().widthPixels;
                int h = a.getResources().getDisplayMetrics().heightPixels;
                if (act == MotionEvent.ACTION_DOWN) {
                    suppressGesture = false;
                    downX = ev.getX();
                    downY = ev.getY();
                    long now = SystemClock.uptimeMillis();

                    if (ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_DOUBLETAP_LIKE)
                            && !(a.getCurrentFocus() instanceof EditText)) {
                        if (now - lastTapMs < 280L
                                && Math.abs(downX - lastTapX) < 46f * dp
                                && Math.abs(downY - lastTapY) < 46f * dp) {
                            lastTapMs = 0L;
                            suppressGesture = true;
                            return true;
                        }
                        lastTapMs = now;
                        lastTapX = downX;
                        lastTapY = downY;
                    }

                    if (ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_TAB_RETAP_REFRESH)
                            && downY > h - (74f * dp) && downX < (w * 0.22f)) {
                        if (now - lastHomeTabTapMs < 1400L) {
                            suppressGesture = true;
                            return true;
                        }
                        lastHomeTabTapMs = now;
                    }
                } else if (suppressGesture) {
                    if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                        suppressGesture = false;
                    }
                    return true;
                } else if (act == MotionEvent.ACTION_MOVE
                        && (ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_PROFILE_SWIPE)
                        || ThreadsSettings.isActive(ThreadsPatchFeature.DISABLE_SWIPE_TO_SEARCH))) {
                    float dx = Math.abs(ev.getX() - downX);
                    float dy = Math.abs(ev.getY() - downY);
                    if (dx > 52f * dp && dx > dy * 1.7f) {
                        suppressGesture = true;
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

    private static void registerFlipGuard(final Activity activity) {
        if (!ThreadsSettings.isActive(ThreadsPatchFeature.FLIP_TO_HIDE_PANIC)) return;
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
                    .setShortLabel("Threads X0R")
                    .setLongLabel(ThreadsSettings.isVietnamese() ? "Cài đặt Threads X0R" : "Threads X0R Settings")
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
