package io.github.sabopura.violatv.ads;

import java.io.IOException;
import java.util.Locale;

import org.json.JSONException;
import org.json.JSONObject;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;
import io.github.sabopura.violatv.core.Totals;

/**
 * Feature A4. Twitch fetches ads (the banner under the video, the ads in the feeds, the player's ad
 * requests) from its ad server, from two places: the React Native screens through React Native's
 * fetch, and the Android screens and player through Retrofit. While the switch is on, a request to
 * that server fails before anything is sent, through the HTTP stack's own error path (a URL React
 * Native's client refuses; an IOException where Retrofit queues the request), so Twitch treats it as
 * a network failure and shows no ad. Every other request is sent as it was.
 */
public final class AdServer {
    /** Twitch's ad server. */
    static final String HOST = "edge.ads.twitch.tv";
    /** Amazon's ad system domain used for Twitch VOD and display ad requests (vaes/s/aax*.amazon-adsystem.com). */
    static final String AMAZON_ADS = "amazon-adsystem.com";
    /** A URL OkHttp refuses at once (it takes only http and https), so nothing is sent. */
    static final String REFUSED = "violatv-refused://" + HOST + "/";
    /** What a refused Retrofit request fails with. */
    static final String REFUSED_MESSAGE = "ViolaTV refused a request to " + HOST;
    private static final int FEATURE = Features.ADS_AD_SERVER;

    private AdServer() {
    }

    /** Hook (ReplaceCalls of the request builder's url(String) in React Native's fetch). */
    public static void url(Object builder, String url) {
        String given = url;
        try {
            if (refuses(url)) {
                given = REFUSED;
                Totals.add(Totals.AD_REQUESTS);
            }
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        setUrl(builder, given);
    }

    /**
     * Hook (ReplaceResult of Retrofit's createRawCall, which gives OkHttp's call, in Retrofit's
     * enqueue). Retrofit reports what this throws to the request's callback as its failure.
     */
    public static Object send(Object call) throws IOException {
        boolean refused = false;
        try {
            refused = refuses(urlOf(String.valueOf(requestOf(call))));
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
        }
        if (refused) {
            Totals.add(Totals.AD_REQUESTS);
            throw new IOException(REFUSED_MESSAGE);
        }
        return call;
    }

    private static boolean refuses(String url) {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE) && isAdServer(url) && !supported(url);
    }

    /** Whether [url] is the player's ad request for a live stream of a channel the viewer supports (A8). */
    static boolean supported(String url) {
        if (url.startsWith("https://" + HOST + "/2018-01-01/ads?") && Support.on()) {
            String params = parameter(url, "pj");
            if (params != null) {
                if (params.length() > 16 * 1024) return false;
                try {
                    JSONObject ad = new JSONObject(params);
                    return "live".equals(ad.opt("vod_type")) && "android_csai".equals(ad.opt("adunit"))
                            && ad.opt("chan") instanceof String && Support.watches(ad.optString("chan"));
                } catch (JSONException invalid) {
                    return false;
                }
            }
        }
        return "live".equals(parameter(url, "vtype")) && Support.watches(parameter(url, "chan"));
    }

    /** The value of [name] in [url]'s query (as the player's video ad requests have "chan" and "vtype"), or null. */
    static String parameter(String url, String name) {
        int query = url.indexOf('?');
        if (query < 0) return null;
        int end = url.indexOf('#', query);
        for (String pair : url.substring(query + 1, end < 0 ? url.length() : end).split("&")) {
            if (!pair.startsWith(name + "=")) continue;
            // OkHttp's description of a request goes on after its URL (", headers=…}"); a user name has none of these.
            String value = pair.substring(name.length() + 1);
            for (char stop : new char[] {',', '}', ' '}) {
                int at = value.indexOf(stop);
                if (at >= 0) value = value.substring(0, at);
            }
            try {
                return java.net.URLDecoder.decode(value, "UTF-8");
            } catch (java.io.UnsupportedEncodingException | IllegalArgumentException malformed) {
                return null;
            }
        }
        return null;
    }

    /** The URL in OkHttp's description of a request ("Request{method=GET, url=https://…, …}"). */
    static String urlOf(String request) {
        int at = request.indexOf(", url=");
        return at < 0 ? null : request.substring(at + 6);
    }

    /** Whether [url] goes to Twitch's ad server or Amazon's ad system, whatever its scheme, port, user or path. */
    static boolean isAdServer(String url) {
        if (url == null) return false;
        int scheme = url.indexOf("://");
        if (scheme < 0) return false;
        int start = scheme + 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        String host = url.substring(start, end);
        host = host.substring(host.lastIndexOf('@') + 1);
        int port = host.lastIndexOf(':');
        if (port >= 0) host = host.substring(0, port);
        String lower = host.toLowerCase(Locale.ROOT);
        while (lower.endsWith(".")) lower = lower.substring(0, lower.length() - 1);
        return lower.equals(HOST) || lower.equals(AMAZON_ADS) || lower.endsWith("." + AMAZON_ADS);
    }

    /** A bridge: the patch fills this with a call of the request builder's url(String). */
    static void setUrl(Object builder, String url) {
    }

    /** A bridge: the patch fills this with a read of OkHttp's call's request. */
    static Object requestOf(Object call) {
        return null;
    }
}
