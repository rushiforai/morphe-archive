/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/reddit/src/main/java/app/zaxor/extension/reddit/RedditSettings.java

package app.zaxor.extension.reddit;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraI18n;

public final class RedditSettings {

    private static final String PREFS_NAME = "zaxor_reddit_prefs";
    public static final String KEY_SAFE_MODE = "rd_safe_mode";
    public static final String KEY_FLOATING_PILL = "rd_floating_pill";
    public static final String KEY_DIMMER_ALPHA = "rd_dimmer_alpha";
    public static final String KEY_MUTED_KEYWORDS = "rd_muted_keywords";
    public static final String KEY_MUTED_SUBREDDITS = "rd_muted_subreddits";
    public static final String KEY_MUTED_FLAIRS = "rd_muted_flairs";
    public static final String KEY_MUTED_DOMAINS = "rd_muted_domains";
    public static final String KEY_LOCAL_USER_TAGS = "rd_local_user_tags";
    public static final String KEY_SHARE_HOST_MODE = "rd_share_host_mode";
    public static final String KEY_BLOCK_SCREENSHOT_POPUP = "rd_block_screenshot_popup";
    public static final String KEY_INCOGNITO_CLIPBOARD = "rd_incognito_clipboard";
    public static final String KEY_AUTO_SCROLL_SPEED = "rd_auto_scroll_speed";
    public static final String KEY_HIDDEN_NAV_TABS = "rd_hidden_nav_tabs";
    public static final String KEY_LAUNCH_TAB = "rd_launch_tab";
    public static final String KEY_TEXT_SCALE_PCT = "rd_text_scale_pct";
    public static final String KEY_FEED_MEDIA_MAX_DP = "rd_feed_media_max_dp";
    public static final String KEY_PROXY_SPEC = "rd_proxy_spec";
    public static final String KEY_API_REROUTE_HOST = "rd_api_reroute_host";
    public static final String KEY_COLLAPSED_COMMENT_IDS = "rd_collapsed_comment_ids";
    public static final String KEY_READ_POST_IDS = "rd_read_post_ids";
    public static final String KEY_TRANSLATE_TARGET_LANG = "rd_translate_target_lang";

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;
    private static final Set<String> APPLIED_PATCHES = ConcurrentHashMap.newKeySet();
    private static final java.util.Map<String, Boolean> TEST_PREF_OVERRIDES = new ConcurrentHashMap<>();

    private RedditSettings() {}

    public static void init(Context context) {
        if (context == null) return;
        Context app = context.getApplicationContext();
        appContext = app != null ? app : context;
        if (prefs == null) {
            prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    public static void markApplied(String featureId) {
        if (featureId != null && !featureId.isEmpty()) {
            APPLIED_PATCHES.add(featureId);
        }
    }

    public static boolean isApplied(RedditPatchFeature feature) {
        return feature != null && APPLIED_PATCHES.contains(feature.id);
    }

    public static int getAppliedCount() {
        return APPLIED_PATCHES.size();
    }

    public static Set<String> getAppliedSnapshot() {
        return Collections.unmodifiableSet(APPLIED_PATCHES);
    }

    public static boolean isSafeMode() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_SAFE_MODE, false);
    }

