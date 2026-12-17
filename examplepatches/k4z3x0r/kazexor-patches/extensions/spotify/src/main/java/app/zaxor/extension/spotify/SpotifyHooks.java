/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyHooks.java
// Java 8 / Android API 26+ / Zero-allocation static DEX hook bridge for all Spotify X0R bytecode patches

package app.zaxor.extension.spotify;

import android.content.Context;
import android.graphics.drawable.Drawable;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@SuppressWarnings("unused")
public final class SpotifyHooks {

    public static final String ZERO_AD_ID = "00000000-0000-0000-0000-000000000000";
    public static final int ALLOW_CAPTURE_BY_ALL = 1;

    private static final Set<Integer> HOME_PROMO_AD_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static final Set<Integer> HOME_WATCH_STORY_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static final Set<Integer> HOME_CONCERT_EVENT_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static final Set<Integer> HOME_PODCAST_HERO_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());

    private static final Set<Integer> BROWSE_PROMO_AD_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());
    private static final Set<Integer> BROWSE_WATCH_STORY_CASES = Collections.newSetFromMap(new ConcurrentHashMap<Integer, Boolean>());

    private static final ConcurrentHashMap<String, AtomicInteger> HIT_COUNTERS = new ConcurrentHashMap<>();

    static {
        // Fallback defaults from verified 9.2.8.2987 proto numbers; also overwritten dynamically at patch boot.
        registerCsv(HOME_PROMO_AD_CASES, "9,12,13,18,19,20,21,23,26,28,33,34,35,39");
        registerCsv(HOME_WATCH_STORY_CASES, "11,25,31,45");
        registerCsv(HOME_CONCERT_EVENT_CASES, "16,38");
        registerCsv(HOME_PODCAST_HERO_CASES, "43");
        registerCsv(BROWSE_PROMO_AD_CASES, "3,5,6,8,9,10,11");
        registerCsv(BROWSE_WATCH_STORY_CASES, "4");
    }

    private SpotifyHooks() {
    }

    private static void hit(String key) {
        AtomicInteger c = HIT_COUNTERS.get(key);
        if (c == null) {
            c = new AtomicInteger(0);
            AtomicInteger prev = HIT_COUNTERS.putIfAbsent(key, c);
            if (prev != null) c = prev;
        }
        c.incrementAndGet();
    }

    public static String formatHitSummary() {
        if (HIT_COUNTERS.isEmpty()) return "none";
        StringBuilder sb = new StringBuilder();
        for (java.util.Map.Entry<String, AtomicInteger> e : HIT_COUNTERS.entrySet()) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(e.getKey()).append('=').append(e.getValue().get());
        }
        return sb.toString();
    }

    private static void registerCsv(Set<Integer> target, String csv) {
        if (csv == null || csv.isEmpty()) return;
        target.clear();
        for (String part : csv.split(",")) {
            try {
                int v = Integer.parseInt(part.trim());
                if (v > 0) target.add(v);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    /** Called during boot from patch-time proto field number metadata (version-agnostic). */
    public static void configureSectionCaseMap(String spec) {
        if (spec == null || spec.isEmpty()) return;
        int eq = spec.indexOf('=');
        if (eq <= 0) return;
        String bucket = spec.substring(0, eq).trim();
        String csv = spec.substring(eq + 1).trim();
        if ("home_ads".equals(bucket)) registerCsv(HOME_PROMO_AD_CASES, csv);
        else if ("home_watch".equals(bucket)) registerCsv(HOME_WATCH_STORY_CASES, csv);
        else if ("home_concerts".equals(bucket)) registerCsv(HOME_CONCERT_EVENT_CASES, csv);
        else if ("home_podcast".equals(bucket)) registerCsv(HOME_PODCAST_HERO_CASES, csv);
        else if ("browse_ads".equals(bucket)) registerCsv(BROWSE_PROMO_AD_CASES, csv);
        else if ("browse_watch".equals(bucket)) registerCsv(BROWSE_WATCH_STORY_CASES, csv);
    }

    // ---- Remote-config & bytecode predicates ----

    public static boolean isHomePullToRefreshEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HOME_PULL_TO_REFRESH);
        if (on) hit("pull_refresh");
        return on;
    }

    public static boolean isHidePremiumTabEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_PREMIUM_TAB);
        if (on) hit("hide_premium");
        return on;
    }

    public static boolean isEmptyAdQueueEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.EMPTY_ESPERANTO_AD_QUEUE);
        if (on) hit("esperanto_ads");
        return on;
    }

    public static boolean isSuppressPlayerUpsellsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.SUPPRESS_PLAYER_UPSELLS);
        if (on) hit("player_upsell");
        return on;
    }

    public static boolean isBlockVideoAdCachingEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.BLOCK_VIDEO_AD_CACHING);
        if (on) hit("video_ad_cache");
        return on;
    }

    public static boolean isBlockPlaylistAdsTrackersEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.BLOCK_PLAYLIST_ADS_TRACKERS);
        if (on) hit("playlist_ads");
        return on;
    }

    public static boolean isHideConcertsMerchEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_CONCERTS_MERCH);
        if (on) hit("concerts_merch");
        return on;
    }

    public static boolean isHideCreateTabEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_CREATE_TAB);
        if (on) hit("create_tab");
        return on;
    }

    public static boolean isDisableSmartShuffleEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.DISABLE_SMART_SHUFFLE);
        if (on) hit("smart_shuffle");
        return on;
    }

    public static boolean isHideAudiobooksHeroEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_AUDIOBOOKS_PODCAST_HERO);
        if (on) hit("audiobooks_hero");
        return on;
    }

    public static boolean isDisableCanvasEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS);
        if (on) hit("disable_canvas");
        return on;
    }

    public static boolean isMuteHapticsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.MUTE_UI_HAPTICS);
        if (on) hit("mute_haptics");
        return on;
    }

    public static boolean isEnhancedLyricsFlagsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.KEEP_AWAKE_ENHANCED_LYRICS);
        if (on) hit("enhanced_lyrics");
        return on;
    }

    public static boolean isLabKaraokeVocalRemovalEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_KARAOKE_VOCAL_REMOVAL);
        if (on) hit("lab_karaoke");
        return on;
    }

    public static boolean isLabTranscriptAndPipEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_TRANSCRIPT_VIDEO_PIP);
        if (on) hit("lab_tx_pip");
        return on;
    }

    public static boolean isLabPlaybackUxEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_PLAYBACK_UX_SUITE);
        if (on) hit("lab_play_ux");
        return on;
    }

    public static boolean isLabDjAndCarSignifiersEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_DJ_CAR_SIGNIFIERS);
        if (on) hit("lab_dj_car");
        return on;
    }

    public static boolean isLabAutomixCrossfadeEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_AUTOMIX_CROSSFADE);
        if (on) hit("lab_automix");
        return on;
    }

    public static boolean isLabMusicVideosEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_MUSIC_VIDEOS_SUITE);
        if (on) hit("lab_mv");
        return on;
    }

    public static boolean isLabLyricsProEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_LYRICS_PRO_SUITE);
        if (on) hit("lab_lyrics_pro");
        return on;
    }

    public static boolean isLabJamSocialEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_JAM_SOCIAL_SUITE);
        if (on) hit("lab_jam_social");
        return on;
    }

    public static boolean isLabDirectChatMinichatEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_DIRECT_CHAT_MINICHAT);
        if (on) hit("lab_chat");
        return on;
    }

    public static boolean isLabDjMixingAiPlaylistEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_DJ_MIXING_AI_PLAYLIST);
        if (on) hit("lab_dj_mix");
        return on;
    }

    public static boolean isLabSnakePowerGesturesEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_SNAKE_POWER_GESTURES);
        if (on) hit("lab_snake");
        return on;
    }

    public static boolean isLabSocialCuratorCommentsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_SOCIAL_CURATOR_COMMENTS);
        if (on) hit("lab_curator");
        return on;
    }

    public static boolean isLabVisualIconsColorsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_VISUAL_ICONS_COLORS);
        if (on) hit("lab_icons");
        return on;
    }

    public static boolean isLabBeatRepeatProQueueEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_BEAT_REPEAT_PRO_QUEUE);
        if (on) hit("lab_beat");
        return on;
    }

    public static boolean isLabImportBlendsFiltersEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_IMPORT_BLENDS_FILTERS);
        if (on) hit("lab_import");
        return on;
    }

    public static boolean isLabSmartGlassesWearEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_SMART_GLASSES_WEAR);
        if (on) hit("lab_glasses");
        return on;
    }

    public static boolean isLabInternalDebugSuiteEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.LAB_INTERNAL_DEBUG_SUITE);
        if (on) hit("lab_debug");
        return on;
    }

    public static boolean isEnableThirdPartyWidgetsEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.ENABLE_THIRD_PARTY_WIDGETS);
        if (on) hit("widgets");
        return on;
    }

    public static boolean isZeroAdIdEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.ZERO_AD_ID_PRIVACY);
        if (on) hit("zero_ad_id");
        return on;
    }

    public static boolean isBlockImagesEnabled() {
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.ULTRA_LITE_IMAGE_BLOCKER);
        if (on) hit("block_images");
        return on;
    }

    public static Drawable filterImageDrawable(Drawable original) {
        if (original != null && isBlockImagesEnabled()) {
            return null;
        }
        return original;
    }

    public static boolean isAndroidAutoCallerAllowed(String callerPkg) {
        return isAndroidAutoCallerAllowed(callerPkg, false);
    }

    public static boolean isAndroidAutoCallerAllowed(String callerPkg, boolean originalAllowed) {
        if (originalAllowed) return true;
        if (callerPkg == null || !SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.ANDROID_AUTO_CAR_BRIDGE)) {
            return false;
        }
        String p = callerPkg.trim();
        boolean allowed = "com.google.android.projection.gearhead".equals(p)
                || "com.google.android.apps.auto.dhu".equals(p)
                || "com.google.android.embedded.projection".equals(p)
                || "gb.xxy.hr".equals(p)
                || "com.spotify.auto.mediatest".equals(p)
                || p.startsWith("com.google.android.gms")
                || p.startsWith("com.android.car");
        if (allowed) hit("android_auto");
        return allowed;
    }

    public static boolean shouldBlockInAppMessages(Context ctx) {
        if (ctx != null && SpotifySettings.getAppContext() == null) {
            SpotifySettings.init(ctx);
        }
        boolean on = SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.BLOCK_IN_APP_MESSAGES);
        if (on) hit("cmp_block");
        return on;
    }

    public static int resolveCapturePolicy(int requestedPolicy) {
        if (SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.FORCE_AUDIO_CAPTURE)) {
            hit("audio_capture");
            return ALLOW_CAPTURE_BY_ALL;
        }
        return requestedPolicy;
    }

    // ---- HomeStructure & BrowseStructure proto section filtering ----

    public static boolean isHomeSectionFilterActive() {
        return SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS)
                || SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES)
                || SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_CONCERTS_MERCH)
                || SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_AUDIOBOOKS_PODCAST_HERO);
    }

    public static boolean shouldHideHomeSection(int featureTypeCase) {
        if (featureTypeCase <= 0) return false;
        if (HOME_PROMO_AD_CASES.contains(featureTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS)) {
            hit("home_ads");
            return true;
        }
        if (HOME_WATCH_STORY_CASES.contains(featureTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES)) {
            hit("home_watch");
            return true;
        }
        if (HOME_CONCERT_EVENT_CASES.contains(featureTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_CONCERTS_MERCH)) {
            hit("home_concerts");
            return true;
        }
        if (HOME_PODCAST_HERO_CASES.contains(featureTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_AUDIOBOOKS_PODCAST_HERO)) {
            hit("home_podcast");
            return true;
        }
        return false;
    }

    public static boolean isBrowseSectionFilterActive() {
        return SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS)
                || SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES);
    }

    public static boolean shouldHideBrowseSection(int sectionTypeCase) {
        if (sectionTypeCase <= 0) return false;
        if (BROWSE_PROMO_AD_CASES.contains(sectionTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_HOME_BRAND_ADS_PROMOS)) {
            hit("browse_ads");
            return true;
        }
        if (BROWSE_WATCH_STORY_CASES.contains(sectionTypeCase)
                && SpotifySettings.isStandaloneOrActive(SpotifyPatchFeature.HIDE_WATCH_FEED_STORIES)) {
            hit("browse_watch");
            return true;
        }
        return false;
    }

    /**
     * Non-empty Home/Browse section fallback guard (Issue #179): if filtering promotional sections
     * would leave a non-empty Home feed completely empty (0 items), retains the original list.
     */
    public static <T> java.util.List<T> ensureNonEmptyHomeFallback(
            java.util.List<T> original,
            java.util.List<T> filtered) {
        if (original == null || original.isEmpty()) return original;
        if (filtered == null || filtered.isEmpty()) return original;
        return filtered;
    }

    public static String filterAdId(String original) {
        if (isZeroAdIdEnabled()) {
            return ZERO_AD_ID;
        }
        return original;
    }

    public static boolean filterLimitAdTracking(boolean original) {
        if (isZeroAdIdEnabled()) {
            return true;
        }
        return original;
    }
}
