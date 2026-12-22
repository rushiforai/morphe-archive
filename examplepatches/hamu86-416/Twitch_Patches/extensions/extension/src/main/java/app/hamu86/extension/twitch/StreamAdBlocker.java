package app.hamu86.extension.twitch;

import android.util.Log;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.amazonaws.ivs.net.HttpClient;
import com.amazonaws.ivs.net.TwitchAdBlockHttpClient;

/**
 * Blocks ads that Twitch inserts into live streams on the server ("stitched" ads).
 * <p>
 * How it works, based on TwitchAdSolutions vaft (MIT License):
 * <ol>
 *     <li>The player loads the master playlist of a live stream. The qualities are remembered.</li>
 *     <li>When the player asks for the playlist of a quality, a playback token for another player
 *     type ("embed", "popout", "autoplay") is requested. Those player types usually get the stream
 *     without ads. The playlist of the same quality from that stream is given to the player.</li>
 *     <li>If every backup stream has ads, the original playlist is used with the ad segments removed.
 *     The player then waits a short time instead of showing the ad.</li>
 * </ol>
 * The backup stream is used from the start, so pre-roll ads are blocked too
 * and the player never has to switch streams when an ad starts.
 */
@SuppressWarnings("unused")
public final class StreamAdBlocker {
    private static final String TAG = "TwitchAdBlock";

    /** Public client ID of the Twitch website. */
    private static final String CLIENT_ID = "kimne78kx3ncx6brgo4mv6wki5h1ko";
    private static final String GQL_URL = "https://gql.twitch.tv/gql";
    private static final String PLAYBACK_ACCESS_TOKEN_HASH =
            "ed230aa1e33e07eebb8928504583da78a5173989fadfb1ac94be06a04f3cdbe9";
    private static final String PLAYBACK_ACCESS_TOKEN_QUERY =
            "query PlaybackAccessToken($login: String!, $isLive: Boolean!, $vodID: ID!, $isVod: Boolean!, $playerType: String!, $platform: String!) {"
                    + " streamPlaybackAccessToken(channelName: $login, params: {platform: $platform, playerBackend: \"mediaplayer\", playerType: $playerType}) @include(if: $isLive) { value signature __typename }"
                    + " videoPlaybackAccessToken(id: $vodID, params: {platform: $platform, playerBackend: \"mediaplayer\", playerType: $playerType}) @include(if: $isVod) { value signature __typename }"
                    + " }";

    /** Player types tried in this order. "embed" and "popout" have source quality, "autoplay" is 360p. */
    private static final String[] BACKUP_PLAYER_TYPES = {"embed", "popout", "autoplay"};

    /** After this time no more backups are tried for one request, so the player does not time out. */
    private static final long REQUEST_DEADLINE_MS = 6_000;
    /** A player type that failed to load is not tried again for this time. */
    private static final long FAILED_TYPE_RETRY_MS = 30_000;
    private static final int TIMEOUT_MS = 4_000;
    private static final int MAX_KNOWN_PLAYLISTS = 300;

    private static final String DEVICE_ID = randomDeviceId();

    /** Media playlist url without query, to the stream it belongs to. */
    private static final Map<String, StreamInfo> STREAMS_BY_PLAYLIST = new ConcurrentHashMap<>();

    /** Media playlist url without query, to the VOD id. */
    private static final Map<String, String> VOD_PLAYLISTS = new ConcurrentHashMap<>();
    /** VOD media playlists already logged, so each is logged once. */
    private static final Map<String, Boolean> LOGGED_VOD_PLAYLISTS = new ConcurrentHashMap<>();
    /** Log line limit of logcat is about 4000 characters. */
    private static final int LOG_CHUNK = 3000;

    private StreamAdBlocker() {
    }

    public enum PlaylistType {
        NONE,
        /** usher.ttvnw.net/api/channel/hls/CHANNEL.m3u8 */
        MASTER,
        /** Playlist of one quality, from a master playlist that was seen before. */
        MEDIA,
        /** usher.ttvnw.net/vod/VIDEO_ID.m3u8 */
        VOD_MASTER,
        /** Playlist of one quality of a VOD. */
        VOD_MEDIA
    }

