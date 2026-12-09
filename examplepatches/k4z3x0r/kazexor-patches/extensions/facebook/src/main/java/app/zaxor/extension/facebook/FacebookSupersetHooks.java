// extensions/facebook/src/main/java/app/zaxor/extension/facebook/FacebookSupersetHooks.java
// Java / Android API 26+ / Wave M Superset Runtime Hooks for Facebook X0R (GPL-3.0, adapted from SysAdminDoc/HushFacebook & MorpheApp)
// Zero-stub, 100% fail-open, thread-safe, API-26 pure (no direct API 28/30/33 symbols).

package app.zaxor.extension.facebook;

import android.Manifest;
import android.app.DownloadManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.widget.AutoCompleteTextView;

import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

@SuppressWarnings("unused")
public final class FacebookSupersetHooks {

    // 1. Audience Network components
    private static final String[] AUDIENCE_NETWORK_COMPONENTS = {
            "com.facebook.ads.internal.ipc.AudienceNetworkRemoteService",
            "com.facebook.ads.internal.ipc.AudienceNetworkRemoteActivity",
            "com.facebook.ads.internal.ipc.AudienceNetworkExportedActivity",
            "com.facebook.ads.AudienceNetworkActivity",
            "com.facebook.audiencenetwork.AudienceNetworkService",
    };
    private static final Set<String> AUDIENCE_NETWORK_SET = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList(AUDIENCE_NETWORK_COMPONENTS)));

    // 2. Instant Games ad message types -> rejection codes
    private static final Map<String, String> GAME_AD_CODES;
    static {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("getinterstitialadasync", "CLIENT_UNSUPPORTED_OPERATION");
        m.put("getrewardedvideoasync", "CLIENT_UNSUPPORTED_OPERATION");
        m.put("loadadasync", "ADS_NO_FILL");
        m.put("loadbanneradasync", "ADS_NO_FILL");
        m.put("showadasync", "ADS_NOT_LOADED");
        GAME_AD_CODES = Collections.unmodifiableMap(m);
    }

    // 3. Promotional notification kinds (never blocks messages, comments, mentions, friend requests, calls, or login alerts)
    private static final Set<String> PROMO_NOTIFICATION_KINDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "TOP_TRENDING_VIDEO", "PERSONALIZED_REELS", "ONTHISDAY", "BIRTHDAY_REMINDER",
            "GROUP_HIGHLIGHTS", "GROUP_NF_HIGHLIGHTS", "PAGE_HIGHLIGHTS", "CREATOR_HIGHLIGHTS",
            "PYMK_EMAIL", "PLACE_FEED_NEARBY", "NEAR_SAVED_PLACE", "WEATHER_NOWCAST",
            "FB_REGISTRATION_REMINDER", "EVENT_INVITE", "LIVE_VIDEO"
    )));

    // 4. Carrier Flex banner keys
    private static final Set<String> CARRIER_BANNER_KEYS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "zorp_paid_mode_banner", "autoflex_paid_mode_banner", "autoflex_paid_mode_banner_b4o",
            "autoflex_banner", "freemium_models_banner", "freemium_models_fup_banner"
    )));

    // 5. Meta AI comment summary plugins
    private static final Set<String> META_AI_SUMMARY_PLUGINS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "com.facebook.feedback.comments.plugins.flyouttopcontent.genaicommentsummary.GenAICommentSummaryFlyoutTopContentPlugin",
            "com.facebook.feedback.comments.plugins.flyouttopcontent.genaideepdiveandcommentsummary.GenAIDeepDiveAndCommentSummaryFlyoutTopContentPlugin",
            "com.facebook.feed.plugins.belowufifooter.impl.inlinecommentsummarywithgenai.InlineCommentSummaryWithGenAIPlugin"
    )));

    // 6. Marketplace seller View Profile MobileConfig flag + stable spec (49154, 15)
    private static final String SELLER_VIEW_PROFILE_FLAG =
            "qe_marketplace_commerce_profile_page:contextual_view_header_enabled";
    private static final long SELLER_VIEW_PROFILE_SPEC = (49154L << 32) | 15L;

    // 7. WatchTab class name for Reels tab dot vs other tab badges
    private static final String WATCH_TAB_CLASS = "com.facebook.video.videohome.tab.WatchTab";

    // 8. Seen posts LRU cache (7-day TTL, max 4096 entries, local RAM)
    private static final long SEEN_TTL_MS = 7L * 24L * 3600L * 1000L;
    private static final int SEEN_MAX_ENTRIES = 4096;
    private static final Object SEEN_LOCK = new Object();
    private static final LinkedHashMap<String, Long> SEEN_CACHE_IDS = new LinkedHashMap<>(256, 0.75f, true);
    private static final ConcurrentHashMap<Class<?>, Method> CACHE_ID_METHOD_CACHE = new ConcurrentHashMap<>();
    private static final Method NO_METHOD_SENTINEL;

    // 9. Following feed cached FeedType constant
    private static volatile Object cachedMostRecentFeedType;

    // 10. Play Store original versionCode reflective readers (API-26 safe)
    private static final Field PKG_VERSION_CODE_FIELD;
    private static final Method PKG_LONG_VERSION_CODE_METHOD;

    // 11. Original chat media limits
    private static final long ORIGINAL_VIDEO_MAX_BYTES = 25_000_000L;
    private static final int ORIGINAL_PHOTO_MAX_BYTES = 16_000_000;

    // 12. Reel watch history seen-state runnable class cache
    private static final String SEEN_STATE_SEND_NAME = "FbShortsSeenStateMutationHelper$sendFbShortsSeenStateMutation$1";
    private static volatile Class<?> recognisedSeenSendClass;

    static {
        Method sentinel = null;
        try {
            sentinel = Object.class.getMethod("toString");
        } catch (Throwable ignored) {}
        NO_METHOD_SENTINEL = sentinel;

        Field vcField = null;
        Method lvcMethod = null;
        try {
            vcField = PackageInfo.class.getField("versionCode");
        } catch (Throwable ignored) {}
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                lvcMethod = PackageInfo.class.getMethod("getLongVersionCode");
            } catch (Throwable ignored) {}
        }
        PKG_VERSION_CODE_FIELD = vcField;
        PKG_LONG_VERSION_CODE_METHOD = lvcMethod;
    }

    private FacebookSupersetHooks() {}

    // ==================== 1. Disable Audience Network ====================

    public static void setAudienceNetworkComponentState(PackageManager pm, ComponentName comp, int state, int flags) {
        if (pm == null) return;
        int effective = state;
        try {
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DISABLE_AUDIENCE_NETWORK)
                    && comp != null
                    && state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                    && AUDIENCE_NETWORK_SET.contains(comp.getClassName())) {
                effective = PackageManager.COMPONENT_ENABLED_STATE_DEFAULT;
                FacebookLogger.recordHit("audience_network_kept_off");
            }
        } catch (Throwable ignored) {}
        pm.setComponentEnabledSetting(comp, effective, flags);
    }

    public static void keepAudienceNetworkOff(Context ctx) {
        if (ctx == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.DISABLE_AUDIENCE_NETWORK)) return;
        try {
            PackageManager pm = ctx.getPackageManager();
            String pkg = ctx.getPackageName();
            for (String cls : AUDIENCE_NETWORK_COMPONENTS) {
                try {
                    ComponentName cn = new ComponentName(pkg, cls);
                    if (pm.getComponentEnabledSetting(cn) == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                        pm.setComponentEnabledSetting(cn, PackageManager.COMPONENT_ENABLED_STATE_DEFAULT, PackageManager.DONT_KILL_APP);
                        FacebookLogger.recordHit("audience_network_reset_off");
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }

    // ==================== 2. Block Instant Games Ads ====================

    public static String heldGameAdPromise(String rawJson) {
        if (rawJson == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_INSTANT_GAMES_ADS)) {
            return null;
        }
        try {
            JSONObject obj = new JSONObject(rawJson);
            String type = obj.optString("type", "").toLowerCase(Locale.ROOT);
            if (!GAME_AD_CODES.containsKey(type)) return null;
            JSONObject content = obj.optJSONObject("content");
            String promiseId = content != null ? content.optString("promiseID", "") : obj.optString("promiseID", "");
            if (promiseId.isEmpty()) return null;
            FacebookLogger.recordHit("instant_game_ad_blocked");
            return promiseId;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static String gameAdRejectionCode(String rawJson) {
        if (rawJson == null) return "ADS_NO_FILL";
        try {
            JSONObject obj = new JSONObject(rawJson);
            String type = obj.optString("type", "").toLowerCase(Locale.ROOT);
            String code = GAME_AD_CODES.get(type);
            return code != null ? code : "ADS_NO_FILL";
        } catch (Throwable ignored) {
            return "ADS_NO_FILL";
        }
    }

    // ==================== 3. Hide Sponsored Profile Posts ====================

    /** Filled in at patch time by facebookHideSponsoredProfilePostsPatch to call GraphQLStory->sponsored_data(). */
    public static Object readStorySponsoredData(Object story) {
        return null;
    }

    public static boolean hideSponsoredProfilePost(Object unit) {
        if (unit == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SPONSORED_PROFILE_POSTS)) {
            return false;
        }
        try {
            if (!"com.facebook.graphql.model.GraphQLStory".equals(unit.getClass().getName())) return false;
            if (readStorySponsoredData(unit) != null) {
                FacebookLogger.recordHit("profile_sponsored_blocked");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ==================== 4. Block Promotional Notifications ====================

    public static boolean blockPromoNotification(String rawType) {
        if (rawType == null || rawType.isEmpty()
                || !FacebookSettings.isFeatureActive(FacebookPatchFeature.BLOCK_PROMO_NOTIFICATIONS)) {
            return false;
        }
        try {
            int colon = rawType.indexOf(':');
            String head = (colon >= 0 ? rawType.substring(0, colon) : rawType).trim().toUpperCase(Locale.ROOT);
            if (PROMO_NOTIFICATION_KINDS.contains(head)) {
                FacebookLogger.recordHit("promo_notification_blocked");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    // ==================== 5. Following Feed on Home ====================

    public static Object rewriteHomeFeedType(Object requested) {
        if (requested == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.FOLLOWING_FEED_HOME)) {
            return requested;
        }
        try {
            if (!"top_stories".equals(String.valueOf(requested))) return requested;
            Object recent = cachedMostRecentFeedType;
            if (recent != null && recent.getClass() == requested.getClass()) {
                FacebookLogger.recordHit("following_feed_home");
                return recent;
            }
            for (Field f : requested.getClass().getFields()) {
                if (!Modifier.isStatic(f.getModifiers())) continue;
                if (f.getType() != requested.getClass()) continue;
                Object val = f.get(null);
                if (val != null && "most_recent".equals(String.valueOf(val))) {
                    cachedMostRecentFeedType = val;
                    FacebookLogger.recordHit("following_feed_home");
                    return val;
                }
            }
        } catch (Throwable ignored) {}
        return requested;
    }

    // ==================== 6. Hide Seen Posts ====================

    public static void markFeedUnitSeen(Object unit) {
        if (unit == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SEEN_POSTS)) return;
        try {
            String cid = resolveCacheId(unit);
            if (cid == null || cid.isEmpty()) return;
            long now = System.currentTimeMillis();
            synchronized (SEEN_LOCK) {
                SEEN_CACHE_IDS.put(cid, now);
                if (SEEN_CACHE_IDS.size() > SEEN_MAX_ENTRIES) {
                    Iterator<Map.Entry<String, Long>> it = SEEN_CACHE_IDS.entrySet().iterator();
                    int toDrop = SEEN_CACHE_IDS.size() - SEEN_MAX_ENTRIES;
                    while (toDrop > 0 && it.hasNext()) {
                        it.next();
                        it.remove();
                        toDrop--;
                    }
                }
            }
        } catch (Throwable ignored) {}
    }

    public static boolean isSeenPostHidden(Object feedUnit) {
        if (feedUnit == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_SEEN_POSTS)) return false;
        try {
            String cid = resolveCacheId(feedUnit);
            if (cid == null || cid.isEmpty()) return false;
            long now = System.currentTimeMillis();
            synchronized (SEEN_LOCK) {
                Long ts = SEEN_CACHE_IDS.get(cid);
                if (ts == null) return false;
                if (now - ts > SEEN_TTL_MS) {
                    SEEN_CACHE_IDS.remove(cid);
                    return false;
                }
                FacebookLogger.recordHit("seen_post_hidden");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private static String resolveCacheId(Object obj) {
        Class<?> cls = obj.getClass();
        Method m = CACHE_ID_METHOD_CACHE.get(cls);
        if (m == null) {
            try {
                m = cls.getMethod("getCacheId");
            } catch (Throwable ignored) {
                m = NO_METHOD_SENTINEL;
            }
            if (m != null) CACHE_ID_METHOD_CACHE.putIfAbsent(cls, m);
        }
        if (m != null && m != NO_METHOD_SENTINEL) {
            try {
                Object res = m.invoke(obj);
                if (res instanceof String) return (String) res;
            } catch (Throwable ignored) {}
        }
        return null;
    }

    // ==================== 7. Keep Post Dates ====================

    public static boolean keepPostDateSubtitle(boolean facebookCycling) {
        if (!facebookCycling) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.KEEP_POST_DATES)) {
            FacebookLogger.recordHit("post_date_kept");
            return false;
        }
        return true;
    }

    // ==================== 8. Hide Meta AI Comment Summaries ====================

    public static boolean hideMetaAiCommentSummary(String pluginName) {
        if (pluginName == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_META_AI_COMMENT_SUMMARIES)) {
            return false;
        }
        if (META_AI_SUMMARY_PLUGINS.contains(pluginName)) {
            FacebookLogger.recordHit("meta_ai_comment_summary_hidden");
            return true;
        }
        return false;
    }

    // ==================== 9. Hide Carrier Data Banners ====================

    public static boolean hideCarrierBanner(String key) {
        if (key == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_CARRIER_BANNERS)) {
            return false;
        }
        if (CARRIER_BANNER_KEYS.contains(key)) {
            FacebookLogger.recordHit("carrier_banner_hidden");
            return true;
        }
        return false;
    }

    // ==================== 10. Hide Reel Interest Prompts ====================

    public static boolean keepReelInterestPrompt(boolean facebookValue) {
        if (!facebookValue) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_REEL_INTEREST_PROMPTS)) {
            FacebookLogger.recordHit("reel_prompt_hidden");
            return false;
        }
        return true;
    }

    // ==================== 11. Hide Chat Read Receipts ====================

    public static boolean holdChatReadReceipt() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_CHAT_READ_RECEIPTS);
        if (on) FacebookLogger.recordHit("chat_read_receipt_held");
        return on;
    }

    // ==================== 12. Hide Typing Indicator ====================

    public static boolean filterChatTypingState(boolean typing) {
        if (!typing) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TYPING_INDICATOR)) {
            FacebookLogger.recordHit("typing_indicator_blocked");
            return false;
        }
        return true;
    }

    public static boolean holdTypingRunnable() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TYPING_INDICATOR);
        if (on) FacebookLogger.recordHit("typing_indicator_blocked");
        return on;
    }

    // ==================== 13. Don't Save Search History ====================

    public static boolean skipSaveSearch(boolean facebookSkips) {
        if (facebookSkips) return true;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SAVE_SEARCH_HISTORY)) {
            FacebookLogger.recordHit("search_history_skipped");
            return true;
        }
        return false;
    }

    public static void putRecentSearch(Map<Object, Object> map, Object key, Object value) {
        if (map == null) return;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SAVE_SEARCH_HISTORY)) {
            FacebookLogger.recordHit("search_recent_skipped");
            return;
        }
        map.put(key, value);
    }

    // ==================== 14. Don't Send Reel Watch History & Shared Analytics Event Gate ====================

    public static boolean shouldDropAnalyticsEvent(String eventName) {
        if (eventName == null || eventName.isEmpty()) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SAVE_SEARCH_HISTORY)) {
            if ("profile_engagement".equals(eventName) || "fb_stories_visit_profile".equals(eventName)) {
                FacebookLogger.recordHit("search_visit_event_dropped");
                return true;
            }
        }
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.VIEW_STORIES_ANONYMOUSLY)
                && "fb_stories_visit_profile".equals(eventName)) {
            FacebookLogger.recordHit("story_visit_event_dropped");
            return true;
        }
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SEND_REEL_WATCH_HISTORY)
                && eventName.startsWith("media_playback_compound")) {
            FacebookLogger.recordHit("reel_playback_event_dropped");
            return true;
        }
        return false;
    }

    public static void executeSeenStateSend(Executor executor, Runnable send) {
        if (executor == null || send == null) return;
        try {
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SEND_REEL_WATCH_HISTORY)
                    && isSeenStateSendRunnable(send)) {
                FacebookLogger.recordHit("reel_seen_state_dropped");
                return;
            }
        } catch (Throwable ignored) {}
        executor.execute(send);
    }

    private static boolean isSeenStateSendRunnable(Runnable send) {
        Class<?> cls = send.getClass();
        if (cls == recognisedSeenSendClass) return true;
        try {
            Field f = cls.getDeclaredField("__redex_internal_original_name");
            f.setAccessible(true);
            Object val = f.get(null);
            if (val instanceof String && SEEN_STATE_SEND_NAME.equals(val)) {
                recognisedSeenSendClass = cls;
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static boolean holdReelWatchPosition() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SEND_REEL_WATCH_HISTORY);
        if (on) FacebookLogger.recordHit("reel_position_dropped");
        return on;
    }

    public static boolean holdReelViewTime() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.DONT_SEND_REEL_WATCH_HISTORY);
        if (on) FacebookLogger.recordHit("reel_view_time_dropped");
        return on;
    }

    // ==================== 15. Skip Location Prompts ====================

    public static boolean skipLocationPrompt(Object trigger) {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.SKIP_LOCATION_PROMPTS);
        if (on) FacebookLogger.recordHit("location_prompt_skipped");
        return on;
    }

    // ==================== 16. View Stories Anonymously ====================

    public static boolean blockStorySeenSend() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.VIEW_STORIES_ANONYMOUSLY);
        if (on) FacebookLogger.recordHit("story_seen_blocked");
        return on;
    }

    // ==================== 17. Original Quality Chat Media ====================

    public static byte[] originalChatPhoto(String pathOrUrl, double maxW, double maxH, String opts, Map<?, ?> extras) {
        if (pathOrUrl == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.ORIGINAL_CHAT_MEDIA)) {
            return null;
        }
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) return null;
            File file = resolveLocalJpegFile(pathOrUrl);
            if (file == null || !file.isFile()) return null;
            long len = file.length();
            if (len < 16 || len > ORIGINAL_PHOTO_MAX_BYTES) return null;
            byte[] buf = new byte[(int) len];
            try (FileInputStream fis = new FileInputStream(file)) {
                int off = 0;
                while (off < buf.length) {
                    int n = fis.read(buf, off, buf.length - off);
                    if (n < 0) return null;
                    off += n;
                }
            }
            // Verify valid JPEG SOI (0xFF 0xD8)
            if ((buf[0] & 0xFF) != 0xFF || (buf[1] & 0xFF) != 0xD8) return null;
            if (isWaveOActive("fb_upload_exif_stripper")) {
                buf = FacebookWaveOInnovationsHooks.stripExifFromJpegBytes(buf);
            }
            FacebookLogger.recordHit("chat_original_photo");
            return buf;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static int originalChatVideoSizeCmp(int stockCmp, long sizeBytes) {
        if (stockCmp < 0) return stockCmp;
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.ORIGINAL_CHAT_MEDIA)) return stockCmp;
        if (sizeBytes > 0 && sizeBytes <= ORIGINAL_VIDEO_MAX_BYTES) {
            FacebookLogger.recordHit("chat_original_video");
            return -1;
        }
        return stockCmp;
    }

    private static File resolveLocalJpegFile(String pathOrUrl) {
        String p = pathOrUrl.trim();
        if (p.startsWith("file://")) {
            Uri u = Uri.parse(p);
            p = u.getPath();
        }
        if (p == null || p.isEmpty() || p.contains("..")) return null;
        String lower = p.toLowerCase(Locale.ROOT);
        if (!lower.endsWith(".jpg") && !lower.endsWith(".jpeg")) return null;
        File f = new File(p);
        try {
            if (java.nio.file.Files.isSymbolicLink(f.toPath())) return null;
        } catch (Throwable ignored) {
            return null;
        }
        return f;
    }

    // ==================== 18. Upload Stories in HD ====================

    public static String storyUploadQuality(String facebooks) {
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.UPLOAD_STORIES_HD)) return facebooks;
        if ("high".equals(facebooks) || "raw".equals(facebooks)) return facebooks;
        FacebookLogger.recordHit("story_upload_hd");
        return "high";
    }

    // ==================== 19. Longer Music on Photo Stories ====================

    public static int photoStoryMusicLengthMs(int facebooksMs) {
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.LONGER_STORY_MUSIC)) return facebooksMs;
        if (facebooksMs >= 30_000) return facebooksMs;
        FacebookLogger.recordHit("longer_story_music");
        return 30_000;
    }

    // ==================== 20. Save Files to Downloads ====================

    public static void routeFileToDownloads(DownloadManager.Request request, Uri uri) {
        if (request == null || uri == null || !FacebookSettings.isFeatureActive(FacebookPatchFeature.SAVE_FILES_TO_DOWNLOADS)) {
            return;
        }
        try {
            if (Build.VERSION.SDK_INT < 29) {
                Context ctx = FacebookRuntime.getAppContext();
                if (ctx == null || ctx.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
                    return;
                }
            }
            String name = sanitizeDownloadName(uri.getLastPathSegment());
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, name);
            FacebookLogger.recordHit("file_saved_to_downloads");
        } catch (Throwable ignored) {}
    }

    static String sanitizeDownloadName(String segment) {
        if (segment == null || segment.trim().isEmpty()) return "facebook-file";
        String cleaned = segment.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]+", "_").trim();
        while (cleaned.startsWith(".") || cleaned.startsWith("_")) cleaned = cleaned.substring(1).trim();
        while (cleaned.endsWith(".")) cleaned = cleaned.substring(0, cleaned.length() - 1).trim();
        if (cleaned.isEmpty()) return "facebook-file";
        if (cleaned.getBytes(StandardCharsets.UTF_8).length > 180) {
            int dot = cleaned.lastIndexOf('.');
            String ext = (dot > 0 && cleaned.length() - dot <= 10) ? cleaned.substring(dot) : "";
            int extBytes = ext.getBytes(StandardCharsets.UTF_8).length;
            int maxStemBytes = Math.max(16, 180 - extBytes);
            String rawStem = dot > 0 ? cleaned.substring(0, dot) : cleaned;
            StringBuilder stem = new StringBuilder();
            int usedBytes = 0;
            int idx = 0;
            while (idx < rawStem.length()) {
                int cp = rawStem.codePointAt(idx);
                int charCount = Character.charCount(cp);
                String piece = rawStem.substring(idx, idx + charCount);
                int bLen = piece.getBytes(StandardCharsets.UTF_8).length;
                if (usedBytes + bLen > maxStemBytes) break;
                stem.append(piece);
                usedBytes += bLen;
                idx += charCount;
            }
            cleaned = (stem.length() > 0 ? stem.toString() : "facebook-file") + ext;
        }
        return cleaned;
    }

    // ==================== 21. Tag Suggestions Only After @ ====================

    public static boolean skipImplicitTagSuggestion(boolean facebookSkips, Object mentionBox) {
        if (facebookSkips) return true;
        if (!FacebookSettings.isFeatureActive(FacebookPatchFeature.TAG_SUGGESTIONS_ONLY_AT)) return false;
        try {
            if (mentionBox instanceof AutoCompleteTextView) {
                AutoCompleteTextView box = (AutoCompleteTextView) mentionBox;
                if (box.isPopupShowing()) box.dismissDropDown();
            }
            FacebookLogger.recordHit("implicit_tag_skipped");
        } catch (Throwable ignored) {}
        return true;
    }

    // ==================== 22 & 23. Hide Reels Tab Dot & Tab Badges ====================

    public static boolean clearTabBadge(Object tab) {
        if (tab == null) return false;
        try {
            String clsName = tab.getClass().getName();
            if (WATCH_TAB_CLASS.equals(clsName)) {
                if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_REELS_TAB_DOT)
                        || FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TAB_BADGES)) {
                    FacebookLogger.recordHit("reels_tab_dot_cleared");
                    return true;
                }
                return false;
            }
            if (FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TAB_BADGES)) {
                FacebookLogger.recordHit("tab_badge_cleared");
                return true;
            }
        } catch (Throwable ignored) {}
        return false;
    }

    public static int filterLauncherIconBadgeCount(int count) {
        if (count > 0 && FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TAB_BADGES)) {
            FacebookLogger.recordHit("icon_badge_cleared");
            return 0;
        }
        return count;
    }

    public static int filterProfileSwitcherCount(int count) {
        if (count > 0 && FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_TAB_BADGES)) {
            FacebookLogger.recordHit("switcher_badge_cleared");
            return 0;
        }
        return count;
    }

    // ==================== 24. Show View Profile on Marketplace Sellers ====================

    public static boolean answerSellerViewProfileByName(String name) {
        if (!SELLER_VIEW_PROFILE_FLAG.equals(name)) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.SELLER_VIEW_PROFILE)) {
            FacebookLogger.recordHit("seller_view_profile");
            return true;
        }
        return false;
    }

    public static boolean answerSellerViewProfileBySpec(double configKey, double paramKey) {
        if (configKey != 49154.0 || paramKey != 15.0) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.SELLER_VIEW_PROFILE)) {
            FacebookLogger.recordHit("seller_view_profile");
            return true;
        }
        return false;
    }

    // ==================== 25. Hide the Get Messenger Card ====================

    public static boolean hideGetMessengerCard() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.HIDE_GET_MESSENGER_CARD);
        if (on) FacebookLogger.recordHit("get_messenger_card_hidden");
        return on;
    }

    // ==================== 26. Turn Off Haptics (API 26-safe) ====================

    public static boolean performHapticFeedback(View view, int feedbackConstant) {
        if (view == null) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.TURN_OFF_HAPTICS)) {
            FacebookLogger.recordHit("haptic_blocked");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant);
    }

    public static boolean performHapticFeedback(View view, int feedbackConstant, int flags) {
        if (view == null) return false;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.TURN_OFF_HAPTICS)) {
            FacebookLogger.recordHit("haptic_blocked");
            return false;
        }
        return view.performHapticFeedback(feedbackConstant, flags);
    }

    public static void vibrateEffect(Vibrator vibrator, VibrationEffect effect) {
        if (vibrator == null) return;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.TURN_OFF_HAPTICS)) {
            FacebookLogger.recordHit("vibration_blocked");
            return;
        }
        vibrator.vibrate(effect);
    }

    /** API-26-safe bridge for Android 13+ Vibrator.vibrate(VibrationEffect, VibrationAttributes). */
    public static void vibrateEffectWithAttributes(Vibrator vibrator, VibrationEffect effect, Object attributes) {
        if (vibrator == null) return;
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.TURN_OFF_HAPTICS)) {
            FacebookLogger.recordHit("vibration_blocked");
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 && attributes != null) {
            try {
                Class<?> attrCls = Class.forName("android.os.VibrationAttributes");
                Method m = Vibrator.class.getMethod("vibrate", VibrationEffect.class, attrCls);
                m.invoke(vibrator, effect, attributes);
                return;
            } catch (Throwable ignored) {}
        }
        vibrator.vibrate(effect);
    }

    // ==================== 27. Use the Phone's Emoji ====================

    public static Typeface systemEmojiTypeface() {
        if (FacebookSettings.isFeatureActive(FacebookPatchFeature.USE_SYSTEM_EMOJI)) {
            FacebookLogger.recordHit("system_emoji_typeface");
            return Typeface.DEFAULT;
        }
        return null;
    }

    public static boolean skipRemoteEmojiUrl() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.USE_SYSTEM_EMOJI);
        if (on) FacebookLogger.recordHit("remote_emoji_skipped");
        return on;
    }

    // ==================== 28. Stop Update Prompts ====================

    public static boolean blockUpdatePrompt() {
        boolean on = FacebookSettings.isFeatureActive(FacebookPatchFeature.STOP_UPDATE_PROMPTS);
        if (on) FacebookLogger.recordHit("update_prompt_blocked");
        return on;
    }

    public static boolean blockVersionCeilingFilter(String filterName) {
        if (!"app_max_version".equals(filterName)) return false;
        return blockUpdatePrompt();
    }

    // ==================== 29. Disable Play Store Updates ====================

    /** Patched at build time to return Facebook's real integer versionCode. */
    private static int originalVersionCode() {
        return 0;
    }

    public static int getRealVersionCode(PackageInfo info) {
        if (info == null || PKG_VERSION_CODE_FIELD == null) return 0;
        try {
            int raw = PKG_VERSION_CODE_FIELD.getInt(info);
            if (raw == Integer.MAX_VALUE && FacebookHooks.isOwnPackage(info)) {
                int orig = originalVersionCode();
                if (orig > 0) return orig;
            }
            return raw;
        } catch (Throwable ignored) {
            return 0;
        }
    }

    public static long getRealLongVersionCode(PackageInfo info) {
        if (info == null) return 0L;
        try {
            if (PKG_LONG_VERSION_CODE_METHOD != null) {
                long raw = (Long) PKG_LONG_VERSION_CODE_METHOD.invoke(info);
                if ((raw & 0xFFFFFFFFL) == Integer.MAX_VALUE && FacebookHooks.isOwnPackage(info)) {
                    int orig = originalVersionCode();
                    if (orig > 0) return (raw & 0xFFFFFFFF00000000L) | (orig & 0xFFFFFFFFL);
                }
                return raw;
            }
            return getRealVersionCode(info);
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static boolean isWaveOActive(String id) {
        FacebookPatchFeature f = FacebookPatchFeature.fromId(id);
        return f != null && FacebookSettings.isFeatureActive(f);
    }
}
