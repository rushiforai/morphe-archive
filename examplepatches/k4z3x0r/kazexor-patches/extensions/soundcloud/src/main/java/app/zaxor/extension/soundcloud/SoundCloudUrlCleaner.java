// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/SoundCloudUrlCleaner.java
// Java / Android API 26+ / Pure-Java URL tracking sanitizer for SoundCloud share & copy links

package app.zaxor.extension.soundcloud;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Removes tracking query parameters ({@code si}, {@code ref}, {@code utm_*}, {@code fbclid},
 * {@code gclid}, {@code in}, {@code p}, etc.) from SoundCloud URLs without altering track paths
 * or private secret tokens ({@code s-...} path segments).
 */
public final class SoundCloudUrlCleaner {

    private static final Pattern URL_PATTERN = Pattern.compile(
            "https?://(?:[\\w-]+\\.)*(?:soundcloud\\.com|sndcdn\\.com)/[^\\s<>\"'\\)\\]]+",
            Pattern.CASE_INSENSITIVE
    );

    private static final Set<String> TRACKER_KEYS = new HashSet<>(Arrays.asList(
            "si",
            "ref",
            "p",
            "c",
            "fbclid",
            "gclid",
            "dclid",
            "yclid",
            "mc_cid",
            "mc_eid",
            "igshid",
            "share_id",
            "attribution_id",
            "_branch_match_id",
            "_branch_referrer"
    ));

    private SoundCloudUrlCleaner() {
    }

    public static String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher m = URL_PATTERN.matcher(text);
        StringBuffer out = null;
        while (m.find()) {
            String original = m.group();
            String cleaned = cleanUrl(original);
            if (!original.equals(cleaned)) {
                if (out == null) {
                    out = new StringBuffer(text.length());
                }
                m.appendReplacement(out, Matcher.quoteReplacement(cleaned));
            }
        }
        if (out == null) {
            return text;
        }
        m.appendTail(out);
        return out.toString();
    }

    public static String cleanUrl(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }
        int q = url.indexOf('?');
        if (q < 0) {
            return url;
        }
        int hash = url.indexOf('#', q);
        String base = url.substring(0, q);
        String query = hash >= 0 ? url.substring(q + 1, hash) : url.substring(q + 1);
        String fragment = hash >= 0 ? url.substring(hash) : "";
        if (query.isEmpty()) {
            return base + fragment;
        }
        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String pair : pairs) {
            if (pair.isEmpty()) {
                continue;
            }
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (isTrackerParam(key)) {
                continue;
            }
            if (kept.length() > 0) {
                kept.append('&');
            }
            kept.append(pair);
        }
        if (kept.length() == 0) {
            return base + fragment;
        }
        return base + "?" + kept + fragment;
    }

    private static boolean isTrackerParam(String lowerKey) {
        return lowerKey.startsWith("utm_")
                || lowerKey.startsWith("sc_")
                || TRACKER_KEYS.contains(lowerKey);
    }

    /** Extracts the first SoundCloud URL from arbitrary share text, cleaned of trackers. */
    public static String extractFirstCleanUrl(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        Matcher m = URL_PATTERN.matcher(text);
        if (m.find()) {
            return cleanUrl(m.group());
        }
        return null;
    }
}
