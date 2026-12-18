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
    private static final ConcurrentHashMap<String, AtomicInteger> PAUSED_SUPPRESSED_COUNTERS = new ConcurrentHashMap<>();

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
        incrementCounter(HIT_COUNTERS, key);
    }

    private static void pausedHit(String key) {
        incrementCounter(PAUSED_SUPPRESSED_COUNTERS, key);
    }

    private static void incrementCounter(ConcurrentHashMap<String, AtomicInteger> map, String key) {
        AtomicInteger c = map.get(key);
        if (c == null) {
            c = new AtomicInteger(0);
            AtomicInteger prev = map.putIfAbsent(key, c);
            if (prev != null) c = prev;
        }
        c.incrementAndGet();
    }

    public static void onMasterPauseChanged(boolean paused) {
        if (paused) {
            HIT_COUNTERS.clear();
        } else {
            PAUSED_SUPPRESSED_COUNTERS.clear();
        }
    }

    public static void clearHitCountersForTests() {
        HIT_COUNTERS.clear();
        PAUSED_SUPPRESSED_COUNTERS.clear();
    }

    public static String formatHitSummary() {
        StringBuilder sb = new StringBuilder();
        if (HIT_COUNTERS.isEmpty()) {
            sb.append("none");
        } else {
            for (java.util.Map.Entry<String, AtomicInteger> e : HIT_COUNTERS.entrySet()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(e.getKey()).append('=').append(e.getValue().get());
            }
        }
        if (!PAUSED_SUPPRESSED_COUNTERS.isEmpty()) {
            sb.append(" | suppressed_while_paused=[");
            boolean first = true;
            for (java.util.Map.Entry<String, AtomicInteger> e : PAUSED_SUPPRESSED_COUNTERS.entrySet()) {
                if (!first) sb.append(", ");
                first = false;
                sb.append(e.getKey()).append('=').append(e.getValue().get());
            }
            sb.append(']');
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

    private static boolean checkActiveAndRecord(SpotifyPatchFeature feature, String hitKey) {
        if (SpotifySettings.isMasterPaused()) {
            pausedHit(hitKey);
            return false;
        }
        boolean on = SpotifySettings.isStandaloneOrActive(feature);
        if (on) hit(hitKey);
        return on;
    }

    public static boolean isHomePullToRefreshEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.HOME_PULL_TO_REFRESH, "pull_refresh");
    }

    public static boolean isHidePremiumTabEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.HIDE_PREMIUM_TAB, "hide_premium");
    }

    public static boolean isEmptyAdQueueEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.EMPTY_ESPERANTO_AD_QUEUE, "esperanto_ads");
    }

    public static boolean isSuppressPlayerUpsellsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.SUPPRESS_PLAYER_UPSELLS, "player_upsell");
    }

    public static boolean isBlockVideoAdCachingEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.BLOCK_VIDEO_AD_CACHING, "video_ad_cache");
    }

    public static boolean isBlockPlaylistAdsTrackersEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.BLOCK_PLAYLIST_ADS_TRACKERS, "playlist_ads");
    }

    public static boolean isHideConcertsMerchEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.HIDE_CONCERTS_MERCH, "concerts_merch");
    }

    public static boolean isHideCreateTabEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.HIDE_CREATE_TAB, "create_tab");
    }

    public static boolean isDisableSmartShuffleEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.DISABLE_SMART_SHUFFLE, "smart_shuffle");
    }

    public static boolean isHideAudiobooksHeroEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.HIDE_AUDIOBOOKS_PODCAST_HERO, "audiobooks_hero");
    }

    public static boolean isDisableCanvasEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.DISABLE_CANVAS_LOOPS, "disable_canvas");
    }

    public static boolean isMuteHapticsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.MUTE_UI_HAPTICS, "mute_haptics");
    }

    public static boolean isEnhancedLyricsFlagsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.KEEP_AWAKE_ENHANCED_LYRICS, "enhanced_lyrics");
    }

    public static boolean isLabKaraokeVocalRemovalEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_KARAOKE_VOCAL_REMOVAL, "lab_karaoke");
    }

    public static boolean isLabTranscriptAndPipEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_TRANSCRIPT_VIDEO_PIP, "lab_tx_pip");
    }

    public static boolean isLabPlaybackUxEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_PLAYBACK_UX_SUITE, "lab_play_ux");
    }

    public static boolean isLabDjAndCarSignifiersEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_DJ_CAR_SIGNIFIERS, "lab_dj_car");
    }

    public static boolean isLabAutomixCrossfadeEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_AUTOMIX_CROSSFADE, "lab_automix");
    }

    public static boolean isLabMusicVideosEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_MUSIC_VIDEOS_SUITE, "lab_mv");
    }

    public static boolean isLabLyricsProEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_LYRICS_PRO_SUITE, "lab_lyrics_pro");
    }

    public static boolean isLabJamSocialEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_JAM_SOCIAL_SUITE, "lab_jam_social");
    }

    public static boolean isLabDirectChatMinichatEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_DIRECT_CHAT_MINICHAT, "lab_chat");
    }

    public static boolean isLabDjMixingAiPlaylistEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_DJ_MIXING_AI_PLAYLIST, "lab_dj_mix");
    }

    public static boolean isLabSnakePowerGesturesEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_SNAKE_POWER_GESTURES, "lab_snake");
    }

    public static boolean isLabSocialCuratorCommentsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_SOCIAL_CURATOR_COMMENTS, "lab_curator");
    }

    public static boolean isLabVisualIconsColorsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_VISUAL_ICONS_COLORS, "lab_icons");
    }

    public static boolean isLabBeatRepeatProQueueEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_BEAT_REPEAT_PRO_QUEUE, "lab_beat");
    }

    public static boolean isLabImportBlendsFiltersEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_IMPORT_BLENDS_FILTERS, "lab_import");
    }

    public static boolean isLabSmartGlassesWearEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_SMART_GLASSES_WEAR, "lab_glasses");
    }

    public static boolean isLabInternalDebugSuiteEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.LAB_INTERNAL_DEBUG_SUITE, "lab_debug");
    }

    public static boolean isEnableThirdPartyWidgetsEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.ENABLE_THIRD_PARTY_WIDGETS, "widgets");
    }

    public static boolean isZeroAdIdEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.ZERO_AD_ID_PRIVACY, "zero_ad_id");
    }

    public static boolean isBlockImagesEnabled() {
        return checkActiveAndRecord(SpotifyPatchFeature.ULTRA_LITE_IMAGE_BLOCKER, "block_images");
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
