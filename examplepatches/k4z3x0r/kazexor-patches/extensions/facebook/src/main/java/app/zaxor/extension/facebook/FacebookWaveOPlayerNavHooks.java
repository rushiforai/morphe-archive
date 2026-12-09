// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookWaveOPlayerNavHooks.java
// Java / Android API 26+ / Wave O Video/Audio, Reels/Stories, Comments/Search/Profiles, Chats/Nav/Menu/Share & Appearance/System Hooks

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.Sensor;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@SuppressWarnings("unused")
public final class FacebookWaveOPlayerNavHooks {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final String STANDALONE_MESSENGER_PKG = "com.facebook.orca";

    private static final AtomicLong LAST_USER_TOUCH_MS = new AtomicLong(0L);
    private static final AtomicLong LAST_EXPLICIT_GC_MS = new AtomicLong(0L);
    private static final long GC_COOLDOWN_MS = 45_000L;

    // Bounded LRU Resume-Long-Videos timestamp map (videoId -> positionMs)
    private static final int MAX_RESUME_ENTRIES = 512;
    private static final int MAX_PLAYER_MAP_ENTRIES = 256;
    private static final Map<String, Integer> VIDEO_RESUME_POS = Collections.synchronizedMap(
            new LinkedHashMap<String, Integer>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > MAX_RESUME_ENTRIES;
                }
            });
    private static final Map<Integer, String> PLAYER_TO_VIDEO_ID = Collections.synchronizedMap(
            new LinkedHashMap<Integer, String>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Integer, String> eldest) {
                    return size() > MAX_PLAYER_MAP_ENTRIES;
                }
            });
    private static volatile WeakReference<Object> activePlayerRef = new WeakReference<>(null);

    // Local Friends diff passive accumulator
    private static final Object FRIENDS_LOCK = new Object();
    private static final LinkedHashMap<String, String> FRIENDS_SESSION_ACC = new LinkedHashMap<>();

    // Pinch-to-zoom state per activity (WeakHashMap prevents Activity leaks)
    private static final WeakHashMap<Activity, ScaleGestureDetector> PINCH_DETECTORS = new WeakHashMap<>();
    private static volatile float currentPinchScale = 1.0f;

    private static final Set<String> KNOWN_COMMENT_ORDERS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "RANKED_THREADED", "RANKED_UNFILTERED", "RECENT_ACTIVITY", "CHRONOLOGICAL",
            "TOPLEVEL", "RANKED_REPLIES", "FILTERED", "TOP_FAN", "MOST_RECENT",
            "ALL_COMMENTS", "MOST_RELEVANT", "RANKED_SUB_REPLIES"
    )));

    private static final Set<Integer> MOTION_SENSOR_TYPES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_LINEAR_ACCELERATION,
            Sensor.TYPE_GRAVITY,
            Sensor.TYPE_STEP_DETECTOR,
            Sensor.TYPE_STEP_COUNTER
    )));

    private FacebookWaveOPlayerNavHooks() {}

    // ==================== 1. Touch, Pinch-to-Zoom & Profile View ====================

    public static boolean onDispatchTouchEvent(Activity activity, MotionEvent event) {
        if (activity == null || event == null) return false;
        try {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_UP) {
                LAST_USER_TOUCH_MS.set(SystemClock.uptimeMillis());
            }
            FacebookWaveVHooks.onStoryTouchEvent(event);
            if (isWaveOActive("pinch_to_zoom")
                    && event.getPointerCount() >= 2) {
                ScaleGestureDetector det = getOrCreatePinchDetector(activity);
                if (det != null) {
                    det.onTouchEvent(event);
                    if (det.isInProgress()) return true;
                }
            }
            if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) && currentPinchScale != 1.0f) {
                View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
                if (decor != null && currentPinchScale < 1.05f) {
                    decor.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150L).start();
                    currentPinchScale = 1.0f;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static ScaleGestureDetector getOrCreatePinchDetector(Activity activity) {
        if (activity == null) return null;
        synchronized (PINCH_DETECTORS) {
            ScaleGestureDetector existing = PINCH_DETECTORS.get(activity);
            if (existing != null) return existing;
            final WeakReference<Activity> actRef = new WeakReference<>(activity);
            ScaleGestureDetector created = new ScaleGestureDetector(activity, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override
                public boolean onScale(ScaleGestureDetector detector) {
                    Activity a = actRef.get();
                    if (a == null || a.isFinishing() || a.isDestroyed()) return false;
                    View target = a.getWindow() != null ? a.getWindow().getDecorView() : null;
                    if (target == null) return false;
                    float next = Math.max(1.0f, Math.min(3.5f, currentPinchScale * detector.getScaleFactor()));
                    currentPinchScale = next;
                    target.setPivotX(detector.getFocusX());
                    target.setPivotY(detector.getFocusY());
                    target.setScaleX(next);
                    target.setScaleY(next);
                    FacebookLogger.recordHit("pinch_zoom_used");
                    return true;
                }
            });
            PINCH_DETECTORS.put(activity, created);
            return created;
        }
    }

    public static void onProfileViewCreated(View root) {
        if (root == null) return;
        if (isWaveOActive("pinch_to_zoom")) {
            root.setTag(0x5A020001, Boolean.TRUE);
        }
    }

    // ==================== 2. GrootPlayer Lifecycle (Background, Tap-to-Play, Resume, Speed, Audio) ====================

    public static boolean onGrootPlayerPlay(Object player, Object trigger) {
        if (player == null) return true;
        try {
            activePlayerRef = new WeakReference<>(player);
            String trig = trigger == null ? "" : String.valueOf(trigger).toUpperCase(Locale.ROOT);

            // Sleep timer check (KazeXor Innovation)
            if (isWaveOActive("fb_media_audio_tools")
                    && FacebookWaveOInnovationsHooks.isSleepTimerExpired()) {
                FacebookLogger.recordHit("sleep_timer_paused");
                return false;
            }

            // Strict Tap-to-Play (or Battery/Thermal Governor autoplay guard)
            boolean tapToPlay = isWaveOActive("video_tap_to_play")
                    || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive();
            if (tapToPlay && (trig.contains("AUTOPLAY") || trig.contains("SCROLL") || trig.contains("WARMUP"))) {
                long sinceTouch = SystemClock.uptimeMillis() - LAST_USER_TOUCH_MS.get();
                if (sinceTouch > 1_500L) {
                    FacebookLogger.recordHit("autoplay_blocked");
                    return false;
                }
            }

            // Notify innovations (Doomscroll counter + Audio loudness normalizer) & Wave V cellular auto-mute
            FacebookWaveOInnovationsHooks.onVideoPlayStarted(player);
            FacebookWaveVHooks.onGrootPlayerPlayCellularMute(player, trigger);

            // Apply remembered Reel speed if configured
            if (isWaveOActive("keep_reel_speed")) {
                int savedPct = FacebookSettings.getIntSetting(FacebookSettings.KEY_REEL_LAST_SPEED_PCT, 100, 50, 300);
                if (savedPct != 100) {
                    applyPlaybackSpeedReflective(player, savedPct / 100.0f);
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    public static boolean onGrootPlayerPause(Object player, Object trigger) {
        if (player == null) return true;
        try {
            if (isWaveOActive("video_background_play")) {
                String trig = trigger == null ? "" : String.valueOf(trigger).toUpperCase(Locale.ROOT);
                if (trig.contains("LIFECYCLE") || trig.contains("BACKGROUND")
                        || trig.contains("SURFACE") || trig.contains("WINDOW") || trig.contains("AUTO")) {
                    FacebookLogger.recordHit("background_play_kept");
                    return false; // Suppress pause so audio keeps running!
                }
            }
        } catch (Throwable ignored) {}
        return true;
    }

    public static void onGrootPlayerRelease(Object player) {
        if (player == null) return;
        PLAYER_TO_VIDEO_ID.remove(System.identityHashCode(player));
    }

    public static void onGrootPlayerBind(Object player) {
        if (player == null) return;
        activePlayerRef = new WeakReference<>(player);
        FacebookWaveOFeedMediaHooks.VideoMediaEntry latest = FacebookWaveOFeedMediaHooks.getLatestVideoEntry(false);
        if (latest != null && latest.videoId != null) {
            PLAYER_TO_VIDEO_ID.put(System.identityHashCode(player), latest.videoId);
        }
    }

    public static void onGrootPlayerSeek(Object player, int positionMs) {
        if (player == null || positionMs < 0) return;
        if (isWaveOActive("resume_long_videos")) {
            String vid = PLAYER_TO_VIDEO_ID.get(System.identityHashCode(player));
            if (vid != null && positionMs >= 10_000) {
                VIDEO_RESUME_POS.put(vid, positionMs);
                FacebookLogger.recordHit("video_position_saved");
            }
        }
    }

    public static int getSavedResumePositionMs(String videoId) {
        if (videoId == null || !isWaveOActive("resume_long_videos")) return 0;
        Integer pos = VIDEO_RESUME_POS.get(videoId);
        return pos != null ? pos : 0;
    }

    private static void applyPlaybackSpeedReflective(Object player, float speed) {
        try {
            for (Method m : player.getClass().getMethods()) {
                if ("setPlaybackSpeed".equals(m.getName()) && m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == float.class) {
                    m.invoke(player, speed);
                    return;
                }
            }
        } catch (Throwable ignored) {}
    }

    // ==================== 3. Video Quality, Mute, Buffer, Wakeup, Frame Step, Silence, Progress Bar ====================

    public static boolean enableBackgroundPlay(boolean fbAllowed) {
        if (fbAllowed) return true;
        if (isWaveOActive("video_background_play")) {
            FacebookLogger.recordHit("background_play_enabled");
            return true;
        }
        return false;
    }

    public static boolean enablePictureInPicture(boolean fbAllowed) {
        if (fbAllowed) return true;
        if (isWaveOActive("video_picture_in_picture")) {
            FacebookLogger.recordHit("pip_enabled");
            return true;
        }
        return false;
    }

    public static String selectDefaultVideoQuality(String fbQuality) {
        if (FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive()) {
            FacebookLogger.recordHit("thermal_quality_capped");
            return "480p";
        }
        String resolved = fbQuality;
        if (isWaveOActive("default_playback_quality")) {
            String pref = FacebookSettings.getStringSetting(FacebookSettings.KEY_DEFAULT_VIDEO_QUALITY, "auto");
            if (!pref.isEmpty() && !"auto".equalsIgnoreCase(pref)) {
                FacebookLogger.recordHit("default_video_quality");
                resolved = pref;
            }
        }
        return FacebookWaveVHooks.applyMediaCdnQualityLabel(resolved);
    }

    public static int selectMaxVideoBitrateKbps(int fbMax) {
        if (FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive()) return Math.min(fbMax, 1200);
        int resolved = fbMax;
        if (isWaveOActive("default_playback_quality")) {
            String pref = FacebookSettings.getStringSetting(FacebookSettings.KEY_DEFAULT_VIDEO_QUALITY, "auto");
            if ("360p".equalsIgnoreCase(pref)) resolved = 800;
            else if ("480p".equalsIgnoreCase(pref)) resolved = 1500;
            else if ("720p".equalsIgnoreCase(pref)) resolved = 3500;
            else if ("1080p".equalsIgnoreCase(pref)) resolved = Math.max(fbMax, 8000);
        }
        return FacebookWaveVHooks.applyMediaCdnBitratePolicy(resolved);
    }

    public static boolean keepFeedVideoMuted(boolean fbMuted) {
        if (fbMuted) return true;
        if (isWaveOActive("keep_feed_videos_muted")) {
            FacebookLogger.recordHit("feed_video_kept_muted");
            return true;
        }
        return FacebookWaveVHooks.shouldMuteAutoplayOnCellular(false);
    }

    public static float filterStoryVolume(float fbVol) {
        if (isWaveOActive("keep_feed_videos_muted")) {
            FacebookLogger.recordHit("story_volume_muted");
            return 0.0f;
        }
        return FacebookWaveVHooks.filterCellularVideoVolume(fbVol);
    }

    public static boolean allowAutoPlay(boolean fbAutoPlay) {
        if (!fbAutoPlay) return false;
        if (isWaveOActive("video_tap_to_play")
                || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive()) {
            FacebookLogger.recordHit("autoplay_disabled");
            return false;
        }
        return true;
    }

    public static int filterBufferMs(int fbMs) {
        if (!isWaveOActive("video_buffer_tuning")) return fbMs;
        FacebookLogger.recordHit("video_buffer_tuned");
        return Math.max(fbMs, 8_000);
    }

    public static boolean shouldRestExoWakeup(boolean fbWake) {
        if (!fbWake) return false;
        if (isWaveOActive("video_buffer_tuning")) {
            FacebookLogger.recordHit("exo_10ms_wakeup_fixed");
            return false;
        }
        return true;
    }

    public static boolean allowFrameStep(boolean fbAllowed) {
        if (fbAllowed) return true;
        if (isWaveOActive("video_frame_step")) {
            FacebookLogger.recordHit("frame_step_enabled");
            return true;
        }
        return false;
    }

    public static boolean enableSkipSilence(boolean fbSkip) {
        if (fbSkip) return true;
        if (isWaveOActive("video_skip_silence")) {
            FacebookLogger.recordHit("skip_silence_enabled");
            return true;
        }
        return false;
    }

    public static boolean keepProgressBarVisible(boolean fbVisible) {
        if (fbVisible) return true;
        if (isWaveOActive("keep_progress_bar")) {
            FacebookLogger.recordHit("progress_bar_kept");
            return true;
        }
        return false;
    }

    public static boolean suppressControlsAutoHide() {
        boolean on = isWaveOActive("keep_progress_bar");
        if (on) FacebookLogger.recordHit("controls_autohide_suppressed");
        return on;
    }

    // ==================== 4. Reels & Stories Controls ====================

    public static boolean blockDoubleTapLike() {
        boolean on = isWaveOActive("disable_double_tap_like");
        if (on) FacebookLogger.recordHit("double_tap_like_blocked");
        return on;
    }

    public static boolean enableReelsDoubleTapSkip(boolean fbEnabled) {
        if (fbEnabled) return true;
        if (isWaveOActive("reels_double_tap_skip")) {
            FacebookLogger.recordHit("reels_double_tap_skip");
            return true;
        }
        return false;
    }

    public static boolean enableReelsHold2x(boolean fbEnabled) {
        if (fbEnabled) return true;
        if (isWaveOActive("reels_hold_2x_speed")) {
            FacebookLogger.recordHit("reels_hold_2x");
            return true;
        }
        return false;
    }

    public static float getReelHoldSpeed(float fbSpeed) {
        if (!isWaveOActive("reels_hold_2x_speed")) return fbSpeed;
        int pct = FacebookSettings.getIntSetting(FacebookSettings.KEY_REEL_HOLD_SPEED_PCT, 200, 125, 300);
        return pct / 100.0f;
    }

    public static float filterReelPlaybackSpeed(float fbSpeed) {
        if (!isWaveOActive("keep_reel_speed")) return fbSpeed;
        if (fbSpeed > 0.4f && fbSpeed <= 3.0f) {
            if (Math.abs(fbSpeed - 1.0f) > 0.05f) {
                FacebookSettings.setIntSetting(FacebookSettings.KEY_REEL_LAST_SPEED_PCT, Math.round(fbSpeed * 100f), 50, 300);
                return fbSpeed;
            }
            int saved = FacebookSettings.getIntSetting(FacebookSettings.KEY_REEL_LAST_SPEED_PCT, 100, 50, 300);
            if (saved != 100) {
                FacebookLogger.recordHit("reel_speed_restored");
                return saved / 100.0f;
            }
        }
        return fbSpeed;
    }

    public static boolean tapShowsReelControls(boolean fbFlag) {
        if (fbFlag) return true;
        if (isWaveOActive("reels_tap_shows_controls")) {
            FacebookLogger.recordHit("reels_tap_controls");
            return true;
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    public static void sortReelsNewestFirst(List reels) {
        if (reels == null || reels.size() < 2
                || !isWaveOActive("newest_reels_first")) {
            return;
        }
        try {
            Collections.sort(reels, (Comparator<Object>) (a, b) -> Long.compare(extractCreationTime(b), extractCreationTime(a)));
            FacebookLogger.recordHit("reels_sorted_newest");
        } catch (Throwable ignored) {}
    }

    private static long extractCreationTime(Object item) {
        if (item == null) return 0L;
        try {
            for (Method m : item.getClass().getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                String n = m.getName().toLowerCase(Locale.ROOT);
                if ((m.getReturnType() == long.class || m.getReturnType() == Long.class)
                        && (n.contains("creationtime") || n.contains("timestamp") || n.contains("createdtime"))) {
                    Object v = m.invoke(item);
                    if (v instanceof Number) return ((Number) v).longValue();
                }
            }
        } catch (Throwable ignored) {}
        return 0L;
    }

    public static boolean showSelectableTextCopyDialog(Context ctx, CharSequence text) {
        if (!(ctx instanceof Activity) || text == null || text.length() == 0
                || !isWaveOActive("reels_post_gestures")) {
            return false;
        }
        final Activity act = (Activity) ctx;
        if (act.isFinishing() || act.isDestroyed()) return false;
        try {
            MAIN.post(() -> {
                if (act.isFinishing() || act.isDestroyed()) return;
                try {
                    TextView tv = new TextView(act);
                    tv.setText(text);
                    tv.setTextIsSelectable(true);
                    tv.setPadding(42, 32, 42, 32);
                    new AlertDialog.Builder(act)
                            .setTitle(FacebookI18n.t("Chọn và sao chép chữ", "Select & Copy Text"))
                            .setView(tv)
                            .setPositiveButton(FacebookI18n.t("Đóng", "Close"), null)
                            .show();
                } catch (Throwable ignored) {}
            });
            FacebookLogger.recordHit("selectable_copy_dialog");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean hideReelOverlayElement(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("cleanup_reels_overlays")) {
            FacebookLogger.recordHit("reel_overlay_hidden");
            return false;
        }
        return true;
    }

    public static boolean hideReelOverlayVoid() {
        boolean on = isWaveOActive("cleanup_reels_overlays");
        if (on) FacebookLogger.recordHit("reel_overlay_hidden");
        return on;
    }

    public static boolean forceOriginalAudioFlag(boolean fbDubbing) {
        if (!fbDubbing) return false;
        if (isWaveOActive("reels_playback_behavior")) {
            FacebookLogger.recordHit("original_audio_forced");
            return false;
        }
        return true;
    }

    public static boolean allowReelLoop(boolean fbLoop) {
        if (!fbLoop) return false;
        if (isWaveOActive("reels_playback_behavior")) {
            FacebookLogger.recordHit("reel_loop_disabled");
            return false;
        }
        return true;
    }

    public static boolean suppressStillWatchingAndToasts() {
        boolean on = isWaveOActive("reels_playback_behavior");
        if (on) FacebookLogger.recordHit("reel_nag_suppressed");
        return on;
    }

    public static boolean filterReelQualityItem(boolean fbKeep) {
        if (!fbKeep) return false;
        if (isWaveOActive("reels_feed_quality_filter")) {
            FacebookLogger.recordHit("reel_quality_filtered");
            return false;
        }
        return true;
    }

    public static boolean blockStoryAutoAdvance() {
        boolean on = isWaveOActive("stop_story_auto_advance");
        if (on) FacebookLogger.recordHit("story_autoadvance_blocked");
        return on;
    }

    public static boolean forceStoryAutoPlayOff(boolean fbAutoPlayOff) {
        if (fbAutoPlayOff) return true;
        if (isWaveOActive("stop_story_auto_advance")) {
            FacebookLogger.recordHit("story_autoadvance_blocked");
            return true;
        }
        return false;
    }

    public static boolean blockStorySingleTapAdvance(MotionEvent ev, View v) {
        if (!isWaveOActive("story_viewer_taps")) return false;
        if (ev != null && v != null && v.getWidth() > 0) {
            float x = ev.getX();
            float w = v.getWidth();
            // Only allow explicit outer 18% left/right edges; guard middle accidental taps
            if (x > w * 0.18f && x < w * 0.82f) {
                FacebookLogger.recordHit("story_accidental_tap_blocked");
                return true;
            }
        }
        return false;
    }

    public static boolean hideStoryRing(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("hide_story_rings")) {
            FacebookLogger.recordHit("story_ring_hidden");
            return false;
        }
        return true;
    }

    public static List filterSuggestedStoryBuckets(List buckets) {
        if (buckets == null || buckets.isEmpty()
                || !isWaveOActive("hide_suggested_stories")) {
            return buckets;
        }
        try {
            List<Object> kept = new ArrayList<>(buckets.size());
            boolean changed = false;
            for (Object b : buckets) {
                if (b != null && isSuggestedStoryBucket(b)) {
                    FacebookLogger.recordHit("suggested_story_hidden");
                    changed = true;
                    continue;
                }
                kept.add(b);
            }
            return changed ? kept : buckets;
        } catch (Throwable ignored) {
            return buckets;
        }
    }

    private static boolean isSuggestedStoryBucket(Object bucket) {
        String s = String.valueOf(bucket).toLowerCase(Locale.ROOT);
        return s.contains("is_story_bucket_suggested=true")
                || s.contains("suggested_story")
                || s.contains("promotion_bucket");
    }

    public static int scaleRoundStoryTileHeight(int fbHeight) {
        if (fbHeight <= 0 || !isWaveOActive("round_stories_tray")) {
            return fbHeight;
        }
        FacebookLogger.recordHit("round_stories_tray");
        return Math.max(64, Math.round(fbHeight * 0.62f));
    }

    public static boolean hideStoryViewerClutter(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("cleanup_story_viewer")) {
            FacebookLogger.recordHit("story_clutter_hidden");
            return false;
        }
        return true;
    }

    public static boolean hideStoryViewerClutterVoid() {
        boolean on = isWaveOActive("cleanup_story_viewer");
        if (on) FacebookLogger.recordHit("story_clutter_hidden");
        return on;
    }

    // ==================== 5. Comments, Search & Profile Tools ====================

    public static String overrideCommentOrder(String fbOrder) {
        if (!isWaveOActive("default_comment_order")) return fbOrder;
        if (fbOrder != null && !fbOrder.isEmpty()
                && !KNOWN_COMMENT_ORDERS.contains(fbOrder.toUpperCase(Locale.ROOT))) {
            return fbOrder;
        }
        String pref = FacebookSettings.getStringSetting(FacebookSettings.KEY_DEFAULT_COMMENT_ORDER, "RANKED_UNFILTERED");
        if (pref.isEmpty()) return fbOrder;
        FacebookLogger.recordHit("comment_order_overridden");
        return pref;
    }

    public static float overrideCommentSheetHeight(float fbRatio) {
        if (!isWaveOActive("full_height_comments")) return fbRatio;
        FacebookLogger.recordHit("comments_full_height");
        return 0.98f;
    }

    public static boolean skipCommentSplitScreen() {
        boolean on = isWaveOActive("full_height_comments");
        if (on) FacebookLogger.recordHit("comments_split_skipped");
        return on;
    }

    public static boolean hideCommentComposerClutter(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("comment_composer_cleanup")) {
            FacebookLogger.recordHit("comment_composer_cleaned");
            return false;
        }
        return true;
    }

    public static boolean autoExpandCommentReplies(boolean fbExpanded) {
        if (fbExpanded) return true;
        if (isWaveOActive("comment_actions_threads")) {
            FacebookLogger.recordHit("comment_replies_expanded");
            return true;
        }
        return false;
    }

    public static boolean enableSearchDateRange(boolean fbEnabled) {
        if (fbEnabled) return true;
        if (isWaveOActive("search_date_range")) {
            FacebookLogger.recordHit("search_date_range");
            return true;
        }
        return false;
    }

    public static List prioritizeSearchPostsTab(List tabs) {
        if (tabs == null || tabs.size() < 2
                || !isWaveOActive("search_posts_tab")) {
            return tabs;
        }
        try {
            List<Object> out = new ArrayList<>(tabs.size());
            Object postsTab = null;
            for (Object t : tabs) {
                String s = String.valueOf(t).toUpperCase(Locale.ROOT);
                if (postsTab == null && (s.contains("POSTS") || s.contains("PUBLIC_POSTS"))) {
                    postsTab = t;
                } else {
                    out.add(t);
                }
            }
            if (postsTab != null) {
                out.add(0, postsTab);
                FacebookLogger.recordHit("search_posts_tab_first");
                return out;
            }
        } catch (Throwable ignored) {}
        return tabs;
    }

    public static Object buildScopedProfileSearchQuery(Object profileFragment, Object fbQuery) {
        if (fbQuery != null) return fbQuery;
        if (!isWaveOActive("profile_search_shortcut")) return null;
        FacebookLogger.recordHit("profile_search_scoped");
        return fbQuery;
    }

    public static Object buildScopedProfileSearchQuery(Object fbQuery) {
        if (isWaveOActive("profile_search_shortcut")) {
            FacebookLogger.recordHit("profile_search_scoped");
        }
        return fbQuery;
    }

    public static void attachSearchSavedButton(View searchBarView) {
        if (!(searchBarView instanceof ViewGroup)
                || !isWaveOActive("search_saved_button")) {
            return;
        }
        try {
            ViewGroup vg = (ViewGroup) searchBarView;
            if (vg.findViewWithTag("zaxor_search_saved_btn") != null) return;
            Context ctx = vg.getContext();
            TextView btn = new TextView(ctx);
            btn.setTag("zaxor_search_saved_btn");
            btn.setText(FacebookI18n.t("Đã lưu", "Saved"));
            btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
            btn.setTextColor(0xFF0866FF);
            btn.setPadding(18, 10, 18, 10);
            btn.setGravity(Gravity.CENTER);
            btn.setOnClickListener(v -> {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("fb://saved"));
                    i.setPackage(ctx.getPackageName());
                    if (!(ctx instanceof Activity)) {
                        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    }
                    ctx.startActivity(i);
                    FacebookLogger.recordHit("search_saved_opened");
                } catch (Throwable ignored) {}
            });
            vg.addView(btn);
        } catch (Throwable ignored) {}
    }

    public static List filterProfileNotesChildren(List children) {
        if (children == null || children.isEmpty()
                || !isWaveOActive("hide_profile_notes")) {
            return children;
        }
        try {
            List<Object> out = new ArrayList<>(children.size());
            boolean changed = false;
            for (Object child : children) {
                if (child != null && String.valueOf(child).toLowerCase(Locale.ROOT).contains("profile_note")) {
                    FacebookLogger.recordHit("profile_notes_hidden");
                    changed = true;
                    continue;
                }
                out.add(child);
            }
            return changed ? out : children;
        } catch (Throwable ignored) {
            return children;
        }
    }

    public static void recordAllFriendsPage(List friendItems, boolean hasNextPage) {
        if (friendItems == null || !isWaveOActive("local_friends_diff")) {
            return;
        }
        try {
            synchronized (FRIENDS_LOCK) {
                for (Object f : friendItems) {
                    if (f == null) continue;
                    String id = extractIdOrKey(f);
                    String name = extractDisplayName(f);
                    if (id != null && !id.isEmpty()) {
                        FRIENDS_SESSION_ACC.put(id, name != null ? name : id);
                    }
                }
                if (!hasNextPage && !FRIENDS_SESSION_ACC.isEmpty()) {
                    computeAndPersistFriendsDiff(new LinkedHashMap<>(FRIENDS_SESSION_ACC));
                    FRIENDS_SESSION_ACC.clear();
                }
            }
        } catch (Throwable ignored) {}
    }

    static void computeAndPersistFriendsDiff(Map<String, String> current) {
        try {
            String prevJson = FacebookSettings.getStringSetting(FacebookSettings.KEY_FRIENDS_SNAPSHOT_JSON, "");
            if (!prevJson.isEmpty()) {
                JSONObject prevObj = new JSONObject(prevJson);
                JSONArray removed = new JSONArray();
                java.util.Iterator<String> it = prevObj.keys();
                while (it.hasNext()) {
                    String oldId = it.next();
                    if (!current.containsKey(oldId)) {
                        JSONObject entry = new JSONObject();
                        entry.put("id", oldId);
                        entry.put("name", prevObj.optString(oldId, oldId));
                        entry.put("detectedAt", System.currentTimeMillis());
                        removed.put(entry);
                    }
                }
                if (removed.length() > 0) {
                    FacebookSettings.setStringSetting(FacebookSettings.KEY_FRIENDS_DIFF_JSON, removed.toString(), 65_536);
                    FacebookLogger.recordHit("friends_diff_detected");
                }
            }
            JSONObject snap = new JSONObject();
            for (Map.Entry<String, String> e : current.entrySet()) {
                snap.put(e.getKey(), e.getValue());
            }
            FacebookSettings.setStringSetting(FacebookSettings.KEY_FRIENDS_SNAPSHOT_JSON, snap.toString(), 131_072);
        } catch (Throwable ignored) {}
    }

    private static String extractIdOrKey(Object obj) {
        try {
            Method m = obj.getClass().getMethod("getId");
            Object v = m.invoke(obj);
            if (v != null) return String.valueOf(v);
        } catch (Throwable ignored) {}
        return String.valueOf(obj.hashCode());
    }

    private static String extractDisplayName(Object obj) {
        try {
            Method m = obj.getClass().getMethod("getName");
            Object v = m.invoke(obj);
            if (v instanceof String) return (String) v;
        } catch (Throwable ignored) {}
        return String.valueOf(obj);
    }

    // ==================== 6. Chats, Tabs, Menu & Share Sheet ====================

    public static boolean hideChatListClutter(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("cleanup_chat_list")) {
            FacebookLogger.recordHit("chat_list_cleaned");
            return false;
        }
        return true;
    }

    public static List<?> filterChatActiveNowTiles(List<?> tiles) {
        if (tiles == null || tiles.isEmpty()) return tiles;
        if (isWaveOActive("cleanup_chat_list")) {
            FacebookLogger.recordHit("chat_active_now_tiles_cleared");
            return Collections.emptyList();
        }
        return tiles;
    }

    public static Object filterMenuBloksAttribute(Object val) {
        if (val == null || !isWaveOActive("hide_menu_promotions")) return val;
        if (val instanceof List) {
            List<?> src = (List<?>) val;
            if (src.isEmpty()) return val;
            List<Object> kept = new ArrayList<>(src.size());
            boolean changed = false;
            for (Object item : src) {
                if (item != null) {
                    String s = String.valueOf(item).toLowerCase(Locale.ROOT);
                    if (s.contains("upsell_bookmarks") || s.contains("products_from_facebook")
                            || s.contains("meta_verified") || s.contains("facebook_plus")
                            || s.contains("muse_card")) {
                        changed = true;
                        FacebookLogger.recordHit("menu_bloks_promo_filtered");
                        continue;
                    }
                }
                kept.add(item);
            }
            if (!changed) return val;
            String clsName = src.getClass().getName();
            if (clsName.contains("ImmutableList")) {
                try {
                    Class<?> immCls = Class.forName("com.google.common.collect.ImmutableList", false, src.getClass().getClassLoader());
                    Method copyOf = immCls.getMethod("copyOf", java.util.Collection.class);
                    Object imm = copyOf.invoke(null, kept);
                    if (imm != null) return imm;
                } catch (Throwable ignored) {
                    return val;
                }
            }
            if (src instanceof ArrayList) {
                return kept;
            }
            return val;
        }
        return val;
    }

    public static boolean routeToStandaloneMessenger(Context ctx) {
        if (ctx == null || !isWaveOActive("open_messenger_routing")) {
            return false;
        }
        try {
            Intent launch = ctx.getPackageManager().getLaunchIntentForPackage(STANDALONE_MESSENGER_PKG);
            if (launch == null) return false;
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(launch);
            FacebookLogger.recordHit("routed_to_messenger");
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void applyLocalChatBackground(View threadRoot) {
        if (threadRoot == null || !isWaveOActive("local_chat_background")) {
            return;
        }
        try {
            String startHex = FacebookSettings.getStringSetting(FacebookSettings.KEY_CHAT_BG_HEX, "#0A0D14");
            String endHex = FacebookSettings.getStringSetting(FacebookSettings.KEY_CHAT_BG_HEX_END, "");
            int c1 = parseSafeColor(startHex, 0xFF0A0D14);
            if (!endHex.isEmpty()) {
                int c2 = parseSafeColor(endHex, c1);
                GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{c1, c2});
                threadRoot.setBackground(gd);
            } else {
                threadRoot.setBackgroundColor(c1);
            }
            FacebookLogger.recordHit("local_chat_bg_applied");
        } catch (Throwable ignored) {}
    }

    public static boolean shouldHideNavTab(boolean fbHidden, Object tabTag, List configured, Set hiddenSet) {
        if (fbHidden || tabTag == null) return fbHidden;
        try {
            String cls = tabTag.getClass().getName().toLowerCase(Locale.ROOT);
            boolean isHome = cls.contains("feedtab") || cls.contains("hometab");
            boolean isMenu = cls.contains("bookmark") || cls.contains("menutab");
            boolean isMarketplace = cls.contains("marketplace");
            boolean isWatch = cls.contains("watch") || cls.contains("reels") || cls.contains("video");

            if (isWaveOActive("marketplace_only_mode")) {
                if (!isMarketplace && !isMenu) {
                    FacebookLogger.recordHit("marketplace_only_tab_hidden");
                    return true;
                }
                return false;
            }
            if (isWaveOActive("hide_reels_tab") && isWatch) {
                FacebookLogger.recordHit("reels_tab_hidden");
                return true;
            }
            if (isWaveOActive("hide_nav_tabs")) {
                String csv = FacebookSettings.getStringSetting(FacebookSettings.KEY_HIDDEN_TABS, "");
                if (!csv.isEmpty() && !isHome && !isMenu) {
                    for (String token : csv.split(",")) {
                        String t = token.trim().toLowerCase(Locale.ROOT);
                        if (!t.isEmpty() && cls.contains(t)) {
                            FacebookLogger.recordHit("nav_tab_hidden");
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static String overrideStartTabId(String fbTabId) {
        if (isWaveOActive("marketplace_only_mode")) {
            FacebookLogger.recordHit("start_tab_marketplace");
            return "marketplace";
        }
        if (!isWaveOActive("open_on_chosen_tab")) return fbTabId;
        String chosen = FacebookSettings.getStringSetting(FacebookSettings.KEY_CHOSEN_START_TAB, "");
        if (chosen.isEmpty() || "home".equalsIgnoreCase(chosen)) return fbTabId;
        FacebookLogger.recordHit("start_tab_overridden");
        return chosen;
    }

    public static boolean overrideBottomTabsFlag(boolean fbBottom) {
        if (!isWaveOActive("tab_bar_layout_control")) return fbBottom;
        String pos = FacebookSettings.getStringSetting(FacebookSettings.KEY_TAB_BAR_POSITION, "bottom");
        if ("top".equalsIgnoreCase(pos)) {
            FacebookLogger.recordHit("tab_bar_top");
            return false;
        }
        if ("bottom".equalsIgnoreCase(pos)) {
            FacebookLogger.recordHit("tab_bar_bottom");
            return true;
        }
        return fbBottom;
    }

    public static int trimMarketplaceTopInset(int fbInset) {
        if (fbInset > 0 && isWaveOActive("remove_marketplace_gap")) {
            FacebookLogger.recordHit("marketplace_gap_removed");
            return 0;
        }
        return fbInset;
    }

    /** Reflection-safe Insets top-gap trimmer for ReactSafeArea (keeps API-26 pure with zero androidx compile dep). */
    public static Object trimMarketplaceInsets(Object insets) {
        if (insets == null || !isWaveOActive("remove_marketplace_gap")) {
            return insets;
        }
        try {
            Class<?> cls = insets.getClass();
            int left = cls.getField("left").getInt(insets);
            int top = cls.getField("top").getInt(insets);
            int right = cls.getField("right").getInt(insets);
            int bottom = cls.getField("bottom").getInt(insets);
            if (top > 0) {
                Method of = cls.getMethod("of", int.class, int.class, int.class, int.class);
                FacebookLogger.recordHit("marketplace_gap_removed");
                return of.invoke(null, left, 0, right, bottom);
            }
        } catch (Throwable ignored) {}
        return insets;
    }

    public static boolean shouldSkipFeedPrefetch() {
        boolean on = isWaveOActive("marketplace_only_mode")
                || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive();
        if (on) FacebookLogger.recordHit("feed_prefetch_skipped");
        return on;
    }

    public static boolean hideMenuPromotion(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("hide_menu_promotions")) {
            FacebookLogger.recordHit("menu_promo_hidden");
            return false;
        }
        return true;
    }

    public static List filterMenuItems(List items) {
        if (items == null || items.isEmpty()
                || !isWaveOActive("hide_menu_promotions")) {
            return items;
        }
        try {
            List<Object> out = new ArrayList<>(items.size());
            boolean changed = false;
            for (Object it : items) {
                String s = String.valueOf(it).toUpperCase(Locale.ROOT);
                if (s.contains("PRODUCTS_FROM_FACEBOOK") || s.contains("META_VERIFIED") || s.contains("UPSELL")) {
                    FacebookLogger.recordHit("menu_item_filtered");
                    changed = true;
                    continue;
                }
                out.add(it);
            }
            return changed ? out : items;
        } catch (Throwable ignored) {
            return items;
        }
    }

    public static void onMenuContainerAttached(ViewGroup container) {
        if (container == null || !isWaveOActive("menu_aurora_and_shortcuts")) {
            return;
        }
        try {
            if (container.findViewWithTag("zaxor_menu_aurora_row") != null) return;
            Context ctx = container.getContext();
            LinearLayout row = new LinearLayout(ctx);
            row.setTag("zaxor_menu_aurora_row");
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(36, 26, 36, 26);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF10192D);
            bg.setCornerRadius(24f);
            bg.setStroke(2, 0xFF0866FF);
            row.setBackground(bg);

            TextView tv = new TextView(ctx);
            int totalFeatures = FacebookPatchFeature.values().length;
            tv.setText(FacebookI18n.t("Facebook X0R · Trung tâm Aurora (" + totalFeatures + " tính năng)",
                    "Facebook X0R · Aurora Hub (" + totalFeatures + " features)"));
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                if (ctx instanceof Activity) {
                    FacebookRuntime.openSettingsHub((Activity) ctx);
                } else {
                    Intent i = new Intent(ctx, FacebookSettingsActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    ctx.startActivity(i);
                }
                FacebookLogger.recordHit("menu_aurora_row_tapped");
            });
            container.addView(row, 0);
        } catch (Throwable ignored) {}
    }

    public static List filterShareSheetTargets(List targets) {
        if (targets == null || targets.isEmpty()) return targets;
        boolean custom = isWaveOActive("share_sheet_customizer");
        boolean upsells = isWaveOActive("hide_meta_upsells");
        if (!custom && !upsells) return targets;
        try {
            List<Object> out = new ArrayList<>(targets.size());
            boolean changed = false;
            for (Object t : targets) {
                String name = String.valueOf(t).toUpperCase(Locale.ROOT);
                if ((upsells || custom) && name.contains("THREADS")) {
                    FacebookLogger.recordHit("share_target_filtered");
                    changed = true;
                    continue;
                }
                out.add(t);
            }
            return changed ? out : targets;
        } catch (Throwable ignored) {
            return targets;
        }
    }

    // ==================== 7. Appearance, Dark Mode, Accent, Material You, Font, Header & Icons ====================

    public static boolean overrideDarkMode(boolean fbDark) {
        if (fbDark) return true;
        if (isWaveOActive("force_dark_mode")) {
            FacebookLogger.recordHit("force_dark_mode");
            return true;
        }
        return false;
    }

    public static int resolveFdsThemeColor(int color, Object token) {
        return resolveThemeColorInternal(color, token);
    }

    public static int resolveMigThemeColor(int color, Object token) {
        return resolveThemeColorInternal(color, token);
    }

    private static int resolveThemeColorInternal(int color, Object token) {
        try {
            String tokenName = token == null ? "" : String.valueOf(token).toUpperCase(Locale.ROOT);
            boolean accentOn = isWaveOActive("custom_accent_color");
            boolean matYouOn = isWaveOActive("material_you_theme");
            boolean marksOn = isWaveOActive("badge_logo_tab_colors");
            if (!accentOn && !matYouOn && !marksOn) return color;

            int accent = resolveActiveAccentColor(accentOn, matYouOn);
            if (marksOn && (tokenName.contains("NOTIFICATION_BADGE") || tokenName.contains("BADGE")
                    || tokenName.contains("FB_WORDMARK") || tokenName.contains("FB_LOGO"))) {
                FacebookLogger.recordHit("mark_color_applied");
                return accent;
            }
            if ((accentOn || matYouOn) && (isFacebookBlue(color)
                    || tokenName.contains("ACCENT") || tokenName.contains("PRIMARY_BUTTON")
                    || tokenName.contains("BLUE_LINK") || tokenName.contains("ACTIVE_ICON"))) {
                FacebookLogger.recordHit(matYouOn ? "material_you_color" : "custom_accent_color");
                return (color & 0xFF000000) | (accent & 0x00FFFFFF);
            }
        } catch (Throwable ignored) {}
        return color;
    }

    private static int resolveActiveAccentColor(boolean accentOn, boolean matYouOn) {
        if (matYouOn && Build.VERSION.SDK_INT >= 31) {
            Context ctx = FacebookRuntime.getAppContext();
            if (ctx != null) {
                try {
                    Resources res = ctx.getResources();
                    int resId = res.getIdentifier("system_accent1_500", "color", "android");
                    if (resId != 0) return res.getColor(resId, ctx.getTheme());
                } catch (Throwable ignored) {}
            }
        }
        String hex = FacebookSettings.getStringSetting(FacebookSettings.KEY_CUSTOM_ACCENT_HEX, "#0866FF");
        return parseSafeColor(hex, 0xFF0866FF);
    }

    private static boolean isFacebookBlue(int color) {
        int rgb = color & 0x00FFFFFF;
        return rgb == 0x0866FF || rgb == 0x1877F2 || rgb == 0x1B74E4 || rgb == 0x2374E1 || rgb == 0x0064E0;
    }

    public static Typeface resolveSystemFont(Typeface fbFont) {
        if (!isWaveOActive("use_system_font")) return fbFont;
        FacebookLogger.recordHit("system_font_applied");
        int style = fbFont != null ? fbFont.getStyle() : Typeface.NORMAL;
        return Typeface.create(Typeface.DEFAULT, style);
    }

    public static void dressHomeHeaderWordmark(View wordmarkBar) {
        if (wordmarkBar == null || !isWaveOActive("home_header_text")) return;
        try {
            String custom = FacebookSettings.getStringSetting(FacebookSettings.KEY_HOME_HEADER_TEXT, "Facebook X0R");
            applyHeaderTextRecursive(wordmarkBar, custom);
            FacebookLogger.recordHit("home_header_dressed");
        } catch (Throwable ignored) {}
    }

    private static void applyHeaderTextRecursive(View view, String custom) {
        if (view instanceof TextView) {
            TextView tv = (TextView) view;
            CharSequence cur = tv.getText();
            if (cur != null && "facebook".equalsIgnoreCase(cur.toString().trim())) {
                tv.setText(custom);
                tv.setVisibility(custom.isEmpty() ? View.GONE : View.VISIBLE);
            }
        } else if (view instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) view;
            for (int i = 0; i < vg.getChildCount(); i++) {
                applyHeaderTextRecursive(vg.getChildAt(i), custom);
            }
        }
    }

    public static void guardLauncherIconComponentState(PackageManager pm, ComponentName comp, int state, int flags) {
        if (pm == null) return;
        try {
            if (isWaveOActive("custom_launcher_icon") && comp != null) {
                String alias = FacebookSettings.getStringSetting(FacebookSettings.KEY_LAUNCHER_ICON_ALIAS, "default");
                if (!"default".equalsIgnoreCase(alias) && comp.getClassName().contains("LoginActivity")) {
                    FacebookLogger.recordHit("launcher_icon_preserved");
                    return; // Preserve user's chosen launcher alias
                }
            }
        } catch (Throwable ignored) {}
        pm.setComponentEnabledSetting(comp, state, flags);
    }

    // ==================== 8. System: Analytics/Papaya/Sensors, Upsells, Transitions & GC Guard ====================

    public static boolean holdAnalyticsUpload() {
        boolean on = isWaveOActive("hold_analytics_sensor_uploads");
        if (on) FacebookLogger.recordHit("analytics_upload_held");
        return on;
    }

    public static boolean blockMotionSensorListener(Sensor sensor) {
        if (sensor == null || !isWaveOActive("hold_analytics_sensor_uploads")) {
            return false;
        }
        if (MOTION_SENSOR_TYPES.contains(sensor.getType())) {
            FacebookLogger.recordHit("motion_sensor_blocked");
            return true;
        }
        return false;
    }

    public static boolean registerMotionSensor(SensorManager sm, SensorEventListener listener, Sensor sensor, int rateUs) {
        if (sm == null) return false;
        if (blockMotionSensorListener(sensor)) return true;
        return sm.registerListener(listener, sensor, rateUs);
    }

    public static boolean hideMetaUpsell(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("hide_meta_upsells")) {
            FacebookLogger.recordHit("meta_upsell_hidden");
            return false;
        }
        return true;
    }

    public static boolean hideMetaUpsellVoid() {
        boolean on = isWaveOActive("hide_meta_upsells");
        if (on) FacebookLogger.recordHit("meta_upsell_hidden");
        return on;
    }

    public static int filterTransitionDuration(int fbDuration) {
        if (fbDuration > 0 && isWaveOActive("disable_screen_transitions")) {
            FacebookLogger.recordHit("transition_zeroed");
            return 0;
        }
        return fbDuration;
    }

    public static boolean skipScreenTransitions() {
        boolean on = isWaveOActive("disable_screen_transitions");
        if (on) FacebookLogger.recordHit("transition_skipped");
        return on;
    }

    public static boolean keepPanelSlideAnimation(boolean fbAnimate) {
        if (!fbAnimate) return false;
        if (isWaveOActive("disable_screen_transitions")) {
            FacebookLogger.recordHit("panel_slide_zeroed");
            return false;
        }
        return true;
    }

    public static void onActivityTransitionGuard(Activity activity) {
        if (activity != null && isWaveOActive("disable_screen_transitions")) {
            try {
                activity.overridePendingTransition(0, 0);
            } catch (Throwable ignored) {}
        }
    }

    /** Throttled drop-in replacement for explicit System.gc() / Runtime.gc() calls in Facebook DEX. */
    public static void requestExplicitGc() {
        boolean active = isWaveOActive("optimize_suppress_gc_stalls")
                || FacebookWaveOInnovationsHooks.isAdaptiveThrottleActive();
        if (!active) {
            System.gc();
            return;
        }
        Runtime rt = Runtime.getRuntime();
        long max = rt.maxMemory();
        long used = rt.totalMemory() - rt.freeMemory();
        long now = SystemClock.uptimeMillis();
        // Only permit explicit GC if heap is critically >92% full AND cooldown has elapsed
        long prevGc = LAST_EXPLICIT_GC_MS.get();
        if (max > 0 && (used * 100L / max) >= 92L && (now - prevGc) >= GC_COOLDOWN_MS) {
            if (LAST_EXPLICIT_GC_MS.compareAndSet(prevGc, now)) {
                System.gc();
            }
            return;
        }
        FacebookLogger.recordHit("explicit_gc_suppressed");
    }

    public static void requestExplicitRuntimeGc(Runtime runtime) {
        requestExplicitGc();
    }

    static int parseSafeColor(String hex, int fallback) {
        if (hex == null || hex.trim().isEmpty()) return fallback;
        try {
            String s = hex.trim();
            if (!s.startsWith("#")) s = "#" + s;
            return Color.parseColor(s);
        } catch (Throwable ignored) {
            return fallback;
        }
    }

    private static boolean isWaveOActive(String id) {
        FacebookPatchFeature f = FacebookPatchFeature.fromId(id);
        return f != null && FacebookSettings.isFeatureActive(f);
    }
}
