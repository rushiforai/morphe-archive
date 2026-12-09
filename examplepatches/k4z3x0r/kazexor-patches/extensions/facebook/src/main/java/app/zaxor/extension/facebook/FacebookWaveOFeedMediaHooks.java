// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookWaveOFeedMediaHooks.java
// Java / Android API 26+ / Wave O Ads, Feed/AI Filtering, Post Reading & Native Media Download Hooks (100% Zero-Redex, API-26 Pure)

package app.zaxor.extension.facebook;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

@SuppressWarnings("unused")
public final class FacebookWaveOFeedMediaHooks {

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final ExecutorService DL_EXEC = Executors.newFixedThreadPool(2, r -> {
        Thread t = new Thread(r, "FacebookX0R-DL");
        t.setDaemon(true);
        return t;
    });

    private static final int VIDEO_CACHE_MAX = 128;
    private static final Object VIDEO_LOCK = new Object();
    private static final LinkedHashMap<String, VideoMediaEntry> VIDEO_CACHE =
            new LinkedHashMap<>(32, 0.75f, true);
    private static volatile VideoMediaEntry lastVideoEntry;
    private static volatile VideoMediaEntry lastReelEntry;

    private static final ConcurrentHashMap<String, Long> CONFIRM_WINDOW = new ConcurrentHashMap<>();
    private static final long CONFIRM_WINDOW_MS = 4_000L;

