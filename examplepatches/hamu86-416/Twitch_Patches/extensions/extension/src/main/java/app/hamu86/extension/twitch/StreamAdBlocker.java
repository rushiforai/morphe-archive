package app.hamu86.extension.twitch;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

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

    /**
     * Player types tried in this order. Both have source quality.
     * "autoplay" is not used, because it is only 360p.
     */
    private static final String[] BACKUP_PLAYER_TYPES = {"embed", "popout"};

    /**
     * Playlist proxies in countries where Twitch shows no ads (TTV.LOL API).
     * Only the master playlist is loaded through them. The video itself comes from Twitch directly.
     * Run by volunteers, see https://github.com/2bc4/streamlink-ttvlol
     */
    private static final String[] PLAYLIST_PROXIES = {
            "https://lb-eu.cdn-perfprod.com",
            "https://eu.luminous.dev",
            "https://lb-eu2.cdn-perfprod.com",
            "https://lb-eu5.cdn-perfprod.com",
            "https://eu2.luminous.dev",
            "https://lb-as.cdn-perfprod.com",
            "https://as.luminous.dev",
    };
    /** A proxy that failed is not tried again for this time. */
    private static final long FAILED_PROXY_RETRY_MS = 5 * 60_000;
    /** After this time no more proxies are tried, so the stream starts without a long wait. */
    private static final long PROXY_DEADLINE_MS = 7_000;
    private static final int PROXY_CONNECT_TIMEOUT_MS = 2_500;
    private static final int PROXY_READ_TIMEOUT_MS = 4_000;

    private static volatile String lastWorkingProxy;

    /**
     * The player loads the master playlist again from time to time.
     * Every proxy request makes a new stream session, so the same master playlist is reused
     * for this time. Otherwise the player would switch to a new session each time.
     */
    private static final long PROXIED_MASTER_REUSE_MS = 10 * 60_000;
    private static final Map<String, StreamInfo> PROXIED_STREAMS = new ConcurrentHashMap<>();
    private static final Map<String, Long> FAILED_PROXIES = new ConcurrentHashMap<>();

    /** After this time no more backups are tried for one request, so the player does not time out. */
    private static final long REQUEST_DEADLINE_MS = 6_000;
    /** A player type that failed to load is not tried again for this time. */
    private static final long FAILED_TYPE_RETRY_MS = 30_000;
    private static final int TIMEOUT_MS = 4_000;
    private static final int MAX_KNOWN_PLAYLISTS = 300;

    private static final String DEVICE_ID = randomDeviceId();

    /** Client ID of the Twitch Android app. The login token of the app only works with it. */
    private static final String APP_CLIENT_ID = "kd1unb4b3q4t58fwlpcbzcbnm76a8fp";
    private static final String SUBSCRIPTION_QUERY =
            "query ChannelSubscriptionCheck($login: String!) { user(login: $login) { self { subscriptionBenefit { id } } } }";
    /** The subscription of a channel is checked again after this time. */
    private static final long SUBSCRIPTION_CACHE_MS = 30 * 60_000;
    private static final int SUBSCRIPTION_TIMEOUT_MS = 2_500;
    /** A failed subscription check is tried again after this time. */
    private static final long SUBSCRIPTION_RETRY_MS = 2 * 60_000;
    /** Channel to {subscribed, time checked}. */
    private static final Map<String, Object[]> SUBSCRIPTION_CACHE = new ConcurrentHashMap<>();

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

        /** The master playlist came from a playlist proxy in a country without ads. */
        volatile boolean proxied;
        volatile String proxiedMaster;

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
     * First step for a live stream master playlist.
     * <p>
     * If the stream may have ads, the master playlist is loaded through a playlist proxy
     * in a country without ads. The player then plays that stream, which has no ads,
     * without any switching.
     *
     * @return The master playlist from a proxy, or null to load the original master playlist
     * and handle it with {@link #onMasterPlaylist}.
     */
    public static String getLiveMasterPlaylist(String url) {
        try {
            String channel = channelFromUrl(url);
            if (channel == null) return null;

            StreamInfo cached = PROXIED_STREAMS.get(channel);
            if (cached != null && cached.proxiedMaster != null
                    && System.currentTimeMillis() - cached.created < PROXIED_MASTER_REUSE_MS) {
                for (Map.Entry<String, HlsPlaylists.Variant> entry : cached.variants.entrySet()) {
                    STREAMS_BY_PLAYLIST.put(entry.getKey(), cached);
                }
                Log.d(TAG, "Live stream " + channel + ": reusing the proxied master playlist");
                return cached.proxiedMaster;
            }

            String master = loadProxiedMaster(channel, url);
            if (master == null) return null;

            pruneOldStreams();
            StreamInfo info = new StreamInfo(channel, url);
            info.proxied = true;
            info.proxiedMaster = master;
            for (HlsPlaylists.Variant variant : HlsPlaylists.parseVariants(master)) {
                String key = stripQuery(variant.url);
                info.variants.put(key, variant);
                STREAMS_BY_PLAYLIST.put(key, info);
            }
            if (info.variants.isEmpty()) return null;
            PROXIED_STREAMS.put(channel, info);
            Log.i(TAG, "Live stream " + channel + " with " + info.variants.size()
                    + " qualities, using the stream of the playlist proxy");
            showStatus(channel, "プロキシ経由で再生");
            return master;
        } catch (Throwable ex) {
            Log.e(TAG, "getLiveMasterPlaylist failure", ex);
            return null;
        }
    }

    private static String loadProxiedMaster(String channel, String originalUrl) {
        final long deadline = System.currentTimeMillis() + PROXY_DEADLINE_MS;

        List<String> order = new ArrayList<>();
        String last = lastWorkingProxy;
        if (last != null) order.add(last);
        for (String proxy : PLAYLIST_PROXIES) {
            if (!order.contains(proxy)) order.add(proxy);
        }

        for (String proxy : order) {
            if (System.currentTimeMillis() > deadline) break;
            Long failedAt = FAILED_PROXIES.get(proxy);
            if (failedAt != null && System.currentTimeMillis() - failedAt < FAILED_PROXY_RETRY_MS) continue;

            try {
                String master = proxyGet(proxyPlaylistUrl(proxy, channel, originalUrl));
                if (master != null && master.startsWith("#EXTM3U") && master.contains("#EXT-X-STREAM-INF")) {
                    if (!proxy.equals(lastWorkingProxy)) {
                        lastWorkingProxy = proxy;
                        Log.i(TAG, "Using playlist proxy " + proxy);
                    }
                    FAILED_PROXIES.remove(proxy);
                    return master;
                }
                Log.d(TAG, "Playlist proxy " + proxy + " returned no playlist for " + channel);
            } catch (Throwable ex) {
                Log.d(TAG, "Playlist proxy " + proxy + " failed: " + ex);
            }
            FAILED_PROXIES.put(proxy, System.currentTimeMillis());
            if (proxy.equals(lastWorkingProxy)) lastWorkingProxy = null;
        }
        Log.i(TAG, "No playlist proxy works for " + channel);
        return null;
    }

    /**
     * PROXY/playlist/CHANNEL.m3u8%3FQUERY, the query is encoded into the path (TTV.LOL API).
     */
    static String proxyPlaylistUrl(String proxy, String channel, String originalUrl) throws Exception {
        String codecs = null;
        try {
            codecs = queryParameter(originalUrl, "supported_codecs");
        } catch (Exception ignored) {
        }
        if (codecs == null || codecs.isEmpty()) codecs = "h264";

        String query = "platform=web&allow_source=true&allow_audio_only=true&fast_bread=true"
                + "&supported_codecs=" + codecs;
        return proxy + "/playlist/" + URLEncoder.encode(channel, "UTF-8") + ".m3u8%3F"
                + URLEncoder.encode(query, "UTF-8");
    }

    private static String proxyGet(String url) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        try {
            connection.setConnectTimeout(PROXY_CONNECT_TIMEOUT_MS);
            connection.setReadTimeout(PROXY_READ_TIMEOUT_MS);
            connection.setRequestProperty("Referer", "https://player.twitch.tv");
            connection.setRequestProperty("Origin", "https://player.twitch.tv");
            if (connection.getResponseCode() != 200) return null;
            return readAll(connection.getInputStream());
        } finally {
            connection.disconnect();
        }
    }

    /**
     * The master playlist is returned unchanged. The qualities in it are remembered,
     * so the media playlist requests that follow can be matched to this stream.
     * <p>
     * If the playback token of the app says this stream has no ads for the user
     * (subscriber of the channel or Turbo), nothing is changed and the original stream is played.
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
            Log.i(TAG, "Live stream " + channel + " with " + info.variants.size() + " qualities, blocking ads");
            showStatus(channel, "差し替え方式で再生（プロキシ不通）");
        } catch (Throwable ex) {
            Log.e(TAG, "onMasterPlaylist failure", ex);
        }
        return master;
    }

    /**
     * Master playlist of a live stream that has no ads for the user (subscriber or Turbo).
     * The request is not touched at all, so the stream starts exactly like in the original app.
     */
    public static boolean isAdFreeStream(String url) {
        String reason = adFreeReason(url);
        if (reason == null) return false;
        String channel = channelFromUrl(url);
        Log.i(TAG, "Live stream " + channel + ": " + reason + ", using the original stream");
        showStatus(channel, "純正で再生（" + reason + "）");
        return true;
    }

    /** Ad related fields of the playback token, to check the subscriber detection. */
    static String tokenSummary(String url) {
        try {
            String token = queryParameter(url, "token");
            if (token == null) return "トークンなし";
            JSONObject json = new JSONObject(token);
            StringBuilder fields = new StringBuilder();
            for (String name : new String[]{"subscriber", "turbo", "server_ads", "show_ads", "hide_ads"}) {
                fields.append(name).append('=').append(json.has(name) ? json.opt(name) : "なし").append(' ');
            }
            return fields.toString().trim();
        } catch (Throwable ex) {
            return "トークン読み取り不可";
        }
    }

    /** Message last shown for each channel, so the same message is shown only once. */
    private static final Map<String, String> SHOWN_STATUS = new ConcurrentHashMap<>();

    /**
     * Shows a short message at the bottom of the screen, once per channel and playback mode.
     * The player loads the master playlist again from time to time, the message is not repeated then.
     */
    static void showStatus(String channel, String message) {
        if (channel != null && message.equals(SHOWN_STATUS.put(channel, message))) return;
        showStatus(channel == null ? message : channel + " は" + message);
    }

    /** Shows a short message at the bottom of the screen. */
    static void showStatus(String message) {
        try {
            final Context context = (Context) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication").invoke(null);
            if (context == null) return;
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    Toast.makeText(context, "広告ブロック: " + message, Toast.LENGTH_LONG).show();
                } catch (Throwable ignored) {
                }
            });
        } catch (Throwable ex) {
            Log.d(TAG, "showStatus failure: " + ex);
        }
    }

    /**
     * Reads the playback token in the master playlist url.
     *
     * @return Why the stream has no ads for the user, or null if it may have ads.
     */
    static String adFreeReason(String url) {
        try {
            String token = queryParameter(url, "token");
            if (token == null) return null;
            JSONObject json = new JSONObject(token);

            StringBuilder fields = new StringBuilder();
            for (String name : new String[]{"subscriber", "turbo", "server_ads", "show_ads", "hide_ads", "adblock"}) {
                if (json.has(name)) fields.append(name).append('=').append(json.opt(name)).append(' ');
            }
            Log.d(TAG, "Token ad fields: " + fields);

            if (json.optBoolean("subscriber", false)) return "subscriber";
            if (json.optBoolean("turbo", false)) return "turbo";
            if (json.optBoolean("hide_ads", false)) return "hide_ads";
            if (json.has("server_ads") && !json.optBoolean("server_ads", true)) return "server_ads=false";
            if (json.has("show_ads") && !json.optBoolean("show_ads", true)) return "show_ads=false";
        } catch (Throwable ex) {
            Log.d(TAG, "Token not readable: " + ex);
        }
        // The playback token of the Android app has no subscription information. Ask Twitch.
        return subscriptionReason(channelFromUrl(url));
    }

    /**
     * Checks with Twitch whether the logged in user has Turbo or is subscribed to the channel.
     * Uses the login token of the app and sends it only to Twitch.
     *
     * @return "turbo", "subscriber", or null.
     */
    static String subscriptionReason(String channel) {
        if (channel == null) return null;
        try {
            SharedPreferences prefs = userPreferences();
            if (prefs == null) return null;

            try {
                if (prefs.getBoolean("is_turbo", false)) return "turbo";
            } catch (ClassCastException ignored) {
            }

            String authToken = prefs.getString("authToken_v2", null);
            if (authToken == null || authToken.isEmpty()) return null; // Not logged in.

            Object[] cached = SUBSCRIPTION_CACHE.get(channel);
            if (cached != null && System.currentTimeMillis() - (Long) cached[1] < SUBSCRIPTION_CACHE_MS) {
                return (Boolean) cached[0] ? "subscriber" : null;
            }

            Boolean subscribed = querySubscription(channel, authToken);
            if (subscribed == null) {
                // Unknown, block ads. Checked again after a short time, so a failing check
                // does not slow down every stream start.
                SUBSCRIPTION_CACHE.put(channel, new Object[]{false,
                        System.currentTimeMillis() - SUBSCRIPTION_CACHE_MS + SUBSCRIPTION_RETRY_MS});
                return null;
            }
            SUBSCRIPTION_CACHE.put(channel, new Object[]{subscribed, System.currentTimeMillis()});
            Log.i(TAG, channel + ": subscribed " + subscribed);
            return subscribed ? "subscriber" : null;
        } catch (Throwable ex) {
            Log.d(TAG, "Subscription check failed: " + ex);
            return null;
        }
    }

    private static SharedPreferences userPreferences() throws Exception {
        Context context = (Context) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication").invoke(null);
        if (context == null) return null;
        SharedPreferences prefs = context.getSharedPreferences("twitch_user_prefs", Context.MODE_PRIVATE);
        if (prefs.contains("authToken_v2")) return prefs;
        // Older app versions.
        return context.getSharedPreferences("user", Context.MODE_PRIVATE);
    }

    /**
     * @return true or false, or null if the request failed.
     */
    private static Boolean querySubscription(String channel, String authToken) throws Exception {
        JSONObject body = new JSONObject()
                .put("operationName", "ChannelSubscriptionCheck")
                .put("query", SUBSCRIPTION_QUERY)
                .put("variables", new JSONObject().put("login", channel));

        HttpURLConnection connection = (HttpURLConnection) new URL(GQL_URL).openConnection();
        try {
            connection.setConnectTimeout(SUBSCRIPTION_TIMEOUT_MS);
            connection.setReadTimeout(SUBSCRIPTION_TIMEOUT_MS);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Client-ID", APP_CLIENT_ID);
            connection.setRequestProperty("Authorization", "OAuth " + authToken);
            connection.setRequestProperty("Content-Type", "application/json");
            try (OutputStream out = connection.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
            if (connection.getResponseCode() != 200) {
                Log.d(TAG, "Subscription check status " + connection.getResponseCode());
                return null;
            }
            JSONObject json = new JSONObject(readAll(connection.getInputStream()));
            JSONObject data = json.optJSONObject("data");
            if (data == null) {
                Log.d(TAG, "Subscription check error: " + json.opt("errors"));
                return null;
            }
            JSONObject user = data.optJSONObject("user");
            if (user == null) return null;
            JSONObject self = user.optJSONObject("self");
            if (self == null) return false;
            return self.optJSONObject("subscriptionBenefit") != null;
        } finally {
            connection.disconnect();
        }
    }

    static String queryParameter(String url, String name) throws Exception {
        String rawQuery = new URI(url).getRawQuery();
        if (rawQuery == null) return null;
        for (String parameter : rawQuery.split("&")) {
            int equals = parameter.indexOf('=');
            if (equals < 0) continue;
            if (URLDecoder.decode(parameter.substring(0, equals), "UTF-8").equals(name)) {
                return URLDecoder.decode(parameter.substring(equals + 1), "UTF-8");
            }
        }
        return null;
    }

    /**
     * @return The media playlist without ads, or null if the url is not a known live stream playlist.
     * <p>
     * To keep playback smooth, the player stays on one stream as long as possible.
     * Every switch to another stream makes the player jump and buffer.
     * <ol>
     *     <li>The stream used last time is tried first.</li>
     *     <li>If it has ads, the other source quality backup is tried.</li>
     *     <li>If every backup has ads, the ads are removed from the stream used last time,
     *     so the player waits for the ad to end and does not switch streams.</li>
     * </ol>
     */
    public static String getMediaPlaylist(String url, Map<String, String> headers) throws IOException {
        final String key = stripQuery(url);
        final StreamInfo info = STREAMS_BY_PLAYLIST.get(key);
        if (info == null) return null;
        final HlsPlaylists.Variant variant = info.variants.get(key);
        if (variant == null) return null;

        // Stream of the playlist proxy. Normally it has no ads, then nothing has to be done.
        if (info.proxied && info.activeBackupType == null) {
            String playlist = httpGet(url, headers);
            if (playlist == null) {
                // The session ended (stream restarted). Load a new master playlist next time.
                PROXIED_STREAMS.remove(info.channel, info);
                throw new IOException("Proxied stream playlist request failed");
            }
            if (!HlsPlaylists.hasAds(playlist)) {
                setBlockingAds(info, false);
                return playlist;
            }
            Log.i(TAG, info.channel + ": the proxied stream has ads, using backup streams");
        }

        final long deadline = System.currentTimeMillis() + REQUEST_DEADLINE_MS;
        final String active = info.activeBackupType;

        List<String> order = new ArrayList<>();
        if (active != null) order.add(active);
        for (String type : BACKUP_PLAYER_TYPES) {
            if (!order.contains(type)) order.add(type);
        }

        String activeWithAds = null;

        for (String playerType : order) {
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
                if (!playerType.equals(active)) {
                    info.activeBackupType = playerType;
                    Log.i(TAG, info.channel + ": using " + playerType + " stream " + variant);
                }
                setBlockingAds(info, false);
                return playlist;
            }
            Log.d(TAG, info.channel + ": " + playerType + " stream has ads");
            if (playerType.equals(active)) activeWithAds = playlist;
        }

        // Every backup has ads. Stay on the same stream and remove the ads.
        if (activeWithAds != null) {
            setBlockingAds(info, true);
            return HlsPlaylists.stripAdSegments(activeWithAds);
        }

        // No backup works. Use the original stream and remove the ads.
        String original = httpGet(url, headers);
        if (original == null) {
            throw new IOException("Original playlist request failed");
        }
        if (active != null) {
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
