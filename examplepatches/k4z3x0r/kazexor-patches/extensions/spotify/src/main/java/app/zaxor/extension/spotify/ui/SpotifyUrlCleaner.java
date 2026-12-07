// extensions/spotify/src/main/java/app/zaxor/extension/spotify/ui/SpotifyUrlCleaner.java
// Java / Android API 26+ / Dual-layer Spotify sharing & clipboard URL tracking sanitizer
// Combines best rules from spicetify/morphe-patches & pablobaro/pablobaro-morphe-patches (GPL-3.0).

package app.zaxor.extension.spotify.ui;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.spotify.SpotifySettings;

@SuppressWarnings("unused")
public final class SpotifyUrlCleaner {

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "si", "pi", "pt", "utm_source", "utm_medium", "utm_campaign", "utm_content",
            "utm_term", "utm_id", "fbclid", "gclid", "igshid", "nd", "dlsi"
    ));

    private static final Set<String> SPOTIFY_HOSTS = new HashSet<>(Arrays.asList(
            "open.spotify.com", "play.spotify.com", "spotify.com", "www.spotify.com"
    ));

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    private static final Pattern SPOTIFY_ID_PATTERN = Pattern.compile("[A-Za-z0-9]+");

    private SpotifyUrlCleaner() {
    }

    /** Hooked on ShareResult constructor & ShareLink builder. */
    public static String onShareUrl(String url) {
        if (url == null || !SpotifySettings.isActive("sanitize_sharing_links")) {
            return url;
        }
        return sanitizeUrl(url);
    }

    /** Direct 1-instruction control-flow-safe replacement for ClipData.newPlainText(label, text). */
    public static android.content.ClipData newPlainText(CharSequence label, CharSequence text) {
        CharSequence cleaned = text;
        if (text != null && SpotifySettings.isActive("sanitize_sharing_links")) {
            cleaned = sanitizeText(text.toString());
        }
        return android.content.ClipData.newPlainText(label, cleaned);
    }

    /** Direct 1-instruction replacement for Intent.putExtra(String, String) on Android Share Sheet intents. */
    public static android.content.Intent putExtra(android.content.Intent intent, String name, String value) {
        if (intent == null) return null;
        String cleaned = value;
        if (value != null && android.content.Intent.EXTRA_TEXT.equals(name)
                && SpotifySettings.isActive("sanitize_sharing_links")) {
            cleaned = sanitizeText(value);
        }
        return intent.putExtra(name, cleaned);
    }

    /** Direct 1-instruction replacement for Intent.putExtra(String, CharSequence) on Android Share Sheet intents. */
    public static android.content.Intent putExtra(android.content.Intent intent, String name, CharSequence value) {
        if (intent == null) return null;
        CharSequence cleaned = value;
        if (value != null && android.content.Intent.EXTRA_TEXT.equals(name)
                && SpotifySettings.isActive("sanitize_sharing_links")) {
            String orig = value.toString();
            String sanitized = sanitizeText(orig);
            if (!orig.equals(sanitized)) {
                cleaned = sanitized;
            }
        }
        return intent.putExtra(name, cleaned);
    }

    /** Converts a Spotify URI (e.g. spotify:track:<id> or spotify:user:<uid>:playlist:<id>) into a canonical zero-tracking URL. */
    public static String buildCanonicalSpotifyUrl(String spotifyUri) {
        if (spotifyUri == null || !spotifyUri.startsWith("spotify:")) return null;
        String[] parts = spotifyUri.split(":", -1);
        final String kind;
        final String id;
        if (parts.length == 3) {
            kind = parts[1];
            id = parts[2];
        } else if (parts.length == 5 && "user".equals(parts[1]) && "playlist".equals(parts[3])) {
            kind = "playlist";
            id = parts[4];
        } else {
            return null;
        }
        if (id.isEmpty() || !SPOTIFY_ID_PATTERN.matcher(id).matches()) return null;
        if ("track".equals(kind) || "album".equals(kind) || "playlist".equals(kind)
                || "artist".equals(kind) || "episode".equals(kind) || "show".equals(kind)) {
            return "https://open.spotify.com/" + kind + "/" + id;
        }
        return null;
    }

    public static String sanitizeText(String text) {
        if (text == null || text.isEmpty()) return text;
        Matcher m = URL_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer(text.length());
        boolean changed = false;
        while (m.find()) {
            String orig = m.group();
            String cleaned = sanitizeUrl(orig);
            if (!orig.equals(cleaned)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    public static String sanitizeUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        final URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException ignored) {
            return url;
        }
        String scheme = uri.getScheme();
        String host = uri.getHost();
        String rawQuery = uri.getRawQuery();
        if (scheme == null || host == null || rawQuery == null) return url;
        if (!("https".equalsIgnoreCase(scheme) || "http".equalsIgnoreCase(scheme))) return url;
        if (!SPOTIFY_HOSTS.contains(host.toLowerCase(Locale.ROOT))) return url;

        StringBuilder kept = new StringBuilder();
        boolean changed = false;
        for (String part : rawQuery.split("&", -1)) {
            int eq = part.indexOf('=');
            String name = (eq < 0 ? part : part.substring(0, eq)).toLowerCase(Locale.ROOT);
            if (TRACKING_PARAMS.contains(name) || name.startsWith("utm_")) {
                changed = true;
            } else if (!part.isEmpty()) {
                if (kept.length() > 0) kept.append('&');
                kept.append(part);
            }
        }
        if (!changed) return url;
        int qStart = url.indexOf('?');
        if (qStart < 0) return url;
        int fragStart = url.indexOf('#', qStart);
        String prefix = url.substring(0, qStart);
        String suffix = fragStart < 0 ? "" : url.substring(fragStart);
        return kept.length() == 0 ? prefix + suffix : prefix + "?" + kept + suffix;
    }
}
