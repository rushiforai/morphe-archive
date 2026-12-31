package io.github.sabopura.violatv.ads;

import android.content.Context;
import android.content.SharedPreferences;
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
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import io.github.sabopura.violatv.core.App;
import io.github.sabopura.violatv.core.ByIdentity;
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
    /** PerfProd's public status dashboard, opened only in the user's browser on explicit tap. */
    public static final String PUBLIC_STATUS_URL = "https://status.cdn-perfprod.com";
    /** Health states aligned with Palette.health indices: red (long-term outage), amber (temporary outage), green (online), grey (unchecked). */
    public static final int STATE_DOWN_LONG = 0;
    public static final int STATE_DOWN_TEMP = 1;
    public static final int STATE_ONLINE = 2;
    public static final int STATE_UNCHECKED = 3;
    static final int TIER_STABLE = 0;
    static final int TIER_OCCASIONAL = 1;
    static final int TIER_DEPRECATED = 2;
    static final long RETRY_DOWN_MILLIS = 15_000;
    static final long DOWN_MILLIS = 5 * 60_000;
    static final long TEMP_LOCK_MILLIS = 30 * 60_000L;
    static final long DEPRECATED_FRESH_MILLIS = 30 * 60_000L;
    static final int CHECK_MILLIS = 3_000;
    static final int MAX_CUSTOM_PROBES = 3;
    static long probeJoinMillis = CHECK_MILLIS + 1_500L;
    static final String WHEN_ALWAYS = "always";
    static final String CUSTOM = "custom";
    static final String TWITCH_PLAYLIST_HOST = "playlist.ttvnw.net";
    static final String HEALTH_FILE = "violatv_proxy_health";
    static final String HEALTH_CHECKED_AT = "checked_at";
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
    /** Each preset's option value and address, ordered by historical reliability. Their hosts are the feature's destinations in the registry. */
    static final String[][] PRESETS = {
            {"luminous_asia", "https://as.luminous.dev/live/{channel}" + QUERY},
            {"luminous_europe", "https://eu.luminous.dev/live/{channel}" + QUERY},
            {"perfprod_asia", "https://lb-as.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_europe", "https://lb-eu.cdn-perfprod.com/live/{channel}" + QUERY},
            {"perfprod_north_america", "https://lb-na.cdn-perfprod.com/live/{channel}" + QUERY},
    };
    static final int[] PRESET_TIERS = {
            TIER_STABLE, TIER_STABLE, TIER_STABLE, TIER_OCCASIONAL, TIER_DEPRECATED,
    };
    public static final int PRESET_COUNT = PRESETS.length;
    static final Pattern USHER = Pattern.compile("^https://usher\\.ttvnw\\.net(/api/(?:v2/)?channel/hls/([^/?#.]+)\\.m3u8.*)$");
    /** Failures cool down a host. A playable master is evidence only for that particular route. */
    private static final Map<String, Long> DOWN_AT = new HashMap<>();
    private static final Map<String, Integer> FAILS = new HashMap<>();
    /** Per-host health history (persisted to [HEALTH_FILE] only for built-in presets; custom URLs remain in memory only). */
    private static final Map<String, HostHealth> HEALTH = new HashMap<>();
    private static boolean healthLoaded;
    private static long lastCheckedAt;
    private static final AtomicBoolean CHECKING = new AtomicBoolean();
    private static final CopyOnWriteArrayList<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static final Pattern URI_ATTRIBUTE = Pattern.compile("(?i)\\bURI\\s*=\\s*(?:\"([^\"]+)\")?");
    /** Desired routes, by IVS request. IVS itself fetches Twitch, which is also the safe fallback. */
    static final ByIdentity<Route> ROUTED = new ByIdentity<>();

    static final class Route {
        final String url;
        final String body;

        Route(String url, String body) {
            this.url = url;
            this.body = body;
        }
    }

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
            ROUTED.remove(request);
            // A channel the viewer supports (A8) plays from Twitch, with its ads.
            // With "Only during ads" while A1 works, normal opens stay on Twitch and A1 asks the proxy only during ads.
            if (!on() || !atOpen() || url != null && Support.watches(StitchedAds.channelOf(url))) return url;
            long now = StitchedAds.now();
            for (String candidate : addresses()) {
                String proxied = proxied(url, candidate);
                if (proxied == null) continue;
                String body = loadMaster(proxied, now);
                if (body != null) {
                    ORIGINS.put(proxied, url);
                    ROUTED.put(request, new Route(proxied, body));
                    // Never give the proxy URL to IVS: its HTTP client follows redirects outside our checks.
                    return url;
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
     * Normalized https media playlist address inside a proxy's master playlist ([masterUrl]), resolving relative paths
     * against [masterUrl], or null when it is not https without userinfo on Twitch's own playlist domain (no custom port)
     * or, for a custom proxy, on [masterUrl]'s host or a subdomain of it.
     */
    static String variantUrl(String url, String masterUrl) {
        if (url == null) return null;
        try {
            URI raw = new URI(url);
            URI uri;
            if (!raw.isAbsolute()) {
                if (masterUrl == null || url.startsWith("//")) return null;
                uri = new URI(masterUrl).resolve(raw);
            } else {
                uri = raw;
            }
            String candidate = uri.toString();
            String host = uri.getHost();
            if (!"https".equalsIgnoreCase(uri.getScheme()) || host == null || uri.getRawUserInfo() != null) return null;
            String lower = host.toLowerCase(Locale.ROOT);
            if ((lower.equals(TWITCH_PLAYLIST_HOST) || lower.endsWith("." + TWITCH_PLAYLIST_HOST)) && uri.getPort() == -1) {
                return candidate;
            }
            if (!customPicked() || masterUrl == null) return null;
            if (hostOf(candidate).equalsIgnoreCase(hostOf(masterUrl))) return candidate;
            URI masterUri = new URI(masterUrl);
            String masterHost = masterUri.getHost();
            if (!"https".equalsIgnoreCase(masterUri.getScheme()) || masterHost == null) return null;
            String masterLower = masterHost.toLowerCase(Locale.ROOT);
            int port = uri.getPort();
            boolean portAllowed = port == -1 || port == masterUri.getPort();
            return portAllowed && masterLower.indexOf('.') > 0 && lower.endsWith("." + masterLower) ? candidate : null;
        } catch (URISyntaxException | IllegalArgumentException invalid) {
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
            return (japanese
                    ? "有効なカスタム URL: " + valid.size() + " 件（無効な " + ignored + " 行は無視されます）"
                    : valid.size() + " custom URL(s) ready (" + ignored + " invalid line(s) ignored).")
                    + customProbeSuffix(valid, japanese);
        }
        return (japanese
                ? "有効なカスタム URL: " + valid.size() + " 件（上から順に試します）"
                : valid.size() + " custom URL(s) ready (tried in order).")
                + customProbeSuffix(valid, japanese);
    }

    /** Returns -2 when no URL in [urls] has been checked, -1 when all checked failed, or best latency ms (>=0) when online. */
    private static int customBestMsLocked(Collection<String> urls) {
        boolean checked = false;
        boolean ok = false;
        int bestMs = 0;
        for (String url : urls) {
            HostHealth h = HEALTH.get(hostOf(url));
            if (h == null) continue;
            checked = true;
            if (h.lastOk) {
                ok = true;
                if (h.lastMs > 0 && (bestMs == 0 || h.lastMs < bestMs)) bestMs = h.lastMs;
            }
        }
        return !checked ? -2 : ok ? bestMs : -1;
    }

    private static synchronized String customProbeSuffix(Set<String> valid, boolean japanese) {
        int bestMs = customBestMsLocked(valid);
        if (bestMs == -2) return "";
        if (bestMs >= 0) {
            return japanese
                    ? " • 応答確認済み" + msTag(bestMs, true)
                    : " • Answering" + msTag(bestMs, false);
        }
        return japanese ? " • 応答なし" : " • Unreachable";
    }

    /** The address of the proxy the viewer picked (for their own, its first valid https line), or null. */
    static String address() {
        String picked = Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER);
        for (String[] preset : PRESETS) if (preset[0].equals(picked)) return preset[1];
        List<String> custom = customAddresses();
        return custom.isEmpty() ? null : custom.get(0);
    }

    /** Ordered proxy templates to try: the viewer's choice first (unless it is a long-term dead preset), plus healthy leading preset fallbacks. */
    static List<String> addresses() {
        String first = address();
        if (first == null) return Collections.emptyList();
        List<String> list = new ArrayList<>(FALLBACK_PRESETS + 2);
        if (!customPicked()) {
            int idx = presetIndex(Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER));
            boolean demoteFirst = idx >= 0 && PRESET_TIERS[idx] == TIER_DEPRECATED
                    && !isPresetOnlineNow(idx, StitchedAds.now(), System.currentTimeMillis());
            if (!demoteFirst) list.add(first);
            for (int i = 0; i < FALLBACK_PRESETS; i++) {
                String preset = PRESETS[i][1];
                if (!list.contains(preset)) list.add(preset);
            }
            if (demoteFirst) list.add(first);
        } else {
            list.add(first);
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

    /** Whether the proxy at [proxied]'s host is currently cooling down ([RETRY_DOWN_MILLIS] on 1st miss, [DOWN_MILLIS] on 2+). */
    static synchronized boolean down(String proxied, long now) {
        String host = hostOf(proxied);
        Long at = DOWN_AT.get(host);
        if (at == null) return false;
        Integer fails = FAILS.get(host);
        long cooldown = fails != null && fails >= 2 ? DOWN_MILLIS : RETRY_DOWN_MILLIS;
        return now - at < cooldown;
    }

    /** Records whether a fetch against [proxied] answered (1st failure rests [RETRY_DOWN_MILLIS], 2+ rests [DOWN_MILLIS], success resets). */
    static synchronized void note(String proxied, boolean ok, long now) {
        noteProbe(proxied, new ProbeResult(ok, 0, 0), now, System.currentTimeMillis(), App.context());
    }

    static synchronized void noteProbe(String proxied, ProbeResult res, long monoNow, long wallNow, Context context) {
        Context ctx = context != null ? context : App.context();
        loadHealthLocked(ctx);
        String host = hostOf(proxied);
        if (DOWN_AT.size() >= KEPT_HOSTS) {
            DOWN_AT.clear();
            FAILS.clear();
        }
        if (res.ok) {
            DOWN_AT.remove(host);
            FAILS.remove(host);
        } else {
            Integer prev = FAILS.get(host);
            FAILS.put(host, prev == null ? 1 : prev + 1);
            DOWN_AT.put(host, monoNow);
        }
        if (HEALTH.size() >= KEPT_HOSTS) {
            HEALTH.keySet().removeIf(h -> presetIndexOfHost(h) < 0);
        }
        HostHealth prev = HEALTH.get(host);
        int okCount = (prev == null ? 0 : prev.okCount) + (res.ok ? 1 : 0);
        int totalCount = (prev == null ? 0 : prev.totalCount) + 1;
        int ms = res.ms > 0 ? res.ms : (res.ok && prev != null ? prev.lastMs : 0);
        HostHealth next = new HostHealth(res.ok, res.code, ms, wallNow, okCount, totalCount);
        HEALTH.put(host, next);
        lastCheckedAt = Math.max(lastCheckedAt, wallNow);
        savePresetHealthLocked(ctx, host, next);
    }

    /** Each open needs its own checked master. Only failures are shared between requests. */
    static String loadMaster(String proxied, long now) {
        if (down(proxied, now)) return null;
        String body = answers(proxied);
        if (body == null) return null;
        note(proxied, !body.isEmpty(), now);
        return body.isEmpty() ? null : body;
    }

    static String hostOf(String url) {
        int start = url.indexOf("://") + 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        return url.substring(0, end).toLowerCase(Locale.ROOT);
    }

    static final class ProbeResult {
        final boolean ok;
        final int code;
        final int ms;

        ProbeResult(boolean ok, int code, int ms) {
            this.ok = ok;
            this.code = code;
            this.ms = ms;
        }
    }

    static final class HostHealth {
        final boolean lastOk;
        final int lastCode;
        final int lastMs;
        final long wallAt;
        final int okCount;
        final int totalCount;

        HostHealth(boolean lastOk, int lastCode, int lastMs, long wallAt, int okCount, int totalCount) {
            this.lastOk = lastOk;
            this.lastCode = lastCode;
            this.lastMs = lastMs;
            this.wallAt = wallAt;
            this.okCount = okCount;
            this.totalCount = totalCount;
        }

        String encode() {
            return (lastOk ? "1" : "0") + "," + lastCode + "," + lastMs + "," + wallAt + "," + okCount + "," + totalCount;
        }

        static HostHealth decode(String raw) {
            if (raw == null) return null;
            String[] parts = raw.split(",");
            if (parts.length != 6) return null;
            try {
                return new HostHealth(
                        "1".equals(parts[0]),
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]),
                        Long.parseLong(parts[3]),
                        Integer.parseInt(parts[4]),
                        Integer.parseInt(parts[5]));
            } catch (NumberFormatException corrupt) {
                return null;
            }
        }
    }

    /** Status, selectability, and human-readable track record + live summary for one server option in SettingsActivity. */
    public static final class OptionInfo {
        public final int state;
        public final boolean selectable;
        public final String summary;

        public OptionInfo(int state, boolean selectable, String summary) {
            this.state = state;
            this.selectable = selectable;
            this.summary = summary;
        }
    }

    public static String presetValue(int index) {
        return PRESETS[index][0];
    }

    private static int presetIndex(String value) {
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i][0].equals(value)) return i;
        }
        return -1;
    }

    private static int presetIndexOfHost(String host) {
        for (int i = 0; i < PRESETS.length; i++) {
            if (hostOf(PRESETS[i][1]).equals(host)) return i;
        }
        return -1;
    }

    private static void loadHealthLocked(Context ctx) {
        if (healthLoaded || ctx == null) return;
        SharedPreferences prefs = ctx.getSharedPreferences(HEALTH_FILE, Context.MODE_PRIVATE);
        if (prefs == null) return;
        healthLoaded = true;
        lastCheckedAt = Math.max(lastCheckedAt, prefs.getLong(HEALTH_CHECKED_AT, 0L));
        for (String[] preset : PRESETS) {
            String host = hostOf(preset[1]);
            if (HEALTH.containsKey(host)) continue;
            HostHealth stored = HostHealth.decode(prefs.getString(preset[0], null));
            if (stored != null) HEALTH.put(host, stored);
        }
    }

    private static void savePresetHealthLocked(Context ctx, String host, HostHealth health) {
        int index = presetIndexOfHost(host);
        if (index < 0 || ctx == null) return;
        SharedPreferences prefs = ctx.getSharedPreferences(HEALTH_FILE, Context.MODE_PRIVATE);
        if (prefs == null) return;
        prefs.edit()
                .putString(PRESETS[index][0], health.encode())
                .putLong(HEALTH_CHECKED_AT, lastCheckedAt)
                .apply();
    }

    private static synchronized boolean isPresetOnlineNow(int index, long monoNow, long wallNow) {
        String template = PRESETS[index][1];
        if (down(template, monoNow)) return false;
        HostHealth h = HEALTH.get(hostOf(template));
        if (h == null || !h.lastOk) return false;
        return PRESET_TIERS[index] != TIER_DEPRECATED || wallNow - h.wallAt < DEPRECATED_FRESH_MILLIS;
    }

    private static boolean hasAlternativePresetLocked(int excludeIndex, long monoNow, long wallNow) {
        for (int i = 0; i < PRESETS.length; i++) {
            if (i == excludeIndex) continue;
            if (PRESET_TIERS[i] == TIER_DEPRECATED) {
                if (isPresetOnlineNow(i, monoNow, wallNow)) return true;
                continue;
            }
            String template = PRESETS[i][1];
            HostHealth h = HEALTH.get(hostOf(template));
            boolean freshDown = down(template, monoNow) || (h != null && !h.lastOk && wallNow - h.wallAt < TEMP_LOCK_MILLIS);
            if (!freshDown) return true;
        }
        return false;
    }

    private static String msTag(int ms, boolean japanese) {
        if (ms <= 0) return "";
        return japanese ? "（" + ms + " ms）" : " (" + ms + " ms)";
    }

    /** Evaluates current live/cached status and historical reliability for [value] without making any network call. */
    public static synchronized OptionInfo optionInfo(Context context, String value, boolean japanese) {
        return optionInfoAt(context, value, japanese, StitchedAds.now(), System.currentTimeMillis());
    }

    static synchronized OptionInfo optionInfoAt(Context context, String value, boolean japanese, long monoNow, long wallNow) {
        loadHealthLocked(context != null ? context : App.context());
        if (CUSTOM.equals(value)) {
            List<String> custom = customAddresses();
            if (custom.isEmpty()) {
                return new OptionInfo(STATE_UNCHECKED, true,
                        japanese ? "自分の HTTPS URL を指定" : "Use your own HTTPS URL");
            }
            int bestMs = customBestMsLocked(custom);
            if (bestMs == -2) {
                return new OptionInfo(STATE_UNCHECKED, true,
                        japanese ? "自分の HTTPS URL（" + custom.size() + " 件設定済み）"
                                : "Your HTTPS URL (" + custom.size() + " configured)");
            }
            if (bestMs >= 0) {
                return new OptionInfo(STATE_ONLINE, true,
                        japanese ? "稼働中" + msTag(bestMs, true) + " • カスタム URL " + custom.size() + " 件"
                                : "Online" + msTag(bestMs, false) + " • " + custom.size() + " custom URL(s)");
            }
            return new OptionInfo(STATE_DOWN_TEMP, true,
                    japanese ? "応答なし • カスタム URL " + custom.size() + " 件"
                            : "Unreachable • " + custom.size() + " custom URL(s)");
        }
        int index = presetIndex(value);
        if (index < 0) {
            return new OptionInfo(STATE_UNCHECKED, true, "");
        }
        String template = PRESETS[index][1];
        int tier = PRESET_TIERS[index];
        HostHealth h = HEALTH.get(hostOf(template));
        String code = h != null && !h.lastOk && h.lastCode > 0
                ? (japanese ? "（HTTP " + h.lastCode + "）" : " (HTTP " + h.lastCode + ")")
                : "";
        if (tier == TIER_DEPRECATED) {
            if (isPresetOnlineNow(index, monoNow, wallNow)) {
                return new OptionInfo(STATE_ONLINE, true,
                        japanese ? "稼働中" + msTag(h.lastMs, true) + " • 長期停止から応答確認"
                                : "Online" + msTag(h.lastMs, false) + " • Answering again");
            }
            return new OptionInfo(STATE_DOWN_LONG, false,
                    japanese ? "長期停止中" + code + " • 数か月応答なし（非推奨）"
                            : "Long-term outage" + code + " • Offline for months (not recommended)");
        }
        boolean occasional = tier == TIER_OCCASIONAL;
        boolean currentlyDown = down(template, monoNow) || (h != null && !h.lastOk);
        if (currentlyDown) {
            boolean freshDown = down(template, monoNow) || (wallNow - h.wallAt < TEMP_LOCK_MILLIS);
            if (freshDown) {
                if (hasAlternativePresetLocked(index, monoNow, wallNow)) {
                    String suffix = occasional
                            ? (japanese ? " • 普段は稼働（年間99%・復旧後に選択可）" : " • Usually up (99% yearly, back soon)")
                            : (japanese ? " • 普段は安定（復旧後に選択可）" : " • Usually stable (selectable when back)");
                    return new OptionInfo(STATE_DOWN_TEMP, false, (japanese ? "一時応答なし" : "Temporarily unreachable") + code + suffix);
                }
                return new OptionInfo(STATE_DOWN_TEMP, true,
                        japanese ? "応答なし" + code + " • 端末の通信を確認してください"
                                : "Unreachable" + code + " • Check device connection");
            }
            String staleTrack = occasional ? (japanese ? "普段は稼働（年間99%・再確認可）" : "Usually up (99% yearly, re-check)")
                    : (japanese ? "普段は安定（再確認可）" : "Usually stable (re-check available)");
            return new OptionInfo(STATE_DOWN_TEMP, true, (japanese ? "前回は応答なし • " : "Unreachable last check • ") + staleTrack);
        }
        if (h != null) {
            String tally = japanese ? "（成功 " + h.okCount + "/" + h.totalCount + "）" : " (" + h.okCount + "/" + h.totalCount + " ok)";
            String track = occasional ? (japanese ? "年間99%稼働" : "99% yearly") : (japanese ? "普段は安定" : "Usually stable");
            return new OptionInfo(STATE_ONLINE, true, (japanese ? "稼働中" : "Online") + msTag(h.lastMs, japanese) + " • " + track + tally);
        }
        String usual = occasional ? (japanese ? "普段は稼働（年間99%）" : "Usually up (99% yearly)") : (japanese ? "普段は安定稼働" : "Usually stable");
        return new OptionInfo(STATE_UNCHECKED, true, (japanese ? "未確認 • " : "Not checked yet • ") + usual);
    }

    /** Reassuring failover banner when the viewer's saved preset is temporarily or long-term unreachable, or null when healthy. */
    public static synchronized String activeFallbackNotice(Context context, boolean japanese) {
        if (customPicked()) return null;
        OptionInfo active = optionInfo(context, Settings.choice(Features.CHOICE_ADS_PLAYLIST_PROXY_SERVER), japanese);
        if (active.state == STATE_DOWN_TEMP) {
            return japanese
                    ? "選択中のサーバーは一時応答がないため、復旧するまで稼働中の別サーバーへ自動で切り替えます。"
                    : "Your selected server is temporarily unreachable; ViolaTV automatically switches to a working preset until it recovers.";
        }
        if (active.state == STATE_DOWN_LONG) {
            return japanese
                    ? "選択中のサーバーは長期停止中のため、稼働中の別サーバーを優先して使います。上のサーバーへの変更をおすすめします。"
                    : "Your selected server is in a long-term outage; ViolaTV uses working presets first. Switching to a server above is recommended.";
        }
        return null;
    }

    /** Short relative timestamp of the latest proxy check/use on this device, for the status card header. */
    public static synchronized String lastCheckedLabel(Context context, boolean japanese) {
        return lastCheckedLabelAt(context, japanese, System.currentTimeMillis());
    }

    static synchronized String lastCheckedLabelAt(Context context, boolean japanese, long wallNow) {
        loadHealthLocked(context != null ? context : App.context());
        if (lastCheckedAt <= 0L) return japanese ? "未確認" : "Not checked";
        long age = Math.max(0L, wallNow - lastCheckedAt);
        if (age < 60_000L) return japanese ? "たった今確認" : "Checked just now";
        if (age < 3_600_000L) {
            long m = age / 60_000L;
            return japanese ? m + " 分前に確認" : "Checked " + m + "m ago";
        }
        if (age < 86_400_000L) {
            long h = age / 3_600_000L;
            return japanese ? h + " 時間前に確認" : "Checked " + h + "h ago";
        }
        long d = age / 86_400_000L;
        return japanese ? d + " 日前に確認" : "Checked " + d + "d ago";
    }

    public static void addListener(Runnable listener) {
        LISTENERS.addIfAbsent(listener);
    }

    public static void removeListener(Runnable listener) {
        LISTENERS.remove(listener);
    }

    static void notifyListeners() {
        for (Runnable listener : LISTENERS) listener.run();
    }

    public static boolean isChecking() {
        return CHECKING.get();
    }

    /** Runs a live parallel probe of all built-in presets (plus active channel-template custom URLs when Custom URL is picked). */
    public static boolean checkAllAsync(Context context, Consumer<Runnable> postUi) {
        if (!CHECKING.compareAndSet(false, true)) return false;
        Context appCtx = context != null && context.getApplicationContext() != null ? context.getApplicationContext() : context;
        Thread runner = new Thread(() -> {
            try {
                checkAllNow(appCtx);
            } finally {
                CHECKING.set(false);
                postUi.accept(PlaylistProxy::notifyListeners);
            }
        }, "violatv-proxy-check");
        runner.setDaemon(true);
        runner.start();
        return true;
    }

    static boolean canProbeCustom(String address) {
        return hasPlaceholder(address, CHANNEL_TOKENS) && !hasPlaceholder(address, URL_TOKENS);
    }

    static void checkAllNow(Context context) {
        List<String> targets = new ArrayList<>(PRESETS.length + MAX_CUSTOM_PROBES);
        for (String[] preset : PRESETS) targets.add(replacePlaceholders(preset[1], CHANNEL_TOKENS, "twitch"));
        if (customPicked()) {
            int added = 0;
            for (String url : customAddresses()) {
                if (canProbeCustom(url) && added++ < MAX_CUSTOM_PROBES) {
                    targets.add(replacePlaceholders(url, CHANNEL_TOKENS, "twitch"));
                }
            }
        }
        ProbeResult[] results = new ProbeResult[targets.size()];
        Thread[] workers = new Thread[targets.size()];
        for (int i = 0; i < targets.size(); i++) {
            final int index = i;
            final String target = targets.get(i);
            Thread worker = new Thread(() -> results[index] = HttpProbe.transport.apply(target), "violatv-proxy-probe-" + i);
            worker.setDaemon(true);
            workers[i] = worker;
            worker.start();
        }
        long deadline = StitchedAds.now() + probeJoinMillis;
        for (Thread worker : workers) {
            long left = deadline - StitchedAds.now();
            if (left > 0L) joinQuietly(worker, left);
        }
        long monoNow = StitchedAds.now();
        long wallNow = System.currentTimeMillis();
        for (int i = 0; i < targets.size(); i++) {
            ProbeResult res = results[i] != null ? results[i] : new ProbeResult(false, 0, CHECK_MILLIS);
            noteProbe(targets.get(i), res, monoNow, wallNow, context);
        }
    }

    static void joinQuietly(Thread worker, long timeoutMs) {
        try {
            worker.join(timeoutMs);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Asks [url] once, on IVS's network thread or the settings status check, and reads only the answer's status and
     * latency: a proxy that refuses (403) or fails (5xx) would leave the player with nothing to play. A 404 is the
     * channel being offline, which Twitch would answer too.
     */
    static final class HttpProbe {
        static volatile Function<String, ProbeResult> transport = HttpProbe::open;

        private HttpProbe() {
        }

        static ProbeResult open(String url) {
            long started = System.nanoTime();
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setInstanceFollowRedirects(false);
                connection.setConnectTimeout(CHECK_MILLIS);
                // A proxy that takes the connection but never answers would otherwise hold IVS here.
                connection.setReadTimeout(CHECK_MILLIS);
                int code = connection.getResponseCode();
                int ms = Math.max(1, (int) ((System.nanoTime() - started) / 1_000_000L));
                return new ProbeResult(usable(code), code, ms);
            } catch (IOException | RuntimeException unreachable) {
                int ms = Math.max(1, (int) ((System.nanoTime() - started) / 1_000_000L));
                return new ProbeResult(false, 0, ms);
            } finally {
                if (connection != null) connection.disconnect();
            }
        }
    }

    /** A checked master, empty on failure, or null for an offline channel (404) that should not cool the host. */
    static String answers(String url) {
        try {
            String response = StitchedAds.fetchText(url, null, StitchedAds.MOST, StitchedAds.now() + CHECK_MILLIS);
            String text = checkedMaster(response, url);
            return text == null ? "" : text;
        } catch (java.io.FileNotFoundException offline) {
            return null;
        } catch (IOException | RuntimeException unavailable) {
            return "";
        }
    }

    /** IVS may choose any line or URI attribute. Unlike the ad-break picker, require the entire master to be safe. */
    private static String checkedMaster(String text, String url) {
        if (!text.startsWith("#EXTM3U\n") && !text.startsWith("#EXTM3U\r\n") || Master.read(text).variants.isEmpty()) return null;
        StringBuilder safe = new StringBuilder(text.length());
        for (String raw : text.split("\\r\\n|\\r|\\n")) {
            String line = raw.trim();
            if (line.startsWith("#")) {
                Matcher attr = URI_ATTRIBUTE.matcher(line);
                int start = 0;
                while (attr.find()) {
                    String resolved = variantUrl(attr.group(1), url);
                    if (resolved == null || safe.length() + resolved.length() > StitchedAds.MOST) return null;
                    safe.append(line, start, attr.start(1)).append(resolved);
                    start = attr.end(1);
                }
                safe.append(line, start, line.length());
            } else if (!line.isEmpty()) {
                String resolved = variantUrl(line, url);
                if (resolved == null) return null;
                safe.append(resolved);
            }
            if (safe.length() >= StitchedAds.MOST) return null;
            safe.append('\n');
        }
        return safe.toString();
    }

    static boolean usable(int status) {
        return status >= 200 && status < 300 || status == 404;
    }

    /** Whether [host] (as returned by hostOf, e.g. "https://as.luminous.dev") is currently active and permitted. */
    static boolean allowsHost(String host) {
        if (!on() || host == null) return false;
        for (String candidate : addresses()) {
            if (hostOf(candidate).equals(host)) return true;
        }
        return false;
    }

    static boolean on() {
        return Settings.enabled(FEATURE) && !Guard.failed(FEATURE);
    }

    /** A bridge: the patch fills this with IVS's Request.getUrl(). */
    static String urlOf(Object request) {
        return null;
    }
}
