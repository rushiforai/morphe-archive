/*
 * Portions derived from https://github.com/Nezumi-2711/morphe-patches & Zalo Morphe community contributors (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.extras;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.view.View;

import app.zaxor.aurora.AuroraPerformanceGovernor;

import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.Locale;

import app.zaxor.extension.zalo.buglog.Hits;
import app.zaxor.extension.zalo.buglog.Patch;
import app.zaxor.extension.zalo.buglog.ZaxorLog;
import app.zaxor.extension.zalo.settings.RestartPrompt;
import app.zaxor.extension.zalo.settings.ZaxorPrefs;
import app.zaxor.extension.zalo.shared.ZaloEnv;

/**
 * Runtime option readers and helpers for the Zaxor exclusive and upgraded patches.
 * All toggles default to ON so features work immediately after patching while remaining
 * individually switchable inside Zaxor Settings.
 */
public final class ZaxorExtras {
    private ZaxorExtras() { }

    private static final String TAG = "ZaxorExtras";

    /** Hide story views (suppresses outgoing story-view socket packets 1343 / 1356). */
    public static boolean isStoryViewsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_STORY_VIEWS);
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_STORY_VIEWS, false);
    }

    /** Force highest video quality (1080p, 8 Mbps, 60 fps) when compressing outgoing videos. */
    public static boolean isHighVideoQualityForced() {
        Context context = ZaloEnv.appContext(Patch.FORCE_HIGHEST_VIDEO_QUALITY);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY, false);
    }

    /** Opt-in Skip Video Re-Encode / near-lossless pass-through ceiling (25 Mbps, 500 MB, ultrafast). */
    public static final int SKIP_REENCODE_MAX_SIZE_BYTES = 524_288_000;
    public static final int SKIP_REENCODE_BITRATE = 25_000_000;

    public static boolean isVideoSkipReencodeEnabled() {
        Context context = ZaloEnv.appContext(Patch.FORCE_HIGHEST_VIDEO_QUALITY);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_SKIP_REENCODE, false);
    }

    /** Pure-JVM helper lifting Zalo's 100 MB transcode cap to 500 MB when Skip Re-Encode is enabled. */
    public static int videoMaxSizeLimitBytes(int original, boolean skipReencode) {
        return skipReencode ? Math.max(original, SKIP_REENCODE_MAX_SIZE_BYTES) : original;
    }

    public static int videoMaxSizeLimitBytes(int original) {
        return videoMaxSizeLimitBytes(original, isVideoSkipReencodeEnabled());
    }

    /** Pure-JVM helper for the JSON transcode {@code "maxSize"} parameter. */
    public static String videoMaxSizeLimitString(String original, boolean skipReencode) {
        return skipReencode ? String.valueOf(SKIP_REENCODE_MAX_SIZE_BYTES) : original;
    }

    public static String videoMaxSizeLimitString(String original) {
        return videoMaxSizeLimitString(original, isVideoSkipReencodeEnabled());
    }

    /** Pure-JVM helper boosting native transcode bitrate ceiling (8 Mbps high quality / 25 Mbps skip re-encode). */
    public static int videoBitrateCap(int original, boolean forceHigh, boolean skipReencode) {
        if (skipReencode) return Math.max(original, SKIP_REENCODE_BITRATE);
        if (forceHigh) return Math.max(original, 8_000_000);
        return original;
    }

    public static int videoBitrateCap(int original) {
        return outgoingBitrate(ZaloEnv.appContext(Patch.FORCE_HIGHEST_VIDEO_QUALITY), original);
    }

    private static final int[] VIDEO_LIMITS = {0, 1, 2, 3, 4, 6, 8, 12, 16, 20, 25};

    public static int[] videoLimitsMbps() {
        return VIDEO_LIMITS.clone();
    }

    public static int normalizeVideoLimit(int mbps) {
        for (int rate : VIDEO_LIMITS) if (rate == mbps) return rate;
        return 0;
    }

    // Apply only at the native encoder setter. A reused config must not retain a previous cap.
    static int outgoingBitrate(Context context, int original) {
        if (context == null || original <= 0 || ZaxorPrefs.isMasterPaused(context)) return original;
        int requested = videoBitrateCap(original,
            ZaxorPrefs.bool(context, ZaxorPrefs.FORCE_HIGH_VIDEO_QUALITY, false),
            ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_SKIP_REENCODE, false));
        int limit = normalizeVideoLimit(ZaxorPrefs.integer(context, ZaxorPrefs.VIDEO_LIMIT_MBPS, 0));
        boolean metered = ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_LIMIT_METERED, false) && meteredNetwork(context);
        boolean hot = ZaxorPrefs.bool(context, ZaxorPrefs.VIDEO_LIMIT_HOT, false)
            && AuroraPerformanceGovernor.queryThermalStatus(context) >= AuroraPerformanceGovernor.THERMAL_MODERATE;
        return limitOutgoingRate(requested, limit, metered, hot);
    }

    static int limitOutgoingRate(int requested, int limit, boolean metered, boolean hot) {
        int manual = limit == 0 ? requested : Math.min(requested, limit * 1_000_000);
        return metered || hot ? Math.min(manual, 2_000_000) : manual;
    }

    private static boolean meteredNetwork(Context context) {
        try {
            ConnectivityManager cm = context.getSystemService(ConnectivityManager.class);
            if (cm == null) return false;
            NetworkCapabilities caps = cm.getNetworkCapabilities(cm.getActiveNetwork());
            return caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                && !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    /** Pure-JVM helper switching encoder preset to {@code "ultrafast"} when Skip Re-Encode is enabled. */
    public static String videoPresetOverride(String original, boolean skipReencode) {
        return skipReencode ? "ultrafast" : original;
    }

    public static String videoPresetOverride(String original) {
        return videoPresetOverride(original, isVideoSkipReencodeEnabled());
    }

    /**
     * Called at the end of {@code VideoNativeCompressConfig.<init>(6x String)} and right after {@code c()} in
     * {@code g(JSONObject)} so {@code c()}'s 3 Mbps clamp cannot revert our values.
     * Upgrades resolution, bitrate, blend bitrate, FPS, and H.264 profile to 1080p / 8 Mbps / 60 fps / high
     * (or 25 Mbps / ultrafast when Skip Re-Encode mode is enabled).
     */
    public static void applyHighVideoQuality(Object config) {
        configureVideoQuality(config, isHighVideoQualityForced(), isVideoSkipReencodeEnabled(), bakedVideoConfigFields());
    }

    private static String bakedVideoConfigFields() { return ""; }

    static void configureVideoQuality(Object config, boolean forceHigh, boolean skipReencode, String binding) {
        if (config == null || (!skipReencode && !forceHigh)) return;
        try {
            Class<?> cls = config.getClass();
            String bitrate = skipReencode ? String.valueOf(SKIP_REENCODE_BITRATE) : "8000000";
            String[] names = binding.split(",", -1);
            String[] values = {"1080p", bitrate, bitrate, "60", "high", "ultrafast"};
            if (names.length != values.length) return;
            Field[] fields = new Field[skipReencode ? names.length : names.length - 1];
            for (int i = 0; i < fields.length; i++) {
                Field field = cls.getField(names[i]);
                int modifiers = field.getModifiers();
                if (field.getType() != String.class || Modifier.isStatic(modifiers)
                        || Modifier.isFinal(modifiers) || !Modifier.isPublic(field.getDeclaringClass().getModifiers())) {
                    throw new IllegalAccessException("Unexpected video config field contract");
                }
                fields[i] = field;
            }
            // A moved or incompatible field must not leave the model half-overridden.
            for (int i = 0; i < fields.length; i++) {
                fields[i].set(config, values[i]);
            }
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.FORCE_HIGHEST_VIDEO_QUALITY, TAG,
                "VideoNativeCompressConfig fields unavailable", failure);
        }
    }

    /** Hide the "other party ended the call" toast popup. */
    public static boolean isCallEndedToastHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_CALL_ENDED_TOAST);
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_CALL_ENDED_TOAST, false);
    }

    /** Filter Timeline, Stories, and Zalo Video promo push notifications. */
    public static boolean isPromoNotificationsFiltered() {
        Context context = ZaloEnv.appContext(Patch.FILTER_PROMO_NOTIFICATIONS);
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.FILTER_PROMO_NOTIFICATIONS, false);
    }

    /** Allow out-of-app notifications for Stranger Box messages (opt-in, default off). */
    public static boolean isStrangerNotificationsEnabled() {
        Context context = ZaloEnv.appContext(Patch.ENABLE_STRANGER_NOTIFICATIONS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.STRANGER_NOTIFICATIONS, false);
    }

    /** Hide zStyle conversation and zBusiness/zStyle promotions in Personal tab; default on. */
    public static boolean isZStyleBusinessHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ZSTYLE_BUSINESS, false);
    }

    public static boolean filterZStyleVisitEnabled(boolean stockEnabled) {
        return stockEnabled && !isZStyleBusinessHidden();
    }

    /** The server-rendered Personal tab cannot be filtered row by row, so fall back to the native one. */
    public static int filterTabMeFullZinstant(int stock) {
        return isZStyleBusinessHidden() ? 0 : stock;
    }

    /** Server-injected promo rows of the Personal tab (zStyle); null means none. */
    public static org.json.JSONObject filterTabMePromoSections(org.json.JSONObject sections) {
        return isZStyleBusinessHidden() ? null : sections;
    }

    /** Hide QR Wallet item in Personal tab (TabMeView); default off. */
    public static boolean isMeQrWalletHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ME_QR_WALLET, false);
    }

    /** Hide zCloud item in Personal tab (TabMeView); default off. */
    public static boolean isMeZCloudHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ME_ZCLOUD, false);
    }

    /** Hide Business Tools / zBusiness IAP rows in Personal tab (TabMeView); default off. */
    public static boolean isMeBusinessToolsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZSTYLE_AND_ZBUSINESS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ME_BUSINESS_TOOLS, false);
    }

    /** Suppress Zalo's native in-app update reminders, warning red dots, and Play Core update prompts; default on. */
    public static boolean isZaloUpdatePromptsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZALO_UPDATE_PROMPTS);
        return context == null || ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ZALO_UPDATE_PROMPTS, false);
    }

    /** Pure row-tag predicate for TabMeView cleaning (also unit-tested directly). */
    public static boolean shouldHidePersonalRowTag(String tag, String enumName,
            boolean hideZStyle, boolean hideQrWallet, boolean hideZCloud, boolean hideBusinessTools) {
        if (hideZStyle) {
            if ("tab_me_promote_ba".equals(tag) || "PROMOTE_BA".equals(enumName)) return true;
        }
        if (hideQrWallet) {
            if ("tab_me_qr_wallet".equals(tag) || "QR_WALLET".equals(enumName)) return true;
        }
        if (hideZCloud) {
            if ("tab_me_z_cloud".equals(tag) || "ZALO_CLOUD".equals(enumName)) return true;
        }
        if (hideBusinessTools) {
            if ("tab_me_business_tools".equals(tag) || "tab_me_ba_iap".equals(tag)) return true;
        }
        return false;
    }

    /** Returns true when {@code conversation} is Zalo's promotional zStyle thread and hiding is enabled. */
    public static boolean shouldHideZStyleConversation(Object conversation) {
        return shouldHideZStyleConversation(conversation, isZStyleBusinessHidden());
    }

    static boolean shouldHideZStyleConversation(Object conversation, boolean hide) {
        if (conversation == null || !hide) return false;
        try {
            Object title = conversation.getClass().getField("c").get(conversation);
            return "zStyle \u2013 Phong c\u00e1ch Zalo".equals(title) || "zStyle - Phong c\u00e1ch Zalo".equals(title);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_ZSTYLE_AND_ZBUSINESS, TAG, "Conversation.c unavailable", failure);
            return false;
        }
    }

    /**
     * Filters zBusiness ({@code tab_me_promote_ba} / {@code PROMOTE_BA}) and zStyle promotion cards out of
     * {@code TabMeView}'s item list, collapsing consecutive divider rows cleanly. Never throws.
     */
    public static void filterPersonalPromotions(ArrayList<?> rows) {
        filterPersonalPromotions(rows, isZStyleBusinessHidden(), isMeQrWalletHidden(),
            isMeZCloudHidden(), isMeBusinessToolsHidden());
    }

    static void filterPersonalPromotions(ArrayList<?> rows, boolean hideZStyle,
            boolean hideQrWallet, boolean hideZCloud, boolean hideBusinessTools) {
        if (rows == null || rows.isEmpty()) return;
        if (!hideZStyle && !hideQrWallet && !hideZCloud && !hideBusinessTools) return;
        try {
            boolean previousWasDivider = false;
            for (int i = 0; i < rows.size(); ) {
                Object row = rows.get(i);
                if (isDividerRow(row)) {
                    if (previousWasDivider) {
                        rows.remove(i);
                        continue;
                    }
                    previousWasDivider = true;
                    i++;
                    continue;
                }
                if (isPersonalHiddenRow(row, hideZStyle, hideQrWallet, hideZCloud, hideBusinessTools)) {
                    rows.remove(i);
                    continue;
                }
                previousWasDivider = false;
                i++;
            }
            while (!rows.isEmpty() && isDividerRow(rows.get(rows.size() - 1))) {
                rows.remove(rows.size() - 1);
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_ZSTYLE_AND_ZBUSINESS, TAG, "Personal promotions filter failed", failure);
        }
    }

    private static boolean isDividerRow(Object row) {
        if (row == null) return false;
        Field[] fields = row.getClass().getDeclaredFields();
        int instanceFields = 0;
        boolean singleIntField = false;
        for (Field field : fields) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) continue;
            instanceFields++;
            if (field.getType() == int.class) singleIntField = true;
        }
        return instanceFields == 1 && singleIntField;
    }

    // Zinstant campaigns rotate copy independently of the app. Match a whole brand token
    // in this card payload only, including JSON-escaped Unicode and URL-encoded separators.
    private static final java.util.regex.Pattern STYLE_BRAND = java.util.regex.Pattern.compile(
            "(?i)(?<![a-z0-9])z[\\s_\\-\\p{Zs}]*style(?![a-z0-9])");

    static boolean isStylePromotion(String payload) {
        if (payload == null || payload.length() > 262144) return false;
        String decoded = payload;
        if (payload.contains("\\u") || payload.contains("%")) {
            StringBuilder out = new StringBuilder(payload.length());
            for (int i = 0; i < payload.length(); i++) {
                int digits = payload.startsWith("\\u", i) ? 4 : payload.charAt(i) == '%' ? 2 : 0;
                int start = i + (digits == 4 ? 2 : 1);
                if (digits != 0 && start + digits <= payload.length()) {
                    int code = 0;
                    for (int j = start; j < start + digits; j++) {
                        int d = Character.digit(payload.charAt(j), 16);
                        if (d < 0) { code = -1; break; }
                        code = code * 16 + d;
                    }
                    if (code >= 0) {
                        out.append((char) code);
                        i = start + digits - 1;
                        continue;
                    }
                }
                out.append(payload.charAt(i));
            }
            decoded = out.toString();
        }
        return STYLE_BRAND.matcher(decoded).find();
    }

    private static boolean isPersonalHiddenRow(Object row, boolean hideZStyle,
            boolean hideQrWallet, boolean hideZCloud, boolean hideBusinessTools) {
        if (row == null) return false;
        Class<?> cls = row.getClass();
        try {
            String tagStr = null;
            Field tagField = findField(cls, "p");
            if (tagField != null && tagField.getType() == String.class) {
                Object tag = tagField.get(row);
                if (tag instanceof String) tagStr = (String) tag;
            }
            String enumName = null;
            Object cValue = null;
            Field cField = findField(cls, "c");
            if (cField != null) {
                cValue = cField.get(row);
                if (cValue instanceof Enum) {
                    enumName = ((Enum<?>) cValue).name();
                }
            }
            if (shouldHidePersonalRowTag(tagStr, enumName, hideZStyle, hideQrWallet, hideZCloud, hideBusinessTools)) {
                return true;
            }
            if (hideZStyle && cValue != null && !(cValue instanceof String) && !(cValue instanceof Number)
                && !(cValue instanceof Boolean) && !(cValue instanceof Enum)) {
                Field bField = findField(cValue.getClass(), "b");
                Object inner = bField != null ? bField.get(cValue) : null;
                if (inner != null) {
                    for (Method m : inner.getClass().getDeclaredMethods()) {
                        if (!Modifier.isStatic(m.getModifiers()) && m.getParameterTypes().length == 0 && m.getReturnType() == JSONObject.class) {
                            m.setAccessible(true);
                            Object json = m.invoke(inner);
                            if (json != null) {
                                if (isStylePromotion(json.toString())) return true;
                            }
                            break;
                        }
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Unrecognized row shape: leave untouched.
        }
        return false;
    }

    private static Field findField(Class<?> cls, String name) {
        for (Class<?> cur = cls; cur != null && cur != Object.class; cur = cur.getSuperclass()) {
            try {
                Field f = cur.getDeclaredField(name);
                if (!Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    /** Hide floating sticker auto-suggestions while typing in chats/feed; opt-in default off. */
    public static boolean isStickerSuggestionsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_STICKER_SUGGESTIONS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_STICKER_SUGGESTIONS, false);
    }

    /** Hide video/Zalo Video shelf in Timeline feed; opt-in default off. */
    public static boolean isFeedVideoSectionHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_VIDEO_SECTION_IN_TIMELINE);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_FEED_VIDEO_SECTION, false);
    }

    /** Disable automatic video playback on Timeline/Feed (forces setting 0 = Never); opt-in default off. */
    public static boolean isVideoAutoplayDisabled() {
        if (app.zaxor.extension.zalo.settings.Studio.eco()) return true;
        Context context = ZaloEnv.appContext(Patch.DISABLE_TIMELINE_VIDEO_AUTOPLAY);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_VIDEO_AUTOPLAY, false);
    }

    /** Disable animated sticker autoplay and flying sticker popups; opt-in default off. */
    public static boolean isStickerAutoPlayDisabled() {
        if (app.zaxor.extension.zalo.settings.Studio.eco()) return true;
        Context context = ZaloEnv.appContext(Patch.DISABLE_ANIMATED_STICKER_AUTOPLAY);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_AUTOPLAY_STICKERS, false);
    }

    /** Hide the Stories bar and Story rings across Zalo; opt-in default off. */
    public static boolean isStoriesHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_STORIES_BAR);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_STORIES, false);
    }

    /** Hide the Birthday Hub, birthday red dots, and daily birthday reminder notifications; opt-in default off. */
    public static boolean isBirthdayHubHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_BIRTHDAY_HUB);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_BIRTHDAY_HUB, false);
    }

    /** Suppress promo tooltips, HD photo nags, friend-removal suggestions, and missed-call popups; opt-in default off. */
    public static boolean isChatTooltipsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_CHAT_TOOLTIPS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_CHAT_TOOLTIPS, false);
    }

    /** Block post-call quality rating dialogs and Google Play in-app review prompts; opt-in default off. */
    public static boolean isRatingPromptsBlocked() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_RATING_PROMPTS);
        if (context == null) return false;
        Hits.blockRatingPrompts();
        return ZaxorPrefs.bool(context, ZaxorPrefs.BLOCK_RATING_PROMPTS, false);
    }

    public static int filterRatingPromptFlag(int original) {
        return filterRatingPromptFlag(original, isRatingPromptsBlocked());
    }

    /** Pure helper for unit tests. */
    public static int filterRatingPromptFlag(int original, boolean blocked) {
        return blocked ? 0 : original;
    }

    /** Clean Global Search OA ads, trending autocomplete, and Game Center / Zalo Video quick access; opt-in default off. */
    public static boolean isGlobalSearchCleaned() {
        Context context = ZaloEnv.appContext(Patch.CLEAN_GLOBAL_SEARCH);
        if (context == null) return false;
        Hits.cleanGlobalSearch();
        return ZaxorPrefs.bool(context, ZaxorPrefs.CLEAN_GLOBAL_SEARCH, false);
    }

    public static int filterSearchIntFlag(int original) {
        return filterSearchIntFlag(original, isGlobalSearchCleaned());
    }

    /** Pure helper for unit tests. */
    public static int filterSearchIntFlag(int original, boolean cleaned) {
        return cleaned ? 0 : original;
    }

    public static String filterSearchTrendingJson(String original) {
        return filterSearchTrendingJson(original, isGlobalSearchCleaned());
    }

    /** Pure helper for unit tests; returns valid empty JSON array to avoid JSONException in Lq8b.b. */
    public static String filterSearchTrendingJson(String original, boolean cleaned) {
        return cleaned ? "[]" : original;
    }

    /** Hide zCloud upgrade/migration reminder sheets and Personal-tab red dots; opt-in default off. */
    public static boolean isZCloudPromptsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_ZCLOUD_PROMPTS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_ZCLOUD_PROMPTS, false);
    }

    /** Disable full-screen chat keyword effects and GIF panel auto-play; opt-in default off. */
    public static boolean isChatEffectsDisabled() {
        Context context = ZaloEnv.appContext(Patch.DISABLE_CHAT_EFFECTS);
        if (context == null) return false;
        Hits.disableChatEffects();
        boolean disabled = ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_CHAT_EFFECTS, false);
        RestartPrompt.track(ZaxorPrefs.DISABLE_CHAT_EFFECTS, disabled);
        return disabled;
    }

    public static int filterGifAutoPlayFlag(int original) {
        return filterGifAutoPlayFlag(original, isChatEffectsDisabled());
    }

    /** Pure helper for unit tests. */
    public static int filterGifAutoPlayFlag(int original, boolean disabled) {
        return disabled ? 0 : original;
    }

    /** Hide the Zalo Video sub-tab and badge inside Timeline; opt-in default off. */
    public static boolean isTimelineZVideoTabHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_TIMELINE_ZVIDEO_TAB);
        if (context == null) return false;
        Hits.hideTimelineZvideoTab();
        boolean hidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, false);
        RestartPrompt.track(ZaxorPrefs.HIDE_TIMELINE_ZVIDEO_TAB, hidden);
        return hidden;
    }

    public static int filterTimelineZVideoInt(int original) {
        return filterTimelineZVideoInt(original, isTimelineZVideoTabHidden());
    }

    /** Pure helper for unit tests. */
    public static int filterTimelineZVideoInt(int original, boolean hidden) {
        return hidden ? 0 : original;
    }

    public static boolean filterTimelineZVideoBool(boolean original) {
        return filterTimelineZVideoBool(original, isTimelineZVideoTabHidden());
    }

    /** Pure helper for unit tests. */
    public static boolean filterTimelineZVideoBool(boolean original, boolean hidden) {
        return !hidden && original;
    }

    /** Hide quick call-back buttons on missed-call rows in Messages list; opt-in default off. */
    public static boolean isChatListCallButtonHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_CHAT_LIST_CALL_BUTTON);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_CHAT_LIST_CALL_BUTTON, false);
    }

    public static int filterChatListCallButton(int original) {
        return filterChatListCallButton(original, isChatListCallButtonHidden());
    }

    /** Pure helper for unit tests. */
    public static int filterChatListCallButton(int original, boolean hidden) {
        return hidden ? 0 : original;
    }

    /** Expand client-side multi-select message limit (200) and chat photo send batch limit (100); opt-in default off. */
    public static boolean isMultiSelectLimitExpanded() {
        Context context = ZaloEnv.appContext(Patch.EXPAND_MULTI_SELECT_LIMIT);
        if (context == null) return false;
        Hits.expandMultiSelectLimit();
        boolean expanded = ZaxorPrefs.bool(context, ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, false);
        RestartPrompt.track(ZaxorPrefs.EXPAND_MULTI_SELECT_LIMIT, expanded);
        return expanded;
    }

    public static int expandMultiSelectMessages(int original) {
        return expandLimit(original, 200, isMultiSelectLimitExpanded());
    }

    public static int expandMaxPhotoChatSend(int original) {
        return expandLimit(original, 100, isMultiSelectLimitExpanded());
    }

    /** Pure helper for unit tests: raises lower limits to {@code target} without ever reducing higher values. */
    public static int expandLimit(int original, int target, boolean expanded) {
        return expanded ? Math.max(original, target) : original;
    }

    /** Unlock Zalo's native in-call volume boost popup when pressing Volume Up at max call volume; opt-in default off. */
    public static boolean isCallVolumeBoostUnlocked() {
        Context context = ZaloEnv.appContext(Patch.BOOST_CALL_VOLUME);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.BOOST_CALL_VOLUME, false);
    }

    public static int boostCallVolumeFlag(int original) {
        return boostCallVolumeFlag(original, isCallVolumeBoostUnlocked());
    }

    /** Pure helper for unit tests. */
    public static int boostCallVolumeFlag(int original, boolean unlocked) {
        return unlocked ? 1 : original;
    }

    /** Record AAC voice notes at studio 44.1 kHz / 128 kbps; opt-in default off. */
    public static boolean isHighQualityVoiceEnabled() {
        Context context = ZaloEnv.appContext(Patch.HIGH_QUALITY_VOICE_MESSAGES);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HIGH_QUALITY_VOICE, false);
    }

    public static int overrideVoiceBitRate(int original) {
        return overrideVoiceBitRate(original, isHighQualityVoiceEnabled());
    }

    /** Pure helper for unit tests: raises bitrate to 128 kbps without lowering higher server values. */
    public static int overrideVoiceBitRate(int original, boolean enabled) {
        return enabled ? Math.max(original, 128_000) : original;
    }

    public static int overrideVoiceSampleRate(int original) {
        return overrideVoiceSampleRate(original, isHighQualityVoiceEnabled());
    }

    /** Pure helper for unit tests: raises sample rate to 44.1 kHz without lowering higher server values. */
    public static int overrideVoiceSampleRate(int original, boolean enabled) {
        return enabled ? Math.max(original, 44_100) : original;
    }

    /** Skip Zalo's built-in DoH setup so Android Private DNS / AdGuard / NextDNS applies; opt-in default off. */
    public static boolean isBuiltInDohDisabled() {
        Context context = ZaloEnv.appContext(Patch.DISABLE_BUILT_IN_DOH);
        if (context == null) return false;
        boolean disabled = ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_BUILT_IN_DOH, false);
        RestartPrompt.track(ZaxorPrefs.DISABLE_BUILT_IN_DOH, disabled);
        return disabled;
    }

    /** Unlock Comm4Work conversation labels and tag manager; opt-in default off. */
    public static boolean isChatLabelsUnlocked() {
        Context context = ZaloEnv.appContext(Patch.UNLOCK_CHAT_LABELS);
        if (context == null) return false;
        Hits.unlockChatLabels();
        boolean unlocked = ZaxorPrefs.bool(context, ZaxorPrefs.UNLOCK_CHAT_LABELS, false);
        RestartPrompt.track(ZaxorPrefs.UNLOCK_CHAT_LABELS, unlocked);
        return unlocked;
    }

    public static int unlockChatLabelFilterMode(int original) {
        return unlockChatLabelFilterMode(original, isChatLabelsUnlocked());
    }

    /** Pure helper for unit tests: returns full filter mode (2) when unlocked. */
    public static int unlockChatLabelFilterMode(int original, boolean unlocked) {
        return unlocked ? 2 : original;
    }

    public static int unlockChatLabelFlag(int original) {
        return unlockChatLabelFlag(original, isChatLabelsUnlocked());
    }

    /** Pure helper for unit tests. */
    public static int unlockChatLabelFlag(int original, boolean unlocked) {
        return unlocked ? 1 : original;
    }

    /** Unlock setting & displaying custom nicknames inside group chats; opt-in default off. */
    public static boolean isGroupNicknamesEnabled() {
        Context context = ZaloEnv.appContext(Patch.ENABLE_GROUP_NICKNAMES);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.ENABLE_GROUP_NICKNAMES, false);
    }

    /** Restore MP3 profile background music flags instead of forcing zStyle RBT; opt-in default off. */
    public static boolean isProfileMusicRestored() {
        Context context = ZaloEnv.appContext(Patch.RESTORE_PROFILE_MUSIC);
        if (context == null) return false;
        Hits.restoreProfileMusic();
        return ZaxorPrefs.bool(context, ZaxorPrefs.RESTORE_PROFILE_MUSIC, false);
    }

    public static boolean restoreProfileMusicEnable(boolean original) {
        return restoreProfileMusicEnable(original, isProfileMusicRestored());
    }

    /** Pure helper for unit tests. */
    public static boolean restoreProfileMusicEnable(boolean original, boolean restored) {
        return restored || original;
    }

    public static boolean restoreProfileMusicForceRbt(boolean original) {
        return restoreProfileMusicForceRbt(original, isProfileMusicRestored());
    }

    /** Pure helper for unit tests. */
    public static boolean restoreProfileMusicForceRbt(boolean original, boolean restored) {
        return !restored && original;
    }

    /** Normalizes app font scale percent to Zalo's 7 discrete scale stops (0 = default, else 89..160). */
    public static int normalizeAppFontScalePercent(int percent) {
        if (percent == 89 || percent == 100 || percent == 110 || percent == 121
                || percent == 133 || percent == 146 || percent == 160) {
            return percent;
        }
        return 0;
    }

    /** Pure helper converting a normalized scale preset percent into a float multiplier (or 0f for stock). */
    public static float customAppFontScaleForPercent(int percent) {
        int clean = normalizeAppFontScalePercent(percent);
        return clean == 0 ? 0f : (clean / 100f);
    }

    /** Returns the custom font scale multiplier (0.89f..1.60f) or 0f to fall through to Zalo's stock ratio. */
    public static float customAppFontScaleOrZero() {
        Context context = ZaloEnv.appContext(Patch.CUSTOM_APP_FONT_SCALE);
        if (context == null) return 0f;
        int pct = normalizeAppFontScalePercent(ZaxorPrefs.integer(context, ZaxorPrefs.APP_FONT_SCALE_PERCENT, 0));
        RestartPrompt.track(ZaxorPrefs.APP_FONT_SCALE_PERCENT, pct);
        return customAppFontScaleForPercent(pct);
    }

    /** Block passive startup/gallery GPS location, CPU/RAM trackers, and social data sharing; opt-in default off. */
    public static boolean isBackgroundTrackersBlocked() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_BACKGROUND_TRACKERS);
        if (context == null) return false;
        Hits.blockBackgroundTrackers();
        boolean blocked = ZaxorPrefs.bool(context, ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, false);
        RestartPrompt.track(ZaxorPrefs.BLOCK_BACKGROUND_TRACKERS, blocked);
        return blocked;
    }

    public static int filterBackgroundTrackerFlag(int original) {
        return filterBackgroundTrackerFlag(original, isBackgroundTrackersBlocked());
    }

    /** Pure helper for unit tests. */
    public static int filterBackgroundTrackerFlag(int original, boolean blocked) {
        return blocked ? 0 : original;
    }

    /** Uncheck auto-sharing avatar, cover, and bio edits to Timeline feed by default; opt-in default off. */
    public static boolean isAutoShareProfileDisabled() {
        Context context = ZaloEnv.appContext(Patch.DISABLE_AUTO_SHARE_PROFILE_UPDATES);
        if (context == null) return false;
        Hits.disableAutoShareProfileUpdates();
        return ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_AUTO_SHARE_PROFILE, false);
    }

    public static int filterAutoShareProfileFlag(int original) {
        return filterAutoShareProfileFlag(original, isAutoShareProfileDisabled());
    }

    /** Pure helper for unit tests. */
    public static int filterAutoShareProfileFlag(int original, boolean disabled) {
        return disabled ? 0 : original;
    }

    /** Disable Timeline background video precaching and stop Timeline auto-reloading to top; opt-in default off. */
    public static boolean isTimelinePrecacheReloadDisabled() {
        if (app.zaxor.extension.zalo.settings.Studio.eco()) return true;
        Context context = ZaloEnv.appContext(Patch.DISABLE_TIMELINE_PRECACHE_AND_RELOAD);
        if (context == null) return false;
        Hits.disableTimelinePrecacheAndReload();
        boolean disabled = ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, false);
        RestartPrompt.track(ZaxorPrefs.DISABLE_TIMELINE_PRECACHE_RELOAD, disabled);
        return disabled;
    }

    public static int filterTimelinePrecacheFlag(int original) {
        return filterTimelinePrecacheFlag(original, isTimelinePrecacheReloadDisabled());
    }

    /** Pure helper for unit tests. */
    public static int filterTimelinePrecacheFlag(int original, boolean disabled) {
        return disabled ? 0 : original;
    }

    /** Unlock video call rotation & beauty filter and suppress post-call RBT upsell banner; opt-in default off. */
    public static boolean isVideoCallsEnhanced() {
        Context context = ZaloEnv.appContext(Patch.ENHANCE_VIDEO_CALLS);
        if (context == null) return false;
        Hits.enhanceVideoCalls();
        boolean enhanced = ZaxorPrefs.bool(context, ZaxorPrefs.ENHANCE_VIDEO_CALLS, false);
        RestartPrompt.track(ZaxorPrefs.ENHANCE_VIDEO_CALLS, enhanced);
        return enhanced;
    }

    public static int enableVideoCallFeature(int original) {
        return enableVideoCallFeature(original, isVideoCallsEnhanced());
    }

    /** Pure helper for unit tests. */
    public static int enableVideoCallFeature(int original, boolean enhanced) {
        return enhanced ? 1 : original;
    }

    /** Video Filter V2 engine checks {@code features@voip@display_videocall_filter == 2}. */
    public static int enableVideoCallFilterV2(int original) {
        return enableVideoCallFilterV2(original, isVideoCallsEnhanced());
    }

    /** Pure helper for unit tests. */
    public static int enableVideoCallFilterV2(int original, boolean enhanced) {
        return enhanced ? 2 : original;
    }

    public static int disableCallRbtFinishBanner(int original) {
        return disableCallRbtFinishBanner(original, isVideoCallsEnhanced());
    }

    /** Pure helper for unit tests. */
    public static int disableCallRbtFinishBanner(int original, boolean enhanced) {
        return enhanced ? 0 : original;
    }

    /** Unlock hiding My Cloud behind PIN and extra OA/stranger pinning gates; opt-in default off. */
    public static boolean isMyCloudHideAndPinningUnlocked() {
        Context context = ZaloEnv.appContext(Patch.UNLOCK_MY_CLOUD_HIDE_AND_PINNING);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.UNLOCK_MY_CLOUD_PINNING, false);
    }

    public static int unlockMyCloudHideAndPinFlag(int original) {
        return unlockMyCloudHideAndPinFlag(original, isMyCloudHideAndPinningUnlocked());
    }

    /** Pure helper for unit tests. */
    public static int unlockMyCloudHideAndPinFlag(int original, boolean unlocked) {
        return unlocked ? 1 : original;
    }

    /** Raises {@code maxPinOther} to at least 10 without downgrading higher server caps (0..50). */
    public static int unlockMyCloudMaxPinOther(int original) {
        return unlockMyCloudMaxPinOther(original, isMyCloudHideAndPinningUnlocked());
    }

    /** Pure helper for unit tests. */
    public static int unlockMyCloudMaxPinOther(int original, boolean unlocked) {
        return unlocked ? Math.max(original, 10) : original;
    }

    /** Unlock End-to-End Encryption entry points for groups and stranger conversations; opt-in default off. */
    public static boolean isE2eeEverywhereEnabled() {
        Context context = ZaloEnv.appContext(Patch.ENABLE_E2EE_EVERYWHERE);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.ENABLE_E2EE_EVERYWHERE, false);
    }

    public static boolean overrideE2eeGate(boolean original) {
        return overrideE2eeGate(original, isE2eeEverywhereEnabled());
    }

    /** Pure helper for unit tests. */
    public static boolean overrideE2eeGate(boolean original, boolean enabled) {
        return enabled || original;
    }

    /** Allow sharing hidden/event sticker packs by clearing the is_hidden share gate; opt-in default off. */
    public static boolean isShareHiddenStickerPacksEnabled() {
        Context context = ZaloEnv.appContext(Patch.SHARE_HIDDEN_STICKER_PACKS);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.SHARE_HIDDEN_STICKER_PACKS, false);
    }

    public static int filterHiddenStickerPackFlag(int original) {
        return filterHiddenStickerPackFlag(original, isShareHiddenStickerPacksEnabled());
    }

    /** Pure helper for unit tests. */
    public static int filterHiddenStickerPackFlag(int original, boolean enabled) {
        return enabled ? 0 : original;
    }

    /** Block Zalo QoS, ad-platform, tracking log upload, and CCT telemetry endpoints; opt-in default off. */
    public static boolean isZaloTrackingEndpointsBlocked() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_ZALO_TRACKING_ENDPOINTS);
        if (context == null) return false;
        Hits.blockZaloTrackingEndpoints();
        boolean blocked = ZaxorPrefs.bool(context, ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, false);
        RestartPrompt.track(ZaxorPrefs.BLOCK_ZALO_TRACKING_ENDPOINTS, blocked);
        return blocked;
    }

    /** Pure helper identifying Zalo's pure tracking, QoS, and ad-platform ServiceMap enum names. */
    public static boolean isBlockedServiceName(String enumName) {
        if (enumName == null || enumName.isEmpty()) return false;
        return "ADS_PLATFORM".equals(enumName)
            || "CALL_HISTOGRAM".equals(enumName)
            || "QOS_TALK_S".equals(enumName)
            || "QOS_TALK_ZING_S".equals(enumName)
            || "QOS_TRK_INSTALL_ZALO_APP_S".equals(enumName)
            || "SHORT_VIDEO_LOG".equals(enumName)
            || "ZALO_LOG".equals(enumName);
    }

    /** Hooked at Zalo's ServiceMap URL lookup to return empty URL for pure telemetry/ad services. */
    public static boolean shouldBlockZaloService(Object serviceEnum) {
        if (!(serviceEnum instanceof Enum)) return false;
        if (!isBlockedServiceName(((Enum<?>) serviceEnum).name())) return false;
        return isZaloTrackingEndpointsBlocked();
    }

    /** Pure helper matching Zalo's tracking, QoS, and ad API endpoint paths. */
    public static boolean isBlockedApiUrl(String url) {
        if (url == null || url.isEmpty()) return false;
        String lower = url.toLowerCase(java.util.Locale.ROOT);
        return lower.contains("/api/qos/")
            || lower.contains("/zpads/")
            || lower.contains("/group/ads")
            || lower.contains("/zalocloudqos")
            || lower.endsWith("/tracking")
            || lower.contains("/tracking?")
            || lower.contains("/tracking/");
    }

    public static String filterZaloApiUrl(String original) {
        return filterZaloApiUrl(original, isZaloTrackingEndpointsBlocked());
    }

    /** Pure helper for unit tests. */
    public static String filterZaloApiUrl(String original, boolean blocked) {
        if (blocked && isBlockedApiUrl(original)) return "";
        return original;
    }

    /** Stop Stories from auto-advancing to the next item when the timer ends; opt-in default off. */
    public static boolean isHoldStoriesAtEndEnabled() {
        Context context = ZaloEnv.appContext(Patch.HOLD_STORIES_AT_END);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.HOLD_STORIES_AT_END, false);
    }

    /** Reveal Zalo's hidden Dev Tools section inside Settings > About Zalo; opt-in default off. */
    public static boolean isDevToolsMenuRestored() {
        Context context = ZaloEnv.appContext(Patch.RESTORE_DEV_TOOLS_MENU);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RESTORE_DEV_TOOLS_MENU, false);
    }

    private static final String[] DEV_TOOLS_LIVE_IDS = {
        "sv_all_dev_tools",
        "rl_dev_tools_switch",
        "tv_dev_tools",
        "dev_tools_separator_item",
        "btn_disable_dev_tools",
        "ll_zalo_video_tools"
    };

    private static final String[] DEV_TOOLS_STRIPPED_IDS = {
        "ll_autodownload_tools",
        "ll_backuprestore_tools",
        "ll_call_tools",
        "ll_chat_tools",
        "ll_core_tools",
        "ll_platform_tools",
        "ll_social_tools",
        "ll_storage_tools",
        "ll_zalo_cloud_tools",
        "ll_zpf_tools"
    };

    /**
     * Hooked on the inflated-view return of {@code AboutView.W6(...)}: reveals Zalo's working
     * internal Dev Tools controls, wires {@code AboutView} as their click listener, and keeps
     * release-stripped no-op rows hidden so users never tap dead controls.
     */
    public static void applyDevToolsMenu(Object aboutView, View root) {
        try {
            if (root == null || !isDevToolsMenuRestored()) return;
            Context context = root.getContext();
            if (context == null) return;
            String pkg = context.getPackageName();
            View.OnClickListener listener = aboutView instanceof View.OnClickListener
                ? (View.OnClickListener) aboutView : null;
            for (String idName : DEV_TOOLS_LIVE_IDS) {
                int id = context.getResources().getIdentifier(idName, "id", pkg);
                if (id == 0) continue;
                View v = root.findViewById(id);
                if (v != null) {
                    v.setVisibility(View.VISIBLE);
                    v.setEnabled(true);
                    if (listener != null && ("btn_disable_dev_tools".equals(idName) || "ll_zalo_video_tools".equals(idName))) {
                        v.setOnClickListener(listener);
                    }
                }
            }
            for (String idName : DEV_TOOLS_STRIPPED_IDS) {
                int id = context.getResources().getIdentifier(idName, "id", pkg);
                if (id == 0) continue;
                View v = root.findViewById(id);
                if (v != null) {
                    v.setVisibility(View.GONE);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.RESTORE_DEV_TOOLS_MENU, "ZaxorExtras", "applyDevToolsMenu failed", failure);
        }
    }

    /** Hide red notification dots and "N" badges on Discovery / bottom navigation tabs; opt-in default off. */
    public static boolean isDiscoveryRedDotsHidden() {
        Context context = ZaloEnv.appContext(Patch.HIDE_DISCOVERY_RED_DOTS);
        if (context == null) return false;
        boolean hidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, false);
        RestartPrompt.track(ZaxorPrefs.HIDE_DISCOVERY_RED_DOTS, hidden);
        return hidden;
    }

    /** Hooked on CustomMainTab's {@code discovery_reddot_tabbar} Badge view. */
    public static void hideDiscoveryBadgeDot(View badge) {
        try {
            if (badge == null) return;
            if (isDiscoveryRedDotsHidden()) {
                badge.setVisibility(View.GONE);
                badge.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
                    if (v.getVisibility() != View.GONE && isDiscoveryRedDotsHidden()) {
                        v.post(() -> {
                            if (v.getVisibility() != View.GONE && isDiscoveryRedDotsHidden()) {
                                v.setVisibility(View.GONE);
                            }
                        });
                    }
                });
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_DISCOVERY_RED_DOTS, "ZaxorExtras", "hideDiscoveryBadgeDot failed", failure);
        }
    }

    /**
     * Hooked at {@code CustomMainTab.b(View)} before returning a tab's {@code badge_dot} view:
     * hides the dot and returns {@code null} when enabled so callers (e.g. {@code h5.run()}) do
     * not immediately flip it back to {@code View.VISIBLE}.
     */
    public static View hideTabBadgeDotIfEnabled(View badge) {
        try {
            if (badge != null && isDiscoveryRedDotsHidden()) {
                badge.setVisibility(View.GONE);
                return null;
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.HIDE_DISCOVERY_RED_DOTS, "ZaxorExtras", "hideTabBadgeDotIfEnabled failed", failure);
        }
        return badge;
    }

    /** Long-press a 1:1 chat header title to open Zalo's native alias sheet; opt-in default off. */
    public static boolean isQuickRenameInChatHeaderEnabled() {
        Context context = ZaloEnv.appContext(Patch.QUICK_RENAME_IN_CHAT_HEADER);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.QUICK_RENAME_IN_CHAT_HEADER, false);
    }

    /** Hide the QR scanner button on the main top bar; opt-in default off. */
    public static boolean isTopBarQrHidden() {
        Context context = ZaloEnv.appContext(Patch.MINIMAL_TOP_BAR);
        if (context == null) return false;
        boolean hidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_TOP_BAR_QR, false);
        RestartPrompt.track(ZaxorPrefs.HIDE_TOP_BAR_QR, hidden);
        return hidden;
    }

    /** Hide the "+" (add friend / new chat / new post) button on the main top bar; opt-in default off. */
    public static boolean isTopBarPlusHidden() {
        Context context = ZaloEnv.appContext(Patch.MINIMAL_TOP_BAR);
        if (context == null) return false;
        boolean hidden = ZaxorPrefs.bool(context, ZaxorPrefs.HIDE_TOP_BAR_PLUS, false);
        RestartPrompt.track(ZaxorPrefs.HIDE_TOP_BAR_PLUS, hidden);
        return hidden;
    }

    // Baked at patch time by MinimalTopBarPatch with MainTabView's obfuscated ActionBarMenuItem fields.
    public static String bakedTopBarQrFields() { return ""; }
    public static String bakedTopBarPlusFields() { return ""; }

    private static final int MAX_PENDING_TOP_BAR_DEPTH = 8;
    private static final ThreadLocal<Deque<WeakReference<Object>>> PENDING_TOP_BAR = new ThreadLocal<>();

    /** Captures MainTabView at entry before D8 can reuse p0 (Issue #22 / ART VerifyError safe). */
    public static void rememberMinimalTopBarTarget(Object mainTabView) {
        if (mainTabView == null) return;
        Deque<WeakReference<Object>> stack = PENDING_TOP_BAR.get();
        if (stack == null) {
            stack = new ArrayDeque<>(4);
            PENDING_TOP_BAR.set(stack);
        } else {
            pruneClearedTopBarRefs(stack);
        }
        while (stack.size() >= MAX_PENDING_TOP_BAR_DEPTH) {
            stack.removeFirst();
        }
        stack.addLast(new WeakReference<>(mainTabView));
    }

    /** Zero-arg exit hook paired with {@link #rememberMinimalTopBarTarget(Object)}. */
    public static void applyMinimalTopBarPending() {
        Deque<WeakReference<Object>> stack = PENDING_TOP_BAR.get();
        if (stack == null) {
            PENDING_TOP_BAR.remove();
            return;
        }
        pruneClearedTopBarRefs(stack);
        if (stack.isEmpty()) {
            PENDING_TOP_BAR.remove();
            return;
        }
        WeakReference<Object> ref = stack.pollLast();
        pruneClearedTopBarRefs(stack);
        if (stack.isEmpty()) {
            PENDING_TOP_BAR.remove();
        }
        Object mainTabView = ref == null ? null : ref.get();
        if (mainTabView != null) {
            applyMinimalTopBar(mainTabView);
        }
    }

    private static void pruneClearedTopBarRefs(Deque<WeakReference<Object>> stack) {
        Iterator<WeakReference<Object>> it = stack.iterator();
        while (it.hasNext()) {
            WeakReference<Object> ref = it.next();
            if (ref == null || ref.get() == null) {
                it.remove();
            }
        }
    }

    private static final String[] TOP_BAR_PLUS_IDS = {
        "action_bar_plus_btn",
        "action_bar_add_friend_btn",
        "action_bar_new_chat_btn",
        "action_bar_group_call_btn",
        "action_bar_new_post_btn"
    };

    /**
     * Hooked at the end of both {@code MainTabView.n5(ActionBarMenu)} and tab-switch handler
     * {@code MainTabView.K6()} with {@code p0} ({@code MainTabView}) so hidden top-bar items stay
     * hidden across all tab transitions.
     */
    public static void applyMinimalTopBar(Object mainTabView) {
        try {
            if (mainTabView == null) return;
            boolean hideQr = isTopBarQrHidden();
            boolean hidePlus = isTopBarPlusHidden();
            if (!hideQr && !hidePlus) return;

            if (hideQr) {
                hideMenuItemFields(mainTabView, bakedTopBarQrFields());
            }
            if (hidePlus) {
                hideMenuItemFields(mainTabView, bakedTopBarPlusFields());
            }

            View actionBar = resolveActionBarView(mainTabView);
            if (actionBar == null) return;
            Context context = actionBar.getContext();
            if (context == null) return;
            String pkg = context.getPackageName();
            if (hideQr) {
                int qrId = context.getResources().getIdentifier("action_bar_qrcode", "id", pkg);
                if (qrId != 0) {
                    View qr = actionBar.findViewById(qrId);
                    if (qr != null) qr.setVisibility(View.GONE);
                }
            }
            if (hidePlus) {
                for (String name : TOP_BAR_PLUS_IDS) {
                    int id = context.getResources().getIdentifier(name, "id", pkg);
                    if (id == 0) continue;
                    View btn = actionBar.findViewById(id);
                    if (btn != null) btn.setVisibility(View.GONE);
                }
            }
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.MINIMAL_TOP_BAR, "ZaxorExtras", "applyMinimalTopBar failed", failure);
        }
    }

    private static void hideMenuItemFields(Object target, String csvFields) {
        if (csvFields == null || csvFields.isEmpty()) return;
        for (String rawName : csvFields.split(",")) {
            String fieldName = rawName.trim();
            if (fieldName.isEmpty()) continue;
            try {
                java.lang.reflect.Field f = null;
                for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                    try {
                        f = c.getDeclaredField(fieldName);
                        break;
                    } catch (NoSuchFieldException ignored) { }
                }
                if (f != null) {
                    f.setAccessible(true);
                    Object val = f.get(target);
                    if (val instanceof View) {
                        ((View) val).setVisibility(View.GONE);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException ignored) { }
        }
    }

    private static View resolveActionBarView(Object zview) {
        try {
            for (Class<?> c = zview.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (java.lang.reflect.Method m : c.getDeclaredMethods()) {
                    if (m.getParameterTypes().length == 0
                            && "com.zing.zalo.zview.actionbar.ActionBar".equals(m.getReturnType().getName())) {
                        m.setAccessible(true);
                        Object bar = m.invoke(zview);
                        if (bar instanceof View) return (View) bar;
                    }
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
        return null;
    }

    /**
     * Overrides Zalo's automatic Drive backup interval (in ms) when the user picked 1, 3, 6, or 12 hours
     * in Zaxor Settings; 0 (default) keeps Zalo's original server interval unchanged.
     */
    public static long overrideBackupInterval(long originalMillis) {
        Context context = ZaloEnv.appContext(Patch.CONFIGURABLE_BACKUP_INTERVAL);
        int hours = context == null ? 0 : ZaxorPrefs.integer(context, ZaxorPrefs.BACKUP_INTERVAL_HOURS, 0);
        if (hours == 1 || hours == 3 || hours == 6 || hours == 12) {
            return hours * 3_600_000L;
        }
        return originalMillis;
    }

    /** Returns an all-zeros AdvertisingIdClient$Info (LAT=true) without calling Google Play Services. */
    public static Object zeroAdvertisingIdInfo() {
        try {
            Class<?> infoCls = Class.forName(
                "com.google.android.gms.ads.identifier.AdvertisingIdClient$Info",
                false,
                ZaxorExtras.class.getClassLoader()
            );
            java.lang.reflect.Constructor<?> ctor = infoCls.getDeclaredConstructor(String.class, boolean.class);
            ctor.setAccessible(true);
            return ctor.newInstance("00000000-0000-0000-0000-000000000000", true);
        } catch (Throwable failure) {
            ZaxorLog.swallowedOnce(Patch.DISABLE_TELEMETRY_AD_ID, "ZaxorExtras", "zeroAdvertisingIdInfo failed", failure);
            return null;
        }
    }

    /** Unhide Zalo's hidden / maintenance-only Google Drive backup UI sections (default ON when patched; #27). */
    public static boolean isRestoreGoogleDriveBackupEnabled() {
        Context context = ZaloEnv.appContext(Patch.RESTORE_GOOGLE_DRIVE_BACKUP);
        return context != null && ZaxorPrefs.bool(context, ZaxorPrefs.RESTORE_GOOGLE_DRIVE_BACKUP, true);
    }

    /** Pure default resolver for unit tests (null preference defaults to enabled). */
    public static boolean resolveRestoreGoogleDriveBackupDefault(Boolean savedPreference) {
        return savedPreference == null || savedPreference.booleanValue();
    }

    /** Pure normalizer for custom disappearing-message TTL in seconds (0 = Zalo default, max 30d). */
    public static int normalizeCustomTtlSeconds(int seconds) {
        if (seconds <= 0) return 0;
        return Math.min(seconds, 2_592_000);
    }

    /** Custom disappearing-message timer override in seconds (0 = Zalo default). */
    public static int customDisappearingTtlSeconds() {
        Context context = ZaloEnv.appContext(Patch.CUSTOM_DISAPPEARING_TTL);
        if (context == null) return 0;
        return normalizeCustomTtlSeconds(ZaxorPrefs.integer(context, ZaxorPrefs.CUSTOM_TTL_SECONDS, 0));
    }

    /** Custom disappearing-message timer override in milliseconds (0 = Zalo default). */
    public static long customDisappearingTtlMs() {
        return customDisappearingTtlSeconds() * 1000L;
    }

    /**
     * Hooked at the non-null {@code return-wide} of Zalo's disappearing-message TTL getter:
     * overrides the outgoing timer ONLY when the chat already has disappearing messages active
     * ({@code originalMs > 0L}), leaving all normal chats ({@code 0L}) completely untouched.
     */
    public static long overrideDisappearingTtlMs(long originalMs) {
        return overrideDisappearingTtlMs(originalMs, customDisappearingTtlSeconds());
    }

    /** Pure helper for unit tests. */
    public static long overrideDisappearingTtlMs(long originalMs, int customSeconds) {
        int clamped = normalizeCustomTtlSeconds(customSeconds);
        if (originalMs <= 0L || clamped <= 0) return originalMs;
        return clamped * 1000L;
    }

    /** Returns true when root/jailbreak detection should report non-rooted. */
    public static boolean isRootDetectionDisabled() {
        Context context = ZaloEnv.appContext(Patch.BLOCK_BACKGROUND_TRACKERS);
        return context != null
                && !ZaxorPrefs.isMasterPaused(context)
                && ZaxorPrefs.bool(context, ZaxorPrefs.DISABLE_ROOT_DETECTION, true);
    }
}