    private static final class StreamInfo {
        final String channel;
        final String masterUrl;
        final Map<String, HlsPlaylists.Variant> variants = new LinkedHashMap<>();
        final long created = System.currentTimeMillis();

        /** Master playlist of each backup player type. */
        final Map<String, String> backupMasters = new ConcurrentHashMap<>();
        /** Time each backup player type last failed to load. */
        final Map<String, Long> failedTypes = new ConcurrentHashMap<>();

        volatile String activeBackupType;
        volatile boolean blockingAds;

        StreamInfo(String channel, String masterUrl) {
            this.channel = channel;
            this.masterUrl = masterUrl;
        }
    }

    // region Patch entry point

    /**
     * Injection point. Called by HttpClientFactory.create() of the video player.
     */
    public static HttpClient wrapHttpClient(HttpClient client) {
        try {
            if (client == null || client instanceof TwitchAdBlockHttpClient) return client;
            return new TwitchAdBlockHttpClient(client);
        } catch (Throwable ex) {
            Log.e(TAG, "wrapHttpClient failure", ex);
            return client;
        }
    }

    // endregion

    public static PlaylistType getPlaylistType(String url) {
        if (url == null) return PlaylistType.NONE;
        String withoutQuery = stripQuery(url);
        if (!withoutQuery.endsWith(".m3u8")) return PlaylistType.NONE;

        if (withoutQuery.contains("usher.ttvnw.net/") && withoutQuery.contains("/channel/hls/")) {
            return PlaylistType.MASTER;
        }
        if (STREAMS_BY_PLAYLIST.containsKey(withoutQuery)) {
            return PlaylistType.MEDIA;
        }
        if (withoutQuery.contains("usher.ttvnw.net/vod/")) {
            return PlaylistType.VOD_MASTER;
        }
        if (VOD_PLAYLISTS.containsKey(withoutQuery)) {
            return PlaylistType.VOD_MEDIA;
        }
        return PlaylistType.NONE;
    }

    /**
     * The master playlist is returned unchanged. The qualities in it are remembered,
     * so the media playlist requests that follow can be matched to this stream.
     */
    public static String onMasterPlaylist(String url, String master) {
        try {
            String channel = channelFromUrl(url);
            if (channel == null || master == null) return master;

            pruneOldStreams();

            StreamInfo info = new StreamInfo(channel, url);
            for (HlsPlaylists.Variant variant : HlsPlaylists.parseVariants(master)) {
                String key = stripQuery(variant.url);
                info.variants.put(key, variant);
                STREAMS_BY_PLAYLIST.put(key, info);
            }
            Log.d(TAG, "Live stream " + channel + " with " + info.variants.size() + " qualities");
        } catch (Throwable ex) {
            Log.e(TAG, "onMasterPlaylist failure", ex);
        }
        return master;
    }

