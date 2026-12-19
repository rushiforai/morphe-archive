package io.github.sabopura.violatv.ads;

import android.view.View;
import android.widget.TextView;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;
import io.github.sabopura.violatv.core.Settings;

/**
 * Feature A6. Twitch serves a live stream's playlist (where its ads are stitched in) from its usher server, as
 * seen from the viewer's country. While the switch is on, the players (Android and React Native, and their
 * preloads, which all fetch through IVS's network client) fetch a live stream's master playlist from the proxy
 * the viewer picked instead: one of [PRESETS] (automatically failing over across the healthy leading presets when
 * the picked preset is down or also gets ads), or their own address.
 * An address may hold {channel} (only the channel's name goes to the proxy), {url} (Twitch's whole address, with
 * its playback token), or neither (the proxy's address stands in for Twitch's server, with the same path and
 * query). A proxy that can't be reached or answers with an error is left out for [DOWN_MILLIS], so another preset
 * or Twitch serves the stream meanwhile.
 */
public final class PlaylistProxy {
    private static final int FEATURE = Features.ADS_PLAYLIST_PROXY;
    static final long DOWN_MILLIS = 5 * 60_000;
    static final long UP_MILLIS = 60_000;
    static final int CHECK_MILLIS = 3_000;
    static final String WHEN_ALWAYS = "always";
    static final String CUSTOM = "custom";
    static final String TWITCH_PLAYLIST_HOST = "playlist.ttvnw.net";
    /** Number of leading presets in [PRESETS] tried as automatic fallbacks when any built-in preset is selected. */
    static final int FALLBACK_PRESETS = 3;
    private static final int KEPT_HOSTS = 32;
    private static final int KEPT_ORIGINS = 32;
    /** Channel placeholders accepted in custom proxy URLs (ViolaTV, Xtra, PurpleTV, TTV LOL conventions; longer tokens first). */
    static final String[] CHANNEL_TOKENS = {"${channel}", "{channel}", "$channel", "[channel]", "%s"};
    /** Full-URL placeholders accepted in custom proxy URLs (longer tokens first). */
    static final String[] URL_TOKENS = {"${url}", "{url}", "$url"};
    /** What the presets ask for besides the channel, as Sabopura's stream proxy does. */
    static final String QUERY = "?allow_source=true&allow_audio_only=true&fast_bread=true&type=any&player=twitchweb";
    /** Each preset's option value and address, healthy ad-free regions first. Their hosts are the feature's destinations in the registry. */
    static final String[][] PRESETS = {
            {"luminous_asia", "https://as.luminous.dev/live/{channel}" + QUERY},
            {"luminous_europe", "https://eu.luminous.dev/live/{channel}" + QUERY},
            {"perfprod_asia", "https://lb-as.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_europe", "https://lb-eu.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_north_america", "https://lb-na.cdn-perfprod.com/live/{channel}" + QUERY},
    };
    static final Pattern USHER = Pattern.compile("^https://usher\\.ttvnw\\.net(/api/(?:v2/)?channel/hls/([^/?#.]+)\\.m3u8.*)$");
    /** Per-host monotonic timestamps of when each proxy host was last found down or up. */
    private static final Map<String, Long> DOWN_AT = new HashMap<>();
    private static final Map<String, Long> UP_AT = new HashMap<>();
    /** Original usher master URLs for master requests rewritten at stream open ("always" mode), so A1 still guards them. */
    static final Map<String, String> ORIGINS = Collections.synchronizedMap(new LinkedHashMap<String, String>(16, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
            return size() > KEPT_ORIGINS;
        }
    });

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
            // With "Only during ads" while A1 works, normal opens stay on Twitch and A1 asks the proxy only during ads.
            if (!on() || !atOpen() || url != null && Support.watches(StitchedAds.channelOf(url))) return url;
            long now = StitchedAds.now();
            for (String candidate : addresses()) {
                String proxied = proxied(url, candidate);
                if (proxied != null && reachable(proxied, now)) {
                    ORIGINS.put(proxied, url);
                    return proxied;
                }
            }
        } catch (Throwable error) {
            // Before [read] only the bridge ran, which throws nothing checked.
            if (!read && error instanceof Error) throw (Error) error;
            if (!read) throw (RuntimeException) error;
            Guard.failed(FEATURE, error);
        }
        return url;
    }

    /** Whether live streams open through the proxy from the start ("always", or when A1 is off and cannot switch mid-stream). */
    static boolean atOpen() {
        return WHEN_ALWAYS.equals(Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_WHEN)) || !StitchedAds.on();
    }

    /** Twitch's original usher master URL when [url] was rewritten by this proxy at open, else [url]. */
    static String usherOf(String url) {
        String origin = url == null ? null : ORIGINS.get(url);
        return origin != null ? origin : url;
    }

    /**
     * Ordered healthy proxied master playlist addresses to try during an ad break on [masterUrl], starting with the
     * viewer's picked preset and failing over across the other healthy leading presets (skipping [openedUrl] if the
     * stream already opened through that proxy in "always" mode). For custom URLs, only those custom URLs are ever used.
     */
    static List<String> forBreakCandidates(String masterUrl, String openedUrl) {
        try {
            if (!on() || !StitchedAds.on() || atOpen() && openedUrl == null) return Collections.emptyList();
            long now = StitchedAds.now();
            List<String> out = new ArrayList<>(FALLBACK_PRESETS + 1);
            for (String candidate : addresses()) {
                String proxied = proxied(masterUrl, candidate);
                if (proxied != null && !proxied.equals(openedUrl) && !down(proxied, now)) out.add(proxied);
            }
            return out;
        } catch (Throwable error) {
            Guard.failed(FEATURE, error);
            return Collections.emptyList();
        }
    }

    /**
     * [url], a media playlist address inside a proxy's master playlist ([masterUrl]), or null when it is not https
     * without userinfo on Twitch's own playlist domain (no custom port) or, for a custom proxy, on [masterUrl]'s host.
     */
    static String variantUrl(String url, String masterUrl) {
        if (url == null) return null;
        try {
            URI uri = new URI(url);
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || uri.getRawUserInfo() != null) return null;
            String lower = host.toLowerCase(Locale.ROOT);
            if ((lower.equals(TWITCH_PLAYLIST_HOST) || lower.endsWith("." + TWITCH_PLAYLIST_HOST)) && uri.getPort() == -1) return url;
            return customPicked() && masterUrl != null && hostOf(url).equalsIgnoreCase(hostOf(masterUrl)) ? url : null;
        } catch (URISyntaxException invalid) {
            return null;
        }
    }

    /** Whether the viewer chose "Custom URL" rather than a built-in preset. */
    static boolean customPicked() {
        return CUSTOM.equals(Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
    }

    /** Valid normalized custom proxy addresses entered by the viewer, in line order without duplicates. */
    static List<String> customAddresses() {
        List<String> list = new ArrayList<>();
        for (String line : Settings.words(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS)) {
            String normalized = normalizeCustom(line);
            if (normalized != null && !list.contains(normalized)) list.add(normalized);
        }
        return list;
    }

    /** Normalizes one custom proxy line (accepting bare host/path as https://), or null when invalid or non-https. */
    static String normalizeCustom(String raw) {
        String trimmed = Settings.trim(raw);
        if (trimmed.isEmpty() || Settings.SPACES.matcher(trimmed).find()) return null;
        String rest;
        int schemeEnd = trimmed.indexOf("://");
        if (schemeEnd >= 0) {
            if (!"https".equalsIgnoreCase(trimmed.substring(0, schemeEnd))) return null;
            rest = trimmed.substring(schemeEnd + 3);
        } else {
            rest = trimmed;
        }
        int authorityEnd = rest.length();
        for (int i = 0; i < rest.length(); i++) {
            if ("/?#".indexOf(rest.charAt(i)) >= 0) {
                authorityEnd = i;
                break;
            }
        }
        String authority = rest.substring(0, authorityEnd);
        if (schemeEnd < 0 && !authority.contains(".")) return null;
        String candidate = "https://" + authority.toLowerCase(Locale.ROOT) + rest.substring(authorityEnd);
        boolean hasToken = hasPlaceholder(candidate, CHANNEL_TOKENS) || hasPlaceholder(candidate, URL_TOKENS);
        if (!hasToken && (candidate.indexOf('?') >= 0 || candidate.indexOf('#') >= 0)) return null;
        String probe = replacePlaceholders(replacePlaceholders(candidate, CHANNEL_TOKENS, "channel"), URL_TOKENS, "url");
        try {
            URI uri = new URI(probe);
            if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null || uri.getRawUserInfo() != null || uri.getPort() > 65535) return null;
            return candidate;
        } catch (URISyntaxException invalid) {
            return null;
        }
    }

    /** Live validation hint shown under the Custom URL field in SettingsActivity (hidden when a preset is picked). */
    public static void status(boolean japanese, TextView out) {
        if (!customPicked()) {
            out.setVisibility(View.GONE);
            return;
        }
        out.setVisibility(View.VISIBLE);
        out.setText(customStatus(japanese));
    }

    static String customStatus(boolean japanese) {
        String[] lines = Settings.words(Features.LIST_ADS_PLAYLIST_PROXY_ADDRESS);
        if (lines.length == 0) {
            return japanese
                    ? "1 行に 1 つ https:// の URL を入れてください（{channel}・$channel・{url} に対応）。"
                    : "Enter one https:// URL per line (supports {channel}, $channel, or {url}).";
        }
        Set<String> valid = new LinkedHashSet<>();
        int ignored = 0;
        for (String line : lines) {
            String normalized = normalizeCustom(line);
            if (normalized != null) valid.add(normalized);
            else ignored++;
        }
        if (valid.isEmpty()) {
            return japanese
                    ? "有効な URL がありません。https:// のアドレス（? がある場合は {channel} か $channel 付き）を入れてください。"
                    : "No valid URL yet. Use an https:// address (include {channel} or $channel when adding query parameters).";
        }
        if (ignored > 0) {
            return japanese
                    ? "有効なカスタム URL: " + valid.size() + " 件（無効な " + ignored + " 行は無視されます）"
                    : valid.size() + " custom URL(s) ready (" + ignored + " invalid line(s) ignored).";
        }
        return japanese
                ? "有効なカスタム URL: " + valid.size() + " 件（上から順に試します）"
                : valid.size() + " custom URL(s) ready (tried in order).";
    }

    /** The address of the proxy the viewer picked (for their own, its first valid https line), or null. */
    static String address() {
        String picked = Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER);
        for (String[] preset : PRESETS) if (preset[0].equals(picked)) return preset[1];
        List<String> custom = customAddresses();
        return custom.isEmpty() ? null : custom.get(0);
    }

    /** Ordered proxy templates to try: the viewer's choice first, plus healthy leading preset fallbacks (or all custom URLs in order). */
    static List<String> addresses() {
        String first = address();
        if (first == null) return Collections.emptyList();
        List<String> list = new ArrayList<>(FALLBACK_PRESETS + 1);
        list.add(first);
        if (!customPicked()) {
            for (int i = 0; i < FALLBACK_PRESETS; i++) {
                String preset = PRESETS[i][1];
                if (!list.contains(preset)) list.add(preset);
            }
        } else {
            for (String extra : customAddresses()) {
                if (!list.contains(extra)) list.add(extra);
            }
        }
        return list;
    }

    static boolean hasPlaceholder(String address, String[] tokens) {
        for (String token : tokens) if (address.contains(token)) return true;
        return false;
    }

    static String replacePlaceholders(String address, String[] tokens, String value) {
        String out = address;
        for (String token : tokens) out = out.replace(token, value);
        return out;
    }

    /** [url] through the proxy at [address], or null for anything but a live stream's master playlist (or a broken query template). */
    static String proxied(String url, String address) throws UnsupportedEncodingException {
        if (url == null || address == null) return null;
        Matcher usher = USHER.matcher(url);
        if (!usher.matches()) return null;
        boolean hasChannel = hasPlaceholder(address, CHANNEL_TOKENS);
        boolean hasUrl = hasPlaceholder(address, URL_TOKENS);
        if (hasChannel || hasUrl) {
            String out = address;
            if (hasChannel) out = replacePlaceholders(out, CHANNEL_TOKENS, URLEncoder.encode(usher.group(2), "UTF-8"));
            if (hasUrl) out = replacePlaceholders(out, URL_TOKENS, URLEncoder.encode(url, "UTF-8"));
            return out;
        }
        if (address.indexOf('?') >= 0 || address.indexOf('#') >= 0) return null;
        String base = address.endsWith("/") ? address.substring(0, address.length() - 1) : address;
        return base + usher.group(1);
    }

    /** Whether the proxy at [proxied]'s host was found down within the last [DOWN_MILLIS]. */
    static synchronized boolean down(String proxied, long now) {
        Long at = DOWN_AT.get(hostOf(proxied));
        return at != null && now - at < DOWN_MILLIS;
    }

    /** Records whether a fetch against [proxied] answered, so a dead proxy host rests for [DOWN_MILLIS] and a live one for [UP_MILLIS]. */
    static synchronized void note(String proxied, boolean ok, long now) {
        String host = hostOf(proxied);
        if (DOWN_AT.size() + UP_AT.size() >= KEPT_HOSTS) {
            DOWN_AT.clear();
            UP_AT.clear();
        }
        if (ok) {
            UP_AT.put(host, now);
            DOWN_AT.remove(host);
        } else {
            DOWN_AT.put(host, now);
            UP_AT.remove(host);
        }
    }

    static synchronized Boolean cachedReachable(String proxied, long now) {
        if (down(proxied, now)) return Boolean.FALSE;
        Long up = UP_AT.get(hostOf(proxied));
        return up != null && now - up < UP_MILLIS ? Boolean.TRUE : null;
    }

    /** Whether the proxy answers without an error, checked at most once every [UP_MILLIS] (and not again for [DOWN_MILLIS] when down). */
    static boolean reachable(String proxied, long now) {
        Boolean cached = cachedReachable(proxied, now);
        if (cached != null) return cached;
        boolean ok = answers(proxied);
        note(proxied, ok, now);
        return ok;
    }

    static String hostOf(String url) {
        int start = url.indexOf("://") + 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        return url.substring(0, end).toLowerCase(Locale.ROOT);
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
