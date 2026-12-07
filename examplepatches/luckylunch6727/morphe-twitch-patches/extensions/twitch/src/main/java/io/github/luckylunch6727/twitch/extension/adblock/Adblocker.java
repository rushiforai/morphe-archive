package io.github.luckylunch6727.twitch.extension.adblock;

import org.json.JSONObject;

import java.net.Proxy;
import java.net.URI;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.luckylunch6727.twitch.extension.shared.Features;
import io.github.luckylunch6727.twitch.extension.shared.Settings;

/**
 * Decisions of the ad blocker. The HTTP client wrapper of the player gives it the playlists;
 * everything here works on text and never throws to the caller.
 * <ol>
 * <li>Stage 1: the first (master) playlist can come from a proxy.</li>
 * <li>Stage 2: while a media playlist has ads, the same quality is taken from the playlist of
 * another player type that has no ads, and reused until the ads end.</li>
 * <li>Stage 3: ad segments that are still there are removed.</li>
 * </ol>
 */
public final class Adblocker {
    private static final long BACKUP_RETRY_MS = 30_000;
    private static final int MAX_TRACKED_PLAYLISTS = 300;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Media playlist (without query) to the channel and quality it belongs to. */
    private static final Map<String, VariantRef> VARIANTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, ChannelState> CHANNELS = new ConcurrentHashMap<>();

    private Adblocker() {
    }

    private static final class VariantRef {
        final String channel;
        final Playlists.Variant variant;

        VariantRef(String channel, Playlists.Variant variant) {
            this.channel = channel;
            this.variant = variant;
        }
    }

    private static final class Backup {
        final String playerType;
        final String url;
        final boolean lowQuality;
        final long expiresAt;

        Backup(String playerType, String url, boolean lowQuality, long expiresAt) {
            this.playerType = playerType;
            this.url = url;
            this.lowQuality = lowQuality;
            this.expiresAt = expiresAt;
        }
    }

    private static final class CachedMaster {
        final List<Playlists.Variant> variants;
        final long expiresAt;

        CachedMaster(List<Playlists.Variant> variants, long expiresAt) {
            this.variants = variants;
            this.expiresAt = expiresAt;
        }
    }

    private static final class ChannelState {
        boolean adActive;
        Backup backup;
        long backupRetryAt;
        final Map<String, CachedMaster> backupMasters = new HashMap<>();
    }

    // region Checks used by the HTTP client wrapper.

