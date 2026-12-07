package io.github.luckylunch6727.twitch.extension.adblock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import io.github.luckylunch6727.twitch.extension.shared.Logger;
import io.github.luckylunch6727.twitch.extension.shared.Settings;

/**
 * Values that Twitch can change at any time, so they can be updated without a new patch:
 * which player types serve playlists without ads, the GraphQL request, the ad markers and the
 * ad hosts. Read from {@code config/adblock.json} of the patch repository (or the URL in the
 * settings), cached, with built-in defaults when it cannot be read.
 */
public final class AdblockConfig {
    private static final int MAX_CONFIG_BYTES = 64 * 1024;
    private static final long MIN_REFRESH_MS = 30 * 60_000L;

    static final String DEFAULT_ACCESS_TOKEN_QUERY = "query PlaybackAccessToken_Template($login: String!, "
            + "$isLive: Boolean!, $vodID: ID!, $isVod: Boolean!, $playerType: String!, $platform: String!) {"
            + " streamPlaybackAccessToken(channelName: $login, params: {platform: $platform, "
            + "playerBackend: \"mediaplayer\", playerType: $playerType}) @include(if: $isLive) {"
            + " value signature __typename }"
            + " videoPlaybackAccessToken(id: $vodID, params: {platform: $platform, "
            + "playerBackend: \"mediaplayer\", playerType: $playerType}) @include(if: $isVod) {"
            + " value signature __typename } }";

    private static volatile AdblockConfig current;
    private static final AtomicBoolean FETCHING = new AtomicBoolean();

    public final int version;
    public final List<String> backupPlayerTypes;
    public final String backupPlatform;
    public final String gqlUrl;
    public final String gqlClientId;
    public final String accessTokenQuery;
    /** Contains {@code $channel}. */
    public final String usherUrl;
    public final Map<String, String> usherParams;
    /** Text that marks an ad in a media playlist when the segments have no titles. */
    public final List<String> adSignifiers;
    /** Title of the #EXTINF of stream segments. Segments with another title are ads. */
    public final String liveSegmentTitle;
    public final List<String> blockedHosts;
    public final long backupCacheMs;
    public final long refreshMs;
    /** Where this config came from: "built-in", "cache" or "remote". */
    public final String source;

    private AdblockConfig(JSONObject json, String source) {
        JSONObject j = json == null ? new JSONObject() : json;
        this.source = source;
        version = j.optInt("version", 1);
        backupPlayerTypes = stringList(j, "backupPlayerTypes", "embed", "popout", "autoplay", "site");
        backupPlatform = j.optString("backupPlatform", "web");
        gqlUrl = httpsOr(j.optString("gqlUrl", null), "https://gql.twitch.tv/gql");
        gqlClientId = j.optString("gqlClientId", "kimne78kx3ncx6brgo4mv6wki5h1ko");
        accessTokenQuery = j.optString("accessTokenQuery", DEFAULT_ACCESS_TOKEN_QUERY);
        String usher = j.optString("usherUrl", null);
        usherUrl = usher != null && usher.startsWith("https://") && usher.contains("$channel")
                ? usher : "https://usher.ttvnw.net/api/channel/hls/$channel.m3u8";
        usherParams = stringMap(j.optJSONObject("usherParams"));
        adSignifiers = stringList(j, "adSignifiers", "stitched-ad", "X-TV-TWITCH-AD", "twitch-ad-quartile",
                "twitch-maf-ad", "pbyp-preflight");
        liveSegmentTitle = j.optString("liveSegmentTitle", "live");
        blockedHosts = stringList(j, "blockedHosts", "edge.ads.twitch.tv");
        backupCacheMs = Math.max(60, j.optLong("backupCacheSeconds", 600)) * 1000L;
        refreshMs = Math.max(MIN_REFRESH_MS, j.optLong("refreshHours", 6) * 3_600_000L);
    }

    public static AdblockConfig get() {
        AdblockConfig config = current;
        if (config == null) {
            config = fromCache();
            current = config;
        }
        return config;
    }

