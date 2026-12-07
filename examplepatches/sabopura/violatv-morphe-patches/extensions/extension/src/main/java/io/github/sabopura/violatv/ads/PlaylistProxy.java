package io.github.sabopura.violatv.ads;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature A6. Twitch serves a live stream's playlist (where its ads are stitched in) from its usher server, as
 * seen from the viewer's country. While the switch is on, the players (Android and React Native, and their
 * preloads, which all fetch through IVS's network client) fetch a live stream's master playlist from the proxy
 * the viewer picked instead: one of [PRESETS] (the proxies Sabopura's stream proxy offers), or their own address.
 * An address may hold {channel} (only the channel's name goes to the proxy), {url} (Twitch's whole address, with
 * its playback token), or neither (the proxy's address stands in for Twitch's server, with the same path and
 * query). A proxy that can't be reached or answers with an error is left out for [DOWN_MILLIS], so the stream
 * plays from Twitch meanwhile.
 */
public final class PlaylistProxy {
    private static final int FEATURE = Features.ADS_PLAYLIST_PROXY;
    static final long DOWN_MILLIS = 5 * 60_000;
    static final long UP_MILLIS = 60_000;
    static final int CHECK_MILLIS = 3_000;
    /** What the presets ask for besides the channel, as Sabopura's stream proxy does. */
    static final String QUERY = "?allow_source=true&allow_audio_only=true&fast_bread=true&type=any&player=twitchweb";
    /** Each preset's option value and address. Their hosts are the feature's destinations in the registry. */
    static final String[][] PRESETS = {
            {"perfprod_asia", "https://lb-as.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_europe", "https://lb-eu.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_north_america", "https://lb-na.cdn-perfprod.com/live/{channel}" + QUERY},
            {"luminous_asia", "https://as.luminous.dev/live/{channel}" + QUERY},
            {"luminous_europe", "https://eu.luminous.dev/live/{channel}" + QUERY},
    };
    static final Pattern USHER = Pattern.compile("^https://usher\\.ttvnw\\.net(/api/(?:v2/)?channel/hls/([^/?#.]+)\\.m3u8.*)$");
    /** When the proxy was last found down (or up), on the wall clock, and which address that was. */
    private static long downAt = -DOWN_MILLIS;
    private static long upAt = -UP_MILLIS;
    private static String checked;

    private PlaylistProxy() {
    }

    /**
     * Hook (ReplaceCalls of Request.getUrl in IVS's network client): the address IVS fetches. The request is read
     * once; an error of that read goes on to IVS as it would without ViolaTV, one of the proxy's stops the feature.
     */
    public static String url(Object request) {
        String url = null;
        boolean read = false;
        try {
            url = urlOf(request);
            read = true;
            // A channel the viewer supports (A8) plays from Twitch, with its ads.
            if (!on() || url != null && Support.watches(StitchedAds.channelOf(url))) return url;
            String proxied = proxied(url, address());
            if (proxied != null && reachable(proxied, System.currentTimeMillis())) return proxied;
        } catch (Throwable error) {
            // Before [read] only the bridge ran, which throws nothing checked.
            if (!read && error instanceof Error) throw (Error) error;
            if (!read) throw (RuntimeException) error;
            Guard.failed(FEATURE, error);
        }
        return url;
    }

    /** The address of the proxy the viewer picked (for their own, its first https line), or null. */
    static String address() {
        String picked = Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER);
        for (String[] preset : PRESETS) if (preset[0].equals(picked)) return preset[1];
        for (String line : Settings.words(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("https://")) return trimmed;
        }
        return null;
    }

    /** [url] through the proxy at [address], or null for anything but a live stream's master playlist. */
    static String proxied(String url, String address) throws UnsupportedEncodingException {
        if (url == null || address == null) return null;
        Matcher usher = USHER.matcher(url);
        if (!usher.matches()) return null;
        if (address.contains("{channel}")) return address.replace("{channel}", URLEncoder.encode(usher.group(2), "UTF-8"));
        if (address.contains("{url}")) return address.replace("{url}", URLEncoder.encode(url, "UTF-8"));
        String base = address.endsWith("/") ? address.substring(0, address.length() - 1) : address;
        return base + usher.group(1);
    }

    /** Whether the proxy answers without an error, checked at most once every [UP_MILLIS] (and not again for [DOWN_MILLIS] when down). */
    static synchronized boolean reachable(String proxied, long now) {
        String host = hostOf(proxied);
        if (host.equals(checked)) {
            if (now - downAt < DOWN_MILLIS) return false;
            if (now - upAt < UP_MILLIS) return true;
        }
        checked = host;
        if (answers(proxied)) {
            upAt = now;
            downAt = -DOWN_MILLIS;
            return true;
        }
        downAt = now;
        return false;
    }

    static String hostOf(String url) {
        int start = url.indexOf("://") + 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        return url.substring(0, end);
    }

    /**
     * Asks [url] once, on IVS's network thread, and reads only the answer's status: a proxy that refuses (403) or
     * fails (5xx) would leave the player with nothing to play. A 404 is the channel being offline, which Twitch
     * would answer too.
     */
    static boolean answers(String url) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(url).openConnection();
            connection.setConnectTimeout(CHECK_MILLIS);
            // A proxy that takes the connection but never answers would otherwise hold IVS here.
            connection.setReadTimeout(CHECK_MILLIS);
            return usable(connection.getResponseCode());
        } catch (IOException | RuntimeException unreachable) {
            return false;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }

    static boolean usable(int status) {
        return status >= 200 && status < 400 || status == 404;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with IVS's Request.getUrl(). */
    static String urlOf(Object request) {
        return null;
    }
}
