package app.morphed.extension.twitch.adblock;

import java.io.IOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.morphed.extension.twitch.hls.MasterPlaylist;
import app.morphed.extension.twitch.hls.UrlKey;

/**
 * The ad blocker's own requests, through the quality unlock's VPN tunnel for a stream that plays through it: its
 * ad-free copies are then asked for from where the stream is (the same higher qualities, the player's own 1440p
 * among them), not from the phone's own country. Which stream a request is for: the channel in a token ask or an usher
 * address, and the qualities an usher answer through the tunnel named. A tunnel that fails a request: asked again
 * directly (a copy from here is still ad-free), and logged.
 */
public final class RoutedHttp implements Http {
    /** The tunnel's way to ask for this channel, or null: the channel plays direct (or no tunnel is up). */
    public interface Tunnel {
        Http forChannel(String channel);
    }

    private static final Pattern USHER_CHANNEL = Pattern.compile("usher\\.ttvnw\\.net/api/(?:v2/)?channel/hls/([^/?.]+)\\.m3u8");
    private static final Pattern LOGIN = Pattern.compile("\"login\"\\s*:\\s*\"([^\"]+)\"");
    private static final int MAX_NAMED = 200;

    private final Http direct;
    private final Tunnel tunnel;
    private final Logger logger;
    /** Quality playlists an usher answer through the tunnel named, and their channel (the newest kept). */
    private final Map<String, String> named = Collections.synchronizedMap(new LinkedHashMap<String, String>() {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > MAX_NAMED;
        }
    });

    public RoutedHttp(Http direct, Tunnel tunnel, Logger logger) {
        this.direct = direct;
        this.tunnel = tunnel;
        this.logger = logger;
    }

    @Override
    public Response get(String url, Map<String, String> headers) throws IOException {
        Matcher usher = USHER_CHANNEL.matcher(url);
        String channel = usher.find() ? usher.group(1).toLowerCase(java.util.Locale.ROOT) : named.get(UrlKey.of(url));
        Http via = viaTunnel(channel);
        if (via == null) return direct.get(url, headers);
        Response response;
        try {
            response = via.get(url, headers);
        } catch (IOException | RuntimeException e) {
            failed(channel, e, url);
            return direct.get(url, headers);
        }
        if (usher.find(0) && response.isOk()) {
            try {
                for (MasterPlaylist.Variant variant : MasterPlaylist.parse(response.body).variants) {
                    named.put(UrlKey.of(variant.url), channel);
                }
            } catch (RuntimeException e) { // (its qualities then come directly: still ad-free)
                logger.log("Through the VPN: the playlist list couldn't be read (" + e + ")");
            }
        }
        return response;
    }

    @Override
    public Response post(String url, Map<String, String> headers, String body) throws IOException {
        Matcher login = LOGIN.matcher(body == null ? "" : body);
        String channel = login.find() ? login.group(1).toLowerCase(java.util.Locale.ROOT) : null;
        Http via = viaTunnel(channel);
        if (via == null) return direct.post(url, headers, body);
        try {
            return via.post(url, headers, body);
        } catch (IOException | RuntimeException e) {
            failed(channel, e, url);
            return direct.post(url, headers, body);
        }
    }

    /** After the tunnel failed one of a channel's requests, that channel's are asked directly this long. */
    static final long REST_MS = 60_000;
    private final Map<String, Long> failedAt = new java.util.concurrent.ConcurrentHashMap<>();
    /** The time in ms (a test sets its own). */
    java.util.function.LongSupplier clock = () -> System.nanoTime() / 1_000_000;

    /** The tunnel for this channel's requests, or null: none, or it failed one of them lately. */
    private Http viaTunnel(String channel) {
        if (channel == null) return null;
        Long failed = failedAt.get(channel);
        if (failed != null && clock.getAsLong() - failed < REST_MS) return null;
        return tunnel.forChannel(channel);
    }

    private void failed(String channel, Exception e, String url) {
        failedAt.put(channel, clock.getAsLong());
        logger.log("Through the VPN failed (" + e + "), asked directly for a minute: " + UrlKey.of(url));
    }
}
