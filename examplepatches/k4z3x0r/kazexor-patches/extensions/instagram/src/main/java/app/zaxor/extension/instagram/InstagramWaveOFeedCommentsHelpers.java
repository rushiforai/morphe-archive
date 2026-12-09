package app.zaxor.extension.instagram;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Wave O runtime & DEX bridge helpers for Home Feed, Explore, Comments,
 * Caption Formatting, Exact Timestamps, UFI Controls, and Smart Feed Type Filter Pills.
 */
public final class InstagramWaveOFeedCommentsHelpers {
    public static final int FEED_PILL_ALL = 0;
    public static final int FEED_PILL_PHOTOS = 1;
    public static final int FEED_PILL_CAROUSELS = 2;
    public static final int FEED_PILL_VIDEOS = 3;

    private static final String PREF_CAPTION_MAX_LINES = "ig_waveo_caption_max_lines";
    private static final String PREF_STRIP_HASHTAGS = "ig_waveo_strip_hashtags";
    private static final String PREF_CORNER_RADIUS_DP = "ig_waveo_corner_radius_dp";
    private static final String PREF_HIDDEN_UFI = "ig_waveo_hidden_ufi";
    private static final String PREF_BLOCKED_USERS = "ig_waveo_blocked_users";
    private static final String PREF_EXCLUDED_TRANSLATE_LANGS = "ig_waveo_exclude_translate_langs";
    private static final int TAG_FEED_PILLS_BAR = 0x5A584650; // "ZXFP"

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object PREF_LOCK = new Object();
    private static final AtomicInteger ACTIVE_FEED_PILL = new AtomicInteger(FEED_PILL_ALL);
    private static final AtomicLong LAST_TRANSLATE_MS = new AtomicLong(0L);
    private static final AtomicLong LAST_AUTO_SCROLL_TOUCH_MS = new AtomicLong(0L);
    private static final AtomicLong LAST_REFRESH_PULL_MS = new AtomicLong(0L);
    private static final Set<String> SESSION_BLOCKED_USERS = Collections.synchronizedSet(new LinkedHashSet<String>());

    private static volatile boolean feedAudioInitialized = false;
    private static volatile boolean commentPhotoOverlayOpen = false;
    private static volatile int lastFeedVideoPosMs = 0;
    private static volatile int lastFeedVideoDurMs = 0;

    private InstagramWaveOFeedCommentsHelpers() {
    }

    private static SharedPreferences prefs() {
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return null;
        return ctx.getSharedPreferences("zaxor_instagram_waveo", Context.MODE_PRIVATE);
    }

