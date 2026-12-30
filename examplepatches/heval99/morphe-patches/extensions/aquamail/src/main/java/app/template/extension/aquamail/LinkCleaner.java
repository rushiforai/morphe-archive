// Based on beepboopmachine/brave-patches (GPL-3.0), https://github.com/beepboopmachine/brave-patches:
// extensions/brave/src/main/java/dev/brave/extension/privacy/UrlStripper.java.
// Modified for Heval's Morphe Patches on 2026-12-20: the parameter list and query handling, reworked for links
// in emails, unit tests.

package app.template.extension.aquamail;

import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Cleans links opened from a message before the mail app (Aqua Mail, BlueMail) hands them to the browser: Outlook Safe Links
 * and Google redirect wrappers are unwrapped to the link they point to, and marketing / click-id
 * query parameters are removed. Only http and https links are touched; the path, every other
 * parameter (in order) and the fragment stay. Never throws: on any problem the input is returned.
 */
public final class LinkCleaner {
    private static final Set<String> TRACKING_EXACT = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "twclid", "yclid",
            "mc_eid", "mc_cid", "_hsenc", "_hsmi", "igshid", "oly_anon_id",
            "oly_enc_id", "vero_id", "rb_clickid", "s_cid", "_openstat"
    ));

    // www.google.com, google.de, www.google.co.uk, ...
    private static final Pattern GOOGLE_HOST = Pattern.compile("(www\\.)?google\\.[a-z]{2,3}(\\.[a-z]{2})?");

    // Safe Links inside Google redirects (or the other way round) are unwrapped too, up to this depth.
    private static final int MAX_UNWRAP = 3;

    private LinkCleaner() { }

    /** The hook: the cleaned link, or the same instance when nothing changed or anything failed. */
    public static Uri clean(Uri uri) {
        if (uri == null) return null;
        try {
            String original = uri.toString();
            String cleaned = cleanUrl(original);
            if (cleaned == null || cleaned.equals(original)) return uri;
            return Uri.parse(cleaned);
        } catch (Throwable t) {
            return uri;
        }
    }

    /** The same for a link held as text (BlueMail): the cleaned link, or the same instance. */
    public static String clean(String url) {
        if (url == null) return null;
        String cleaned = cleanUrl(url);
        return cleaned == null ? url : cleaned;
    }

    /**
     * The same for text that may be anything (Aqua Mail's copy and share menu items): only text that is one web link
     * and nothing else is cleaned. An address, a number or a sentence comes back as the same instance.
     */
    public static String cleanText(String text) {
        if (text == null) return null;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c <= ' ' || Character.isWhitespace(c) || Character.isSpaceChar(c)) return text;
        }
        return clean(text);
    }

    /** String core of {@link #clean} (unit tested on the JVM). Returns the same instance when unchanged. */
    static String cleanUrl(String url) {
        try {
            if (!isHttp(url)) return url;
            String current = url;
            for (int i = 0; i < MAX_UNWRAP; i++) {
                String inner = unwrap(current);
                if (inner == null) break;
                current = inner;
            }
            String stripped = stripTrackingParams(current);
            return stripped.equals(url) ? url : stripped;
        } catch (Throwable t) {
            return url;
        }
    }

    private static boolean isHttp(String url) {
        if (url == null) return false;
        String lower = url.length() > 8 ? url.substring(0, 8).toLowerCase(Locale.ROOT) : url.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    /** The http(s) link a Safe Links or Google redirect points to, or null when [url] is not such a wrapper. */
    private static String unwrap(String url) {
        String host = host(url);
        if (host == null) return null;
        String inner;
        if (host.endsWith(".safelinks.protection.outlook.com") || host.equals("safelinks.protection.outlook.com")) {
            inner = queryParam(url, "url");
        } else if (GOOGLE_HOST.matcher(host).matches() && "/url".equals(path(url))) {
            inner = queryParam(url, "q");
            if (!isHttp(inner)) inner = queryParam(url, "url");
        } else {
            return null;
        }
        if (!isHttp(inner)) return null;
        for (int i = 0; i < inner.length(); i++) {
            if (inner.charAt(i) <= ' ') return null;
        }
        return inner;
    }

    /** Lower-case host of an http(s) URL, without user info, port or a trailing dot; null if there is none. */
    private static String host(String url) {
        int start = url.indexOf("://");
        if (start < 0) return null;
        start += 3;
        int end = start;
        while (end < url.length() && "/?#".indexOf(url.charAt(end)) < 0) end++;
        String authority = url.substring(start, end);
        int at = authority.lastIndexOf('@');
        if (at >= 0) authority = authority.substring(at + 1);
        int colon = authority.indexOf(':');
        if (colon >= 0) authority = authority.substring(0, colon);
        String h = authority.toLowerCase(Locale.ROOT);
        while (h.endsWith(".")) h = h.substring(0, h.length() - 1);
        return h.isEmpty() ? null : h;
    }

    /** The path of an http(s) URL ("" when there is none). */
    private static String path(String url) {
        int start = url.indexOf("://");
        if (start < 0) return "";
        int slash = start + 3;
        while (slash < url.length() && "/?#".indexOf(url.charAt(slash)) < 0) slash++;
        if (slash >= url.length() || url.charAt(slash) != '/') return "";
        int end = slash;
        while (end < url.length() && "?#".indexOf(url.charAt(end)) < 0) end++;
        return url.substring(slash, end);
    }

    /** The decoded value of the first query parameter named [name], or null. */
    private static String queryParam(String url, String name) {
        String query = rawQuery(url);
        if (query == null) return null;
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq < 0) continue;
            if (name.equals(decodePercentOnce(pair.substring(0, eq)))) {
                return decodePercentOnce(pair.substring(eq + 1));
            }
        }
        return null;
    }

    private static String rawQuery(String url) {
        int hash = url.indexOf('#');
        String beforeHash = hash >= 0 ? url.substring(0, hash) : url;
        int q = beforeHash.indexOf('?');
        return q >= 0 ? beforeHash.substring(q + 1) : null;
    }

    private static String stripTrackingParams(String url) {
        int hashIdx = url.indexOf('#');
        String fragment = "";
        String beforeHash = url;
        if (hashIdx >= 0) {
            fragment = url.substring(hashIdx);
            beforeHash = url.substring(0, hashIdx);
        }
        int queryIdx = beforeHash.indexOf('?');
        if (queryIdx < 0) return url;

        String base = beforeHash.substring(0, queryIdx);
        String query = beforeHash.substring(queryIdx + 1);
        if (query.isEmpty()) return url;

        boolean mediaHost = isSiStrippableMediaHost(host(base));
        StringBuilder kept = new StringBuilder();
        boolean removed = false;
        for (String pair : query.split("&")) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = decodePercentOnce(eq >= 0 ? pair.substring(0, eq) : pair);
            if (isTrackingParam(key, mediaHost)) {
                removed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (!removed) return url;
        return kept.length() > 0 ? base + "?" + kept + fragment : base + fragment;
    }

    private static boolean isSiStrippableMediaHost(String h) {
        if (h == null) return false;
        return "youtube.com".equals(h) || h.endsWith(".youtube.com")
                || "youtu.be".equals(h) || h.endsWith(".youtu.be")
                || "spotify.com".equals(h) || h.endsWith(".spotify.com");
    }

    /** Decodes %XX and '+' once without failing on malformed escapes. */
    private static String decodePercentOnce(String raw) {
        if (raw == null || raw.isEmpty() || (raw.indexOf('%') < 0 && raw.indexOf('+') < 0)) return raw;
        ByteArrayOutputStream out = new ByteArrayOutputStream(raw.length());
        int len = raw.length();
        for (int i = 0; i < len; i++) {
            char c = raw.charAt(i);
            if (c == '+') {
                out.write(' ');
            } else if (c == '%' && i + 2 < len) {
                int hi = Character.digit(raw.charAt(i + 1), 16);
                int lo = Character.digit(raw.charAt(i + 2), 16);
                if (hi >= 0 && lo >= 0) {
                    out.write((hi << 4) | lo);
                    i += 2;
                } else {
                    out.write('%');
                }
            } else if (c < 0x80) {
                out.write(c);
            } else {
                // Keep surrogate pairs together so non-BMP characters survive.
                int end = Character.isHighSurrogate(c) && i + 1 < len && Character.isLowSurrogate(raw.charAt(i + 1))
                        ? i + 2 : i + 1;
                byte[] utf8 = raw.substring(i, end).getBytes(StandardCharsets.UTF_8);
                out.write(utf8, 0, utf8.length);
                i = end - 1;
            }
        }
        return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }

    static boolean isTrackingParam(String key, boolean mediaHost) {
        if (key == null) return false;
        String lower = key.trim().toLowerCase(Locale.ROOT);
        if (lower.startsWith("utm_")) return true;
        if (TRACKING_EXACT.contains(lower)) return true;
        // "si" is only a tracker on YouTube and Spotify links
        return "si".equals(lower) && mediaHost;
    }
}
