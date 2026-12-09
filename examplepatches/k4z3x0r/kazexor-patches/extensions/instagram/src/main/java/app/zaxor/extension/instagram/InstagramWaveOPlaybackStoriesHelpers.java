package app.zaxor.extension.instagram;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.ConnectivityManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Wave O runtime & DEX bridge helpers for Reels, Stories, Background Play & PiP,
 * Default ExoPlayer ABR Quality, Mobile Data Saver, Resume Long Videos,
 * Full-Quality Video Uploads, Ultra HDR / HLG Uploads, and Full-Resolution Photo Loader.
 */
public final class InstagramWaveOPlaybackStoriesHelpers {
    private static final String PREF_ABR_QUALITY = "ig_waveo_abr_quality"; // 0=Auto,1=Highest,2=1080p,3=720p,4=480p,5=Lowest
    private static final String PREF_DATA_SAVER_ALWAYS = "ig_waveo_data_saver_always";
    private static final String PREF_SKIP_SECONDS = "ig_waveo_reel_skip_sec";
    private static final String PREF_SKIP_EDGE = "ig_waveo_reel_skip_edge";
    private static final String PREF_CAPTION_BLOCKLIST = "ig_waveo_caption_blocklist";
    private static final String PREF_MIN_REEL_VIEWS = "ig_waveo_min_reel_views";
    private static final String PREF_MAX_REEL_DURATION = "ig_waveo_max_reel_duration_sec";
    private static final String PREF_STORY_PRIORITY = "ig_waveo_story_priority_users";
    private static final String PREF_STORY_RING_SCALE = "ig_waveo_story_ring_scale";
    private static final String PREF_STORY_BAR_SCALE = "ig_waveo_story_bar_scale";
    private static final String PREF_SEEN_REELS = "ig_waveo_seen_reels";
    private static final String PREF_OWN_VIEWERS = "ig_waveo_own_story_viewers";
    private static final String PREF_UPLOAD_BITRATE_MBPS = "ig_waveo_upload_bitrate_mbps";
    private static final String PREF_UPLOAD_MAX_RES = "ig_waveo_upload_max_res";
    private static final String PREF_UPLOAD_MAX_FPS = "ig_waveo_upload_max_fps";
    private static final String PREF_REEL_TAP_MODE = "ig_waveo_reel_tap_mode";

    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());
    private static final Object PREF_LOCK = new Object();
    private static final Map<Integer, Long> PLAYER_START_MS = Collections.synchronizedMap(
            new java.util.LinkedHashMap<Integer, Long>(32, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Integer, Long> eldest) {
                    return size() > 128;
                }
            });
    private static final Map<String, Integer> RESUME_POSITIONS_MS = Collections.synchronizedMap(
            new java.util.LinkedHashMap<String, Integer>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                    return size() > 256;
                }
            });
    private static final Set<String> SEEN_REEL_IDS = Collections.synchronizedSet(new LinkedHashSet<String>());

    private static volatile boolean backgroundHoldSessionActive = false;
    private static volatile float keptReelSpeed = 1.0f;
    private static volatile float storyPlaybackSpeed = 1.0f;
    private static volatile boolean seenReelsLoaded = false;

    private InstagramWaveOPlaybackStoriesHelpers() {
    }

    private static SharedPreferences prefs() {
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return null;
        return ctx.getSharedPreferences("zaxor_instagram_waveo", Context.MODE_PRIVATE);
    }

    // ── 0. Patch-Filled Bytecode Stubs (Zero Reflection) ───────────────────────

    public static String abrFormatLabel(Object format) {
        return null;
    }

    public static Object[] abrTrackFormats(Object evaluator) {
        return null;
    }

    public static String abrCustomTrack(Object evaluator) {
        return null;
    }

    public static void abrSetCustomQuality(Object evaluator, String label) {
    }

    public static Long mediaTakenAt(Object media) {
        return null;
    }

    public static Integer mediaPlayCount(Object media) {
        return null;
    }

    public static Integer mediaIgPlayCount(Object media) {
        return null;
    }

    public static Integer mediaLikeCount(Object media) {
        return null;
    }

    public static Integer mediaCommentCount(Object media) {
        return null;
    }

    public static Double mediaVideoDuration(Object media) {
        return null;
    }

    public static String mediaAccessibilityCaption(Object media) {
        return null;
    }

    // ── 1. Unified Player Lifecycle (Background Play, Resume Long Videos, Screen Sleep) ──

    public static void onPlayerStarted(Object player) {
        if (player == null) return;
        int id = System.identityHashCode(player);
        PLAYER_START_MS.put(id, System.currentTimeMillis());
        int savedPosMs = InstagramWaveTSupersetHelpers.getResumeReelPositionMs("player_" + id);
        if (savedPosMs > 0) {
            RESUME_POSITIONS_MS.put("player_" + id, savedPosMs);
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.KEEP_SCREEN_ON_VIDEO)) {
            setCurrentWindowKeepScreenOn(true);
        }
    }

    /** Bytecode-rewritten by ensureWaveOPlayerHooks() to invoke IgVideoPlayerImpl.playInternal(player, "user_replay", true, false). */
    public static void replayPlayer(Object player) {
        if (player != null) {
            onPlayerStarted(player);
        }
    }

    public static boolean onPlayerPause(Object player, String reason) {
        if (isWaveOActive("reel_screen_sleep_on_pause")) {
            setCurrentWindowKeepScreenOn(false);
        }
        if ((isWaveOActive("resume_long_videos") || isWaveOActive("resume_reels_after_scrolling")) && player != null) {
            recordPlayerElapsedPosition(player);
        }
        if (isWaveOActive("background_play_and_pip")
                && backgroundHoldSessionActive
                && "fragment_paused".equals(reason)) {
            return true; // Hold audio playback in background
        }
        return false;
    }

    public static boolean onPlayerStop(Object player, String reason) {
        if (isWaveOActive("reel_screen_sleep_on_pause")) {
            setCurrentWindowKeepScreenOn(false);
        }
        if ((isWaveOActive("resume_long_videos") || isWaveOActive("resume_reels_after_scrolling")) && player != null) {
            recordPlayerElapsedPosition(player);
        }
        if (isWaveOActive("background_play_and_pip")
                && backgroundHoldSessionActive
                && "fragment_paused".equals(reason)) {
            return true;
        }
        return false;
    }

    public static void onVideoPlaybackStarted(Object player) {
        if (player == null) return;
        PLAYER_START_MS.put(System.identityHashCode(player), System.currentTimeMillis());
        backgroundHoldSessionActive = false;
    }

    public static void onVideoPlaybackEnded(Object player) {
        if (player != null) {
            PLAYER_START_MS.remove(System.identityHashCode(player));
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.STOP_VIDEO_LOOPING)
                && isWaveOActive("video_ended_replay_button")) {
            InstagramWaveOSystemInnovationsHelpers.showVideoEndedReplayChip(
                    InstagramRuntime.getCurrentResumedActivity(), player);
        }
    }

    public static void onActivityUserLeaveHint(Activity activity) {
        if (!isWaveOActive("background_play_and_pip")) return;
        if (!PLAYER_START_MS.isEmpty()) {
            backgroundHoldSessionActive = true;
        }
    }

    private static void recordPlayerElapsedPosition(Object player) {
        int id = System.identityHashCode(player);
        Long started = PLAYER_START_MS.get(id);
        if (started == null) return;
        long elapsed = System.currentTimeMillis() - started;
        if (elapsed >= 1_000L && elapsed < 7_200_000L) {
            InstagramWaveTSupersetHelpers.onReelScrollOut("player_" + id, (int) elapsed, 0);
            if (elapsed > 15_000L) {
                RESUME_POSITIONS_MS.put("player_" + id, (int) elapsed);
            }
        }
    }

    private static void setCurrentWindowKeepScreenOn(final boolean keepOn) {
        final Activity act = InstagramRuntime.getCurrentResumedActivity();
        if (act == null || act.isFinishing() || act.isDestroyed()) return;
        MAIN_HANDLER.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (act.getWindow() == null) return;
                    if (keepOn) {
                        act.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    } else {
                        act.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }
                } catch (Throwable ignored) {
                }
            }
        });
    }

    // ── 2. Picture-in-Picture MobileConfig Flags ───────────────────────────────

    public static boolean reelsPipAllowedFlag(int stock) {
        if (isWaveOActive("background_play_and_pip")) return true;
        return stock != 0;
    }

    public static boolean reelsPipSkipFlag(int stock) {
        if (isWaveOActive("background_play_and_pip")) return true;
        return stock != 0;
    }

    // ── 3. Default ExoPlayer ABR Quality, Data Saver & Thermal Cap ─────────────

    public static boolean isMeteredDataSaverActive() {
        if (!isWaveOActive("media_data_saver")) return false;
        SharedPreferences p = prefs();
        if (p != null && p.getBoolean(PREF_DATA_SAVER_ALWAYS, false)) return true;
        Context ctx = InstagramRuntime.getAppContext();
        if (ctx == null) return false;
        try {
            ConnectivityManager cm = (ConnectivityManager) ctx.getSystemService(Context.CONNECTIVITY_SERVICE);
            return cm != null && cm.isActiveNetworkMetered();
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void onAbrFirstChoice(Object evaluator) {
        if (evaluator == null) return;
        boolean qualityActive = isWaveOActive("default_playback_quality");
        boolean dataSaver = isMeteredDataSaverActive();
        boolean audioOnly = InstagramWaveTInnovationsHelpers.shouldUseAudioOnlyBandwidthMode();
        boolean thermalCapped = InstagramWaveOSystemInnovationsHelpers.isThermalOrBatteryConstrained();
        if (!qualityActive && !dataSaver && !audioOnly && !thermalCapped) return;

        try {
            Object[] tracks = abrTrackFormats(evaluator);
            if (tracks == null || tracks.length == 0) return;

            int desiredMode;
            if (audioOnly) {
                // Step video track down to minimal preview floor (~180 kbps cap) for Audio-Only Focus mode
                int capBps = InstagramWaveTInnovationsHelpers.selectAudioOnlyVideoCapBitrate(2_000_000);
                desiredMode = capBps <= 200_000 ? 5 : 4;
            } else if (dataSaver) {
                desiredMode = 5; // Lowest
            } else if (thermalCapped) {
                desiredMode = 3; // 720p cap for battery/thermals
            } else {
                SharedPreferences p = prefs();
                desiredMode = p != null ? p.getInt(PREF_ABR_QUALITY, 1) : 1; // Default Highest when active
            }
            if (desiredMode == 0) return;

            String pickedLabel = pickQualityLabel(tracks, desiredMode);
            if (pickedLabel != null && !pickedLabel.isEmpty()) {
                abrSetCustomQuality(evaluator, pickedLabel);
            }
        } catch (Throwable ignored) {
        }
    }

    private static String pickQualityLabel(Object[] tracks, int mode) {
        String bestLabel = null;
        int bestHeight = mode == 5 ? Integer.MAX_VALUE : -1;
        int cap = mode == 2 ? 1080 : (mode == 3 ? 720 : (mode == 4 ? 480 : Integer.MAX_VALUE));
        for (Object track : tracks) {
            if (track == null) continue;
            String label = abrFormatLabel(track);
            if (label == null || label.isEmpty()) continue;
            int h = parseHeightFromLabel(label);
            if (mode == 5) {
                if (h > 0 && h < bestHeight) {
                    bestHeight = h;
                    bestLabel = label;
                }
            } else if (mode == 1) {
                if (h > bestHeight) {
                    bestHeight = h;
                    bestLabel = label;
                }
            } else {
                if (h > 0 && h <= cap && h > bestHeight) {
                    bestHeight = h;
                    bestLabel = label;
                }
            }
        }
        return bestLabel;
    }

    private static int parseHeightFromLabel(String label) {
        int val = 0;
        boolean inDigits = false;
        for (int i = 0; i < label.length(); i++) {
            char c = label.charAt(i);
            if (c >= '0' && c <= '9') {
                val = val * 10 + (c - '0');
                inDigits = true;
            } else if (inDigits) {
                if (val >= 144 && val <= 4320) return val;
                val = 0;
                inDigits = false;
            }
        }
        return (val >= 144 && val <= 4320) ? val : 0;
    }

    // ── 4. Full-Resolution Photo Loader & Data Saver Candidate Picker ──────────

    public static Object selectPhotoCandidate(Object media, Object stockPicked) {
        boolean dataSaver = isMeteredDataSaverActive();
        boolean fullRes = isWaveOActive("full_res_photo_loader");
        if (!dataSaver && !fullRes) return stockPicked;
        if (media == null) return stockPicked;
        try {
            Object info = InstagramMediaAndCreationHelpers.mediaImageInfo(media);
            if (info == null) return stockPicked;
            List<?> candidates = InstagramMediaAndCreationHelpers.imageCandidates(info);
            if (candidates == null || candidates.isEmpty()) return stockPicked;
            Object best = stockPicked;
            int bestWidth = dataSaver ? Integer.MAX_VALUE : -1;
            for (Object c : candidates) {
                if (c == null) continue;
                int w = InstagramMediaAndCreationHelpers.imageUrlWidth(c);
                if (w <= 0) continue;
                if (dataSaver) {
                    if (w < bestWidth) {
                        bestWidth = w;
                        best = c;
                    }
                } else if (w > bestWidth) {
                    bestWidth = w;
                    best = c;
                }
            }
            if (best != null && isWaveOActive("media_metadata_inspector")) {
                int bw = InstagramMediaAndCreationHelpers.imageUrlWidth(best);
                String u = InstagramMediaAndCreationHelpers.imageUrlString(best);
                String host = "cdn";
                if (u != null) {
                    try {
                        String h = new java.net.URI(u).getHost();
                        if (h != null) host = h;
                    } catch (Throwable ignored) { }
                }
                if (bw > 0) {
                    InstagramWaveTInnovationsHelpers.captureMediaTechSpecs("photo", bw, bw, "jpeg/webp", 0L, host);
                }
            }
            return best != null ? best : stockPicked;
        } catch (Throwable ignored) {
            return stockPicked;
        }
    }

    // ── 5. Upload Full Quality Video & HDR Photo/Video Uploads ─────────────────

    public static boolean uploadHighQualityStoryFlag(Object shareType) {
        return isWaveOActive("upload_full_quality_video");
    }

    public static int uploadVideoBitrate(Object shareType, int stockBitrate) {
        int res = InstagramWaveTSupersetHelpers.preserveHighFpsClipMetadata(stockBitrate, false);
        if (!isWaveOActive("upload_full_quality_video")) return res;
        SharedPreferences p = prefs();
        int mbps = p != null ? p.getInt(PREF_UPLOAD_BITRATE_MBPS, 20) : 20;
        int desired = Math.max(9, Math.min(50, mbps)) * 1_000_000;
        return Math.max(res, desired);
    }

    public static int uploadVideoResolution(Object shareType, int stockDim) {
        if (!isWaveOActive("upload_full_quality_video")) return stockDim;
        SharedPreferences p = prefs();
        int maxRes = p != null ? p.getInt(PREF_UPLOAD_MAX_RES, 1080) : 1080;
        return Math.max(stockDim, Math.min(2160, Math.max(1080, maxRes)));
    }

    public static int uploadVideoFrameRate(Object shareType, int stockFps) {
        int res = InstagramWaveTSupersetHelpers.preserveHighFpsClipMetadata(stockFps, true);
        if (!isWaveOActive("upload_full_quality_video")) return res;
        SharedPreferences p = prefs();
        int maxFps = p != null ? p.getInt(PREF_UPLOAD_MAX_FPS, 60) : 60;
        return Math.max(res, Math.min(120, Math.max(30, maxFps)));
    }

    public static int uploadPhotoQuality(int stockQuality) {
        if (!isWaveOActive("upload_full_quality_video")) return stockQuality;
        return Math.max(stockQuality, 98);
    }

    public static int uploadPhotoTier(int tierPx, int stockEnabled) {
        if (!isWaveOActive("upload_full_quality_video")) return stockEnabled;
        return tierPx <= 4096 ? 1 : stockEnabled;
    }

    public static int keepUltraHdrPhoto(int stockValue) {
        if (isWaveOActive("keep_hdr_uploads") && Build.VERSION.SDK_INT >= 34) {
            return 1;
        }
        return stockValue;
    }

    public static int keepHdrVideoHlg(int stockWanted) {
        if (isWaveOActive("keep_hdr_uploads") && Build.VERSION.SDK_INT >= 33) {
            return stockWanted != 0 ? 1 : 0;
        }
        return 0;
    }

    // ── 6. Reels Wave O Hooks ──────────────────────────────────────────────────

    public static boolean cleanUpReelsPinchClearModeFlag(int stock) {
        if (isWaveOActive("clean_up_reels")) return true;
        return stock != 0;
    }

    public static boolean hideReelFollowButtonFlag(int stock) {
        if (isWaveOActive("clean_up_reels") || InstagramWaveVHelpers.shouldHideReelsFollowButton()) return false;
        return stock != 0;
    }

    public static boolean shouldHideReelComponent(String marker) {
        return isWaveOActive("clean_up_reels");
    }

    public static boolean reelSeekBarFlag(int stock) {
        if (isWaveOActive("reel_seek_bar_always")) return true;
        return stock != 0;
    }

    public static long reelSeekBarMinDuration(long stockMs) {
        if (isWaveOActive("reel_seek_bar_always")) return 0L;
        return stockMs;
    }

    public static boolean doubleTapSkipReelsFlag(int stock) {
        if (isWaveOActive("double_tap_skip_reels")) return true;
        return stock != 0;
    }

    public static double doubleTapSkipSeconds(double stockSec) {
        if (!isWaveOActive("double_tap_skip_reels")) return stockSec;
        SharedPreferences p = prefs();
        int sec = p != null ? p.getInt(PREF_SKIP_SECONDS, 10) : 10;
        return (double) Math.max(3, Math.min(30, sec));
    }

    public static float doubleTapSkipSecondsFloat(float stockSec) {
        return (float) doubleTapSkipSeconds((double) stockSec);
    }

    public static double doubleTapSkipEdge(double stockFraction) {
        if (!isWaveOActive("double_tap_skip_reels")) return stockFraction;
        SharedPreferences p = prefs();
        int pct = p != null ? p.getInt(PREF_SKIP_EDGE, 30) : 30;
        return Math.max(15, Math.min(45, pct)) / 100.0;
    }

    public static float doubleTapSkipEdgeFloat(float stockFraction) {
        return (float) doubleTapSkipEdge((double) stockFraction);
    }

    public static int reelTapBehaviorOverride() {
        if (!isWaveOActive("reel_tap_and_volume")) return 0;
        SharedPreferences p = prefs();
        return p != null ? p.getInt(PREF_REEL_TAP_MODE, 1) : 1; // 1=pause, 2=mute, 3=ignore
    }

    public static void onReelSpeedSet(float speed) {
        if (isWaveOActive("keep_reel_speed") && speed > 1.01f) {
            keptReelSpeed = speed;
        }
    }

    public static float filterReelSpeedReset(float stockResetSpeed) {
        if (isWaveOActive("keep_reel_speed") && keptReelSpeed > 1.01f) {
            return keptReelSpeed;
        }
        return stockResetSpeed;
    }

    public static boolean keepReelsAutoScrollFlag(int stock) {
        if (isWaveOActive("keep_reels_auto_scroll")) return true;
        return stock != 0;
    }

    public static long keepReelsAutoScrollLeadMs(long stockMs) {
        if (isWaveOActive("keep_reels_auto_scroll")) return 300L;
        return stockMs;
    }

    public static boolean shouldControlReelAboveComments() {
        return isWaveOActive("control_reel_above_comments");
    }

    public static String formatReelExactTime(Object media) {
        if (!isWaveOActive("show_reel_exact_time") || media == null) return null;
        Long takenAt = mediaTakenAt(media);
        if (takenAt == null || takenAt <= 0L) return null;
        return InstagramWaveOFeedCommentsHelpers.formatEpochSeconds(takenAt);
    }

    public static boolean openReelLinksDirectFlag(int stock) {
        if (isWaveOActive("open_reel_links_directly")) return false;
        return stock != 0;
    }

    public static boolean keepTabBarOnReelNavFlag(int stock) {
        if (isWaveOActive("keep_tab_bar_on_reel_nav")) return true;
        return stock != 0;
    }

    public static boolean shouldAllowScreenSleepOnPause() {
        return isWaveOActive("reel_screen_sleep_on_pause");
    }

    // ── 7. Reels Content Filters (Keywords, Metrics, Live, Suggestions, Seen) ──

    public static boolean shouldKeepReelItemWaveO(Object reelsItem, Object media, String moduleName) {
        if (reelsItem == null && media == null) return true;
        // 1. Hide Live streams in Reels
        if (isWaveOActive("hide_live_reels")) {
            if (reelsItem != null) {
                String cls = reelsItem.getClass().getName().toLowerCase(Locale.ROOT);
                String str = reelsItem.toString().toLowerCase(Locale.ROOT);
                if (cls.contains("broadcast") || str.contains("live_preview_")) {
                    return false;
                }
            }
        }
        // 2. Hide Reels Suggestions / Catch-Up / Threads promo cards
        if (isWaveOActive("hide_reels_suggestions") && reelsItem != null) {
            String str = reelsItem.toString().toUpperCase(Locale.ROOT);
            if (str.contains("SUGGESTED_USERS") || str.contains("FRIEND_SU_IN_REELS")
                    || str.contains("CREATORS_YOU_MAY_FOLLOW") || str.contains("STORIES_IN_REELS")
                    || str.contains("NETEGO_SUGGESTED")) {
                return false;
            }
        }
        // 3. Keyword / Caption Blocklist & Wave T Comment/Caption Keyword Mute + Topic Controls
        if (media != null) {
            String alt = mediaAccessibilityCaption(media);
            String author = InstagramMediaAndCreationHelpers.extractAuthorHandle(media);
            if (isWaveOActive("filter_by_caption_words") && alt != null && matchesCaptionBlocklist(alt)) {
                return false;
            }
            if (alt != null && InstagramWaveTInnovationsHelpers.shouldMuteTextByRules(alt)) {
                return false;
            }
            if (InstagramWaveTSupersetHelpers.isMutedReelTopicOrAuthor(author, alt)) {
                return false;
            }
            if (isWaveOActive("find_reel_origin")) {
                String originKey = extractStableMediaKey(media);
                if (originKey != null) {
                    InstagramWaveTSupersetHelpers.rememberOriginReel(author, originKey);
                }
            }
            if (isWaveOActive("media_metadata_inspector")) {
                Double durSec = mediaVideoDuration(media);
                long durMs = durSec != null && durSec > 0.0 ? Math.round(durSec * 1000.0) : 0L;
                InstagramWaveTInnovationsHelpers.captureMediaTechSpecs(
                        extractStableMediaKey(media), 1080, 1920, "avc/vp9", durMs, "cdninstagram.com");
            }
        }
        // 4. Metric Filters (Min views / Max duration)
        if (isWaveOActive("filter_reels_by_metrics") && media != null) {
            SharedPreferences p = prefs();
            int minViews = p != null ? p.getInt(PREF_MIN_REEL_VIEWS, 0) : 0;
            int maxDur = p != null ? p.getInt(PREF_MAX_REEL_DURATION, 0) : 0;
            if (minViews > 0) {
                Integer plays = mediaIgPlayCount(media);
                if (plays == null) plays = mediaPlayCount(media);
                if (plays != null && plays >= 0 && plays < minViews) {
                    return false;
                }
            }
            if (maxDur > 0) {
                Double dur = mediaVideoDuration(media);
                if (dur != null && dur > maxDur) {
                    return false;
                }
            }
        }
        // 5. Hide Already-Seen Reels (in Reels discovery tab only; stable metadata key, never identityHashCode)
        if (isWaveOActive("hide_seen_reels") && media != null) {
            String mod = moduleName != null ? moduleName.toLowerCase(Locale.ROOT) : "";
            if (mod.isEmpty() || mod.contains("clips_viewer_clips_tab")) {
                String id = extractStableMediaKey(media);
                if (id != null) {
                    if (isReelAlreadySeen(id)) {
                        return false;
                    }
                    recordReelSeen(id);
                }
            }
        }
        return true;
    }

    private static String extractStableMediaKey(Object media) {
        if (media == null) return null;
        Long takenAt = mediaTakenAt(media);
        Integer plays = mediaIgPlayCount(media);
        if (plays == null) plays = mediaPlayCount(media);
        Double dur = mediaVideoDuration(media);
        if (takenAt != null && takenAt > 0L) {
            return "m:" + takenAt + ":" + (dur != null ? Math.round(dur * 10.0) : 0L);
        }
        try {
            String s = media.toString();
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:media_id|pk|id)[=:\"]+(\\d{12,24})").matcher(s);
            if (m.find()) return "pk:" + m.group(1);
        } catch (Throwable ignored) { }
        return null;
    }

    public static boolean matchesCaptionBlocklist(String text) {
        if (text == null || text.isEmpty()) return false;
        SharedPreferences p = prefs();
        String raw = p != null ? p.getString(PREF_CAPTION_BLOCKLIST, "") : "";
        if (raw == null || raw.trim().isEmpty()) return false;
        String lower = text.toLowerCase(Locale.ROOT);
        for (String tok : raw.split("[,;\\n]")) {
            String kw = tok.trim().toLowerCase(Locale.ROOT);
            if (!kw.isEmpty() && lower.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    private static void ensureSeenReelsLoaded() {
        synchronized (SEEN_REEL_IDS) {
            if (seenReelsLoaded) return;
            seenReelsLoaded = true;
            SharedPreferences p = prefs();
            if (p != null) {
                Set<String> stored = p.getStringSet(PREF_SEEN_REELS, null);
                if (stored != null) {
                    SEEN_REEL_IDS.addAll(stored);
                }
            }
        }
    }

    public static void recordReelSeen(String mediaId) {
        if (!isWaveOActive("hide_seen_reels")) return;
        if (mediaId == null || mediaId.isEmpty()) return;
        ensureSeenReelsLoaded();
        Set<String> snapshot;
        synchronized (SEEN_REEL_IDS) {
            SEEN_REEL_IDS.add(mediaId);
            while (SEEN_REEL_IDS.size() > 600) {
                Iterator<String> it = SEEN_REEL_IDS.iterator();
                if (it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            snapshot = new LinkedHashSet<>(SEEN_REEL_IDS);
        }
        SharedPreferences p = prefs();
        if (p != null) {
            p.edit().putStringSet(PREF_SEEN_REELS, snapshot).apply();
        }
    }

    public static boolean isReelAlreadySeen(String mediaId) {
        if (mediaId == null || mediaId.isEmpty()) return false;
        ensureSeenReelsLoaded();
        synchronized (SEEN_REEL_IDS) {
            return SEEN_REEL_IDS.contains(mediaId);
        }
    }

    // ── 8. Stories Wave O Hooks ────────────────────────────────────────────────

    public static boolean storySeekBarEnabled() {
        return isWaveOActive("story_seek_bar");
    }

    public static float getStoryPlaybackSpeed() {
        if (!isWaveOActive("story_playback_speed")) return 1.0f;
        return storyPlaybackSpeed;
    }

    public static float cycleStoryPlaybackSpeed() {
        if (storyPlaybackSpeed < 1.25f) {
            storyPlaybackSpeed = 1.5f;
        } else if (storyPlaybackSpeed < 1.75f) {
            storyPlaybackSpeed = 2.0f;
        } else {
            storyPlaybackSpeed = 1.0f;
        }
        return storyPlaybackSpeed;
    }

    public static List<Object> reorderStoriesByPriority(List<Object> trayItems) {
        if (!isWaveOActive("stories_priority")
                || trayItems == null || trayItems.size() <= 1) {
            return trayItems;
        }
        SharedPreferences p = prefs();
        String raw = p != null ? p.getString(PREF_STORY_PRIORITY, "") : "";
        if (raw == null || raw.trim().isEmpty()) return trayItems;
        List<String> priorityUsers = new ArrayList<>();
        for (String s : raw.split("[,;\\n]")) {
            String u = s.trim().toLowerCase(Locale.ROOT);
            if (u.startsWith("@")) u = u.substring(1);
            if (!u.isEmpty()) priorityUsers.add(u);
        }
        if (priorityUsers.isEmpty()) return trayItems;

        List<Object> prioritized = new ArrayList<>();
        List<Object> rest = new ArrayList<>();
        for (Object item : trayItems) {
            if (item == null) continue;
            String dump = item.toString().toLowerCase(Locale.ROOT);
            boolean matched = false;
            for (String pu : priorityUsers) {
                if (dump.contains(pu)) {
                    matched = true;
                    break;
                }
            }
            if (matched) prioritized.add(item);
            else rest.add(item);
        }
        if (prioritized.isEmpty()) return trayItems;
        List<Object> merged = new ArrayList<>(trayItems.size());
        merged.addAll(prioritized);
        merged.addAll(rest);
        return merged;
    }

    public static List<Object> filterStoriesByCategory(List<Object> trayItems) {
        if (!isWaveOActive("filter_stories_by_category")
                || trayItems == null || trayItems.isEmpty()) {
            return trayItems;
        }
        List<Object> out = new ArrayList<>(trayItems.size());
        for (Object item : trayItems) {
            if (item == null) continue;
            String s = item.toString().toLowerCase(Locale.ROOT);
            if (s.contains("netego") || s.contains("suggested_story") || s.contains("ads_story")) {
                continue;
            }
            out.add(item);
        }
        return out;
    }

    public static float scaleStoryRingSize(float stockDp) {
        if (!isWaveOActive("customize_story_rings_and_bar")) return stockDp;
        SharedPreferences p = prefs();
        int pct = p != null ? p.getInt(PREF_STORY_RING_SCALE, 85) : 85;
        return stockDp * (Math.max(55, Math.min(130, pct)) / 100f);
    }

    public static int shouldHideRingOutsideTray(View spinner) {
        return 0; // Keep tray rings visible unless user explicitly opts in via ring settings
    }

    public static boolean shouldHideStoryFollowButton() {
        return isWaveOActive("hide_story_follow_and_reply_box");
    }

    public static boolean shouldHideStoryReplyBox() {
        return isWaveOActive("hide_story_follow_and_reply_box");
    }

    public static boolean enableSavedPostsStoryRings(int stock) {
        if (isWaveOActive("saved_posts_story_rings")) return true;
        return stock != 0;
    }

    public static float iosCardWidth(float stockWidth) {
        if (isWaveOActive("ios_shared_post_story_card")) return 0.86f;
        return stockWidth;
    }

    public static float iosCornerRadius(float stockRadius) {
        if (isWaveOActive("ios_shared_post_story_card")) return stockRadius * 1.45f;
        return stockRadius;
    }

    public static void iosNamePaint(Paint paint) {
        if (paint != null && isWaveOActive("ios_shared_post_story_card")) {
            paint.setFakeBoldText(true);
            paint.setAntiAlias(true);
        }
    }

    public static void archiveOwnStoryViewers(String storyId, List<String> viewers) {
        if (!isWaveOActive("archive_own_story_viewers")) return;
        if (storyId == null || viewers == null || viewers.isEmpty()) return;
        SharedPreferences p = prefs();
        if (p == null) return;
        synchronized (PREF_LOCK) {
            Set<String> stored = p.getStringSet(PREF_OWN_VIEWERS, null);
            Set<String> set = stored != null ? new LinkedHashSet<>(stored) : new LinkedHashSet<String>();
            set.add(storyId + ":" + viewers.size() + " viewers");
            p.edit().putStringSet(PREF_OWN_VIEWERS, set).apply();
        }
    }

    public static String getArchivedStoryViewersSummary() {
        SharedPreferences p = prefs();
        if (p == null) return "";
        Set<String> set = p.getStringSet(PREF_OWN_VIEWERS, Collections.<String>emptySet());
        if (set == null || set.isEmpty()) {
            return InstagramI18n.t("Chưa có danh sách người xem Tin của bạn được lưu.", "No archived own-story viewer lists yet.");
        }
        StringBuilder sb = new StringBuilder();
        for (String entry : set) {
            sb.append("• ").append(entry).append('\n');
        }
        return sb.toString();
    }

    public static void applyStoryViewerDecor(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        boolean thickerBar = isWaveOActive("customize_story_rings_and_bar");
        boolean hideReply = isWaveOActive("hide_story_follow_and_reply_box");
        if (!thickerBar && !hideReply) return;
        final View decor = activity.getWindow() != null ? activity.getWindow().getDecorView() : null;
        if (!(decor instanceof ViewGroup)) return;
        decor.post(new Runnable() {
            @Override
            public void run() {
                if (activity.isFinishing() || activity.isDestroyed()) return;
                try {
                    walkStoryDecor(activity, (ViewGroup) decor, thickerBar, hideReply);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static void walkStoryDecor(Context ctx, ViewGroup root, boolean thickerBar, boolean hideReply) {
        int count = root.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = root.getChildAt(i);
            if (child == null) continue;
            int id = child.getId();
            if (id != View.NO_ID && id > 0) {
                try {
                    String name = ctx.getResources().getResourceEntryName(id);
                    if (name != null) {
                        String lower = name.toLowerCase(Locale.ROOT);
                        if (thickerBar && lower.contains("reel_viewer_progress_bar")) {
                            SharedPreferences p = prefs();
                            int scale = p != null ? p.getInt(PREF_STORY_BAR_SCALE, 2) : 2;
                            child.setScaleY(Math.max(1f, Math.min(3f, (float) scale)));
                        }
                        if (hideReply && (lower.contains("reel_viewer_message_composer")
                                || lower.contains("reel_header_unconnected_follow_button"))) {
                            child.setVisibility(View.GONE);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (child instanceof ViewGroup) {
                walkStoryDecor(ctx, (ViewGroup) child, thickerBar, hideReply);
            }
        }
    }

    private static boolean isWaveOActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }
}
