package app.tweakbox.extension.reddit;

import java.util.Locale;

/** Only Reddit-hosted artwork and valid theme colors may enter recovered profile or community styles. */
final class ActivityCards {
    private ActivityCards() {}

    static String sanitizeRedditUrl(String raw) {
        String url = unescapeUrl(raw);
        if (!url.startsWith("https://")) return "";
        String host = hostOf(url).toLowerCase(Locale.ROOT);
        if (host.equals("redd.it") || host.endsWith(".redd.it")
                || host.equals("redditmedia.com") || host.endsWith(".redditmedia.com")
                || host.equals("reddituploads.com") || host.endsWith(".reddituploads.com")
                || host.equals("reddit.com") || host.endsWith(".reddit.com")
                || host.equals("redditstatic.com") || host.endsWith(".redditstatic.com")) {
            return url;
        }
        return "";
    }

    static String validHex(String raw) {
        if (raw == null) return null;
        String value = raw.trim();
        return value.matches("#[0-9A-Fa-f]{6}([0-9A-Fa-f]{2})?") ? value : null;
    }

    static String unescapeUrl(String raw) {
        if (raw == null) return "";
        String value = raw.trim();
        if (value.isEmpty() || "null".equals(value)) return "";
        return value.replace("&amp;", "&");
    }

    private static String hostOf(String url) {
        int start = url.indexOf("://");
        if (start < 0) return "";
        start += 3;
        int end = url.indexOf('/', start);
        String host = end < 0 ? url.substring(start) : url.substring(start, end);
        int at = host.lastIndexOf('@');
        if (at >= 0) host = host.substring(at + 1);
        int colon = host.indexOf(':');
        return colon >= 0 ? host.substring(0, colon) : host;
    }
}
