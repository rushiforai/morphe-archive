package app.patchlab.youtube.feed;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import app.patchlab.settings.PatchLabPrefs;

/**
 * PatchLab Smart Feed Engine.
 *
 * Filters feed/shelf Litho components safely without affecting player controls,
 * bottom navigation, search bar, or watch-page essentials.
 * Optimized for hot Litho rendering paths (single-pass lowercase, zero work when disabled).
 */
public final class SmartFeedEngine {
    private static final int MAX_SEEN_KEYS = 400;
    private static final Set<String> SEEN_CARDS = Collections.synchronizedSet(
            Collections.newSetFromMap(new LinkedHashMap<String, Boolean>(128, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
                    return size() > MAX_SEEN_KEYS;
                }
            }));

    private static volatile String[] cachedKeywords;
    private static volatile String[] cachedChannels;
    private static volatile String[] cachedCategories;
    private static final AtomicLong FILTERED_COUNT = new AtomicLong(0L);

    private SmartFeedEngine() {}

    public static void invalidateCache() {
        cachedKeywords = null;
        cachedChannels = null;
        cachedCategories = null;
        SEEN_CARDS.clear();
    }

    public static void clearSeenCards() {
        SEEN_CARDS.clear();
    }

    public static long getFilteredCount() { return FILTERED_COUNT.get(); }

    public static void applyFeedProfile(String profile) {
        if (profile == null) profile = "default";
        PatchLabPrefs.setString("smart_feed_profile", profile);
        switch (profile) {
            case "focus":
                PatchLabPrefs.setEnabled("smart_feed_enabled", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_watched", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_repeats", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_shorts_shelves", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_mixes", true);
                break;
            case "study":
                PatchLabPrefs.setEnabled("smart_feed_enabled", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_watched", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_shorts_shelves", true);
                PatchLabPrefs.setEnabled("smart_feed_hide_community", true);
                break;
            default:
                PatchLabPrefs.setEnabled("smart_feed_enabled", false);
                break;
        }
        invalidateCache();
    }

    /**
     * Litho component filter predicate called by PatchLabSmartFeedPatch.
     * Strictly guards navigation, player controls, settings, and watch header from filtering.
     * Optimized for zero allocation on non-feed Litho components (fast indexOf scan before toString).
     */
    public static boolean shouldFilterComponent(String identifier, StringBuilder path, String rootTemplate) {
        if (!PatchLabPrefs.isSmartFeedEnabled()) return false;
        String id = identifier != null ? identifier : "";

        // Zero-allocation fast exit: scan identifier & StringBuilder directly before allocating path.toString()
        boolean isFeedCard = id.contains("video_lockup") || id.contains("home_video")
                || id.contains("compact_video") || id.contains("grid_video")
                || id.contains("shelf") || id.contains("post_") || id.contains("reel_")
                || id.contains("mini_app") || id.contains("playables_") || id.contains("members_only")
                || (path != null && (path.indexOf("video_lockup") >= 0
                        || path.indexOf("home_video") >= 0
                        || path.indexOf("feed") >= 0
                        || path.indexOf("mini_app") >= 0
                        || path.indexOf("playables_") >= 0));
        if (!isFeedCard) return false;

        String p = path != null ? path.toString() : "";
        String root = rootTemplate != null ? rootTemplate : "";
        String combinedLower = (id + "|" + p + "|" + root).toLowerCase(Locale.ROOT);

        // Safety guard: NEVER filter player controls, navigation bars, dialogs, or watch essentials.
        if (isProtectedUiComponentLower(combinedLower)) {
            return false;
        }

        // 1. Advanced Shorts shelves / pivots in feed
        if (PatchLabPrefs.isEnabled("smart_feed_hide_shorts_shelves", false)) {
            if (combinedLower.contains("shorts_shelf") || combinedLower.contains("reel_shelf")
                    || combinedLower.contains("shorts_lockup")) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }

        // 2. Hide Mixes / Playlists / Community posts / Live cards by category toggle
        if (PatchLabPrefs.isEnabled("smart_feed_hide_mixes", false)
                && (combinedLower.contains("mix_lockup") || combinedLower.contains("radio_renderer")
                || combinedLower.contains("backstage_post") || combinedLower.contains("post_base_wrapper"))) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isEnabled("smart_feed_hide_community", false)
                && (combinedLower.contains("backstage_post") || combinedLower.contains("post_base_wrapper"))) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isEnabled("smart_feed_hide_livestreams", false)
                && combinedLower.contains("badge_style_type_live_now")) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isEnabled("smart_feed_hide_playables", false)
                && (combinedLower.contains("mini_app_destination") || combinedLower.contains("mini_app_shelf")
                || combinedLower.contains("mini_app_card") || combinedLower.contains("mini_app_lockup")
                || combinedLower.contains("playables_shelf") || combinedLower.contains("playables_lockup"))) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isEnabled("smart_feed_hide_news", false)
                && (combinedLower.contains("news_shelf") || combinedLower.contains("breaking_news"))) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }
        if (PatchLabPrefs.isEnabled("smart_feed_hide_members_only", false)
                && (combinedLower.contains("members_only") || combinedLower.contains("sponsorships_"))) {
            FILTERED_COUNT.incrementAndGet();
            return true;
        }

        // 3. Hide watched videos
        if (PatchLabPrefs.isSmartFeedHideWatched()) {
            if (combinedLower.contains("thumbnail_overlay_resume_playback")
                    || combinedLower.contains("watched_overlay")) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }

        // 4. User-configured blocked keywords, channels, and categories
        for (String kw : getKeywords()) {
            if (combinedLower.contains(kw)) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }
        for (String ch : getChannels()) {
            if (combinedLower.contains(ch)) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }
        for (String cat : getBlockedCategories()) {
            if (combinedLower.contains(cat)) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }

        // 5. Deduplicate repeated feed items if identifier carries a unique card/video token
        if (PatchLabPrefs.isSmartFeedHideRepeats() && id.length() >= 18
                && (id.contains("video_lockup_with_attachment") || id.contains("home_video_with_context"))) {
            String key = id + "#" + (p.length() > 64 ? p.substring(0, 64) : p);
            if (!SEEN_CARDS.add(key)) {
                FILTERED_COUNT.incrementAndGet();
                return true;
            }
        }

        return false;
    }

    private static boolean isProtectedUiComponentLower(String s) {
        return s.contains("player_") || s.contains("watch_metadata") || s.contains("action_bar")
                || s.contains("like_button") || s.contains("dislike") || s.contains("pivot_bar")
                || s.contains("bottom_bar") || s.contains("top_bar") || s.contains("search_")
                || s.contains("miniplayer") || s.contains("comment") || s.contains("video_quality")
                || s.contains("caption") || s.contains("settings");
    }

    private static String[] getKeywords() {
        String[] k = cachedKeywords;
        if (k == null) {
            k = parseLinesLower(PatchLabPrefs.getString("smart_feed_keywords", ""));
            cachedKeywords = k;
        }
        return k;
    }

    private static String[] getChannels() {
        String[] c = cachedChannels;
        if (c == null) {
            c = parseLinesLower(PatchLabPrefs.getString("smart_feed_channels", ""));
            cachedChannels = c;
        }
        return c;
    }

    private static String[] getBlockedCategories() {
        String[] c = cachedCategories;
        if (c == null) {
            c = parseLinesLower(PatchLabPrefs.getString("smart_feed_categories", ""));
            cachedCategories = c;
        }
        return c;
    }

    private static String[] parseLinesLower(String raw) {
        if (raw == null || raw.trim().isEmpty()) return new String[0];
        String[] parts = raw.split("\\r?\\n|,");
        java.util.ArrayList<String> out = new java.util.ArrayList<String>(parts.length);
        for (String s : parts) {
            String t = s.trim().toLowerCase(Locale.ROOT);
            if (t.length() >= 2) out.add(t);
        }
        return out.toArray(new String[0]);
    }
}