    private static AdblockConfig fromCache() {
        String cached = Settings.ADBLOCK_CONFIG_CACHE.get();
        if (cached != null && !cached.isEmpty()) {
            try {
                return new AdblockConfig(new JSONObject(cached), "cache");
            } catch (Throwable t) {
                Logger.w("Adblock: cached config is broken, using the built-in config");
            }
        }
        return new AdblockConfig(null, "built-in");
    }

    /** Downloads the config if the cached one is old. Must be called on a background thread. */
    public static void refreshIfNeeded() {
        long fetchedAt = Settings.ADBLOCK_CONFIG_FETCHED_AT.get();
        if (System.currentTimeMillis() - fetchedAt < get().refreshMs) return;
        refresh();
    }

    /** Downloads the config now. Must be called on a background thread. */
    public static void refresh() {
        if (!FETCHING.compareAndSet(false, true)) return;
        try {
            // Also stops retrying a broken URL on every playlist.
            Settings.ADBLOCK_CONFIG_FETCHED_AT.set(System.currentTimeMillis());
            String url = Settings.ADBLOCK_CONFIG_URL.get().trim();
            if (url.isEmpty()) url = Settings.DEFAULT_ADBLOCK_CONFIG_URL;
            if (!url.startsWith("https://")) throw new IllegalArgumentException("not https");

            String text = download(url);
            JSONObject json = new JSONObject(text);
            AdblockConfig config = new AdblockConfig(json, "remote");
            Settings.ADBLOCK_CONFIG_CACHE.setQuietly(json.toString());
            current = config;
            AdblockLog.count(AdblockLog.CONFIG_FETCHED);
            AdblockLog.event("config updated (version " + config.version + ")");
        } catch (Throwable t) {
            AdblockLog.count(AdblockLog.CONFIG_FETCH_FAILED);
            AdblockLog.event("config download failed: " + t.getClass().getSimpleName()
                    + ", using " + get().source + " config");
        } finally {
            FETCHING.set(false);
        }
    }

    /** Forgets the downloaded config, for example after the URL was changed. */
    public static void reset() {
        Settings.ADBLOCK_CONFIG_CACHE.setQuietly("");
        Settings.ADBLOCK_CONFIG_FETCHED_AT.set(0);
        current = new AdblockConfig(null, "built-in");
    }

    String describe() {
        return source + ", version " + version + ", " + backupPlayerTypes.size() + " backup player types";
    }

    private static String download(String url) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(8_000);
            connection.setReadTimeout(8_000);
            connection.setInstanceFollowRedirects(true);
            int status = connection.getResponseCode();
            if (status != 200) throw new IllegalStateException("HTTP " + status);
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                byte[] buffer = new byte[8192];
                int read;
                while ((read = input.read(buffer)) != -1) {
                    output.write(buffer, 0, read);
                    if (output.size() > MAX_CONFIG_BYTES) throw new IllegalStateException("too large");
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static List<String> stringList(JSONObject json, String key, String... defaults) {
        JSONArray array = json.optJSONArray(key);
        if (array == null) return Collections.unmodifiableList(java.util.Arrays.asList(defaults));
        List<String> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            String value = array.optString(i, "").trim();
            if (!value.isEmpty()) list.add(value);
        }
        return Collections.unmodifiableList(list);
    }

    private static Map<String, String> stringMap(JSONObject json) {
        Map<String, String> map = new LinkedHashMap<>();
        if (json == null) {
            map.put("allow_source", "true");
            map.put("allow_audio_only", "true");
            map.put("fast_bread", "true");
            map.put("player_backend", "mediaplayer");
            map.put("playlist_include_framerate", "true");
            map.put("reassignments_supported", "true");
            map.put("supported_codecs", "avc1");
            map.put("cdm", "wv");
        } else {
            for (Iterator<String> keys = json.keys(); keys.hasNext(); ) {
                String key = keys.next();
                map.put(key, json.optString(key, ""));
            }
        }
        return Collections.unmodifiableMap(map);
    }

    private static String httpsOr(String value, String fallback) {
        return value != null && value.startsWith("https://") ? value : fallback;
    }
}