    private static final Set<String> SEARCH_AD_ROLES = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "SEARCH_ADS",
            "TOP_POSITION_SEARCH_ADS",
            "MARKETPLACE_BOOSTED_LISTING_SEARCH_ADS",
            "STREAM_TOP_POSITION_AD_MODULE_FIRST_AD",
            "SPONSORED_RESULTS"
    )));

    private static final Set<String> META_AI_POST_QUESTION_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com.facebook.feed.plugins.cta.genaideepdive.GenAiDeepDiveCtaPlugin",
            "com.facebook.feed.plugins.pills.genaideepdive.GenAiDeepDivePillPlugin",
            "com.facebook.feed.plugins.belowcaption.genaideepdive.GenAiDeepDiveBelowCaptionPlugin",
            "GenAiDeepDivePillPlugin",
            "GenAiDeepDiveCtaPlugin",
            "GenAiDeepDiveBelowCaptionPlugin"
    )));

    private static final Set<String> AFFILIATE_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "OrganicAffiliateFloatingCtaPlugin",
            "AffiliateProductCtaPlugin",
            "AffiliateFooterPlugin"
    )));

    private static final Set<String> POST_PROMPT_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "PublicFigureFollowOrSubscribeTextPlugin",
            "NTFeedStoryBumperComponent"
    )));

    private static final Set<String> COMMENT_COMPOSER_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "ConversationGuidePlugin",
            "MetaAISuggestionPillsPlugin",
            "RelatedGroupsPlugin",
            "InlineCommentWithReactiveXPlugin",
            "GifAttachmentButtonPlugin",
            "StickerAttachmentButtonPlugin"
    )));

    private static final Set<String> COMMENT_ACTION_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "CommentsUFIInlineDownvotePlugin"
    )));

    private static final Set<String> META_UPSELL_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "ThreadsCrossPostPlugin",
            "MetaVerifiedUpsellPlugin",
            "EditsPromoPlugin",
            "ImagineMePlugin"
    )));

    private static final String CAROUSEL_PLUGIN = "MultiMediaAttachmentHScrollPlugin";

    private static final int MENU_ID_SAVE_PHOTO = 0x5A010001;
    private static final int MENU_ID_DOWNLOAD_VIDEO = 0x5A010002;
    private static final int MENU_ID_SEE_WHO_SHARED = 0x5A010003;
    private static final int MENU_ID_PRIVATE_VAULT = 0x5A010004;
    private static final int MENU_ID_DOWNLOAD_REEL = 0x5A010005;
    private static final int MENU_ID_DOWNLOAD_STORY = 0x5A010006;

    public static final class VideoMediaEntry {
        public final String videoId;
        public final String mediaUrl;
        public final boolean isReel;
        public final long capturedAtMs;

        public VideoMediaEntry(String videoId, String mediaUrl, boolean isReel) {
            this.videoId = videoId;
            this.mediaUrl = mediaUrl;
            this.isReel = isReel;
            this.capturedAtMs = System.currentTimeMillis();
        }
    }

    private FacebookWaveOFeedMediaHooks() {}

    // ==================== 1. Sponsored Reels & Ad Pool / Ad Breaks ====================

    public static boolean blockReelAdInsert() {
        boolean on = isWaveOActive("hide_sponsored_reels");
        if (on) FacebookLogger.recordHit("sponsored_reel_blocked");
        return on;
    }

    public static Collection filterReelPage(Collection page) {
        if (page == null || page.isEmpty()) return page;
        boolean hideAds = isWaveOActive("hide_sponsored_reels");
        boolean hideAi = isWaveOActive("hide_ai_detected_posts");
        boolean qualityFilter = isWaveOActive("reels_feed_quality_filter");
        boolean hideLowLike = isWaveOActive("fb_hide_low_like_reels");
        boolean hideWatchBanners = isWaveOActive("fb_hide_marketplace_watch_banners");
        if (!hideAds && !hideAi && !qualityFilter && !hideLowLike && !hideWatchBanners) return page;
        try {
            String adBaseName = FacebookSettings.getBuildDefault("reel_ad_base");
            List<Object> kept = new ArrayList<>(page.size());
            boolean changed = false;
            for (Object item : page) {
                if (item == null) {
                    kept.add(null);
                    continue;
                }
                if (hideAds && isSponsoredReelItem(item, adBaseName)) {
                    FacebookLogger.recordHit("sponsored_reel_page_filtered");
                    changed = true;
                    continue;
                }
                if (hideAi && isAiDetectedObject(item)) {
                    FacebookLogger.recordHit("ai_reel_filtered");
                    changed = true;
                    continue;
                }
                if (qualityFilter && isReelMidCardItem(item)) {
                    FacebookLogger.recordHit("reel_midcard_filtered");
                    changed = true;
                    continue;
                }
                if (hideLowLike && isLowLikeReelUnit(item, false)) {
                    changed = true;
                    continue;
                }
                if (hideWatchBanners && FacebookWaveVHooks.isMarketplaceOrWatchPromoUnit(item)) {
                    changed = true;
                    continue;
                }
                kept.add(item);
            }
            return changed ? kept : page;
        } catch (Throwable ignored) {
            return page;
        }
    }

    private static boolean isSponsoredReelItem(Object item, String adBaseName) {
        Class<?> cls = item.getClass();
        String name = cls.getName();
        if (adBaseName != null && !adBaseName.isEmpty()) {
            Class<?> cur = cls;
            while (cur != null && cur != Object.class) {
                if (adBaseName.equals(cur.getName())) return true;
                cur = cur.getSuperclass();
            }
        }
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.contains("sponsored") || lower.contains("reelad") || lower.contains("videoad")) return true;
        try {
            Method m = cls.getMethod("isSponsored");
            Object v = m.invoke(item);
            if (Boolean.TRUE.equals(v)) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isReelMidCardItem(Object item) {
        String s = String.valueOf(item).toUpperCase(Locale.ROOT);
        return s.contains("THREADS_MIDCARD") || s.contains("MIDCARD") || s.contains("PROMO_CARD");
    }

    // ==================== 2. Sponsored Marketplace Listings ====================

    public static String filterMarketplaceRequestBody(String url, String body) {
        if (body == null || body.isEmpty()
                || !isWaveOActive("hide_sponsored_marketplace")) {
            return body;
        }
        if (url == null || !url.toLowerCase(Locale.ROOT).contains("graphql")) return body;
        if (!body.contains("Marketplace") && !body.contains("marketplace")) return body;
        if (body.contains("\"include_ads\":true")) {
            FacebookLogger.recordHit("marketplace_req_ads_disabled");
            return body.replace("\"include_ads\":true", "\"include_ads\":false");
        }
        return body;
    }

    public static String filterMarketplaceResponseBody(String body) {
        if (body == null || body.length() < 32) {
            return body;
        }
        String current = body;
        if (isWaveOActive("hide_sponsored_marketplace")
                && (current.contains("Marketplace") || current.contains("is_sponsored") || current.contains("sponsored_data"))) {
            try {
                String trimmed = current.trim();
                if (trimmed.startsWith("{")) {
                    JSONObject root = new JSONObject(trimmed);
                    boolean[] removed = new boolean[]{false};
                    stripMarketplaceSponsoredNodes(root, removed, 0);
                    if (removed[0]) {
                        FacebookLogger.recordHit("marketplace_sponsored_filtered");
                        current = root.toString();
                    }
                }
            } catch (Throwable ignored) {}
        }
        return FacebookWaveVHooks.filterMarketplaceAndWatchBannerJson(current);
    }

    private static void stripMarketplaceSponsoredNodes(Object node, boolean[] removed, int depth) {
        if (node == null || depth > 14) return;
        if (node instanceof JSONObject) {
            JSONObject obj = (JSONObject) node;
            Iterator<String> it = obj.keys();
            List<String> keys = new ArrayList<>();
            while (it.hasNext()) keys.add(it.next());
            for (String k : keys) {
                Object child = obj.opt(k);
                if (child instanceof JSONArray) {
                    JSONArray arr = (JSONArray) child;
                    JSONArray clean = new JSONArray();
                    boolean arrChanged = false;
                    for (int i = 0; i < arr.length(); i++) {
                        Object el = arr.opt(i);
                        if (el instanceof JSONObject && isSponsoredMarketplaceObject((JSONObject) el)) {
                            arrChanged = true;
                            removed[0] = true;
                            continue;
                        }
                        stripMarketplaceSponsoredNodes(el, removed, depth + 1);
                        clean.put(el);
                    }
                    if (arrChanged) {
                        try { obj.put(k, clean); } catch (Throwable ignored) {}
                    }
                } else {
                    stripMarketplaceSponsoredNodes(child, removed, depth + 1);
                }
            }
        } else if (node instanceof JSONArray) {
            JSONArray arr = (JSONArray) node;
            for (int i = 0; i < arr.length(); i++) {
                stripMarketplaceSponsoredNodes(arr.opt(i), removed, depth + 1);
            }
        }
    }

    private static boolean isSponsoredMarketplaceObject(JSONObject obj) {
        if (obj.optBoolean("is_sponsored", false)) return true;
        String tn = obj.optString("__typename", "");
        if (tn.contains("MarketplaceFeedAd") || tn.contains("SponsoredListing") || tn.contains("BoostedListing")) {
            return true;
        }
        JSONObject inner = obj.optJSONObject("node");
        if (inner != null) {
            if (inner.optBoolean("is_sponsored", false)) return true;
            String itn = inner.optString("__typename", "");
            if (itn.contains("MarketplaceFeedAd") || itn.contains("SponsoredListing")) return true;
            JSONObject listing = inner.optJSONObject("listing");
            if (listing != null && listing.optBoolean("is_sponsored", false)) return true;
        }
        return obj.optJSONObject("sponsored_data") != null;
    }

    public static boolean blockMarketplaceVideoAd() {
        boolean on = isWaveOActive("hide_sponsored_marketplace");
        if (on) FacebookLogger.recordHit("marketplace_video_ad_blocked");
        return on;
    }

    // ==================== 3. Sponsored Search & Meta AI in Search ====================

    public static List filterSearchModules(List modules) {
        if (modules == null || modules.isEmpty()) return modules;
        List current = modules;
        boolean hideAds = isWaveOActive("hide_sponsored_search");
        boolean hideAi = isWaveOActive("hide_meta_ai_search");
        if (hideAds || hideAi) {
            try {
                List<Object> kept = new ArrayList<>(current.size());
                boolean changed = false;
                for (Object mod : current) {
                    if (mod == null) {
                        kept.add(null);
                        continue;
                    }
                    String roleStr = extractSearchModuleRole(mod);
                    if (hideAds && isSponsoredSearchRole(roleStr, mod)) {
                        FacebookLogger.recordHit("search_ad_filtered");
                        changed = true;
                        continue;
                    }
                    if (hideAi && isMetaAiSearchModule(roleStr, mod)) {
                        FacebookLogger.recordHit("search_meta_ai_filtered");
                        changed = true;
                        continue;
                    }
                    kept.add(mod);
                }
                if (changed) current = kept;
            } catch (Throwable ignored) {}
        }
        return FacebookWaveVHooks.filterPymkGroupsSearchModules(current);
    }

    private static String extractSearchModuleRole(Object mod) {
        String roleEnumName = FacebookSettings.getBuildDefault("search_role_enum");
        try {
            for (Method m : mod.getClass().getMethods()) {
                if (m.getParameterTypes().length != 0) continue;
                Class<?> rt = m.getReturnType();
                if (rt.isEnum() && (roleEnumName == null || roleEnumName.equals(rt.getName()) || rt.getName().contains("Role"))) {
                    Object val = m.invoke(mod);
                    if (val instanceof Enum) return ((Enum<?>) val).name().toUpperCase(Locale.ROOT);
                }
            }
        } catch (Throwable ignored) {}
        return String.valueOf(mod).toUpperCase(Locale.ROOT);
    }

    private static boolean isSponsoredSearchRole(String roleStr, Object mod) {
        if (roleStr == null) return false;
        if (SEARCH_AD_ROLES.contains(roleStr)) return true;
        return roleStr.contains("SEARCH_ADS")
                || roleStr.contains("BOOSTED_LISTING")
                || roleStr.contains("TOP_POSITION_AD_MODULE");
    }

    private static boolean isMetaAiSearchModule(String roleStr, Object mod) {
        if (roleStr == null) return false;
        return roleStr.contains("META_AI")
                || roleStr.contains("GEN_AI")
                || roleStr.contains("AI_SUMMARY")
                || roleStr.contains("AI_ANSWER")
                || roleStr.contains("AI_SEARCH");
    }

    // ==================== 4. Affiliate Product Links ====================

    public static boolean hideAffiliateElement() {
        boolean on = isWaveOActive("hide_affiliate_links");
        if (on) FacebookLogger.recordHit("affiliate_hidden");
        return on;
    }

    public static boolean keepAffiliateFlag(boolean fbFlag) {
        if (!fbFlag) return false;
        if (isWaveOActive("hide_affiliate_links")) {
            FacebookLogger.recordHit("affiliate_flag_hidden");
            return false;
        }
        return true;
    }

    public static Object filterAffiliateObject(Object obj) {
        if (obj == null) return null;
        if (isWaveOActive("hide_affiliate_links")) {
            FacebookLogger.recordHit("affiliate_obj_hidden");
            return null;
        }
        return obj;
    }

    // ==================== 5. AI-Detected Posts & Advanced Feed Filters ====================

    /** Patch-filled by facebookHideAiDetectedPostsPatch to invoke GraphQLStory.ai_generated_detected_info(). */
    public static Object readDetectedAiInfo(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    /** Patch-filled by facebookHideAiDetectedPostsPatch to invoke GraphQLStory.was_self_disclosed_as_ai_generated(). */
    public static boolean readSelfDisclosedAiInfo(Object story) {
        return story instanceof IllegalStateException;
    }

    /** Patch-filled by facebookAdvancedFeedFiltersPatch to invoke GraphQLStory.message(). */
    public static Object readStoryMessage(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    /** Patch-filled by facebookAdvancedFeedFiltersPatch to invoke GraphQLStory.actors(). */
    public static Object readStoryActors(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    /** Patch-filled by facebookAdvancedFeedFiltersPatch to invoke GraphQLStory.attachments(). */
    public static Object readStoryAttachments(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    /** Patch-filled by facebookAdvancedFeedFiltersPatch to invoke GraphQLStory.attached_story(). */
    public static Object readStoryAttachedStory(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    /** Patch-filled by facebookAdvancedFeedFiltersPatch to invoke GraphQLStory.feedback(). */
    public static Object readStoryFeedback(Object story) {
        return story instanceof IllegalStateException ? story : null;
    }

    public static boolean hideFeedUnitWaveO(Object feedUnitObj) {
        if (feedUnitObj == null) return false;
        try {
            if (isWaveOActive("hide_ai_detected_posts")
                    && isAiDetectedObject(feedUnitObj)) {
                FacebookLogger.recordHit("ai_detected_post_hidden");
                return true;
            }
            if (isWaveOActive("advanced_feed_filters")
                    && matchesAdvancedFeedFilters(feedUnitObj)) {
                FacebookLogger.recordHit("advanced_feed_filtered");
                return true;
            }
            if (isWaveOActive("fb_hide_low_like_reels") && isLowLikeReelUnit(feedUnitObj, true)) {
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static boolean isLowLikeReelUnit(Object unit, boolean requireReelHint) {
        if (unit == null) return false;
        String repr = String.valueOf(unit).toLowerCase(Locale.ROOT);
        if (requireReelHint && !repr.contains("reel") && !repr.contains("short_form_video") && !repr.contains("fb_shorts")) {
            return false;
        }
        int likeCount = extractReactionCount(readStoryFeedback(unit), repr);
        if (likeCount < 0) return false;
        int threshold = 100;
        try {
            String rawMin = FacebookSettings.getStringSetting("fb_min_reel_likes", "100");
            threshold = Integer.parseInt(rawMin.trim());
        } catch (Throwable ignored) {}
        return FacebookWaveOInnovationsHooks.shouldHideLowLikeReel(likeCount, threshold);
    }

    private static int extractReactionCount(Object feedback, String fallbackRepr) {
        String text = feedback != null ? String.valueOf(feedback) : fallbackRepr;
        if (text == null) return -1;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "(?:like_count|reaction_count|reactors_count)[\"':=\\s]+(\\d{1,7})",
                java.util.regex.Pattern.CASE_INSENSITIVE).matcher(text);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (Throwable ignored) {}
        }
        return -1;
    }

    private static boolean isAiDetectedObject(Object unit) {
        if (readDetectedAiInfo(unit) != null || readSelfDisclosedAiInfo(unit)) return true;
        String repr = String.valueOf(unit).toLowerCase(Locale.ROOT);
        return repr.contains("ai_generated_detected_info")
                || repr.contains("was_self_disclosed_as_ai_generated")
                || repr.contains("genaitransparency");
    }

    public static boolean matchesAdvancedFeedFilters(Object story) {
        if (story == null) return false;
        StringBuilder corpus = new StringBuilder();
        Object msg = readStoryMessage(story);
        if (msg != null) corpus.append(extractTextFromModel(msg)).append(' ');
        Object actors = readStoryActors(story);
        if (actors != null) corpus.append(String.valueOf(actors)).append(' ');
        Object attachments = readStoryAttachments(story);
        if (attachments != null) corpus.append(String.valueOf(attachments)).append(' ');
        if (corpus.length() == 0) corpus.append(String.valueOf(story));
        String lower = corpus.toString().toLowerCase(Locale.ROOT);

        // Allowlist (keep-words) always wins first
        String allowCsv = FacebookSettings.getStringSetting(FacebookSettings.KEY_ALLOW_KEYWORDS, "");
        if (!allowCsv.isEmpty()) {
            for (String token : allowCsv.split(",")) {
                String t = token.trim().toLowerCase(Locale.ROOT);
                if (t.length() >= 2 && lower.contains(t)) return false;
            }
        }

        // Blocked authors / Pages / Groups / Domains
        String blockedCsv = FacebookSettings.getStringSetting(FacebookSettings.KEY_BLOCKED_SOURCES, "");
        if (!blockedCsv.isEmpty()) {
            for (String token : blockedCsv.split(",")) {
                String t = token.trim().toLowerCase(Locale.ROOT);
                if (t.length() >= 2 && lower.contains(t)) return true;
            }
        }
        return false;
    }

    private static String extractTextFromModel(Object model) {
        if (model == null) return "";
        if (model instanceof CharSequence) return model.toString();
        try {
            Method m = model.getClass().getMethod("getText");
            Object v = m.invoke(model);
            if (v instanceof String) return (String) v;
        } catch (Throwable ignored) {}
        return String.valueOf(model);
    }

    // ==================== 6. Unified Plugin Socket Filter ====================

    public static boolean shouldHidePlugin(String pluginName) {
        if (pluginName == null || pluginName.isEmpty()) return false;
        if (isWaveOActive("hide_meta_ai_post_questions")
                && matchesAnySuffix(pluginName, META_AI_POST_QUESTION_PLUGINS)) {
            FacebookLogger.recordHit("meta_ai_post_question_hidden");
            return true;
        }
        if (isWaveOActive("hide_affiliate_links")
                && matchesAnySuffix(pluginName, AFFILIATE_PLUGINS)) {
            FacebookLogger.recordHit("affiliate_plugin_hidden");
            return true;
        }
        if (isWaveOActive("hide_post_prompts")
                && matchesAnySuffix(pluginName, POST_PROMPT_PLUGINS)) {
            FacebookLogger.recordHit("post_prompt_plugin_hidden");
            return true;
        }
        if (isWaveOActive("comment_composer_cleanup")
                && matchesAnySuffix(pluginName, COMMENT_COMPOSER_PLUGINS)) {
            FacebookLogger.recordHit("comment_composer_plugin_hidden");
            return true;
        }
        if (isWaveOActive("comment_actions_threads")
                && matchesAnySuffix(pluginName, COMMENT_ACTION_PLUGINS)) {
            FacebookLogger.recordHit("comment_action_plugin_hidden");
            return true;
        }
        if (isWaveOActive("hide_meta_upsells")
                && matchesAnySuffix(pluginName, META_UPSELL_PLUGINS)) {
            FacebookLogger.recordHit("meta_upsell_plugin_hidden");
            return true;
        }
        if (isWaveOActive("fb_hide_stars_support_pill")
                && pluginName.toLowerCase(Locale.ROOT).contains("starssupport")) {
            FacebookLogger.recordHit("fb_hide_stars_support_pill");
            return true;
        }
        return false;
    }

    private static boolean matchesAnySuffix(String full, Set<String> names) {
        if (names.contains(full)) return true;
        for (String n : names) {
            if (full.endsWith("." + n) || full.endsWith(n)) return true;
        }
        return false;
    }

    // ==================== 7. Post Reading, Prompts, Translation, Carousel, Menus & Confirm ====================

    public static boolean hidePostPrompt(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("hide_post_prompts")) {
            FacebookLogger.recordHit("post_prompt_hidden");
            return false;
        }
        return true;
    }

    public static boolean hidePostPromptVoid() {
        boolean on = isWaveOActive("hide_post_prompts");
        if (on) FacebookLogger.recordHit("post_prompt_hidden");
        return on;
    }

    public static boolean allowTextTruncation(boolean fbTruncate) {
        if (isWaveOActive("show_full_post_text")) {
            FacebookLogger.recordHit("full_post_text_shown");
            return false;
        }
        return fbTruncate;
    }

    public static boolean filterDeepDivePillPlugin(boolean fbApplies, String pluginName) {
        if (!fbApplies || pluginName == null) return fbApplies;
        if (isWaveOActive("hide_meta_ai_post_questions")
                && (pluginName.contains("GenAiDeepDivePillPlugin") || pluginName.contains("GenAiDeepDiveCtaPlugin"))) {
            FacebookLogger.recordHit("meta_ai_deep_dive_pill_hidden");
            return false;
        }
        return true;
    }

    public static android.text.SpannableString filterTruncatedSpannable(android.text.SpannableString cut) {
        if (cut != null && isWaveOActive("show_full_post_text")) {
            FacebookLogger.recordHit("full_post_text_uncut");
            return null;
        }
        return cut;
    }

    public static int filterCommentTruncationChars(int fbChars) {
        if (isWaveOActive("show_full_post_text")) {
            FacebookLogger.recordHit("full_post_text_chars");
            return 100_000;
        }
        if (isWaveOActive("fold_long_text")) {
            int lines = FacebookSettings.getIntSetting(FacebookSettings.KEY_FOLD_TEXT_LINES, 6, 2, 30);
            FacebookLogger.recordHit("long_text_chars_folded");
            return Math.max(80, lines * 65);
        }
        return fbChars;
    }

    public static int filterMessageTruncationLines(int fbLines) {
        if (isWaveOActive("show_full_post_text")) {
            FacebookLogger.recordHit("full_post_text_lines");
            return 10_000;
        }
        if (isWaveOActive("fold_long_text")) {
            FacebookLogger.recordHit("long_text_folded");
            return FacebookSettings.getIntSetting(FacebookSettings.KEY_FOLD_TEXT_LINES, 6, 2, 30);
        }
        return fbLines;
    }

    public static boolean shouldFoldLongText() {
        if (isWaveOActive("show_full_post_text")) return false;
        boolean on = isWaveOActive("fold_long_text");
        if (on) FacebookLogger.recordHit("long_text_folded");
        return on;
    }

    public static boolean shouldDisableAutoTranslation() {
        boolean on = isWaveOActive("disable_auto_translation");
        if (on) FacebookLogger.recordHit("auto_translation_disabled");
        return on;
    }

    public static Object filterTranslationType(Object enumVal) {
        if (enumVal == null || !isWaveOActive("disable_auto_translation")) {
            return enumVal;
        }
        try {
            Class<?> cls = enumVal.getClass();
            if (cls.isEnum()) {
                Object[] constants = cls.getEnumConstants();
                if (constants != null) {
                    for (Object c : constants) {
                        String n = ((Enum<?>) c).name();
                        if ("UNTRANSLATABLE".equals(n) || "NONE".equals(n) || "NO_TRANSLATION".equals(n)) {
                            FacebookLogger.recordHit("auto_translation_blocked");
                            return c;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {}
        return enumVal;
    }

    public static boolean skipCaptionTranslation(boolean fbSkip) {
        if (fbSkip) return true;
        if (isWaveOActive("disable_auto_translation")) {
            FacebookLogger.recordHit("caption_translation_skipped");
            return true;
        }
        return false;
    }

    /** Launches Facebook's native Reshares screen when a story/post ID is extractable. */
    public static boolean openResharesList(Context ctx, Object storyObj) {
        if (ctx == null || storyObj == null) return false;
        try {
            FacebookLogger.recordHit("see_who_shared_opened");
            String text = String.valueOf(storyObj);
            java.util.regex.Matcher m = Pattern.compile("(?:story_fbid|fbid|legacy_story_api_id|id)[=:\"]+(\\d{6,22})").matcher(text);
            if (m.find()) {
                String postId = m.group(1);
                Intent intent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("fb://faceweb/f?href=" + Uri.encode("/shares/view/?id=" + postId)));
                intent.setPackage(ctx.getPackageName());
                if (!(ctx instanceof Activity)) {
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                }
                ctx.startActivity(intent);
                return true;
            }
            Toast.makeText(ctx,
                    FacebookI18n.t("Không tìm thấy mã bài viết để mở danh sách chia sẻ.",
                            "Could not resolve post ID for reshares list."),
                    Toast.LENGTH_SHORT).show();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean enablePhotoCarousel(boolean fbAllowed) {
        if (fbAllowed) return true;
        if (isWaveOActive("feed_photo_carousel")) {
            FacebookLogger.recordHit("photo_carousel_enabled");
            return true;
        }
        return false;
    }

    public static boolean skipNonCarouselAlbumLayout(String pluginName) {
        if (pluginName == null || !isWaveOActive("feed_photo_carousel")) {
            return false;
        }
        if (!pluginName.endsWith(CAROUSEL_PLUGIN)) {
            FacebookLogger.recordHit("collage_layout_skipped");
            return true;
        }
        return false;
    }

    public static boolean shouldShowFeedsHeader(boolean fbShow) {
        if (!fbShow) return false;
        if (isWaveOActive("hide_feeds_header")) {
            FacebookLogger.recordHit("feeds_header_hidden");
            return false;
        }
        return true;
    }

    public static boolean hidePostActionRowItem() {
        boolean on = isWaveOActive("post_action_buttons");
        if (on) FacebookLogger.recordHit("post_action_row_filtered");
        return on;
    }

    public static boolean openFullPostMenuImmediately(boolean fbCollapsed) {
        if (!fbCollapsed) return false;
        if (isWaveOActive("post_menu_items_filter")) {
            FacebookLogger.recordHit("post_menu_expanded");
            return false;
        }
        return true;
    }

    public static boolean shouldConfirmReactionOrFollow(View anchor, String actionKey) {
        if (!isWaveOActive("confirm_like_follow")) return false;
        String key = actionKey == null ? "react" : actionKey;
        long now = System.currentTimeMillis();
        Long last = CONFIRM_WINDOW.get(key);
        if (last != null && (now - last) <= CONFIRM_WINDOW_MS) {
            CONFIRM_WINDOW.remove(key);
            return false; // Confirmed on second tap!
        }
        CONFIRM_WINDOW.put(key, now);
        FacebookLogger.recordHit("confirm_like_follow_guard");
        Context ctx = anchor != null ? anchor.getContext() : FacebookRuntime.getAppContext();
        if (ctx != null) {
            MAIN.post(() -> Toast.makeText(ctx,
                    FacebookI18n.t("Chạm thêm lần nữa trong 4s để xác nhận Thích / Theo dõi",
                            "Tap again within 4s to confirm Like / Follow"),
                    Toast.LENGTH_SHORT).show());
        }
        return true; // Block first accidental tap
    }

    public static boolean hideProfilePicture() {
        boolean on = isWaveOActive("profile_pictures_style");
        if (on) FacebookLogger.recordHit("profile_picture_styled");
        return on;
    }

    public static float filterProfilePictureCornerRadius(float fbRadius) {
        if (isWaveOActive("profile_pictures_style")) {
            FacebookLogger.recordHit("profile_picture_squared");
            return 8.0f;
        }
        return fbRadius;
    }

    // ==================== 8. Native Media Downloads & VideoPlayerParams Cache ====================

    public static void onVideoPlayerParamsCreated(Object params) {
        if (params == null) return;
        try {
            String videoId = readStringField(params, "videoId", "mVideoId", "id");
            boolean isReel = readBooleanField(params, "isFbShorts", "isShorts", "isReels");
            String mediaUrl = extractVideoUrlFromParams(params);
            if (mediaUrl != null && !mediaUrl.isEmpty()) {
                String key = (videoId != null && !videoId.isEmpty()) ? videoId : ("v_" + System.identityHashCode(params));
                VideoMediaEntry entry = new VideoMediaEntry(key, mediaUrl, isReel);
                synchronized (VIDEO_LOCK) {
                    VIDEO_CACHE.put(key, entry);
                    if (VIDEO_CACHE.size() > VIDEO_CACHE_MAX) {
                        Iterator<Map.Entry<String, VideoMediaEntry>> it = VIDEO_CACHE.entrySet().iterator();
                        if (it.hasNext()) {
                            it.next();
                            it.remove();
                        }
                    }
                }
                lastVideoEntry = entry;
                if (isReel) lastReelEntry = entry;
            }
        } catch (Throwable ignored) {}
    }

    public static VideoMediaEntry getLatestVideoEntry(boolean preferReel) {
        if (preferReel && lastReelEntry != null) return lastReelEntry;
        return lastVideoEntry;
    }

    public static boolean allowPhotoDownload(boolean fbCanDownload) {
        if (fbCanDownload) return true;
        if (isWaveOActive("download_photo")) {
            FacebookLogger.recordHit("photo_download_unlocked");
            return true;
        }
        return false;
    }

    public static void onPostMenuFilled(Menu menu, View anchorView, Object props) {
        if (menu == null) return;
        final Context ctx = anchorView != null ? anchorView.getContext() : FacebookRuntime.getAppContext();
        try {
            // 1. Optional promo row filter
            if (isWaveOActive("post_menu_items_filter")) {
                for (int i = menu.size() - 1; i >= 0; i--) {
                    MenuItem item = menu.getItem(i);
                    CharSequence title = item != null ? item.getTitle() : null;
                    if (title != null) {
                        String tl = title.toString().toLowerCase(Locale.ROOT);
                        if (tl.contains("why am i seeing") || tl.contains("meta verified") || tl.contains("boost post")) {
                            item.setVisible(false);
                            FacebookLogger.recordHit("post_menu_item_hidden");
                        }
                    }
                }
            }

            if (ctx == null) return;

            // 2. Native Save Photo action
            if (isWaveOActive("download_photo")
                    && menu.findItem(MENU_ID_SAVE_PHOTO) == null) {
                final String photoUrl = extractFirstHttpsUrl(props, true);
                if (photoUrl != null) {
                    MenuItem mi = menu.add(Menu.NONE, MENU_ID_SAVE_PHOTO, Menu.NONE,
                            FacebookI18n.t("Tải ảnh (Facebook X0R)", "Save photo (Facebook X0R)"));
                    mi.setOnMenuItemClickListener(item -> {
                        saveMediaToDownloadsAsync(ctx, photoUrl, "fb_photo", ".jpg", "image/jpeg");
                        return true;
                    });
                }
            }

            // 3. Native Download Video action
            if (isWaveOActive("download_video")
                    && menu.findItem(MENU_ID_DOWNLOAD_VIDEO) == null) {
                VideoMediaEntry latest = getLatestVideoEntry(false);
                final String videoUrl = latest != null ? latest.mediaUrl : extractFirstHttpsUrl(props, false);
                if (videoUrl != null) {
                    MenuItem mi = menu.add(Menu.NONE, MENU_ID_DOWNLOAD_VIDEO, Menu.NONE,
                            FacebookI18n.t("Tải video (Facebook X0R)", "Download video (Facebook X0R)"));
                    mi.setOnMenuItemClickListener(item -> {
                        saveMediaToDownloadsAsync(ctx, videoUrl, "fb_video", ".mp4", "video/mp4");
                        return true;
                    });
                }
            }

            // 4. See Who Shared action
            if (isWaveOActive("see_who_shared")
                    && menu.findItem(MENU_ID_SEE_WHO_SHARED) == null) {
                MenuItem mi = menu.add(Menu.NONE, MENU_ID_SEE_WHO_SHARED, Menu.NONE,
                        FacebookI18n.t("Xem ai đã chia sẻ", "See who shared"));
                mi.setOnMenuItemClickListener(item -> openResharesList(ctx, props));
            }

            // 5. Private Offline Bookmark Vault action (KazeXor Innovation)
            if (isWaveOActive("fb_local_bookmark_vault")
                    && menu.findItem(MENU_ID_PRIVATE_VAULT) == null) {
                MenuItem mi = menu.add(Menu.NONE, MENU_ID_PRIVATE_VAULT, Menu.NONE,
                        FacebookI18n.t("Lưu vào Két riêng tư X0R", "Save to Private Vault (X0R)"));
                mi.setOnMenuItemClickListener(item -> {
                    FacebookWaveOInnovationsHooks.saveStoryToPrivateVault(ctx, props);
                    return true;
                });
            }

            // 6. Quick Copy Clean Post Text & Link (Wave V)
            FacebookWaveVHooks.addQuickCopyCleanPostMenuItem(menu, ctx, props);
        } catch (Throwable ignored) {}
    }

    public static void onReelMoreMenuFilled(Menu menu, View anchorView) {
        if (menu == null || !isWaveOActive("download_reel")) return;
        if (menu.findItem(MENU_ID_DOWNLOAD_REEL) != null) return;
        final Context ctx = anchorView != null ? anchorView.getContext() : FacebookRuntime.getAppContext();
        final VideoMediaEntry entry = getLatestVideoEntry(true);
        if (ctx == null || entry == null || entry.mediaUrl == null) return;
        try {
            MenuItem mi = menu.add(Menu.NONE, MENU_ID_DOWNLOAD_REEL, Menu.NONE,
                    FacebookI18n.t("Tải thước phim Reel (X0R)", "Download Reel (X0R)"));
            mi.setOnMenuItemClickListener(item -> {
                saveMediaToDownloadsAsync(ctx, entry.mediaUrl, "fb_reel", ".mp4", "video/mp4");
                return true;
            });
        } catch (Throwable ignored) {}
    }

    public static void onStoryMoreMenuFilled(Menu menu, View anchorView, Object storyCard) {
        if (menu == null || !isWaveOActive("download_story")) return;
        if (menu.findItem(MENU_ID_DOWNLOAD_STORY) != null) return;
        final Context ctx = anchorView != null ? anchorView.getContext() : FacebookRuntime.getAppContext();
        if (ctx == null) return;
        VideoMediaEntry latest = getLatestVideoEntry(false);
        final String photoUrl = extractFirstHttpsUrl(storyCard, true);
        final String videoUrl = latest != null ? latest.mediaUrl : extractFirstHttpsUrl(storyCard, false);
        final boolean isVideo = videoUrl != null && (photoUrl == null || videoUrl.contains(".mp4"));
        final String chosen = isVideo ? videoUrl : photoUrl;
        if (chosen == null) return;
        try {
            MenuItem mi = menu.add(Menu.NONE, MENU_ID_DOWNLOAD_STORY, Menu.NONE,
                    FacebookI18n.t("Tải Tin Story (X0R)", "Download Story (X0R)"));
            mi.setOnMenuItemClickListener(item -> {
                saveMediaToDownloadsAsync(ctx, chosen, "fb_story", isVideo ? ".mp4" : ".jpg",
                        isVideo ? "video/mp4" : "image/jpeg");
                return true;
            });
        } catch (Throwable ignored) {}
    }

    private static final long MAX_IMAGE_DOWNLOAD_BYTES = 25L * 1024L * 1024L;
    private static final long MAX_VIDEO_DOWNLOAD_BYTES = 150L * 1024L * 1024L;
    private static final int MAX_REDIRECT_HOPS = 3;

    static boolean isAllowedMetaMediaUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.length() < 12 || rawUrl.length() > 4096) return false;
        for (int i = 0; i < rawUrl.length(); i++) {
            char c = rawUrl.charAt(i);
            if (c < 0x20 || c == 0x7F || c == '\\') return false;
        }
        try {
            Uri u = Uri.parse(rawUrl);
            if (!"https".equalsIgnoreCase(u.getScheme())) return false;
            if (u.getUserInfo() != null && !u.getUserInfo().isEmpty()) return false;
            String host = u.getHost();
            if (host == null || host.isEmpty()) return false;
            String hl = host.toLowerCase(Locale.ROOT);
            return hl.equals("fbcdn.net") || hl.endsWith(".fbcdn.net")
                    || hl.equals("fbsbx.com") || hl.endsWith(".fbsbx.com")
                    || hl.equals("cdninstagram.com") || hl.endsWith(".cdninstagram.com")
                    || hl.equals("facebook.com") || hl.endsWith(".facebook.com");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Pure API 26-safe async downloader saving into public Downloads/Pictures/Movies with strict Meta CDN allowlist & byte cap. */
    public static void saveMediaToDownloadsAsync(Context ctx, String mediaUrl, String prefix, String ext, String mime) {
        if (ctx == null || !isAllowedMetaMediaUrl(mediaUrl)) return;
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final String fileName = FacebookSupersetHooks.sanitizeDownloadName(prefix + "_" + System.currentTimeMillis() + ext);
        final long maxBytes = (mime != null && mime.startsWith("image/")) ? MAX_IMAGE_DOWNLOAD_BYTES : MAX_VIDEO_DOWNLOAD_BYTES;
        FacebookLogger.recordHit("native_media_download");
        MAIN.post(() -> Toast.makeText(app,
                FacebookI18n.t("Đang tải xuống " + fileName + "...", "Downloading " + fileName + "..."),
                Toast.LENGTH_SHORT).show());
        DL_EXEC.execute(() -> {
            boolean ok = false;
            HttpURLConnection conn = null;
            try {
                String currentUrl = mediaUrl;
                for (int hop = 0; hop <= MAX_REDIRECT_HOPS; hop++) {
                    if (!isAllowedMetaMediaUrl(currentUrl)) break;
                    if (conn != null) conn.disconnect();
                    conn = (HttpURLConnection) new URL(currentUrl).openConnection();
                    conn.setConnectTimeout(15_000);
                    conn.setReadTimeout(30_000);
                    conn.setInstanceFollowRedirects(false);
                    int code = conn.getResponseCode();
                    if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                        String loc = conn.getHeaderField("Location");
                        if (loc == null || loc.isEmpty()) break;
                        currentUrl = new URL(new URL(currentUrl), loc).toString();
                        continue;
                    }
                    if (code >= 200 && code < 300) {
                        long cl = conn.getContentLengthLong();
                        if (cl > maxBytes) break;
                        try (InputStream in = conn.getInputStream()) {
                            ok = writeStreamToPublicMedia(app, in, fileName, mime, maxBytes);
                        }
                    }
                    break;
                }
            } catch (Throwable ignored) {
                ok = false;
            } finally {
                if (conn != null) conn.disconnect();
            }
            final boolean done = ok;
            MAIN.post(() -> Toast.makeText(app,
                    done
                            ? FacebookI18n.t("Đã lưu " + fileName, "Saved " + fileName)
                            : FacebookI18n.t("Tải xuống thất bại", "Download failed"),
                    Toast.LENGTH_SHORT).show());
        });
    }

    private static boolean writeStreamToPublicMedia(Context ctx, InputStream in, String fileName, String mime, long maxBytes) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = ctx.getContentResolver();
            Uri collection;
            String relDir;
            if (mime != null && mime.startsWith("image/")) {
                collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
                relDir = Environment.DIRECTORY_PICTURES + "/FacebookX0R";
            } else if (mime != null && mime.startsWith("video/")) {
                collection = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
                relDir = Environment.DIRECTORY_MOVIES + "/FacebookX0R";
            } else {
                collection = Uri.parse("content://media/external/downloads");
                relDir = Environment.DIRECTORY_DOWNLOADS + "/FacebookX0R";
            }
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
            cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
            cv.put("relative_path", relDir);
            cv.put("is_pending", 1);
            Uri uri = cr.insert(collection, cv);
            if (uri == null) return false;
            boolean written = false;
            try (OutputStream out = cr.openOutputStream(uri)) {
                if (out == null) return false;
                written = copyBytesCapped(in, out, maxBytes);
            } finally {
                if (!written) {
                    try { cr.delete(uri, null, null); } catch (Throwable ignored) {}
                }
            }
            if (!written) return false;
            ContentValues done = new ContentValues();
            done.put("is_pending", 0);
            cr.update(uri, done, null, null);
            return true;
        }
        File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (dir == null) return false;
        if (!dir.exists() && !dir.mkdirs()) return false;
        File outFile = new File(dir, fileName);
        boolean written = false;
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            written = copyBytesCapped(in, fos, maxBytes);
        } finally {
            if (!written) {
                try { outFile.delete(); } catch (Throwable ignored) {}
            }
        }
        return written;
    }

    private static boolean copyBytesCapped(InputStream in, OutputStream out, long maxBytes) throws Exception {
        byte[] buf = new byte[16_384];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) >= 0) {
            total += n;
            if (total > maxBytes) return false;
            out.write(buf, 0, n);
        }
        return total > 0L;
    }

    private static String extractVideoUrlFromParams(Object params) {
        try {
            for (Field f : params.getClass().getDeclaredFields()) {
                f.setAccessible(true);
                Object v = f.get(params);
                if (v == null) continue;
                String url = extractUrlValue(v, false);
                if (url != null) return url;
                if (v.getClass().getName().contains("VideoDataSource")) {
                    for (Field df : v.getClass().getDeclaredFields()) {
                        df.setAccessible(true);
                        String inner = extractUrlValue(df.get(v), false);
                        if (inner != null) return inner;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static String extractUrlValue(Object v, boolean preferImage) {
        if (v == null) return null;
        String s = (v instanceof Uri) ? v.toString() : (v instanceof String ? (String) v : null);
        if (!isAllowedMetaMediaUrl(s)) return null;
        if (preferImage) {
            if (s.contains("fbcdn.net") || s.contains(".jpg") || s.contains(".jpeg") || s.contains(".png") || s.contains(".webp")) {
                return s;
            }
            return null;
        }
        if (s.contains(".mp4") || s.contains("video") || s.contains("fbcdn.net")) return s;
        return null;
    }

    private static String extractFirstHttpsUrl(Object obj, boolean preferImage) {
        if (obj == null) return null;
        String text = String.valueOf(obj);
        int idx = 0;
        while ((idx = text.indexOf("https://", idx)) >= 0) {
            int end = idx;
            while (end < text.length()) {
                char c = text.charAt(end);
                if (c <= 0x20 || c == '"' || c == '\'' || c == ',' || c == '}' || c == ']' || c == ')') break;
                end++;
            }
            String cand = text.substring(idx, end);
            if (extractUrlValue(cand, preferImage) != null) return cand;
            idx = end;
        }
        return null;
    }

    private static String readStringField(Object obj, String... names) {
        for (String n : names) {
            try {
                Field f = obj.getClass().getDeclaredField(n);
                f.setAccessible(true);
                Object v = f.get(obj);
                if (v instanceof String) return (String) v;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    private static boolean readBooleanField(Object obj, String... names) {
        for (String n : names) {
            try {
                Field f = obj.getClass().getDeclaredField(n);
                f.setAccessible(true);
                Object v = f.get(obj);
                if (Boolean.TRUE.equals(v)) return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private static boolean isWaveOActive(String id) {
        FacebookPatchFeature f = FacebookPatchFeature.fromId(id);
        return f != null && FacebookSettings.isFeatureActive(f);
    }
}