    private static void toastOnMain(final String message) {
        final Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null || message == null || message.isEmpty()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    Toast.makeText(ctx, message, Toast.LENGTH_SHORT).show();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 1. Start Home on Following / Favorites (MC flags) ──────────────────────

    public static boolean startOnFollowingFlag(int stock) {
        if (isWaveOActive("start_home_on_following")) {
            return true;
        }
        return stock != 0;
    }

    // ── 2. Feed Video Seek Bar & Countdown ─────────────────────────────────────

    public static void onFeedVideoProgress(Object player, int posMs, int durMs) {
        if (!isWaveOActive("feed_video_seek_bar")) return;
        lastFeedVideoPosMs = Math.max(0, posMs);
        lastFeedVideoDurMs = Math.max(0, durMs);
    }

    public static int getLastFeedVideoPosMs() {
        return lastFeedVideoPosMs;
    }

    public static int getLastFeedVideoDurMs() {
        return lastFeedVideoDurMs;
    }

    public static boolean shouldShowFeedCountdown(int stockShow) {
        if (isWaveOActive("feed_video_seek_bar")) {
            return false;
        }
        return stockShow != 0;
    }

    // ── 3. Start Feed Videos & Photo Music With Sound ──────────────────────────

    public static int shouldStartFeedWithSound(Object controller) {
        if (!isWaveOActive("start_feed_videos_with_sound")) return 0;
        if (feedAudioInitialized) return 0;
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx != null) {
            try {
                AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
                if (am != null) {
                    if (am.getRingerMode() != AudioManager.RINGER_MODE_NORMAL
                            || am.getStreamVolume(AudioManager.STREAM_MUSIC) <= 0) {
                        return 0;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        feedAudioInitialized = true;
        return 1;
    }

    /** Returns 1 to force audio ON when enabled and device volume allows, or -1 to leave stock behavior untouched. */
    public static int shouldKeepFeedMuted() {
        if (!isWaveOActive("start_feed_videos_with_sound")) return -1;
        return shouldStartFeedWithSound(null) == 1 ? 1 : -1;
    }

    public static void resetFeedAudioSession() {
        feedAudioInitialized = false;
    }

    // ── 4. Tap Feed Video to Pause In-Place ────────────────────────────────────

    public static boolean shouldPauseFeedVideoOnTap(Object mediaOrEvent) {
        return isWaveOActive("tap_feed_video_to_pause");
    }

    // ── 5. Hold Feed Video for 2x Speed + Lock (8 MC Flags) ───────────────────

    public static boolean holdFeedVideo2xFlag(int stock) {
        if (isWaveOActive("hold_feed_video_2x")) {
            return true;
        }
        return stock != 0;
    }

    public static double holdFeedVideo2xSpeed(double stockSpeed) {
        if (isWaveOActive("hold_feed_video_2x")) {
            return stockSpeed > 1.0 ? stockSpeed : 2.0;
        }
        return stockSpeed;
    }

    // ── 6. Watch Again In-Feed ─────────────────────────────────────────────────

    public static boolean shouldWatchAgainInFeed() {
        return isWaveOActive("watch_again_in_feed");
    }

    public static boolean shouldHideWatchMoreReels() {
        return isWaveOActive("watch_again_in_feed");
    }

    // ── 7. Home Reels Below Author Name ────────────────────────────────────────

    public static boolean shouldRenderHomeReelsBelowName(int stock) {
        if (isWaveOActive("home_reels_below_name")) {
            return false; // Force standard below-header framing instead of full-height overlay
        }
        return stock != 0;
    }

    // ── 8. Auto-Scroll Home Feed ───────────────────────────────────────────────

    public static void onTouchEventResetAutoScroll() {
        LAST_AUTO_SCROLL_TOUCH_MS.set(System.currentTimeMillis());
    }

    public static boolean isFeedAutoScrollReady() {
        if (!isWaveOActive("feed_auto_scroll")) return false;
        return System.currentTimeMillis() - LAST_AUTO_SCROLL_TOUCH_MS.get() > 2500L;
    }

    // ── 9. Long-Press Zoom & 10. Carousel Arrows ───────────────────────────────

    public static boolean isLongPressZoomEnabled() {
        return isWaveOActive("long_press_zoom");
    }

    public static boolean shouldLoopCarousel() {
        return isWaveOActive("carousel_arrows");
    }

    // ── 11. Expand Captions & Strip Hashtags ───────────────────────────────────

    public static int captionMaxLines(Object surfaceEnum, int stockLines) {
        if (!isWaveOActive("expand_captions")) return stockLines;
        String surface = surfaceEnum != null ? surfaceEnum.toString().toUpperCase(Locale.ROOT) : "";
        if (surface.contains("STORY") || surface.contains("REEL_VIEWER_STORY")) {
            return stockLines;
        }
        SharedPreferences p = prefs();
        int limit = p != null ? p.getInt(PREF_CAPTION_MAX_LINES, 50) : 50;
        return Math.max(stockLines, limit);
    }

    public static CharSequence filterCaptionHashtags(CharSequence caption) {
        if (caption == null) {
            return null;
        }
        String text = caption.toString();
        if (InstagramWaveTInnovationsHelpers.shouldMuteTextByRules(text)) {
            return "";
        }
        if (!isWaveOActive("expand_captions")) {
            return caption;
        }
        SharedPreferences p = prefs();
        if (p == null || !p.getBoolean(PREF_STRIP_HASHTAGS, false)) {
            return caption;
        }
        String cleaned = text.replaceAll("(?m)\\s*#[\\p{L}\\p{N}_]+", "").trim();
        return cleaned.isEmpty() ? caption : cleaned;
    }

    // ── 12. Hide Captions (Feed & Reels) ───────────────────────────────────────

    public static boolean shouldHideFeedCaption() {
        return isWaveOActive("hide_captions");
    }

    public static boolean shouldHideReelCaption() {
        return isWaveOActive("hide_captions");
    }

    public static boolean showReelCaptionInComments(int stock) {
        if (isWaveOActive("hide_captions")) {
            return true;
        }
        return stock != 0;
    }

    // ── 13. Show Exact Post & Comment Time ─────────────────────────────────────

    private static final long MIN_VALID_EPOCH_SECONDS = 1_262_304_000L; // 2010-01-01T00:00:00Z

    public static String formatExactPostTime(Object formatter, Context ctx, double timestampSeconds) {
        if (!isWaveOActive("show_post_exact_time") || timestampSeconds < MIN_VALID_EPOCH_SECONDS) {
            return null;
        }
        return formatEpochSeconds((long) timestampSeconds);
    }

    public static String formatExactPostTimeLong(Object formatter, Context ctx, long timestampSeconds) {
        if (!isWaveOActive("show_post_exact_time")) {
            return null;
        }
        long sec = timestampSeconds > 10_000_000_000L ? (timestampSeconds / 1000L) : timestampSeconds;
        if (sec < MIN_VALID_EPOCH_SECONDS) {
            return null;
        }
        return formatEpochSeconds(timestampSeconds);
    }

    public static String formatEpochSeconds(long epochSeconds) {
        try {
            long millis = epochSeconds > 10_000_000_000L ? epochSeconds : epochSeconds * 1000L;
            DateFormat fmt = new SimpleDateFormat("MMM d, HH:mm", Locale.getDefault());
            return fmt.format(new Date(millis));
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ── 14. Rounded Post Corners ───────────────────────────────────────────────

    public static float adjustCornerRadius(float stockRadiusPx) {
        if (!isWaveOActive("rounded_post_corners")) return stockRadiusPx;
        SharedPreferences p = prefs();
        int dp = p != null ? p.getInt(PREF_CORNER_RADIUS_DP, 16) : 16;
        Context ctx = InstagramRuntime.getAppContext();
        float density = ctx != null ? ctx.getResources().getDisplayMetrics().density : 2.75f;
        float customPx = dp * density;
        return Math.max(stockRadiusPx, customPx);
    }

    // ── 15. Ask Before Refresh (Two-Pull Confirmation Window) ──────────────────

    public static boolean shouldConfirmBeforeRefresh(final View refreshLayout) {
        if (!isWaveOActive("ask_before_refresh")) return false;
        Activity act = InstagramRuntime.getCurrentResumedActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return false;
        long now = android.os.SystemClock.elapsedRealtime();
        long prev = LAST_REFRESH_PULL_MS.get();
        if (prev > 0L && (now - prev) <= 3_500L) {
            LAST_REFRESH_PULL_MS.set(0L);
            return false; // Second pull confirms refresh!
        }
        LAST_REFRESH_PULL_MS.set(now);
        toastOnMain(InstagramI18n.t("Kéo lại trong 3 giây để xác nhận tải lại bảng tin", "Pull again within 3s to confirm refresh"));
        return true;
    }

    public static boolean shouldConfirmTabRetap() {
        return isWaveOActive("ask_before_refresh");
    }

    // ── 16. Immediately Hide Blocked User's Posts ──────────────────────────────

    public static void recordBlockedUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) return;
        String clean = userId.trim();
        SESSION_BLOCKED_USERS.add(clean);
        SharedPreferences p = prefs();
        if (p != null) {
            synchronized (PREF_LOCK) {
                Set<String> stored = p.getStringSet(PREF_BLOCKED_USERS, null);
                Set<String> next = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
                next.add(clean);
                p.edit().putStringSet(PREF_BLOCKED_USERS, next).apply();
            }
        }
    }

    public static boolean isBlockedUserHidden(String userId) {
        if (!isWaveOActive("hide_blocked_posts_now") || userId == null) return false;
        if (SESSION_BLOCKED_USERS.contains(userId)) return true;
        SharedPreferences p = prefs();
        Set<String> stored = p != null ? p.getStringSet(PREF_BLOCKED_USERS, null) : null;
        return stored != null && stored.contains(userId);
    }

    public static boolean shouldSkipPostBlockPopup() {
        return isWaveOActive("hide_blocked_posts_now");
    }

    // ── 17. Hide Follow/Subscribe & 18. Hide Header Subtitle Line ──────────────

    public static boolean shouldHideFeedFollowButton(int stock) {
        if (isWaveOActive("hide_feed_follow_button")) return false;
        return stock != 0;
    }

    public static boolean shouldHideHeaderSubtitle(String pillKind) {
        if (!isWaveOActive("hide_header_subtitle_line")) return false;
        if (pillKind == null) return false;
        String lower = pillKind.toLowerCase(Locale.ROOT);
        // Never strip sponsored / paid partnership legal disclosures
        if (lower.contains("sponsored") || lower.contains("paid_partnership")) return false;
        return true;
    }

    // ── 19. Granular UFI Button Hider ──────────────────────────────────────────

    public static boolean filterUfiActionFlag(String flagName, int stockEnabled) {
        if (stockEnabled == 0 || flagName == null) return false;
        String lower = flagName.toLowerCase(Locale.ROOT);
        if (lower.contains("like") && InstagramWaveTSupersetHelpers.shouldHideLikeButtons()) {
            return false;
        }
        if (lower.contains("save") && InstagramWaveTSupersetHelpers.shouldHideReelsSaveButton()
                && !InstagramWaveTSupersetHelpers.shouldShowSaveInPostMenu()) {
            return false;
        }
        if (!isWaveOActive("granular_ufi_button_hider")) {
            return true;
        }
        SharedPreferences p = prefs();
        String hiddenCsv = p != null ? p.getString(PREF_HIDDEN_UFI, "shouldShowShareCountInUfi") : "shouldShowShareCountInUfi";
        if (hiddenCsv == null || hiddenCsv.isEmpty()) return true;
        for (String tok : hiddenCsv.split(",")) {
            String t = tok.trim().toLowerCase(Locale.ROOT);
            if (!t.isEmpty() && lower.contains(t)) {
                return false;
            }
        }
        return true;
    }

    /** Reels Share button guard wired to Instagram's ClipsViewerConfig share check (adapted from HushGram GPL-3.0). */
    public static boolean shouldHideReelsShareButton() {
        if (!isWaveOActive("granular_ufi_button_hider")) return false;
        return !filterUfiActionFlag("isShareEnabled", 1)
                || !filterUfiActionFlag("shouldShowShareCountInUfi", 1);
    }

    // ── 20. Explore Non-Personalized Lock & Search Power Tools ─────────────────

    public static boolean shouldLockNonPersonalizedExplore() {
        return isWaveOActive("explore_and_search_tools")
                || InstagramSettings.isActive(InstagramPatchFeature.EXPLORE_NO_PERSONALIZATION);
    }

    public static boolean shouldHideExploreNullSuggestions() {
        return isWaveOActive("explore_and_search_tools");
    }

    public static int uncapRecentSearches(int stockLimit) {
        int res = InstagramWaveTSupersetHelpers.expandRecentSearchLimit(stockLimit);
        if (isWaveOActive("explore_and_search_tools")) {
            return Math.max(res, 200);
        }
        return res;
    }

    // ── 21–25. Comments Power Suite ────────────────────────────────────────────

    public static void copyCommentToClipboard(Context ctx, String text, String author) {
        if (!isWaveOActive("copy_and_save_comments")) return;
        Context app = ctx != null ? ctx : InstagramRuntime.getAppContext();
        if (app == null || text == null || text.isEmpty()) return;
        try {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                String label = author != null && !author.isEmpty() ? ("@" + author) : "Comment";
                cm.setPrimaryClip(ClipData.newPlainText(label, text));
                toastOnMain(InstagramI18n.t("Đã sao chép bình luận", "Copied comment text"));
            }
        } catch (Throwable ignored) {
        }
    }

    public static boolean shouldAutoTranslateComment(String currentStateName, String commentText) {
        if (!isWaveOActive("auto_translate_comments")) return false;
        if (currentStateName == null
                || (!currentStateName.contains("SHOW_TRANSLATION") && !currentStateName.contains("UNTRANSLATED"))) {
            return false;
        }
        long now = System.currentTimeMillis();
        long prev = LAST_TRANSLATE_MS.get();
        if (now - prev < 1000L) return false; // 1/s rate limit
        return LAST_TRANSLATE_MS.compareAndSet(prev, now);
    }

    public static boolean shouldHideCommentClutter(String rowTag) {
        if (rowTag == null) return false;
        String lower = rowTag.toLowerCase(Locale.ROOT);
        if (InstagramWaveTSupersetHelpers.shouldHideReelAuthorCommentOverlay()
                && (lower.contains("author_comment") || lower.contains("pinned_comment"))) {
            return true;
        }
        if (!isWaveOActive("hide_comment_gifs_and_clutter")) return false;
        return lower.contains("giphy") || lower.contains("comment_gif")
                || lower.contains("xar_info_row")
                || lower.contains("ccp_information_row") || lower.contains("photo_comment_child");
    }

    public static int shouldSkipCommentTapReply() {
        return isWaveOActive("disable_comment_tap_reply") ? 1 : 0;
    }

    public static void setCommentPhotoOverlayOpen(boolean open) {
        commentPhotoOverlayOpen = open;
    }

    public static boolean isCommentPhotoOverlayOpen() {
        return commentPhotoOverlayOpen;
    }

    public static boolean onActivityBackPressed(Activity activity) {
        if (isWaveOActive("comment_media_zoom_and_back") && commentPhotoOverlayOpen) {
            commentPhotoOverlayOpen = false;
            return true;
        }
        return false;
    }

    // ── Original Innovation #2: Smart Feed Content-Type Filter Chips ───────────

    public static int getActiveFeedTypePill() {
        return ACTIVE_FEED_PILL.get();
    }

    public static void setActiveFeedTypePill(int mode) {
        if (mode < FEED_PILL_ALL || mode > FEED_PILL_VIDEOS) mode = FEED_PILL_ALL;
        ACTIVE_FEED_PILL.set(mode);
    }

    public static boolean shouldKeepFeedMediaForTypePill(Object media) {
        if (!isWaveOActive("feed_type_filter_pills")) return true;
        int mode = ACTIVE_FEED_PILL.get();
        if (mode == FEED_PILL_ALL || media == null) return true;
        List<?> carousel = InstagramMediaAndCreationHelpers.mediaCarouselList(media);
        boolean isCarousel = carousel != null && !carousel.isEmpty();
        List<?> videos = InstagramMediaAndCreationHelpers.mediaVideoVersions(media);
        boolean isVideo = videos != null && !videos.isEmpty();
        switch (mode) {
            case FEED_PILL_PHOTOS:
                return !isVideo && !isCarousel;
            case FEED_PILL_CAROUSELS:
                return isCarousel;
            case FEED_PILL_VIDEOS:
                return isVideo;
            default:
                return true;
        }
    }

    public static void applyFeedPillsOverlay(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        final View existing = decor.findViewWithTag(TAG_FEED_PILLS_BAR);
        if (!isWaveOActive("feed_type_filter_pills")) {
            if (existing != null) {
                decor.post(() -> {
                    try {
                        ((ViewGroup) decor).removeView(existing);
                    } catch (Throwable ignored) { }
                });
            }
            return;
        }
        String cls = activity.getClass().getName();
        if (!cls.contains("InstagramMainActivity")) return;
        if (existing != null) return;

        decor.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                if (decor.findViewWithTag(TAG_FEED_PILLS_BAR) != null) return;
                try {
                    LinearLayout bar = new LinearLayout(activity);
                    bar.setTag(TAG_FEED_PILLS_BAR);
                    bar.setOrientation(LinearLayout.HORIZONTAL);
                    bar.setGravity(Gravity.CENTER);
                    bar.setPadding(16, 6, 16, 6);
                    final String[] labels = new String[]{
                            InstagramI18n.t("Tất cả", "All"),
                            InstagramI18n.t("Ảnh", "Photos"),
                            InstagramI18n.t("Album", "Carousels"),
                            InstagramI18n.t("Video", "Videos")
                    };
                    final TextView[] chips = new TextView[labels.length];
                    for (int i = 0; i < labels.length; i++) {
                        final int idx = i;
                        TextView chip = new TextView(activity);
                        chip.setText(labels[i]);
                        chip.setTextSize(11f);
                        chip.setPadding(18, 6, 18, 6);
                        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                        clp.leftMargin = 6;
                        clp.rightMargin = 6;
                        chip.setLayoutParams(clp);
                        styleFeedChip(chip, idx == ACTIVE_FEED_PILL.get());
                        chip.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                setActiveFeedTypePill(idx);
                                for (int k = 0; k < chips.length; k++) {
                                    styleFeedChip(chips[k], k == idx);
                                }
                                toastOnMain(InstagramI18n.t("Bộ lọc bảng tin: ", "Feed filter: ") + labels[idx]);
                            }
                        });
                        chips[i] = chip;
                        bar.addView(chip);
                    }
                    android.widget.FrameLayout.LayoutParams lp = new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.TOP | Gravity.CENTER_HORIZONTAL
                    );
                    float dp = activity.getResources().getDisplayMetrics().density;
                    lp.topMargin = (int) (86 * dp);
                    ((ViewGroup) decor).addView(bar, lp);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void styleFeedChip(TextView chip, boolean active) {
        if (chip == null) return;
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(24f);
        bg.setColor(active ? 0xDD34D399 : 0xAA181C24);
        chip.setBackground(bg);
        chip.setTextColor(active ? Color.BLACK : Color.WHITE);
    }

    private static boolean isWaveOActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }
}