    public static boolean isEnabled() {
        try {
            return Features.adblock() && Settings.ADBLOCK_ENABLED.get();
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean isPlaylistUrl(String url) {
        String path = path(url);
        return path != null && path.endsWith(".m3u8");
    }

    /** The first playlist of a live stream, such as https://usher.ttvnw.net/api/channel/hls/name.m3u8 */
    public static boolean isLiveMasterUrl(String url) {
        return channelOfMasterUrl(url) != null;
    }

    public static boolean isBlockedUrl(String url) {
        if (!Settings.ADBLOCK_BLOCK_AD_REQUESTS.get()) return false;
        String host = host(url);
        if (host == null) return false;
        for (String blocked : AdblockConfig.get().blockedHosts) {
            if (host.equals(blocked) || host.endsWith("." + blocked)) return true;
        }
        return false;
    }

    // endregion

    // region Stage 1: proxy.

    /** @return The master playlist from the proxy, or null to load it directly. */
    public static String masterFromProxy(String originalUrl) {
        try {
            if (!Settings.ADBLOCK_STAGE_PROXY.get()) return null;
            String proxy = Settings.ADBLOCK_PROXY.get().trim();
            if (proxy.isEmpty()) return null;
            String channel = channelOfMasterUrl(originalUrl);
            if (channel == null) return null;

            String text;
            String base;
            if (Settings.ADBLOCK_PROXY_TYPE.get() == 0) {
                if (!proxy.contains("$channel") || !proxy.startsWith("https://")) {
                    AdblockLog.event("proxy URL is not https or has no $channel, not used");
                    return null;
                }
                base = proxy.replace("$channel", URLEncoder.encode(channel, "UTF-8"));
                text = Http.get(base, null);
            } else {
                Proxy httpProxy = Http.parseHttpProxy(proxy);
                if (httpProxy == null) {
                    AdblockLog.event("HTTP proxy is not host:port, not used");
                    return null;
                }
                base = originalUrl;
                text = Http.get(originalUrl, httpProxy);
            }
            if (!Playlists.isMaster(text)) throw new IllegalStateException("not a master playlist");
            AdblockLog.count(AdblockLog.PROXY_OK);
            return absolutize(text, base);
        } catch (Throwable t) {
            AdblockLog.count(AdblockLog.PROXY_FAILED);
            AdblockLog.event("proxy failed (" + t.getClass().getSimpleName() + "), loading directly");
            return null;
        }
    }

    // endregion

    /** Remembers which quality each media playlist is. The playlist itself is not changed. */
    public static void onMasterPlaylist(String url, String text) {
        try {
            AdblockLog.count(AdblockLog.MASTER_PLAYLISTS);
            String channel = channelOfMasterUrl(url);
            if (channel == null) return;
            if (VARIANTS.size() > MAX_TRACKED_PLAYLISTS) VARIANTS.clear();
            for (Playlists.Variant variant : Playlists.variants(text, url)) {
                VARIANTS.put(withoutQuery(variant.url), new VariantRef(channel, variant));
            }
            ChannelState state = state(channel);
            synchronized (state) {
                state.adActive = false;
            }
        } catch (Throwable t) {
            AdblockLog.error("master playlist", t);
        }
    }

    /** @return The media playlist to give to the player. */
    public static String onMediaPlaylist(String url, String text) {
        try {
            AdblockLog.count(AdblockLog.MEDIA_PLAYLISTS);
            AdblockConfig config = AdblockConfig.get();
            Playlists.AdInfo info = Playlists.inspect(text, config);
            VariantRef ref = VARIANTS.get(withoutQuery(url));
            ChannelState state = ref == null ? null : state(ref.channel);

            String key = withoutQuery(url);
            // All qualities of a stream share the segment numbers.
            String stream = ref == null ? key : "channel:" + ref.channel;
            String original = "original:" + key;
            if (!info.hasAds()) {
                if (state != null) {
                    synchronized (state) {
                        if (state.adActive) AdblockLog.event("ad break ended");
                        state.adActive = false;
                        state.backup = null;
                    }
                }
                return Sequencer.process(stream, key, original, text);
            }

            AdblockLog.count(AdblockLog.PLAYLISTS_WITH_ADS);
            if (state != null) {
                synchronized (state) {
                    if (!state.adActive) {
                        state.adActive = true;
                        AdblockLog.count(AdblockLog.AD_BREAKS);
                        AdblockLog.event("ad break detected");
                    }
                }
            }

            if (ref != null && Settings.ADBLOCK_STAGE_BACKUP.get()) {
                String backup = backupPlaylist(ref, state, config);
                String backupUrl;
                synchronized (state) {
                    backupUrl = state.backup == null ? null : state.backup.url;
                }
                if (backup != null && backupUrl != null) {
                    AdblockLog.count(AdblockLog.BACKUP_USED);
                    return Sequencer.process(stream, key, withoutQuery(backupUrl), backup);
                }
            }

            if (Settings.ADBLOCK_STAGE_STRIP.get()) {
                Playlists.StripResult result = Playlists.strip(text, config);
                AdblockLog.add(AdblockLog.SEGMENTS_REMOVED, result.removed);
                return Sequencer.process(stream, key, original, result.playlist);
            }
            return Sequencer.process(stream, key, original, text);
        } catch (Throwable t) {
            AdblockLog.error("media playlist", t);
            return text;
        }
    }

    // region Stage 2: playlist of another player type.

    private static String backupPlaylist(VariantRef ref, ChannelState state, AdblockConfig config) {
        boolean lowQuality = Settings.ADBLOCK_DURING_ADS.get() == 1;
        long now = System.currentTimeMillis();
        synchronized (state) {
            Backup backup = state.backup;
            if (backup != null && backup.lowQuality == lowQuality && now < backup.expiresAt) {
                String text = fetchMedia(backup.url);
                if (text != null && !Playlists.inspect(text, config).hasAds()) return text;
                AdblockLog.count(AdblockLog.BACKUP_HAD_ADS);
                state.backup = null;
            }
            if (now < state.backupRetryAt) return null;

            for (String playerType : config.backupPlayerTypes) {
                List<Playlists.Variant> variants = backupVariants(ref.channel, playerType, state, config);
                Playlists.Variant chosen = choose(variants, ref.variant, lowQuality);
                if (chosen == null) continue;
                String text = fetchMedia(chosen.url);
                if (text == null) {
                    state.backupMasters.remove(playerType); // The cached playlist may have expired.
                    continue;
                }
                if (Playlists.inspect(text, config).hasAds()) {
                    AdblockLog.count(AdblockLog.BACKUP_HAD_ADS);
                    continue;
                }
                state.backup = new Backup(playerType, chosen.url, lowQuality, now + config.backupCacheMs);
                AdblockLog.event("using player type \"" + playerType + "\" during ads"
                        + (lowQuality ? " (low quality)" : ""));
                return text;
            }
            state.backupRetryAt = now + BACKUP_RETRY_MS;
            AdblockLog.count(AdblockLog.BACKUP_FAILED);
            AdblockLog.event("no player type without ads");
            return null;
        }
    }

    private static List<Playlists.Variant> backupVariants(String channel, String playerType,
                                                          ChannelState state, AdblockConfig config) {
        long now = System.currentTimeMillis();
        CachedMaster cached = state.backupMasters.get(playerType);
        if (cached != null && now < cached.expiresAt) return cached.variants;
        try {
            AdblockLog.count(AdblockLog.BACKUP_TOKEN_REQUESTS);
            String[] token = accessToken(channel, playerType, config);
            String masterUrl = usherUrl(channel, token[0], token[1], config);
            String master = Http.get(masterUrl, null);
            List<Playlists.Variant> variants = Playlists.variants(master, masterUrl);
            state.backupMasters.put(playerType, new CachedMaster(variants, now + config.backupCacheMs));
            return variants;
        } catch (Throwable t) {
            AdblockLog.event("player type \"" + playerType + "\" failed: " + t.getClass().getSimpleName());
            state.backupMasters.put(playerType, new CachedMaster(Collections.emptyList(), now + BACKUP_RETRY_MS));
            return Collections.emptyList();
        }
    }

    /** @return {token value, signature} */
    private static String[] accessToken(String channel, String playerType, AdblockConfig config) throws Exception {
        JSONObject variables = new JSONObject();
        variables.put("isLive", true);
        variables.put("login", channel);
        variables.put("isVod", false);
        variables.put("vodID", "");
        variables.put("playerType", playerType);
        variables.put("platform", config.backupPlatform);
        JSONObject body = new JSONObject();
        body.put("operationName", "PlaybackAccessToken_Template");
        body.put("query", config.accessTokenQuery);
        body.put("variables", variables);

        Map<String, String> headers = new HashMap<>();
        headers.put("Client-ID", config.gqlClientId);
        String response = Http.postJson(config.gqlUrl, body.toString(), headers);
        JSONObject token = new JSONObject(response).getJSONObject("data").getJSONObject("streamPlaybackAccessToken");
        return new String[]{token.getString("value"), token.getString("signature")};
    }

    private static String usherUrl(String channel, String token, String signature, AdblockConfig config)
            throws Exception {
        StringBuilder url = new StringBuilder(config.usherUrl.replace("$channel",
                URLEncoder.encode(channel, "UTF-8")));
        url.append(url.indexOf("?") < 0 ? '?' : '&');
        for (Map.Entry<String, String> param : config.usherParams.entrySet()) {
            url.append(URLEncoder.encode(param.getKey(), "UTF-8")).append('=')
                    .append(URLEncoder.encode(param.getValue(), "UTF-8")).append('&');
        }
        url.append("p=").append(RANDOM.nextInt(9_000_000) + 1_000_000);
        url.append("&sig=").append(URLEncoder.encode(signature, "UTF-8"));
        url.append("&token=").append(URLEncoder.encode(token, "UTF-8"));
        return url.toString();
    }

    private static Playlists.Variant choose(List<Playlists.Variant> variants, Playlists.Variant wanted,
                                            boolean lowQuality) {
        Playlists.Variant lowest = null;
        Playlists.Variant best = null;
        for (Playlists.Variant variant : variants) {
            if (variant.audioOnly != wanted.audioOnly) continue;
            if (lowest == null || variant.bandwidth < lowest.bandwidth) lowest = variant;
            if (!lowQuality && variant.sameQuality(wanted)) return variant;
            // Otherwise the closest quality that is not higher than the wanted one.
            if (variant.height <= wanted.height && (best == null || variant.height > best.height)) best = variant;
        }
        if (lowQuality) return lowest;
        return best != null ? best : lowest;
    }

    private static String fetchMedia(String url) {
        try {
            String text = Http.get(url, null);
            return Playlists.isMedia(text) ? text : null;
        } catch (Throwable t) {
            return null;
        }
    }

    // endregion

    /**
     * Injection point. Called with the address of the app's own ad server requests.
     *
     * @return An address that cannot be reached when ad requests are blocked, so the requests fail
     * like with no network, or the given address.
     */
    public static String adServerUrl(String url) {
        // Guard against being called again while this runs (for example while the config loads).
        if (url == null || IN_AD_SERVER_URL.get() != null) return url;
        IN_AD_SERVER_URL.set(Boolean.TRUE);
        try {
            if (!isEnabled() || !Settings.ADBLOCK_BLOCK_AD_REQUESTS.get()) return url;
            for (String host : AdblockConfig.get().blockedHosts) {
                if (url.contains("://" + host)) {
                    return url.replace("://" + host, "://127.0.0.1:9");
                }
            }
        } catch (Throwable t) {
            AdblockLog.error("ad server url", t);
        } finally {
            IN_AD_SERVER_URL.remove();
        }
        return url;
    }

    private static final ThreadLocal<Boolean> IN_AD_SERVER_URL = new ThreadLocal<>();

    // region Helpers.

    private static ChannelState state(String channel) {
        ChannelState state = CHANNELS.get(channel);
        if (state == null) {
            state = new ChannelState();
            ChannelState existing = CHANNELS.putIfAbsent(channel, state);
            if (existing != null) state = existing;
        }
        return state;
    }

    static String channelOfMasterUrl(String url) {
        String host = host(url);
        String path = path(url);
        if (host == null || path == null || !host.endsWith("ttvnw.net")) return null;
        String prefix = "/api/channel/hls/";
        if (!path.startsWith(prefix) || !path.endsWith(".m3u8")) return null;
        String channel = path.substring(prefix.length(), path.length() - ".m3u8".length());
        return channel.isEmpty() || channel.contains("/") ? null : channel.toLowerCase(Locale.ROOT);
    }

    private static String host(String url) {
        try {
            return URI.create(url).getHost();
        } catch (Throwable t) {
            return null;
        }
    }

    private static String path(String url) {
        try {
            return URI.create(url).getPath();
        } catch (Throwable t) {
            return null;
        }
    }

    private static String withoutQuery(String url) {
        int query = url.indexOf('?');
        return query < 0 ? url : url.substring(0, query);
    }

    /** Makes the URIs of a playlist absolute, so it can be served from another address. */
    private static String absolutize(String playlist, String base) {
        StringBuilder out = new StringBuilder(playlist.length() + 256);
        for (String line : playlist.split("\r?\n")) {
            if (!line.isEmpty() && !line.startsWith("#")) line = Playlists.resolve(base, line.trim());
            out.append(line).append('\n');
        }
        return out.toString();
    }

    // endregion
}
