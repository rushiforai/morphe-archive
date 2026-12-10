/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketMusicSpoofer.java
// Java / Android API 26+ / Now Playing Music Caption Spoofer & Custom Song JSON Engine

package app.zaxor.extension.locket;

import android.content.Context;

/**
 * Stores and builds authentic Locket {@code musicCaptionData} JSON payloads so tapping Locket's
 * native "Now Playing" pill injects any user-chosen song title, artist, album cover URL, and
 * music provider link directly into Locket's real native {@code MusicInfo} caption card.
 */
@SuppressWarnings("unused")
public final class LocketMusicSpoofer {

    public static final String PREF_TITLE = "lp_music_spoof_title";
    public static final String PREF_ARTIST = "lp_music_spoof_artist";
    public static final String PREF_COVER = "lp_music_spoof_cover";
    public static final String PREF_CUSTOM_OVERRIDE = "lp_music_spoof_override";

    public static final String PROVIDER_SPOTIFY = "spotify";
    public static final String PROVIDER_APPLE_MUSIC = "apple_music";
    public static final String PROVIDER_YOUTUBE_MUSIC = "youtube_music";

    public static final String DEFAULT_TITLE = "Chạy Ngay Đi";
    public static final String DEFAULT_ARTIST = "Sơn Tùng M-TP";
    public static final String DEFAULT_COVER = "https://i.scdn.co/image/ab67616d0000b273c5716278abba6a103ad13aa7";

    /** Curated one-tap hit song presets: { title, artist, coverUrl }. */
    public static final String[][] PRESETS = {
            {"Chạy Ngay Đi", "Sơn Tùng M-TP", "https://i.scdn.co/image/ab67616d0000b273c5716278abba6a103ad13aa7"},
            {"Từng Quen", "Wren Evans", "https://i.scdn.co/image/ab67616d0000b2739e2f95ae77cf436017ada9cb"},
            {"nếu lúc đó", "tlinh", "https://i.scdn.co/image/ab67616d0000b273a91c10fe9472d9bd89802e5a"},
            {"An Thần", "Low G ft. Thắng", "https://i.scdn.co/image/ab67616d0000b2737569cbe3695608074d9fd389"},
            {"Pink + White", "Frank Ocean", "https://i.scdn.co/image/ab67616d0000b273c5649add07ed3720be9d5526"},
            {"Die For You", "The Weeknd", "https://i.scdn.co/image/ab67616d0000b2734718e2b124f79258be7bc452"},
            {"Glimpse of Us", "Joji", "https://i.scdn.co/image/ab67616d0000b27308596cc28b9f5b00bfe08ae7"},
            {"Lover", "Taylor Swift", "https://i.scdn.co/image/ab67616d0000b273e787cffec20aa2a396a61647"},
    };

    private LocketMusicSpoofer() {
    }

    public static boolean isFeatureActive() {
        return !LocketPatchesSettings.isPaused()
                && LocketPatchesSettings.isApplied(LocketPatchFeature.MUSIC_CAPTION_SPOOFER)
                && LocketPatchesSettings.isActive(LocketPatchFeature.MUSIC_CAPTION_SPOOFER);
    }

    /**
     * Returns {@code true} when the user explicitly chose Custom Fake Song override mode in Studio;
     * defaults to {@code false} so live Now Playing detection (YouTube Music, Spotify, SoundCloud,
     * Zing MP3, etc.) works automatically out of the box.
     */
    public static boolean isCustomOverrideEnabled() {
        return "1".equals(LocketPatchesSettings.getExtraString(PREF_CUSTOM_OVERRIDE, "0"));
    }

    public static void setCustomOverrideEnabled(Context context, boolean enabled) {
        LocketPatchesSettings.setExtraString(context, PREF_CUSTOM_OVERRIDE, enabled ? "1" : "0");
    }

    public static String buildActivePlatformUrl() {
        return LocketLiveMusicReader.buildPlatformSearchUrl(getProvider(), getTitle(), getArtist());
    }

    public static String getTitle() {
        String s = LocketPatchesSettings.getExtraString(PREF_TITLE, DEFAULT_TITLE);
        return sanitizeField(s, DEFAULT_TITLE, 72);
    }

    public static String getArtist() {
        String s = LocketPatchesSettings.getExtraString(PREF_ARTIST, DEFAULT_ARTIST);
        return sanitizeField(s, DEFAULT_ARTIST, 64);
    }

    public static String getCoverUrl() {
        String s = LocketPatchesSettings.getExtraString(PREF_COVER, DEFAULT_COVER);
        return sanitizeUrl(s, DEFAULT_COVER);
    }

    public static String getProvider() {
        return normalizeProvider(LocketPatchesSettings.getOptionString(LocketPatchOption.MUSIC_SPOOF_PROVIDER));
    }

