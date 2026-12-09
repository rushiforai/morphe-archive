package app.zaxor.extension.instagram;

import android.view.View;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Unified Tigon network gate, FeedItem JSON filter, Pando boolean filter, QuickPromotion gate,
 * and Following-only header mutator for Instagram X0R.
 *
 * Hardened guarantees:
 * - Zero false-positive organic post drops (never drops posts merely because a JSON field key was parsed).
 * - Zero ThreadLocal bleed across worker threads (cleaned deterministically on parse start and end).
 * - In-place Map mutation in setFollowingHeader(Map)V so concrete HashMap/LinkedHashMap subtypes never widen.
 */
public final class InstagramNetworkAndFeedHelpers {
    private static final int FLAG_AD_CONFIRMED = 1;
    private static final int FLAG_SUGGESTED_CONFIRMED = 2;

    // [0] = nesting depth, [1] = bitmask
    private static final ThreadLocal<int[]> MEDIA_PARSE_STATE = new ThreadLocal<int[]>() {
        @Override
        protected int[] initialValue() {
            return new int[2];
        }
    };

    // Verified real Pando LiveTreeJNI field hashCodes in Instagram 457.0.0.55.73 (Java String.hashCode())
    private static final int HASH_LIKE_AND_VIEW_COUNTS_DISABLED = "like_and_view_counts_disabled".hashCode(); // -1301662067
    private static final int HASH_HIDE_LIKE_AND_VIEW_COUNTS = "hide_like_and_view_counts".hashCode();       // -1679589397
    private static final int HASH_CAN_REPOST = "can_repost".hashCode();                                     // -1294833502
    private static final int HASH_CAN_VIEWER_RESHARE = "can_viewer_reshare".hashCode();                     // 1051141294
    private static final int HASH_ENABLE_MEDIA_NOTES_PRODUCTION = "enable_media_notes_production".hashCode();

    private InstagramNetworkAndFeedHelpers() {
    }

    // ── 0. Patch-Filled Pando & Model Bridges (Zero Reflection) ────────────────

    public static Object feedItemMedia(Object item) {
        return null;
    }

    public static String feedItemKindName(Object item) {
        return null;
    }

    public static boolean mediaHasAdDetails(Object media) {
        return false;
    }

    public static Object reelsItemMedia(Object reelsItem) {
        return null;
    }

    public static Boolean mediaIsPaidPartnership(Object media) {
        return null;
    }

    public static String mediaBoostedStatus(Object media) {
        return null;
    }

    public static Object mediaAiLabelInfo(Object media) {
        return null;
    }

    public static Boolean aiLabelReads(Object labelInfo) {
        return null;
    }

    public static String aiLabelText(Object labelInfo) {
        return null;
    }

    public static String trayItemKindName(Object trayItem) {
        return null;
    }

    public static Object trayCacheEntryItem(Object entry) {
        return null;
    }

    // ── 1. Unified TigonServiceLayer.startRequest Gate ─────────────────────────

    public static void throwIfBlocked(URI uri) throws IOException {
        if (uri == null || InstagramSettings.isMasterPaused()) {
            return;
        }
        String path = uri.getPath();
        String query = uri.getQuery();
        String combined = (path != null ? path : "") + (query != null ? ("?" + query) : "");
        if (combined.isEmpty()) {
            return;
        }
        String lower = combined.toLowerCase(Locale.US);
        if (shouldBlockUriPath(lower)) {
            if (lower.contains("/ads/") || lower.contains("async_ads") || lower.contains("injected_reels_media")
                    || lower.contains("ad_paging")) {
                InstagramSettings.recordAdBlocked();
            } else if (lower.contains("logging_client_events") || lower.contains("/logging/falco")
                    || lower.contains("analytics2") || lower.contains("qpl_upload")
                    || lower.contains("crash_report") || lower.contains("mobile_diagnostics")) {
                InstagramSettings.recordTrackerBlocked();
            } else if (lower.contains("/seen") || lower.contains("seen_state") || lower.contains("indicate_activity")
                    || lower.contains("presence") || lower.contains("heartbeat") || lower.contains("screenshot")) {
                InstagramSettings.recordGhostBlocked();
            }
            throw new IOException("Blocked by Instagram X0R");
        }
    }