    public static void setSafeMode(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_SAFE_MODE, enabled).apply();
    }

    public static boolean isFloatingPillEnabled() {
        SharedPreferences p = prefs;
        return p != null && p.getBoolean(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_FLOATING_PILL, enabled).apply();
    }

    public static boolean getFeatureEnabled(RedditPatchFeature feature) {
        if (feature == null) return false;
        SharedPreferences p = prefs;
        if (p == null) {
            Boolean override = TEST_PREF_OVERRIDES.get(feature.prefKey);
            return override != null ? override.booleanValue() : feature.defaultEnabled;
        }
        return p.getBoolean(feature.prefKey, feature.defaultEnabled);
    }

    public static void setFeatureEnabled(RedditPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        SharedPreferences p = prefs;
        if (p != null) {
            p.edit().putBoolean(feature.prefKey, enabled).apply();
        } else {
            TEST_PREF_OVERRIDES.put(feature.prefKey, Boolean.valueOf(enabled));
        }
    }

    public static boolean isActive(RedditPatchFeature feature) {
        if (feature == null || !isApplied(feature)) return false;
        if (isSafeMode() && feature != RedditPatchFeature.BIOMETRIC_APP_LOCK) return false;
        return getFeatureEnabled(feature);
    }

    public static boolean isVietnamese() {
        return AuroraI18n.isVietnamese(AuroraI18n.getActiveLanguageMode());
    }

    public static int getDimmerAlpha() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(10, Math.min(75, p.getInt(KEY_DIMMER_ALPHA, 30))) : 30;
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static String getMutedKeywordsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_KEYWORDS, "") : "";
    }

    public static void setMutedKeywordsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_KEYWORDS, spec != null ? spec : "").apply();
    }

    public static String getMutedSubredditsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_SUBREDDITS, "") : "";
    }

    public static void setMutedSubredditsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_SUBREDDITS, spec != null ? spec : "").apply();
    }

    public static String getMutedFlairsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_FLAIRS, "") : "";
    }

    public static void setMutedFlairsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_FLAIRS, spec != null ? spec : "").apply();
    }

    public static String getMutedDomainsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_MUTED_DOMAINS, "") : "";
    }

    public static void setMutedDomainsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_MUTED_DOMAINS, spec != null ? spec : "").apply();
    }

    public static String getLocalUserTagsSpec() {
        SharedPreferences p = prefs;
        return p != null ? p.getString(KEY_LOCAL_USER_TAGS, "") : "";
    }

    public static void setLocalUserTagsSpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LOCAL_USER_TAGS, spec != null ? spec : "").apply();
    }

    public static String getShareHostRewriteMode() {
        SharedPreferences p = prefs;
        String mode = p != null ? p.getString(KEY_SHARE_HOST_MODE, "off") : "off";
        return mode != null ? mode : "off";
    }

    public static void setShareHostRewriteMode(String mode) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_SHARE_HOST_MODE, mode != null ? mode : "off").apply();
    }

    public static boolean isBlockScreenshotPopupEnabled() {
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_BLOCK_SCREENSHOT_POPUP)) {
            return p.getBoolean(KEY_BLOCK_SCREENSHOT_POPUP, false);
        }
        return isActive(RedditPatchFeature.SHAKE_REPORT_SILENCER)
                || isActive(RedditPatchFeature.RECENTS_PRIVACY_VEIL);
    }

    public static void setBlockScreenshotPopupEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_BLOCK_SCREENSHOT_POPUP, enabled).apply();
    }

    public static boolean isIncognitoClipboardEnabled() {
        SharedPreferences p = prefs;
        if (p != null && p.contains(KEY_INCOGNITO_CLIPBOARD)) {
            return p.getBoolean(KEY_INCOGNITO_CLIPBOARD, false);
        }
        return isActive(RedditPatchFeature.ANONYMOUS_BROWSING_TOGGLE);
    }

    public static void setIncognitoClipboardEnabled(boolean enabled) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putBoolean(KEY_INCOGNITO_CLIPBOARD, enabled).apply();
    }

    public static int getAutoScrollSpeed() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(1, Math.min(5, p.getInt(KEY_AUTO_SCROLL_SPEED, 2))) : 2;
    }

    public static void setAutoScrollSpeed(int speed) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_AUTO_SCROLL_SPEED, Math.max(1, Math.min(5, speed))).apply();
    }

    public static String getHiddenNavTabs() {
        SharedPreferences p = prefs;
        String val = p != null ? p.getString(KEY_HIDDEN_NAV_TABS, "answers,games") : "answers,games";
        return val != null ? val : "";
    }

    public static void setHiddenNavTabs(String tabs) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_HIDDEN_NAV_TABS, tabs != null ? tabs : "").apply();
    }

    public static String getLaunchTab() {
        SharedPreferences p = prefs;
        String val = p != null ? p.getString(KEY_LAUNCH_TAB, "home") : "home";
        return val != null ? val : "home";
    }

    public static void setLaunchTab(String tab) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_LAUNCH_TAB, tab != null ? tab : "home").apply();
    }

    public static int getTextScalePct() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(75, Math.min(140, p.getInt(KEY_TEXT_SCALE_PCT, 100))) : 100;
    }

    public static void setTextScalePct(int pct) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_TEXT_SCALE_PCT, Math.max(75, Math.min(140, pct))).apply();
    }

    public static int getFeedMediaMaxDp() {
        SharedPreferences p = prefs;
        return p != null ? Math.max(0, Math.min(800, p.getInt(KEY_FEED_MEDIA_MAX_DP, 360))) : 360;
    }

    public static void setFeedMediaMaxDp(int dp) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putInt(KEY_FEED_MEDIA_MAX_DP, Math.max(0, Math.min(800, dp))).apply();
    }

    public static String getProxySpec() {
        SharedPreferences p = prefs;
        String val = p != null ? p.getString(KEY_PROXY_SPEC, "") : "";
        return val != null ? val : "";
    }

    public static void setProxySpec(String spec) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_PROXY_SPEC, spec != null ? spec.trim() : "").apply();
    }

    public static String getApiRerouteHost() {
        SharedPreferences p = prefs;
        String val = p != null ? p.getString(KEY_API_REROUTE_HOST, "") : "";
        return val != null ? val : "";
    }

    public static void setApiRerouteHost(String host) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_API_REROUTE_HOST, host != null ? host.trim() : "").apply();
    }

    public static String getTranslateTargetLang() {
        SharedPreferences p = prefs;
        String val = p != null ? p.getString(KEY_TRANSLATE_TARGET_LANG, "auto") : "auto";
        return val != null ? val : "auto";
    }

    public static void setTranslateTargetLang(String lang) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(KEY_TRANSLATE_TARGET_LANG, lang != null ? lang.trim() : "auto").apply();
    }

    public static boolean isCommentRememberedCollapsed(String commentId) {
        if (commentId == null || commentId.isEmpty()) return false;
        SharedPreferences p = prefs;
        if (p == null) return false;
        String raw = p.getString(KEY_COLLAPSED_COMMENT_IDS, "");
        return raw != null && raw.contains("|" + commentId + "|");
    }

    public static void markCommentRememberedCollapsed(String commentId, boolean collapsed) {
        if (commentId == null || commentId.isEmpty()) return;
        SharedPreferences p = prefs;
        if (p == null) return;
        String raw = p.getString(KEY_COLLAPSED_COMMENT_IDS, "");
        if (raw == null) raw = "";
        String token = "|" + commentId + "|";
        if (collapsed) {
            if (!raw.contains(token)) {
                String next = (raw.isEmpty() ? "|" : raw) + commentId + "|";
                if (next.length() > 8192) {
                    int cut = next.indexOf('|', next.length() - 6144);
                    if (cut > 0) next = next.substring(cut);
                }
                p.edit().putString(KEY_COLLAPSED_COMMENT_IDS, next).apply();
            }
        } else if (raw.contains(token)) {
            p.edit().putString(KEY_COLLAPSED_COMMENT_IDS, raw.replace(token, "|")).apply();
        }
    }

    static void clearTestState() {
        APPLIED_PATCHES.clear();
        TEST_PREF_OVERRIDES.clear();
        prefs = null;
        appContext = null;
    }
}