    public static void saveTrack(Context context, String title, String artist, String coverUrl) {
        String t = sanitizeField(title, DEFAULT_TITLE, 72);
        String a = sanitizeField(artist, DEFAULT_ARTIST, 64);
        String c = sanitizeUrl(coverUrl, DEFAULT_COVER);
        LocketPatchesSettings.setExtraString(context, PREF_TITLE, t);
        LocketPatchesSettings.setExtraString(context, PREF_ARTIST, a);
        LocketPatchesSettings.setExtraString(context, PREF_COVER, c);
        LocketWaveVEngines.recordCaptionAndMusicHistory(null, a, t);
        LocketPatchesLogger.info("MusicSpoofer",
                "Saved custom track (titleLen=" + t.length() + ", artistLen=" + a.length() + ")");
        LocketNowPlayingSync.pushEffectiveMusicToJs();
    }

    public static void saveTrack(Context context, String title, String artist, String coverUrl, String provider) {
        saveTrack(context, title, artist, coverUrl);
        LocketPatchesSettings.setOptionString(context, LocketPatchOption.MUSIC_SPOOF_PROVIDER, normalizeProvider(provider));
        LocketNowPlayingSync.pushEffectiveMusicToJs();
    }

    public static String getEffectiveTitle() {
        if (LocketNowPlayingSync.isBadgeSyncEnabled()) {
            LocketNowPlayingSync.LiveTrack live = LocketNowPlayingSync.getActiveLiveTrack();
            if (live != null && live.isValid()) {
                return live.title;
            }
        }
        return getTitle();
    }

    public static String getEffectiveArtist() {
        if (LocketNowPlayingSync.isBadgeSyncEnabled()) {
            LocketNowPlayingSync.LiveTrack live = LocketNowPlayingSync.getActiveLiveTrack();
            if (live != null && live.isValid()) {
                return live.artist;
            }
        }
        return getArtist();
    }

    public static String buildActiveJson() {
        String liveJson = LocketNowPlayingSync.buildLiveTrackJsonOrNull();
        if (liveJson != null && !liveJson.isEmpty()) {
            return liveJson;
        }
        if (isFeatureActive()) {
            return buildMusicCaptionJson(getTitle(), getArtist(), getCoverUrl(), getProvider());
        }
        return "";
    }

    // =========================================================================
    // Pure-JVM helpers (unit-tested without Android runtime)
    // =========================================================================

    public static String normalizeProvider(String raw) {
        if (PROVIDER_APPLE_MUSIC.equals(raw) || PROVIDER_YOUTUBE_MUSIC.equals(raw)) {
            return raw;
        }
        return PROVIDER_SPOTIFY;
    }

    public static String sanitizeField(String raw, int maxLen) {
        return sanitizeField(raw, "", maxLen);
    }

    public static String sanitizeUrl(String raw) {
        return sanitizeUrl(raw, "");
    }

    public static String sanitizeField(String raw, String fallback, int maxLen) {
        if (raw == null) {
            return fallback;
        }
        String clean = raw.replace('\r', ' ').replace('\n', ' ').trim();
        if (clean.isEmpty()) {
            return fallback;
        }
        if (clean.length() > maxLen) {
            clean = clean.substring(0, maxLen).trim();
        }
        return clean;
    }

    public static String sanitizeUrl(String raw, String fallback) {
        if (raw == null) {
            return fallback;
        }
        String t = raw.trim();
        if (LocketLiveMusicReader.isSafeHttpsUrl(t)) {
            return t.length() > 300 ? t.substring(0, 300) : t;
        }
        return fallback;
    }

    /** Builds a schema-valid Locket {@code MusicCaptionData} JSON string for Hermes {@code JSON.parse}. */
    public static String buildMusicCaptionJson(String title, String artist, String coverUrl, String provider) {
        String t = sanitizeField(title, DEFAULT_TITLE, 72);
        String a = sanitizeField(artist, DEFAULT_ARTIST, 64);
        String c = sanitizeUrl(coverUrl, DEFAULT_COVER);
        String p = normalizeProvider(provider);

        StringBuilder sb = new StringBuilder(256);
        sb.append("{\"song_title\":\"").append(escapeJson(t)).append('"');
        sb.append(",\"artist\":\"").append(escapeJson(a)).append('"');
        sb.append(",\"icon_url\":\"").append(escapeJson(c)).append('"');
        if (PROVIDER_APPLE_MUSIC.equals(p)) {
            sb.append(",\"spotify_url\":\"https://music.apple.com\"");
            sb.append(",\"apple_music_url\":\"https://music.apple.com\"");
        } else if (PROVIDER_YOUTUBE_MUSIC.equals(p)) {
            sb.append(",\"spotify_url\":\"https://music.youtube.com\"");
        } else {
            sb.append(",\"spotify_url\":\"https://open.spotify.com\"");
        }
        sb.append('}');
        return sb.toString();
    }

    private static String escapeJson(String s) {
        StringBuilder out = new StringBuilder(s.length() + 8);
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '"') out.append("\\\"");
            else if (ch == '\\') out.append("\\\\");
            else if (ch < 0x20) out.append(' ');
            else out.append(ch);
        }
        return out.toString();
    }
}