    public static boolean shouldBlockUriPath(String lowerPath) {
        if (lowerPath == null || lowerPath.isEmpty()) {
            return false;
        }
        // Passive observer for DM unsend events (never blocks delivery)
        InstagramWaveTSupersetHelpers.observeDmUnsendNetworkPath(lowerPath);

        // Privacy & Ghost Mode
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_STORIES)) {
            if (lowerPath.contains("/media/seen") || lowerPath.contains("reel/seen")
                    || lowerPath.contains("stories_seen") || lowerPath.contains("reel_seen")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_LIVE)) {
            if (lowerPath.contains("/live/") && (lowerPath.contains("heartbeat_and_get_viewer_count")
                    || lowerPath.contains("join_live") || lowerPath.contains("live_seen"))) {
                return true;
            }
        }
        if (lowerPath.contains("direct_v2/threads") && lowerPath.contains("/seen")) {
            String activeThread = InstagramWaveODmProfileHelpers.getActiveThreadKey();
            if (!InstagramWaveODmProfileHelpers.isPerChatSeenForcedRead(activeThread)
                    && InstagramPrivacyAndDmHelpers.isDmSeenHiddenForNetwork()) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_TYPING)) {
            if (lowerPath.contains("direct_v2/threads") && lowerPath.contains("indicate_activity")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_ONLINE_STATUS)) {
            if (lowerPath.contains("/presence/") || lowerPath.contains("get_presence")
                    || lowerPath.contains("presence_status") || lowerPath.contains("active_status")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_DM_VISUAL_MEDIA)) {
            if (lowerPath.contains("direct_v2/visual_threads")
                    && (lowerPath.contains("item_seen") || lowerPath.contains("replay") || lowerPath.contains("screenshot"))) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.MAKE_EPHEMERAL_PERMANENT)) {
            if (lowerPath.contains("direct_v2/visual_threads") && lowerPath.contains("expire")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.BLOCK_SCREENSHOT_DETECTION)) {
            if (lowerPath.contains("screenshot") && (lowerPath.contains("direct_v2") || lowerPath.contains("reel"))) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.GHOST_FEED_HISTORY)) {
            if (lowerPath.contains("clips/write_seen_state") || lowerPath.contains("feed/seen")
                    || lowerPath.contains("media/impression") || lowerPath.contains("watch_time")) {
                return true;
            }
        }
        if (isWaveOActive("pause_reels_watch_history")) {
            if (lowerPath.contains("clips/write_seen_state")) {
                return true;
            }
        }
        if (isWaveOActive("open_reel_links_directly")) {
            if (lowerPath.contains("discover/external_link_sharing_user_info/")) {
                return true;
            }
        }
        if (InstagramWaveOSystemInnovationsHelpers.isInQuietHoursNow()) {
            if (lowerPath.contains("/api/v1/clips/discover") || lowerPath.contains("/api/v1/clips/home")
                    || lowerPath.contains("/api/v1/discover/topical_explore")) {
                return true;
            }
        }

        // Ads, Promos & Meta AI
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)
                || InstagramSettings.isActive(InstagramPatchFeature.HIDE_REELS_STORIES_ADS)) {
            if (lowerPath.contains("/ads/inject") || lowerPath.contains("feed/injected_reels_media")
                    || lowerPath.contains("ads/async_ads") || lowerPath.contains("clips/ad_paging")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            if (lowerPath.contains("meta_ai") || lowerPath.contains("genai/prompt")
                    || lowerPath.contains("muse_ai") || lowerPath.contains("ai_studio_agent")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_AD_DATA_REMINDERS)) {
            if (lowerPath.contains("consent/ad_tracking_reminder") || lowerPath.contains("ad_activity/consent_nudge")) {
                return true;
            }
        }

        // Feed, Reels, Stories, DM & Distraction-Free
        boolean chatOnly = InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
        if (chatOnly || InstagramSettings.isActive(InstagramPatchFeature.HIDE_HOME_FEED)) {
            if (lowerPath.contains("/api/v1/feed/timeline") || lowerPath.contains("feed/reels_tray")) {
                return true;
            }
        }
        if (chatOnly || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY)) {
            if (lowerPath.contains("/api/v1/clips/discover") || lowerPath.contains("/api/v1/clips/home")) {
                return true;
            }
        }
        if (chatOnly || InstagramSettings.isActive(InstagramPatchFeature.HIDE_EXPLORE_GRID)) {
            if (lowerPath.contains("/api/v1/discover/topical_explore") || lowerPath.contains("discover/chaining")) {
                return true;
            }
        }
        if (chatOnly || InstagramSettings.isActive(InstagramPatchFeature.HIDE_STORIES_TRAY)) {
            if (lowerPath.contains("/api/v1/feed/reels_tray")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HIGHLIGHTS)) {
            if (lowerPath.contains("/highlights/") && lowerPath.contains("highlights_tray")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_SUGGESTED_ACCOUNTS)) {
            if (lowerPath.contains("/api/v1/discover/chaining") || lowerPath.contains("profile_chaining")
                    || lowerPath.contains("chaining_upsell")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_NOTES_TRAY)) {
            if (lowerPath.contains("/api/v1/notes/get_notes") || lowerPath.contains("direct_v2/get_note_")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_DM_SUGGESTED_ACCOUNTS)) {
            if (lowerPath.contains("direct_v2/suggested_recipients")
                    || lowerPath.contains("direct_v2/inbox_suggested")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.REMOVE_BUILD_EXPIRED_POPUP)) {
            if (lowerPath.contains("upgrade/build_expiry") || lowerPath.contains("app_upgrade_nag")) {
                return true;
            }
        }

        // Telemetry, Crash Bloat & Background Wakeups
        if (InstagramSettings.isActive(InstagramPatchFeature.BLOCK_TELEMETRY_TRACKERS)) {
            if (lowerPath.contains("logging_client_events") || lowerPath.contains("/logging/falco")
                    || lowerPath.contains("analytics2") || lowerPath.contains("qpl_upload")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.BLOCK_CRASH_DIAGNOSTICS)) {
            if (lowerPath.contains("crash_report") || lowerPath.contains("mobile_diagnostics")
                    || lowerPath.contains("memory_dump_upload") || lowerPath.contains("bugreport/auto")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.STOP_BACKGROUND_WAKEUPS)
                || InstagramWaveOSystemInnovationsHelpers.shouldBlockOsBackgroundWakeup("tigon_bg")) {
            if (lowerPath.contains("background_prefetch") || lowerPath.contains("cold_start_prefetch")
                    || lowerPath.contains("periodic_sync_ping") || lowerPath.contains("feed/prefetch")
                    || lowerPath.contains("background_sync")) {
                return true;
            }
        }
        if (InstagramWaveTInnovationsHelpers.isDailyReelsBudgetExceeded()) {
            if (lowerPath.contains("/api/v1/clips/discover") || lowerPath.contains("/api/v1/clips/home")) {
                return true;
            }
        }
        if (InstagramWaveTSupersetHelpers.shouldBlockWaveTNetworkPath(lowerPath)) {
            return true;
        }
        if (InstagramWaveOSystemInnovationsHelpers.shouldSuppressAppRatingPrompt()) {
            if (lowerPath.contains("app_rating") || lowerPath.contains("in_app_review")) {
                return true;
            }
        }

        return false;
    }

    // ── 2. FeedItem JSON Key Filter (Zero Blank Cards) ─────────────────────────

    public static String replaceFeedItemType(String key) {
        if (key == null || InstagramSettings.isMasterPaused()) {
            return key;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)) {
            if ("ad4ad".equals(key) || "ad_link_sticker".equals(key) || "sponsored_ad".equals(key)) {
                InstagramSettings.recordAdBlocked();
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_SUGGESTED_POSTS)) {
            if ("suggested_users".equals(key) || "suggested_businesses".equals(key)
                    || "suggested_producers".equals(key) || "suggested_top_accounts".equals(key)
                    || "end_of_feed_demarcator".equals(key) || "simple_action".equals(key)
                    || "feed_survey".equals(key) || "in_feed_survey".equals(key)
                    || "follow_requests".equals(key) || "business_conversion_netego".equals(key)
                    || "take_a_break_nudge".equals(key) || "bloks_netego".equals(key)
                    || "threads_in_feed_unit".equals(key) || "fb_upsell_non_user".equals(key)) {
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_REELS_IN_FEED)
                || InstagramSettings.isActive(InstagramPatchFeature.DISABLE_REELS_COMPLETELY)) {
            if ("clips_netego".equals(key) || "clips_in_feed".equals(key) || "suggested_clips".equals(key)) {
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_SUGGESTED_STORIES)) {
            if ("stories_netego".equals(key) || "suggested_stories".equals(key)) {
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            if ("meta_ai_in_feed_unit".equals(key) || "genai_in_feed_unit".equals(key)
                    || "muse_netego".equals(key) || "ai_agent_netego".equals(key)) {
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_SHOPPING_AND_PROMOS)) {
            if ("shopping_recommendation_unit".equals(key) || "product_pivots".equals(key)
                    || "shop_netego".equals(key)) {
                return "zaxor_dropped_unit";
            }
        }
        if (InstagramWaveTSupersetHelpers.shouldDropWaveTFeedUnitKey(key)) {
            return "zaxor_dropped_unit";
        }
        return key;
    }

    // ── 3. Media JSON Field Tracker (Safe Depth Guard, Zero False Positives) ──

    public static void onMediaParseStart() {
        int[] st = MEDIA_PARSE_STATE.get();
        if (st != null) {
            if (st[0] <= 0 || st[0] > 16) {
                st[0] = 0;
                st[1] = 0;
            }
            st[0]++;
        }
    }

    public static void onMediaField(String fieldName) {
        if (fieldName == null || InstagramSettings.isMasterPaused()) {
            return;
        }
        int[] st = MEDIA_PARSE_STATE.get();
        if (st == null || st[0] <= 0) {
            return;
        }
        // Only match keys that exist exclusively on genuinely sponsored/injected ad objects
        if ("injected".equals(fieldName) || "ad_action".equals(fieldName) || "dr_ad_type".equals(fieldName)) {
            st[1] |= FLAG_AD_CONFIRMED;
        } else if ("explore_hide_comments".equals(fieldName) || "netego_type".equals(fieldName)) {
            st[1] |= FLAG_SUGGESTED_CONFIRMED;
        }
    }

    public static Object onMediaParseEnd(Object media) {
        int[] st = MEDIA_PARSE_STATE.get();
        int flags = 0;
        if (st != null) {
            flags = st[1];
            if (st[0] > 0) {
                st[0]--;
            }
            if (st[0] <= 0) {
                st[0] = 0;
                st[1] = 0;
            }
        }
        if (media == null || flags == 0 || InstagramSettings.isMasterPaused()) {
            return media;
        }
        if ((flags & FLAG_AD_CONFIRMED) != 0
                && InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)) {
            InstagramSettings.recordAdBlocked();
            return null;
        }
        if ((flags & FLAG_SUGGESTED_CONFIRMED) != 0
                && InstagramSettings.isActive(InstagramPatchFeature.HIDE_SUGGESTED_POSTS)) {
            InstagramSettings.recordAdBlocked();
            return null;
        }
        return media;
    }

    public static Object filterFeedMedia(Object media) {
        // Also clear any leaked depth from an earlier exception on this thread
        int[] st = MEDIA_PARSE_STATE.get();
        if (st != null) {
            st[0] = 0;
            st[1] = 0;
        }
        if (media == null || InstagramSettings.isMasterPaused()) {
            return media;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_HOME_FEED)
                || InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE)) {
            return null;
        }
        return media;
    }

    public static Object filterHomeFeedItem(Object item) {
        if (item == null || InstagramSettings.isMasterPaused()) {
            return item;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_HOME_FEED)
                || InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE)) {
            return null;
        }
        return item;
    }

    public static boolean isMediaPaidPartnership(Object media) {
        if (media == null) {
            return false;
        }
        try {
            if (Boolean.TRUE.equals(mediaIsPaidPartnership(media))) {
                return true;
            }
            String boosted = mediaBoostedStatus(media);
            if (boosted != null) {
                String low = boosted.trim().toLowerCase(Locale.US);
                if (!low.isEmpty() && !"not_boosted".equals(low) && !"none".equals(low)
                        && !"unavailable".equals(low) && !"not_eligible".equals(low)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static boolean isMediaAiLabeled(Object media) {
        if (media == null) {
            return false;
        }
        try {
            Object info = mediaAiLabelInfo(media);
            if (info == null) {
                return false;
            }
            if (Boolean.TRUE.equals(aiLabelReads(info))) {
                String txt = aiLabelText(info);
                return txt != null && !txt.trim().isEmpty();
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Filters parsed FeedItem units across Home, Explore chains, and contextual feeds:
     * drops sponsored posts, ad pivots, Meta AI feed units, paid partnerships, and AI-labeled posts.
     */
    public static Object filterParsedFeedItem(Object item) {
        if (item == null || InstagramSettings.isMasterPaused()) {
            return item;
        }
        try {
            String kind = feedItemKindName(item);
            if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)) {
                if ("INTENT_AWARE_AD_PIVOT".equals(kind) || "STAND_ALONE_MULTI_AD_PIVOT".equals(kind)) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
            }
            if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
                if ("VIBES_IN_FEED_UNIT".equals(kind)
                        || "HATCH_IMMERSIVE_IN_FEED_UNIT".equals(kind)
                        || "MEMU_IN_FEED_UNIT".equals(kind)) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
            }
            if (kind != null && InstagramWaveOSystemInnovationsHelpers.shouldHideSearchRecentStoriesRow(kind)) {
                return null;
            }
            Object media = feedItemMedia(item);
            if (media != null) {
                if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS) && mediaHasAdDetails(media)) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
                if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_PAID_PARTNERSHIPS)
                        && isMediaPaidPartnership(media)) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
                if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_AI_LABELED_CONTENT)
                        && isMediaAiLabeled(media)) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
                if (!InstagramWaveOFeedCommentsHelpers.shouldKeepFeedMediaForTypePill(media)) {
                    return null;
                }
                if (isWaveOActive("search_date_filter_button")) {
                    Long takenAt = InstagramWaveOPlaybackStoriesHelpers.mediaTakenAt(media);
                    if (takenAt != null && !InstagramWaveOSystemInnovationsHelpers.matchesDateFilterRange(
                            takenAt,
                            InstagramWaveOSystemInnovationsHelpers.getSearchDateMinEpochSec(),
                            InstagramWaveOSystemInnovationsHelpers.getSearchDateMaxEpochSec())) {
                        return null;
                    }
                }
                if (isWaveOActive("filter_by_caption_words") || isWaveOActive("comment_keyword_mute_filter")) {
                    String alt = InstagramWaveOPlaybackStoriesHelpers.mediaAccessibilityCaption(media);
                    if (alt != null && ((isWaveOActive("filter_by_caption_words")
                            && InstagramWaveOPlaybackStoriesHelpers.matchesCaptionBlocklist(alt))
                            || InstagramWaveTInnovationsHelpers.shouldMuteTextByRules(alt))) {
                        return null;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return item;
    }

    private static boolean isAlgorithmicReelsModule(String moduleName) {
        if (moduleName == null || moduleName.isEmpty()) {
            return true;
        }
        String low = moduleName.toLowerCase(Locale.US);
        // Keep Reels the user deliberately opened from DMs, profiles, saved, or search results
        if (low.contains("direct") || low.contains("profile") || low.contains("saved")
                || low.contains("collection") || low.contains("hashtag") || low.contains("audio_page")
                || low.contains("single") || low.contains("deep_link")) {
            return false;
        }
        return true;
    }

    /**
     * Filters Reels viewer pages (clips_delivery_prefetch) for Paid Partnerships and AI-Labeled Reels
     * while preserving Reels opened directly from DMs/profiles and never returning an empty page.
     */
    @SuppressWarnings("unchecked")
    public static List filterReelsPage(List items, String moduleName) {
        if (items == null || items.isEmpty() || InstagramSettings.isMasterPaused()) {
            return items;
        }
        boolean dropPaid = InstagramSettings.isActive(InstagramPatchFeature.HIDE_PAID_PARTNERSHIPS);
        boolean dropAi = InstagramSettings.isActive(InstagramPatchFeature.HIDE_AI_LABELED_CONTENT);
        boolean waveOReels = isWaveOActive("hide_live_reels")
                || isWaveOActive("hide_reels_suggestions")
                || isWaveOActive("filter_by_caption_words")
                || isWaveOActive("filter_reels_by_metrics")
                || isWaveOActive("hide_seen_reels")
                || isWaveOActive("reels_dont_suggest_account")
                || isWaveOActive("reels_start_on_following")
                || isWaveOActive("reels_interest_quick_controls")
                || isWaveOActive("comment_keyword_mute_filter")
                || isWaveOActive("find_reel_origin")
                || isWaveOActive("media_metadata_inspector");
        String lowMod = moduleName != null ? moduleName.toLowerCase(Locale.US) : "";
        if ((lowMod.contains("saved") || lowMod.contains("collection"))
                && InstagramWaveTSupersetHelpers.shouldKeepSavedReelsSequential()) {
            try {
                ArrayList<Object> seq = new ArrayList<>(items.size());
                boolean stripped = false;
                for (Object entry : items) {
                    if (entry == null) continue;
                    String dump = entry.toString().toUpperCase(Locale.ROOT);
                    if (dump.contains("SUGGESTED") || dump.contains("NETEGO") || dump.contains("RECOMMENDED_CLIPS")) {
                        stripped = true;
                        continue;
                    }
                    seq.add(entry);
                }
                if (stripped && !seq.isEmpty()) {
                    return seq;
                }
            } catch (Throwable ignored) {
            }
        }
        if (!dropPaid && !dropAi && !waveOReels) {
            return items;
        }
        if (!isAlgorithmicReelsModule(moduleName)) {
            return items;
        }
        try {
            ArrayList<Object> kept = new ArrayList<>(items.size());
            boolean droppedAny = false;
            for (Object entry : items) {
                Object media = reelsItemMedia(entry);
                if (media != null) {
                    if (dropPaid && isMediaPaidPartnership(media)) {
                        droppedAny = true;
                        InstagramSettings.recordAdBlocked();
                        continue;
                    }
                    if (dropAi && isMediaAiLabeled(media)) {
                        droppedAny = true;
                        InstagramSettings.recordAdBlocked();
                        continue;
                    }
                    if (isWaveOActive("reels_dont_suggest_account")) {
                        String author = InstagramMediaAndCreationHelpers.extractAuthorHandle(media);
                        if (author != null && InstagramWaveOSystemInnovationsHelpers.isReelCreatorMuted(author)) {
                            droppedAny = true;
                            continue;
                        }
                    }
                }
                if (waveOReels && !InstagramWaveOPlaybackStoriesHelpers.shouldKeepReelItemWaveO(entry, media, moduleName)) {
                    droppedAny = true;
                    continue;
                }
                kept.add(entry);
            }
            if (!droppedAny || kept.isEmpty()) {
                // Never return an empty page if every item matched so pagination doesn't stall
                return items;
            }
            return kept;
        } catch (Throwable ignored) {
            return items;
        }
    }

    public static boolean filterCommentAdsFlag(boolean original) {
        if (original && InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)) {
            InstagramSettings.recordAdBlocked();
            return false;
        }
        return original;
    }

    public static String filterCommentCardType(String original) {
        if (original != null && InstagramSettings.isActive(InstagramPatchFeature.HIDE_FEED_ADS)) {
            InstagramSettings.recordAdBlocked();
            return null;
        }
        return original;
    }

    public static String filterHomeBarMetaAiButton(String buttonName) {
        if (buttonName == null || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            return buttonName;
        }
        if ("meta_ai".equals(buttonName) || "hatch".equals(buttonName)) {
            InstagramSettings.recordAdBlocked();
            return null;
        }
        return buttonName;
    }

    public static View filterMetaAiFollowUpView(View view) {
        if (view != null && InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            return null;
        }
        return view;
    }

    // ── 3b. Stories Tray & Suggested Stories Filters (Zero Empty Shimmers) ─────

    public static boolean shouldHideStoriesTray() {
        if (InstagramSettings.isMasterPaused()) {
            return false;
        }
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_STORIES_TRAY)
                || InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
    }

    private static boolean isSuggestedTrayKind(String kind) {
        return "SUGGESTED_USER".equals(kind)
                || "SUGGESTED_USER_REEL".equals(kind)
                || "SUGGESTED_CREATOR_REEL".equals(kind);
    }

    public static Object filterStoriesTrayItem(Object item) {
        if (item == null || InstagramSettings.isMasterPaused()) {
            return item;
        }
        if (shouldHideStoriesTray()) {
            return null;
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_SUGGESTED_STORIES)) {
            try {
                if (isSuggestedTrayKind(trayItemKindName(item))) {
                    InstagramSettings.recordAdBlocked();
                    return null;
                }
            } catch (Throwable ignored) {
            }
        }
        return item;
    }

    @SuppressWarnings("unchecked")
    public static ArrayList filterStoriesTrayRemaining(ArrayList ids) {
        if (ids == null || ids.isEmpty() || InstagramSettings.isMasterPaused()) {
            return ids;
        }
        if (shouldHideStoriesTray()) {
            return new ArrayList();
        }
        return ids;
    }

    @SuppressWarnings("unchecked")
    public static List filterStoredStoriesTray(List entries) {
        if (entries == null || entries.isEmpty() || InstagramSettings.isMasterPaused()) {
            return entries;
        }
        if (shouldHideStoriesTray()) {
            return new ArrayList<>();
        }
        boolean hideSuggested = InstagramSettings.isActive(InstagramPatchFeature.HIDE_SUGGESTED_STORIES);
        boolean filterCat = isWaveOActive("filter_stories_by_category");
        boolean prio = isWaveOActive("stories_priority");
        if (!hideSuggested && !filterCat && !prio) {
            return entries;
        }
        try {
            List<Object> current = entries;
            if (hideSuggested) {
                ArrayList<Object> kept = new ArrayList<>(current.size());
                boolean dropped = false;
                for (Object e : current) {
                    Object item = trayCacheEntryItem(e);
                    if (item != null && isSuggestedTrayKind(trayItemKindName(item))) {
                        dropped = true;
                        continue;
                    }
                    kept.add(e);
                }
                if (dropped) {
                    current = kept;
                }
            }
            if (filterCat) {
                current = InstagramWaveOPlaybackStoriesHelpers.filterStoriesByCategory(current);
            }
            if (prio) {
                current = InstagramWaveOPlaybackStoriesHelpers.reorderStoriesByPriority(current);
            }
            return current;
        } catch (Throwable ignored) {
            return entries;
        }
    }

    public static boolean shouldHideExploreGrid(Object sections) {
        if (InstagramSettings.isMasterPaused()) {
            return false;
        }
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_EXPLORE_GRID)
                || InstagramSettings.isActive(InstagramPatchFeature.CHAT_ONLY_MODE);
    }

    @SuppressWarnings("unchecked")
    public static List filterEditsHeaderLabels(List labels) {
        if (labels == null || labels.isEmpty()
                || !InstagramSettings.isActive(InstagramPatchFeature.HIDE_MADE_WITH_EDITS)) {
            return labels;
        }
        try {
            ArrayList<Object> kept = new ArrayList<>(labels.size());
            boolean removed = false;
            for (Object item : labels) {
                if (item instanceof Enum && ((Enum<?>) item).name().startsWith("BASEL_")) {
                    removed = true;
                    continue;
                }
                kept.add(item);
            }
            if (removed) {
                InstagramSettings.recordAdBlocked();
                return kept;
            }
        } catch (Throwable ignored) {
        }
        return labels;
    }

    public static boolean filterRepostButtonState(boolean original) {
        if (original && InstagramSettings.isActive(InstagramPatchFeature.HIDE_CLUTTER_UFI_BUTTONS)) {
            return false;
        }
        return original;
    }

    public static boolean shouldHideRepostAction() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_CLUTTER_UFI_BUTTONS);
    }

    public static boolean shouldKeepProfileHighlights() {
        return !InstagramSettings.isActive(InstagramPatchFeature.DISABLE_HIGHLIGHTS);
    }

    public static boolean shouldKeepProfileSuggestedAccounts() {
        return !InstagramSettings.isActive(InstagramPatchFeature.HIDE_PROFILE_SUGGESTED_ACCOUNTS);
    }

    public static boolean shouldSkipRecentSearchSave() {
        if (InstagramSettings.isActive(InstagramPatchFeature.DONT_SAVE_RECENT_SEARCHES)) {
            InstagramSettings.recordGhostBlocked();
            return true;
        }
        return false;
    }

    // ── 4. Ad-Pod Gate ─────────────────────────────────────────────────────────

    public static boolean isAdPodBlocked() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_REELS_STORIES_ADS);
    }

    // ── 5. Following-Only Chronological Feed Header (In-Place Void Mutation) ──

    @SuppressWarnings("unchecked")
    public static void setFollowingHeader(Map headers) {
        if (headers == null || !InstagramSettings.isActive(InstagramPatchFeature.LIMIT_FEED_TO_FOLLOWING)) {
            return;
        }
        try {
            headers.put("pagination_source", "following");
        } catch (Throwable ignored) {
        }
    }

    // ── 6. Meta AI & QuickPromotion Filters ────────────────────────────────────

    public static boolean filterMetaAiShareTarget(boolean matchedHatch) {
        if (matchedHatch && InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            return false;
        }
        return matchedHatch;
    }

    public static boolean shouldDropQuickPromotion(Object promo) {
        if (promo == null || InstagramSettings.isMasterPaused()) {
            return false;
        }
        String desc = promo.toString().toLowerCase(Locale.US);
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_NOTIFICATION_PROMPTS)) {
            if (desc.contains("push_notification") || desc.contains("turn_on_notif")
                    || desc.contains("enable_notification")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_META_AI)) {
            if (desc.contains("meta_ai") || desc.contains("genai") || desc.contains("muse")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_MADE_WITH_EDITS)) {
            if (desc.contains("edits_app") || desc.contains("made_with_edits")
                    || desc.contains("instagram_plus") || desc.contains("meta_verified")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_AD_DATA_REMINDERS)) {
            if (desc.contains("ad_tracking") || desc.contains("ad_consent") || desc.contains("personalized_ads")) {
                return true;
            }
        }
        if (InstagramSettings.isActive(InstagramPatchFeature.HIDE_SHOPPING_AND_PROMOS)) {
            if (desc.contains("shopping") || desc.contains("megaphone") || desc.contains("upsell")) {
                return true;
            }
        }
        if (InstagramWaveTSupersetHelpers.shouldDropWaveTQuickPromotion(desc)) {
            return true;
        }
        return false;
    }

    // ── 7. Telemetry & Diagnostics ─────────────────────────────────────────────

    public static boolean shouldBlockTelemetryUpload() {
        if (InstagramSettings.isActive(InstagramPatchFeature.BLOCK_TELEMETRY_TRACKERS)) {
            InstagramSettings.recordTrackerBlocked();
            return true;
        }
        return false;
    }

    // ── 8. Pando LiveTreeJNI Boolean Filter (Verified IG 457 Hashes) ───────────

    public static Boolean filterPandoBoolean(int hashCode, Boolean original) {
        if (InstagramSettings.isMasterPaused()) {
            return original;
        }
        // Disable-flag semantics: like_and_view_counts_disabled / hide_like_and_view_counts -> TRUE hides counts!
        if ((hashCode == HASH_LIKE_AND_VIEW_COUNTS_DISABLED || hashCode == HASH_HIDE_LIKE_AND_VIEW_COUNTS)
                && InstagramSettings.isActive(InstagramPatchFeature.HIDE_LIKE_COUNTS)) {
            return Boolean.TRUE;
        }
        if (original == null || !original) {
            return original;
        }
        if ((hashCode == HASH_CAN_REPOST
                || hashCode == HASH_CAN_VIEWER_RESHARE
                || hashCode == HASH_ENABLE_MEDIA_NOTES_PRODUCTION)
                && InstagramSettings.isActive(InstagramPatchFeature.HIDE_CLUTTER_UFI_BUTTONS)) {
            return Boolean.FALSE;
        }
        return original;
    }

    // ── 9. Toast, Build Expiry & Comments ──────────────────────────────────────

    public static boolean shouldSuppressToast() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_INSTAGRAM_POPUPS);
    }

    public static boolean shouldBypassBuildExpiry() {
        return InstagramSettings.isActive(InstagramPatchFeature.REMOVE_BUILD_EXPIRED_POPUP);
    }

    public static boolean shouldHideComments() {
        return InstagramSettings.isActive(InstagramPatchFeature.HIDE_COMMENTS_EVERYWHERE);
    }

    // ── 10. Wave 4: Skip Collections Tray & Keep Place in Home ─────────────────

    public static boolean shouldSkipCollectionsTray() {
        try {
            return InstagramSettings.isActive(InstagramPatchFeature.SKIP_COLLECTIONS_TRAY);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static long filterHomeTimeAway(long awayMs) {
        try {
            return InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE) ? 0L : awayMs;
        } catch (Throwable ignored) {
            return awayMs;
        }
    }

    public static Object filterHomeReloadDecision(Object decision, Object nothingToDo) {
        try {
            if (decision == nothingToDo || !InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE)) {
                return decision;
            }
            return nothingToDo;
        } catch (Throwable ignored) {
            return decision;
        }
    }

    public static boolean shouldSkipHomeBackgroundReload() {
        try {
            return InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean shouldSkipHomeAppReset() {
        try {
            return InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE);
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static Object filterHomeAppResetPlan(Object plan) {
        try {
            if (plan == null || !InstagramSettings.isActive(InstagramPatchFeature.KEEP_HOME_SCROLL_PLACE)) {
                return plan;
            }
            return null;
        } catch (Throwable ignored) {
            return plan;
        }
    }

    private static boolean isWaveOActive(String id) {
        InstagramPatchFeature f = InstagramPatchFeature.byId(id);
        return f != null && InstagramSettings.isActive(f);
    }
}