    /**
     * @return The media playlist without ads, or null if the url is not a known live stream playlist.
     */
    public static String getMediaPlaylist(String url, Map<String, String> headers) throws IOException {
        final String key = stripQuery(url);
        final StreamInfo info = STREAMS_BY_PLAYLIST.get(key);
        if (info == null) return null;
        final HlsPlaylists.Variant variant = info.variants.get(key);
        if (variant == null) return null;

        final long deadline = System.currentTimeMillis() + REQUEST_DEADLINE_MS;

        for (String playerType : BACKUP_PLAYER_TYPES) {
            if (System.currentTimeMillis() > deadline) break;

            Long failedAt = info.failedTypes.get(playerType);
            if (failedAt != null && System.currentTimeMillis() - failedAt < FAILED_TYPE_RETRY_MS) {
                continue;
            }

            String playlist = loadBackupPlaylist(info, playerType, variant);
            if (playlist == null) {
                info.failedTypes.put(playerType, System.currentTimeMillis());
                continue;
            }
            if (!HlsPlaylists.hasAds(playlist)) {
                if (!playerType.equals(info.activeBackupType)) {
                    info.activeBackupType = playerType;
                    Log.i(TAG, info.channel + ": using " + playerType + " stream " + variant);
                }
                setBlockingAds(info, false);
                return playlist;
            }
            Log.d(TAG, info.channel + ": " + playerType + " stream has ads");
        }

        // No backup without ads. Use the original playlist and remove the ads.
        String original = httpGet(url, headers);
        if (original == null) {
            throw new IOException("Original playlist request failed");
        }
        if (info.activeBackupType != null) {
            info.activeBackupType = null;
            Log.i(TAG, info.channel + ": using the original stream");
        }
        if (!HlsPlaylists.hasAds(original)) {
            setBlockingAds(info, false);
            return original;
        }
        setBlockingAds(info, true);
        return HlsPlaylists.stripAdSegments(original);
    }

    // region VOD (diagnostics only for now)

    /**
     * VOD master playlist. Returned unchanged. Logged so VOD ads can be analyzed.
     */
    public static String onVodMasterPlaylist(String url, String master) {
        try {
            String id = channelFromUrl(url);
            List<HlsPlaylists.Variant> variants = HlsPlaylists.parseVariants(master);
            for (HlsPlaylists.Variant variant : variants) {
                VOD_PLAYLISTS.put(stripQuery(variant.url), id == null ? "" : id);
            }
            Log.i(TAG, "VOD " + id + " with " + variants.size() + " qualities, ads marker: "
                    + HlsPlaylists.hasAds(master));
            logLong("VOD master " + id, master);
        } catch (Throwable ex) {
            Log.e(TAG, "onVodMasterPlaylist failure", ex);
        }
        return master;
    }

    /**
     * VOD media playlist. Returned unchanged. The start and all ad related lines are logged once.
     */
    public static String onVodMediaPlaylist(String url, String playlist) {
        try {
            String key = stripQuery(url);
            if (LOGGED_VOD_PLAYLISTS.put(key, Boolean.TRUE) != null) return playlist;

            String id = VOD_PLAYLISTS.get(key);
            String[] lines = playlist.split("\n");
            StringBuilder head = new StringBuilder();
            for (int i = 0; i < Math.min(40, lines.length); i++) head.append(lines[i]).append('\n');

            StringBuilder interesting = new StringBuilder();
            for (int i = 0; i < lines.length; i++) {
                String line = lines[i];
                if (line.contains(HlsPlaylists.AD_SIGNIFIER)
                        || line.startsWith("#EXT-X-DATERANGE")
                        || line.startsWith("#EXT-X-DISCONTINUITY")
                        || line.startsWith("#EXT-X-CUE")
                        || line.toLowerCase().contains("ad")
                        && line.startsWith("#") && !line.startsWith("#EXTINF")) {
                    interesting.append(i).append(": ").append(line).append('\n');
                    if (i + 1 < lines.length) interesting.append(i + 1).append(": ").append(lines[i + 1]).append('\n');
                }
            }
            Log.i(TAG, "VOD " + id + " media playlist: " + lines.length + " lines, ads marker: "
                    + HlsPlaylists.hasAds(playlist) + ", url host: " + hostOf(url));
            logLong("VOD media head " + id, head.toString());
            logLong("VOD media ad lines " + id, interesting.length() == 0 ? "(none)" : interesting.toString());
        } catch (Throwable ex) {
            Log.e(TAG, "onVodMediaPlaylist failure", ex);
        }
        return playlist;
    }

    public static void logVodStatus(String url, int status) {
        Log.i(TAG, "VOD playlist status " + status + " " + hostOf(url));
    }

