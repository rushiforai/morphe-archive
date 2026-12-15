package app.morphe.extension.shared.patches.privacy;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Strips known tracking and analytics query parameters from shared URLs while
 * preserving structural parameters (album keys, invite tokens, fragment anchors).
 */
public final class SharedLinkSanitizer {
    private static final Pattern HTTP_URL_PATTERN = Pattern.compile("https?://[^\\s<>\"'\\]\\)]+");

    private static final Set<String> TRACKING_PARAMS = new HashSet<>(Arrays.asList(
            "fbclid", "gclid", "dclid", "gbraid", "wbraid", "msclkid", "yclid", "twclid",
            "ttclid", "li_fat_id", "si", "igsh", "igshid", "mc_cid", "mc_eid",
            "_hsenc", "_hsmi", "hsctatracking", "mkt_tok", "vero_conv", "vero_id",
            "ref_src", "ref_url", "__s", "share_app_id", "spm", "scm", "aff_trace_key",
            "oly_anon_id", "oly_enc_id", "rb_clickid", "s_cid", "wickedid",
            "_openstat", "icid", "ncid", "cmpid", "guce_referrer", "guce_referrer_sig",
            "feature", "pp", "s"
    ));

    private SharedLinkSanitizer() {}

    public static boolean isTrackingParameter(String rawName) {
        if (rawName == null || rawName.isEmpty()) return false;
        String decoded;
        try {
            decoded = URLDecoder.decode(rawName, StandardCharsets.UTF_8.name());
        } catch (Throwable ignored) {
            decoded = rawName;
        }
        String lower = decoded.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("utm_")
                || lower.startsWith("hsa_")
                || lower.startsWith("mtm_")
                || lower.startsWith("pk_")
                || TRACKING_PARAMS.contains(lower);
    }

    public static String sanitizeUrl(String url) {
        if (url == null || url.isEmpty()) return url;
        int qIdx = url.indexOf('?');
        if (qIdx < 0) return url;

        int fragIdx = url.indexOf('#', qIdx);
        String base = url.substring(0, qIdx);
        String query = fragIdx >= 0 ? url.substring(qIdx + 1, fragIdx) : url.substring(qIdx + 1);
        String fragment = fragIdx >= 0 ? url.substring(fragIdx) : "";
        if (query.isEmpty()) return base + fragment;

        String[] parts = query.split("&", -1);
        StringBuilder kept = new StringBuilder(query.length());
        boolean changed = false;
        for (String part : parts) {
            if (part.isEmpty()) {
                changed = true;
                continue;
            }
            int eq = part.indexOf('=');
            String name = eq >= 0 ? part.substring(0, eq) : part;
            if (isTrackingParameter(name)) {
                changed = true;
                continue;
            }
            if (kept.length() > 0) kept.append('&');
            kept.append(part);
        }
        if (!changed) return url;
        if (kept.length() == 0) return base + fragment;
        return base + "?" + kept + fragment;
    }

    public static String sanitizeTextUrls(String text) {
        if (text == null || text.isEmpty() || !text.contains("://")) return text;
        Matcher m = HTTP_URL_PATTERN.matcher(text);
        StringBuffer sb = new StringBuffer(text.length());
        boolean modified = false;
        while (m.find()) {
            String found = m.group();
            // Trim common sentence-ending punctuation if attached to a shared link
            String trailing = "";
            while (found.length() > 8 && (found.endsWith(".") || found.endsWith(",")
                    || found.endsWith(";") || found.endsWith("!") || found.endsWith("?"))) {
                trailing = found.charAt(found.length() - 1) + trailing;
                found = found.substring(0, found.length() - 1);
            }
            String clean = sanitizeUrl(found) + trailing;
            if (!clean.equals(m.group())) {
                modified = true;
            }
            m.appendReplacement(sb, Matcher.quoteReplacement(clean));
        }
        if (!modified) return text;
        m.appendTail(sb);
        return sb.toString();
    }
}
