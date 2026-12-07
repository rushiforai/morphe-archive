package app.zaxor.extension.chess.x0r;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import app.zaxor.extension.chess.Features;

/**
 * Strips marketing and tracking parameters (utm_*, fbclid, gclid, ref, campaign, etc.)
 * from shared Chess.com game and profile links while preserving clean canonical URLs.
 */
public final class LinkSanitizer {
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"'\\)]+");

    private static final Set<String> TRACKING_KEYS = new HashSet<>(Arrays.asList(
        "ref", "ref_id", "referrer", "fbclid", "gclid", "dclid", "yclid", "mc_eid", "mc_cid",
        "igshid", "si", "share_id", "share_source", "campaign", "click_id", "af_dp", "af_web_dp",
        "pid", "c", "af_channel", "af_sub1", "af_sub2", "af_sub3", "deep_link_value", "source", "medium"
    ));

    private LinkSanitizer() {}

    public static boolean enabled() {
        return Features.sanitizeLinksPatched() && Features.isEnabled(Features.SANITIZE_LINKS);
    }

    /** Hook entry point for share text containing one or more URLs. */
    public static String sanitizeShareText(String text) {
        if (text == null || text.isEmpty() || !enabled()) return text;
        return cleanText(text);
    }

    /** Pure deterministic cleaner (also unit-tested directly without Android Context). */
    public static String cleanText(String text) {
        if (text == null || text.isEmpty()) return text;
        Matcher m = URL_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer(text.length());
        boolean changed = false;
        while (m.find()) {
            String orig = m.group();
            String cleaned = cleanUrl(orig);
            if (!orig.equals(cleaned)) changed = true;
            m.appendReplacement(sb, Matcher.quoteReplacement(cleaned));
        }
        if (!changed) return text;
        m.appendTail(sb);
        return sb.toString();
    }

    public static String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;
        int hashIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = hashIdx >= 0 ? url.substring(qIdx + 1, hashIdx) : url.substring(qIdx + 1);
        String fragment = hashIdx >= 0 ? url.substring(hashIdx) : "";
        if (query.isEmpty()) return base + fragment;

        String[] pairs = query.split("&");
        StringBuilder kept = new StringBuilder();
        for (String pair : pairs) {
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key = (eq >= 0 ? pair.substring(0, eq) : pair).toLowerCase(Locale.ROOT);
            if (isTrackingKey(key)) continue;
            if (kept.length() > 0) kept.append('&');
            kept.append(pair);
        }
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static boolean isTrackingKey(String lowerKey) {
        if (lowerKey == null || lowerKey.isEmpty()) return false;
        return lowerKey.startsWith("utm_")
            || lowerKey.startsWith("af_")
            || lowerKey.startsWith("mtm_")
            || lowerKey.startsWith("pk_")
            || TRACKING_KEYS.contains(lowerKey);
    }
}