    private static String hostOf(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception ex) {
            return "?";
        }
    }

    private static void logLong(String title, String text) {
        if (text == null) text = "null";
        // Remove tokens from the log.
        text = text.replaceAll("(token|sig|nauth|nauthsig)=[^&\\s\"]+", "$1=REMOVED");
        int parts = (text.length() + LOG_CHUNK - 1) / LOG_CHUNK;
        for (int i = 0; i < Math.max(parts, 1); i++) {
            int start = i * LOG_CHUNK;
            int end = Math.min(text.length(), start + LOG_CHUNK);
            Log.i(TAG, title + " [" + (i + 1) + "/" + Math.max(parts, 1) + "]\n" + text.substring(start, end));
        }
    }

    // endregion

    private static void setBlockingAds(StreamInfo info, boolean blocking) {
        if (info.blockingAds != blocking) {
            info.blockingAds = blocking;
            Log.i(TAG, info.channel + (blocking ? ": removing ad segments" : ": no ads"));
        }
    }

    /**
     * @return The media playlist of the backup player type, or null if it could not be loaded.
     */
    private static String loadBackupPlaylist(StreamInfo info, String playerType,
                                             HlsPlaylists.Variant variant) {
        // Second try with a new token, if the cached master playlist stopped working.
        for (int attempt = 0; attempt < 2; attempt++) {
            String master = info.backupMasters.get(playerType);
            final boolean fresh = master == null;
            if (fresh) {
                master = loadBackupMaster(info, playerType);
                if (master == null) return null;
                info.backupMasters.put(playerType, master);
            }

            String playlistUrl = HlsPlaylists.findMatchingVariantUrl(master, variant);
            if (playlistUrl == null) {
                Log.d(TAG, info.channel + ": " + playerType + " has no quality for " + variant);
                return null;
            }

            try {
                String playlist = httpGet(playlistUrl, null);
                if (playlist != null && playlist.startsWith("#EXTM3U")) {
                    return playlist;
                }
            } catch (IOException ex) {
                Log.d(TAG, info.channel + ": " + playerType + " playlist failed: " + ex);
            }

            info.backupMasters.remove(playerType);
            if (fresh) return null;
        }
        return null;
    }

    private static String loadBackupMaster(StreamInfo info, String playerType) {
        try {
            String[] token = getAccessToken(info.channel, playerType);
            if (token == null) return null;

            String masterUrl = replaceQueryParameters(info.masterUrl, token[0], token[1]);
            String master = httpGet(masterUrl, null);
            if (master == null || !master.startsWith("#EXTM3U")) {
                Log.d(TAG, info.channel + ": " + playerType + " master playlist failed");
                return null;
            }
            return master;
        } catch (Throwable ex) {
            Log.d(TAG, info.channel + ": " + playerType + " master playlist failed: " + ex);
            return null;
        }
    }

    /**
     * @return Token value and signature, or null.
     */
    private static String[] getAccessToken(String channel, String playerType) throws Exception {
        String platform = playerType.equals("autoplay") ? "android" : "web";

        JSONObject variables = new JSONObject()
                .put("isLive", true)
                .put("login", channel)
                .put("isVod", false)
                .put("vodID", "")
                .put("playerType", playerType)
                .put("platform", platform);

        // Persisted query first. If Twitch removes it, send the full query.
        JSONObject persisted = new JSONObject()
                .put("operationName", "PlaybackAccessToken")
                .put("variables", variables)
                .put("extensions", new JSONObject().put("persistedQuery",
                        new JSONObject().put("version", 1).put("sha256Hash", PLAYBACK_ACCESS_TOKEN_HASH)));
        String[] token = parseAccessToken(gqlPost(persisted.toString()));
        if (token != null) return token;

        JSONObject full = new JSONObject()
                .put("operationName", "PlaybackAccessToken")
                .put("variables", variables)
                .put("query", PLAYBACK_ACCESS_TOKEN_QUERY);
        return parseAccessToken(gqlPost(full.toString()));
    }

    private static String[] parseAccessToken(String response) {
        if (response == null) return null;
        try {
            JSONObject data = new JSONObject(response).optJSONObject("data");
            if (data == null) return null;
            JSONObject token = data.optJSONObject("streamPlaybackAccessToken");
            if (token == null) return null;
            String value = token.optString("value", null);
            String signature = token.optString("signature", null);
            if (value == null || signature == null) return null;
            return new String[]{value, signature};
        } catch (Exception ex) {
            return null;
        }
    }

    private static String gqlPost(String body) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(GQL_URL).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Client-ID", CLIENT_ID);
            connection.setRequestProperty("X-Device-Id", DEVICE_ID);
            connection.setRequestProperty("Content-Type", "text/plain;charset=UTF-8");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            try (OutputStream out = connection.getOutputStream()) {
                out.write(bytes);
            }
            if (connection.getResponseCode() != 200) return null;
            return readAll(connection.getInputStream());
        } finally {
            connection.disconnect();
        }
    }

    /**
     * @return The body, or null if the status is not 200.
     */
    private static String httpGet(String url, Map<String, String> headers) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            if (headers != null) {
                for (Map.Entry<String, String> entry : headers.entrySet()) {
                    connection.setRequestProperty(entry.getKey(), entry.getValue());
                }
            }
            if (connection.getResponseCode() != 200) return null;
            return readAll(connection.getInputStream());
        } finally {
            connection.disconnect();
        }
    }

    private static String readAll(InputStream stream) throws IOException {
        try (InputStream in = stream) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[16384];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            return out.toString("UTF-8");
        }
    }

    // region Url helpers

    static String stripQuery(String url) {
        int index = url.indexOf('?');
        String result = index < 0 ? url : url.substring(0, index);
        return result.trim();
    }

    /** usher.ttvnw.net/api/channel/hls/CHANNEL.m3u8 to CHANNEL */
    static String channelFromUrl(String url) {
        String path = stripQuery(url);
        int slash = path.lastIndexOf('/');
        if (slash < 0 || !path.endsWith(".m3u8")) return null;
        String channel = path.substring(slash + 1, path.length() - ".m3u8".length());
        return channel.isEmpty() ? null : channel.toLowerCase();
    }

    /** Same usher url with another token and signature. */
    static String replaceQueryParameters(String url, String token, String signature) throws Exception {
        URI uri = new URI(url);
        String rawQuery = uri.getRawQuery();
        List<String> parameters = new ArrayList<>();
        if (rawQuery != null) {
            for (String parameter : rawQuery.split("&")) {
                if (parameter.isEmpty()) continue;
                int equals = parameter.indexOf('=');
                String name = URLDecoder.decode(equals < 0 ? parameter : parameter.substring(0, equals), "UTF-8");
                if (name.equals("token") || name.equals("sig") || name.equals("parent_domains")) continue;
                parameters.add(parameter);
            }
        }
        parameters.add("token=" + URLEncoder.encode(token, "UTF-8"));
        parameters.add("sig=" + URLEncoder.encode(signature, "UTF-8"));

        StringBuilder result = new StringBuilder();
        result.append(uri.getScheme()).append("://").append(uri.getRawAuthority()).append(uri.getRawPath());
        result.append('?').append(String.join("&", parameters));
        return result.toString();
    }

    // endregion

    private static void pruneOldStreams() {
        if (STREAMS_BY_PLAYLIST.size() < MAX_KNOWN_PLAYLISTS) return;
        // Remove the older half.
        List<Long> times = new ArrayList<>();
        for (StreamInfo info : STREAMS_BY_PLAYLIST.values()) times.add(info.created);
        times.sort(null);
        long cutoff = times.get(times.size() / 2);
        Iterator<Map.Entry<String, StreamInfo>> iterator = STREAMS_BY_PLAYLIST.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue().created < cutoff) iterator.remove();
        }
    }

    private static String randomDeviceId() {
        final String characters = "abcdefghijklmnopqrstuvwxyz0123456789";
        SecureRandom random = new SecureRandom();
        StringBuilder builder = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            builder.append(characters.charAt(random.nextInt(characters.length())));
        }
        return builder.toString();
    }
}
